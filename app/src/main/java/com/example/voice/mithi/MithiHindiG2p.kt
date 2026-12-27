package com.example.voice.mithi

import java.util.Locale

/**
 * Independent Apache-2.0 compatible native Kotlin Devanagari Hindi and Roman-Hinglish G2P
 * calibrated to Mithi Tiny v1's Kokoro-IPA phoneme inventory (`vocab.json`), without bundling
 * any GPL espeak-ng binary.
 */
object MithiHindiG2p {

    private val VIRAMA = '\u094D'
    private val NUKTA = '\u093C'
    private val ANUSVARA = '\u0902'
    private val CHANDRABINDU = '\u0901'
    private val VISARGA = '\u0903'

    private val INDEPENDENT_VOWELS = mapOf(
        'अ' to "ə", 'आ' to "aː", 'इ' to "ɪ", 'ई' to "iː",
        'उ' to "ʊ", 'ऊ' to "uː", 'ऋ' to "ɾɪ", 'ए' to "eː",
        'ऐ' to "ɛː", 'ऑ' to "ɔː", 'ऍ' to "ɛ", 'ओ' to "oː", 'औ' to "ɔː"
    )

    private val MATRAS = mapOf(
        'ा' to "aː", 'ि' to "ɪ", 'ी' to "iː",
        'ु' to "ʊ", 'ू' to "uː", 'ृ' to "ɾɪ", 'े' to "eː",
        'ै' to "ɛː", 'ॉ' to "ɔː", 'ॅ' to "ɛ", 'ो' to "oː", 'ौ' to "ɔː"
    )

    private val CONSONANTS = mapOf(
        'क' to "k", 'ख' to "kʰ", 'ग' to "ɡ", 'घ' to "ɡʰ", 'ङ' to "ŋ",
        'च' to "c", 'छ' to "cʰ", 'ज' to "ɟ", 'झ' to "ɟʰ", 'ञ' to "ɲ",
        'ट' to "ʈ", 'ठ' to "ʈʰ", 'ड' to "ɖ", 'ढ' to "ɖʰ", 'ण' to "ɳ",
        'त' to "t", 'थ' to "tʰ", 'द' to "d", 'ध' to "dʰ", 'न' to "n", 'ऩ' to "n",
        'प' to "p", 'फ' to "pʰ", 'ब' to "b", 'भ' to "bʰ", 'म' to "m",
        'य' to "j", 'र' to "ɾ", 'ऱ' to "ɾ", 'ल' to "l", 'ळ' to "l", 'व' to "ʋ",
        'श' to "ʃ", 'ष' to "ʂ", 'स' to "s", 'ह' to "h"
    )

    private val PRECOMPOSED_NUKTA = mapOf(
        '\u0958' to "q", '\u0959' to "x", '\u095A' to "ɣ", '\u095B' to "z",
        '\u095C' to "ɽ", '\u095D' to "ɽʰ", '\u095E' to "f", '\u095F' to "j"
    )

    private val NUKTA_COMBINATIONS = mapOf(
        'क' to "q", 'ख' to "x", 'ग' to "ɣ", 'ज' to "z",
        'ड' to "ɽ", 'ढ' to "ɽʰ", 'फ' to "f", 'य' to "j"
    )

    private val SPECIAL_HINDI_WORDS = mapOf(
        "मैं" to "mˈɛ̃",
        "हूँ" to "hˈũ",
        "हूं" to "hˈũ",
        "है" to "hˈɛː",
        "हैं" to "hˈɛ̃",
        "और" to "ˈɔːɾ",
        "यह" to "jˈeː",
        "वह" to "ʋˈoː",
        "नमस्ते" to "nəmˈəsteː",
        "जार्विस" to "ɟˈaːɾʋɪs",
        "सहायता" to "səhˈaːjtaː",
        "तैयार" to "tɛːjˈaːɾ"
    )

    // Calibrated Roman-Hinglish lexicon emitting Mithi-compatible Kokoro IPA
    val HINGLISH_LEXICON: Map<String, String> = mapOf(
        "main" to "mˈɛ̃",
        "mein" to "mˈẽː",
        "hoon" to "hˈũ",
        "hun" to "hˈũ",
        "hai" to "hˈɛː",
        "hain" to "hˈɛ̃",
        "ho" to "hˈoː",
        "namaste" to "nəmˈəsteː",
        "namaskar" to "nəməskˈaːɾ",
        "aap" to "ˈaːp",
        "aapka" to "ˈaːpkaː",
        "aapke" to "ˈaːpkeː",
        "aapki" to "ˈaːpki",
        "sahayata" to "səhˈaːjtaː",
        "madad" to "mˈədəd",
        "ke" to "keː",
        "ki" to "ki",
        "ka" to "kaː",
        "ko" to "koː",
        "se" to "seː",
        "liye" to "lɪjˈeː",
        "taiyaar" to "tɛːjˈaːɾ",
        "taiyar" to "tɛːjˈaːɾ",
        "kya" to "kjˈaː",
        "kaise" to "kˈɛːseː",
        "kaisi" to "kˈɛːsi",
        "kitni" to "kˈɪtni",
        "kitna" to "kˈɪtnaː",
        "kitne" to "kˈɪtneː",
        "theek" to "ʈʰˈiːk",
        "thik" to "ʈʰˈiːk",
        "sab" to "sˈəb",
        "abhi" to "ˈəbʰi",
        "mera" to "mˈeːɾaː",
        "meri" to "mˈeːɾi",
        "mere" to "mˈeːɾeː",
        "tumhara" to "tʊmhˈaːɾaː",
        "hum" to "hˈəm",
        "hamara" to "həmˈaːɾaː",
        "nahi" to "nˈəhĩ",
        "nahin" to "nˈəhĩ",
        "haan" to "hˈãː",
        "han" to "hˈãː",
        "karo" to "kˈəɾoː",
        "karna" to "kˈəɾnaː",
        "kijiye" to "kˈiːɟɪjeː",
        "batao" to "bətˈaːoː",
        "sunao" to "sʊnˈaːoː",
        "samjhao" to "səmɟʰˈaːoː",
        "chalu" to "cˈaːlu",
        "band" to "bˈənd",
        "bhai" to "bʰˈaːi",
        "yaar" to "jˈaːɾ",
        "dost" to "dˈoːst",
        "shukriya" to "ʃˈʊkɾɪjaː",
        "dhanyawad" to "dʰənjəʋˈaːd",
        "dhanyavaad" to "dʰənjəʋˈaːd",
        "zaroor" to "zˈəɾuːɾ",
        "bilkul" to "bˈɪlkʊl",
        "aaj" to "ˈaːɟ",
        "kal" to "kˈəl",
        "ab" to "ˈəb",
        "aur" to "ˈɔːɾ",
        "par" to "pˈəɾ",
        "lekin" to "lˈeːkɪn",
        "agar" to "ˈəɡəɾ",
        "toh" to "toː",
        "bhi" to "bʰˈi",
        "hi" to "hi",
        "ek" to "ˈeːk",
        "do" to "dˈoː",
        "teen" to "tˈiːn",
        "chaar" to "cˈaːɾ",
        "paanch" to "pˈãːc",
        "paani" to "pˈaːni",
        "pani" to "pˈaːni",
        "khana" to "kʰˈaːnaː",
        "ghar" to "ɡʰˈəɾ",
        "samay" to "sˈəməj",
        "baat" to "bˈaːt",
        "kaam" to "kˈaːm",
        "accha" to "ˈəcʰːaː",
        "achha" to "ˈəcʰːaː",
        "bahut" to "bˈəhʊt",
        "jyada" to "ɟjˈaːdaː",
        "zyada" to "zjˈaːdaː",
        "kam" to "kˈəm",
        "chalta" to "cˈəltaː",
        "raha" to "ɾˈəhaː",
        "rahi" to "ɾˈəhi",
        "rahe" to "ɾˈəheː"
    )

    fun phonemizeDevanagariRun(run: String): String {
        val tokens = run.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return tokens.joinToString(" ") { phonemizeDevanagariWord(it) }
    }

    fun phonemizeDevanagariWord(word: String): String {
        val clean = word.filter { it in '\u0900'..'\u097F' }
        if (clean.isEmpty()) return ""
        SPECIAL_HINDI_WORDS[clean]?.let { return it }

        // Parse into orthographic akshara-like units: (consonantPhone?, hasExplicitVowelOrHalant, explicitVowelPhone, nasalSuffix)
        data class Unit(
            val onset: String,
            var vowel: String?,
            val hasHalant: Boolean,
            val explicitMatra: Boolean,
            val nasal: String,
            val visarga: Boolean
        )

        val units = mutableListOf<Unit>()
        var i = 0
        while (i < clean.length) {
            val ch = clean[i]
            val indep = INDEPENDENT_VOWELS[ch]
            if (indep != null) {
                i++
                var nasal = ""
                var vis = false
                if (i < clean.length && clean[i] == CHANDRABINDU) { nasal = "\u0303"; i++ }
                else if (i < clean.length && clean[i] == ANUSVARA) { nasal = "̃"; i++ }
                if (i < clean.length && clean[i] == VISARGA) { vis = true; i++ }
                units.add(Unit("", indep, hasHalant = false, explicitMatra = true, nasal = nasal, visarga = vis))
                continue
            }

            // Consonant or precomposed nukta
            val baseCons = when {
                PRECOMPOSED_NUKTA.containsKey(ch) -> {
                    i++
                    PRECOMPOSED_NUKTA.getValue(ch)
                }
                i + 1 < clean.length && clean[i + 1] == NUKTA && NUKTA_COMBINATIONS.containsKey(ch) -> {
                    i += 2
                    NUKTA_COMBINATIONS.getValue(ch)
                }
                i + 2 < clean.length && ch == 'क' && clean[i + 1] == VIRAMA && clean[i + 2] == 'ष' -> {
                    i += 3
                    "kʃ"
                }
                i + 2 < clean.length && ch == 'ज' && clean[i + 1] == VIRAMA && clean[i + 2] == 'ञ' -> {
                    i += 3
                    "ɡj"
                }
                i + 2 < clean.length && ch == 'त' && clean[i + 1] == VIRAMA && clean[i + 2] == 'र' -> {
                    i += 3
                    "tɾ"
                }
                i + 2 < clean.length && ch == 'श' && clean[i + 1] == VIRAMA && clean[i + 2] == 'र' -> {
                    i += 3
                    "ʃɾ"
                }
                CONSONANTS.containsKey(ch) -> {
                    i++
                    CONSONANTS.getValue(ch)
                }
                else -> {
                    i++
                    continue
                }
            }

            var hasHalant = false
            var explicitMatra = false
            var vowel: String? = null
            if (i < clean.length && clean[i] == VIRAMA) {
                hasHalant = true
                i++
            } else if (i < clean.length && MATRAS.containsKey(clean[i])) {
                vowel = MATRAS.getValue(clean[i])
                explicitMatra = true
                i++
            }

            var nasal = ""
            var vis = false
            if (i < clean.length && (clean[i] == CHANDRABINDU || clean[i] == ANUSVARA)) {
                nasal = if (clean[i] == CHANDRABINDU) "\u0303" else ANUSVARA_MARKER
                i++
            }
            if (i < clean.length && clean[i] == VISARGA) {
                vis = true
                i++
            }

            units.add(
                Unit(
                    onset = baseCons,
                    vowel = if (hasHalant) "" else vowel ?: "ə",
                    hasHalant = hasHalant,
                    explicitMatra = explicitMatra,
                    nasal = nasal,
                    visarga = vis
                )
            )
        }

        if (units.isEmpty()) return ""

        // Hindi schwa-deletion rule:
        // 1. Word-final inherent schwa deleted if preceded by an explicit syllable (except conjunct cluster)
        if (units.size >= 2) {
            val last = units.last()
            val prev = units[units.lastIndex - 1]
            if (!last.explicitMatra && !last.hasHalant && last.nasal.isEmpty() && last.onset.isNotEmpty() && !prev.hasHalant) {
                last.vowel = ""
            }
        }
        // 2. Medial inherent schwa deleted in V C_ə C V contexts when onset didn't follow halant
        for (idx in 1 until units.lastIndex) {
            val cur = units[idx]
            val prev = units[idx - 1]
            val next = units[idx + 1]
            if (!cur.explicitMatra && !cur.hasHalant && cur.nasal.isEmpty() &&
                cur.onset.isNotEmpty() && !prev.hasHalant && prev.vowel?.isNotEmpty() == true &&
                next.vowel?.isNotEmpty() == true
            ) {
                cur.vowel = ""
            }
        }

        // Resolve anusvara into homorganic nasal or vowel nasalization
        val phoneParts = ArrayList<Pair<String, String>>(units.size)
        for (idx in units.indices) {
            val u = units[idx]
            var v = u.vowel.orEmpty()
            // Word-final long iː / uː shorten slightly as in espeak hi
            if (idx == units.lastIndex && u.explicitMatra && (v == "iː" || v == "uː") && u.nasal.isEmpty()) {
                v = v.first().toString()
            }
            val nas = when (u.nasal) {
                "\u0303" -> "\u0303"
                ANUSVARA_MARKER -> {
                    val nextOnset = units.getOrNull(idx + 1)?.onset ?: ""
                    homorganicNasal(nextOnset, hasFollowingUnit = idx < units.lastIndex)
                }
                else -> ""
            }
            val tail = if (u.visarga && v.isNotEmpty()) "h$v" else ""
            phoneParts.add(u.onset to (v + nas + tail))
        }

        // Place primary stress ˈ on first heavy vowel syllable, else first vowel
        val stressIdx = findPrimaryStressUnit(units, phoneParts)
        val sb = StringBuilder()
        for (idx in phoneParts.indices) {
            val (c, v) = phoneParts[idx]
            sb.append(c)
            if (idx == stressIdx && v.isNotEmpty()) sb.append('ˈ')
            sb.append(v)
        }
        return sb.toString()
    }

    /**
     * Converts a Roman-script Hinglish word into Mithi-compatible Kokoro IPA.
     * Uses calibrated Hinglish vocabulary first, then phonetic Roman-Hindi rules.
     */
    fun phonemizeRomanHinglishWord(word: String): String {
        val lower = word.lowercase(Locale.US).replace(Regex("[^a-z]"), "")
        if (lower.isEmpty()) return ""
        HINGLISH_LEXICON[lower]?.let { return it }

        val sb = StringBuilder()
        var i = 0
        while (i < lower.length) {
            val rem = lower.substring(i)
            when {
                rem.startsWith("chh") -> { sb.append("cʰ"); i += 3 }
                rem.startsWith("ch") -> { sb.append("c"); i += 2 }
                rem.startsWith("sh") -> { sb.append("ʃ"); i += 2 }
                rem.startsWith("kh") -> { sb.append("kʰ"); i += 2 }
                rem.startsWith("gh") -> { sb.append("ɡʰ"); i += 2 }
                rem.startsWith("jh") -> { sb.append("ɟʰ"); i += 2 }
                rem.startsWith("th") -> { sb.append("tʰ"); i += 2 }
                rem.startsWith("dh") -> { sb.append("dʰ"); i += 2 }
                rem.startsWith("ph") -> { sb.append("pʰ"); i += 2 }
                rem.startsWith("bh") -> { sb.append("bʰ"); i += 2 }
                rem.startsWith("aa") -> { sb.append("aː"); i += 2 }
                rem.startsWith("ee") || rem.startsWith("ii") -> { sb.append("iː"); i += 2 }
                rem.startsWith("oo") || rem.startsWith("uu") -> { sb.append("uː"); i += 2 }
                rem.startsWith("ai") -> { sb.append("ɛː"); i += 2 }
                rem.startsWith("au") -> { sb.append("ɔː"); i += 2 }
                rem.startsWith("ei") -> { sb.append("eː"); i += 2 }
                rem.startsWith("oon") && i + 3 == lower.length -> { sb.append("ũ"); i += 3 }
                rem.startsWith("ain") && i + 3 == lower.length -> { sb.append("ɛ̃"); i += 3 }
                rem.startsWith("ng") -> { sb.append("ŋɡ"); i += 2 }
                lower[i] == 'a' -> { sb.append(if (i == lower.lastIndex) "aː" else "ə"); i++ }
                lower[i] == 'e' -> { sb.append("eː"); i++ }
                lower[i] == 'i' -> { sb.append(if (i == lower.lastIndex) "i" else "ɪ"); i++ }
                lower[i] == 'o' -> { sb.append("oː"); i++ }
                lower[i] == 'u' -> { sb.append("ʊ"); i++ }
                lower[i] == 'j' -> { sb.append("ɟ"); i++ }
                lower[i] == 'r' -> { sb.append("ɾ"); i++ }
                lower[i] == 'v' || lower[i] == 'w' -> { sb.append("ʋ"); i++ }
                lower[i] == 'y' -> { sb.append("j"); i++ }
                lower[i] == 'c' -> { sb.append("k"); i++ }
                lower[i] == 'q' -> { sb.append("q"); i++ }
                lower[i] == 'g' -> { sb.append("ɡ"); i++ }
                else -> { sb.append(lower[i]); i++ }
            }
        }
        val raw = sb.toString()
        val firstVowelIdx = raw.indexOfFirst { it in HINDI_VOWEL_FIRST_CHARS }
        return if (firstVowelIdx >= 0) {
            raw.substring(0, firstVowelIdx) + "ˈ" + raw.substring(firstVowelIdx)
        } else {
            raw
        }
    }

    private fun homorganicNasal(nextOnset: String, hasFollowingUnit: Boolean): String {
        if (!hasFollowingUnit) return "\u0303"
        val head = nextOnset.firstOrNull() ?: return "\u0303"
        return when (head) {
            'k', 'ɡ', 'q', 'x', 'ɣ' -> "ŋ"
            'c', 'ɟ' -> "ɲ"
            'ʈ', 'ɖ' -> "ɳ"
            't', 'd', 'n' -> "n"
            'p', 'b', 'm' -> "m"
            else -> "\u0303"
        }
    }

    private fun findPrimaryStressUnit(units: List<Any>, parts: List<Pair<String, String>>): Int {
        // Prefer heavy syllable (long vowel or trailing consonant before next syllable), else first vowel
        for (idx in parts.indices) {
            val v = parts[idx].second
            if (v.contains('ː') || v.contains("ɛ") || v.contains("ɔ")) return idx
        }
        return parts.indexOfFirst { it.second.isNotEmpty() }.coerceAtLeast(0)
    }

    private const val ANUSVARA_MARKER = "ANUSVARA"
    private const val HINDI_VOWEL_FIRST_CHARS = "əaɪiʊueɛoɔ"
}
