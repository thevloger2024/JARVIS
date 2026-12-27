package com.example.voice.mithi

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import java.io.InputStreamReader
import java.util.Locale

/**
 * Pure-Kotlin Misaki English G2P backed by bundled Apache-2.0 `us_gold.json.gz`,
 * `us_silver.json.gz`, `en_tok.json`, and `en_tags.json`, plus a rule-based OOV
 * English grapheme-to-Kokoro-IPA fallback (no GPL espeak-ng binary).
 */
class MithiEnglishG2p(private val context: Context) {

    private sealed interface LexEntry {
        data class Simple(val phonemes: String) : LexEntry
        data class Tagged(val byTag: Map<String, String?>) : LexEntry
    }

    private class LoadedData(
        val prefixRe: Regex,
        val suffixRe: Regex,
        val infixRe: Regex,
        val urlRe: Regex,
        val tokRules: Map<String, List<String>>,
        val tagsLex: Map<String, String>,
        val golds: Map<String, LexEntry>,
        val silvers: Map<String, LexEntry>
    )

    @Volatile
    private var loaded: LoadedData? = null
    private val loadLock = Any()

    private fun ensureLoaded(): LoadedData {
        loaded?.let { return it }
        synchronized(loadLock) {
            loaded?.let { return it }
            val data = loadAll()
            loaded = data
            return data
        }
    }

    private fun loadAll(): LoadedData {
        val base = MithiContract.ASSET_BASE_DIR + "/frontend"

        var prefixStr = "^$"
        var suffixStr = "^$"
        var infixStr = "^$"
        var urlStr = "^$"
        val tokRules = HashMap<String, List<String>>(1200)
        context.assets.open("$base/en_tok.json").use { stream ->
            JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "prefix" -> prefixStr = reader.nextString()
                        "suffix" -> suffixStr = reader.nextString()
                        "infix" -> infixStr = reader.nextString()
                        "url" -> urlStr = reader.nextString()
                        "rules" -> {
                            reader.beginObject()
                            while (reader.hasNext()) {
                                val k = reader.nextName()
                                val list = mutableListOf<String>()
                                reader.beginArray()
                                while (reader.hasNext()) list.add(reader.nextString())
                                reader.endArray()
                                tokRules[k] = list
                            }
                            reader.endObject()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }

        val tagsLex = HashMap<String, String>(4500)
        context.assets.open("$base/en_tags.json").use { stream ->
            JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    tagsLex[reader.nextName()] = reader.nextString()
                }
                reader.endObject()
            }
        }

        val golds = loadJsonDict("$base/us_gold.json", 120_000)
        val silvers = loadJsonDict("$base/us_silver.json", 120_000)

        return LoadedData(
            prefixRe = compilePythonRegex(prefixStr),
            suffixRe = compilePythonRegex(suffixStr),
            infixRe = compilePythonRegex(infixStr),
            urlRe = compilePythonRegex(urlStr),
            tokRules = tokRules,
            tagsLex = tagsLex,
            golds = golds,
            silvers = silvers
        )
    }

    private fun compilePythonRegex(pattern: String): Regex {
        val javaPattern = Regex("""\\U([0-9a-fA-F]{8})""").replace(pattern) { match ->
            "\\x{" + match.groupValues[1].trimStart('0').ifEmpty { "0" } + "}"
        }
        return Regex(javaPattern)
    }

    private fun loadJsonDict(assetPath: String, capacityHint: Int): Map<String, LexEntry> {
        val rawMap = HashMap<String, LexEntry>(capacityHint)
        context.assets.open(assetPath).buffered(32 * 1024).use { stream ->
            JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    val key = reader.nextName()
                    if (reader.peek() == JsonToken.STRING) {
                        rawMap[key] = LexEntry.Simple(reader.nextString())
                    } else {
                        reader.beginObject()
                        val sub = HashMap<String, String?>(4)
                        while (reader.hasNext()) {
                            val tag = reader.nextName()
                            if (reader.peek() == JsonToken.NULL) {
                                reader.nextNull()
                                sub[tag] = null
                            } else {
                                sub[tag] = reader.nextString()
                            }
                        }
                        reader.endObject()
                        rawMap[key] = LexEntry.Tagged(sub)
                    }
                }
                reader.endObject()
            }
        }
        // Grow capitalized variants identically to misaki.en.Lexicon.grow_dictionary
        val grown = HashMap<String, LexEntry>(rawMap.size + rawMap.size / 3)
        for ((k, v) in rawMap) {
            if (k.length < 2) continue
            val low = k.lowercase(Locale.US)
            val cap = low.replaceFirstChar { it.uppercaseChar() }
            if (k == low && k != cap && !rawMap.containsKey(cap)) {
                grown[cap] = v
            } else if (k == cap && !rawMap.containsKey(low)) {
                grown[low] = v
            }
        }
        grown.putAll(rawMap)
        return grown
    }

    fun phonemize(text: String): String {
        val d = ensureLoaded()
        val rawWords = tokenizeSpacy(text.trim(), d)
        if (rawWords.isEmpty()) return ""
        val tags = rawWords.map { (w, _) ->
            when {
                w.isBlank() -> "_SP"
                else -> FUNC_TAGS[w] ?: d.tagsLex[w] ?: if (w == w.uppercase(Locale.US) && w.length >= 2) "NNP" else "NN"
            }
        }

        val out = StringBuilder()
        for (i in rawWords.indices) {
            val (word, ws) = rawWords[i]
            val tag = tags[i]
            if (tag == "_SP") continue

            val futureVowel = lookAheadVowel(rawWords, tags, i + 1, d)
            val ps = phonemizeWord(word, tag, futureVowel, d)
            if (ps.isNotEmpty()) {
                if (out.isNotEmpty() && !out.last().isWhitespace()) {
                    // Attach punctuation cleanly, space between words
                }
                out.append(ps)
                if (ws.isNotEmpty() || i < rawWords.lastIndex) {
                    out.append(' ')
                }
            }
        }
        return out.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun tokenizeSpacy(text: String, d: LoadedData): List<Pair<String, String>> {
        val out = mutableListOf<Pair<String, String>>()
        val parts = text.split(' ')
        for (i in parts.indices) {
            val part = parts[i]
            if (part.isEmpty()) {
                if (out.isNotEmpty() && out.last().second == " ") {
                    out.add(" " to "")
                } else if (out.isNotEmpty()) {
                    out[out.lastIndex] = out.last().first to " "
                }
                continue
            }
            val toks = substringTokens(part, d)
            for (j in toks.indices) {
                val trailingWs = if (j == toks.lastIndex && i < parts.lastIndex) " " else ""
                out.add(toks[j] to trailingWs)
            }
        }
        return out
    }

    private fun substringTokens(input: String, d: LoadedData): List<String> {
        var s = input
        val tokens = mutableListOf<String>()
        val suffixes = mutableListOf<String>()
        while (s.isNotEmpty()) {
            d.tokRules[s]?.let {
                tokens.addAll(it)
                s = ""
                continue
            }
            while (d.prefixRe.containsMatchIn(s) || d.suffixRe.containsMatchIn(s)) {
                val ruleMatch = d.tokRules[s]
                if (ruleMatch != null) {
                    tokens.addAll(ruleMatch)
                    s = ""
                    break
                }
                val pm = d.prefixRe.find(s)
                if (pm != null && pm.range.first == 0 && pm.range.last + 1 > 0) {
                    val split = pm.range.last + 1
                    tokens.add(s.substring(0, split))
                    s = s.substring(split)
                    if (d.tokRules.containsKey(s)) continue
                }
                val sm = d.suffixRe.find(s)
                if (sm != null && sm.range.first < s.length && sm.range.last == s.lastIndex) {
                    val split = sm.range.first
                    suffixes.add(s.substring(split))
                    s = s.substring(0, split)
                } else if (pm == null || pm.range.first != 0) {
                    break
                }
            }
            if (s.isEmpty()) continue
            if (d.urlRe.matches(s)) {
                tokens.add(s)
            } else if (d.tokRules.containsKey(s)) {
                tokens.addAll(d.tokRules.getValue(s))
            } else {
                val infixes = d.infixRe.findAll(s).toList()
                if (infixes.isNotEmpty()) {
                    var offset = 0
                    for (m in infixes) {
                        if (offset == 0 && m.range.first == 0) continue
                        if (m.range.first > offset) tokens.add(s.substring(offset, m.range.first))
                        if (m.range.last + 1 > m.range.first) tokens.add(s.substring(m.range.first, m.range.last + 1))
                        offset = m.range.last + 1
                    }
                    if (offset < s.length) tokens.add(s.substring(offset))
                } else {
                    tokens.add(s)
                }
            }
            s = ""
        }
        return tokens + suffixes.reversed()
    }

    private fun lookAheadVowel(
        words: List<Pair<String, String>>,
        tags: List<String>,
        startIdx: Int,
        d: LoadedData
    ): Boolean? {
        for (k in startIdx until words.size) {
            val w = words[k].first
            if (w.isBlank()) continue
            val ps = lookupRaw(w, tags[k], d) ?: oovFallback(w)
            val first = ps.firstOrNull { it != 'ˈ' && it != 'ˌ' } ?: return null
            return first in US_VOWELS
        }
        return null
    }

    private fun phonemizeWord(word: String, tag: String, futureVowel: Boolean?, d: LoadedData): String {
        if (word in PUNCTS) return word
        if (word.all { !it.isLetterOrDigit() }) return ""

        specialCase(word, tag, futureVowel)?.let { return it }

        var w = word
        val wl = w.lowercase(Locale.US)
        if (w.length > 1 && w.replace("'", "").all { it.isLetter() } && w != wl &&
            (tag != "NNP" || w.length > 7) &&
            !isKnown(w, tag, d) &&
            (w == w.uppercase(Locale.US) || w.substring(1) == w.substring(1).lowercase(Locale.US)) &&
            (isKnown(wl, tag, d) || stemS(wl, tag, d) != null || stemEd(wl, tag, d) != null || stemIng(wl, tag, d) != null)
        ) {
            w = wl
        }

        lookup(w, tag, futureVowel, d)?.let { return it }
        if (w.endsWith("s'") && isKnown(w.dropLast(2) + "'s", tag, d)) {
            lookup(w.dropLast(2) + "'s", tag, futureVowel, d)?.let { return it }
        }
        if (w.endsWith("'") && isKnown(w.dropLast(1), tag, d)) {
            lookup(w.dropLast(1), tag, futureVowel, d)?.let { return it }
        }
        stemS(w, tag, d)?.let { return it }
        stemEd(w, tag, d)?.let { return it }
        stemIng(w, tag, d)?.let { return it }

        // Known acronyms like CPU/USB/API if short uppercase
        if (w.length in 2..4 && w == w.uppercase(Locale.US) && w.all { it.isLetter() } && w !in COMMON_ALLCAPS_WORDS) {
            val spelled = w.mapNotNull { ch -> lookup(ch.toString(), "NNP", null, d) }
            if (spelled.size == w.length) {
                return applyPrimaryOnLast(spelled.joinToString(""))
            }
        }

        return oovFallback(w)
    }

    private fun specialCase(word: String, tag: String, futureVowel: Boolean?): String? {
        return when (word) {
            "the", "The" -> if (futureVowel == true) "ði" else "ðə"
            "a", "A" -> if (tag == "DT") "ə" else null
            "an", "An" -> "æn"
            "I" -> "I"
            "to", "To" -> when (futureVowel) {
                null -> "tˈu"
                false -> "tə"
                true -> "tʊ"
            }
            "&" -> "ænd"
            "@" -> "æt"
            "%" -> "pəɹsˈɛnt"
            else -> null
        }
    }

    private fun isKnown(word: String, tag: String, d: LoadedData): Boolean {
        val entry = d.golds[word] ?: d.silvers[word] ?: return false
        return resolveEntry(entry, tag) != null
    }

    private fun lookupRaw(word: String, tag: String, d: LoadedData): String? {
        d.golds[word]?.let { resolveEntry(it, tag)?.let { p -> return p } }
        d.silvers[word]?.let { resolveEntry(it, tag)?.let { p -> return p } }
        return null
    }

    private fun lookup(word: String, tag: String, futureVowel: Boolean?, d: LoadedData): String? {
        var ps = lookupRaw(word, tag, d) ?: return null
        if (word.equals("the", ignoreCase = true) && futureVowel == true) ps = "ði"
        return ps
    }

    private fun resolveEntry(entry: LexEntry, tag: String): String? {
        return when (entry) {
            is LexEntry.Simple -> entry.phonemes
            is LexEntry.Tagged -> {
                val parentTag = tag.take(2)
                val mappedParent = when {
                    tag.startsWith("VB") -> "VERB"
                    tag.startsWith("NN") -> "NOUN"
                    tag.startsWith("JJ") -> "ADJ"
                    tag.startsWith("RB") -> "ADV"
                    else -> parentTag
                }
                when {
                    entry.byTag.containsKey(tag) -> entry.byTag[tag]
                    entry.byTag.containsKey(mappedParent) -> entry.byTag[mappedParent]
                    else -> entry.byTag["DEFAULT"]
                }
            }
        }
    }

    private fun stemS(word: String, tag: String, d: LoadedData): String? {
        if (word.length < 3 || !word.endsWith('s')) return null
        val stem = when {
            !word.endsWith("ss") && isKnown(word.dropLast(1), tag, d) -> word.dropLast(1)
            (word.endsWith("'s") || (word.length > 4 && word.endsWith("es") && !word.endsWith("ies"))) &&
                isKnown(word.dropLast(2), tag, d) -> word.dropLast(2)
            word.length > 4 && word.endsWith("ies") && isKnown(word.dropLast(3) + "y", tag, d) ->
                word.dropLast(3) + "y"
            else -> return null
        }
        val base = lookup(stem, tag, null, d) ?: return null
        return appendS(base)
    }

    private fun appendS(stem: String): String {
        if (stem.isEmpty()) return stem
        return when (stem.last()) {
            in "ptkfθ" -> stem + "s"
            in "szʃʒʧʤ" -> stem + "ᵻz"
            else -> stem + "z"
        }
    }

    private fun stemEd(word: String, tag: String, d: LoadedData): String? {
        if (word.length < 4 || !word.endsWith('d')) return null
        val stem = when {
            !word.endsWith("dd") && isKnown(word.dropLast(1), tag, d) -> word.dropLast(1)
            word.length > 4 && word.endsWith("ed") && !word.endsWith("eed") && isKnown(word.dropLast(2), tag, d) ->
                word.dropLast(2)
            else -> return null
        }
        val base = lookup(stem, tag, null, d) ?: return null
        return when {
            base.isEmpty() -> base
            base.last() in "pkfθʃsʧ" -> base + "t"
            base.last() == 'd' -> base + "ᵻd"
            base.last() != 't' -> base + "d"
            base.length >= 2 && base[base.length - 2] in US_TAUS -> base.dropLast(1) + "ɾᵻd"
            else -> base + "ᵻd"
        }
    }

    private fun stemIng(word: String, tag: String, d: LoadedData): String? {
        if (word.length < 5 || !word.endsWith("ing")) return null
        val stem = when {
            word.length > 5 && isKnown(word.dropLast(3), tag, d) -> word.dropLast(3)
            isKnown(word.dropLast(3) + "e", tag, d) -> word.dropLast(3) + "e"
            word.length > 5 && DOUBLE_C_ING.containsMatchIn(word) && isKnown(word.dropLast(4), tag, d) ->
                word.dropLast(4)
            else -> return null
        }
        val base = lookup(stem, tag, null, d) ?: return null
        return if (base.length > 1 && base.last() == 't' && base[base.length - 2] in US_TAUS) {
            base.dropLast(1) + "ɾɪŋ"
        } else {
            base + "ɪŋ"
        }
    }

    private fun applyPrimaryOnLast(ps: String): String {
        val clean = ps.replace("ˈ", "").replace("ˌ", "")
        val idx = clean.indexOfFirst { it in US_VOWELS }
        return if (idx >= 0) clean.substring(0, idx) + "ˈ" + clean.substring(idx) else clean
    }

    /**
     * Rule-based English G2P fallback for domain-specific / proper words absent from
     * us_gold/us_silver (e.g., JARVIS -> ʤˈɑɹvɪs, MARK -> mˈɑɹk, MITHI -> mˈɪθi).
     */
    internal fun oovFallback(rawWord: String): String {
        val w = rawWord.lowercase(Locale.US).replace(Regex("[^a-z]"), "")
        if (w.isEmpty()) return ""
        ENGLISH_PROPER_OVERRIDES[w]?.let { return it }

        val sb = StringBuilder()
        var i = 0
        while (i < w.length) {
            val rest = w.substring(i)
            when {
                rest.startsWith("tion") -> { sb.append("ʃən"); i += 4 }
                rest.startsWith("sion") -> { sb.append("ʒən"); i += 4 }
                rest.startsWith("ar") && (i + 2 == w.length || w[i + 2] !in EN_VOWEL_LETTERS) -> {
                    sb.append("ɑɹ"); i += 2
                }
                rest.startsWith("or") && (i + 2 == w.length || w[i + 2] !in EN_VOWEL_LETTERS) -> {
                    sb.append("ɔɹ"); i += 2
                }
                rest.startsWith("er") && i + 2 == w.length -> { sb.append("ɚ"); i += 2 }
                rest.startsWith("ir") && (i + 2 == w.length || w[i + 2] !in EN_VOWEL_LETTERS) -> {
                    sb.append("ɜɹ"); i += 2
                }
                rest.startsWith("ur") && (i + 2 == w.length || w[i + 2] !in EN_VOWEL_LETTERS) -> {
                    sb.append("ɜɹ"); i += 2
                }
                rest.startsWith("ch") -> { sb.append("ʧ"); i += 2 }
                rest.startsWith("sh") -> { sb.append("ʃ"); i += 2 }
                rest.startsWith("th") -> { sb.append("θ"); i += 2 }
                rest.startsWith("ph") -> { sb.append("f"); i += 2 }
                rest.startsWith("ng") -> { sb.append("ŋ"); i += 2 }
                rest.startsWith("qu") -> { sb.append("kw"); i += 2 }
                rest.startsWith("ck") -> { sb.append("k"); i += 2 }
                rest.startsWith("ee") -> { sb.append("i"); i += 2 }
                rest.startsWith("oo") -> { sb.append("u"); i += 2 }
                rest.startsWith("ea") -> { sb.append("i"); i += 2 }
                rest.startsWith("ai") || rest.startsWith("ay") -> { sb.append("A"); i += 2 }
                rest.startsWith("oa") -> { sb.append("O"); i += 2 }
                rest.startsWith("ou") || rest.startsWith("ow") -> { sb.append("W"); i += 2 }
                rest.startsWith("oi") || rest.startsWith("oy") -> { sb.append("Y"); i += 2 }
                i == w.lastIndex && w[i] == 'e' && w.count { it in EN_VOWEL_LETTERS } > 1 -> { i += 1 }
                i == w.lastIndex && w[i] == 'y' -> { sb.append("i"); i += 1 }
                w[i] == 'c' && i + 1 < w.length && w[i + 1] in "eiy" -> { sb.append("s"); i += 1 }
                w[i] == 'g' && i + 1 < w.length && w[i + 1] in "eiy" -> { sb.append("ʤ"); i += 1 }
                w[i] == 'j' -> { sb.append("ʤ"); i += 1 }
                w[i] == 'r' -> { sb.append("ɹ"); i += 1 }
                w[i] == 'x' -> { sb.append("ks"); i += 1 }
                w[i] == 'y' -> { sb.append("j"); i += 1 }
                w[i] == 'q' -> { sb.append("k"); i += 1 }
                w[i] == 'c' -> { sb.append("k"); i += 1 }
                w[i] == 'a' -> { sb.append("æ"); i += 1 }
                w[i] == 'e' -> { sb.append("ɛ"); i += 1 }
                w[i] == 'i' -> { sb.append("ɪ"); i += 1 }
                w[i] == 'o' -> { sb.append("ɑ"); i += 1 }
                w[i] == 'u' -> { sb.append("ʌ"); i += 1 }
                else -> {
                    if (sb.isEmpty() || sb.last() != w[i]) sb.append(w[i])
                    i += 1
                }
            }
        }
        return applyPrimaryOnLast(sb.toString())
    }

    companion object {
        private val FUNC_TAGS = mapOf(
            "a" to "DT", "an" to "DT", "the" to "DT",
            "I" to "PRP", "in" to "IN", "to" to "TO", "by" to "IN"
        )
        private val COMMON_ALLCAPS_WORDS = setOf("JARVIS", "OK", "HI", "AM", "PM", "NO", "YES", "HELLO")
        private val PUNCTS = setOf(";", ":", ",", ".", "!", "?", "—", "…", "\"", "“", "”", "(", ")")
        private const val US_TAUS = "AIOWYiuæɑəɛɪɹʊʌ"
        private const val US_VOWELS = "AIOQWYaiuæɑɒɔəɛɜɪʊʌᵻ"
        private const val EN_VOWEL_LETTERS = "aeiou"
        private val DOUBLE_C_ING = Regex("([bcdgklmnprstvxz])\\1ing$|cking$")

        private val ENGLISH_PROPER_OVERRIDES = mapOf(
            "jarvis" to "ʤˈɑɹvɪs",
            "satvik" to "sˈɑtvɪk",
            "mithi" to "mˈɪθi",
            "hinglish" to "hˈɪŋɡlɪʃ",
            "keystore" to "kˈistˌɔɹ"
        )
    }
}
