package com.example.voice.mithi

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class MithiSynthesisOutput(
    val wavBytes: ByteArray,
    val sampleCount: Int,
    val sampleRateHz: Int,
    val channels: Int,
    val phonemeTokenCount: Int,
    val latencyMs: Long
)

/**
 * Pure-Kotlin ONNX Runtime 1.32.0 (CPU) inference engine for Mithi Tiny v1 (`satvik`).
 * Executes:
 *   1. `word_encoder.onnx` -> `[1, W, 192]` word vectors
 *   2. `reader.onnx` -> `[1, Ne, 192]` hidden states `H`
 *   3. `writer_mem.onnx` -> cross-attention KV cache (`mem_k`, `mem_v`)
 *   4. `writer_kv.onnx` + `depth.bin` 13 prosody heads -> durations, pitch, energy, breath insertion
 *   5. `decoder.onnx` -> 24,000 Hz mono float32 waveform -> 44-byte RIFF PCM16 WAV
 */
class MithiOrtEngine(
    private val context: Context,
    private val frontend: MithiFrontend,
    private val verifier: MithiAssetVerifier = MithiAssetVerifier(context)
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val engineLock = Any()

    private class LoadedRuntime(
        val workspace: VerifiedMithiWorkspace,
        val env: OrtEnvironment,
        val wordEncoder: OrtSession,
        val reader: OrtSession,
        val writerMem: OrtSession,
        val writerKv: OrtSession,
        val decoder: OrtSession,
        val heads: List<DepthHead>,
        val dModel: Int
    ) {
        fun close() {
            runCatching { wordEncoder.close() }
            runCatching { reader.close() }
            runCatching { writerMem.close() }
            runCatching { writerKv.close() }
            runCatching { decoder.close() }
        }
    }

    @Volatile
    private var runtime: LoadedRuntime? = null

    fun isLoaded(): Boolean = runtime != null

    fun ensureLoaded(): VerifiedMithiWorkspace {
        runtime?.let { return it.workspace }
        synchronized(engineLock) {
            runtime?.let { return it.workspace }

            val workspace = verifier.verifyAndExtractWorkspace().getOrThrow()
            val depthJsonRaw = context.assets.open("${MithiContract.ASSET_BASE_DIR}/onnx/depth.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val depthJson = json.decodeFromString<DepthJsonMeta>(depthJsonRaw)
            val depthBin = workspace.depthBin.readBytes()
            val heads = MithiProsodyDecoder.buildHeads(frontend.meta, depthJson, depthBin)

            val env = OrtEnvironment.getEnvironment()
            val opts = OrtSession.SessionOptions().apply {
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)
                setIntraOpNumThreads(2)
                setInterOpNumThreads(1)
            }
            var wordEnc: OrtSession? = null
            var reader: OrtSession? = null
            var writerMem: OrtSession? = null
            var writerKv: OrtSession? = null
            var decoder: OrtSession? = null
            try {
                wordEnc = env.createSession(workspace.wordEncoderOnnx.absolutePath, opts)
                reader = env.createSession(workspace.readerOnnx.absolutePath, opts)
                writerMem = env.createSession(workspace.writerMemOnnx.absolutePath, opts)
                writerKv = env.createSession(workspace.writerKvOnnx.absolutePath, opts)
                decoder = env.createSession(workspace.decoderOnnx.absolutePath, opts)
                opts.close()

                runtime = LoadedRuntime(
                    workspace = workspace,
                    env = env,
                    wordEncoder = wordEnc,
                    reader = reader,
                    writerMem = writerMem,
                    writerKv = writerKv,
                    decoder = decoder,
                    heads = heads,
                    dModel = depthJson.d
                )
                return workspace
            } catch (t: Throwable) {
                runCatching { wordEnc?.close() }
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
        rate: Float = 1.0f,
        pitch: Float = 1.0f,
        cancelled: AtomicBoolean,
        speakerName: String = MithiContract.SPEAKER_NAME,
        writerTempOverride: Float? = null
    ): MithiSynthesisOutput {
        ensureLoaded()
        val rt = runtime ?: error("Mithi Tiny ORT runtime failed to stay loaded.")
        val startNs = System.nanoTime()

        synchronized(engineLock) {
            checkCancelled(cancelled)
            val meta = frontend.meta
            val env = rt.env
            val ids = piece.ids
            val ne = ids.size
            val dWord = meta.wordDim

            val resolvedSpkIndex = meta.voices.indexOfFirst { it.equals(speakerName, ignoreCase = true) }
            require(resolvedSpkIndex >= 0) {
                "Requested speaker '$speakerName' is not available in mithi.json voices=${meta.voices}"
            }
            val resolvedSpeaker = meta.voices[resolvedSpkIndex]

            // 1. Word encoder
            val wordVecsFlat = FloatArray(ne * dWord)
            if (piece.wordCount > 0) {
                val wCount = piece.wordCount
                val cCount = piece.maxWordChars
                OnnxTensor.createTensor(
                    env,
                    LongBuffer.wrap(piece.wordCharIds),
                    longArrayOf(1L, wCount.toLong(), cCount.toLong())
                ).use { charsTensor ->
                    OnnxTensor.createTensor(
                        env,
                        arrayOf(BooleanArray(wCount) { true })
                    ).use { maskTensor ->
                        OnnxTensor.createTensor(
                            env,
                            LongBuffer.wrap(longArrayOf(piece.writerLangIndex)),
                            longArrayOf(1L)
                        ).use { langTensor ->
                            rt.wordEncoder.run(
                                mapOf(
                                    "chars" to charsTensor,
                                    "word_mask" to maskTensor,
                                    "lang" to langTensor
                                )
                            ).use { weRes ->
                                val vecBuf = (weRes.get("vec").get() as OnnxTensor).floatBuffer
                                vecBuf.rewind()
                                val vecData = FloatArray(vecBuf.remaining()).also { vecBuf.get(it) }
                                for (t in 0 until ne) {
                                    val wIdx = piece.tokenWordIdx[t]
                                    val src = max(wIdx, 0)
                                    System.arraycopy(vecData, src * dWord, wordVecsFlat, t * dWord, dWord)
                                }
                            }
                        }
                    }
                }
            }

            checkCancelled(cancelled)

            // 2. Reader encoder -> H [1, Ne, 192]
            val spkIdx = resolvedSpkIndex.toLong()
            val hData: FloatArray
            OnnxTensor.createTensor(env, LongBuffer.wrap(ids), longArrayOf(1L, ne.toLong())).use { encIdsTensor ->
                OnnxTensor.createTensor(env, FloatBuffer.wrap(wordVecsFlat), longArrayOf(1L, ne.toLong(), dWord.toLong())).use { wvTensor ->
                    OnnxTensor.createTensor(env, arrayOf(piece.hasWordMask)).use { hasWordTensor ->
                        OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(spkIdx)), longArrayOf(1L)).use { spkTensor ->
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

            // 3. Writer memory + autoregressive KV loop with 13 prosody heads
            val kHeads = meta.names.size
            val rand = MulberryPrng(meta.inference.seed)
            val pauseSet = meta.pauseIds.map { it.toLong() }.toSet()
            val breathId = meta.breathId.toLong()
            val activeWriterTemp = (writerTempOverride ?: meta.inference.writerTemp).coerceIn(0.0f, 1.2f)
            val temps = FloatArray(kHeads) { idx ->
                val name = meta.names[idx]
                if (name == "voiced" || name == "uv0" || name == "uv1") {
                    meta.inference.voicingTemp
                } else {
                    activeWriterTemp
                }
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

                    val initPastK = OnnxTensor.createTensor(
                        env,
                        FloatBuffer.wrap(FloatArray(0)),
                        longArrayOf(nLayers, 1L, nHeads, 0L, headDim)
                    )
                    val initPastV = OnnxTensor.createTensor(
                        env,
                        FloatBuffer.wrap(FloatArray(0)),
                        longArrayOf(nLayers, 1L, nHeads, 0L, headDim)
                    )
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
                            val prevRowArr = if (rows.isEmpty()) {
                                LongArray(kHeads)
                            } else {
                                LongArray(kHeads) { k -> rows.last()[k].toLong() }
                            }
                            val isFirst = floatArrayOf(if (rows.isEmpty()) 1f else 0f)

                            val stepRes = OnnxTensor.createTensor(
                                env,
                                FloatBuffer.wrap(hRowSlice),
                                longArrayOf(1L, 1L, rt.dModel.toLong())
                            ).use { hRowTensor ->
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

                            // Rotate KV cache without closing active tensors before next step consumes them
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

            // 4. Decode prosody + align + run decoder.onnx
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
            val styleArr = frontend.styleVectorFor(resolvedSpeaker)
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

            val wav = encodePcm16MonoWav(rawAudio, meta.sampleRate)
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
            return MithiSynthesisOutput(
                wavBytes = wav,
                sampleCount = rawAudio.size,
                sampleRateHz = meta.sampleRate,
                channels = MithiContract.CHANNELS,
                phonemeTokenCount = nd,
                latencyMs = elapsedMs
            )
        }
    }

    private fun checkCancelled(flag: AtomicBoolean) {
        if (flag.get() || Thread.currentThread().isInterrupted) {
            throw java.util.concurrent.CancellationException("Mithi Tiny speech synthesis cancelled.")
        }
    }

    companion object {
        fun encodePcm16MonoWav(samples: FloatArray, sampleRateHz: Int): ByteArray {
            val dataBytes = samples.size * 2
            val out = ByteArrayOutputStream(44 + dataBytes)
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
                put('R'.code.toByte()); put('I'.code.toByte()); put('F'.code.toByte()); put('F'.code.toByte())
                putInt(36 + dataBytes)
                put('W'.code.toByte()); put('A'.code.toByte()); put('V'.code.toByte()); put('E'.code.toByte())
                put('f'.code.toByte()); put('m'.code.toByte()); put('t'.code.toByte()); put(' '.code.toByte())
                putInt(16) // PCM fmt chunk size
                putShort(1) // PCM format
                putShort(1) // mono
                putInt(sampleRateHz)
                putInt(sampleRateHz * 2)
                putShort(2) // block align
                putShort(16) // bits per sample
                put('d'.code.toByte()); put('a'.code.toByte()); put('t'.code.toByte()); put('a'.code.toByte())
                putInt(dataBytes)
            }.array()
            out.write(header)

            val pcmBuf = ByteBuffer.allocate(dataBytes).order(ByteOrder.LITTLE_ENDIAN)
            for (f in samples) {
                val clamped = f.coerceIn(-1.0f, 1.0f)
                val s = (clamped * 32767.0f).roundToInt().coerceIn(-32768, 32767).toShort()
                pcmBuf.putShort(s)
            }
            out.write(pcmBuf.array())
            return out.toByteArray()
        }
    }
}
