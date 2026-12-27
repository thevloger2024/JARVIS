package com.example.voice.mithi.edge

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import com.example.voice.mithi.DepthHead
import com.example.voice.mithi.DepthJsonMeta
import com.example.voice.mithi.MithiFrontend
import com.example.voice.mithi.MithiMetaJson
import com.example.voice.mithi.MithiOrtEngine
import com.example.voice.mithi.MithiPieceInput
import com.example.voice.mithi.MithiProsodyDecoder
import com.example.voice.mithi.MithiSynthesisOutput
import com.example.voice.mithi.MulberryPrng
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-Kotlin ONNX Runtime 1.32.0 (CPU) inference engine for `Oomni/mithi-v1-edge`
 * (47.6M parameters, 10 Hindi/English voices, Apache-2.0, 24 kHz mono).
 *
 * Reuses JARVIS's GPL-free Kotlin Hindi/English/Hinglish G2P frontend (`MithiFrontend`),
 * `MithiProsodyDecoder`, and `MithiOrtEngine.encodePcm16MonoWav`.
 */
class MithiEdgeOrtEngine(
    private val context: Context,
    private val frontend: MithiFrontend,
    private val verifier: MithiEdgeAssetVerifier = MithiEdgeAssetVerifier(context)
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val engineLock = Any()

    val meta: MithiMetaJson by lazy {
        val raw = context.assets.open("${MithiEdgeContract.ASSET_BASE_DIR}/onnx/mithi.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        json.decodeFromString<MithiMetaJson>(raw).copy(wordDim = MithiEdgeContract.WORD_DIM)
    }

    private val styleVectorsBySpeaker: Map<String, FloatArray> by lazy {
        val raw = context.assets.open("${MithiEdgeContract.ASSET_BASE_DIR}/onnx/voices.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = json.parseToJsonElement(raw).jsonObject
        val map = LinkedHashMap<String, FloatArray>(root.size)
        for ((name, elem) in root) {
            val list = Json.decodeFromString<List<Float>>(elem.toString())
            require(list.size >= 128) { "Edge speaker '$name' vector has fewer than 128 floats" }
            map[name.lowercase(Locale.US)] = FloatArray(128) { idx -> list[idx] }
        }
        map
    }

    private class LoadedRuntime(
        val workspace: VerifiedMithiEdgeWorkspace,
        val env: OrtEnvironment,
        val bert: OrtSession,
        val reader: OrtSession,
        val writerMem: OrtSession,
        val writerKv: OrtSession,
        val decoder: OrtSession,
        val spm: SentencePieceUnigram,
        val old2new: LongArray,
        val heads: List<DepthHead>,
        val dModel: Int
    ) {
        fun close() {
            runCatching { bert.close() }
            runCatching { reader.close() }
            runCatching { writerMem.close() }
            runCatching { writerKv.close() }
            runCatching { decoder.close() }
        }
    }

    @Volatile
    private var runtime: LoadedRuntime? = null

    fun isLoaded(): Boolean = runtime != null

    fun ensureLoaded(): VerifiedMithiEdgeWorkspace {
        runtime?.let { return it.workspace }
        synchronized(engineLock) {
            runtime?.let { return it.workspace }

            val ws = verifier.verifyAndExtractWorkspace().getOrThrow()
            val depthJsonRaw = context.assets.open("${MithiEdgeContract.ASSET_BASE_DIR}/onnx/depth.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val depthJson = json.decodeFromString<DepthJsonMeta>(depthJsonRaw)
            val depthBin = ws.depthBin.readBytes()
            val heads = MithiProsodyDecoder.buildHeads(meta, depthJson, depthBin)

            val spm = SentencePieceUnigram(ws.spieceModel.readBytes())
            val old2new = SentencePieceUnigram.loadNpyLongArray(ws.old2newNpy.readBytes())

            val env = OrtEnvironment.getEnvironment()
            val opts = OrtSession.SessionOptions().apply {
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)
                setIntraOpNumThreads(2)
                setInterOpNumThreads(1)
            }
            var bert: OrtSession? = null
            var reader: OrtSession? = null
            var writerMem: OrtSession? = null
            var writerKv: OrtSession? = null
            var decoder: OrtSession? = null
            try {
                bert = env.createSession(ws.bertOnnx.absolutePath, opts)
                reader = env.createSession(ws.readerOnnx.absolutePath, opts)
                writerMem = env.createSession(ws.writerMemOnnx.absolutePath, opts)
                writerKv = env.createSession(ws.writerKvOnnx.absolutePath, opts)
                decoder = env.createSession(ws.decoderOnnx.absolutePath, opts)
                opts.close()

                runtime = LoadedRuntime(
                    workspace = ws,
                    env = env,
                    bert = bert,
                    reader = reader,
                    writerMem = writerMem,
                    writerKv = writerKv,
                    decoder = decoder,
                    spm = spm,
                    old2new = old2new,
                    heads = heads,
                    dModel = depthJson.d
                )
                return ws
            } catch (t: Throwable) {
                runCatching { bert?.close() }
                runCatching { reader?.close() }
                runCatching { writerMem?.close() }
                runCatching { writerKv?.close() }
                runCatching { decoder?.close() }
                runCatching { opts.close() }
                throw t
            }
        }
    }

    fun unload() {
        synchronized(engineLock) {
            runtime?.close()
            runtime = null
        }
    }

    fun synthesizePiece(
        piece: MithiPieceInput,
        speakerName: String,
        rate: Float = 1.0f,
        pitch: Float = 1.0f,
        writerTempOverride: Float? = null,
        cancelled: AtomicBoolean
    ): MithiSynthesisOutput {
        ensureLoaded()
        val rt = runtime ?: error("Mithi v1 Edge ORT runtime failed to stay loaded.")
        val startNs = System.nanoTime()

        synchronized(engineLock) {
            checkCancelled(cancelled)
            val env = rt.env
            val ids = piece.ids
            val ne = ids.size
            val dWord = MithiEdgeContract.WORD_DIM

            val spkIndex = meta.voices.indexOfFirst { it.equals(speakerName, ignoreCase = true) }
            require(spkIndex >= 0) {
                "Requested Edge speaker '$speakerName' not found in mithi.json voices=${meta.voices}"
            }
            val resolvedSpeaker = meta.voices[spkIndex].lowercase(Locale.US)
            val styleArr = styleVectorsBySpeaker[resolvedSpeaker]
                ?: error("Missing Edge style vector for '$resolvedSpeaker' in voices.json")

            // 1. IndicBERT word contextualization -> [1, Ne, 768]
            val wordVecsFlat = FloatArray(ne * dWord)
            val nGroups = piece.tokenWordIdx.maxOrNull()?.plus(1) ?: 0
            if (piece.words.isNotEmpty() && nGroups == piece.words.size) {
                val bertIdsList = ArrayList<Long>(piece.words.size * 3 + 2)
                val ownerList = ArrayList<Int>(piece.words.size * 3 + 2)
                bertIdsList.add(rt.old2new[SentencePieceUnigram.CLS_ID])
                ownerList.add(-1)
                for (w in piece.words.indices) {
                    val normWord = SentencePieceUnigram.indicBertPreprocess(piece.words[w])
                    val encoded = rt.spm.encode(normWord)
                    for (oldId in encoded) {
                        val mapped = if (oldId in rt.old2new.indices) rt.old2new[oldId] else 0L
                        bertIdsList.add(mapped)
                        ownerList.add(w)
                    }
                }
                bertIdsList.add(rt.old2new[SentencePieceUnigram.SEP_ID])
                ownerList.add(-1)

                val np = bertIdsList.size
                val bertIdsArr = bertIdsList.toLongArray()
                val hiddenData: FloatArray
                OnnxTensor.createTensor(env, LongBuffer.wrap(bertIdsArr), longArrayOf(1L, np.toLong())).use { piecesTensor ->
                    rt.bert.run(mapOf("pieces" to piecesTensor)).use { bRes ->
                        val hb = (bRes.get("hidden").get() as OnnxTensor).floatBuffer
                        hb.rewind()
                        hiddenData = FloatArray(hb.remaining()).also { hb.get(it) }
                    }
                }

                val wCount = piece.words.size
                val sum = FloatArray(wCount * dWord)
                val cnt = FloatArray(wCount)
                for (i in 0 until np) {
                    val w = ownerList[i]
                    if (w < 0) continue
                    cnt[w] += 1f
                    val dstOff = w * dWord
                    val srcOff = i * dWord
                    for (c in 0 until dWord) {
                        sum[dstOff + c] += hiddenData[srcOff + c]
                    }
                }
                for (w in 0 until wCount) {
                    val k = max(cnt[w], 1f)
                    val off = w * dWord
                    for (c in 0 until dWord) {
                        sum[off + c] /= k
                    }
                }
                for (t in 0 until ne) {
                    val srcW = max(piece.tokenWordIdx[t], 0)
                    System.arraycopy(sum, srcW * dWord, wordVecsFlat, t * dWord, dWord)
                }
            }

            checkCancelled(cancelled)

            // 2. Reader encoder -> H [1, Ne, dModel]
            val hData: FloatArray
            OnnxTensor.createTensor(env, LongBuffer.wrap(ids), longArrayOf(1L, ne.toLong())).use { encIdsTensor ->
                OnnxTensor.createTensor(env, FloatBuffer.wrap(wordVecsFlat), longArrayOf(1L, ne.toLong(), dWord.toLong())).use { wvTensor ->
                    OnnxTensor.createTensor(env, arrayOf(piece.hasWordMask)).use { hasWordTensor ->
                        OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(spkIndex.toLong())), longArrayOf(1L)).use { spkTensor ->
                            OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(piece.writerLangIndex)), longArrayOf(1L)).use { langTensor ->
                                rt.reader.run(
                                    mapOf(
                                        "enc_ids" to encIdsTensor,
                                        "word_vec" to wvTensor,
                                        "has_word" to hasWordTensor,
                                        "spk" to spkTensor,
                                        "lang" to langTensor
                                    )
                                ).use { rRes ->
                                    val hb = (rRes.get("H").get() as OnnxTensor).floatBuffer
                                    hb.rewind()
                                    hData = FloatArray(hb.remaining()).also { hb.get(it) }
                                }
                            }
                        }
                    }
                }
            }

            checkCancelled(cancelled)

            // 3. Writer memory + KV autoregressive prosody loop (13 heads)
            val kHeads = meta.names.size
            val rand = MulberryPrng(meta.inference.seed)
            val pauseSet = meta.pauseIds.map { it.toLong() }.toSet()
            val breathId = meta.breathId.toLong()
            val activeWriterTemp = (writerTempOverride ?: meta.inference.writerTemp).coerceIn(0.0f, 1.2f)
            val temps = FloatArray(kHeads) { idx ->
                val name = meta.names[idx]
                if (name == "voiced" || name == "uv0" || name == "uv1") meta.inference.voicingTemp else activeWriterTemp
            }

            val queue = ArrayDeque<Pair<Long, Int>>(ne + 8)
            for (i in ids.indices) queue.addLast(ids[i] to i)

            val decIds = ArrayList<Long>(ne + 8)
            val rows = ArrayList<IntArray>(ne + 8)
            var prevP5 = meta.refP
            var prevE3 = meta.refE

            OnnxTensor.createTensor(env, FloatBuffer.wrap(hData), longArrayOf(1L, ne.toLong(), rt.dModel.toLong())).use { hTensor ->
                rt.writerMem.run(mapOf("H" to hTensor)).use { memRes ->
                    val memK = memRes.get("mem_k").get() as OnnxTensor
                    val memV = memRes.get("mem_v").get() as OnnxTensor
                    val memShape = memK.info.shape
                    val nLayers = memShape[0]
                    val nHeads = memShape[2]
                    val headDim = memShape[4]

                    val initPastK = OnnxTensor.createTensor(env, FloatBuffer.wrap(FloatArray(0)), longArrayOf(nLayers, 1L, nHeads, 0L, headDim))
                    val initPastV = OnnxTensor.createTensor(env, FloatBuffer.wrap(FloatArray(0)), longArrayOf(nLayers, 1L, nHeads, 0L, headDim))
                    var curPastK: OnnxTensor = initPastK
                    var curPastV: OnnxTensor = initPastV
                    var prevStepRes: OrtSession.Result? = null

                    try {
                        while (queue.isNotEmpty()) {
                            checkCancelled(cancelled)
                            val (tok, srcIdx) = queue.removeFirst()
                            decIds.add(tok)

                            val hRowSlice = FloatArray(rt.dModel)
                            System.arraycopy(hData, srcIdx * rt.dModel, hRowSlice, 0, rt.dModel)
                            val prevRowArr = if (rows.isEmpty()) LongArray(kHeads) else LongArray(kHeads) { k -> rows.last()[k].toLong() }
                            val isFirst = floatArrayOf(if (rows.isEmpty()) 1f else 0f)

                            val stepRes = OnnxTensor.createTensor(env, FloatBuffer.wrap(hRowSlice), longArrayOf(1L, 1L, rt.dModel.toLong())).use { hRowTensor ->
                                OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(tok)), longArrayOf(1L, 1L)).use { decIdTensor ->
                                    OnnxTensor.createTensor(env, LongBuffer.wrap(prevRowArr), longArrayOf(1L, kHeads.toLong())).use { prevTensor ->
                                        OnnxTensor.createTensor(env, FloatBuffer.wrap(isFirst), longArrayOf(1L)).use { firstTensor ->
                                            rt.writerKv.run(
                                                mapOf(
                                                    "hrow" to hRowTensor,
                                                    "dec_id" to decIdTensor,
                                                    "prev" to prevTensor,
                                                    "first" to firstTensor,
                                                    "past_k" to curPastK,
                                                    "past_v" to curPastV,
                                                    "mem_k" to memK,
                                                    "mem_v" to memV
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            val accBuf = (stepRes.get("h").get() as OnnxTensor).floatBuffer
                            accBuf.rewind()
                            val acc = FloatArray(accBuf.remaining()).also { accBuf.get(it) }

                            val row = IntArray(kHeads)
                            for (k in 0 until kHeads) {
                                var a: Int
                                if (k in 2..8 && row[1] == 0) {
                                    a = if (k >= 4) meta.pitchNone else 0
                                } else {
                                    val c = MithiProsodyDecoder.sampleLogits(rt.heads[k].logits(acc), temps[k], rand)
                                    a = when (k) {
                                        4 -> (prevP5 + c - meta.dP).coerceIn(0, meta.nSt - 1)
                                        in 5..8 -> (row[k - 1] + c - meta.dP).coerceIn(0, meta.nSt - 1)
                                        9 -> (prevE3 + c - meta.dE).coerceIn(0, meta.nE - 1)
                                        in 10..11 -> (row[k - 1] + c - meta.dE).coerceIn(0, meta.nE - 1)
                                        else -> c
                                    }
                                }
                                if (k == 12 && !(tok in pauseSet && tok != breathId && queue.isNotEmpty())) {
                                    a = 0
                                }
                                row[k] = a
                                rt.heads[k].emb.addRow(acc, a)
                            }
                            rows.add(row)
                            if (row[1] == 1) prevP5 = row[8]
                            prevE3 = row[11]
                            if (row[12] == 1) queue.addFirst(breathId to srcIdx)

                            prevStepRes?.close()
                            prevStepRes = stepRes
                            curPastK = stepRes.get("present_k").get() as OnnxTensor
                            curPastV = stepRes.get("present_v").get() as OnnxTensor
                        }
                    } finally {
                        prevStepRes?.close()
                        runCatching { initPastK.close() }
                        runCatching { initPastV.close() }
                    }
                }
            }

            checkCancelled(cancelled)

            // 4. Decode prosody + align + decoder.onnx -> 24 kHz mono PCM16 WAV
            val nd = decIds.size
            val dur = IntArray(nd) { rows[it][0] }
            if (nd > 0) {
                dur[0] = min(dur[0], meta.inference.edgeMax)
                dur[nd - 1] = min(dur[nd - 1], meta.inference.edgeMax)
            }
            val speed = rate.coerceIn(0.6f, 1.6f)
            if (speed != 1.0f) {
                var carry = 0.0
                for (i in dur.indices) {
                    val x = dur[i] / speed.toDouble() + carry
                    val y = max(0, x.roundToInt())
                    carry = x - y
                    dur[i] = y
                }
            }

            val prosody = MithiProsodyDecoder.decode(meta, dur, rows)
            val pitchSemis = meta.inference.pitchShift.toDouble() + 12.0 * (ln(pitch.coerceIn(0.7f, 1.4f).toDouble()) / ln(2.0))
            val pitchMult = 2.0.pow(pitchSemis / 12.0).toFloat()
            for (i in prosody.f0.indices) {
                prosody.f0[i] *= pitchMult
            }

            val totalT = dur.sum().coerceAtLeast(1)
            val aln = FloatArray(nd * totalT)
            var frameCursor = 0
            for (j in 0 until nd) {
                for (x in 0 until dur[j]) {
                    aln[j * totalT + frameCursor] = 1f
                    frameCursor++
                }
            }

            val decIdArr = decIds.toLongArray()
            val rawAudio: FloatArray
            OnnxTensor.createTensor(env, LongBuffer.wrap(decIdArr), longArrayOf(1L, nd.toLong())).use { decIdsTensor ->
                OnnxTensor.createTensor(env, FloatBuffer.wrap(aln), longArrayOf(1L, nd.toLong(), totalT.toLong())).use { alnTensor ->
                    OnnxTensor.createTensor(env, FloatBuffer.wrap(prosody.f0), longArrayOf(1L, (2 * totalT).toLong())).use { f0Tensor ->
                        OnnxTensor.createTensor(env, FloatBuffer.wrap(prosody.en), longArrayOf(1L, (2 * totalT).toLong())).use { enTensor ->
                            OnnxTensor.createTensor(env, FloatBuffer.wrap(styleArr), longArrayOf(1L, 128L)).use { styleTensor ->
                                rt.decoder.run(
                                    mapOf(
                                        "ids" to decIdsTensor,
                                        "aln" to alnTensor,
                                        "f0" to f0Tensor,
                                        "en" to enTensor,
                                        "style" to styleTensor
                                    )
                                ).use { dRes ->
                                    val ab = (dRes.get("audio").get() as OnnxTensor).floatBuffer
                                    ab.rewind()
                                    rawAudio = FloatArray(ab.remaining()).also { ab.get(it) }
                                }
                            }
                        }
                    }
                }
            }

            val wav = MithiOrtEngine.encodePcm16MonoWav(rawAudio, meta.sampleRate)
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
            return MithiSynthesisOutput(
                wavBytes = wav,
                sampleCount = rawAudio.size,
                sampleRateHz = meta.sampleRate,
                channels = MithiEdgeContract.CHANNELS,
                phonemeTokenCount = nd,
                latencyMs = elapsedMs
            )
        }
    }

    private fun checkCancelled(flag: AtomicBoolean) {
        if (flag.get() || Thread.currentThread().isInterrupted) {
            throw java.util.concurrent.CancellationException("Mithi v1 Edge speech synthesis cancelled.")
        }
    }
}
