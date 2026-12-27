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
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenScaffold
import com.example.voice.mithi.MithiContract
import com.example.voice.mithi.MithiModelLoadState
import java.util.Locale

@Composable
fun ModelsScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onImportModelManifest: (String, Uri) -> Unit,
    onStageModel: (LocalModelManifest, Uri) -> Unit,
    onUnloadStagedModel: () -> Unit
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
        subtitle = "Brain Bridge · Local staging · 0 cloud fallback",
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                val bh = state.brainHealth
                GlassCard(elevated = true, contentPadding = 14.dp) {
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
    onUnloadMithiModel: () -> Unit = {},
    onSetSpeechParams: (Float, Float) -> Unit = { _, _ -> },
    onSetAutoSpeak: (Boolean) -> Unit = {},
    onSpeakCustomText: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val asset = state.asset007State
    val mithi = state.mithiTelemetry
    val enroll = state.voiceEnrollmentState
    var showImportAssetDialog by remember { mutableStateOf(false) }
    var ownerKeyDraft by remember { mutableStateOf("") }
    var customSpeechDraft by remember { mutableStateOf("Namaste! Main JARVIS Prototype 2 hoon. Sab offline chal raha hai.") }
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
        subtitle = "Mithi Tiny (Satvik) temporary voice · ASSET-007 vault preserved",
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val mithiTone = when (mithi.loadState) {
                    MithiModelLoadState.READY, MithiModelLoadState.SPEAKING -> BadgeTone.READY
                    MithiModelLoadState.LOADING, MithiModelLoadState.UNLOADED ->
                        if (mithi.assetVerified) BadgeTone.INFO else BadgeTone.BLOCKED
                    MithiModelLoadState.ERROR -> BadgeTone.BLOCKED
                }
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Active Voice: Mithi Tiny v1 (Satvik)",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(label = mithi.loadState.label, tone = mithiTone)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(mithi.statusDetail, style = MaterialTheme.typography.bodySmall)
                    if (!mithi.lastError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Error: ${mithi.lastError}",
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
                    KeyValueRow("Voice ID / Speaker", "${mithi.activeVoiceId} · ${mithi.activeSpeaker}", monoValue = true)
                    KeyValueRow("Model & Revision", "${MithiContract.MODEL_REPO}@${MithiContract.MODEL_REVISION.take(8)}", monoValue = true)
                    KeyValueRow("License / Audio", "${mithi.licenseId} · 24 kHz mono WAV")
                    KeyValueRow("Inference Engine", mithi.runtimeEngine)
                    KeyValueRow("Languages", "EN · हिंदी · Hinglish")
                    if (mithi.compressedBundleBytes > 0L) {
                        KeyValueRow(
                            "Bundle / Unpacked",
                            String.format(
                                Locale.US,
                                "%.1f MB compressed / %.1f MB unpacked",
                                mithi.compressedBundleBytes / (1024.0 * 1024.0),
                                mithi.extractedStorageBytes / (1024.0 * 1024.0)
                            ),
                            monoValue = true
                        )
                    }
                    if (mithi.lastLatencyMs != null && mithi.lastSampleCount != null) {
                        KeyValueRow(
                            "Last Synthesis",
                            "${mithi.lastLatencyMs} ms · ${mithi.lastSampleCount} samples (${mithi.lastLanguageTag ?: "auto"})",
                            monoValue = true
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPlayMithiPreview,
                            enabled = mithi.assetVerified && mithi.loadState != MithiModelLoadState.ERROR,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("mithi_preview_button")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.VolumeUp, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Speak Preview")
                        }
                        OutlinedButton(
                            onClick = onStopSpeak,
                            modifier = Modifier.height(48.dp).testTag("mithi_stop_button")
                        ) {
                            Icon(Icons.Outlined.StopCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Stop")
                        }
                    }
                    if (mithi.loadState == MithiModelLoadState.READY || mithi.loadState == MithiModelLoadState.SPEAKING) {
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
                                "Tune Satvik speed, pitch, and automatic reply playback.",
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
                        onClick = { onSetSpeechParams(1.0f, 1.0f) },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Reset Defaults (1.00x)") }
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
                        enabled = mithi.assetVerified && mithi.loadState != MithiModelLoadState.ERROR && customSpeechDraft.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("voice_speak_custom_button")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Speak Custom Text")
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
