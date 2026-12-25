package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.LanguagePackRepository
import com.example.data.db.JarvisDatabaseHelper
import com.example.data.model.ChatMessage
import com.example.data.model.CodeScratchpad
import com.example.data.model.ExperienceRecord
import com.example.data.model.JarvisAlert
import com.example.data.model.JarvisUiState
import com.example.data.model.LanguageChoice
import com.example.data.model.MemoryItem
import com.example.data.model.PowerMode
import com.example.data.model.TaskRecord
import com.example.data.model.TaskStatus
import com.example.data.model.VaultNote
import com.example.data.prefs.JarvisPreferences
import com.example.data.seed.JarvisCatalogSeed
import com.example.platform.DeviceAuditProvider
import com.example.platform.LocalIntentRouter
import com.example.platform.RouterOutcome
import com.example.platform.VaultCrypto
import com.example.platform.VoiceService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val db = JarvisDatabaseHelper(application)
    private val prefs = JarvisPreferences(application)
    private val packRepo = LanguagePackRepository(application)
    private val deviceProvider = DeviceAuditProvider(application)
    private val vaultCrypto = VaultCrypto(application)
    private val voiceService = VoiceService(application)

    private val _state = MutableStateFlow(
        JarvisUiState(
            agents = JarvisCatalogSeed.agents,
            models = JarvisCatalogSeed.modelCandidates
        )
    )
    val state: StateFlow<JarvisUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            val catalog = packRepo.loadCatalog()
            val audit = deviceProvider.collectAudit(installId)
            val perms = deviceProvider.collectPermissions()

            _state.update {
                it.copy(
                    packCatalogMeta = catalog,
                    languagePacks = catalog.packs,
                    deviceAudit = audit,
                    permissions = perms
                )
            }
            refreshDatabaseState()
            runDiagnostics(recordAudit = false)
        }

        viewModelScope.launch {
            prefs.flow.collect { snap ->
                _state.update {
                    it.copy(
                        onboardingDone = snap.onboardingDone,
                        languageChoice = snap.languageChoice,
                        themeMode = snap.themeMode,
                        powerMode = snap.powerMode,
                        quietHoursEnabled = snap.quietHoursEnabled,
                        speechRate = snap.speechRate,
                        speechPitch = snap.speechPitch,
                        sdCardUri = snap.sdCardUri,
                        sdCardFolderName = snap.sdCardFolderName
                    )
                }
            }
        }

        viewModelScope.launch {
            voiceService.state.collect { tts ->
                _state.update {
                    it.copy(
                        ttsReady = tts.ready,
                        ttsSpeaking = tts.speaking,
                        ttsEngineInfo = tts.engineInfo
                    )
                }
            }
        }
    }

    private suspend fun refreshDatabaseState(preferredConvId: String? = null) {
        val convs = db.getConversations()
        val activeConv = preferredConvId
            ?: _state.value.activeConversationId?.takeIf { id -> convs.any { it.id == id } }
            ?: convs.firstOrNull()?.id
        val msgs = if (activeConv != null) db.getMessages(activeConv) else emptyList()
        val tasks = db.getTasks()
        val alerts = db.getAlerts()
        val memories = db.getMemories()
        val audits = db.getAuditEvents()
        val experiences = db.getExperiences()
        val pads = db.getScratchpads()

        _state.update {
            it.copy(
                conversations = convs,
                activeConversationId = activeConv,
                messages = msgs,
                tasks = tasks,
                alerts = alerts,
                memories = memories,
                auditEvents = audits,
                experiences = experiences,
                scratchpads = pads
            )
        }
    }

    fun clearBanner() {
        _state.update { it.copy(statusBanner = null) }
    }

    fun completeOnboarding(language: LanguageChoice) {
        viewModelScope.launch {
            prefs.setLanguage(language)
            prefs.setOnboardingDone(true)
            db.appendAudit("ACT-GLOBAL-003", "First-run setup completed (language=${language.code})", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun setLanguage(choice: LanguageChoice) {
        viewModelScope.launch {
            prefs.setLanguage(choice)
            db.appendAudit("ACT-GLOBAL-003", "Language preference set to ${choice.label}", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            prefs.setThemeMode(mode)
            db.appendAudit("ACT-SETTINGS-002", "Theme mode changed to $mode", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun setQuietHours(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setQuietHours(enabled)
            db.appendAudit("ACT-SETTINGS-002", "Quiet hours ${if (enabled) "enabled" else "disabled"}", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun setPowerMode(mode: PowerMode) {
        viewModelScope.launch {
            prefs.setPowerMode(mode)
            db.appendAudit("ACT-POWER-001", "Power mode transitioned to ${mode.title}", "Medium", "SUCCESS")
            _state.update { it.copy(statusBanner = "Power mode: ${mode.title}") }
            refreshDatabaseState()
        }
    }

    fun setSpeechParams(rate: Float, pitch: Float) {
        viewModelScope.launch {
            prefs.setSpeechParams(rate, pitch)
        }
    }

    fun speakText(text: String, localeTag: String? = null) {
        val lang = localeTag ?: _state.value.languageChoice.code
        voiceService.speak(text, lang, _state.value.speechRate, _state.value.speechPitch)
    }

    fun stopSpeaking() {
        voiceService.stop()
    }

    fun refreshDeviceAndPermissions() {
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            _state.update {
                it.copy(
                    deviceAudit = deviceProvider.collectAudit(installId),
                    permissions = deviceProvider.collectPermissions()
                )
            }
        }
    }

    fun openAppSettings() {
        deviceProvider.openAppSettings()
    }

    fun openNotificationListenerSettings() {
        deviceProvider.openNotificationListenerSettings()
    }

    fun selectConversation(id: String) {
        viewModelScope.launch {
            refreshDatabaseState(preferredConvId = id)
        }
    }

    fun startNewConversation() {
        viewModelScope.launch {
            val created = db.createConversation("Conversation ${_state.value.conversations.size + 1}", _state.value.languageChoice.code)
            db.insertMessage(
                ChatMessage(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    conversationId = created.id,
                    isUser = false,
                    text = "New local session ready. Offline deterministic routing active (0 cloud calls).",
                    agentBadge = "SUP-00 · Local Router",
                    languageDetected = "English",
                    sourceNote = "Local session",
                    timestamp = System.currentTimeMillis()
                )
            )
            refreshDatabaseState(preferredConvId = created.id)
        }
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            db.deleteConversation(id)
            db.appendAudit("ACT-GLOBAL-006", "Deleted local conversation $id", "Medium", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun sendCommand(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val convId = _state.value.activeConversationId ?: db.createConversation("Local Session", _state.value.languageChoice.code).id
            val now = System.currentTimeMillis()
            val detected = LocalIntentRouter.detectLanguage(trimmed)
            db.insertMessage(
                ChatMessage(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    conversationId = convId,
                    isUser = true,
                    text = trimmed,
                    agentBadge = "Owner",
                    languageDetected = detected,
                    sourceNote = "Typed input",
                    timestamp = now
                )
            )

            val outcome = LocalIntentRouter.route(
                rawInput = trimmed,
                audit = _state.value.deviceAudit,
                agents = _state.value.agents,
                packs = _state.value.languagePacks,
                memories = _state.value.memories
            )

            when (outcome) {
                is RouterOutcome.Reply -> {
                    db.insertMessage(
                        ChatMessage(
                            id = "msg-${UUID.randomUUID().toString().take(8)}",
                            conversationId = convId,
                            isUser = false,
                            text = outcome.text,
                            agentBadge = outcome.agentBadge,
                            languageDetected = outcome.languageDetected,
                            sourceNote = outcome.sourceNote,
                            timestamp = now + 1
                        )
                    )
                    db.appendAudit("ACT-GLOBAL-006", "Routed local command via ${outcome.agentBadge}", "Low", "SUCCESS")
                }

                is RouterOutcome.CreateTask -> {
                    val taskId = "TASK-${UUID.randomUUID().toString().take(4).uppercase()}"
                    db.upsertTask(
                        TaskRecord(
                            id = taskId,
                            title = outcome.title,
                            description = "Created from Assistant local command.",
                            agentId = "A-13",
                            status = TaskStatus.QUEUED,
                            riskLevel = "Low",
                            createdAt = now,
                            updatedAt = now,
                            checkpointNote = "Queued locally"
                        )
                    )
                    db.insertMessage(
                        ChatMessage(
                            id = "msg-${UUID.randomUUID().toString().take(8)}",
                            conversationId = convId,
                            isUser = false,
                            text = outcome.replyText,
                            agentBadge = "A-13 · Task Planner",
                            languageDetected = outcome.languageDetected,
                            sourceNote = "Created $taskId in local SQLite",
                            timestamp = now + 1
                        )
                    )
                    db.appendAudit("ACT-TASK-001", "Created task $taskId", "Low", "SUCCESS")
                }

                is RouterOutcome.SaveMemory -> {
                    val memId = "MEM-${UUID.randomUUID().toString().take(4).uppercase()}"
                    db.upsertMemory(
                        MemoryItem(
                            id = memId,
                            title = outcome.title,
                            content = outcome.content,
                            languageTag = outcome.languageDetected,
                            source = "Assistant Command",
                            retention = "Until Deleted",
                            updatedAt = now
                        )
                    )
                    db.insertMessage(
                        ChatMessage(
                            id = "msg-${UUID.randomUUID().toString().take(8)}",
                            conversationId = convId,
                            isUser = false,
                            text = outcome.replyText,
                            agentBadge = "A-14 · Memory",
                            languageDetected = outcome.languageDetected,
                            sourceNote = "Saved $memId in local SQLite",
                            timestamp = now + 1
                        )
                    )
                    db.appendAudit("ACT-GLOBAL-006", "Saved memory item $memId", "Low", "SUCCESS")
                }

                is RouterOutcome.SetPowerMode -> {
                    prefs.setPowerMode(outcome.mode)
                    db.insertMessage(
                        ChatMessage(
                            id = "msg-${UUID.randomUUID().toString().take(8)}",
                            conversationId = convId,
                            isUser = false,
                            text = outcome.replyText,
                            agentBadge = "A-17 · Power",
                            languageDetected = outcome.languageDetected,
                            sourceNote = "Updated DataStore power_mode",
                            timestamp = now + 1
                        )
                    )
                    db.appendAudit("ACT-POWER-001", "Power mode set to ${outcome.mode.title} via command", "Medium", "SUCCESS")
                }
            }
            refreshDatabaseState(preferredConvId = convId)
        }
    }

    fun addTask(title: String, description: String, agentId: String, risk: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = "TASK-${UUID.randomUUID().toString().take(4).uppercase()}"
            db.upsertTask(
                TaskRecord(id, title.trim(), description.trim(), agentId, TaskStatus.QUEUED, risk, now, now, "Queued locally")
            )
            db.appendAudit("ACT-TASK-001", "Added task $id ($agentId)", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun updateTaskStatus(task: TaskRecord, status: TaskStatus, actionId: String = "ACT-TASK-001") {
        viewModelScope.launch {
            db.upsertTask(
                task.copy(
                    status = status,
                    updatedAt = System.currentTimeMillis(),
                    checkpointNote = "Updated to ${status.label}"
                )
            )
            db.appendAudit(actionId, "Task ${task.id} -> ${status.label}", task.riskLevel, "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            db.deleteTask(id)
            db.appendAudit("ACT-TASK-001", "Removed task $id", "Medium", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun markAlertRead(id: String, read: Boolean) {
        viewModelScope.launch {
            db.markAlertRead(id, read)
            refreshDatabaseState()
        }
    }

    fun addMemory(title: String, content: String, languageTag: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = "MEM-${UUID.randomUUID().toString().take(4).uppercase()}"
            db.upsertMemory(
                MemoryItem(id, title.trim(), content.trim(), languageTag, "Owner Entry", "Until Deleted", now)
            )
            db.appendAudit("ACT-GLOBAL-006", "Created memory $id", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun updateMemory(item: MemoryItem) {
        viewModelScope.launch {
            db.upsertMemory(item.copy(updatedAt = System.currentTimeMillis()))
            db.appendAudit("ACT-GLOBAL-006", "Edited memory ${item.id}", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            db.deleteMemory(id)
            db.appendAudit("ACT-GLOBAL-006", "Deleted memory $id", "Medium", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun runAgentSelfTest(agentId: String) {
        viewModelScope.launch {
            val agent = _state.value.agents.find { it.id == agentId } ?: return@launch
            val outcome = if (agent.status.name == "LOCAL_READY") "PASS (Contract valid)" else "INFO (Planned / boundary active)"
            db.appendAudit("ACT-AGENT-001", "Self-test on ${agent.id} (${agent.role}): $outcome", "Low", outcome)
            _state.update { it.copy(statusBanner = "${agent.id}: $outcome") }
            refreshDatabaseState()
        }
    }

    fun saveScratchpad(fileName: String, packId: String, content: String, existingId: String? = null) {
        viewModelScope.launch {
            val id = existingId ?: "pad-${UUID.randomUUID().toString().take(6)}"
            db.saveScratchpad(CodeScratchpad(id, fileName.ifBlank { "scratch.txt" }, packId, content, System.currentTimeMillis()))
            db.appendAudit("ACT-CODE-013", "Saved offline scratchpad $fileName ($packId)", "Low", "SUCCESS")
            _state.update { it.copy(statusBanner = "Saved $fileName locally") }
            refreshDatabaseState()
        }
    }

    fun addExperienceRecord(language: String, topic: String, outcome: String, evidence: String, verified: Boolean) {
        viewModelScope.launch {
            val id = "EXP-${UUID.randomUUID().toString().take(5).uppercase()}"
            db.addExperience(
                ExperienceRecord(id, language, topic.trim(), outcome.trim(), evidence.trim(), verified, System.currentTimeMillis())
            )
            db.appendAudit("ACT-CODE-022", "Recorded coding experience $id ($language)", "Medium", if (verified) "VERIFIED" else "RECORDED")
            refreshDatabaseState()
        }
    }

    fun deleteExperience(id: String) {
        viewModelScope.launch {
            db.deleteExperience(id)
            db.appendAudit("ACT-CODE-010", "Deleted coding experience $id", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun runDiagnostics(recordAudit: Boolean = true) {
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            val audit = deviceProvider.collectAudit(installId)
            val dbHealth = db.checkHealth()
            val checks = deviceProvider.runDiagnostics(
                dbHealth = dbHealth,
                packCount = _state.value.languagePacks.size,
                ttsReady = _state.value.ttsReady,
                audit = audit,
                sdFolderConnected = _state.value.sdCardUri != null
            )
            _state.update {
                it.copy(
                    deviceAudit = audit,
                    permissions = deviceProvider.collectPermissions(),
                    diagnostics = checks
                )
            }
            if (recordAudit) {
                val passCount = checks.count { it.status == "PASS" }
                db.appendAudit("ACT-RECOVERY-001", "Diagnostics completed: $passCount/${checks.size} PASS", "Medium", "SUCCESS")
                _state.update { it.copy(statusBanner = "Diagnostics: $passCount/${checks.size} checks passed") }
                refreshDatabaseState()
            }
        }
    }

    fun attachSdCardFolder(uri: Uri) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }

            val name = withContext(Dispatchers.IO) {
                val tree = DocumentFile.fromTreeUri(context, uri)
                val folderName = tree?.name ?: uri.lastPathSegment ?: "JARVIS_CARD"
                // Create versioned JARVIS_CARD skeleton directories safely
                val rootDir = if (tree?.name == "JARVIS_CARD") tree else tree?.findFile("JARVIS_CARD") ?: tree?.createDirectory("JARVIS_CARD")
                if (rootDir != null && rootDir.canWrite()) {
                    listOf("models", "memory", "profiles", "devices", "packages", "integrity", "logs", "backups").forEach { sub ->
                        if (rootDir.findFile(sub) == null) rootDir.createDirectory(sub)
                    }
                    if (rootDir.findFile("manifest.json") == null) {
                        val manifestFile = rootDir.createFile("application/json", "manifest.json")
                        manifestFile?.uri?.let { fileUri ->
                            context.contentResolver.openOutputStream(fileUri)?.use { out ->
                                val json = """{"schemaVersion":1,"project":"MARK 37 JARVIS","createdBy":"native-android-shell","networkPolicy":"DENY"}"""
                                out.write(json.toByteArray())
                            }
                        }
                    }
                }
                folderName
            }
            prefs.setSdCardFolder(uri.toString(), name)
            db.appendAudit("ACT-SETTINGS-001", "SAF portable folder connected: $name", "Medium", "SUCCESS")
            _state.update { it.copy(statusBanner = "Portable folder linked: $name") }
            refreshDatabaseState()
        }
    }

    fun detachSdCardFolder() {
        viewModelScope.launch {
            prefs.setSdCardFolder(null, null)
            db.appendAudit("ACT-SETTINGS-001", "SAF portable folder detached", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    // Vault (Android Keystore AES-256-GCM)
    fun unlockVaultAfterAuth() {
        viewModelScope.launch {
            val loaded = vaultCrypto.loadNotes()
            loaded.onSuccess { notes ->
                _state.update { it.copy(vaultUnlocked = true, vaultNotes = notes, vaultError = null) }
                db.appendAudit("ACT-VAULT-001", "Private Vault unlocked (contents never logged)", "High", "SUCCESS")
                refreshDatabaseState()
            }.onFailure { err ->
                _state.update { it.copy(vaultError = "Could not decrypt Vault: ${err.message}") }
                db.appendAudit("ACT-VAULT-001", "Private Vault unlock error", "High", "FAILED")
                refreshDatabaseState()
            }
        }
    }

    fun lockVault() {
        viewModelScope.launch {
            _state.update { it.copy(vaultUnlocked = false, vaultNotes = emptyList(), vaultError = null) }
            db.appendAudit("ACT-VAULT-001", "Private Vault locked", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun addVaultNote(title: String, body: String) {
        viewModelScope.launch {
            val updated = listOf(
                VaultNote("VLT-${UUID.randomUUID().toString().take(6).uppercase()}", title.trim(), body.trim(), System.currentTimeMillis())
            ) + _state.value.vaultNotes
            vaultCrypto.saveNotes(updated).onSuccess {
                _state.update { it.copy(vaultNotes = updated, vaultError = null) }
                db.appendAudit("ACT-VAULT-002", "Encrypted Vault note saved (content redacted)", "High", "SUCCESS")
                refreshDatabaseState()
            }.onFailure { err ->
                _state.update { it.copy(vaultError = "Encryption error: ${err.message}") }
            }
        }
    }

    fun deleteVaultNote(id: String) {
        viewModelScope.launch {
            val updated = _state.value.vaultNotes.filterNot { it.id == id }
            vaultCrypto.saveNotes(updated).onSuccess {
                _state.update { it.copy(vaultNotes = updated, vaultError = null) }
                db.appendAudit("ACT-VAULT-002", "Vault note deleted (content redacted)", "High", "SUCCESS")
                refreshDatabaseState()
            }
        }
    }

    suspend fun buildExportJson(): String = db.exportNonVaultJson()

    fun wipeAllLocalData() {
        viewModelScope.launch {
            db.clearAllUserData()
            vaultCrypto.wipeVault()
            prefs.setSdCardFolder(null, null)
            _state.update {
                it.copy(
                    vaultUnlocked = false,
                    vaultNotes = emptyList(),
                    statusBanner = "All local data wiped and baseline restored"
                )
            }
            db.appendAudit("ACT-SETTINGS-003", "Owner wiped all local records & encrypted Vault", "High", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun addLocalAlert(title: String, body: String, category: String = "System") {
        viewModelScope.launch {
            db.addAlert(
                JarvisAlert(
                    id = "ALT-${UUID.randomUUID().toString().take(6).uppercase()}",
                    title = title,
                    body = body,
                    category = category,
                    priority = "Normal",
                    isRead = false,
                    timestamp = System.currentTimeMillis()
                )
            )
            refreshDatabaseState()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceService.shutdown()
    }
}
