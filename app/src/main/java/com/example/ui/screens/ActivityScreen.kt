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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.example.data.model.TaskRecord
import com.example.data.model.TaskStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
    state: JarvisUiState,
    onAddTask: (String, String, String, String) -> Unit,
    onUpdateTaskStatus: (TaskRecord, TaskStatus, String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onMarkAlertRead: (String, Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    val unread = state.alerts.count { !it.isRead }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_task_fab")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add local task")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(text = "Activity", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Tasks, local alerts, and append-only audit trail",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tasks (${state.tasks.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Alerts ($unread)") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Audit (${state.auditEvents.size})") }
                )
            }

            when (selectedTab) {
                0 -> TasksTab(
                    tasks = state.tasks,
                    onUpdateStatus = onUpdateTaskStatus,
                    onDelete = onDeleteTask
                )
                1 -> AlertsTab(
                    state = state,
                    onMarkRead = onMarkAlertRead,
                    onOpenSettings = onOpenNotificationSettings
                )
                2 -> AuditTab(state = state)
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var agentId by remember { mutableStateOf("A-13") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Local Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("new_task_title")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Details (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A-04", "A-07", "A-13", "A-14").forEach { id ->
                            FilterChip(
                                selected = agentId == id,
                                onClick = { agentId = id },
                                label = { Text(id) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddTask(title, description, agentId, "Low")
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_task")
                ) { Text("Save Task") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TasksTab(
    tasks: List<TaskRecord>,
    onUpdateStatus: (TaskRecord, TaskStatus, String) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (tasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.TaskAlt,
                    title = "No tasks queued",
                    message = "Tap + to create a local task or type \"add task …\" in Assistant."
                )
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                val tone = when (task.status) {
                    TaskStatus.COMPLETED -> BadgeTone.READY
                    TaskStatus.RUNNING -> BadgeTone.INFO
                    TaskStatus.APPROVAL_NEEDED -> BadgeTone.PLANNED
                    TaskStatus.FAILED, TaskStatus.BLOCKED -> BadgeTone.BLOCKED
                    else -> BadgeTone.NEUTRAL
                }
                GlassCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = "${task.id} · ${task.agentId}", tone = BadgeTone.INFO, mono = true)
                        StatusPill(label = task.status.label, tone = tone)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(task.title, style = MaterialTheme.typography.titleSmall)
                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Risk: ${task.riskLevel} · ${task.checkpointNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (task.status) {
                            TaskStatus.APPROVAL_NEEDED -> {
                                Button(
                                    onClick = { onUpdateStatus(task, TaskStatus.QUEUED, "ACT-TASK-002") }
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStatus(task, TaskStatus.BLOCKED, "ACT-TASK-002") }
                                ) {
                                    Icon(Icons.Outlined.Close, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Reject")
                                }
                            }
                            TaskStatus.QUEUED, TaskStatus.PAUSED -> {
                                OutlinedButton(onClick = { onUpdateStatus(task, TaskStatus.RUNNING, "ACT-TASK-001") }) {
                                    Icon(Icons.Outlined.PlayArrow, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Start")
                                }
                                OutlinedButton(onClick = { onUpdateStatus(task, TaskStatus.COMPLETED, "ACT-TASK-001") }) {
                                    Text("Done")
                                }
                            }
                            TaskStatus.RUNNING -> {
                                OutlinedButton(onClick = { onUpdateStatus(task, TaskStatus.PAUSED, "ACT-TASK-001") }) {
                                    Icon(Icons.Outlined.Pause, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Pause")
                                }
                                Button(onClick = { onUpdateStatus(task, TaskStatus.COMPLETED, "ACT-TASK-001") }) {
                                    Text("Complete")
                                }
                            }
                            else -> {
                                OutlinedButton(onClick = { onUpdateStatus(task, TaskStatus.QUEUED, "ACT-TASK-001") }) {
                                    Text("Requeue")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(task.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task")
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(64.dp)) }
    }
}

@Composable
private fun AlertsTab(
    state: JarvisUiState,
    onMarkRead: (String, Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    val listenerPerm = state.permissions.find { it.key == "notif_listener" }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(elevated = true, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Incoming Notification Listener", style = MaterialTheme.typography.titleSmall)
                    StatusPill(
                        label = if (listenerPerm?.isGranted == true) "Granted" else "Not Enabled",
                        tone = if (listenerPerm?.isGranted == true) BadgeTone.READY else BadgeTone.PLANNED
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Android requires explicit special access in Settings before any app can read incoming notifications. Not required for local JARVIS alerts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Open OS Notification Access")
                }
            }
        }
        if (state.alerts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "No alerts",
                    message = "Local JARVIS alerts appear here."
                )
            }
        } else {
            items(state.alerts, key = { it.id }) { alert ->
                GlassCard(
                    contentPadding = 14.dp,
                    onClick = { onMarkRead(alert.id, !alert.isRead) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = alert.category, tone = BadgeTone.INFO)
                        StatusPill(
                            label = if (alert.isRead) "Read" else "Unread",
                            tone = if (alert.isRead) BadgeTone.NEUTRAL else BadgeTone.READY
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(alert.title, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        alert.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AuditTab(state: JarvisUiState) {
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm:ss", Locale.getDefault()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (state.auditEvents.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.History,
                    title = "No audit events",
                    message = "Actions recorded by JARVIS appear here."
                )
            }
        } else {
            items(state.auditEvents, key = { it.id }) { ev ->
                GlassCard(contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = ev.actionId, tone = BadgeTone.INFO, mono = true)
                        StatusPill(
                            label = ev.outcome,
                            tone = when {
                                ev.outcome.startsWith("PASS") || ev.outcome == "SUCCESS" || ev.outcome == "VERIFIED" -> BadgeTone.READY
                                ev.outcome == "FAILED" -> BadgeTone.BLOCKED
                                else -> BadgeTone.NEUTRAL
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(ev.summary, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${ev.id} · Risk: ${ev.riskClass} · ${fmt.format(Date(ev.timestamp))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
