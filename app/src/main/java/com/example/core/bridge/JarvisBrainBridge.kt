package com.example.core.bridge

import com.example.data.model.AgentRecord
import com.example.data.model.DeviceAudit
import com.example.data.model.LanguagePack
import com.example.data.model.MemoryItem
import com.example.data.model.PowerMode
import com.example.platform.LocalIntentRouter
import com.example.platform.RouterOutcome
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.text.Normalizer
import java.util.Locale
import java.util.UUID

enum class BrainRuntimeKind(val label: String, val isVerified: Boolean) {
    KOTLIN_OFFLINE_ADAPTER("Kotlin In-Process Offline Adapter", true),
    CHAQUOPY_CANDIDATE_UNVERIFIED("Chaquopy 17.2.0 / Python 3.13 (CANDIDATE / UNVERIFIED)", false)
}

enum class BrainExecutionStatus {
    OK,
    MODEL_UNAVAILABLE,
    THERMAL_DEFERRED,
    LOW_MEMORY_BLOCKED,
    INPUT_REJECTED,
    POLICY_BLOCKED,
    CANCELLED
}

enum class BrainScriptType {
    LATIN,
    DEVANAGARI,
    MIXED,
    OTHER
}

data class BrainRequest(
    val requestId: String = UUID.randomUUID().toString().take(12),
    val text: String,
    val localeHint: String? = null,
    val requireModel: Boolean = false,
    val maxInputChars: Int = 4096
)

data class BrainHealth(
    val runtimeKind: BrainRuntimeKind,
    val offlineOnly: Boolean,
    val modelInstalledCount: Int,
    val chaquopyStatus: String,
    val pythonPackageCanonicalPath: String = "brain/jarvis_brain/"
)

data class BrainResponse(
    val requestId: String,
    val status: BrainExecutionStatus,
    val replyText: String,
    val originalText: String,
    val normalizedText: String,
    val wasTruncated: Boolean,
    val scriptType: BrainScriptType,
    val languageDetected: String,
    val agentBadge: String,
    val sourceNote: String,
    val runtimeUsed: BrainRuntimeKind,
    val routerOutcome: RouterOutcome? = null,
    val warnings: List<String> = emptyList()
)

interface JarvisBrainBridge {
    val runtimeKind: BrainRuntimeKind
    fun health(installedVerifiedModels: Int): BrainHealth
    suspend fun process(
        request: BrainRequest,
        audit: DeviceAudit?,
        powerMode: PowerMode,
        agents: List<AgentRecord>,
        packs: List<LanguagePack>,
        memories: List<MemoryItem>,
        tasks: List<com.example.data.model.TaskRecord> = emptyList(),
        voiceSummary: String = "Mithi Tiny v1 (Satvik · temporary testing default) active; ASSET-007 preserved separately."
    ): BrainResponse
}

/**
 * Narrow, typed, lifecycle-safe Kotlin offline adapter aligned with Phase 1 `brain/jarvis_brain/`
 * contracts. Executes off the main thread, supports cooperative cancellation, enforces offline-only
 * policy gates, and leaves Chaquopy explicitly marked CANDIDATE / UNVERIFIED on AGP 9.1.1.
 */
class KotlinOfflineBrainBridge : JarvisBrainBridge {

    override val runtimeKind: BrainRuntimeKind = BrainRuntimeKind.KOTLIN_OFFLINE_ADAPTER

    override fun health(installedVerifiedModels: Int): BrainHealth = BrainHealth(
        runtimeKind = runtimeKind,
        offlineOnly = true,
        modelInstalledCount = installedVerifiedModels,
        chaquopyStatus = "CANDIDATE / UNVERIFIED (AGP 9.1.1 + Kotlin 2.2.10)",
        pythonPackageCanonicalPath = "brain/jarvis_brain/"
    )

    override suspend fun process(
        request: BrainRequest,
        audit: DeviceAudit?,
        powerMode: PowerMode,
        agents: List<AgentRecord>,
        packs: List<LanguagePack>,
        memories: List<MemoryItem>,
        tasks: List<com.example.data.model.TaskRecord>,
        voiceSummary: String
    ): BrainResponse = withContext(Dispatchers.Default) {
        yield()
        val raw = request.text
        if (raw.contains('\u0000')) {
            return@withContext rejected(request, raw, "Null byte in input rejected by bridge parser.")
        }
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return@withContext rejected(request, raw, "Empty input rejected; enter a command in EN / हिंदी / Hinglish.")
        }

        // Security boundary: reject explicit remote endpoints or shell injection patterns.
        val lower = trimmed.lowercase(Locale.ROOT)
        if (lower.contains("http://") || lower.contains("https://")) {
            return@withContext BrainResponse(
                requestId = request.requestId,
                status = BrainExecutionStatus.POLICY_BLOCKED,
                replyText = "Offline policy blocked remote endpoint URL. Zero network calls are permitted.",
                originalText = raw,
                normalizedText = trimmed,
                wasTruncated = false,
                scriptType = detectScript(trimmed),
                languageDetected = LocalIntentRouter.detectLanguage(trimmed),
                agentBadge = "Policy Gate",
                sourceNote = "NETWORK_FORBIDDEN (offline-only)",
                runtimeUsed = runtimeKind,
                warnings = listOf("Blocked remote URL in offline baseline.")
            )
        }
        if (containsUnsafeShellOrTraversal(trimmed)) {
            return@withContext BrainResponse(
                requestId = request.requestId,
                status = BrainExecutionStatus.POLICY_BLOCKED,
                replyText = "Blocked unsafe shell or path traversal sequence at typed bridge policy gate.",
                originalText = raw,
                normalizedText = trimmed,
                wasTruncated = false,
                scriptType = detectScript(trimmed),
                languageDetected = LocalIntentRouter.detectLanguage(trimmed),
                agentBadge = "Policy Gate",
                sourceNote = "SHELL_OR_PATH_FORBIDDEN",
                runtimeUsed = runtimeKind,
                warnings = listOf("Blocked shell/path sequence.")
            )
        }

        val maxChars = request.maxInputChars.coerceAtLeast(16)
        val wasTruncated = trimmed.length > maxChars
        val bounded = if (wasTruncated) trimmed.take(maxChars) else trimmed
        val normalized = Normalizer.normalize(bounded, Normalizer.Form.NFC)
        val warnings = if (wasTruncated) {
            listOf("Input length ${trimmed.length} exceeded maxInputChars=$maxChars; bounded safely.")
        } else {
            emptyList()
        }
        val script = detectScript(bounded)

        if (powerMode == PowerMode.RECOVERY && request.requireModel) {
            return@withContext BrainResponse(
                requestId = request.requestId,
                status = BrainExecutionStatus.THERMAL_DEFERRED,
                replyText = "Device is in Recovery / Safety mode; heavy model tasks are deferred.",
                originalText = bounded,
                normalizedText = normalized,
                wasTruncated = wasTruncated,
                scriptType = script,
                languageDetected = LocalIntentRouter.detectLanguage(bounded),
                agentBadge = "Power Governor",
                sourceNote = "Deferred in Recovery mode",
                runtimeUsed = runtimeKind,
                warnings = warnings
            )
        }

        if (audit != null && audit.lowMemory && request.requireModel) {
            return@withContext BrainResponse(
                requestId = request.requestId,
                status = BrainExecutionStatus.LOW_MEMORY_BLOCKED,
                replyText = "Low-memory guard active (${audit.availRamMb} MB free); model task blocked.",
                originalText = bounded,
                normalizedText = normalized,
                wasTruncated = wasTruncated,
                scriptType = script,
                languageDetected = LocalIntentRouter.detectLanguage(bounded),
                agentBadge = "Memory Guard",
                sourceNote = "LOW_MEMORY_BLOCKED",
                runtimeUsed = runtimeKind,
                warnings = warnings
            )
        }

        try {
            yield()
            val outcome = LocalIntentRouter.route(
                rawInput = normalized,
                audit = audit,
                agents = agents,
                packs = packs,
                memories = memories,
                tasks = tasks,
                voiceSummary = voiceSummary
            )
            val (replyText, badge, langDetected, sourceNote) = when (outcome) {
                is RouterOutcome.Reply -> Quad(outcome.text, outcome.agentBadge, outcome.languageDetected, outcome.sourceNote)
                is RouterOutcome.CreateTask -> Quad(outcome.replyText, "A-13 · Task Planner", outcome.languageDetected, "Queued in local SQLite")
                is RouterOutcome.SaveMemory -> Quad(outcome.replyText, "A-14 · Memory", outcome.languageDetected, "Saved in local SQLite")
                is RouterOutcome.SetPowerMode -> Quad(outcome.replyText, "A-17 · Power", outcome.languageDetected, "Updated local Power Governor")
                is RouterOutcome.LaunchAction -> Quad(outcome.replyText, outcome.agentBadge, outcome.languageDetected, outcome.sourceNote)
            }
            val finalStatus = if (request.requireModel || sourceNote.contains("0 models", ignoreCase = true)) {
                BrainExecutionStatus.MODEL_UNAVAILABLE
            } else {
                BrainExecutionStatus.OK
            }
            BrainResponse(
                requestId = request.requestId,
                status = finalStatus,
                replyText = replyText,
                originalText = bounded,
                normalizedText = normalized,
                wasTruncated = wasTruncated,
                scriptType = script,
                languageDetected = langDetected,
                agentBadge = badge,
                sourceNote = "$sourceNote · ${runtimeKind.label}",
                runtimeUsed = runtimeKind,
                routerOutcome = outcome,
                warnings = warnings
            )
        } catch (ce: CancellationException) {
            throw ce
        }
    }

    private fun rejected(req: BrainRequest, raw: String, message: String) = BrainResponse(
        requestId = req.requestId,
        status = BrainExecutionStatus.INPUT_REJECTED,
        replyText = message,
        originalText = raw,
        normalizedText = raw.trim(),
        wasTruncated = false,
        scriptType = detectScript(raw),
        languageDetected = "Unknown",
        agentBadge = "Input Validator",
        sourceNote = "VALIDATION_ERROR",
        runtimeUsed = runtimeKind
    )

    private fun detectScript(text: String): BrainScriptType {
        var hasDevanagari = false
        var hasLatin = false
        for (ch in text) {
            when {
                ch in '\u0900'..'\u0963' || ch in '\u0970'..'\u097F' -> hasDevanagari = true
                ch in 'a'..'z' || ch in 'A'..'Z' -> hasLatin = true
            }
        }
        return when {
            hasDevanagari && hasLatin -> BrainScriptType.MIXED
            hasDevanagari -> BrainScriptType.DEVANAGARI
            hasLatin -> BrainScriptType.LATIN
            else -> BrainScriptType.OTHER
        }
    }

    private fun containsUnsafeShellOrTraversal(text: String): Boolean {
        val lower = text.lowercase(Locale.ROOT)
        return lower.contains("../") ||
            lower.contains("..\\") ||
            lower.contains("$( ") ||
            lower.contains("$(") ||
            lower.contains("rm -rf") ||
            lower.contains("&& sudo")
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)
}
