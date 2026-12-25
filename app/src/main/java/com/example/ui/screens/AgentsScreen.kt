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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AgentRecord
import com.example.data.model.AgentStatus
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentsScreen(
    agents: List<AgentRecord>,
    onSelfTest: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    var selectedAgent by remember { mutableStateOf<AgentRecord?>(null) }

    val filtered = remember(agents, query, filter) {
        agents.filter { a ->
            val matchFilter = when (filter) {
                "READY" -> a.status == AgentStatus.LOCAL_READY
                "PLANNED" -> a.status == AgentStatus.PLANNED
                "RESTRICTED" -> a.status == AgentStatus.RESTRICTED
                "SUP" -> a.isSupervisory
                else -> true
            }
            val q = query.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                a.id.lowercase().contains(q) ||
                a.role.lowercase().contains(q) ||
                a.personalName.lowercase().contains(q) ||
                a.responsibility.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Agents",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "22 specialist roles + 3 supervisory contracts (Mobius named; A-02–A-22 unassigned)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text("Search agent ID, role, or Mobius…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("agents_search_input"),
                shape = MaterialTheme.shapes.medium
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All (${agents.size})",
                    "READY" to "Local Ready (${agents.count { it.status == AgentStatus.LOCAL_READY }})",
                    "PLANNED" to "Planned",
                    "RESTRICTED" to "Restricted",
                    "SUP" to "Supervisory"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { agent ->
            val (tone, icon) = when (agent.status) {
                AgentStatus.LOCAL_READY -> BadgeTone.READY to Icons.Outlined.CheckCircle
                AgentStatus.PLANNED -> BadgeTone.PLANNED to Icons.Outlined.Schedule
                AgentStatus.RESTRICTED -> BadgeTone.BLOCKED to Icons.Outlined.Shield
            }
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("agent_card_${agent.id}"),
                onClick = { selectedAgent = agent },
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = agent.id, tone = BadgeTone.INFO, mono = true)
                        if (agent.personalName != "Unassigned") {
                            StatusPill(label = agent.personalName, tone = BadgeTone.NEUTRAL)
                        }
                    }
                    StatusPill(label = agent.status.label, tone = tone, icon = icon)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = agent.role,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = agent.responsibility,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    selectedAgent?.let { agent ->
        ModalBottomSheet(onDismissRequest = { selectedAgent = null }) {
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
                    StatusPill(label = agent.id, tone = BadgeTone.INFO, mono = true)
                    StatusPill(
                        label = agent.status.label,
                        tone = when (agent.status) {
                            AgentStatus.LOCAL_READY -> BadgeTone.READY
                            AgentStatus.PLANNED -> BadgeTone.PLANNED
                            AgentStatus.RESTRICTED -> BadgeTone.BLOCKED
                        }
                    )
                }
                Text(
                    text = agent.role,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = agent.responsibility,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GlassCard(contentPadding = 12.dp) {
                    KeyValueRow("Personal Name", agent.personalName)
                    KeyValueRow("Allowed Tools", agent.allowedTools.joinToString(", "))
                    KeyValueRow("Permissions", agent.permissions.joinToString(", "))
                    KeyValueRow("Model Slot", agent.modelAssignment)
                }
                Button(
                    onClick = {
                        onSelfTest(agent.id)
                        selectedAgent = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("agent_selftest_button")
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Run Contract Self-Test (ACT-AGENT-001)")
                }
            }
        }
    }
}
