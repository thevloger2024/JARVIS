package com.example.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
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
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.JarvisUiState
import com.example.data.sd.CardConnectionState
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenScaffold
import java.util.Locale

@Composable
fun DeviceScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onUpdateDeviceLabel: (String) -> Unit,
    onRotateIdentityKey: () -> Unit,
    onAttachSdFolder: (Uri) -> Unit,
    onRefreshSdHealth: () -> Unit,
    onSyncSnapshot: (String) -> Unit,
    onReconcileJournal: () -> Unit,
    onRestoreSnapshot: (Boolean, String) -> Unit,
    onDetachSdFolder: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    val audit = state.deviceAudit
    val identity = state.identitySnapshot
    val card = state.cardHealth
    var labelDraft by remember(state.deviceLabel) { mutableStateOf(state.deviceLabel) }
    var showSyncDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { onRefresh() }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) onAttachSdFolder(uri) }

    SubScreenScaffold(
        title = "Phone & Device",
        subtitle = "Device identity, hardware audit, permissions & SD archive",
        onBack = onBack,
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Refresh device audit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "Device Identity & Keystore",
                    subtitle = "Random per-install UUID · Zero IMEI, serial, or MAC"
                )
            }
            item {
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(identity?.keyState?.label ?: "Initializing Keystore", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusPill(
                            label = if (identity?.keyState?.isHealthy == true) "Healthy" else "Action Needed",
                            tone = if (identity?.keyState?.isHealthy == true) BadgeTone.READY else BadgeTone.BLOCKED
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Install UUID", identity?.installationUuid ?: audit?.installationId ?: "—", monoValue = true)
                    KeyValueRow("Public Key FP", identity?.publicKeyFingerprint?.take(24)?.plus("…") ?: "—", monoValue = true)
                    KeyValueRow("Hardware Keystore", if (identity?.keystoreHardwareBacked == true) "Active (EC P-256)" else "Software Fallback")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = labelDraft,
                            onValueChange = { labelDraft = it },
                            label = { Text("Friendly Device Label") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("device_label_input")
                        )
                        Button(
                            onClick = { onUpdateDeviceLabel(labelDraft) },
                            modifier = Modifier.height(48.dp).testTag("save_device_label_button")
                        ) { Text("Save") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRotateIdentityKey,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("rotate_identity_key_button")
                    ) {
                        Icon(Icons.Outlined.Key, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Rotate / Recover Keystore Identity Key")
                    }
                }
            }

            if (audit != null) {
                item { SectionHeader(title = "Hardware & OS Profile") }
                item {
                    GlassCard(contentPadding = 14.dp) {
                        KeyValueRow("Manufacturer / Model", "${audit.manufacturer} ${audit.model}")
                        KeyValueRow("Android / API", "Android ${audit.androidVersion} (API ${audit.apiLevel})")
                        KeyValueRow("Supported ABIs", audit.abis.joinToString(", "), monoValue = true)
                        KeyValueRow("RAM (Avail / Total)", "${audit.availRamMb} MB / ${audit.totalRamMb} MB", monoValue = true)
                        KeyValueRow("Storage (Avail / Total)", String.format(Locale.US, "%.1f GB / %.1f GB", audit.availStorageGb, audit.totalStorageGb), monoValue = true)
                        KeyValueRow("Battery & Thermal", "${audit.batteryPercent}% · ${audit.batteryTempC}°C · ${audit.thermalStatus}")
                    }
                }
            }

            item {
                SectionHeader(
                    title = "SD Portable Archive (SAF)",
                    subtitle = "Transactional journal, SHA-256 integrity & encrypted cross-device restore"
                )
            }
            item {
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("JARVIS_CARD Archive", style = MaterialTheme.typography.titleSmall)
                        StatusPill(
                            label = card.connectionState.label,
                            tone = when (card.connectionState) {
                                CardConnectionState.CONNECTED_HEALTHY -> BadgeTone.READY
                                CardConnectionState.NOT_CONFIGURED -> BadgeTone.PLANNED
                                else -> BadgeTone.BLOCKED
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(card.statusDetail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Archive ID", card.archiveId ?: "Not initialized", monoValue = true)
                    KeyValueRow("Schema Version", card.schemaVersion?.toString() ?: "—", monoValue = true)
                    KeyValueRow("Active Snapshot", card.activeSnapshotId ?: "None yet", monoValue = true)
                    KeyValueRow("Unsynced Local Changes", "${state.unsyncedChangesCount}", monoValue = true)
                    KeyValueRow("Registered Devices", "${card.registeredDevices.size} device(s)")
                    if (card.incompleteJournalTxIds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onReconcileJournal,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reconcile_journal_button")
                        ) { Text("Reconcile ${card.incompleteJournalTxIds.size} Interrupted Journal TX") }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { folderPicker.launch(null) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("pick_sd_folder_button")
                        ) {
                            Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(if (state.sdCardUri != null) "Change Card" else "Select Folder")
                        }
                        if (state.sdCardUri != null) {
                            OutlinedButton(
                                onClick = onRefreshSdHealth,
                                modifier = Modifier.height(48.dp)
                            ) { Text("Inspect") }
                            OutlinedButton(
                                onClick = onDetachSdFolder,
                                modifier = Modifier.height(48.dp)
                            ) { Text("Detach") }
                        }
                    }
                    if (state.sdCardUri != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showSyncDialog = true },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sd_sync_snapshot_button")
                            ) {
                                Icon(Icons.Outlined.CloudUpload, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Sync Snapshot")
                            }
                            OutlinedButton(
                                onClick = { showRestoreDialog = true },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sd_restore_snapshot_button")
                            ) {
                                Icon(Icons.Outlined.CloudDownload, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Restore")
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Permission Center") }
            items(state.permissions, key = { it.key }) { perm ->
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(perm.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        val badgeLabel = when {
                            perm.key == "network_policy" -> if (!perm.isGranted) "Omitted (Safe)" else "Declared"
                            perm.isGranted -> "Granted"
                            else -> "Not Granted"
                        }
                        val tone = when {
                            perm.key == "network_policy" -> if (!perm.isGranted) BadgeTone.READY else BadgeTone.BLOCKED
                            perm.isGranted -> BadgeTone.READY
                            else -> BadgeTone.PLANNED
                        }
                        StatusPill(label = badgeLabel, tone = tone)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(perm.purpose, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Fallback: ${perm.deniedFallback}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (perm.key != "network_policy") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!perm.isSpecialAccess && !perm.isGranted) {
                                Button(
                                    onClick = {
                                        when (perm.key) {
                                            "mic" -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            "notif" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else onOpenAppSettings()
                                        }
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Request") }
                            }
                            OutlinedButton(
                                onClick = { if (perm.key == "notif_listener") onOpenNotificationSettings() else onOpenAppSettings() },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Outlined.Settings, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("OS Settings")
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    if (showSyncDialog) {
        var pass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSyncDialog = false },
            title = { Text("Sync Encrypted Portable Snapshot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Set an owner passphrase (min 6 characters). Private Vault & device Keystore private keys are never exported.")
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        label = { Text("Owner Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pass.length >= 6) {
                        onSyncSnapshot(pass)
                        showSyncDialog = false
                    }
                }) { Text("Commit Snapshot") }
            },
            dismissButton = { TextButton(onClick = { showSyncDialog = false }) { Text("Cancel") } }
        )
    }

    if (showRestoreDialog) {
        var consent by remember { mutableStateOf(false) }
        var pass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Portable Snapshot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cross-device restores require explicit owner consent and the matching snapshot passphrase.")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = consent, onCheckedChange = { consent = it })
                        Text("I authorize restoring JARVIS memory/tasks onto this device.", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        label = { Text("Owner Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pass.isNotBlank()) {
                        onRestoreSnapshot(consent, pass)
                        showRestoreDialog = false
                    }
                }) { Text("Verify & Restore") }
            },
            dismissButton = { TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") } }
        )
    }
}
