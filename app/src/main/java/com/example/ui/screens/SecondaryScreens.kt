package com.example.ui.screens

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.JarvisUiState
import com.example.data.model.LanguageChoice
import com.example.data.model.MemoryItem
import com.example.data.model.PowerMode
import com.example.data.seed.JarvisCatalogSeed
import com.example.ui.components.BadgeTone
import com.example.ui.components.BilingualText
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun MemoryScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onAddMemory: (String, String, String) -> Unit,
    onDeleteMemory: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    val filtered = remember(state.memories, query) {
        val q = query.trim().lowercase()
        state.memories.filter {
            q.isEmpty() || it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
        }
    }

    SubScreenScaffold(
        title = "Memory & Knowledge",
        subtitle = "${state.memories.size} local records (SQLite)",
        onBack = onBack,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, modifier = Modifier.testTag("add_memory_fab")) {
                Icon(Icons.Outlined.Add, contentDescription = "Add memory item")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    placeholder = { Text("Search local memories…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Psychology,
                        title = "No local memories yet",
                        message = "Tap + to store user-controlled notes, or type \"remember <text>\" in Assistant."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { mem: MemoryItem ->
                    GlassCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(label = mem.id, tone = BadgeTone.INFO, mono = true)
                                StatusPill(label = mem.languageTag, tone = BadgeTone.NEUTRAL)
                            }
                            IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Forget memory")
                            }
                        }
                        BilingualText(mem.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        BilingualText(mem.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Source: ${mem.source} · Retention: ${mem.retention}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var lang by remember { mutableStateOf("English") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Save Local Memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("English", "Hindi", "Hinglish").forEach { tag ->
                            FilterChip(selected = lang == tag, onClick = { lang = tag }, label = { Text(tag) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onAddMemory(title, content, lang)
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun PowerScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onSelectPowerMode: (PowerMode) -> Unit
) {
    val audit = state.deviceAudit
    val adv = state.powerAdvisory
    SubScreenScaffold(
        title = "Power & Background",
        subtitle = "Five-state governor & live battery/thermal readout",
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (adv != null) {
                item {
                    GlassCard(elevated = true, contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Power Governor Advisory", style = MaterialTheme.typography.titleSmall)
                            StatusPill(
                                label = adv.effectiveMode.title,
                                tone = if (adv.autoSafetyOverrideActive) BadgeTone.BLOCKED else BadgeTone.READY
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(adv.reason, style = MaterialTheme.typography.bodySmall)
                        KeyValueRow("Heavy Tasks Allowed", if (adv.heavyOperationsPermitted) "Yes" else "No (Protected)")
                    }
                }
            }
            if (audit != null) {
                item {
                    GlassCard(contentPadding = 14.dp) {
                        KeyValueRow("Battery Level", "${audit.batteryPercent}% (${if (audit.isCharging) "Charging" else "Discharging"})")
                        KeyValueRow("Temperature", "${audit.batteryTempC}°C · Health: ${audit.batteryHealth}", monoValue = true)
                        KeyValueRow("OS Power Saver", if (audit.isPowerSaveMode) "ON" else "OFF", monoValue = true)
                        KeyValueRow("Thermal Status", audit.thermalStatus)
                    }
                }
            }
            item { SectionHeader(title = "Five Power Modes") }
            items(PowerMode.entries, key = { it.id }) { mode ->
                val active = state.powerMode == mode
                GlassCard(elevated = active, onClick = { onSelectPowerMode(mode) }, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mode.title, style = MaterialTheme.typography.titleSmall)
                        StatusPill(label = if (active) "Active State" else mode.modelPolicy, tone = if (active) BadgeTone.READY else BadgeTone.NEUTRAL)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(mode.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun DiagnosticsScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onRunDiagnostics: () -> Unit,
    onBuildRedactedDiagnosticsJson: suspend () -> String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    SubScreenScaffold(
        title = "Diagnostics & Recovery",
        subtitle = "Bounded privacy-safe local self-checks",
        onBack = onBack,
        actions = {
            IconButton(onClick = onRunDiagnostics) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Re-run diagnostics")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRunDiagnostics,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("run_diagnostics_button")
                    ) {
                        Icon(Icons.Outlined.HealthAndSafety, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Run Local Diagnostics (ACT-RECOVERY-001)")
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val report = onBuildRedactedDiagnosticsJson()
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "JARVIS Redacted Diagnostics")
                                    putExtra(Intent.EXTRA_TEXT, report)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export Redacted Diagnostics"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_redacted_diagnostics_button")
                    ) {
                        Icon(Icons.Outlined.FileDownload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Export Redacted Diagnostics Bundle")
                    }
                }
            }
            items(state.diagnostics, key = { it.id }) { check ->
                val tone = when (check.status) {
                    "PASS" -> BadgeTone.READY
                    "WARN" -> BadgeTone.PLANNED
                    "BLOCKED" -> BadgeTone.BLOCKED
                    else -> BadgeTone.INFO
                }
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(check.component, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusPill(label = check.status, tone = tone, mono = true)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(check.detail, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(check.actionHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun RepoHistoryScreen(onBack: () -> Unit) {
    SubScreenScaffold(
        title = "Repository & History",
        subtitle = "thevloger2024/JARVIS · read-only snapshot",
        onBack = onBack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    KeyValueRow("Repository", "thevloger2024/JARVIS", monoValue = true)
                    KeyValueRow("Project ID", "MARK 37", monoValue = true)
                    KeyValueRow("Network Sync", "Disabled (offline baseline)")
                    KeyValueRow("Other MARK Repos", "Strictly untouched")
                    KeyValueRow("Delivery Phases", "Exactly 3 phases")
                }
            }
            item { SectionHeader(title = "Three-Phase Delivery Plan") }
            items(JarvisCatalogSeed.phaseSummary.size) { i ->
                val (phase, name, status) = JarvisCatalogSeed.phaseSummary[i]
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = phase, tone = BadgeTone.INFO, mono = true)
                        StatusPill(
                            label = if (i == 1) "Prototype 2 / Device Pending" else if (i == 0) "Contracts Tested / LLM Pending" else "Planned",
                            tone = if (i == 0) BadgeTone.INFO else if (i == 1) BadgeTone.READY else BadgeTone.PLANNED
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(name, style = MaterialTheme.typography.titleSmall)
                    Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun VaultScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onUnlock: () -> Unit,
    onLock: () -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }

    val credLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result -> if (result.resultCode == android.app.Activity.RESULT_OK) onUnlock() }

    fun requestUnlock() {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        @Suppress("DEPRECATION")
        val intent = if (km.isDeviceSecure) km.createConfirmDeviceCredentialIntent(
            "Unlock Private Vault",
            "Verify device credential to decrypt local JARVIS Vault notes."
        ) else null
        if (intent != null) credLauncher.launch(intent) else onUnlock()
    }

    SubScreenScaffold(
        title = "Private Vault",
        subtitle = "Android Keystore AES-256-GCM",
        onBack = {
            if (state.vaultUnlocked) onLock()
            onBack()
        },
        actions = {
            if (state.vaultUnlocked) {
                IconButton(onClick = onLock) { Icon(Icons.Outlined.Lock, contentDescription = "Lock Vault") }
            }
        },
        floatingActionButton = {
            if (state.vaultUnlocked) {
                FloatingActionButton(onClick = { showAdd = true }, modifier = Modifier.testTag("vault_add_fab")) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add encrypted note")
                }
            }
        }
    ) { padding ->
        if (!state.vaultUnlocked) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassCard(elevated = true, contentPadding = 24.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Private Vault is Locked", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Notes are encrypted at rest with AES-256-GCM. Failed attempts enforce a non-destructive cooldown.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val kmCheck = remember(context) { context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager }
                        if (!kmCheck.isDeviceSecure) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Security note: no device screen lock (PIN/pattern/biometric) is set. Set one in Android Settings for stronger protection.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        state.vaultError?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = ::requestUnlock,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vault_unlock_button")
                        ) {
                            Icon(Icons.Outlined.LockOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Unlock Vault")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { StatusPill(label = "Unlocked · Encrypted on Disk", tone = BadgeTone.READY, icon = Icons.Outlined.CheckCircle) }
                if (state.vaultNotes.isEmpty()) {
                    item { EmptyStateCard(Icons.Outlined.LockOpen, "Vault is empty", "Tap + to save an AES-256-GCM encrypted local note.") }
                } else {
                    items(state.vaultNotes, key = { it.id }) { note ->
                        GlassCard(contentPadding = 14.dp) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(note.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onDeleteNote(note.id) }) { Icon(Icons.Outlined.DeleteOutline, "Delete Vault note") }
                            }
                            Text(note.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New Encrypted Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Secret note") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onAddNote(title, body)
                        showAdd = false
                    }
                }) { Text("Encrypt & Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
