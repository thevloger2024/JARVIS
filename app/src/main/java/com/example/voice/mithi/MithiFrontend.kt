package com.example.voice.mithi

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.text.Normalizer
import java.util.Locale

data class MithiPieceInput(
    val text: String,
    val normText: String,
    val phonemes: String,
    val ids: LongArray,
    val words: List<String>,
    val wordCharIds: LongArray,
    val wordCount: Int,
    val maxWordChars: Int,
    val tokenWordIdx: IntArray,
    val hasWordMask: BooleanArray,
    val langCode: String,
    val writerLangIndex: Long
)

/**
 * Coordinates Mithi Tiny v1 text normalization, multilingual Hindi/English/Hinglish G2P,
 * `vocab.json` phoneme-to-ID encoding, `word_encoder.onnx` character grid creation, and
 * 400-phoneme sentence chunking matching `mithi_tts/frontend.py` & `engine.mjs`.
 */
class MithiFrontend(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val englishG2p = MithiEnglishG2p(context)

    val meta: MithiMetaJson by lazy {
        val raw = context.assets.open("${MithiContract.ASSET_BASE_DIR}/onnx/mithi.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        json.decodeFromString<MithiMetaJson>(raw)
    }

    private val styleVectorsBySpeaker: Map<String, FloatArray> by lazy {
        val raw = context.assets.open("${MithiContract.ASSET_BASE_DIR}/onnx/voices.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = json.parseToJsonElement(raw).jsonObject
        val out = LinkedHashMap<String, FloatArray>(root.size)
        for ((speaker, value) in root) {
            val list = kotlinx.serialization.json.Json.decodeFromString<List<Float>>(value.toString())
            require(list.size >= 128) { "Speaker '$speaker' style vector must have >= 128 floats, got ${list.size}" }
            out[speaker.lowercase(Locale.US)] = FloatArray(128) { idx -> list[idx] }
        }
        out
    }

    fun availableSpeakers(): Set<String> = styleVectorsBySpeaker.keys

    fun styleVectorFor(speakerName: String): FloatArray {
        val key = speakerName.lowercase(Locale.US)
        return styleVectorsBySpeaker[key]
            ?: error("Missing speaker '$speakerName' in voices.json (available: ${styleVectorsBySpeaker.keys.sorted()})")
    }

    val satvikStyleVector: FloatArray
        get() = styleVectorFor(MithiContract.SPEAKER_NAME)

    val vocab: Map<Char, Int> by lazy {
        val raw = context.assets.open("${MithiContract.ASSET_BASE_DIR}/frontend/vocab.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val obj = json.parseToJsonElement(raw).jsonObject
        val map = HashMap<Char, Int>(obj.size + 4)
        for ((k, v) in obj) {
            if (k.length == 1) {
                map[k[0]] = v.jsonPrimitive.content.toInt()
            }
        }
        map['⁂'] = meta.breathId
        map
    }

    private val wordCharLookup: Map<Char, Long> by lazy {
        val chars = meta.wordEncoder?.chars.orEmpty()
        val map = HashMap<Char, Long>(chars.size * 2)
        for (i in chars.indices) {
            val s = chars[i]
            if (s.length == 1) {
                map[s[0]] = (i + 2).toLong()
            }
        }
        map
    }

    private val pauseIdSet: Set<Int> by lazy { meta.pauseIds.toSet() }
    private val punctCharSet = setOf(',', '.', '!', '?', ';', ':', '—', '…', '"', '“', '”', '(', ')')
    private val punctIdSet: Set<Int> by lazy {
        punctCharSet.mapNotNull { vocab[it] }.toSet()
    }
    private val spaceId: Int by lazy { vocab[' '] ?: 16 }

    fun resolveMithiLang(appLanguageTag: String, text: String): String {
        return when (appLanguageTag.lowercase(Locale.US)) {
            "hi-in", "hi", "hindi" -> "hi"
            "en-in", "en", "english" -> "en"
            "hinglish", "hi-latn-in" -> "hi"
            else -> {
                val hasDevanagari = text.any { it in '\u0900'..'\u097F' }
                if (hasDevanagari || looksLikeHinglish(text)) "hi" else "en"
            }
        }
    }

    fun splitIntoPieces(rawText: String, appLanguageTag: String, maxPhonemes: Int = meta.inference.maxPhonemesPerPiece): List<MithiPieceInput> {
        val compact = rawText.replace(Regex("\\s+"), " ").trim()
        if (compact.isEmpty()) return emptyList()

        val rawSentences = compact.split(Regex("(?<=[.!?।॥])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(compact) }

        val segments = mutableListOf<String>()
        for (sentence in rawSentences) {
            val whole = buildPiece(sentence, appLanguageTag)
            if (whole.phonemes.length <= maxPhonemes) {
                segments.add(sentence)
                continue
            }
            // Split long sentence further at comma/semicolon/colon pauses, then word boundaries
            val subPieces = sentence.split(Regex("(?<=[,;:])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
            var current = ""
            for (sub in subPieces) {
                val candidate = if (current.isEmpty()) sub else "$current $sub"
                if (current.isNotEmpty() && buildPiece(candidate, appLanguageTag).phonemes.length > maxPhonemes) {
                    segments.add(current)
                    current = sub
                } else {
                    current = candidate
                }
            }
            if (current.isNotEmpty()) {
                if (buildPiece(current, appLanguageTag).phonemes.length <= maxPhonemes) {
                    segments.add(current)
                } else {
                    // Word-level fallback guarantee so NO piece ever exceeds maxPhonemes
                    val words = current.split(' ')
                    var chunk = ""
                    for (w in words) {
                        val cand = if (chunk.isEmpty()) w else "$chunk $w"
                        if (chunk.isNotEmpty() && buildPiece(cand, appLanguageTag).phonemes.length > maxPhonemes) {
                            segments.add(chunk)
                            chunk = w
                        } else {
                            chunk = cand
                        }
                    }
                    if (chunk.isNotEmpty()) segments.add(chunk)
                }
            }
        }
        return segments.map { buildPiece(it, appLanguageTag) }.filter { it.ids.size > 2 }
    }

    fun buildPiece(text: String, appLanguageTag: String): MithiPieceInput {
        val mithiLang = resolveMithiLang(appLanguageTag, text)
        val norm = MithiTextNormalizer.normalizeForSynthesis(text, mithiLang)
        val phonemeStr = phonemize(text, norm, mithiLang, isHinglishHint = appLanguageTag.lowercase(Locale.US) in setOf("hinglish", "hi-latn-in", "auto"))

        val idsList = ArrayList<Long>(phonemeStr.length + 2)
        idsList.add(0L)
        for (ch in phonemeStr) {
            vocab[ch]?.let { idsList.add(it.toLong()) }
        }
        idsList.add(0L)
        val ids = idsList.toLongArray()

        val words = MithiTextNormalizer.wordsOf(text, norm)
        val tokWord = computeTokenWords(ids)
        val hasWordMask = BooleanArray(ids.size) { idx -> tokWord[idx] >= 0 }

        // Encode word characters for word_encoder.onnx [1, W, C] when wordEncoder metadata is present
        val weMeta = meta.wordEncoder
        val wCount = words.size
        val encodedWords = ArrayList<LongArray>(wCount)
        var maxChars = 1
        val weMaxChars = weMeta?.maxChars ?: 24
        val weUnk = (weMeta?.unk ?: 1).toLong()
        val wePad = (weMeta?.pad ?: 0).toLong()
        for (w in words) {
            val nfc = Normalizer.normalize(w, Normalizer.Form.NFC)
            val len = minOf(nfc.length, weMaxChars)
            val arr = if (len == 0) {
                longArrayOf(weUnk)
            } else {
                LongArray(len) { j -> wordCharLookup[nfc[j]] ?: weUnk }
            }
            if (arr.size > maxChars) maxChars = arr.size
            encodedWords.add(arr)
        }
        val flatWordChars = LongArray(wCount * maxChars) { wePad }
        for (wIdx in encodedWords.indices) {
            val row = encodedWords[wIdx]
            for (cIdx in row.indices) {
                flatWordChars[wIdx * maxChars + cIdx] = row[cIdx]
            }
        }

        val langIdx = meta.writerLangs.indexOf(mithiLang).let { if (it >= 0) it.toLong() else 0L }

        return MithiPieceInput(
            text = text,
            normText = norm,
            phonemes = phonemeStr,
            ids = ids,
            words = words,
            wordCharIds = flatWordChars,
            wordCount = wCount,
            maxWordChars = maxChars,
            tokenWordIdx = tokWord,
            hasWordMask = hasWordMask,
            langCode = mithiLang,
            writerLangIndex = langIdx
        )
    }

    private fun phonemize(originalText: String, normText: String, lang: String, isHinglishHint: Boolean): String {
        var t = if (lang == "hi") MithiTextNormalizer.restoreNukta(originalText, normText) else normText
        if (lang == "hi") t = MithiTextNormalizer.fixMatras(t)
        t = t.replace("।", ".").replace("॥", ".").replace(Regex("(?<=\\w)-(?=\\w)"), " ")

        val sb = StringBuilder()
        val splitPunct = Regex("([,.!?;:—…\"“”()])")
        val latinTokenRegex = Regex("[A-Za-z][A-Za-z']*")

        for (piece in MithiTextNormalizer.splitKeepingDelimiter(t, splitPunct)) {
            if (piece.isEmpty()) continue
            if (piece.length == 1 && piece[0] in punctCharSet) {
                while (sb.isNotEmpty() && sb.last() == ' ') sb.deleteCharAt(sb.length - 1)
                sb.append(piece).append(' ')
                continue
            }

            // Segment Devanagari vs Latin runs smoothly
            val subTokens = piece.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            val mapped = ArrayList<String>(subTokens.size)
            for (tok in subTokens) {
                val ps = when {
                    tok.any { it in '\u0900'..'\u097F' } -> MithiHindiG2p.phonemizeDevanagariRun(tok)
                    latinTokenRegex.matches(tok) -> {
                        val lower = tok.lowercase(Locale.US).replace("'", "")
                        if ((lang == "hi" || isHinglishHint) && MithiHindiG2p.HINGLISH_LEXICON.containsKey(lower)) {
                            MithiHindiG2p.phonemizeRomanHinglishWord(tok)
                        } else {
                            englishG2p.phonemize(tok)
                        }
                    }
                    else -> MithiHindiG2p.phonemizeDevanagariRun(tok).ifBlank { englishG2p.phonemize(tok) }
                }
                if (ps.isNotBlank()) mapped.add(ps.trim())
            }
            if (mapped.isNotEmpty()) {
                sb.append(mapped.joinToString(" ")).append(' ')
            }
        }

        var out = sb.toString().replace(Regex("\\s+"), " ").trim()
        out = out.replace("ɭ", "l").replace("ʉ", "u").replace("̩", "").replace("+", "")

        val filtered = StringBuilder(out.length)
        for (ch in out) {
            if (vocab.containsKey(ch)) filtered.append(ch)
        }
        return filtered.toString().trim()
    }

    private fun computeTokenWords(ids: LongArray): IntArray {
        val out = IntArray(ids.size)
        var w = -1
        var inWord = false
        var last = -1
        for (k in ids.indices) {
            val t = ids[k].toInt()
            if (k == 0 || k == ids.lastIndex || t == spaceId) {
                out[k] = -1
                inWord = false
            } else if (t == meta.breathId || t in punctIdSet) {
                out[k] = last
            } else {
                if (!inWord) {
                    w++
                    inWord = true
                }
                out[k] = w
                last = w
            }
        }
        return out
    }

    private fun looksLikeHinglish(text: String): Boolean {
        val tokens = text.lowercase(Locale.US).split(Regex("[^a-z]+")).filter { it.isNotEmpty() }
        val hits = tokens.count { it in MithiHindiG2p.HINGLISH_LEXICON }
        return hits >= 1 && (hits >= 2 || tokens.size <= 4)
    }
}
