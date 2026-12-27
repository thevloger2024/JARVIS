package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.JarvisUiState
import com.example.data.model.PowerMode
import com.example.data.model.TaskStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.BilingualText
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: JarvisUiState,
    onSendCommand: (String) -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenRoute: (String) -> Unit
) {
    var quickInput by remember { mutableStateOf("") }
    val audit = state.deviceAudit
    val unreadAlerts = state.alerts.count { !it.isRead }
    val activeTasks = state.tasks.filter {
        it.status == TaskStatus.QUEUED || it.status == TaskStatus.RUNNING || it.status == TaskStatus.APPROVAL_NEEDED
    }
    val assistantTone = when (state.powerMode) {
        PowerMode.RECOVERY -> BadgeTone.BLOCKED
        PowerMode.DEEP_SLEEP -> BadgeTone.NEUTRAL
        else -> BadgeTone.READY
    }
    val assistantLabel = when (state.powerMode) {
        PowerMode.DEEP_SLEEP -> "Sleeping (Local)"
        PowerMode.WATCH -> "Watch (Local)"
        PowerMode.ACTIVE -> "Ready (Local)"
        PowerMode.TASK -> "Task Mode"
        PowerMode.RECOVERY -> "Recovery Mode"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "JARVIS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "MARK 37 · Prototype 2 · ${state.languageChoice.nativeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        label = "Offline",
                        tone = BadgeTone.READY,
                        icon = Icons.Outlined.CloudOff
                    )
                    IconButton(
                        onClick = onOpenActivity,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Alerts and Activity ($unreadAlerts unread)"
                        )
                    }
                }
            }
        }

        // Restrained Liquid Glass assistant status & command card (NO floating orb!)
        item {
            GlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = assistantLabel, tone = assistantTone)
                    StatusPill(
                        label = if (state.stagedModel != null) "1 Staged (Contract)" else "0 LLM · Kotlin Bridge",
                        tone = if (state.stagedModel != null) BadgeTone.INFO else BadgeTone.PLANNED,
                        mono = true
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val voiceOk = if (state.mithiVoiceEngine.id == "edge") {
                        state.mithiEdgeTelemetry.assetVerified && state.mithiEdgeTelemetry.lastError == null
                    } else {
                        state.mithiTelemetry.assetVerified && state.mithiTelemetry.lastError == null
                    }
                    val activeVoiceLabel = if (state.mithiVoiceEngine.id == "edge") {
                        "Edge · ${state.mithiEdgeSpeaker.displayName}"
                    } else {
                        "${state.mithiSpeaker.displayName} Voice"
                    }
                    StatusPill(
                        label = if (voiceOk) activeVoiceLabel else "Voice Error",
                        tone = if (voiceOk) BadgeTone.READY else BadgeTone.BLOCKED
                    )
                    StatusPill(
                        label = if (state.asset007State.status.name == "IMPORTED_VERIFIED") "ASSET-007 Ready" else "ASSET-007 Missing",
                        tone = if (state.asset007State.status.name == "IMPORTED_VERIFIED") BadgeTone.READY else BadgeTone.BLOCKED
                    )
                    StatusPill(
                        label = "SD: ${state.cardHealth.connectionState.label}",
                        tone = if (state.sdCardUri != null && state.cardHealth.connectionState.name == "CONNECTED_HEALTHY") BadgeTone.READY else BadgeTone.NEUTRAL
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                BilingualText(
                    text = "Local deterministic Brain Bridge is active. Ask for device health, safe math, tasks, memory, or language packs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quickInput,
                        onValueChange = { quickInput = it },
                        placeholder = {
                            Text(
                                "EN / हिंदी / Hinglish command…",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_command_input"),
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (quickInput.isNotBlank()) {
                                    onSendCommand(quickInput)
                                    quickInput = ""
                                    onOpenAssistant()
                                }
                            }
                        )
                    )
                    FilledIconButton(
                        onClick = {
                            if (quickInput.isNotBlank()) {
                                onSendCommand(quickInput)
                                quickInput = ""
                            }
                            onOpenAssistant()
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("home_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send command"
                        )
                    }
                }
            }
        }

        // Live Device & Power Summary
        item {
            SectionHeader(
                title = "Device & Power",
                subtitle = audit?.let { "${it.manufacturer} ${it.model} · API ${it.apiLevel}" } ?: "Reading sensors…",
                trailing = {
                    TextButton(onClick = { onOpenRoute("power") }) {
                        Text("Power")
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Battery",
                    value = audit?.let { "${it.batteryPercent}%" } ?: "—",
                    detail = audit?.let { if (it.isCharging) "Charging · ${it.batteryTempC}°C" else "${it.batteryTempC}°C" },
                    icon = if (audit?.isCharging == true) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryStd,
                    tone = if ((audit?.batteryPercent ?: 100) <= 20) BadgeTone.BLOCKED else BadgeTone.READY,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Free RAM",
                    value = audit?.let { "${it.availRamMb} MB" } ?: "—",
                    detail = audit?.let { "of ${it.totalRamMb} MB" },
                    icon = Icons.Outlined.Memory,
                    tone = if (audit?.lowMemory == true) BadgeTone.BLOCKED else BadgeTone.INFO,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Storage",
                    value = audit?.let { String.format(Locale.US, "%.1f GB", it.availStorageGb) } ?: "—",
                    detail = audit?.let { String.format(Locale.US, "of %.0f GB free", it.totalStorageGb) },
                    icon = Icons.Outlined.SdStorage,
                    tone = BadgeTone.INFO,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Power Mode",
                    value = state.powerMode.title,
                    detail = state.powerMode.modelPolicy,
                    icon = Icons.Outlined.Bolt,
                    tone = BadgeTone.READY,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Active Tasks
        item {
            SectionHeader(
                title = "Active Queue",
                subtitle = "${activeTasks.size} open · $unreadAlerts unread alerts",
                trailing = {
                    TextButton(onClick = onOpenActivity) {
                        Text("View All")
                    }
                }
            )
        }
        item {
            if (activeTasks.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No open tasks. Add one from Activity or type \"add task …\" in Assistant.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeTasks.take(3).forEach { task ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onOpenActivity,
                            contentPadding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${task.id} · ${task.agentId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                StatusPill(
                                    label = task.status.label,
                                    tone = when (task.status) {
                                        TaskStatus.APPROVAL_NEEDED -> BadgeTone.PLANNED
                                        TaskStatus.RUNNING -> BadgeTone.READY
                                        TaskStatus.BLOCKED, TaskStatus.FAILED -> BadgeTone.BLOCKED
                                        else -> BadgeTone.INFO
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Quick Workspace Shortcuts
        item {
            SectionHeader(title = "Workspace Shortcuts")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShortcutCard(
                        title = "Code Studio",
                        subtitle = "${state.languagePacks.size} L0 packs",
                        icon = Icons.Outlined.Code,
                        onClick = { onOpenRoute("code_studio") },
                        modifier = Modifier.weight(1f).testTag("shortcut_code_studio")
                    )
                    ShortcutCard(
                        title = "Voice Lab",
                        subtitle = if (state.mithiTelemetry.assetVerified) "${state.mithiSpeaker.displayName} · Mithi Tiny" else "Voice Blocked",
                        icon = Icons.Outlined.RecordVoiceOver,
                        onClick = { onOpenRoute("voice") },
                        modifier = Modifier.weight(1f).testTag("shortcut_voice")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShortcutCard(
                        title = "Private Vault",
                        subtitle = if (state.vaultUnlocked) "Unlocked" else "AES-256 Locked",
                        icon = Icons.Outlined.Lock,
                        onClick = { onOpenRoute("vault") },
                        modifier = Modifier.weight(1f).testTag("shortcut_vault")
                    )
                    ShortcutCard(
                        title = "Diagnostics",
                        subtitle = "${state.diagnostics.count { it.status == "PASS" }}/${state.diagnostics.size} PASS",
                        icon = Icons.Outlined.HealthAndSafety,
                        onClick = { onOpenRoute("diagnostics") },
                        modifier = Modifier.weight(1f).testTag("shortcut_diagnostics")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShortcutCard(
                        title = "Memory",
                        subtitle = "${state.memories.size} local items",
                        icon = Icons.Outlined.Psychology,
                        onClick = { onOpenRoute("memory") },
                        modifier = Modifier.weight(1f)
                    )
                    ShortcutCard(
                        title = "Models",
                        subtitle = if (state.stagedModel != null) "1 staged" else "${state.registeredLocalModels.size} registered",
                        icon = Icons.Outlined.TaskAlt,
                        onClick = { onOpenRoute("models") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        onClick = onClick,
        contentPadding = 14.dp
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
