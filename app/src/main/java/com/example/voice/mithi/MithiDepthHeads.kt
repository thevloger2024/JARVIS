package com.example.voice.mithi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow

@Serializable
data class DepthTensorMeta(
    val name: String,
    val part: String,
    val dtype: String,
    val shape: List<Int>,
    val offset: Int
)

@Serializable
data class DepthJsonMeta(
    val d: Int,
    val tensors: List<DepthTensorMeta>
)

@Serializable
data class MithiInferenceMeta(
    @SerialName("writer_temp") val writerTemp: Float = 0.7f,
    @SerialName("writer_top_p") val writerTopP: Float = 1.0f,
    @SerialName("voicing_temp") val voicingTemp: Float = 0.0f,
    @SerialName("edge_max") val edgeMax: Int = 2,
    @SerialName("pitch_shift") val pitchShift: Float = 0.6f,
    val seed: Long = 0L,
    @SerialName("max_phonemes_per_piece") val maxPhonemesPerPiece: Int = 400
)

@Serializable
data class WordEncoderMeta(
    val chars: List<String>,
    @SerialName("max_chars") val maxChars: Int = 24,
    val pad: Int = 0,
    val unk: Int = 1
)

@Serializable
data class MithiMetaJson(
    val name: String = "mithi-tiny",
    val version: String = "1.0.0",
    @SerialName("sample_rate") val sampleRate: Int = 24_000,
    val languages: List<String> = emptyList(),
    @SerialName("writer_langs") val writerLangs: List<String> = emptyList(),
    val voices: List<String> = emptyList(),
    val inference: MithiInferenceMeta = MithiInferenceMeta(),
    @SerialName("pause_ids") val pauseIds: List<Int> = emptyList(),
    @SerialName("breath_id") val breathId: Int = 7,
    val names: List<String> = emptyList(),
    @SerialName("D_P") val dP: Int = 80,
    @SerialName("D_E") val dE: Int = 64,
    @SerialName("REF_P") val refP: Int = 20,
    @SerialName("REF_E") val refE: Int = 24,
    @SerialName("PITCH_NONE") val pitchNone: Int = 81,
    @SerialName("N_ST") val nSt: Int = 81,
    @SerialName("N_E") val nE: Int = 65,
    @SerialName("ST_LO") val stLo: Float = -10.0f,
    @SerialName("ST_STEP") val stStep: Float = 0.5f,
    @SerialName("E_LO") val eLo: Float = -6.0f,
    @SerialName("E_STEP") val eStep: Float = 0.25f,
    @SerialName("K_PITCH") val kPitch: Int = 5,
    @SerialName("word_encoder") val wordEncoder: WordEncoderMeta? = null,
    @SerialName("word_dim") val wordDim: Int = 192
)

class DepthMatrix(
    bin: ByteArray,
    parts: Map<String, DepthTensorMeta>
) {
    val rows: Int
    val cols: Int
    private val quant: ByteArray?
    private val scales: FloatArray?
    private val floats: FloatArray?

    init {
        val primary = parts["q"] ?: parts["f"] ?: error("Missing primary tensor part")
        if (primary.shape.size == 2) {
            rows = primary.shape[0]
            cols = primary.shape[1]
        } else {
            rows = 1
            cols = primary.shape[0]
        }
        val qMeta = parts["q"]
        if (qMeta != null) {
            val sMeta = parts["s"] ?: error("Missing scale part for quantized tensor ${qMeta.name}")
            quant = bin.copyOfRange(qMeta.offset, qMeta.offset + rows * cols)
            scales = readFloat32Array(bin, sMeta.offset, rows)
            floats = null
        } else {
            quant = null
            scales = null
            floats = readFloat32Array(bin, primary.offset, rows * cols)
        }
    }

    fun mv(x: FloatArray, bias: DepthMatrix?): FloatArray {
        val out = FloatArray(rows)
        val bf = bias?.floats
        val q = quant
        val s = scales
        if (q != null && s != null) {
            for (r in 0 until rows) {
                var acc = 0f
                val off = r * cols
                for (c in 0 until cols) {
                    acc += q[off + c].toInt() * x[c]
                }
                acc *= s[r]
                out[r] = if (bf != null) acc + bf[r] else acc
            }
        } else {
            val f = floats!!
            for (r in 0 until rows) {
                var acc = 0f
                val off = r * cols
                for (c in 0 until cols) {
                    acc += f[off + c] * x[c]
                }
                out[r] = if (bf != null) acc + bf[r] else acc
            }
        }
        return out
    }

    fun addRow(acc: FloatArray, r: Int) {
        val q = quant
        val s = scales
        val off = r * cols
        if (q != null && s != null) {
            val scale = s[r]
            for (c in 0 until cols) {
                acc[c] += q[off + c].toInt() * scale
            }
        } else {
            val f = floats!!
            for (c in 0 until cols) {
                acc[c] += f[off + c]
            }
        }
    }

    companion object {
        private fun readFloat32Array(bin: ByteArray, offset: Int, count: Int): FloatArray {
            val bb = ByteBuffer.wrap(bin, offset, count * 4).order(ByteOrder.LITTLE_ENDIAN)
            return FloatArray(count) { bb.getFloat() }
        }
    }
}

class DepthHead(
    val w1: DepthMatrix,
    val b1: DepthMatrix,
    val w2: DepthMatrix,
    val b2: DepthMatrix,
    val emb: DepthMatrix
) {
    fun logits(acc: FloatArray): FloatArray {
        val h = w1.mv(acc, b1)
        for (i in h.indices) {
            h[i] = gelu(h[i])
        }
        return w2.mv(h, b2)
    }

    companion object {
        private const val SQRT1_2 = 0.7071067811865476

        fun gelu(x: Float): Float {
            val xd = x.toDouble()
            return (0.5 * xd * (1.0 + erf(xd * SQRT1_2))).toFloat()
        }

        private fun erf(x: Double): Double {
            val z = abs(x)
            val t = 1.0 / (1.0 + 0.5 * z)
            val r = t * exp(
                -z * z - 1.26551223 + t * (
                    1.00002368 + t * (
                        0.37409196 + t * (
                            0.09678418 + t * (
                                t * (
                                    0.27886807 + t * (
                                        t * (1.48851587 + t * (0.17087277 * t - 0.82215223)) - 1.13520398
                                    )
                                ) - 0.18628806
                            )
                        )
                    )
                )
            )
            return if (x >= 0.0) 1.0 - r else r - 1.0
        }
    }
}

class MulberryPrng(seed: Long) {
    private var state: UInt = if (seed.toUInt() == 0u) 2654435769u else seed.toUInt()

    fun nextDouble(): Double {
        state += 1831565813u
        var t = state.toInt()
        t = (t xor (t ushr 15)) * (1 or t)
        t = t xor (t + (t xor (t ushr 7)) * (61 or t))
        val u = (t xor (t ushr 14)).toUInt()
        return u.toDouble() / 4294967296.0
    }
}

object MithiProsodyDecoder {
    fun buildHeads(meta: MithiMetaJson, depthJson: DepthJsonMeta, bin: ByteArray): List<DepthHead> {
        val grouped = HashMap<String, MutableMap<String, DepthTensorMeta>>()
        for (tensor in depthJson.tensors) {
            grouped.getOrPut(tensor.name) { HashMap() }[tensor.part] = tensor
        }
        return meta.names.indices.map { k ->
            DepthHead(
                w1 = DepthMatrix(bin, grouped.getValue("w1_$k")),
                b1 = DepthMatrix(bin, grouped.getValue("b1_$k")),
                w2 = DepthMatrix(bin, grouped.getValue("w2_$k")),
                b2 = DepthMatrix(bin, grouped.getValue("b2_$k")),
                emb = DepthMatrix(bin, grouped.getValue("emb_$k"))
            )
        }
    }

    fun sampleLogits(logits: FloatArray, temp: Float, rand: MulberryPrng): Int {
        var best = 0
        for (i in 1 until logits.size) {
            if (logits[i] > logits[best]) best = i
        }
        if (temp <= 0f) return best

        val probs = DoubleArray(logits.size)
        var z = 0.0
        val maxVal = logits[best].toDouble()
        val tempD = temp.toDouble()
        for (i in logits.indices) {
            val p = exp((logits[i].toDouble() - maxVal) / tempD)
            probs[i] = p
            z += p
        }
        var u = rand.nextDouble() * z
        for (i in probs.indices) {
            u -= probs[i]
            if (u <= 0.0) return i
        }
        return probs.lastIndex
    }

    data class DecodedProsody(val f0: FloatArray, val en: FloatArray)

    fun decode(meta: MithiMetaJson, dur: IntArray, rows: List<IntArray>): DecodedProsody {
        val totalFrames = dur.sum()
        val n = 2 * totalFrames
        val f0 = FloatArray(n)
        val en = FloatArray(n)

        var s = 0
        val pitchPoints = FloatArray(meta.kPitch)
        val enPoints = FloatArray(3)
        for (t in dur.indices) {
            val d = dur[t]
            if (d <= 0) continue
            val a = 2 * s
            val b = 2 * (s + d)
            s += d
            val r = rows[t]

            enPoints[0] = meta.eLo + meta.eStep * r[9]
            enPoints[1] = meta.eLo + meta.eStep * r[10]
            enPoints[2] = meta.eLo + meta.eStep * r[11]
            interp(enPoints, b - a, en, a)

            var hasUnvoiced = false
            for (i in 0 until meta.kPitch) {
                val pVal = r[4 + i]
                if (pVal == meta.pitchNone) {
                    hasUnvoiced = true
                    break
                }
                pitchPoints[i] = meta.stLo + meta.stStep * pVal
            }
            if (hasUnvoiced) continue

            val v0 = a + minOf(r[2], b - a)
            val v1 = b - minOf(r[3], b - a)
            if (v1 > v0) {
                val st = FloatArray(v1 - v0)
                interp(pitchPoints, st.size, st, 0)
                for (x in st.indices) {
                    f0[v0 + x] = (100.0 * 2.0.pow(st[x].toDouble() / 12.0)).toFloat()
                }
            }
        }
        return DecodedProsody(f0, en)
    }

    private fun interp(pts: FloatArray, len: Int, out: FloatArray, off: Int) {
        val k = pts.size
        for (x in 0 until len) {
            val pos = (x + 0.5f) * k / len - 0.5f
            val v = when {
                pos <= 0f -> pts[0]
                pos >= k - 1 -> pts[k - 1]
                else -> {
                    val j = pos.toInt()
                    val frac = pos - j
                    pts[j] * (1f - frac) + pts[j + 1] * frac
                }
            }
            out[off + x] = v
        }
    }
}
