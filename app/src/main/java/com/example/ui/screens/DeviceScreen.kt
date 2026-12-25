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
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.JarvisUiState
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
    onAttachSdFolder: (Uri) -> Unit,
    onDetachSdFolder: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    val audit = state.deviceAudit
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { onRefresh() }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) onAttachSdFolder(uri)
    }

    SubScreenScaffold(
        title = "Phone & Device",
        subtitle = "Live hardware audit, permissions & SD portable home",
        onBack = onBack,
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Refresh device audit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(title = "Hardware & OS Profile")
            }
            if (audit != null) {
                item {
                    GlassCard(elevated = true, contentPadding = 14.dp) {
                        KeyValueRow("Manufacturer / Model", "${audit.manufacturer} ${audit.model}")
                        KeyValueRow("Device / Hardware", "${audit.device} / ${audit.hardware}", monoValue = true)
                        KeyValueRow("Android / API", "Android ${audit.androidVersion} (API ${audit.apiLevel})")
                        KeyValueRow("Security Patch", audit.securityPatch, monoValue = true)
                        KeyValueRow("Build Display", audit.buildFingerprint, monoValue = true)
                        KeyValueRow("CPU Cores", "${audit.cpuCores}", monoValue = true)
                        KeyValueRow("Supported ABIs", audit.abis.joinToString(", "), monoValue = true)
                        KeyValueRow("RAM (Avail / Total)", "${audit.availRamMb} MB / ${audit.totalRamMb} MB", monoValue = true)
                        KeyValueRow(
                            "Storage (Avail / Total)",
                            String.format(Locale.US, "%.1f GB / %.1f GB", audit.availStorageGb, audit.totalStorageGb),
                            monoValue = true
                        )
                        KeyValueRow("Battery", "${audit.batteryPercent}% · ${audit.batteryHealth} · ${audit.batteryTempC}°C")
                        KeyValueRow("Thermal Status", audit.thermalStatus)
                        KeyValueRow("Screen", "${audit.screenResolution} @ ${audit.densityDpi} dpi", monoValue = true)
                        KeyValueRow("Locale", audit.locale, monoValue = true)
                        KeyValueRow("JARVIS Install ID", audit.installationId, monoValue = true)
                    }
                }
            }

            item {
                SectionHeader(
                    title = "SD Portable Home (SAF)",
                    subtitle = "Zero broad storage permissions; uses system folder picker"
                )
            }
            item {
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("JARVIS_CARD Folder", style = MaterialTheme.typography.titleSmall)
                        StatusPill(
                            label = if (state.sdCardUri != null) "Connected" else "Not Selected",
                            tone = if (state.sdCardUri != null) BadgeTone.READY else BadgeTone.PLANNED
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        if (state.sdCardUri != null) {
                            "Linked folder: ${state.sdCardFolderName}\nVersioned skeleton initialized: models/, memory/, profiles/, devices/, packages/, integrity/, logs/, backups/."
                        } else {
                            "Select a user-approved subfolder (on SD card or internal storage) to initialize the JARVIS_CARD portable structure."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { folderPicker.launch(null) },
                            modifier = Modifier.testTag("pick_sd_folder_button")
                        ) {
                            Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(if (state.sdCardUri != null) "Change Folder" else "Choose Folder")
                        }
                        if (state.sdCardUri != null) {
                            OutlinedButton(onClick = onDetachSdFolder) {
                                Text("Detach")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Permission Center")
            }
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
                            perm.key == "network_policy" -> if (!perm.isGranted) BadgeTone.READY else BadgeTone.PLANNED
                            perm.isGranted -> BadgeTone.READY
                            else -> BadgeTone.PLANNED
                        }
                        StatusPill(label = badgeLabel, tone = tone)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(perm.purpose, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Fallback: ${perm.deniedFallback}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (perm.key != "network_policy") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!perm.isSpecialAccess && !perm.isGranted) {
                                Button(onClick = {
                                    when (perm.key) {
                                        "mic" -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        "notif" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onOpenAppSettings()
                                        }
                                    }
                                }) {
                                    Text("Request")
                                }
                            }
                            OutlinedButton(onClick = {
                                if (perm.key == "notif_listener") onOpenNotificationSettings() else onOpenAppSettings()
                            }) {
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
}
