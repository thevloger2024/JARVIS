package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.models.LocalModelManifest
import com.example.data.model.JarvisUiState
import com.example.data.model.LanguageChoice
import com.example.engine.ChatTemplateFormatter
import com.example.engine.EngineLifecycleState
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenScaffold
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiModelLoadState
import com.example.voice.mithi.MithiProsodyPreset
import com.example.voice.mithi.MithiSpeakerProfile
import com.example.voice.mithi.edge.MithiEdgeContract
import com.example.voice.mithi.edge.MithiEdgeSpeaker
import com.example.voice.mithi.edge.MithiVoiceEngine
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelsScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onImportModelManifest: (String, Uri) -> Unit,
    onStageModel: (LocalModelManifest, Uri) -> Unit,
    onUnloadStagedModel: () -> Unit,
    onSetEngineTemplate: (String) -> Unit = {},
    onUnloadEngine: () -> Unit = {}
) {
    var showImportDialog by remember { mutableStateOf(false) }
    var manifestJsonDraft by remember { mutableStateOf("") }
    var pendingModelForStage by remember { mutableStateOf<LocalModelManifest?>(null) }

    val modelFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val targetStage = pendingModelForStage
            if (targetStage != null) {
                onStageModel(targetStage, uri)
                pendingModelForStage = null
            } else if (manifestJsonDraft.isNotBlank()) {
                onImportModelManifest(manifestJsonDraft, uri)
            }
        }
    }

    SubScreenScaffold(
        title = "Models & AI Engine",
        subtitle = "Mind & Engine Pipeline · Local staging · 0 cloud fallback",
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                val eng = state.engineSnapshot
                val engTone = when (eng.lifecycle) {
                    EngineLifecycleState.READY, EngineLifecycleState.GENERATING -> BadgeTone.READY
                    EngineLifecycleState.ERROR -> BadgeTone.BLOCKED
                    else -> BadgeTone.INFO
                }
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mind & Engine Lifecycle", style = MaterialTheme.typography.titleSmall)
                        StatusPill(label = eng.lifecycle.label, tone = engTone)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(eng.statusDetail, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Runtime Driver", eng.runtimeName, monoValue = true)
                    KeyValueRow("Compute Backend", eng.actualBackend.name, monoValue = true)
                    KeyValueRow("Loaded Model", eng.loadedModelId ?: "None (deterministic router active)")
                    if (eng.lastLatencyMs != null) {
                        KeyValueRow("Last Generation", "${eng.lastLatencyMs} ms (dropped ${eng.lastDroppedHistory} turns)", monoValue = true)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Chat Template (G4 Contract)", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ChatTemplateFormatter.SUPPORTED_TEMPLATES.sorted().forEach { tmpl ->
                            FilterChip(
                                selected = eng.activeTemplateId == tmpl,
                                onClick = { onSetEngineTemplate(tmpl) },
                                label = { Text(tmpl) },
                                modifier = Modifier.testTag("engine_template_$tmpl")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onUnloadEngine,
                        enabled = eng.lifecycle != EngineLifecycleState.UNLOADED,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("engine_unload_button")
                    ) {
                        Text("Unload Local Engine")
                    }
                }
            }

            item {
                val bh = state.brainHealth
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Typed Brain Bridge", style = MaterialTheme.typography.titleSmall)
                        StatusPill(label = "Offline-Only", tone = BadgeTone.READY)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Active Runtime", bh?.runtimeKind?.label ?: "Kotlin Offline Adapter")
                    KeyValueRow("Chaquopy Status", bh?.chaquopyStatus ?: "CANDIDATE / UNVERIFIED")
                    KeyValueRow("Canonical Python", bh?.pythonPackageCanonicalPath ?: "brain/jarvis_brain/", monoValue = true)
                    KeyValueRow("Staged Private Model", state.stagedModel?.manifest?.displayName ?: "None staged")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("import_local_model_button")
                        ) {
                            Icon(Icons.Outlined.FileOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Verify Local Model")
                        }
                        if (state.stagedModel != null) {
                            OutlinedButton(
                                onClick = onUnloadStagedModel,
                                modifier = Modifier.height(48.dp).testTag("unload_staged_model_button")
                            ) { Text("Unload Cache") }
                        }
                    }
                }
            }

            if (state.registeredLocalModels.isNotEmpty()) {
                item { SectionHeader(title = "Verified Card Models") }
                items(state.registeredLocalModels, key = { it.modelId }) { reg ->
                    GlassCard(contentPadding = 14.dp) {
                        Text(reg.displayName, style = MaterialTheme.typography.titleSmall)
                        KeyValueRow("Format / Quant", "${reg.format} · ${reg.quantization}")
                        KeyValueRow("Est. RAM", "${reg.estimatedRamMb} MB", monoValue = true)
                        KeyValueRow("SHA-256", "${reg.sha256.take(16)}…", monoValue = true)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                pendingModelForStage = reg
                                modelFilePicker.launch(arrayOf("*/*"))
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Select Model File & Stage Off-UI") }
                    }
                }
            }

            item { SectionHeader(title = "Approved Candidate Registry") }
            items(state.models, key = { it.id }) { m ->
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = m.id, tone = BadgeTone.INFO, mono = true)
                        StatusPill(
                            label = if (m.suitableForPhone) "Candidate" else "Excluded",
                            tone = if (m.suitableForPhone) BadgeTone.PLANNED else BadgeTone.BLOCKED
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(m.name, style = MaterialTheme.typography.titleSmall)
                    Text(m.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    KeyValueRow("Size / License", "${m.sizeEstimate} · ${m.license}")
                    Text(m.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Outlined.Block, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Download Disabled (Offline Baseline)")
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Verify & Register Local Model") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paste a LocalModelManifest JSON and pick the model file on storage to verify SHA-256 checksum cleanly.")
                    OutlinedTextField(
                        value = manifestJsonDraft,
                        onValueChange = { manifestJsonDraft = it },
                        label = { Text("LocalModelManifest JSON") },
                        minLines = 4
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (manifestJsonDraft.isNotBlank()) {
                        showImportDialog = false
                        pendingModelForStage = null
                        modelFilePicker.launch(arrayOf("*/*"))
                    }
                }) { Text("Choose File") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onSetLanguage: (LanguageChoice) -> Unit,
    onImportAsset007Uri: (Uri, String) -> Unit,
    onPlayAsset007Sample: () -> Unit,
    onStopSpeak: () -> Unit,
    onDeleteAsset007: () -> Unit,
    onTestLiveSpeechContract: (String) -> Unit,
    onEnrollVoiceFromMic: (Boolean) -> Unit,
    onDeleteVoiceProfile: () -> Unit,
    onPlayMithiPreview: () -> Unit = {},
    onPlayMithiHindiPreview: () -> Unit = {},
    onUnloadMithiModel: () -> Unit = {},
    onSetSpeechParams: (Float, Float) -> Unit = { _, _ -> },
    onSetAutoSpeak: (Boolean) -> Unit = {},
    onSelectMithiSpeaker: (MithiSpeakerProfile) -> Unit = {},
    onSelectVoiceEngine: (MithiVoiceEngine) -> Unit = {},
    onSelectMithiEdgeSpeaker: (MithiEdgeSpeaker) -> Unit = {},
    onSelectMithiProsody: (MithiProsodyPreset) -> Unit = {},
    onSpeakCustomText: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val asset = state.asset007State
    val mithi = state.mithiTelemetry
    val edge = state.mithiEdgeTelemetry
    val activeEngine = state.mithiVoiceEngine
    val isEdge = activeEngine == MithiVoiceEngine.EDGE
    val activeSpeaker = state.mithiSpeaker
    val activeEdgeSpeaker = state.mithiEdgeSpeaker
    val activeProsody = state.mithiProsodyPreset
    val activeSpeakerName = if (isEdge) activeEdgeSpeaker.displayName else activeSpeaker.displayName
    val activeSpeakerId = if (isEdge) activeEdgeSpeaker.id else activeSpeaker.id
    val activeVoiceId = if (isEdge) activeEdgeSpeaker.voiceAssetId else activeSpeaker.voiceAssetId
    val activeSummary = if (isEdge) activeEdgeSpeaker.summary else activeSpeaker.summary
    val activeVerified = if (isEdge) edge.assetVerified else mithi.assetVerified
    val activeError = if (isEdge) edge.lastError else mithi.lastError
    val activeLoaded = if (isEdge) edge.loaded else (mithi.loadState == MithiModelLoadState.READY || mithi.loadState == MithiModelLoadState.SPEAKING)
    val activeStatusDetail = if (isEdge) edge.statusDetail else mithi.statusDetail
    val activeBadgeLabel = if (isEdge) {
        when {
            edge.speaking -> "Synthesizing…"
            edge.loaded -> "Edge 47.6M Ready"
            edge.lastError != null -> "Edge Error"
            edge.assetVerified -> "Edge Ready (Lazy)"
            else -> "Assets Missing"
        }
    } else {
        mithi.loadState.label
    }
    val enroll = state.voiceEnrollmentState
    var showImportAssetDialog by remember { mutableStateOf(false) }
    var ownerKeyDraft by remember { mutableStateOf("") }
    var customSpeechDraft by remember { mutableStateOf("नमस्ते! मैं JARVIS Prototype 4 हूँ। सभी सिस्टम ऑफ़लाइन चल रहे हैं।") }
    var enrollmentConsent by remember { mutableStateOf(enroll.consentGranted) }
    val micGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    val assetFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && ownerKeyDraft.isNotBlank()) {
            onImportAsset007Uri(uri, ownerKeyDraft)
            ownerKeyDraft = ""
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && enrollmentConsent) onEnrollVoiceFromMic(true)
    }

    SubScreenScaffold(
        title = "Voice & Languages",
        subtitle = if (isEdge) {
            "Mithi v1 Edge 47.6M (${activeEdgeSpeaker.displayName}) · ASSET-007 preserved"
        } else {
            "Mithi Tiny (${activeSpeaker.displayName} · ${activeSpeaker.genderLabel}) · ASSET-007 preserved"
        },
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val mithiTone = when {
                    activeError != null || !activeVerified -> BadgeTone.BLOCKED
                    activeLoaded -> BadgeTone.READY
                    else -> BadgeTone.INFO
                }
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEdge) {
                                "Active Voice: Mithi v1 Edge (${activeEdgeSpeaker.displayName})"
                            } else {
                                "Active Voice: Mithi Tiny v1 (${activeSpeaker.displayName})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(label = activeBadgeLabel, tone = mithiTone)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MithiVoiceEngine.entries.forEach { eng ->
                            FilterChip(
                                selected = activeEngine == eng,
                                onClick = { onSelectVoiceEngine(eng) },
                                label = { Text(eng.shortLabel) },
                                modifier = Modifier.testTag("mithi_engine_${eng.id}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPlayMithiPreview,
                            enabled = activeVerified && activeError == null,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("mithi_preview_button")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.VolumeUp, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Preview")
                        }
                        OutlinedButton(
                            onClick = onPlayMithiHindiPreview,
                            enabled = activeVerified && activeError == null,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("mithi_hindi_preview_button")
                        ) {
                            Text("हिंदी Sample")
                        }
                        OutlinedButton(
                            onClick = onStopSpeak,
                            modifier = Modifier.height(48.dp).testTag("mithi_stop_button")
                        ) {
                            Icon(Icons.Outlined.StopCircle, null, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        if (isEdge) "Select Edge Voice (10 · 5F + 5M)" else "Select Tiny Voice (2 · 0 extra MB)",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isEdge) {
                            MithiEdgeContract.SUPPORTED_SPEAKERS.forEach { spk ->
                                FilterChip(
                                    selected = activeEdgeSpeaker == spk,
                                    onClick = { onSelectMithiEdgeSpeaker(spk) },
                                    label = { Text("${spk.displayName} (${spk.genderLabel.first()})") },
                                    modifier = Modifier.testTag("mithi_edge_speaker_${spk.id}")
                                )
                            }
                        } else {
                            MithiContract.SUPPORTED_SPEAKERS.forEach { spk ->
                                FilterChip(
                                    selected = activeSpeaker == spk,
                                    onClick = { onSelectMithiSpeaker(spk) },
                                    label = { Text("${spk.displayName} (${spk.genderLabel})") },
                                    modifier = Modifier.testTag("mithi_speaker_${spk.id}")
                                )
                            }
                        }
                    }
                    Text(activeSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(activeStatusDetail, style = MaterialTheme.typography.bodySmall)
                    if (!activeError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Error: $activeError",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (state.ttsEngineInfo.startsWith("Audio") || state.ttsEngineInfo.contains("empty audio buffer")) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Playback Error: ${state.ttsEngineInfo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Voice ID / Speaker", "$activeVoiceId · $activeSpeakerId", monoValue = true)
                    KeyValueRow(
                        "Model & Revision",
                        if (isEdge) "${MithiEdgeContract.MODEL_REPO}@${MithiEdgeContract.MODEL_REVISION.take(8)}"
                        else "${MithiContract.MODEL_REPO}@${MithiContract.MODEL_REVISION.take(8)}",
                        monoValue = true
                    )
                    KeyValueRow("License / Audio", "Apache-2.0 · 24 kHz mono WAV")
                    KeyValueRow(
                        "Inference Engine",
                        if (isEdge) MithiEdgeContract.RUNTIME_ENGINE_LABEL else mithi.runtimeEngine
                    )
                    KeyValueRow("Languages", "EN · हिंदी · Hinglish")
                    val compBytes = if (isEdge) edge.compressedBundleBytes else mithi.compressedBundleBytes
                    val extBytes = if (isEdge) edge.extractedStorageBytes else mithi.extractedStorageBytes
                    if (compBytes > 0L) {
                        KeyValueRow(
                            "Bundle / Unpacked",
                            String.format(
                                Locale.US,
                                "%.1f MB compressed / %.1f MB unpacked",
                                compBytes / (1024.0 * 1024.0),
                                extBytes / (1024.0 * 1024.0)
                            ),
                            monoValue = true
                        )
                    }
                    val lastLat = if (isEdge) edge.lastLatencyMs else mithi.lastLatencyMs
                    val lastSamp = if (isEdge) edge.lastSampleCount else mithi.lastSampleCount
                    val lastLang = if (isEdge) edge.lastLanguageTag else mithi.lastLanguageTag
                    if (lastLat != null && lastSamp != null) {
                        KeyValueRow(
                            "Last Synthesis",
                            "$lastLat ms · $lastSamp samples (${lastLang ?: "auto"})",
                            monoValue = true
                        )
                    }
                    if (activeLoaded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onUnloadMithiModel,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("mithi_unload_button")
                        ) {
                            Text("Unload ONNX Sessions (Free RAM)")
                        }
                    }
                }
            }

            item {
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Speech Tuning & Auto-Speak", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Tune $activeSpeakerName speed, pitch, prosody style, and automatic replies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.autoSpeakReplies,
                            onCheckedChange = onSetAutoSpeak,
                            modifier = Modifier.testTag("voice_auto_speak_switch")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Prosody Style (Intonation Variation)", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MithiProsodyPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = activeProsody == preset,
                                onClick = { onSelectMithiProsody(preset) },
                                label = { Text(preset.label) },
                                modifier = Modifier.testTag("mithi_prosody_${preset.id}")
                            )
                        }
                    }
                    Text(
                        activeProsody.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        String.format(Locale.US, "Speech Rate: %.2fx", state.speechRate),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = state.speechRate,
                        onValueChange = { onSetSpeechParams(it, state.speechPitch) },
                        valueRange = 0.7f..1.4f
                    )
                    Text(
                        String.format(Locale.US, "Speech Pitch: %.2fx", state.speechPitch),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = state.speechPitch,
                        onValueChange = { onSetSpeechParams(state.speechRate, it) },
                        valueRange = 0.8f..1.25f
                    )
                    TextButton(
                        onClick = {
                            onSetSpeechParams(1.0f, 1.0f)
                            onSelectMithiProsody(MithiProsodyPreset.BALANCED)
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Reset Defaults (1.00x · Balanced)") }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customSpeechDraft,
                        onValueChange = { customSpeechDraft = it },
                        label = { Text("Custom EN / हिंदी / Hinglish test phrase") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("voice_custom_text_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { if (customSpeechDraft.isNotBlank()) onSpeakCustomText(customSpeechDraft) },
                        enabled = activeVerified && activeError == null && customSpeechDraft.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("voice_speak_custom_button")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Speak Custom Text ($activeSpeakerName)")
                    }
                }
            }

            item {
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Main Assistant Voice (ASSET-007)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusPill(
                            label = asset.status.label,
                            tone = if (asset.status.name == "IMPORTED_VERIFIED") BadgeTone.READY else BadgeTone.BLOCKED
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(asset.lastMessage, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Required Asset", asset.metadata.assetPath, monoValue = true)
                    KeyValueRow("Audio Format", asset.metadata.formatDescription)
                    KeyValueRow("Expected Payload SHA", "${asset.metadata.expectedPayloadSha256.take(16)}…", monoValue = true)
                    KeyValueRow("OS / Cloud TTS", "Strictly Disabled (No Fallback)")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(asset.ttsSynthesisBlockedReason, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showImportAssetDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("import_asset007_button")
                        ) {
                            Icon(Icons.Outlined.FileOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Import ASSET-007")
                        }
                        if (asset.status.name == "IMPORTED_VERIFIED") {
                            OutlinedButton(
                                onClick = if (asset.playing) onStopSpeak else onPlayAsset007Sample,
                                modifier = Modifier.height(48.dp).testTag("play_asset007_button")
                            ) {
                                Icon(if (asset.playing) Icons.Outlined.StopCircle else Icons.AutoMirrored.Outlined.VolumeUp, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(if (asset.playing) "Stop" else "Preview")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onTestLiveSpeechContract("ASSET-007 contract check") },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("test_live_tts_contract_button")
                        ) { Text("Verify Live TTS Block") }
                        if (asset.status.name == "IMPORTED_VERIFIED") {
                            OutlinedButton(
                                onClick = onDeleteAsset007,
                                modifier = Modifier.height(48.dp).testTag("delete_asset007_button")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ASSET-007")
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("One-Time Owner Voice Enrollment", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusPill(
                            label = if (enroll.enrolled) "Enrolled Once" else "Optional",
                            tone = if (enroll.enrolled) BadgeTone.READY else BadgeTone.INFO
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(enroll.statusMessage, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Consent Recorded", if (enroll.consentGranted) "Yes" else "Not Yet")
                    KeyValueRow("Raw Audio Saved", if (enroll.rawAudioRetained) "Yes" else "No (Discarded Immediately)")
                    KeyValueRow("Sole Security Auth", "No — Manual Fallback & PIN Always Active")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = enrollmentConsent,
                            onCheckedChange = { enrollmentConsent = it },
                            modifier = Modifier.testTag("enroll_consent_checkbox")
                        )
                        Text(
                            "I consent to store an encrypted acoustic summary once (raw audio discarded).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (!micGranted) micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                else onEnrollVoiceFromMic(enrollmentConsent)
                            },
                            enabled = enrollmentConsent,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("enroll_voice_once_button")
                        ) {
                            Icon(Icons.Outlined.Mic, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(if (enroll.enrolled) "Re-enroll Profile" else "Enroll Once")
                        }
                        if (enroll.enrolled) {
                            OutlinedButton(
                                onClick = onDeleteVoiceProfile,
                                modifier = Modifier.height(48.dp).testTag("delete_voice_profile_button")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete voice profile")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Language Preference")
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    LanguageChoice.entries.forEach { choice ->
                        FilterChip(
                            selected = state.languageChoice == choice,
                            onClick = { onSetLanguage(choice) },
                            label = { Text(choice.label) }
                        )
                    }
                }
            }

            item { SectionHeader(title = "Voice Model Intake Slots") }
            items(state.voiceIntakeSlots, key = { it.slotId }) { slot ->
                GlassCard(contentPadding = 14.dp) {
                    Text(slot.slotId, style = MaterialTheme.typography.titleSmall)
                    Text(slot.role, style = MaterialTheme.typography.bodySmall)
                    KeyValueRow("State", slot.state, monoValue = true)
                    Text(slot.licenseAndSourceStatus, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(slot.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showImportAssetDialog) {
        AlertDialog(
            onDismissRequest = { showImportAssetDialog = false },
            title = { Text("Import Verified ASSET-007.ogg.enc.b64") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the owner decryption key/passphrase, then pick ASSET-007.ogg.enc.b64. Base64, payload, and Ogg SHA-256 checksums are strictly verified.")
                    OutlinedTextField(
                        value = ownerKeyDraft,
                        onValueChange = { ownerKeyDraft = it },
                        label = { Text("Owner Decryption Key") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (ownerKeyDraft.isNotBlank()) {
                        showImportAssetDialog = false
                        assetFilePicker.launch(arrayOf("*/*"))
                    }
                }) { Text("Choose Asset File") }
            },
            dismissButton = { TextButton(onClick = { showImportAssetDialog = false }) { Text("Cancel") } }
        )
    }
}
