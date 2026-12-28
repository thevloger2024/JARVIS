package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.models.LocalModelManager
import com.example.ai.models.LocalModelManifest
import com.example.ai.models.ModelStagingResult
import com.example.core.bridge.BrainRequest
import com.example.core.bridge.JarvisBrainBridge
import com.example.core.bridge.KotlinOfflineBrainBridge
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
import com.example.data.sd.CardConnectionState
import com.example.data.sd.CardHealthReport
import com.example.data.sd.CardOperationOutcome
import com.example.data.sd.SdCardArchiveManager
import com.example.data.seed.JarvisCatalogSeed
import com.example.engine.EngineCoordinator
import com.example.engine.MindEnginePipeline
import com.example.notifications.NotificationBridge
import com.example.platform.DeviceAuditProvider
import com.example.platform.LocalIntentRouter
import com.example.platform.RouterOutcome
import com.example.platform.VaultCrypto
import com.example.platform.VoiceService
import com.example.power.PowerGovernor
import com.example.recovery.DiagnosticsRecoveryManager
import com.example.security.DeviceIdentityManager
import com.example.security.UnlockRateLimiter
import com.example.voice.Asset007VoiceManager
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiEngineTelemetry
import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.MithiSpeakerProfile
import com.example.voice.mithi.edge.MithiEdgeSpeaker
import com.example.voice.mithi.edge.MithiEdgeTelemetry
import com.example.voice.mithi.edge.MithiVoiceEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.UUID

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val db = JarvisDatabaseHelper(application)
    private val prefs = JarvisPreferences(application)
    private val packRepo = LanguagePackRepository(application)
    private val deviceProvider = DeviceAuditProvider(application)
    private val vaultCrypto = VaultCrypto(application)
    private val voiceService = VoiceService(application)
    private val brainBridge: JarvisBrainBridge = KotlinOfflineBrainBridge()
    private val engineCoordinator = EngineCoordinator(engine = com.example.engine.LlamaCppInferenceEngine())
    private val mindPipeline = MindEnginePipeline(coordinator = engineCoordinator, bridge = brainBridge)
    private val identityManager = DeviceIdentityManager(application)
    private val sdArchiveManager = SdCardArchiveManager(application)
    private val localModelManager = LocalModelManager(application)
    private val notificationBridge = NotificationBridge(application)
    private val vaultRateLimiter = UnlockRateLimiter()
    private val json = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow(
        JarvisUiState(
            agents = JarvisCatalogSeed.agents,
            models = JarvisCatalogSeed.modelCandidates,
            voiceIntakeSlots = voiceService.intakeSlots,
            brainHealth = brainBridge.health(0),
            engineSnapshot = engineCoordinator.snapshot.value,
            mithiTelemetry = voiceService.mithiTelemetry?.value ?: MithiEngineTelemetry(),
            mithiEdgeTelemetry = voiceService.mithiEdgeTelemetry?.value ?: MithiEdgeTelemetry()
        )
    )
    val state: StateFlow<JarvisUiState> = _state.asStateFlow()

    init {
        notificationBridge.ensureChannel()
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            val prefSnap = prefs.flow.first()
            val catalog = packRepo.loadCatalog()
            val audit = deviceProvider.collectAudit(installId)
            val identity = identityManager.loadOrCreateIdentity(installId, prefSnap.deviceLabel)
            val perms = deviceProvider.collectPermissions()
            val regModels = localModelManager.loadRegisteredManifests()

            _state.update {
                it.copy(
                    packCatalogMeta = catalog,
                    languagePacks = catalog.packs,
                    deviceAudit = audit,
                    identitySnapshot = identity,
                    permissions = perms,
                    registeredLocalModels = regModels,
                    stagedModel = localModelManager.activeHandle,
                    powerAdvisory = PowerGovernor.evaluate(prefSnap.powerMode, audit),
                    brainHealth = brainBridge.health(regModels.size),
                    engineSnapshot = engineCoordinator.snapshot.value
                )
            }
            refreshDatabaseState()
            if (prefSnap.sdCardUri != null) {
                refreshSdCardHealth()
            }
            runDiagnostics(recordAudit = false)
        }

        viewModelScope.launch {
            prefs.flow.collect { snap ->
                val audit = _state.value.deviceAudit
                val speaker = MithiSpeakerProfile.fromId(snap.mithiSpeakerId)
                val prosody = MithiProsodyPreset.fromId(snap.mithiProsodyPresetId)
                val vEngine = MithiVoiceEngine.fromId(snap.mithiVoiceEngineId)
                val edgeSpeaker = MithiEdgeSpeaker.fromId(snap.mithiEdgeSpeakerId)
                voiceService.setMithiSpeaker(speaker)
                voiceService.setMithiEdgeSpeaker(edgeSpeaker)
                voiceService.setMithiProsodyPreset(prosody)
                voiceService.setVoiceEngine(vEngine)
                _state.update {
                    it.copy(
                        onboardingDone = snap.onboardingDone,
                        languageChoice = snap.languageChoice,
                        themeMode = snap.themeMode,
                        powerMode = snap.powerMode,
                        quietHoursEnabled = snap.quietHoursEnabled,
                        speechRate = snap.speechRate,
                        speechPitch = snap.speechPitch,
                        autoSpeakReplies = snap.autoSpeakReplies,
                        mithiSpeaker = speaker,
                        mithiProsodyPreset = prosody,
                        mithiVoiceEngine = vEngine,
                        mithiEdgeSpeaker = edgeSpeaker,
                        sdCardUri = snap.sdCardUri,
                        sdCardFolderName = snap.sdCardFolderName,
                        deviceLabel = snap.deviceLabel,
                        unsyncedChangesCount = snap.unsyncedChangesCount,
                        powerAdvisory = PowerGovernor.evaluate(snap.powerMode, audit)
                    )
                }
            }
        }

        viewModelScope.launch {
            engineCoordinator.snapshot.collect { snap ->
                _state.update { it.copy(engineSnapshot = snap) }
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

        voiceService.mithiTelemetry?.let { telemetryFlow ->
            viewModelScope.launch {
                telemetryFlow.collect { telemetry ->
                    _state.update { it.copy(mithiTelemetry = telemetry) }
                }
            }
        }

        voiceService.mithiEdgeTelemetry?.let { edgeFlow ->
            viewModelScope.launch {
                edgeFlow.collect { telemetry ->
                    _state.update { it.copy(mithiEdgeTelemetry = telemetry) }
                }
            }
        }

        viewModelScope.launch {
            voiceService.asset007State.collect { assetState ->
                _state.update { it.copy(asset007State = assetState) }
            }
        }

        viewModelScope.launch {
            voiceService.enrollmentState.collect { enrollState ->
                _state.update { it.copy(voiceEnrollmentState = enrollState) }
            }
        }
    }

    private suspend fun refreshDatabaseState(preferredConvId: String? = null) {
        val convs = db.getConversations()
        val activeConv = preferredConvId
            ?: _state.value.activeConversationId?.takeIf { id -> convs.any { it.id == id } }
            ?: convs.firstOrNull()?.id
        val msgs = if (activeConv != null) db.getMessages(activeConv) else emptyList()
        _state.update {
            it.copy(
                conversations = convs,
                activeConversationId = activeConv,
                messages = msgs,
                tasks = db.getTasks(),
                alerts = db.getAlerts(),
                memories = db.getMemories(),
                auditEvents = db.getAuditEvents(),
                experiences = db.getExperiences(),
                scratchpads = db.getScratchpads()
            )
        }
    }

    private suspend fun markLocalMutation() {
        prefs.incrementUnsyncedChanges()
    }

    fun clearBanner() = _state.update { it.copy(statusBanner = null) }

    fun showBanner(message: String) = _state.update { it.copy(statusBanner = message) }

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
            val advisory = PowerGovernor.evaluate(mode, _state.value.deviceAudit)
            if (!advisory.heavyOperationsPermitted) {
                if (_state.value.stagedModel != null) {
                    localModelManager.unloadAndPurgeStagedCache()
                }
                voiceService.unloadActiveVoiceModel()
                engineCoordinator.unload("Unloaded due to ${advisory.effectiveMode.title} power mode.")
            }
            db.appendAudit("ACT-POWER-001", "Power mode -> ${mode.title} (effective=${advisory.effectiveMode.title})", "Medium", "SUCCESS")
            _state.update {
                it.copy(
                    powerAdvisory = advisory,
                    stagedModel = localModelManager.activeHandle,
                    statusBanner = advisory.reason
                )
            }
            refreshDatabaseState()
        }
    }

    fun setSpeechParams(rate: Float, pitch: Float) {
        viewModelScope.launch { prefs.setSpeechParams(rate, pitch) }
    }

    fun setMithiVoiceEngine(engine: MithiVoiceEngine) {
        viewModelScope.launch {
            prefs.setMithiVoiceEngineId(engine.id)
            voiceService.setVoiceEngine(engine)
            db.appendAudit("ACT-VOICE-ENG", "Switched offline TTS engine to ${engine.displayName}", "Low", "SUCCESS")
            _state.update {
                it.copy(
                    mithiVoiceEngine = engine,
                    statusBanner = "Voice engine: ${engine.displayName}"
                )
            }
            refreshDatabaseState()
        }
    }

    fun setMithiEdgeSpeaker(speaker: MithiEdgeSpeaker) {
        viewModelScope.launch {
            prefs.setMithiEdgeSpeakerId(speaker.id)
            voiceService.setMithiEdgeSpeaker(speaker)
            db.appendAudit("ACT-VOICE-SPK", "Mithi v1 Edge speaker switched to ${speaker.displayName} (${speaker.genderLabel})", "Low", "SUCCESS")
            _state.update {
                it.copy(
                    mithiEdgeSpeaker = speaker,
                    statusBanner = "Edge voice: ${speaker.displayName} (${speaker.genderLabel} · 47.6M offline)"
                )
            }
            refreshDatabaseState()
        }
    }

    fun setMithiSpeaker(speaker: MithiSpeakerProfile) {
        viewModelScope.launch {
            prefs.setMithiSpeakerId(speaker.id)
            voiceService.setMithiSpeaker(speaker)
            db.appendAudit("ACT-VOICE-SPK", "Mithi Tiny speaker switched to ${speaker.displayName} (${speaker.genderLabel})", "Low", "SUCCESS")
            _state.update {
                it.copy(
                    mithiSpeaker = speaker,
                    statusBanner = "Active voice: ${speaker.displayName} (${speaker.genderLabel} · offline)"
                )
            }
            refreshDatabaseState()
        }
    }

    fun setMithiProsodyPreset(preset: MithiProsodyPreset) {
        viewModelScope.launch {
            prefs.setMithiProsodyPresetId(preset.id)
            voiceService.setMithiProsodyPreset(preset)
            _state.update {
                it.copy(
                    mithiProsodyPreset = preset,
                    statusBanner = "Voice style: ${preset.label} (temp=${preset.writerTemp})"
                )
            }
        }
    }

    fun setEngineTemplate(templateId: String) {
        runCatching { engineCoordinator.setTemplateId(templateId) }
            .onSuccess {
                _state.update { it.copy(statusBanner = "Engine chat template set to $templateId") }
            }
            .onFailure { err ->
                _state.update { it.copy(statusBanner = "Invalid template: ${err.message}") }
            }
    }

    fun unloadEngine() {
        viewModelScope.launch {
            engineCoordinator.unload("Engine unloaded by owner.")
            _state.update { it.copy(statusBanner = "Local Engine state reset to Unloaded.") }
        }
    }

    fun setAutoSpeakReplies(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSpeakReplies(enabled)
            val snap = _state.value
            val activeLabel = if (snap.mithiVoiceEngine == MithiVoiceEngine.EDGE) {
                "Edge ${snap.mithiEdgeSpeaker.displayName}"
            } else {
                "Tiny ${snap.mithiSpeaker.displayName}"
            }
            db.appendAudit(
                "ACT-VOICE-AUTO",
                "Auto-speak replies ${if (enabled) "enabled" else "disabled"} (via ${voiceService.activeDisplayVoiceId()})",
                "Low",
                "SUCCESS"
            )
            _state.update {
                it.copy(
                    statusBanner = if (enabled) {
                        "Auto-speak ON ($activeLabel · offline)"
                    } else {
                        "Auto-speak OFF"
                    }
                )
            }
            refreshDatabaseState()
        }
    }

    fun speakText(text: String, voiceId: String = voiceService.activeDisplayVoiceId()) {
        val snap = _state.value
        val outcome = voiceService.requestSpeechSynthesis(
            text = text,
            requestedVoiceId = voiceId,
            localeTag = snap.languageChoice.code,
            rate = snap.speechRate,
            pitch = snap.speechPitch
        )
        outcome.onFailure { err ->
            _state.update { it.copy(statusBanner = err.message ?: "Speech synthesis blocked.") }
        }
    }

    fun playMithiPreviewSample() {
        speakText(MithiContract.REQUIRED_PREVIEW_SENTENCE, voiceService.activeDisplayVoiceId())
    }

    fun playMithiHindiPreviewSample() {
        val snap = _state.value
        val outcome = voiceService.requestSpeechSynthesis(
            text = MithiContract.REQUIRED_PREVIEW_SENTENCE_HINDI,
            requestedVoiceId = voiceService.activeDisplayVoiceId(),
            localeTag = "hi-IN",
            rate = snap.speechRate,
            pitch = snap.speechPitch
        )
        outcome.onFailure { err ->
            _state.update { it.copy(statusBanner = err.message ?: "Hindi preview blocked.") }
        }
    }

    fun unloadMithiVoiceModel() {
        voiceService.unloadActiveVoiceModel()
        _state.update { it.copy(statusBanner = "Unloaded ONNX Runtime voice sessions from memory.") }
    }

    fun playAsset007Preview() {
        viewModelScope.launch {
            val res = voiceService.playAsset007Sample()
            if (res.isFailure) {
                _state.update { it.copy(statusBanner = res.exceptionOrNull()?.message ?: "ASSET-007 preview blocked") }
            }
        }
    }

    fun stopSpeaking() {
        voiceService.stop()
    }

    fun importAsset007FromUri(uri: Uri, ownerKey: String, enforceCanonicalHashes: Boolean = true) {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (bytes == null) {
                _state.update { it.copy(statusBanner = "Could not read selected file via SAF.") }
                return@launch
            }
            val res = voiceService.importAsset007(Asset007VoiceManager.ASSET_ID, bytes, ownerKey, enforceCanonicalHashes)
            val msg = res.fold(
                onSuccess = { "ASSET-007 verified & stored encrypted in private Keystore." },
                onFailure = { "ASSET-007 blocked: ${it.message}" }
            )
            db.appendAudit("ACT-VOICE-007", msg, "High", if (res.isSuccess) "SUCCESS" else "BLOCKED")
            _state.update { it.copy(statusBanner = msg) }
            runDiagnostics(recordAudit = false)
            refreshDatabaseState()
        }
    }

    fun deleteAsset007() {
        viewModelScope.launch {
            voiceService.deleteAsset007()
            db.appendAudit("ACT-VOICE-007", "Deleted private ASSET-007 encrypted voice sample", "Medium", "SUCCESS")
            _state.update { it.copy(statusBanner = "ASSET-007 removed from private storage.") }
            runDiagnostics(recordAudit = false)
            refreshDatabaseState()
        }
    }

    fun enrollVoiceFromMic(consentGranted: Boolean) {
        viewModelScope.launch {
            val res = voiceService.enrollmentManager.enrollFromLiveMicrophone(consentGranted)
            val msg = res.fold(
                onSuccess = { "One-time encrypted speaker profile saved (raw audio discarded)." },
                onFailure = { it.message ?: "Voice enrollment blocked; typed fallback active." }
            )
            db.appendAudit("ACT-VOICE-ENROLL", msg, "Medium", if (res.isSuccess) "SUCCESS" else "INFO")
            _state.update { it.copy(statusBanner = msg) }
            refreshDatabaseState()
        }
    }

    fun deleteVoiceProfile() {
        viewModelScope.launch {
            voiceService.enrollmentManager.deleteProfile()
            db.appendAudit("ACT-VOICE-ENROLL", "Owner voice profile and references deleted", "Medium", "SUCCESS")
            _state.update { it.copy(statusBanner = "Voice profile deleted cleanly.") }
            refreshDatabaseState()
        }
    }

    fun updateDeviceLabel(label: String) {
        viewModelScope.launch {
            prefs.setDeviceLabel(label)
            val installId = prefs.ensureInstallationId()
            val updatedId = identityManager.loadOrCreateIdentity(installId, label)
            _state.update { it.copy(identitySnapshot = updatedId, statusBanner = "Device label updated.") }
            db.appendAudit("ACT-IDENTITY-001", "Device label updated to '${label.trim()}'", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun rotateIdentityKey() {
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            val snap = prefs.flow.first()
            val rotated = identityManager.rotateInvalidatedKey(installId, snap.deviceLabel)
            _state.update { it.copy(identitySnapshot = rotated, statusBanner = "Identity Keystore key rotated.") }
            db.appendAudit("ACT-IDENTITY-002", "Rotated device Keystore identity keypair", "Medium", "SUCCESS")
            runDiagnostics(recordAudit = false)
            refreshDatabaseState()
        }
    }

    fun refreshDeviceAndPermissions() {
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            val snap = prefs.flow.first()
            val audit = deviceProvider.collectAudit(installId)
            val identity = identityManager.loadOrCreateIdentity(installId, snap.deviceLabel)
            _state.update {
                it.copy(
                    deviceAudit = audit,
                    identitySnapshot = identity,
                    permissions = deviceProvider.collectPermissions(),
                    powerAdvisory = PowerGovernor.evaluate(snap.powerMode, audit)
                )
            }
            if (snap.sdCardUri != null) refreshSdCardHealth()
        }
    }

    fun openAppSettings() = deviceProvider.openAppSettings()
    fun openNotificationListenerSettings() = deviceProvider.openNotificationListenerSettings()

    fun selectConversation(id: String) {
        viewModelScope.launch { refreshDatabaseState(preferredConvId = id) }
    }

    fun startNewConversation() {
        viewModelScope.launch {
            val created = db.createConversation("Conversation ${_state.value.conversations.size + 1}", _state.value.languageChoice.code)
            db.insertMessage(
                ChatMessage(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    conversationId = created.id,
                    isUser = false,
                    text = "New local session ready via typed Brain Bridge (${brainBridge.runtimeKind.label}).",
                    agentBadge = "SUP-00 · Brain Bridge",
                    languageDetected = "English",
                    sourceNote = "Offline-only · 0 cloud calls",
                    timestamp = System.currentTimeMillis()
                )
            )
            markLocalMutation()
            refreshDatabaseState(preferredConvId = created.id)
        }
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            db.deleteConversation(id)
            markLocalMutation()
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

            val mithi = _state.value.mithiTelemetry
            val edge = _state.value.mithiEdgeTelemetry
            val asset = _state.value.asset007State
            val voiceSummary = if (_state.value.mithiVoiceEngine == MithiVoiceEngine.EDGE) {
                val es = _state.value.mithiEdgeSpeaker
                "Active engine: Mithi v1 Edge 47.6M · ${es.voiceAssetId} (${es.displayName} · ${es.genderLabel}, loaded=${edge.loaded}). ASSET-007 slot: ${asset.status.label}."
            } else {
                val spk = _state.value.mithiSpeaker
                "Active engine: Mithi Tiny 13.2M · ${spk.voiceAssetId} (${spk.displayName} · ${spk.genderLabel}, ${mithi.loadState.label}). ASSET-007 slot: ${asset.status.label}."
            }
            val pipelineOutcome = mindPipeline.processTurn(
                userText = trimmed,
                history = _state.value.messages,
                localeHint = _state.value.languageChoice.code,
                audit = _state.value.deviceAudit,
                powerMode = _state.value.powerMode,
                agents = _state.value.agents,
                packs = _state.value.languagePacks,
                memories = _state.value.memories,
                tasks = _state.value.tasks,
                voiceSummary = voiceSummary
            )
            val response = pipelineOutcome.brainResponse

            when (val outcome = response.routerOutcome) {
                is RouterOutcome.CreateTask -> {
                    val taskId = "TASK-${UUID.randomUUID().toString().take(4).uppercase()}"
                    db.upsertTask(
                        TaskRecord(taskId, outcome.title, "Created via Brain Bridge.", "A-13", TaskStatus.QUEUED, "Low", now, now, "Queued locally")
                    )
                    db.appendAudit("ACT-TASK-001", "Created task $taskId", "Low", "SUCCESS")
                }
                is RouterOutcome.SaveMemory -> {
                    val memId = "MEM-${UUID.randomUUID().toString().take(4).uppercase()}"
                    db.upsertMemory(
                        MemoryItem(memId, outcome.title, outcome.content, outcome.languageDetected, "Assistant Command", "Until Deleted", now)
                    )
                    db.appendAudit("ACT-GLOBAL-006", "Saved memory item $memId", "Low", "SUCCESS")
                }
                is RouterOutcome.SetPowerMode -> {
                    prefs.setPowerMode(outcome.mode)
                    db.appendAudit("ACT-POWER-001", "Power mode set to ${outcome.mode.title}", "Medium", "SUCCESS")
                }
                is RouterOutcome.LaunchAction -> {
                    val launched = com.example.platform.DeviceActionDispatcher.launch(getApplication(), outcome.action)
                    val auditStatus = if (launched.launched) "SUCCESS" else "BLOCKED"
                    db.appendAudit("ACT-DEVICE-001", "${launched.intentAction}: ${launched.message}", "Low", auditStatus)
                    if (!launched.launched) {
                        addLocalAlert("Action Unavailable", launched.message, "Device")
                    }
                }
                else -> db.appendAudit("ACT-BRAIN-001", "Brain Bridge [${response.status.name}] -> ${response.agentBadge}", "Low", "SUCCESS")
            }

            db.insertMessage(
                ChatMessage(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    conversationId = convId,
                    isUser = false,
                    text = response.replyText,
                    agentBadge = response.agentBadge,
                    languageDetected = response.languageDetected,
                    sourceNote = response.sourceNote,
                    timestamp = now + 1
                )
            )
            markLocalMutation()
            refreshDatabaseState(preferredConvId = convId)
            if (_state.value.autoSpeakReplies &&
                response.status != com.example.core.bridge.BrainExecutionStatus.CANCELLED
            ) {
                speakText(response.replyText)
            }
        }
    }

    fun addTask(title: String, description: String, agentId: String, risk: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = "TASK-${UUID.randomUUID().toString().take(4).uppercase()}"
            db.upsertTask(TaskRecord(id, title.trim(), description.trim(), agentId, TaskStatus.QUEUED, risk, now, now, "Queued locally"))
            markLocalMutation()
            db.appendAudit("ACT-TASK-001", "Added task $id ($agentId)", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun updateTaskStatus(task: TaskRecord, status: TaskStatus, actionId: String = "ACT-TASK-001") {
        viewModelScope.launch {
            db.upsertTask(task.copy(status = status, updatedAt = System.currentTimeMillis(), checkpointNote = "Updated to ${status.label}"))
            markLocalMutation()
            db.appendAudit(actionId, "Task ${task.id} -> ${status.label}", task.riskLevel, "SUCCESS")
            if (status == TaskStatus.COMPLETED) {
                notificationBridge.postLocalAlertIfPermitted(
                    task.id.hashCode(),
                    "JARVIS Task Complete",
                    task.title,
                    _state.value.quietHoursEnabled
                )
            }
            refreshDatabaseState()
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            db.deleteTask(id)
            markLocalMutation()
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
            db.upsertMemory(MemoryItem(id, title.trim(), content.trim(), languageTag, "Owner Entry", "Until Deleted", now))
            markLocalMutation()
            db.appendAudit("ACT-GLOBAL-006", "Created memory $id", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            db.deleteMemory(id)
            markLocalMutation()
            db.appendAudit("ACT-GLOBAL-006", "Deleted memory $id", "Medium", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun runAgentSelfTest(agentId: String) {
        viewModelScope.launch {
            val agent = _state.value.agents.find { it.id == agentId } ?: return@launch
            val outcome = if (agent.status.name == "LOCAL_READY") "PASS (Contract valid)" else "INFO (Planned / boundary active)"
            db.appendAudit("ACT-AGENT-001", "Self-test on ${agent.id}: $outcome", "Low", outcome)
            _state.update { it.copy(statusBanner = "${agent.id}: $outcome") }
            refreshDatabaseState()
        }
    }

    fun saveScratchpad(fileName: String, packId: String, content: String, existingId: String? = null) {
        viewModelScope.launch {
            val id = existingId ?: "pad-${UUID.randomUUID().toString().take(6)}"
            db.saveScratchpad(CodeScratchpad(id, fileName.ifBlank { "scratch.txt" }, packId, content, System.currentTimeMillis()))
            markLocalMutation()
            db.appendAudit("ACT-CODE-013", "Saved offline scratchpad $fileName ($packId)", "Low", "SUCCESS")
            _state.update { it.copy(statusBanner = "Saved $fileName locally") }
            refreshDatabaseState()
        }
    }

    fun addExperienceRecord(language: String, topic: String, outcome: String, evidence: String, verified: Boolean) {
        viewModelScope.launch {
            val id = "EXP-${UUID.randomUUID().toString().take(5).uppercase()}"
            db.addExperience(ExperienceRecord(id, language, topic.trim(), outcome.trim(), evidence.trim(), verified, System.currentTimeMillis()))
            markLocalMutation()
            db.appendAudit("ACT-CODE-022", "Recorded coding experience $id ($language)", "Medium", if (verified) "VERIFIED" else "RECORDED")
            refreshDatabaseState()
        }
    }

    fun deleteExperience(id: String) {
        viewModelScope.launch {
            db.deleteExperience(id)
            markLocalMutation()
            db.appendAudit("ACT-CODE-010", "Deleted coding experience $id", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun runDiagnostics(recordAudit: Boolean = true) {
        viewModelScope.launch {
            val installId = prefs.ensureInstallationId()
            val snap = prefs.flow.first()
            val audit = deviceProvider.collectAudit(installId)
            val identity = identityManager.loadOrCreateIdentity(installId, snap.deviceLabel)
            val asset = voiceService.asset007State.value
            val dbHealth = db.checkHealth()
            val bh = brainBridge.health(_state.value.registeredLocalModels.size)
            val modelSummary = _state.value.stagedModel?.let {
                "1 staged (${it.manifest.displayName}); contract-only (${it.actualBackend})"
            } ?: "${_state.value.registeredLocalModels.size} registered · 0 live GGUF/LiteRT-LM models running"

            val mithi = _state.value.mithiTelemetry
            val edge = _state.value.mithiEdgeTelemetry
            val isEdge = _state.value.mithiVoiceEngine == MithiVoiceEngine.EDGE
            val eng = engineCoordinator.snapshot.value
            val checks = deviceProvider.runDiagnostics(
                dbHealth = dbHealth,
                packCount = _state.value.languagePacks.size,
                audit = audit,
                sdFolderConnected = snap.sdCardUri != null && _state.value.cardHealth.connectionState == CardConnectionState.CONNECTED_HEALTHY,
                asset007Ready = asset.status.name == "IMPORTED_VERIFIED",
                asset007Detail = asset.lastMessage,
                identityHealthy = identity.keyState.isHealthy,
                identityDetail = "${identity.keyState.label} · fp=${identity.publicKeyFingerprint.take(12)}…",
                brainBridgeSummary = "${bh.runtimeKind.label} · Engine=${eng.lifecycle.label} (${eng.activeTemplateId}) · ${bh.chaquopyStatus}",
                stagedModelSummary = modelSummary,
                mithiVoiceReady = if (isEdge) (edge.assetVerified && edge.lastError == null) else (mithi.assetVerified && mithi.lastError == null),
                mithiVoiceDetail = if (isEdge) {
                    "Edge 47.6M · ${edge.activeSpeaker.displayName} · ${edge.statusDetail}"
                } else {
                    "${mithi.loadState.label} · ${mithi.activeSpeaker} · ${mithi.statusDetail}"
                }
            )
            _state.update {
                it.copy(
                    deviceAudit = audit,
                    identitySnapshot = identity,
                    permissions = deviceProvider.collectPermissions(),
                    diagnostics = checks,
                    brainHealth = bh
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

    suspend fun buildRedactedDiagnosticsJson(): String =
        DiagnosticsRecoveryManager.buildRedactedExport(
            audit = _state.value.deviceAudit,
            checks = _state.value.diagnostics,
            auditEvents = _state.value.auditEvents
        )

    fun attachSdCardFolder(uri: Uri) {
        viewModelScope.launch {
            val safRoot = sdArchiveManager.openSafStorageRoot(uri, persistPermission = true).getOrElse { err ->
                val report = CardHealthReport(
                    connectionState = CardConnectionState.PERMISSION_REVOKED,
                    unsyncedLocalChanges = _state.value.unsyncedChangesCount,
                    statusDetail = err.message ?: "SAF permission error"
                )
                _state.update { it.copy(cardHealth = report, statusBanner = report.statusDetail) }
                return@launch
            }
            prefs.setSdCardFolder(uri.toString(), safRoot.displayName)
            refreshSdCardHealth(safRoot)
        }
    }

    fun refreshSdCardHealth(preOpenedRoot: com.example.data.sd.PortableStorageRoot? = null) {
        viewModelScope.launch {
            val snap = prefs.flow.first()
            val installId = prefs.ensureInstallationId()
            val identity = identityManager.loadOrCreateIdentity(installId, snap.deviceLabel)
            val audit = _state.value.deviceAudit ?: deviceProvider.collectAudit(installId)
            val storage = preOpenedRoot ?: snap.sdCardUri?.let {
                sdArchiveManager.openSafStorageRoot(Uri.parse(it), persistPermission = false).getOrNull()
            }
            if (storage == null) {
                val report = CardHealthReport(
                    connectionState = if (snap.sdCardUri == null) CardConnectionState.NOT_CONFIGURED else CardConnectionState.PERMISSION_REVOKED,
                    unsyncedLocalChanges = snap.unsyncedChangesCount,
                    statusDetail = if (snap.sdCardUri == null) {
                        "No portable folder selected yet."
                    } else {
                        "SAF folder permission revoked or card unavailable. Re-select folder."
                    }
                )
                _state.update { it.copy(cardHealth = report) }
                return@launch
            }

            val deviceRec = identityManager.toPortableRecord(identity, audit, snap.firstSeenEpochMs)
            val outcome = sdArchiveManager.initializeOrInspectCard(
                storage = storage,
                identity = identity,
                portableDeviceRecord = deviceRec,
                unsyncedLocalChanges = snap.unsyncedChangesCount
            )
            val report = when (outcome) {
                is CardOperationOutcome.Success -> outcome.report
                is CardOperationOutcome.Blocked -> outcome.report
            }
            db.appendAudit("ACT-SD-001", "SD Archive state: ${report.connectionState.label}", "Low", if (outcome is CardOperationOutcome.Success) "SUCCESS" else "BLOCKED")
            _state.update { it.copy(cardHealth = report, statusBanner = report.statusDetail) }
            refreshDatabaseState()
        }
    }

    fun syncPortableSnapshot(passphrase: String) {
        viewModelScope.launch {
            val snap = prefs.flow.first()
            val uriStr = snap.sdCardUri
            if (uriStr == null) {
                _state.update { it.copy(statusBanner = "Connect a JARVIS_CARD folder first.") }
                return@launch
            }
            val storage = sdArchiveManager.openSafStorageRoot(Uri.parse(uriStr), persistPermission = false).getOrElse { err ->
                _state.update { it.copy(statusBanner = "SD error: ${err.message}") }
                return@launch
            }
            val installId = prefs.ensureInstallationId()
            val identity = identityManager.loadOrCreateIdentity(installId, snap.deviceLabel)
            val audit = _state.value.deviceAudit ?: deviceProvider.collectAudit(installId)
            val rec = identityManager.toPortableRecord(identity, audit, snap.firstSeenEpochMs)
            val payloadJson = db.exportNonVaultJson()
            val speakerEnv = if (_state.value.voiceEnrollmentState.enrolled) {
                voiceService.enrollmentManager.exportPortableEncryptedTemplate(passphrase).getOrNull()
            } else null

            val devices = (_state.value.cardHealth.registeredDevices.filterNot { it.installationUuid == installId } + rec)
            val outcome = sdArchiveManager.writeAtomicPortableSnapshot(
                storage = storage,
                identity = identity,
                plainUserPayloadJson = payloadJson,
                ownerPassphrase = passphrase,
                speakerProfileEnvelope = speakerEnv,
                registeredDevices = devices
            )
            when (outcome) {
                is CardOperationOutcome.Success -> {
                    prefs.markSynced(outcome.report.archiveId)
                    db.appendAudit("ACT-SD-002", "Atomic snapshot ${outcome.report.activeSnapshotId} committed", "Medium", "SUCCESS")
                    _state.update { it.copy(cardHealth = outcome.report, statusBanner = outcome.message) }
                }
                is CardOperationOutcome.Blocked -> {
                    db.appendAudit("ACT-SD-002", "Snapshot blocked: ${outcome.reason}", "Medium", "BLOCKED")
                    _state.update { it.copy(cardHealth = outcome.report, statusBanner = outcome.reason) }
                }
            }
            refreshDatabaseState()
        }
    }

    fun reconcileSdJournal() {
        viewModelScope.launch {
            val uriStr = _state.value.sdCardUri ?: return@launch
            val storage = sdArchiveManager.openSafStorageRoot(Uri.parse(uriStr), persistPermission = false).getOrNull() ?: return@launch
            val rolledBack = sdArchiveManager.reconcileJournal(storage)
            db.appendAudit("ACT-SD-003", "Reconciled ${rolledBack.size} interrupted journal transaction(s)", "Medium", "SUCCESS")
            refreshSdCardHealth(storage)
        }
    }

    fun restorePortableSnapshot(ownerConsent: Boolean, passphrase: String) {
        viewModelScope.launch {
            val uriStr = _state.value.sdCardUri
            if (uriStr == null) {
                _state.update { it.copy(statusBanner = "Connect a JARVIS_CARD folder to restore from.") }
                return@launch
            }
            val storage = sdArchiveManager.openSafStorageRoot(Uri.parse(uriStr), persistPermission = false).getOrElse { err ->
                _state.update { it.copy(statusBanner = "SD error: ${err.message}") }
                return@launch
            }
            val installId = prefs.ensureInstallationId()
            val res = sdArchiveManager.restoreFromLatestSnapshot(
                storage = storage,
                currentInstallUuid = installId,
                ownerExplicitConsent = ownerConsent,
                ownerPassphrase = passphrase
            )
            res.onSuccess { (plainJson, speakerEnvelope) ->
                val count = db.restoreNonVaultJson(plainJson).getOrDefault(0)
                if (!speakerEnvelope.isNullOrBlank()) {
                    voiceService.enrollmentManager.importPortableEncryptedTemplate(speakerEnvelope, passphrase)
                }
                db.appendAudit("ACT-SD-004", "Restored $count portable record(s) with owner passphrase consent", "High", "SUCCESS")
                _state.update { it.copy(statusBanner = "Restored $count record(s) safely from portable archive.") }
                refreshDatabaseState()
            }.onFailure { err ->
                db.appendAudit("ACT-SD-004", "Portable restore blocked: ${err.message}", "High", "BLOCKED")
                _state.update { it.copy(statusBanner = err.message ?: "Restore blocked") }
                refreshDatabaseState()
            }
        }
    }

    fun detachSdCardFolder() {
        viewModelScope.launch {
            prefs.setSdCardFolder(null, null)
            _state.update { it.copy(cardHealth = CardHealthReport(unsyncedLocalChanges = it.unsyncedChangesCount)) }
            db.appendAudit("ACT-SETTINGS-001", "SAF portable folder detached", "Low", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun importLocalModelManifest(manifestJson: String, modelFileUri: Uri) {
        viewModelScope.launch {
            val manifest = runCatching { json.decodeFromString<LocalModelManifest>(manifestJson) }.getOrElse { err ->
                _state.update { it.copy(statusBanner = "Invalid model manifest JSON: ${err.message}") }
                return@launch
            }
            val cr = getApplication<Application>().contentResolver
            val res = localModelManager.registerCardModel(manifest) {
                cr.openInputStream(modelFileUri) ?: throw IllegalStateException("Cannot open model URI")
            }
            val registered = localModelManager.loadRegisteredManifests()
            val msg = res.fold(
                onSuccess = { "Verified SHA-256 & registered ${it.displayName} (runtime inference still contract-only)." },
                onFailure = { "Model registration blocked: ${it.message}" }
            )
            _state.update {
                it.copy(
                    registeredLocalModels = registered,
                    brainHealth = brainBridge.health(registered.size),
                    statusBanner = msg
                )
            }
            db.appendAudit("ACT-MODEL-001", msg, "Medium", if (res.isSuccess) "SUCCESS" else "BLOCKED")
            refreshDatabaseState()
        }
    }

    fun stageRegisteredModel(manifest: LocalModelManifest, modelFileUri: Uri) {
        viewModelScope.launch {
            val advisory = PowerGovernor.evaluate(_state.value.powerMode, _state.value.deviceAudit)
            if (!advisory.heavyOperationsPermitted) {
                _state.update { it.copy(statusBanner = "Staging blocked by Power Governor: ${advisory.reason}") }
                return@launch
            }
            val availRam = _state.value.deviceAudit?.availRamMb ?: 0L
            val cr = getApplication<Application>().contentResolver
            val result = localModelManager.stageModelToPrivateCache(manifest, availRam) {
                cr.openInputStream(modelFileUri) ?: throw IllegalStateException("Cannot open model URI")
            }
            when (result) {
                is ModelStagingResult.Staged -> {
                    _state.update {
                        it.copy(
                            stagedModel = result.handle,
                            statusBanner = "Staged ${manifest.displayName} in private cache (${result.handle.actualBackend})."
                        )
                    }
                    db.appendAudit("ACT-MODEL-002", "Staged model ${manifest.modelId} into private cache", "Medium", "SUCCESS")
                }
                is ModelStagingResult.Blocked -> {
                    _state.update { it.copy(statusBanner = "${result.code}: ${result.reason}") }
                    db.appendAudit("ACT-MODEL-002", "Staging blocked [${result.code}]: ${result.reason}", "Medium", "BLOCKED")
                }
            }
            runDiagnostics(recordAudit = false)
            refreshDatabaseState()
        }
    }

    fun unloadStagedModel() {
        viewModelScope.launch {
            val deleted = localModelManager.unloadAndPurgeStagedCache()
            _state.update {
                it.copy(
                    stagedModel = null,
                    statusBanner = "Unloaded model & cleaned $deleted staged cache file(s)."
                )
            }
            db.appendAudit("ACT-MODEL-003", "Unloaded model and purged $deleted staged cache file(s)", "Low", "SUCCESS")
            runDiagnostics(recordAudit = false)
            refreshDatabaseState()
        }
    }

    fun unlockVaultAfterAuth() {
        viewModelScope.launch {
            val check = vaultRateLimiter.checkAllowed()
            if (!check.allowed) {
                _state.update {
                    it.copy(
                        vaultError = "Rate-limit cooldown: retry in ${check.cooldownRemainingSeconds}s (Vault untouched).",
                        rateLimitMessage = "Cooldown ${check.cooldownRemainingSeconds}s"
                    )
                }
                return@launch
            }
            vaultCrypto.loadNotes().onSuccess { notes ->
                vaultRateLimiter.recordSuccess()
                _state.update { it.copy(vaultUnlocked = true, vaultNotes = notes, vaultError = null, rateLimitMessage = null) }
                db.appendAudit("ACT-VAULT-001", "Private Vault unlocked (contents never logged)", "High", "SUCCESS")
                refreshDatabaseState()
            }.onFailure { err ->
                val rate = vaultRateLimiter.recordFailure()
                val msg = if (!rate.allowed) {
                    "Decrypt error (${err.message}). Rate-limit cooldown ${rate.cooldownRemainingSeconds}s (no data wiped)."
                } else {
                    "Could not decrypt Vault: ${err.message}"
                }
                _state.update { it.copy(vaultError = msg, rateLimitMessage = if (!rate.allowed) "Cooldown ${rate.cooldownRemainingSeconds}s" else null) }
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
            voiceService.deleteAsset007()
            voiceService.enrollmentManager.deleteProfile()
            localModelManager.unloadAndPurgeStagedCache()
            engineCoordinator.unload("Reset after local data wipe.")
            prefs.setSdCardFolder(null, null)
            prefs.setAutoSpeakReplies(false)
            prefs.setSpeechParams(1.0f, 1.0f)
            prefs.setMithiSpeakerId(MithiSpeakerProfile.SATVIK.id)
            prefs.setMithiProsodyPresetId(MithiProsodyPreset.BALANCED.id)
            prefs.setMithiVoiceEngineId(MithiVoiceEngine.TINY.id)
            prefs.setMithiEdgeSpeakerId(MithiEdgeSpeaker.AHANA.id)
            prefs.markSynced(null)
            _state.update {
                it.copy(
                    vaultUnlocked = false,
                    vaultNotes = emptyList(),
                    stagedModel = null,
                    cardHealth = CardHealthReport(),
                    statusBanner = "All local data wiped cleanly and baseline restored"
                )
            }
            db.appendAudit("ACT-SETTINGS-003", "Owner wiped all local records, voice profile, & encrypted Vault", "High", "SUCCESS")
            refreshDatabaseState()
        }
    }

    fun addLocalAlert(title: String, body: String, category: String = "System") {
        viewModelScope.launch {
            val alertId = "ALT-${UUID.randomUUID().toString().take(6).uppercase()}"
            db.addAlert(JarvisAlert(alertId, title, body, category, "Normal", false, System.currentTimeMillis()))
            notificationBridge.postLocalAlertIfPermitted(alertId.hashCode(), title, body, _state.value.quietHoursEnabled)
            refreshDatabaseState()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceService.shutdown()
    }
}
