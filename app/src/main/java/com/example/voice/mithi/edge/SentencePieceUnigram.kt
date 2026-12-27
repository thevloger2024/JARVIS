package com.example.voice.mithi.edge

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.Normalizer
import java.util.Locale

/**
 * Pure-Kotlin SentencePiece Unigram tokenizer (direct Apache-2.0 clean port of
 * `mithi_tts/spm_unigram.py` from `Oomni/mithi-v1-edge-demo`).
 *
 * Reads `spiece.model` protobuf bytes directly (pieces, scores, types, and the
 * darts-clone UTF-8 precompiled character map normalizer), requiring zero native
 * C++ dependencies. Matches SentencePiece float32 Viterbi path scoring.
 */
class SentencePieceUnigram(modelBytes: ByteArray) {

    private val pieces: List<String>
    private val scores: FloatArray
    private val types: IntArray
    private val unkId: Int
    private val addDummyPrefix: Boolean
    private val removeExtraWs: Boolean
    private val escapeWs: Boolean
    private val trie: IntArray?
    private val blob: ByteArray
    private val vocab: HashMap<String, Int>
    private val maxLen: Int
    private val unkScore: Float

    init {
        val pieceList = ArrayList<String>(200_000)
        val scoreList = ArrayList<Float>(200_000)
        val typeList = ArrayList<Int>(200_000)
        var parsedUnkId = 0
        var dummyPrefix = true
        var extraWs = true
        var escWs = true
        var charMapBytes = ByteArray(0)

        forEachField(modelBytes) { fieldNum, _, rawValue ->
            when (fieldNum) {
                1 -> { // SentencePiece { 1: piece, 2: score, 3: type }
                    var p = ""
                    var s = 0f
                    var t = 1
                    forEachField(rawValue as ByteArray) { f2, _, v2 ->
                        when (f2) {
                            1 -> p = String(v2 as ByteArray, Charsets.UTF_8)
                            2 -> s = ByteBuffer.wrap(v2 as ByteArray).order(ByteOrder.LITTLE_ENDIAN).float
                            3 -> t = (v2 as Long).toInt()
                        }
                    }
                    pieceList.add(p)
                    scoreList.add(s)
                    typeList.add(t)
                }
                2 -> { // TrainerSpec { 40: unk_id }
                    forEachField(rawValue as ByteArray) { f2, _, v2 ->
                        if (f2 == 40) parsedUnkId = (v2 as Long).toInt()
                    }
                }
                3 -> { // NormalizerSpec { 2: precompiled_charsmap, 3: add_dummy_prefix, 4: remove_extra_whitespaces, 5: escape_whitespaces }
                    forEachField(rawValue as ByteArray) { f2, _, v2 ->
                        when (f2) {
                            2 -> charMapBytes = v2 as ByteArray
                            3 -> dummyPrefix = (v2 as Long) != 0L
                            4 -> extraWs = (v2 as Long) != 0L
                            5 -> escWs = (v2 as Long) != 0L
                        }
                    }
                }
            }
        }

        pieces = pieceList
        scores = FloatArray(scoreList.size) { scoreList[it] }
        types = IntArray(typeList.size) { typeList[it] }
        unkId = parsedUnkId
        addDummyPrefix = dummyPrefix
        removeExtraWs = extraWs
        escapeWs = escWs

        if (charMapBytes.size >= 4) {
            val tsize = ByteBuffer.wrap(charMapBytes, 0, 4).order(ByteOrder.LITTLE_ENDIAN).int
            val count = tsize / 4
            val ints = IntArray(count)
            ByteBuffer.wrap(charMapBytes, 4, tsize).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(ints)
            trie = ints
            blob = charMapBytes.copyOfRange(4 + tsize, charMapBytes.size)
        } else {
            trie = null
            blob = ByteArray(0)
        }

        val vMap = HashMap<String, Int>(pieceList.size)
        var maxPieceLen = 1
        var minScore = Float.POSITIVE_INFINITY
        for (i in pieceList.indices) {
            val t = types[i]
            val p = pieceList[i]
            if (t == 1 && scores[i] < minScore) {
                minScore = scores[i]
            }
            if ((t == 1 || t == 4) && !vMap.containsKey(p)) {
                vMap[p] = i
                if (p.length > maxPieceLen) maxPieceLen = p.length
            }
        }
        vocab = vMap
        maxLen = maxPieceLen
        unkScore = (if (minScore.isFinite()) minScore else -10f) - UNK_PENALTY
    }

    private fun prefixMatch(bytes: ByteArray, start: Int): Pair<ByteArray, Int>? {
        val a = trie ?: return null
        if (a.isEmpty()) return null
        var pos = 0
        var u = a[0]
        pos = pos xor ((u ushr 10) shl ((u and (1 shl 9)) ushr 6))
        var bestOff = -1
        var bestConsumed = 0

        for (k in start until bytes.size) {
            val c = bytes[k].toInt() and 0xFF
            pos = pos xor c
            if (pos < 0 || pos >= a.size) break
            u = a[pos]
            if ((u and (Int.MIN_VALUE or 0xFF)) != c) break
            pos = pos xor ((u ushr 10) shl ((u and (1 shl 9)) ushr 6))
            if (((u ushr 8) and 1) != 0) {
                if (pos < 0 || pos >= a.size) break
                bestOff = a[pos] and 0x7FFFFFFF
                bestConsumed = k + 1 - start
            }
        }
        if (bestOff < 0 || bestOff >= blob.size) return null
        var end = bestOff
        while (end < blob.size && blob[end] != 0.toByte()) end++
        return blob.copyOfRange(bestOff, end) to bestConsumed
    }

    private fun utf8CharLen(leadByte: Int): Int = when {
        leadByte < 0x80 -> 1
        leadByte ushr 5 == 6 -> 2
        leadByte ushr 4 == 14 -> 3
        leadByte ushr 3 == 30 -> 4
        else -> 1
    }

    fun normalize(text: String): String {
        val b = text.toByteArray(Charsets.UTF_8)
        var i = 0
        val n = b.size
        if (removeExtraWs) {
            while (i < n && b[i] == 0x20.toByte()) i++
        }
        val sp = if (escapeWs) '▁' else ' '
        val out = StringBuilder(n + 2)
        if (addDummyPrefix && i < n) {
            out.append(sp)
        }
        var prevSpace = addDummyPrefix
        while (i < n) {
            val match = prefixMatch(b, i)
            val piece: String
            if (match == null) {
                val ln = minOf(utf8CharLen(b[i].toInt() and 0xFF), n - i)
                piece = String(b, i, ln, Charsets.UTF_8)
                i += ln
            } else {
                piece = String(match.first, Charsets.UTF_8)
                i += match.second
            }
            for (ch in piece) {
                if (ch == ' ') {
                    if (removeExtraWs && prevSpace) continue
                    prevSpace = true
                    out.append(sp)
                } else {
                    prevSpace = false
                    out.append(ch)
                }
            }
        }
        if (removeExtraWs) {
            while (out.isNotEmpty() && out[out.length - 1] == sp) {
                out.deleteCharAt(out.length - 1)
            }
        }
        return out.toString()
    }

    fun encode(text: String): IntArray {
        val s = normalize(text)
        val n = s.length
        if (n == 0) return IntArray(0)

        val best = FloatArray(n + 1) { Float.NEGATIVE_INFINITY }
        val backStart = IntArray(n + 1) { -1 }
        val backId = IntArray(n + 1) { unkId }
        best[0] = 0f

        for (i in 0 until n) {
            val base = best[i]
            if (base == Float.NEGATIVE_INFINITY) continue
            var single = false
            val maxL = minOf(maxLen, n - i)
            for (len in 1..maxL) {
                val pid = vocab[s.substring(i, i + len)] ?: continue
                if (len == 1) single = true
                val sc = base + scores[pid]
                if (sc > best[i + len]) {
                    best[i + len] = sc
                    backStart[i + len] = i
                    backId[i + len] = pid
                }
            }
            if (!single) {
                val sc = base + unkScore
                if (sc > best[i + 1]) {
                    best[i + 1] = sc
                    backStart[i + 1] = i
                    backId[i + 1] = unkId
                }
            }
        }

        val revIds = ArrayList<Int>(n)
        var j = n
        while (j > 0) {
            val pid = backId[j]
            val start = backStart[j]
            revIds.add(pid)
            j = if (start >= 0 && start < j) start else j - 1
        }
        revIds.reverse()

        // Collapse consecutive <unk> tokens into a single <unk>
        val out = ArrayList<Int>(revIds.size)
        for (pid in revIds) {
            if (pid == unkId && out.isNotEmpty() && out.last() == unkId) continue
            out.add(pid)
        }
        return out.toIntArray()
    }

    private fun readVarint(b: ByteArray, start: Int): Pair<Long, Int> {
        var x = 0L
        var shift = 0
        var i = start
        while (true) {
            val c = b[i].toInt() and 0xFF
            i++
            x = x or ((c and 0x7F).toLong() shl shift)
            if (c < 0x80) return x to i
            shift += 7
        }
    }

    private fun forEachField(b: ByteArray, consumer: (fieldNum: Int, wireType: Int, value: Any) -> Unit) {
        var i = 0
        val n = b.size
        while (i < n) {
            val (key, nextIdx) = readVarint(b, i)
            i = nextIdx
            val fieldNum = (key ushr 3).toInt()
            val wireType = (key and 7L).toInt()
            when (wireType) {
                0 -> {
                    val (v, ni) = readVarint(b, i)
                    i = ni
                    consumer(fieldNum, wireType, v)
                }
                1 -> {
                    consumer(fieldNum, wireType, b.copyOfRange(i, i + 8))
                    i += 8
                }
                2 -> {
                    val (lenLong, ni) = readVarint(b, i)
                    val len = lenLong.toInt()
                    i = ni
                    consumer(fieldNum, wireType, b.copyOfRange(i, i + len))
                    i += len
                }
                5 -> {
                    consumer(fieldNum, wireType, b.copyOfRange(i, i + 4))
                    i += 4
                }
                else -> throw IllegalArgumentException("Unsupported protobuf wire type $wireType at offset $i")
            }
        }
    }

    companion object {
        private const val UNK_PENALTY = 10.0f
        const val CLS_ID = 2
        const val SEP_ID = 3

        /**
         * Matches `mithi_tts.indic_encoder.preprocess` used by `Oomni/mithi-v1-edge`.
         */
        fun indicBertPreprocess(text: String): String {
            val collapsed = text.trim().replace(Regex("\\s+"), " ")
            val nfkd = Normalizer.normalize(collapsed, Normalizer.Form.NFKD)
            val stripped = buildString(nfkd.length) {
                for (ch in nfkd) {
                    val type = Character.getType(ch)
                    if (type != Character.NON_SPACING_MARK.toInt() &&
                        type != Character.COMBINING_SPACING_MARK.toInt() &&
                        type != Character.ENCLOSING_MARK.toInt()
                    ) {
                        append(ch)
                    }
                }
            }
            return stripped.lowercase(Locale.ROOT)
        }

        /**
         * Loads a 1-D little-endian integer `.npy` file (`<i8`, `<i4`, `<u2`, `<i2`).
         */
        fun loadNpyLongArray(data: ByteArray): LongArray {
            require(
                data.size >= 10 &&
                    data[0] == 0x93.toByte() &&
                    String(data, 1, 5, Charsets.US_ASCII) == "NUMPY"
            ) { "Invalid NumPy .npy magic header" }
            val major = data[6].toInt() and 0xFF
            val headerLen = if (major == 1) {
                ByteBuffer.wrap(data, 8, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt() and 0xFFFF
            } else {
                ByteBuffer.wrap(data, 8, 4).order(ByteOrder.LITTLE_ENDIAN).int
            }
            val headerStart = if (major == 1) 10 else 12
            val dataStart = headerStart + headerLen
            val header = String(data, headerStart, headerLen, Charsets.ISO_8859_1)
            val descr = header.substringAfter("'descr':").substringAfter("'").substringBefore("'")
            val buf = ByteBuffer.wrap(data, dataStart, data.size - dataStart).order(ByteOrder.LITTLE_ENDIAN)
            return when (descr) {
                "<i8" -> LongArray((data.size - dataStart) / 8) { buf.long }
                "<i4" -> LongArray((data.size - dataStart) / 4) { buf.int.toLong() }
                "<u2" -> LongArray((data.size - dataStart) / 2) { (buf.short.toInt() and 0xFFFF).toLong() }
                "<i2" -> LongArray((data.size - dataStart) / 2) { buf.short.toLong() }
                else -> throw IllegalArgumentException("Unsupported .npy dtype '$descr'")
            }
        }
    }
}
