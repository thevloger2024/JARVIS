package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.JarvisUiState
import com.example.data.model.LanguagePack
import com.example.data.seed.JarvisCatalogSeed
import com.example.ui.components.BadgeTone
import com.example.ui.components.BilingualText
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenScaffold
import com.example.ui.theme.JetBrainsMono

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeStudioScreen(
    state: JarvisUiState,
    onBack: () -> Unit,
    onSaveScratchpad: (String, String, String, String?) -> Unit,
    onAddExperience: (String, String, String, String, Boolean) -> Unit,
    onDeleteExperience: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPack by remember { mutableStateOf<LanguagePack?>(null) }

    SubScreenScaffold(
        title = "Code Studio (A-07)",
        subtitle = "${state.languagePacks.size} cataloged · 0 runtimes installed",
        onBack = onBack
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                edgePadding = 16.dp
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Pack Catalog (${state.languagePacks.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Scratchpad") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Tutor") })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Experience (${state.experiences.size})") })
            }

            when (selectedTab) {
                0 -> PackCatalogTab(state.languagePacks, onSelectPack = { selectedPack = it })
                1 -> ScratchpadTab(state, onSaveScratchpad = onSaveScratchpad)
                2 -> TutorTab()
                3 -> ExperienceTab(state, onAddExperience = onAddExperience, onDeleteExperience = onDeleteExperience)
            }
        }
    }

    selectedPack?.let { pack ->
        ModalBottomSheet(onDismissRequest = { selectedPack = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = pack.packId, tone = BadgeTone.INFO, mono = true)
                    StatusPill(label = "${pack.supportLevel} · NOT INSTALLED", tone = BadgeTone.PLANNED)
                }
                Text(pack.language, style = MaterialTheme.typography.titleLarge)
                GlassCard(contentPadding = 12.dp) {
                    KeyValueRow("Capability", pack.plannedAndroidCapability)
                    KeyValueRow("Toolchain Strategy", pack.toolchainStrategy)
                    KeyValueRow("State", pack.state, monoValue = true)
                    KeyValueRow("Runtime Installed", pack.runtimeInstalled.toString(), monoValue = true)
                    KeyValueRow("Verified", pack.verified.toString(), monoValue = true)
                    KeyValueRow("Owner Approval", pack.ownerApproval, monoValue = true)
                    KeyValueRow("Network Policy", "DENY", monoValue = true)
                }
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Outlined.Block, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Run Unavailable (No Isolated Sandbox Verified)")
                }
                Text(
                    "Catalog rows do not authorize or enable code execution, package installs, or shell access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PackCatalogTab(
    packs: List<LanguagePack>,
    onSelectPack: (LanguagePack) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(packs, query) {
        val q = query.trim().lowercase()
        packs.filter {
            q.isEmpty() ||
                it.language.lowercase().contains(q) ||
                it.packId.lowercase().contains(q) ||
                it.toolchainStrategy.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                placeholder = { Text("Search Python, Kotlin, QuickJS, SQL…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("pack_search_input"),
                shape = MaterialTheme.shapes.medium
            )
        }
        item {
            Text(
                "Showing ${filtered.size} of ${packs.size} packs · source: bundled language-packs.json (all L0)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(filtered, key = { it.packId }) { pack ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSelectPack(pack) },
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = pack.packId, tone = BadgeTone.INFO, mono = true)
                    StatusPill(label = pack.supportLevel, tone = BadgeTone.PLANNED, mono = true)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(pack.language, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    pack.toolchainStrategy,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ScratchpadTab(
    state: JarvisUiState,
    onSaveScratchpad: (String, String, String, String?) -> Unit
) {
    val active = state.scratchpads.firstOrNull()
    var fileName by remember(active?.id) { mutableStateOf(active?.fileName ?: "scratch.py") }
    var packId by remember(active?.id) { mutableStateOf(active?.packId ?: "LANG-PYTHON") }
    var code by remember(active?.id) { mutableStateOf(active?.content ?: "") }
    val lineCount = remember(code) { code.count { it == '\n' } + 1 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(elevated = true, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = "No-Runtime Editor Mode", tone = BadgeTone.PLANNED)
                    Text("$lineCount lines · ${code.length} chars", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Draft and save code locally in SQLite. Execution is intentionally disabled until an isolated worker sandbox is verified.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("File name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = packId,
                    onValueChange = { packId = it },
                    label = { Text("Pack ID") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("Source Code") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                minLines = 10,
                maxLines = 20,
                modifier = Modifier.fillMaxWidth().testTag("scratchpad_editor")
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onSaveScratchpad(fileName, packId, code, active?.id) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("scratchpad_save")
                ) {
                    Icon(Icons.Outlined.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Save Locally")
                }
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Block, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Run (Disabled)")
                }
            }
        }
    }
}

@Composable
private fun TutorTab() {
    var langMode by remember { mutableStateOf("HINGLISH") }
    var answerMap by remember { mutableStateOf(mapOf<String, String>()) }
    var feedbackMap by remember { mutableStateOf(mapOf<String, String>()) }
    var showHintMap by remember { mutableStateOf(mapOf<String, Boolean>()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("EN" to "English", "HI" to "हिंदी", "HINGLISH" to "Hinglish").forEach { (code, label) ->
                    FilterChip(
                        selected = langMode == code,
                        onClick = { langMode = code },
                        label = { BilingualText(label, style = MaterialTheme.typography.labelLarge) }
                    )
                }
            }
        }

        items(JarvisCatalogSeed.tutorLessons, key = { it.id }) { lesson ->
            val explanation = when (langMode) {
                "HI" -> lesson.explanationHi
                "EN" -> lesson.explanationEn
                else -> lesson.explanationHinglish
            }
            val currentAnswer = answerMap[lesson.id] ?: ""
            val feedback = feedbackMap[lesson.id]
            val hintVisible = showHintMap[lesson.id] == true

            GlassCard(contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = "${lesson.language} · ${lesson.level}", tone = BadgeTone.INFO)
                    StatusPill(label = lesson.id, tone = BadgeTone.NEUTRAL, mono = true)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                BilingualText(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(contentPadding = 10.dp, shape = MaterialTheme.shapes.small) {
                    Text(
                        lesson.snippet,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Exercise: ${lesson.exercise}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = currentAnswer,
                    onValueChange = { answerMap = answerMap + (lesson.id to it) },
                    placeholder = { Text("Type your answer…") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val passed = currentAnswer.contains(lesson.expectedKeyword, ignoreCase = false)
                        feedbackMap = feedbackMap + (
                            lesson.id to if (passed) {
                                "Syntax check passed (static keyword check — not executed in runtime)."
                            } else {
                                "Missing expected pattern `${lesson.expectedKeyword}`. Check hint and retry."
                            }
                        )
                    }) {
                        Text("Check Answer")
                    }
                    TextButton(onClick = { showHintMap = showHintMap + (lesson.id to !hintVisible) }) {
                        Text(if (hintVisible) "Hide Hint" else "Hint")
                    }
                }
                if (hintVisible) {
                    Text(
                        "Hint: ${lesson.hint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (feedback != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(feedback, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ExperienceTab(
    state: JarvisUiState,
    onAddExperience: (String, String, String, String, Boolean) -> Unit,
    onDeleteExperience: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Evidence-backed local ledger (no automatic weight fine-tuning).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { showAdd = true }) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Record")
                }
            }
        }
        if (state.experiences.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.School,
                    title = "No coding experience entries yet",
                    message = "Log verified syntax lessons, fixes, or reproducible notes here."
                )
            }
        } else {
            items(state.experiences, key = { it.id }) { rec ->
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(label = rec.language, tone = BadgeTone.INFO)
                            StatusPill(
                                label = if (rec.verified) "Evidence Linked" else "Draft Note",
                                tone = if (rec.verified) BadgeTone.READY else BadgeTone.PLANNED,
                                icon = if (rec.verified) Icons.Outlined.CheckCircle else null
                            )
                        }
                        IconButton(onClick = { onDeleteExperience(rec.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete experience")
                        }
                    }
                    Text(rec.topic, style = MaterialTheme.typography.titleSmall)
                    Text(rec.outcome, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (rec.evidenceNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Evidence: ${rec.evidenceNote}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var language by remember { mutableStateOf("Python") }
        var topic by remember { mutableStateOf("") }
        var outcome by remember { mutableStateOf("") }
        var evidence by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Coding Experience") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Language") }, singleLine = true)
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") }, singleLine = true)
                    OutlinedTextField(value = outcome, onValueChange = { outcome = it }, label = { Text("Lesson / Outcome") })
                    OutlinedTextField(value = evidence, onValueChange = { evidence = it }, label = { Text("Evidence (file / command / note)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (topic.isNotBlank() && outcome.isNotBlank()) {
                        onAddExperience(language, topic, outcome, evidence, evidence.isNotBlank())
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}
