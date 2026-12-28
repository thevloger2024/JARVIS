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

    data class LaunchAction(
        val action: DeviceActionRequest,
        val replyText: String,
        val agentBadge: String,
        val languageDetected: String,
        val sourceNote: String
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
        memories: List<MemoryItem>,
        tasks: List<com.example.data.model.TaskRecord> = emptyList(),
        voiceSummary: String = "Mithi Tiny v1 (Satvik · temporary testing default) active; ASSET-007 preserved separately."
    ): RouterOutcome {
        val input = rawInput.trim()
        val lower = input.lowercase(Locale.ROOT)
        val lang = detectLanguage(input)

        // 1. Add task command (case-insensitive safe slicing)
        if (lower == "add task" || lower.startsWith("add task ") ||
            lower == "task:" || lower.startsWith("task:") ||
            lower == "kaam:" || lower.startsWith("kaam:")
        ) {
            val rawTitle = when {
                lower.startsWith("add task ") -> input.substring(9).trim()
                lower.startsWith("task:") -> input.substring(5).trim()
                lower.startsWith("kaam:") -> input.substring(5).trim()
                else -> ""
            }
            if (rawTitle.isBlank()) {
                return RouterOutcome.Reply(
                    text = if (lang == "Hinglish") "Task title khali hai. Example: add task Audit POCO storage" else "Task title is empty. Example: add task Audit POCO storage",
                    agentBadge = "A-13 · Task Planner",
                    languageDetected = lang,
                    sourceNote = "Validation check"
                )
            }
            val msg = when (lang) {
                "Hindi / Devanagari" -> "नया task queue में जोड़ दिया गया: \"$rawTitle\" (Activity → Tasks में देखें)।"
                "Hinglish" -> "Naya task queue mein add kar diya: \"$rawTitle\". Activity → Tasks tab mein manage kar sakte ho."
                else -> "Added task to local queue: \"$rawTitle\". Manage it in Activity → Tasks."
            }
            return RouterOutcome.CreateTask(rawTitle, msg, lang)
        }

        // 1b. List tasks
        if (lower in listOf("tasks", "list tasks", "show tasks", "my tasks", "kaam kya hai") ||
            lower.contains("pending task")
        ) {
            if (tasks.isEmpty()) {
                return RouterOutcome.Reply(
                    text = "Local task queue is empty. Add one with: add task <title>",
                    agentBadge = "A-13 · Task Planner",
                    languageDetected = lang,
                    sourceNote = "Local SQLite tasks (0 records)"
                )
            }
            val snippet = tasks.take(8).joinToString("\n") { "• [${it.status.label}] ${it.title}" }
            return RouterOutcome.Reply(
                text = "Local tasks (${tasks.size} total):\n$snippet",
                agentBadge = "A-13 · Task Planner",
                languageDetected = lang,
                sourceNote = "Local SQLite tasks"
            )
        }

        // 2. Save memory command (refuse empty content)
        if (lower == "remember" || lower.startsWith("remember ") ||
            lower == "yaad rakho" || lower.startsWith("yaad rakho ") ||
            lower == "note:" || lower.startsWith("note:")
        ) {
            val content = when {
                lower.startsWith("remember ") -> input.substring(9).trim()
                lower.startsWith("yaad rakho ") -> input.substring(11).trim()
                lower.startsWith("note:") -> input.substring(5).trim()
                else -> ""
            }
            if (content.isBlank()) {
                return RouterOutcome.Reply(
                    text = if (lang == "Hinglish") "Memory note khali nahi ho sakta. Example: remember Preferred script is Hinglish" else "Memory note cannot be empty. Example: remember Preferred script is Hinglish",
                    agentBadge = "A-14 · Memory",
                    languageDetected = lang,
                    sourceNote = "Validation check"
                )
            }
            val title = content.take(40)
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

        // 4b. Voice & TTS status
        if (lower in listOf("voice", "voice status", "speech", "tts", "awaz", "आवाज़", "आवाज")) {
            return RouterOutcome.Reply(
                text = "$voiceSummary\nOS TextToSpeech & cloud TTS remain disabled. Open More → Voice & Languages to tune rate/pitch or toggle auto-speak.",
                agentBadge = "A-03 · Voice",
                languageDetected = lang,
                sourceNote = "Local voice contract (offline-only)"
            )
        }

        // 4c. Version / Prototype info
        if (lower in listOf("version", "about", "prototype", "ver")) {
            return RouterOutcome.Reply(
                text = "MARK 37 — JARVIS (${com.example.BuildConfig.VERSION_NAME}, versionCode ${com.example.BuildConfig.VERSION_CODE}).\nOffline-only Kotlin + Jetpack Compose host with fail-closed Keystore Vault, Mithi Tiny (2 voices) + Mithi v1 Edge (10 voices), and Kotlin Mind/Engine pipeline.",
                agentBadge = "SUP-00 · Build Info",
                languageDetected = lang,
                sourceNote = "Build metadata"
            )
        }

        // 4d. Local date & time
        if (lower in listOf("time", "date", "samay", "tarikh", "time kya hai", "aaj ki date") ||
            lower.contains("समय") || lower.contains("तारीख")
        ) {
            val fmt = java.text.SimpleDateFormat("EEE, dd MMM yyyy · HH:mm:ss", Locale.getDefault())
            val formatted = fmt.format(java.util.Date())
            val text = when (lang) {
                "Hindi / Devanagari" -> "फ़ोन का स्थानीय समय और तारीख: $formatted"
                "Hinglish" -> "Phone ka local time aur date: $formatted"
                else -> "Current local device time & date: $formatted"
            }
            return RouterOutcome.Reply(
                text = text,
                agentBadge = "A-04 · Local Clock",
                languageDetected = lang,
                sourceNote = "Android system clock (offline)"
            )
        }

        // 5. Device health / battery / RAM / storage
        if (!lower.startsWith("search ") && !lower.startsWith("google ") && !lower.startsWith("research ") &&
            !lower.startsWith("find memory ") && !lower.startsWith("search memory ") &&
            !lower.contains("battery settings") && !lower.contains("battery saver settings") &&
            (lower.contains("battery") || lower.contains("device") || lower.contains("ram") ||
                lower.contains("storage") || lower.contains("phone status") || lower.contains("kitni hai") ||
                lower.contains("फोन") || lower.contains("बैटरी"))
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

        // 8a. Safe Camera / Video launch intent (A-11 — explicit OS handoff, zero silent capture)
        if (lower.contains("open camera") || lower.contains("launch camera") ||
            lower.contains("camera kholo") || lower.contains("camera open") ||
            lower.contains("take photo") || lower.contains("photo lo") ||
            lower.contains("कैमरा खोल") || lower.contains("फोटो ले") ||
            lower.contains("record video") || lower.contains("video record")
        ) {
            val isVideo = lower.contains("video")
            val reply = when (lang) {
                "Hindi / Devanagari" -> if (isVideo) "Android वीडियो कैमरा खोला जा रहा है (बिना किसी background recording के)।" else "Android कैमरा खोला जा रहा है (zero silent capture)।"
                "Hinglish" -> if (isVideo) "Android video camera open kar raha hoon (no silent recording)." else "Android camera open kar raha hoon (safe OS handoff)."
                else -> if (isVideo) "Opening Android video camera via explicit OS handoff." else "Opening Android camera via explicit OS handoff."
            }
            return RouterOutcome.LaunchAction(
                action = DeviceActionRequest.OpenCamera(videoMode = isVideo),
                replyText = reply,
                agentBadge = "A-11 · Camera Handoff",
                languageDetected = lang,
                sourceNote = "Android MediaStore Intent (offline-safe)"
            )
        }

        // 8b. Local keyword search across saved memories & tasks (must precede web search!)
        val findKw = extractPrefix(input, lower, listOf("find memory ", "search memory ", "find note ", "dhoondo "))
        if (findKw != null && findKw.isNotBlank()) {
            val kw = findKw.lowercase(Locale.ROOT)
            val memHits = memories.filter { it.title.lowercase(Locale.ROOT).contains(kw) || it.content.lowercase(Locale.ROOT).contains(kw) }.take(5)
            val taskHits = tasks.filter { it.title.lowercase(Locale.ROOT).contains(kw) }.take(5)
            if (memHits.isEmpty() && taskHits.isEmpty()) {
                return RouterOutcome.Reply(
                    text = "No local memory or task matched \"$findKw\".",
                    agentBadge = "A-14 · Local Search",
                    languageDetected = lang,
                    sourceNote = "Local SQLite search (0 matches)"
                )
            }
            val lines = buildString {
                if (memHits.isNotEmpty()) {
                    appendLine("Memories:")
                    memHits.forEach { appendLine("• ${it.title}: ${it.content}") }
                }
                if (taskHits.isNotEmpty()) {
                    appendLine("Tasks:")
                    taskHits.forEach { appendLine("• [${it.status.label}] ${it.title}") }
                }
            }.trim()
            return RouterOutcome.Reply(
                text = lines,
                agentBadge = "A-14 · Local Search",
                languageDetected = lang,
                sourceNote = "Local SQLite search (${memHits.size + taskHits.size} matches)"
            )
        }

        // 8c. Explicit browser Web Search handoff (A-01 Mobius — keeps JARVIS APK at ZERO INTERNET permission!)
        val searchQuery = extractPrefix(
            input,
            lower,
            listOf("search ", "google ", "research ", "internet par search karo ", "search karo ", "web search ", "खोजो ", "सर्च करो ")
        )
        if (searchQuery != null) {
            if (searchQuery.isBlank()) {
                return RouterOutcome.Reply(
                    text = if (lang == "Hinglish") "Kya search karna hai? Example: search Kotlin coroutines" else "Please provide a search query. Example: search Kotlin coroutines",
                    agentBadge = "A-01 · Mobius",
                    languageDetected = lang,
                    sourceNote = "Validation check"
                )
            }
            val reply = when (lang) {
                "Hindi / Devanagari" -> "ब्राउज़र में \"$searchQuery\" खोजा जा रहा है (JARVIS APK में INTERNET permission नहीं है)।"
                "Hinglish" -> "Browser mein \"$searchQuery\" search open kar raha hoon (JARVIS APK strictly offline rehta hai)."
                else -> "Opening browser search for \"$searchQuery\" via OS handoff (JARVIS APK stays at zero INTERNET permission)."
            }
            return RouterOutcome.LaunchAction(
                action = DeviceActionRequest.WebSearch(searchQuery),
                replyText = reply,
                agentBadge = "A-01 · Mobius (Handoff)",
                languageDetected = lang,
                sourceNote = "Browser ACTION_VIEW handoff (zero APK network)"
            )
        }

        // 8d. Timers & Alarms (A-06 — AlarmClock OS handoff)
        val timerSeconds = parseTimerSeconds(lower)
        if (timerSeconds != null) {
            val reply = when (lang) {
                "Hinglish" -> "${timerSeconds}s ka timer Android Clock mein set kar raha hoon."
                else -> "Opening Android Clock to set a ${timerSeconds}s timer."
            }
            return RouterOutcome.LaunchAction(
                action = DeviceActionRequest.SetTimer(seconds = timerSeconds),
                replyText = reply,
                agentBadge = "A-06 · Timer",
                languageDetected = lang,
                sourceNote = "Android AlarmClock Intent"
            )
        }
        val alarmHm = parseAlarmTime(lower)
        if (alarmHm != null) {
            val (hr, min) = alarmHm
            val formatted = "%02d:%02d".format(hr, min)
            return RouterOutcome.LaunchAction(
                action = DeviceActionRequest.SetAlarm(hour = hr, minute = min),
                replyText = if (lang == "Hinglish") "$formatted ka alarm Android Clock mein open kar raha hoon." else "Opening Android Clock to set an alarm for $formatted.",
                agentBadge = "A-06 · Alarm",
                languageDetected = lang,
                sourceNote = "Android AlarmClock Intent"
            )
        }

        // 8e. System Settings handoff
        val settingsTarget = when {
            lower in listOf("open wifi", "wifi settings", "wifi kholo") -> SettingsSection.WIFI
            lower in listOf("open bluetooth", "bluetooth settings", "bluetooth kholo") -> SettingsSection.BLUETOOTH
            lower in listOf("battery settings", "battery saver settings") -> SettingsSection.BATTERY
            lower in listOf("display settings", "screen settings") -> SettingsSection.DISPLAY
            lower in listOf("open settings", "settings kholo", "settings") -> SettingsSection.GENERAL
            else -> null
        }
        if (settingsTarget != null) {
            return RouterOutcome.LaunchAction(
                action = DeviceActionRequest.OpenSettings(settingsTarget),
                replyText = "Opening ${settingsTarget.label} via Android OS.",
                agentBadge = "A-04 · Settings",
                languageDetected = lang,
                sourceNote = "Android Settings Intent"
            )
        }

        // 8f. Offline unit converter (A-02)
        val converted = tryUnitConvert(lower)
        if (converted != null) {
            return RouterOutcome.Reply(
                text = converted,
                agentBadge = "A-02 · Unit Converter",
                languageDetected = lang,
                sourceNote = "Deterministic offline converter"
            )
        }

        // 9. Greeting / help
        if (lower in listOf("hi", "hello", "namaste", "help", "madad") || lower.contains("नमस्ते")) {
            return RouterOutcome.Reply(
                text = "Namaste! JARVIS (${com.example.BuildConfig.VERSION_NAME}) ke offline commands:\n" +
                    "• \"open camera\" / \"camera kholo\" / \"record video\"\n" +
                    "• \"search <query>\" (safe browser handoff)\n" +
                    "• \"timer 5 min\" / \"alarm 07:30\"\n" +
                    "• \"convert 5 km to m\" / \"100 c to f\" / \"125 * 8 + 40\"\n" +
                    "• \"device status\" / \"battery kitni hai\" / \"time\"\n" +
                    "• \"add task <title>\" / \"tasks\" / \"remember <note>\" / \"find memory <kw>\"\n" +
                    "• \"voice status\" / \"version\" / \"pack Python\" / \"list agents\"\n" +
                    "• \"open wifi\" / \"open bluetooth\" / \"open settings\"",
                agentBadge = "SUP-00 · Local Router",
                languageDetected = lang,
                sourceNote = "Offline ${com.example.BuildConfig.VERSION_NAME} · No LLM installed"
            )
        }

        // 10. Honest offline fallback — never fake AI responses
        val honestReply = when (lang) {
            "Hindi / Devanagari" -> "इस समय कोई local AI model load नहीं है और cloud fallback बंद है। आप \"camera kholo\", \"search ...\", \"timer 5 min\", \"alarm 07:30\", \"device status\", \"time\", \"add task ...\", \"remember ...\", \"convert 5 km to m\", \"pack Python\" या \"45 * 12\" जैसे local commands चला सकते हैं।"
            "Hinglish" -> "Abhi koi local AI model loaded nahi hai aur cloud fallback strictly off hai, isliye main fake AI reply nahi dunga. Try karo: \"camera kholo\", \"search ...\", \"timer 5 min\", \"device status\", \"add task ...\", \"remember ...\", \"convert 5 km to m\", \"pack Kotlin\", ya \"18 * 24\"."
            else -> "No local AI model is currently loaded, and silent cloud fallback is strictly disabled.\n\nTry a real local command or safe OS handoff:\n• open camera / record video\n• search <query> (browser handoff)\n• timer 5 min / alarm 07:30\n• convert 5 km to m / 18 * 24\n• device status / time / voice status / version\n• add task <title> / remember <note> / find memory <kw>"
        }
        return RouterOutcome.Reply(
            text = honestReply,
            agentBadge = "SUP-00 · Offline Gate",
            languageDetected = lang,
            sourceNote = "0 models installed · Cloud fallback prohibited"
        )
    }

    private fun extractPrefix(original: String, lower: String, prefixes: List<String>): String? {
        for (p in prefixes) {
            if (lower == p.trim()) return ""
            if (lower.startsWith(p)) return original.substring(p.length).trim()
        }
        return null
    }

    private fun parseTimerSeconds(lower: String): Int? {
        if (!lower.contains("timer")) return null
        val match = Regex("(\\d+)\\s*(sec|secs|second|seconds|s|min|mins|minute|minutes|m|hr|hrs|hour|hours|h)\\b").find(lower)
            ?: return null
        val value = match.groupValues[1].toIntOrNull() ?: return null
        val unit = match.groupValues[2]
        val seconds = when {
            unit.startsWith("h") -> value * 3600
            unit.startsWith("m") -> value * 60
            else -> value
        }
        return seconds.takeIf { it in 1..86_400 }
    }

    private fun parseAlarmTime(lower: String): Pair<Int, Int>? {
        if (!lower.contains("alarm")) return null
        val match = Regex("(\\d{1,2}):(\\d{2})(\\s*(am|pm))?").find(lower) ?: return null
        var hour = match.groupValues[1].toIntOrNull() ?: return null
        val min = match.groupValues[2].toIntOrNull() ?: return null
        val ampm = match.groupValues[4]
        if (min !in 0..59) return null
        if (ampm == "pm" && hour in 1..11) hour += 12
        if (ampm == "am" && hour == 12) hour = 0
        if (hour !in 0..23) return null
        return hour to min
    }

    private fun tryUnitConvert(lower: String): String? {
        val m = Regex("(?:convert\\s+)?(-?\\d+(?:\\.\\d+)?)\\s*(km|m|cm|kg|g|lb|c|f|mb|gb|tb)\\s+(?:to|in|mein)\\s+(km|m|cm|kg|g|lb|c|f|mb|gb|tb)\\b").find(lower)
            ?: return null
        val v = m.groupValues[1].toDoubleOrNull() ?: return null
        val from = m.groupValues[2]
        val to = m.groupValues[3]
        val res: Double = when ("$from->$to") {
            "km->m" -> v * 1000.0
            "m->km" -> v / 1000.0
            "m->cm" -> v * 100.0
            "cm->m" -> v / 100.0
            "kg->g" -> v * 1000.0
            "g->kg" -> v / 1000.0
            "kg->lb" -> v * 2.20462262
            "lb->kg" -> v / 2.20462262
            "c->f" -> (v * 9.0 / 5.0) + 32.0
            "f->c" -> (v - 32.0) * 5.0 / 9.0
            "mb->gb" -> v / 1024.0
            "gb->mb" -> v * 1024.0
            "gb->tb" -> v / 1024.0
            "tb->gb" -> v * 1024.0
            else -> return null
        }
        val formatted = String.format(Locale.US, "%.4f", res).trimEnd('0').trimEnd('.')
        return "$v ${from.uppercase(Locale.US)} = $formatted ${to.uppercase(Locale.US)}"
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
