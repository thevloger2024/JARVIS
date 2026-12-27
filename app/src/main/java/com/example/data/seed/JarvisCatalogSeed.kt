package com.example.data.seed

import com.example.data.model.AgentRecord
import com.example.data.model.AgentStatus
import com.example.data.model.ModelCandidate
import com.example.data.model.TutorLesson

object JarvisCatalogSeed {

    val agents: List<AgentRecord> = listOf(
        AgentRecord(
            id = "SUP-00",
            role = "Main JARVIS AI",
            personalName = "JARVIS",
            responsibility = "Top-level local orchestration, language routing, safety gate and response synthesis.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LocalIntentRouter", "MemoryStore", "AuditLogger"),
            permissions = listOf("None required"),
            isSupervisory = true
        ),
        AgentRecord(
            id = "SUP-01",
            role = "Agent Manager",
            personalName = "Unassigned",
            responsibility = "Supervises the 22 specialist role contracts, handoffs and execution boundaries.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("ContractValidator", "TaskQueue"),
            permissions = listOf("None required"),
            isSupervisory = true
        ),
        AgentRecord(
            id = "SUP-02",
            role = "MCP Supervisor",
            personalName = "Unassigned",
            responsibility = "Default-deny supervisor for future local MCP servers and typed tool adapters.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("None active (default deny)"),
            permissions = listOf("No network in baseline"),
            isSupervisory = true
        ),
        AgentRecord(
            id = "A-01",
            role = "Research & Web Intelligence",
            personalName = "Mobius",
            responsibility = "Public web research and source evaluation when explicitly approved in a future phase.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("SourceCatalog (offline read-only)"),
            permissions = listOf("Network denied in offline baseline")
        ),
        AgentRecord(
            id = "A-02",
            role = "Mathematics & Calculation",
            personalName = "Unassigned",
            responsibility = "Exact arithmetic, unit ratios and deterministic local calculations.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("SafeMathEvaluator"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-03",
            role = "Phone / Location Tracking",
            personalName = "Unassigned",
            responsibility = "GPS and geofencing when explicit OS location permission is granted.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("Unavailable in offline baseline"),
            permissions = listOf("ACCESS_COARSE/FINE_LOCATION (not requested)")
        ),
        AgentRecord(
            id = "A-04",
            role = "Hardware / Device Health",
            personalName = "Unassigned",
            responsibility = "Live CPU cores, RAM, storage, battery, temperature, ABI and thermal audit.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("DeviceAuditProvider"),
            permissions = listOf("None (standard Android APIs)")
        ),
        AgentRecord(
            id = "A-05",
            role = "Routing / Travel & ETA",
            personalName = "Unassigned",
            responsibility = "Route planning and ETA estimation when offline maps or approved APIs exist.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("None installed"),
            permissions = listOf("Location & approved route policy")
        ),
        AgentRecord(
            id = "A-06",
            role = "Notifications & Reminders",
            personalName = "Unassigned",
            responsibility = "Local JARVIS alerts, quiet hours and future incoming notification triage.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LocalAlertStore"),
            permissions = listOf("POST_NOTIFICATIONS (optional), NotificationListenerService (Settings)")
        ),
        AgentRecord(
            id = "A-07",
            role = "Coding / Development",
            personalName = "Unassigned",
            responsibility = "65-language pack catalog, offline scratchpad, Hindi/English/Hinglish Tutor and coding experience ledger.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LanguagePackCatalog", "ScratchpadEditor", "TutorLessons", "ExperienceLedger"),
            permissions = listOf("No shell, no Vault access, Run disabled until sandbox verified")
        ),
        AgentRecord(
            id = "A-08",
            role = "Carrier Call Control",
            personalName = "Unassigned",
            responsibility = "Supported Android call handoffs under OS role and permission limits.",
            status = AgentStatus.RESTRICTED,
            allowedTools = listOf("None active"),
            permissions = listOf("Call role/permission eligibility required")
        ),
        AgentRecord(
            id = "A-09",
            role = "Messaging / WhatsApp",
            personalName = "Unassigned",
            responsibility = "Supported messaging handoffs using explicit OS intents or notification RemoteInput.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("None active"),
            permissions = listOf("Notification access or explicit share handoff")
        ),
        AgentRecord(
            id = "A-10",
            role = "File & Document Workspace",
            personalName = "Unassigned",
            responsibility = "User-selected folder and SD card portable workspace via Storage Access Framework.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("SAFDocumentTreeAdapter"),
            permissions = listOf("System folder picker (no broad storage permission)")
        ),
        AgentRecord(
            id = "A-11",
            role = "Image / Video / Media",
            personalName = "Unassigned",
            responsibility = "Local media inspection and processing via zero-permission Photo Picker.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("None active"),
            permissions = listOf("Photo Picker only")
        ),
        AgentRecord(
            id = "A-12",
            role = "MCP Management",
            personalName = "Unassigned",
            responsibility = "Manages approved local MCP tool manifests and schemas.",
            status = AgentStatus.PLANNED,
            allowedTools = listOf("None registered"),
            permissions = listOf("Default deny")
        ),
        AgentRecord(
            id = "A-13",
            role = "Task Planning / Formatting",
            personalName = "Unassigned",
            responsibility = "Local task queue, pause/resume, approvals, cancellation and checkpoints.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LocalTaskRepository"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-14",
            role = "Memory / Knowledge",
            personalName = "Unassigned",
            responsibility = "User-controlled local memory items with search, edit, retention and delete.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LocalMemoryRepository"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-15",
            role = "Security / Privacy / Vault",
            personalName = "Unassigned",
            responsibility = "Android Keystore AES-GCM encrypted local Vault and lock-screen credential gate.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("VaultCrypto", "KeyguardCredentialGate"),
            permissions = listOf("Android Keystore (hardware/OS protected)")
        ),
        AgentRecord(
            id = "A-16",
            role = "Diagnostics / Self-Repair",
            personalName = "Unassigned",
            responsibility = "Bounded privacy-safe diagnostics and least-destructive JARVIS state recovery.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("DiagnosticsRunner", "SafeCheckpointReset"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-17",
            role = "Power / Resource Optimization",
            personalName = "Unassigned",
            responsibility = "Five-state power governor (Deep Sleep, Watch, Active, Task, Recovery) and thermal readouts.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("PowerModeStore", "BatteryAndThermalMonitor"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-18",
            role = "Logs / Observability",
            personalName = "Unassigned",
            responsibility = "Redacted local operational status without capturing secrets or Vault content.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LocalAuditRepository"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-19",
            role = "History / Audit",
            personalName = "Unassigned",
            responsibility = "Append-only action audit trail mapping every sensitive action to its ACT ID.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("LocalAuditRepository"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-20",
            role = "Error Intelligence",
            personalName = "Unassigned",
            responsibility = "Clear error classification, blocker reporting and honest degraded-mode fallbacks.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("ErrorClassifier"),
            permissions = listOf("None required")
        ),
        AgentRecord(
            id = "A-21",
            role = "Voice & Audio Management",
            personalName = "Unassigned",
            responsibility = "On-device Android TTS speech preview & optional push-to-talk tester; wake-word opt-in later.",
            status = AgentStatus.LOCAL_READY,
            allowedTools = listOf("AndroidTtsController", "OptionalSpeechRecognizer"),
            permissions = listOf("RECORD_AUDIO (just-in-time only)")
        ),
        AgentRecord(
            id = "A-22",
            role = "Screen Understanding / Automation",
            personalName = "Unassigned",
            responsibility = "Screen context and allowed user-initiated automation via AccessibilityService.",
            status = AgentStatus.RESTRICTED,
            allowedTools = listOf("None active"),
            permissions = listOf("AccessibilityService (special access, not requested)")
        )
    )

    // Matches docs/REGISTRIES/AI_MODEL_REGISTRY.md — only VOICE-ACTIVE-001 is bundled/verified.
    val modelCandidates: List<ModelCandidate> = listOf(
        ModelCandidate(
            id = "VOICE-ACTIVE-001",
            name = "Mithi Tiny v1 (Satvik · Temporary Testing Voice)",
            role = "Offline Neural TTS (ONNX Runtime 1.32.0 CPU)",
            version = "Oomni/mithi-tiny @ b56ed156",
            sizeEstimate = "~9.9 MB weights (+ dictionaries)",
            license = "Apache-2.0 (NOTICE bundled)",
            status = "TEMPORARY_TESTING_VOICE_ACTIVE",
            notes = "Temporary owner-approved Main Assistant voice (EN/HI/Hinglish, 24 kHz mono). Preserves ASSET-007 separately without substitution.",
            suitableForPhone = true
        ),
        ModelCandidate(
            id = "MODEL-CAND-001",
            name = "Shruti Hindi",
            role = "ASR (Speech-to-Text)",
            version = "v1.0.0 report (2026-10-19)",
            sizeEstimate = "29.5 MB quantized",
            license = "Apache-2.0 (confirm notices)",
            status = "CANDIDATE_ONLY",
            notes = "Offline Hindi ASR candidate. Not downloaded or installed in baseline.",
            suitableForPhone = true
        ),
        ModelCandidate(
            id = "MODEL-CAND-002",
            name = "sherpa-onnx",
            role = "Local Speech Runtime (not a model)",
            version = "Exact release not pinned",
            sizeEstimate = "Artifact-dependent",
            license = "Top-level reviewed; verify artifact",
            status = "CANDIDATE_ONLY",
            notes = "Supports ASR/TTS/VAD/speaker-ID locally. Requires ABI & device benchmark.",
            suitableForPhone = true
        ),
        ModelCandidate(
            id = "MODEL-CAND-003",
            name = "Maya 2 Native",
            role = "TTS (Text-to-Speech)",
            version = "Checkpoint 1.0 (2026-10-25)",
            sizeEstimate = "~5 GB BF16 / ~9.2 GB peak",
            license = "Apache-2.0 + upstream notices",
            status = "NOT_SUITABLE_FOR_PHONE_BASELINE",
            notes = "Exceeds 4 GB phone RAM budget by a wide margin. Excluded from handset baseline.",
            suitableForPhone = false
        ),
        ModelCandidate(
            id = "MODEL-CAND-004",
            name = "Indic-Transcribe-Flex",
            role = "Unknown",
            version = "No verified source",
            sizeEstimate = "Unknown",
            license = "Unknown",
            status = "UNVERIFIED · DO NOT USE",
            notes = "No verified provenance or checksum. Blocked by governance rules.",
            suitableForPhone = false
        ),
        ModelCandidate(
            id = "MODEL-CAND-005",
            name = "Local Code-Capable LLM",
            role = "Code generation & explanation",
            version = "Not selected",
            sizeEstimate = "TBD (quantized)",
            license = "TBD",
            status = "RESEARCH_REQUIRED",
            notes = "Placeholder for offline code model evaluation on target hardware.",
            suitableForPhone = true
        ),
        ModelCandidate(
            id = "RUNTIME-CAND-001",
            name = "LiteRT-LM",
            role = "Local Inference Runtime",
            version = "API reviewed 2026-12-25",
            sizeEstimate = "Not measured",
            license = "Dependency notices pending",
            status = "CANDIDATE_ONLY",
            notes = "Primary runtime candidate for on-device Kotlin integration. CPU baseline first.",
            suitableForPhone = true
        ),
        ModelCandidate(
            id = "RUNTIME-CAND-002",
            name = "llama.cpp Android",
            role = "Local Inference Runtime (GGUF)",
            version = "Pin commit before build",
            sizeEstimate = "ABI-dependent",
            license = "Source notices pending",
            status = "CANDIDATE_ONLY",
            notes = "Second runtime candidate for GGUF quantization benchmarks.",
            suitableForPhone = true
        )
    )

    val tutorLessons: List<TutorLesson> = listOf(
        TutorLesson(
            id = "TUTOR-PY-01",
            language = "Python",
            level = "Beginner",
            title = "Variables & Safe f-strings",
            explanationEn = "Python stores values in named variables without explicit type keywords. Use f-strings to format clean text output.",
            explanationHi = "Python में बिना type keyword लिखे variables बनाए जाते हैं। साफ़ text output के लिए f-string (f\"...\") का उपयोग करें।",
            explanationHinglish = "Python mein bina type keyword likhe variable ban jaata hai. Clean output dikhane ke liye f-string use karo, jaise f\"Namaste {name}\".",
            snippet = "device = \"POCO M6 5G\"\nram_gb = 4\nprint(f\"{device}: {ram_gb} GB physical RAM\")",
            exercise = "Write a Python print statement using an f-string that displays variable `mode`.",
            hint = "Start with print(f\"...\") and place {mode} inside curly braces.",
            expectedKeyword = "{mode}"
        ),
        TutorLesson(
            id = "TUTOR-KT-01",
            language = "Kotlin",
            level = "Beginner",
            title = "Null Safety with val & ?:",
            explanationEn = "Kotlin separates non-null (`String`) and nullable (`String?`) types at compile time. The Elvis operator `?:` supplies a safe fallback.",
            explanationHi = "Kotlin में `String` और `String?` अलग होते हैं जिससे null crash रुकता है। `?:` (Elvis operator) safe default value देता है।",
            explanationHinglish = "Kotlin compile-time par hi null errors pakad leta hai. Agar value null ho sakti hai to `String?` likho aur `?:` se safe fallback do.",
            snippet = "val localModel: String? = null\nval label = localModel ?: \"No model installed\"\nprintln(label)",
            exercise = "Use the Elvis operator `?:` to default nullable `lang` to \"AUTO\".",
            hint = "Pattern: val selected = lang ?: \"AUTO\"",
            expectedKeyword = "?:"
        ),
        TutorLesson(
            id = "TUTOR-SQL-01",
            language = "SQL",
            level = "Beginner",
            title = "Parameterized Safe Queries",
            explanationEn = "Always use bound `?` placeholders instead of string concatenation to prevent SQL injection and syntax bugs.",
            explanationHi = "SQL query में सीधे user text जोड़ने के बजाय हमेशा `?` parameter placeholder का उपयोग करें ताकि सुरक्षा बनी रहे।",
            explanationHinglish = "SQL query mein string concatenation mat karo. Hamesha `?` placeholder use karo taaki SQL injection aur bugs na hon.",
            snippet = "SELECT id, title, status\nFROM tasks\nWHERE status = ?\nORDER BY updated_at DESC;",
            exercise = "Write a SELECT query using a `?` placeholder to filter `memory_items` by `language_tag`.",
            hint = "WHERE language_tag = ?",
            expectedKeyword = "?"
        ),
        TutorLesson(
            id = "TUTOR-JSON-01",
            language = "JSON",
            level = "Beginner",
            title = "Pack Manifest Structure",
            explanationEn = "JSON manifests require double-quoted keys, no trailing commas, and explicit boolean/number types.",
            explanationHi = "JSON में हर key double quotes में होनी चाहिए, आखिरी item के बाद comma नहीं लगता, और true/false बिना quotes के होते हैं।",
            explanationHinglish = "JSON manifest mein saari keys double quotes mein hoti hain aur trailing comma allowed nahi hai.",
            snippet = "{\n  \"packId\": \"LANG-PYTHON\",\n  \"supportLevel\": \"L0\",\n  \"runtimeInstalled\": false\n}",
            exercise = "Write a JSON snippet setting `\"network\"` to `\"DENY\"`.",
            hint = "{ \"network\": \"DENY\" }",
            expectedKeyword = "\"DENY\""
        )
    )

    val phaseSummary: List<Triple<String, String, String>> = listOf(
        Triple("Phase 1", "Python Mind + Local AI Engine", "Contracts & planning complete · 50 tests NOT RUN"),
        Triple("Phase 2", "Native Android + SD Card + Voice/Identity", "Native Compose shell implemented here · 50 tests NOT RUN"),
        Triple("Phase 3", "Full Integration + Cross-Device + Release", "Pending hardware audit & local model · 50 tests NOT RUN")
    )
}
