package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.JarvisUiState
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill

private data class MoreEntry(
    val route: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val tone: BadgeTone,
    val icon: ImageVector
)

@Composable
fun MoreScreen(
    state: JarvisUiState,
    onOpenRoute: (String) -> Unit
) {
    val entries = listOf(
        MoreEntry(
            route = "code_studio",
            title = "Code Studio & Learning (A-07)",
            subtitle = "Language pack catalog, offline scratchpad, tutor & experience ledger",
            badge = "${state.languagePacks.size} L0",
            tone = BadgeTone.PLANNED,
            icon = Icons.Outlined.Code
        ),
        MoreEntry(
            route = "device",
            title = "Phone & Device",
            subtitle = "Live hardware audit, Permission Center & SD Portable Home (SAF)",
            badge = state.deviceAudit?.let { "API ${it.apiLevel}" } ?: "Audit",
            tone = BadgeTone.READY,
            icon = Icons.Outlined.PhoneAndroid
        ),
        MoreEntry(
            route = "memory",
            title = "Memory & Knowledge",
            subtitle = "Local user-controlled notes with search, edit, retention & delete",
            badge = "${state.memories.size} items",
            tone = BadgeTone.READY,
            icon = Icons.Outlined.Psychology
        ),
        MoreEntry(
            route = "models",
            title = "Models & AI Engine",
            subtitle = "Brain Bridge, SAF manifest verifier, local staging & candidates",
            badge = "${state.engineSnapshot.lifecycle.label} · ${state.registeredLocalModels.size} reg",
            tone = if (state.stagedModel != null) BadgeTone.INFO else BadgeTone.PLANNED,
            icon = Icons.Outlined.Memory
        ),
        MoreEntry(
            route = "voice",
            title = "Voice & Languages",
            subtitle = if (state.mithiVoiceEngine.id == "edge") {
                "Mithi v1 Edge (${state.mithiEdgeSpeaker.displayName} · 10 voices) · ASSET-007 preserved"
            } else {
                "Mithi Tiny (${state.mithiSpeaker.displayName} · ${state.mithiSpeaker.genderLabel}) · ASSET-007 preserved"
            },
            badge = run {
                val activeName = if (state.mithiVoiceEngine.id == "edge") state.mithiEdgeSpeaker.displayName else state.mithiSpeaker.displayName
                val ok = if (state.mithiVoiceEngine.id == "edge") {
                    state.mithiEdgeTelemetry.assetVerified && state.mithiEdgeTelemetry.lastError == null
                } else {
                    state.mithiTelemetry.assetVerified && state.mithiTelemetry.lastError == null
                }
                when {
                    state.asset007State.status.name == "IMPORTED_VERIFIED" -> "$activeName + 007"
                    ok -> "$activeName Ready"
                    else -> "Voice Error"
                }
            },
            tone = if (
                (state.mithiVoiceEngine.id == "edge" && state.mithiEdgeTelemetry.assetVerified && state.mithiEdgeTelemetry.lastError == null) ||
                (state.mithiVoiceEngine.id != "edge" && state.mithiTelemetry.assetVerified && state.mithiTelemetry.lastError == null)
            ) BadgeTone.READY else BadgeTone.BLOCKED,
            icon = Icons.Outlined.RecordVoiceOver
        ),
        MoreEntry(
            route = "power",
            title = "Power & Background",
            subtitle = "5-state power governor, battery temperature & thermal readout",
            badge = state.powerMode.title,
            tone = BadgeTone.READY,
            icon = Icons.Outlined.Bolt
        ),
        MoreEntry(
            route = "diagnostics",
            title = "Diagnostics & Recovery",
            subtitle = "Health checks, offline boundary proof & JARVIS-only recovery",
            badge = "${state.diagnostics.count { it.status == "PASS" }}/${state.diagnostics.size} PASS",
            tone = BadgeTone.READY,
            icon = Icons.Outlined.HealthAndSafety
        ),
        MoreEntry(
            route = "repo",
            title = "Repository & Change History",
            subtitle = "thevloger2024/JARVIS · 3-phase plan & governance truth snapshot",
            badge = "Read-only",
            tone = BadgeTone.INFO,
            icon = Icons.Outlined.History
        ),
        MoreEntry(
            route = "vault",
            title = "Private Vault",
            subtitle = "Android Keystore AES-256-GCM encrypted notes & device credential gate",
            badge = if (state.vaultUnlocked) "Unlocked" else "Locked",
            tone = if (state.vaultUnlocked) BadgeTone.PLANNED else BadgeTone.READY,
            icon = Icons.Outlined.Lock
        ),
        MoreEntry(
            route = "settings",
            title = "Settings / Help",
            subtitle = "Theme, language, quiet hours, JSON export, wipe & limitations",
            badge = state.themeMode.lowercase().replaceFirstChar { it.uppercase() },
            tone = BadgeTone.NEUTRAL,
            icon = Icons.Outlined.Settings
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("More", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "MARK 37 subsystems · 100% local baseline",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            SectionHeader(title = "Subsystems")
        }
        items(entries.size) { index ->
            val item = entries[index]
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("more_${item.route}"),
                onClick = { onOpenRoute(item.route) },
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusPill(label = item.badge, tone = item.tone)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open ${item.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
