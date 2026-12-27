package com.example.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.data.model.AuditEvent
import com.example.data.model.ChatMessage
import com.example.data.model.CodeScratchpad
import com.example.data.model.Conversation
import com.example.data.model.ExperienceRecord
import com.example.data.model.JarvisAlert
import com.example.data.model.MemoryItem
import com.example.data.model.TaskRecord
import com.example.data.model.TaskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class JarvisDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE conversations (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                language_tag TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE messages (
                id TEXT PRIMARY KEY,
                conversation_id TEXT NOT NULL,
                is_user INTEGER NOT NULL,
                text TEXT NOT NULL,
                agent_badge TEXT NOT NULL,
                language_detected TEXT NOT NULL,
                source_note TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE tasks (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                agent_id TEXT NOT NULL,
                status TEXT NOT NULL,
                risk_level TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                checkpoint_note TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE alerts (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                category TEXT NOT NULL,
                priority TEXT NOT NULL,
                is_read INTEGER NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE memory_items (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                language_tag TEXT NOT NULL,
                source TEXT NOT NULL,
                retention TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE audit_events (
                id TEXT PRIMARY KEY,
                action_id TEXT NOT NULL,
                summary TEXT NOT NULL,
                risk_class TEXT NOT NULL,
                outcome TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE experience_records (
                id TEXT PRIMARY KEY,
                language TEXT NOT NULL,
                topic TEXT NOT NULL,
                outcome TEXT NOT NULL,
                evidence_note TEXT NOT NULL,
                verified INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE scratchpads (
                id TEXT PRIMARY KEY,
                file_name TEXT NOT NULL,
                pack_id TEXT NOT NULL,
                content TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        seedInitialRows(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Append-only migration discipline: preserve user records across future upgrades.
    }

    private fun seedInitialRows(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val convId = "conv-welcome"
        db.insert("conversations", null, ContentValues().apply {
            put("id", convId)
            put("title", "Local Workspace Setup")
            put("language_tag", "AUTO")
            put("updated_at", now)
        })
        db.insert("messages", null, ContentValues().apply {
            put("id", "msg-init-1")
            put("conversation_id", convId)
            put("is_user", 0)
            put(
                "text",
                "Namaste! Main JARVIS Prototype 2 (v0.2.0-prototype2, local-only) hoon.\n\nNo cloud AI model is installed yet, so open-ended chat is honestly unavailable. Real local commands available offline:\n• \"device status\" or \"battery kitni hai\"\n• \"time\" / \"date\" / \"voice status\" / \"version\"\n• \"24 * 12 + 8\" (A-02 safe math)\n• \"add task Audit POCO storage\" / \"tasks\"\n• \"remember Preferred script is Hinglish\" / \"recall\"\n• \"pack Python\" or \"list agents\""
            )
            put("agent_badge", "SUP-00 · Local Router")
            put("language_detected", "Hinglish / EN")
            put("source_note", "Deterministic offline router · 0 cloud calls")
            put("timestamp", now)
        })
        db.insert("alerts", null, ContentValues().apply {
            put("id", "alert-baseline")
            put("title", "Offline-Only Baseline Active")
            put("body", "Zero INTERNET permission is declared in the manifest. All memories, tasks, and logs remain strictly on this device.")
            put("category", "Privacy")
            put("priority", "Normal")
            put("is_read", 0)
            put("timestamp", now)
        })
        db.insert("alerts", null, ContentValues().apply {
            put("id", "alert-models")
            put("title", "0 Local AI Models Installed")
            put("body", "All 65 language packs remain L0 catalog-only and 0 inference models are verified. No silent cloud fallback is enabled.")
            put("category", "Models")
            put("priority", "Info")
            put("is_read", 0)
            put("timestamp", now - 60_000)
        })
        db.insert("tasks", null, ContentValues().apply {
            put("id", "TASK-001")
            put("title", "Complete physical device hardware audit")
            put("description", "Verify exact SoC, ABI, free RAM, storage, and HyperOS/Android build on target handset.")
            put("agent_id", "A-04")
            put("status", TaskStatus.QUEUED.name)
            put("risk_level", "Low")
            put("created_at", now)
            put("updated_at", now)
            put("checkpoint_note", "Open Phone & Device to inspect live values")
        })
        db.insert("tasks", null, ContentValues().apply {
            put("id", "TASK-002")
            put("title", "Review Python/Chaquopy pack approval")
            put("description", "Owner decision required before enabling any APK-packaged runtime or isolated worker.")
            put("agent_id", "A-07")
            put("status", TaskStatus.APPROVAL_NEEDED.name)
            put("risk_level", "High")
            put("created_at", now - 120_000)
            put("updated_at", now - 120_000)
            put("checkpoint_note", "Catalog entry L0 · runtimeInstalled=false")
        })
        db.insert("scratchpads", null, ContentValues().apply {
            put("id", "pad-py-1")
            put("file_name", "jarvis_probe.py")
            put("pack_id", "LANG-PYTHON")
            put(
                "content",
                "# No-runtime scratchpad (L0 catalog-only)\ndef probe_summary(device_name: str, ram_gb: int) -> str:\n    return f\"{device_name}: {ram_gb} GB physical RAM\"\n\nprint(probe_summary(\"Target Handset\", 4))\n"
            )
            put("updated_at", now)
        })
        db.insert("audit_events", null, ContentValues().apply {
            put("id", "AUD-INIT-1")
            put("action_id", "ACT-SYSTEM-INIT")
            put("summary", "Local SQLite store initialized with offline-only policy")
            put("risk_class", "Low")
            put("outcome", "SUCCESS")
            put("timestamp", now)
        })
    }

    suspend fun getConversations(): List<Conversation> = withContext(Dispatchers.IO) {
        val list = mutableListOf<Conversation>()
        val sql = """
            SELECT c.id, c.title, c.language_tag, c.updated_at,
                   (SELECT COUNT(*) FROM messages m WHERE m.conversation_id = c.id) AS msg_count
            FROM conversations c
            ORDER BY c.updated_at DESC
        """.trimIndent()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list += Conversation(
                    id = c.getString(0),
                    title = c.getString(1),
                    languageTag = c.getString(2),
                    updatedAt = c.getLong(3),
                    messageCount = c.getInt(4)
                )
            }
        }
        list
    }

    suspend fun createConversation(title: String, languageTag: String): Conversation =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val conv = Conversation("conv-${UUID.randomUUID().toString().take(8)}", title, languageTag, now, 0)
            writableDatabase.insert("conversations", null, ContentValues().apply {
                put("id", conv.id)
                put("title", conv.title)
                put("language_tag", conv.languageTag)
                put("updated_at", conv.updatedAt)
            })
            conv
        }

    suspend fun deleteConversation(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete("messages", "conversation_id = ?", arrayOf(id))
        writableDatabase.delete("conversations", "id = ?", arrayOf(id))
    }

    suspend fun getMessages(conversationId: String): List<ChatMessage> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ChatMessage>()
        readableDatabase.rawQuery(
            "SELECT id, conversation_id, is_user, text, agent_badge, language_detected, source_note, timestamp FROM messages WHERE conversation_id = ? ORDER BY timestamp ASC",
            arrayOf(conversationId)
        ).use { c ->
            while (c.moveToNext()) {
                list += ChatMessage(
                    id = c.getString(0),
                    conversationId = c.getString(1),
                    isUser = c.getInt(2) == 1,
                    text = c.getString(3),
                    agentBadge = c.getString(4),
                    languageDetected = c.getString(5),
                    sourceNote = c.getString(6),
                    timestamp = c.getLong(7)
                )
            }
        }
        list
    }

    suspend fun insertMessage(msg: ChatMessage) = withContext(Dispatchers.IO) {
        writableDatabase.insert("messages", null, ContentValues().apply {
            put("id", msg.id)
            put("conversation_id", msg.conversationId)
            put("is_user", if (msg.isUser) 1 else 0)
            put("text", msg.text)
            put("agent_badge", msg.agentBadge)
            put("language_detected", msg.languageDetected)
            put("source_note", msg.sourceNote)
            put("timestamp", msg.timestamp)
        })
        writableDatabase.update(
            "conversations",
            ContentValues().apply { put("updated_at", msg.timestamp) },
            "id = ?",
            arrayOf(msg.conversationId)
        )
    }

    suspend fun getTasks(): List<TaskRecord> = withContext(Dispatchers.IO) {
        val list = mutableListOf<TaskRecord>()
        readableDatabase.rawQuery(
            "SELECT id, title, description, agent_id, status, risk_level, created_at, updated_at, checkpoint_note FROM tasks ORDER BY updated_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val statusName = c.getString(4)
                val status = runCatching { TaskStatus.valueOf(statusName) }.getOrDefault(TaskStatus.QUEUED)
                list += TaskRecord(
                    id = c.getString(0),
                    title = c.getString(1),
                    description = c.getString(2),
                    agentId = c.getString(3),
                    status = status,
                    riskLevel = c.getString(5),
                    createdAt = c.getLong(6),
                    updatedAt = c.getLong(7),
                    checkpointNote = c.getString(8)
                )
            }
        }
        list
    }

    suspend fun upsertTask(task: TaskRecord) = withContext(Dispatchers.IO) {
        writableDatabase.insertWithOnConflict("tasks", null, ContentValues().apply {
            put("id", task.id)
            put("title", task.title)
            put("description", task.description)
            put("agent_id", task.agentId)
            put("status", task.status.name)
            put("risk_level", task.riskLevel)
            put("created_at", task.createdAt)
            put("updated_at", task.updatedAt)
            put("checkpoint_note", task.checkpointNote)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete("tasks", "id = ?", arrayOf(id))
    }

    suspend fun getAlerts(): List<JarvisAlert> = withContext(Dispatchers.IO) {
        val list = mutableListOf<JarvisAlert>()
        readableDatabase.rawQuery(
            "SELECT id, title, body, category, priority, is_read, timestamp FROM alerts ORDER BY timestamp DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list += JarvisAlert(
                    id = c.getString(0),
                    title = c.getString(1),
                    body = c.getString(2),
                    category = c.getString(3),
                    priority = c.getString(4),
                    isRead = c.getInt(5) == 1,
                    timestamp = c.getLong(6)
                )
            }
        }
        list
    }

    suspend fun addAlert(alert: JarvisAlert) = withContext(Dispatchers.IO) {
        writableDatabase.insertWithOnConflict("alerts", null, ContentValues().apply {
            put("id", alert.id)
            put("title", alert.title)
            put("body", alert.body)
            put("category", alert.category)
            put("priority", alert.priority)
            put("is_read", if (alert.isRead) 1 else 0)
            put("timestamp", alert.timestamp)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun markAlertRead(id: String, read: Boolean) = withContext(Dispatchers.IO) {
        writableDatabase.update(
            "alerts",
            ContentValues().apply { put("is_read", if (read) 1 else 0) },
            "id = ?",
            arrayOf(id)
        )
    }

    suspend fun getMemories(): List<MemoryItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<MemoryItem>()
        readableDatabase.rawQuery(
            "SELECT id, title, content, language_tag, source, retention, updated_at FROM memory_items ORDER BY updated_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list += MemoryItem(
                    id = c.getString(0),
                    title = c.getString(1),
                    content = c.getString(2),
                    languageTag = c.getString(3),
                    source = c.getString(4),
                    retention = c.getString(5),
                    updatedAt = c.getLong(6)
                )
            }
        }
        list
    }

    suspend fun upsertMemory(item: MemoryItem) = withContext(Dispatchers.IO) {
        writableDatabase.insertWithOnConflict("memory_items", null, ContentValues().apply {
            put("id", item.id)
            put("title", item.title)
            put("content", item.content)
            put("language_tag", item.languageTag)
            put("source", item.source)
            put("retention", item.retention)
            put("updated_at", item.updatedAt)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun deleteMemory(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete("memory_items", "id = ?", arrayOf(id))
    }

    suspend fun getAuditEvents(): List<AuditEvent> = withContext(Dispatchers.IO) {
        val list = mutableListOf<AuditEvent>()
        readableDatabase.rawQuery(
            "SELECT id, action_id, summary, risk_class, outcome, timestamp FROM audit_events ORDER BY timestamp DESC LIMIT 200",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list += AuditEvent(
                    id = c.getString(0),
                    actionId = c.getString(1),
                    summary = c.getString(2),
                    riskClass = c.getString(3),
                    outcome = c.getString(4),
                    timestamp = c.getLong(5)
                )
            }
        }
        list
    }

    suspend fun appendAudit(actionId: String, summary: String, riskClass: String, outcome: String) =
        withContext(Dispatchers.IO) {
            writableDatabase.insert("audit_events", null, ContentValues().apply {
                put("id", "AUD-${UUID.randomUUID().toString().take(8).uppercase()}")
                put("action_id", actionId)
                put("summary", summary)
                put("risk_class", riskClass)
                put("outcome", outcome)
                put("timestamp", System.currentTimeMillis())
            })
        }

    suspend fun getExperiences(): List<ExperienceRecord> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ExperienceRecord>()
        readableDatabase.rawQuery(
            "SELECT id, language, topic, outcome, evidence_note, verified, created_at FROM experience_records ORDER BY created_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list += ExperienceRecord(
                    id = c.getString(0),
                    language = c.getString(1),
                    topic = c.getString(2),
                    outcome = c.getString(3),
                    evidenceNote = c.getString(4),
                    verified = c.getInt(5) == 1,
                    createdAt = c.getLong(6)
                )
            }
        }
        list
    }

    suspend fun addExperience(record: ExperienceRecord) = withContext(Dispatchers.IO) {
        writableDatabase.insertWithOnConflict("experience_records", null, ContentValues().apply {
            put("id", record.id)
            put("language", record.language)
            put("topic", record.topic)
            put("outcome", record.outcome)
            put("evidence_note", record.evidenceNote)
            put("verified", if (record.verified) 1 else 0)
            put("created_at", record.createdAt)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun deleteExperience(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete("experience_records", "id = ?", arrayOf(id))
    }

    suspend fun getScratchpads(): List<CodeScratchpad> = withContext(Dispatchers.IO) {
        val list = mutableListOf<CodeScratchpad>()
        readableDatabase.rawQuery(
            "SELECT id, file_name, pack_id, content, updated_at FROM scratchpads ORDER BY updated_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list += CodeScratchpad(
                    id = c.getString(0),
                    fileName = c.getString(1),
                    packId = c.getString(2),
                    content = c.getString(3),
                    updatedAt = c.getLong(4)
                )
            }
        }
        list
    }

    suspend fun saveScratchpad(pad: CodeScratchpad) = withContext(Dispatchers.IO) {
        writableDatabase.insertWithOnConflict("scratchpads", null, ContentValues().apply {
            put("id", pad.id)
            put("file_name", pad.fileName)
            put("pack_id", pad.packId)
            put("content", pad.content)
            put("updated_at", pad.updatedAt)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun exportNonVaultJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("project", "MARK 37 JARVIS")
            put("schemaVersion", 2)
            put("exportedAt", System.currentTimeMillis())
            put("note", "Private Vault encrypted notes are intentionally excluded from plain export.")
            put("tasks", JSONArray().apply {
                getTasks().forEach {
                    put(JSONObject().apply {
                        put("id", it.id); put("title", it.title); put("agentId", it.agentId)
                        put("status", it.status.name); put("riskLevel", it.riskLevel)
                    })
                }
            })
            put("memories", JSONArray().apply {
                getMemories().forEach {
                    put(JSONObject().apply {
                        put("id", it.id); put("title", it.title); put("content", it.content)
                        put("language", it.languageTag); put("source", it.source)
                    })
                }
            })
            put("auditEvents", JSONArray().apply {
                getAuditEvents().forEach {
                    put(JSONObject().apply {
                        put("id", it.id); put("actionId", it.actionId); put("summary", it.summary)
                        put("risk", it.riskClass); put("outcome", it.outcome); put("ts", it.timestamp)
                    })
                }
            })
            put("experiences", JSONArray().apply {
                getExperiences().forEach {
                    put(JSONObject().apply {
                        put("id", it.id); put("language", it.language); put("topic", it.topic)
                        put("outcome", it.outcome); put("verified", it.verified)
                    })
                }
            })
            put("scratchpads", JSONArray().apply {
                getScratchpads().forEach {
                    put(JSONObject().apply {
                        put("id", it.id); put("fileName", it.fileName); put("packId", it.packId)
                        put("content", it.content); put("updatedAt", it.updatedAt)
                    })
                }
            })
        }
        root.toString(2)
    }

    suspend fun restoreNonVaultJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            val tasksArray = root.optJSONArray("tasks") ?: JSONArray()
            val memoriesArray = root.optJSONArray("memories") ?: JSONArray()
            val scratchpadsArray = root.optJSONArray("scratchpads") ?: JSONArray()
            val now = System.currentTimeMillis()
            var restoredCount = 0

            val db = writableDatabase
            db.beginTransaction()
            try {
                for (i in 0 until tasksArray.length()) {
                    val obj = tasksArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val statusStr = obj.optString("status", TaskStatus.QUEUED.name)
                    val status = runCatching { TaskStatus.valueOf(statusStr) }.getOrDefault(TaskStatus.QUEUED)
                    db.insertWithOnConflict("tasks", null, ContentValues().apply {
                        put("id", id)
                        put("title", obj.optString("title", "Restored Task"))
                        put("description", obj.optString("description", "Restored from portable JARVIS_CARD snapshot"))
                        put("agent_id", obj.optString("agentId", "A-13"))
                        put("status", status.name)
                        put("risk_level", obj.optString("riskLevel", "Low"))
                        put("created_at", obj.optLong("createdAt", now))
                        put("updated_at", now)
                        put("checkpoint_note", "Restored from portable archive")
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                    restoredCount += 1
                }
                for (i in 0 until memoriesArray.length()) {
                    val obj = memoriesArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    db.insertWithOnConflict("memory_items", null, ContentValues().apply {
                        put("id", id)
                        put("title", obj.optString("title", "Restored Memory"))
                        put("content", obj.optString("content", ""))
                        put("language_tag", obj.optString("language", "AUTO"))
                        put("source", obj.optString("source", "Portable Card Restore"))
                        put("retention", "Until Deleted")
                        put("updated_at", now)
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                    restoredCount += 1
                }
                for (i in 0 until scratchpadsArray.length()) {
                    val obj = scratchpadsArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    db.insertWithOnConflict("scratchpads", null, ContentValues().apply {
                        put("id", id)
                        put("file_name", obj.optString("fileName", "scratch.txt"))
                        put("pack_id", obj.optString("packId", "UNKNOWN"))
                        put("content", obj.optString("content", ""))
                        put("updated_at", obj.optLong("updatedAt", now))
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                    restoredCount += 1
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            restoredCount
        }
    }

    suspend fun clearAllUserData() = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            listOf("conversations", "messages", "tasks", "alerts", "memory_items", "audit_events", "experience_records", "scratchpads")
                .forEach { db.delete(it, null, null) }
            seedInitialRows(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    suspend fun checkHealth(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        runCatching {
            readableDatabase.rawQuery("PRAGMA integrity_check", null).use { c ->
                if (c.moveToFirst()) {
                    val result = c.getString(0)
                    (result.equals("ok", ignoreCase = true)) to "SQLite integrity_check: $result"
                } else {
                    false to "Empty integrity check response"
                }
            }
        }.getOrElse { false to "Database error: ${it.message}" }
    }

    companion object {
        private const val DB_NAME = "jarvis_local.db"
        private const val DB_VERSION = 1
    }
}
