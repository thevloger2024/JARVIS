package com.example.platform

import com.example.data.model.AgentRecord
import com.example.data.model.DeviceAudit
import com.example.data.model.LanguagePack
import com.example.data.model.MemoryItem
import com.example.data.model.PowerMode
import java.util.Locale

sealed class RouterOutcome {
    data class Reply(
        val text: String,
        val agentBadge: String,
        val languageDetected: String,
        val sourceNote: String
    ) : RouterOutcome()

    data class CreateTask(
        val title: String,
        val replyText: String,
        val languageDetected: String
    ) : RouterOutcome()

    data class SaveMemory(
        val title: String,
        val content: String,
        val languageDetected: String,
        val replyText: String
    ) : RouterOutcome()

    data class SetPowerMode(
        val mode: PowerMode,
        val replyText: String,
        val languageDetected: String
    ) : RouterOutcome()
}

/**
 * Deterministic, honest offline router — NO fake LLM generation and NO cloud calls.
 */
object LocalIntentRouter {

    fun route(
        rawInput: String,
        audit: DeviceAudit?,
        agents: List<AgentRecord>,
        packs: List<LanguagePack>,
        memories: List<MemoryItem>
    ): RouterOutcome {
        val input = rawInput.trim()
        val lower = input.lowercase(Locale.ROOT)
        val lang = detectLanguage(input)

        // 1. Add task command
        if (lower.startsWith("add task ") || lower.startsWith("task: ") || lower.startsWith("kaam: ")) {
            val title = input.substringAfter(" ").let {
                when {
                    lower.startsWith("add task ") -> input.removePrefix("add task ").removePrefix("Add task ").trim()
                    lower.startsWith("task:") -> input.substringAfter(":").trim()
                    lower.startsWith("kaam:") -> input.substringAfter(":").trim()
                    else -> it.trim()
                }
            }.ifBlank { "Untitled local task" }
            val msg = when (lang) {
                "Hindi / Devanagari" -> "नया task queue में जोड़ दिया गया: \"$title\" (Activity → Tasks में देखें)।"
                "Hinglish" -> "Naya task queue mein add kar diya: \"$title\". Activity → Tasks tab mein manage kar sakte ho."
                else -> "Added task to local queue: \"$title\". Manage it in Activity → Tasks."
            }
            return RouterOutcome.CreateTask(title, msg, lang)
        }

        // 2. Save memory command
        if (lower.startsWith("remember ") || lower.startsWith("yaad rakho ") || lower.startsWith("note: ")) {
            val content = when {
                lower.startsWith("remember ") -> input.substring(9).trim()
                lower.startsWith("yaad rakho ") -> input.substring(11).trim()
                else -> input.substringAfter(":").trim()
            }
            val title = content.take(40).ifBlank { "Local Note" }
            val msg = when (lang) {
                "Hinglish" -> "Local memory mein save ho gaya: \"$title\". More → Memory & Knowledge se kabhi bhi edit ya delete kar sakte ho."
                else -> "Saved to local memory: \"$title\". Edit or delete anytime in More → Memory & Knowledge."
            }
            return RouterOutcome.SaveMemory(title, content, lang, msg)
        }

        // 3. Recall memory
        if (lower.startsWith("recall") || lower.contains("my memory") || lower.contains("yaad kya hai")) {
            if (memories.isEmpty()) {
                return RouterOutcome.Reply(
                    text = "Local memory is currently empty. Save something with: remember <text>",
                    agentBadge = "A-14 · Memory",
                    languageDetected = lang,
                    sourceNote = "Local SQLite memory_items (0 records)"
                )
            }
            val snippet = memories.take(5).joinToString("\n") { "• ${it.title}: ${it.content}" }
            return RouterOutcome.Reply(
                text = "Latest local memories (${memories.size} total):\n$snippet",
                agentBadge = "A-14 · Memory",
                languageDetected = lang,
                sourceNote = "Local SQLite memory_items"
            )
        }

        // 4. Power mode switching
        if (lower.contains("power") || lower.contains("sleep mode") || lower.contains("deep sleep")) {
            val target = when {
                lower.contains("deep sleep") -> PowerMode.DEEP_SLEEP
                lower.contains("watch") -> PowerMode.WATCH
                lower.contains("task") -> PowerMode.TASK
                lower.contains("recovery") -> PowerMode.RECOVERY
                lower.contains("active") -> PowerMode.ACTIVE
                else -> null
            }
            if (target != null) {
                return RouterOutcome.SetPowerMode(
                    mode = target,
                    replyText = "Power mode switched to ${target.title}. ${target.summary}",
                    languageDetected = lang
                )
            }
        }

        // 5. Device health / battery / RAM / storage
        if (lower.contains("battery") || lower.contains("device") || lower.contains("ram") ||
            lower.contains("storage") || lower.contains("phone status") || lower.contains("kitni hai") ||
            lower.contains("फोन") || lower.contains("बैटरी")
        ) {
            if (audit != null) {
                val text = buildString {
                    appendLine("${audit.manufacturer} ${audit.model} (Android ${audit.androidVersion}, API ${audit.apiLevel})")
                    appendLine("• Battery: ${audit.batteryPercent}% (${if (audit.isCharging) "Charging" else "Discharging"}, ${audit.batteryTempC}°C)")
                    appendLine("• RAM: ${audit.availRamMb} MB free / ${audit.totalRamMb} MB total")
                    appendLine(String.format(Locale.US, "• Storage: %.1f GB free / %.1f GB total", audit.availStorageGb, audit.totalStorageGb))
                    appendLine("• ABIs: ${audit.abis.joinToString(", ")}")
                    append("• Thermal: ${audit.thermalStatus}")
                }
                return RouterOutcome.Reply(
                    text = text,
                    agentBadge = "A-04 · Device Health",
                    languageDetected = lang,
                    sourceNote = "Live Android system telemetry"
                )
            }
        }

        // 6. Language pack lookup
        if (lower.startsWith("pack ") || lower.contains("language pack")) {
            val query = if (lower.startsWith("pack ")) input.substring(5).trim().lowercase(Locale.ROOT)
            else lower.replace("language pack", "").trim()
            val matches = packs.filter {
                query.isBlank() ||
                    it.language.lowercase(Locale.ROOT).contains(query) ||
                    it.packId.lowercase(Locale.ROOT).contains(query)
            }.take(5)
            val reply = if (matches.isEmpty()) {
                "No pack matched \"$query\" across ${packs.size} cataloged entries."
            } else {
                matches.joinToString("\n") {
                    "• ${it.packId} (${it.language}) — ${it.supportLevel}, installed=${it.runtimeInstalled}\n  ${it.toolchainStrategy}"
                }
            }
            return RouterOutcome.Reply(
                text = reply,
                agentBadge = "A-07 · Code Studio",
                languageDetected = lang,
                sourceNote = "Bundled language-packs.json (${packs.size} total)"
            )
        }

        // 7. Agents list
        if (lower.contains("agent") || lower.contains("mobius")) {
            val matches = if (lower.contains("mobius")) {
                agents.filter { it.personalName.equals("Mobius", ignoreCase = true) }
            } else {
                agents.filter { !it.isSupervisory }.take(8)
            }
            val lines = matches.joinToString("\n") {
                "• ${it.id} — ${it.role} (${it.personalName}) [${it.status.label}]"
            }
            return RouterOutcome.Reply(
                text = "Agent Directory (${agents.count { !it.isSupervisory }} specialists + 3 supervisory):\n$lines\nOpen the Agents tab for full contracts.",
                agentBadge = "SUP-01 · Agent Manager",
                languageDetected = lang,
                sourceNote = "Canonical AGENT_REGISTRY.md"
            )
        }

        // 8. Safe local math evaluation (A-02)
        if (looksLikeMath(input)) {
            val value = SafeMathEvaluator.evaluate(input)
            if (value != null) {
                val formatted = if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
                return RouterOutcome.Reply(
                    text = "$input = $formatted",
                    agentBadge = "A-02 · Mathematics",
                    languageDetected = lang,
                    sourceNote = "Deterministic local arithmetic parser"
                )
            }
        }

        // 9. Greeting / help
        if (lower in listOf("hi", "hello", "namaste", "help", "madad") || lower.contains("नमस्ते")) {
            return RouterOutcome.Reply(
                text = "Namaste! Local deterministic commands available offline:\n• \"device status\" / \"battery kitni hai\"\n• \"125 * 8 + 40\" (safe calculator)\n• \"add task <title>\"\n• \"remember <note>\" / \"recall\"\n• \"pack Python\" (65-entry catalog)\n• \"power mode watch\"\n• \"list agents\"",
                agentBadge = "SUP-00 · Local Router",
                languageDetected = lang,
                sourceNote = "Offline baseline · No LLM installed"
            )
        }

        // 10. Honest offline fallback — never fake AI responses
        val honestReply = when (lang) {
            "Hindi / Devanagari" -> "इस समय कोई local AI model install नहीं है और cloud fallback बंद है। इसलिए open-ended सवालों का AI जवाब अभी उपलब्ध नहीं है। आप \"device status\", \"add task ...\", \"remember ...\", \"pack Python\" या गणित जैसे \"45 * 12\" जैसे local commands चला सकते हैं।"
            "Hinglish" -> "Abhi koi local AI model installed nahi hai aur cloud fallback strictly off hai, isliye main fake AI reply nahi dunga. Try karo: \"device status\", \"add task ...\", \"remember ...\", \"pack Kotlin\", ya math jaise \"18 * 24\"."
            else -> "No local AI model is currently installed, and silent cloud fallback is strictly disabled. I cannot generate an AI answer to that yet.\n\nTry a real local command:\n• device status / battery / RAM\n• add task <title>\n• remember <note>\n• pack <language>\n• 18 * 24 + 10"
        }
        return RouterOutcome.Reply(
            text = honestReply,
            agentBadge = "SUP-00 · Offline Gate",
            languageDetected = lang,
            sourceNote = "0 models installed · Cloud fallback prohibited"
        )
    }

    fun detectLanguage(text: String): String {
        if (text.any { it in '\u0900'..'\u097F' }) return "Hindi / Devanagari"
        val hinglishHints = setOf("hai", "hoon", "kya", "kitni", "yaad", "rakho", "kaam", "karo", "mera", "meri", "nahi", "abhi", "namaste", "kaise", "aur", "mein")
        val tokens = text.lowercase(Locale.ROOT).split(Regex("[^a-zA-Z0-9]+")).filter { it.isNotBlank() }
        if (tokens.any { it in hinglishHints }) return "Hinglish"
        return "English"
    }

    private fun looksLikeMath(text: String): Boolean {
        val cleaned = text.trim()
        return cleaned.isNotEmpty() &&
            cleaned.any { it.isDigit() } &&
            cleaned.any { it in "+-*/^()" } &&
            cleaned.all { it.isDigit() || it in "+-*/^(). " }
    }
}

private object SafeMathEvaluator {
    fun evaluate(expression: String): Double? = runCatching {
        val parser = Parser(expression.replace(" ", ""))
        val result = parser.parseExpression()
        if (parser.pos == expression.replace(" ", "").length && result.isFinite()) result else null
    }.getOrNull()

    private class Parser(private val s: String) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> break
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> { pos++; x /= parseFactor() }
                    else -> break
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '+') { pos++; return parseFactor() }
            if (pos < s.length && s[pos] == '-') { pos++; return -parseFactor() }
            val start = pos
            var x: Double
            if (pos < s.length && s[pos] == '(') {
                pos++
                x = parseExpression()
                if (pos < s.length && s[pos] == ')') pos++
            } else {
                while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                require(pos > start)
                x = s.substring(start, pos).toDouble()
            }
            if (pos < s.length && s[pos] == '^') {
                pos++
                x = Math.pow(x, parseFactor())
            }
            return x
        }
    }
}
