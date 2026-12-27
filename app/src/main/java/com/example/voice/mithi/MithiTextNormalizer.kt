package com.example.voice.mithi

import java.text.Normalizer

/**
 * Pure-Kotlin offline text normalizer for Mithi Tiny v1 covering English, Hindi (Devanagari),
 * and Hinglish: cardinals, ordinals, percentages, currencies, time, abbreviations, nukta restoration,
 * legacy Devanagari matra normalization, and word segmentation matching `frontend.py:words_of`.
 */
object MithiTextNormalizer {

    private val NUKTA = '\u093C'
    private val PUNCT_CHARS = setOf(',', '.', '!', '?', ';', ':', '—', '…', '"', '“', '”', '(', ')')
    private val SPLIT_PUNCT = Regex("([,.!?;:—…\"“”()])")
    private val DOUBLE_MATRA = Regex("([ा-ौ])[ा-ौ]+")
    private val HYPHEN_BETWEEN_WORDS = Regex("(?<=\\w)-(?=\\w)")

    private val MATRA_FIX = listOf(
        "ाॅ" to "ॉ", "ॅा" to "ॉ", "ाे" to "ो", "ेा" to "ो", "ाै" to "ौ", "ैा" to "ौ"
    )

    private val EN_ONES = arrayOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"
    )
    private val EN_TENS = arrayOf(
        "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
    )
    private val EN_ORDINALS = mapOf(
        1 to "first", 2 to "second", 3 to "third", 4 to "fourth", 5 to "fifth",
        6 to "sixth", 7 to "seventh", 8 to "eighth", 9 to "ninth", 10 to "tenth",
        11 to "eleventh", 12 to "twelfth", 13 to "thirteenth", 15 to "fifteenth",
        18 to "eighteenth", 20 to "twentieth", 30 to "thirtieth", 40 to "fortieth",
        50 to "fiftieth", 60 to "sixtieth", 70 to "seventieth", 80 to "eightieth", 90 to "ninetieth"
    )

    private val HI_0_99 = arrayOf(
        "शून्य", "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ",
        "दस", "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस",
        "बीस", "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस",
        "तीस", "इकतीस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस",
        "चालीस", "इकतालीस", "बयालीस", "तैंतालीस", "चवालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उनचास",
        "पचास", "इक्यावन", "बावन", "तिरेपन", "चौवन", "पचपन", "छप्पन", "सत्तावन", "अट्ठावन", "उनसठ",
        "साठ", "इकसठ", "बासठ", "तिरेसठ", "चौंसठ", "पैंसठ", "छियासठ", "सड़सठ", "अड़सठ", "उनहत्तर",
        "सत्तर", "इकहत्तर", "बहत्तर", "तिहत्तर", "चौहत्तर", "पचहत्तर", "छिहत्तर", "सतहत्तर", "अठहत्तर", "उनासी",
        "अस्सी", "इक्यासी", "बयासी", "तिरासी", "चौरासी", "पचासी", "छियासी", "सत्तासी", "अट्ठासी", "नवासी",
        "नब्बे", "इक्यानवे", "बानवे", "तिरानवे", "चौरानवे", "पचानवे", "छियानवे", "सत्तानवे", "अट्ठानवे", "निन्यानवे"
    )

    private val EN_ABBREVS = mapOf(
        "Dr." to "Doctor", "Mr." to "Mister", "Mrs." to "Missus", "Ms." to "Miss",
        "Prof." to "Professor", "approx." to "approximately"
    )

    fun normalizeForSynthesis(rawText: String, lang: String): String {
        val useHindiWords = lang == "hi"
        var t = devanagariDigitsToAscii(rawText)
            .replace("\r\n", "\n")
            .replace(Regex("[•·]+"), ", ")
            .replace(Regex("\\s*\n+\\s*"), ". ")
            .replace("।", ".")
            .replace("॥", ".")
            .replace("&", if (useHindiWords) " और " else " and ")

        for ((abbr, full) in EN_ABBREVS) {
            t = t.replace(Regex("\\b${Regex.escape(abbr)}"), full)
        }

        // Time HH:MM AM/PM
        t = Regex("\\b(\\d{1,2}):(\\d{2})\\s*(am|pm|AM|PM)?\\b").replace(t) { m ->
            val h = m.groupValues[1].toIntOrNull() ?: return@replace m.value
            val min = m.groupValues[2].toIntOrNull() ?: return@replace m.value
            val ampm = m.groupValues[3].lowercase()
            if (h > 23 || min > 59) return@replace m.value
            val hWord = if (useHindiWords) hindiNumberToWords(h.toLong()) else englishNumberToWords(h.toLong())
            val minWord = when {
                min == 0 -> ""
                min < 10 -> if (useHindiWords) " शून्य ${hindiNumberToWords(min.toLong())}" else " oh ${englishNumberToWords(min.toLong())}"
                else -> " " + if (useHindiWords) hindiNumberToWords(min.toLong()) else englishNumberToWords(min.toLong())
            }
            val suf = when (ampm) {
                "am" -> " a m"
                "pm" -> " p m"
                else -> ""
            }
            "$hWord$minWord$suf"
        }

        // Currency ₹ / Rs. / $
        t = Regex("(₹|Rs\\.?|INR)\\s*(\\d[\\d,]*(?:\\.\\d{1,2})?)").replace(t) { m ->
            val numStr = m.groupValues[2].replace(",", "")
            expandCurrency(numStr, useHindiWords, majorEn = "rupees", minorEn = "paise", majorHi = "रुपये", minorHi = "पैसे")
        }
        t = Regex("\\$\\s*(\\d[\\d,]*(?:\\.\\d{1,2})?)").replace(t) { m ->
            val numStr = m.groupValues[1].replace(",", "")
            expandCurrency(numStr, useHindiWords, majorEn = "dollars", minorEn = "cents", majorHi = "डॉलर", minorHi = "सेंट")
        }

        // Percentages
        t = Regex("(\\d[\\d,]*(?:\\.\\d+)?)\\s*%").replace(t) { m ->
            val numStr = m.groupValues[1].replace(",", "")
            val numWords = decimalOrIntToWords(numStr, useHindiWords)
            if (useHindiWords) "$numWords प्रतिशत" else "$numWords percent"
        }

        // English ordinals 1st, 2nd, 3rd, 4th
        t = Regex("\\b(\\d+)(st|nd|rd|th)\\b", RegexOption.IGNORE_CASE).replace(t) { m ->
            val n = m.groupValues[1].toLongOrNull() ?: return@replace m.value
            if (n in 1..999_999_999L) englishOrdinal(n) else m.value
        }

        // General numbers / decimals (with commas stripped)
        t = Regex("\\b\\d[\\d,]*(?:\\.\\d+)?\\b").replace(t) { m ->
            val clean = m.value.replace(",", "")
            decimalOrIntToWords(clean, useHindiWords)
        }

        t = restoreNukta(rawText, t)
        t = fixMatras(t)
        t = t.replace(HYPHEN_BETWEEN_WORDS, " ")
        return t.replace(Regex("\\s+"), " ").trim()
    }

    fun restoreNukta(originalText: String, normalizedText: String): String {
        val table = HashMap<String, String>()
        for (match in Regex("[\\u0900-\\u097F]+").findAll(originalText)) {
            val w = match.value
            val nfd = Normalizer.normalize(w, Normalizer.Form.NFD)
            if (nfd.indexOf(NUKTA) >= 0) {
                val noNukta = Normalizer.normalize(nfd.replace(NUKTA.toString(), ""), Normalizer.Form.NFC)
                val nfc = Normalizer.normalize(w, Normalizer.Form.NFC)
                table[noNukta] = nfc
            }
        }
        if (table.isEmpty()) return normalizedText
        return Regex("[\\u0900-\\u097F]+").replace(normalizedText) { m ->
            table[m.value] ?: m.value
        }
    }

    fun fixMatras(input: String): String {
        var t = input
        for ((bad, good) in MATRA_FIX) {
            t = t.replace(bad, good)
        }
        return DOUBLE_MATRA.replace(t, "$1")
    }

    fun wordsOf(originalText: String, normalizedText: String): List<String> {
        var t = fixMatras(restoreNukta(originalText, normalizedText))
            .replace("।", ".")
            .replace("॥", ".")
        t = t.replace(HYPHEN_BETWEEN_WORDS, " ")
        t = t.replace(Regex("['\\-–]+"), " ")

        val out = StringBuilder()
        for (piece in splitKeepingDelimiter(t, SPLIT_PUNCT)) {
            if (piece.isEmpty()) continue
            if (piece.length == 1 && piece[0] in PUNCT_CHARS) {
                while (out.isNotEmpty() && out.last() == ' ') out.deleteCharAt(out.length - 1)
                out.append(piece).append(' ')
            } else {
                out.append(piece.trim()).append(' ')
            }
        }

        val words = mutableListOf<String>()
        for (g in out.toString().replace(Regex("\\s+"), " ").split(' ')) {
            if (g.isEmpty()) continue
            if (g.all { it in PUNCT_CHARS }) {
                if (words.isNotEmpty()) words[words.lastIndex] = words.last() + g
            } else {
                words.add(g)
            }
        }
        return words
    }

    internal fun splitKeepingDelimiter(input: String, delimiter: Regex): List<String> {
        val result = mutableListOf<String>()
        var last = 0
        for (m in delimiter.findAll(input)) {
            if (m.range.first > last) {
                result.add(input.substring(last, m.range.first))
            }
            result.add(m.value)
            last = m.range.last + 1
        }
        if (last < input.length) {
            result.add(input.substring(last))
        }
        return result
    }

    private fun devanagariDigitsToAscii(s: String): String {
        val sb = StringBuilder(s.length)
        for (ch in s) {
            if (ch in '\u0966'..'\u096F') {
                sb.append(('0'.code + (ch.code - '\u0966'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun expandCurrency(
        numStr: String,
        useHindi: Boolean,
        majorEn: String,
        minorEn: String,
        majorHi: String,
        minorHi: String
    ): String {
        val parts = numStr.split('.')
        val major = parts[0].toLongOrNull() ?: 0L
        val minor = parts.getOrNull(1)?.padEnd(2, '0')?.take(2)?.toLongOrNull() ?: 0L
        val majWords = if (useHindi) hindiNumberToWords(major) else englishNumberToWords(major)
        val majUnit = if (useHindi) majorHi else majorEn
        if (minor == 0L) return "$majWords $majUnit"
        val minWords = if (useHindi) hindiNumberToWords(minor) else englishNumberToWords(minor)
        val minUnit = if (useHindi) minorHi else minorEn
        val joiner = if (useHindi) " और " else " and "
        return "$majWords $majUnit$joiner$minWords $minUnit"
    }

    private fun decimalOrIntToWords(numStr: String, useHindi: Boolean): String {
        if (!numStr.contains('.')) {
            val n = numStr.toLongOrNull() ?: return numStr.map { digitWord(it, useHindi) }.joinToString(" ")
            return if (n <= 999_999_999L) {
                if (useHindi) hindiNumberToWords(n) else englishNumberToWords(n)
            } else {
                numStr.map { digitWord(it, useHindi) }.joinToString(" ")
            }
        }
        val parts = numStr.split('.')
        val intPart = parts[0].toLongOrNull() ?: 0L
        val intWords = if (useHindi) hindiNumberToWords(intPart) else englishNumberToWords(intPart)
        val fracPart = parts.getOrNull(1).orEmpty()
        val fracWords = fracPart.map { digitWord(it, useHindi) }.joinToString(" ")
        val dotWord = if (useHindi) "दशमलव" else "point"
        return "$intWords $dotWord $fracWords"
    }

    private fun digitWord(ch: Char, useHindi: Boolean): String {
        val d = ch - '0'
        if (d !in 0..9) return ch.toString()
        return if (useHindi) HI_0_99[d] else EN_ONES[d]
    }

    fun englishNumberToWords(n: Long): String {
        if (n < 0) return "minus ${englishNumberToWords(-n)}"
        if (n < 20) return EN_ONES[n.toInt()]
        if (n < 100) {
            val tens = EN_TENS[(n / 10).toInt()]
            val rem = (n % 10).toInt()
            return if (rem == 0) tens else "$tens ${EN_ONES[rem]}"
        }
        if (n < 1000) {
            val head = "${EN_ONES[(n / 100).toInt()]} hundred"
            val rem = n % 100
            return if (rem == 0L) head else "$head ${englishNumberToWords(rem)}"
        }
        if (n < 1_000_000) {
            val head = "${englishNumberToWords(n / 1000)} thousand"
            val rem = n % 1000
            return if (rem == 0L) head else "$head ${englishNumberToWords(rem)}"
        }
        if (n < 1_000_000_000) {
            val head = "${englishNumberToWords(n / 1_000_000)} million"
            val rem = n % 1_000_000
            return if (rem == 0L) head else "$head ${englishNumberToWords(rem)}"
        }
        return n.toString().map { EN_ONES[it - '0'] }.joinToString(" ")
    }

    fun englishOrdinal(n: Long): String {
        if (n <= 99 && EN_ORDINALS.containsKey(n.toInt())) return EN_ORDINALS.getValue(n.toInt())
        if (n < 100) {
            val tens = (n / 10).toInt()
            val ones = (n % 10).toInt()
            return if (ones == 0) "${englishNumberToWords(n)}th" else "${EN_TENS[tens]} ${englishOrdinal(ones.toLong())}"
        }
        val base = englishNumberToWords(n)
        return when {
            base.endsWith("y") -> base.dropLast(1) + "ieth"
            base.endsWith("one") -> base.dropLast(3) + "first"
            base.endsWith("two") -> base.dropLast(3) + "second"
            base.endsWith("three") -> base.dropLast(5) + "third"
            base.endsWith("five") -> base.dropLast(2) + "fth"
            base.endsWith("eight") -> base + "h"
            base.endsWith("nine") -> base.dropLast(1) + "th"
            base.endsWith("twelve") -> base.dropLast(2) + "fth"
            else -> "${base}th"
        }
    }

    fun hindiNumberToWords(n: Long): String {
        if (n < 0) return "माइनस ${hindiNumberToWords(-n)}"
        if (n < 100) return HI_0_99[n.toInt()]
        if (n < 1000) {
            val h = "${HI_0_99[(n / 100).toInt()]} सौ"
            val rem = n % 100
            return if (rem == 0L) h else "$h ${HI_0_99[rem.toInt()]}"
        }
        if (n < 100_000) {
            val h = "${hindiNumberToWords(n / 1000)} हज़ार"
            val rem = n % 1000
            return if (rem == 0L) h else "$h ${hindiNumberToWords(rem)}"
        }
        if (n < 10_000_000) {
            val h = "${hindiNumberToWords(n / 100_000)} लाख"
            val rem = n % 100_000
            return if (rem == 0L) h else "$h ${hindiNumberToWords(rem)}"
        }
        val h = "${hindiNumberToWords(n / 10_000_000)} करोड़"
        val rem = n % 10_000_000
        return if (rem == 0L) h else "$h ${hindiNumberToWords(rem)}"
    }
}
