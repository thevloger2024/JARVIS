package com.example.data.model

import com.example.ai.models.LocalModelManifest
import com.example.ai.models.StagedModelHandle
import com.example.core.bridge.BrainHealth
import com.example.data.sd.CardHealthReport
import com.example.engine.EngineRuntimeSnapshot
import com.example.platform.VoiceIntakeSlot
import com.example.power.PowerGovernorAdvisory
import com.example.security.DeviceIdentitySnapshot
import com.example.voice.Asset007State
import com.example.voice.VoiceEnrollmentState
import com.example.voice.mithi.MithiEngineTelemetry
import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.MithiSpeakerProfile
import com.example.voice.mithi.edge.MithiEdgeSpeaker
import com.example.voice.mithi.edge.MithiEdgeTelemetry
import com.example.voice.mithi.edge.MithiVoiceEngine
import kotlinx.serialization.Serializable

enum class LanguageChoice(val code: String, val label: String, val nativeLabel: String) {
    AUTO("AUTO", "Auto", "Auto (EN / हिं)"),
    HINDI("HI", "Hindi", "हिंदी"),
    ENGLISH("EN", "English", "English"),
    HINGLISH("HINGLISH", "Hinglish", "Hinglish")
}

enum class PowerMode(
    val id: String,
    val title: String,
    val summary: String,
    val modelPolicy: String
) {
    DEEP_SLEEP("DEEP_SLEEP", "Deep Sleep", "No active model. Minimal standby; waits for user open or OS event.", "Unloaded"),
    WATCH("WATCH", "Watch", "Lightweight local checks only. No polling or wake locks.", "Unloaded"),
    ACTIVE("ACTIVE", "Active", "Foreground typed/voice workspace and instant local routing.", "On-demand only"),
    TASK("TASK", "Task", "Bounded local task execution with checkpoint and cancellation.", "Reserved when approved"),
    RECOVERY("RECOVERY", "Recovery", "Diagnostics-only mode and least-destructive state recovery.", "Disabled")
}

enum class TaskStatus(val label: String) {
    QUEUED("Queued"),
    RUNNING("Running"),
    PAUSED("Paused"),
    APPROVAL_NEEDED("Approval Needed"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    BLOCKED("Blocked")
}

enum class AgentStatus(val label: String) {
    LOCAL_READY("Local Ready"),
    PLANNED("Planned"),
    RESTRICTED("Restricted")
}

data class Conversation(
    val id: String,
    val title: String,
    val languageTag: String,
    val updatedAt: Long,
    val messageCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val isUser: Boolean,
    val text: String,
    val agentBadge: String,
    val languageDetected: String,
    val sourceNote: String,
    val timestamp: Long
)

data class AgentRecord(
    val id: String,
    val role: String,
    val personalName: String,
    val responsibility: String,
    val status: AgentStatus,
    val allowedTools: List<String>,
    val permissions: List<String>,
    val modelAssignment: String = "0 installed (local adapter pending)",
    val isSupervisory: Boolean = false
)

data class TaskRecord(
    val id: String,
    val title: String,
    val description: String,
    val agentId: String,
    val status: TaskStatus,
    val riskLevel: String,
    val createdAt: Long,
    val updatedAt: Long,
    val checkpointNote: String = ""
)

data class JarvisAlert(
    val id: String,
    val title: String,
    val body: String,
    val category: String,
    val priority: String,
    val isRead: Boolean,
    val timestamp: Long
)

data class MemoryItem(
    val id: String,
    val title: String,
    val content: String,
    val languageTag: String,
    val source: String,
    val retention: String,
    val updatedAt: Long
)

data class AuditEvent(
    val id: String,
    val actionId: String,
    val summary: String,
    val riskClass: String,
    val outcome: String,
    val timestamp: Long
)

@Serializable
data class LanguagePackCatalog(
    val schemaVersion: Int = 1,
    val project: String = "MARK 37 JARVIS",
    val requirement: String = "JREQ-067",
    val updatedAt: String = "",
    val priorityDevice: String = "",
    val defaultNetworkPolicy: String = "DENY",
    val defaultRuntimeInstallPolicy: String = "NOT_INSTALLED",
    val packs: List<LanguagePack> = emptyList()
)

@Serializable
data class LanguagePack(
    val packId: String,
    val language: String,
    val plannedAndroidCapability: String,
    val toolchainStrategy: String,
    val supportLevel: String = "L0",
    val state: String = "CATALOG_ONLY_OR_CANDIDATE",
    val runtimeInstalled: Boolean = false,
    val verified: Boolean = false,
    val ownerApproval: String = "PENDING"
)

data class ModelCandidate(
    val id: String,
    val name: String,
    val role: String,
    val version: String,
    val sizeEstimate: String,
    val license: String,
    val status: String,
    val notes: String,
    val suitableForPhone: Boolean
)

data class ExperienceRecord(
    val id: String,
    val language: String,
    val topic: String,
    val outcome: String,
    val evidenceNote: String,
    val verified: Boolean,
    val createdAt: Long
)

data class CodeScratchpad(
    val id: String,
    val fileName: String,
    val packId: String,
    val content: String,
    val updatedAt: Long
)

@Serializable
data class VaultNote(
    val id: String,
    val title: String,
    val body: String,
    val updatedAt: Long
)

data class TutorLesson(
    val id: String,
    val language: String,
    val level: String,
    val title: String,
    val explanationEn: String,
    val explanationHi: String,
    val explanationHinglish: String,
    val snippet: String,
    val exercise: String,
    val hint: String,
    val expectedKeyword: String
)

data class DeviceAudit(
    val manufacturer: String,
    val model: String,
    val device: String,
    val hardware: String,
    val androidVersion: String,
    val apiLevel: Int,
    val securityPatch: String,
    val buildFingerprint: String,
    val abis: List<String>,
    val totalRamMb: Long,
    val availRamMb: Long,
    val lowMemory: Boolean,
    val totalStorageGb: Double,
    val availStorageGb: Double,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val batteryHealth: String,
    val isPowerSaveMode: Boolean,
    val thermalStatus: String,
    val locale: String,
    val densityDpi: Int,
    val screenResolution: String,
    val cpuCores: Int,
    val installationId: String
)

data class PermissionInfo(
    val key: String,
    val title: String,
    val purpose: String,
    val androidPermission: String,
    val isGranted: Boolean,
    val isSpecialAccess: Boolean,
    val deniedFallback: String
)

data class DiagnosticCheck(
    val id: String,
    val component: String,
    val status: String, // PASS, WARN, INFO, BLOCKED
    val detail: String,
    val actionHint: String
)

data class JarvisUiState(
    val onboardingDone: Boolean = false,
    val languageChoice: LanguageChoice = LanguageChoice.AUTO,
    val themeMode: String = "SYSTEM",
    val powerMode: PowerMode = PowerMode.ACTIVE,
    val quietHoursEnabled: Boolean = false,
    val speechRate: Float = 1.0f,
    val speechPitch: Float = 1.0f,
    val autoSpeakReplies: Boolean = false,
    val mithiSpeaker: MithiSpeakerProfile = MithiSpeakerProfile.SATVIK,
    val mithiProsodyPreset: MithiProsodyPreset = MithiProsodyPreset.BALANCED,
    val mithiVoiceEngine: MithiVoiceEngine = MithiVoiceEngine.TINY,
    val mithiEdgeSpeaker: MithiEdgeSpeaker = MithiEdgeSpeaker.AHANA,
    val sdCardUri: String? = null,
    val sdCardFolderName: String? = null,
    val deviceLabel: String = "",
    val unsyncedChangesCount: Int = 0,
    val conversations: List<Conversation> = emptyList(),
    val activeConversationId: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val agents: List<AgentRecord> = emptyList(),
    val tasks: List<TaskRecord> = emptyList(),
    val alerts: List<JarvisAlert> = emptyList(),
    val memories: List<MemoryItem> = emptyList(),
    val auditEvents: List<AuditEvent> = emptyList(),
    val languagePacks: List<LanguagePack> = emptyList(),
    val packCatalogMeta: LanguagePackCatalog = LanguagePackCatalog(),
    val models: List<ModelCandidate> = emptyList(),
    val registeredLocalModels: List<LocalModelManifest> = emptyList(),
    val stagedModel: StagedModelHandle? = null,
    val experiences: List<ExperienceRecord> = emptyList(),
    val scratchpads: List<CodeScratchpad> = emptyList(),
    val deviceAudit: DeviceAudit? = null,
    val identitySnapshot: DeviceIdentitySnapshot? = null,
    val permissions: List<PermissionInfo> = emptyList(),
    val diagnostics: List<DiagnosticCheck> = emptyList(),
    val cardHealth: CardHealthReport = CardHealthReport(),
    val powerAdvisory: PowerGovernorAdvisory? = null,
    val brainHealth: BrainHealth? = null,
    val engineSnapshot: EngineRuntimeSnapshot = EngineRuntimeSnapshot(),
    val vaultUnlocked: Boolean = false,
    val vaultNotes: List<VaultNote> = emptyList(),
    val vaultError: String? = null,
    val rateLimitMessage: String? = null,
    val ttsReady: Boolean = false,
    val ttsSpeaking: Boolean = false,
    val ttsEngineInfo: String = "Mithi Tiny v1 (Satvik / Charvi) & Mithi v1 Edge (10 Voices) · OS/Cloud TTS disabled",
    val mithiTelemetry: MithiEngineTelemetry = MithiEngineTelemetry(),
    val mithiEdgeTelemetry: MithiEdgeTelemetry = MithiEdgeTelemetry(),
    val asset007State: Asset007State = Asset007State(),
    val voiceEnrollmentState: VoiceEnrollmentState = VoiceEnrollmentState(),
    val voiceIntakeSlots: List<VoiceIntakeSlot> = emptyList(),
    val statusBanner: String? = null
)
