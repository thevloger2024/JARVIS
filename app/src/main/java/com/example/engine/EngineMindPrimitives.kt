package com.example.engine

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.util.Locale

/**
 * Kotlin implementations of the Phase 1 Mind & Engine core primitives aligned 1-to-1 with:
 * - `brain/jarvis_brain/engine/utf8_stream.py`
 * - `brain/jarvis_brain/engine/templates.py`
 * - `brain/jarvis_brain/engine/tool_parser.py`
 *
 * Strictly offline-only. Model text is always untrusted data and never execution authority.
 */

class Utf8StreamDecoder(private val replaceErrors: Boolean = false) {
    private var pending = ByteArray(0)

    fun feed(chunk: ByteArray): String {
        if (chunk.isEmpty()) return ""
        val combined = if (pending.isEmpty()) chunk else pending + chunk
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(if (replaceErrors) CodingErrorAction.REPLACE else CodingErrorAction.REPORT)
            .onUnmappableCharacter(if (replaceErrors) CodingErrorAction.REPLACE else CodingErrorAction.REPORT)

        var cut = combined.size
        while (cut > 0) {
            // Only attempt trimming up to 3 trailing bytes of a split UTF-8 codepoint
            if (combined.size - cut > 3) break
            try {
                val decoded = decoder.decode(ByteBuffer.wrap(combined, 0, cut)).toString()
                pending = combined.copyOfRange(cut, combined.size)
                return decoded
            } catch (_: CharacterCodingException) {
                decoder.reset()
                cut--
            }
        }
        // If we still couldn't decode after checking trailing incomplete bytes:
        if (replaceErrors) {
            pending = ByteArray(0)
            return decoder.decode(ByteBuffer.wrap(combined)).toString()
        }
        if (combined.size <= 3 && isValidIncompleteUtf8Prefix(combined)) {
            pending = combined
            return ""
        }
        throw CharacterCodingException()
    }

    fun flush(): String {
        if (pending.isEmpty()) return ""
        val toFlush = pending
        pending = ByteArray(0)
        if (replaceErrors) {
            return String(toFlush, Charsets.UTF_8)
        }
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        return decoder.decode(ByteBuffer.wrap(toFlush)).toString()
    }

    fun reset() {
        pending = ByteArray(0)
    }

    private fun isValidIncompleteUtf8Prefix(bytes: ByteArray): Boolean {
        if (bytes.isEmpty()) return false
        val lead = bytes[0].toInt() and 0xFF
        val expectedLen = when {
            lead in 0xC2..0xDF -> 2
            lead in 0xE0..0xEF -> 3
            lead in 0xF0..0xF4 -> 4
            else -> return false
        }
        if (bytes.size >= expectedLen) return false
        for (i in 1 until bytes.size) {
            val b = bytes[i].toInt() and 0xFF
            if (b and 0xC0 != 0x80) return false
        }
        return true
    }
}

data class MindChatMessage(
    val role: String,
    val content: String
) {
    fun validate() {
        require(role in VALID_ROLES) { "Unsupported chat role: '$role'" }
        require(!content.contains('\u0000')) { "ChatMessage content must not contain NUL bytes" }
    }

    companion object {
        val VALID_ROLES = setOf("system", "user", "assistant")
    }
}

data class FormattedPrompt(
    val templateId: String,
    val prompt: String,
    val estimatedTokens: Int,
    val droppedMessages: Int,
    val stopSequences: List<String>
)

class ChatTemplateFormatter(templateId: String = "chatml") {
    val templateId: String = templateId.trim().lowercase(Locale.ROOT).also {
        require(it in SUPPORTED_TEMPLATES) {
            "Unsupported chat template '$templateId'. Supported: ${SUPPORTED_TEMPLATES.sorted()}"
        }
    }

    fun stopSequences(): List<String> = when (templateId) {
        "chatml", "qwen2-chat" -> listOf("<|im_end|>", "<|endoftext|>")
        "llama3-chat" -> listOf("<|eot_id|>", "<|end_of_text|>")
        "gemma-chat" -> listOf("<end_of_turn>", "<eos>")
        else -> listOf("\nUser:")
    }

    private fun renderMessage(msg: MindChatMessage): String = when (templateId) {
        "chatml", "qwen2-chat" -> "<|im_start|>${msg.role}\n${msg.content}<|im_end|>\n"
        "llama3-chat" -> "<|start_header_id|>${msg.role}<|end_header_id|>\n\n${msg.content}<|eot_id|>"
        "gemma-chat" -> {
            val role = if (msg.role == "assistant") "model" else "user"
            val prefix = if (msg.role == "system") "[System]\n" else ""
            "<start_of_turn>$role\n$prefix${msg.content}<end_of_turn>\n"
        }
        else -> "${msg.role.replaceFirstChar { it.uppercaseChar() }}: ${msg.content}\n"
    }

    private fun generationPrefix(): String = when (templateId) {
        "chatml", "qwen2-chat" -> "<|im_start|>assistant\n"
        "llama3-chat" -> "<|start_header_id|>assistant<|end_header_id|>\n\n"
        "gemma-chat" -> "<start_of_turn>model\n"
        else -> "Assistant: "
    }

    fun format(messages: List<MindChatMessage>, maxPromptTokens: Int = 1024): FormattedPrompt {
        require(messages.isNotEmpty()) { "messages must not be empty" }
        require(maxPromptTokens >= 16) { "maxPromptTokens must be >= 16" }
        messages.forEach { it.validate() }

        val systemMsgs = messages.filter { it.role == "system" }
        val dialogMsgs = messages.filter { it.role != "system" }
        require(dialogMsgs.isNotEmpty()) { "messages must contain at least one user or assistant message" }

        val suffix = generationPrefix()
        var used = estimateTokenCount(suffix)

        val latest = dialogMsgs.last()
        val latestCost = estimateTokenCount(renderMessage(latest))
        require(used + latestCost <= maxPromptTokens) { "latest dialog message exceeds maxPromptTokens ($maxPromptTokens)" }

        val keptSystem = mutableListOf<MindChatMessage>()
        var dropped = 0
        for (sm in systemMsgs) {
            val cost = estimateTokenCount(renderMessage(sm))
            if (used + cost + latestCost <= maxPromptTokens) {
                keptSystem.add(sm)
                used += cost
            } else {
                dropped++
            }
        }

        val keptDialogRev = mutableListOf(latest)
        used += latestCost
        for (dm in dialogMsgs.dropLast(1).asReversed()) {
            val cost = estimateTokenCount(renderMessage(dm))
            if (used + cost <= maxPromptTokens) {
                keptDialogRev.add(dm)
                used += cost
            } else {
                dropped++
            }
        }

        val ordered = keptSystem + keptDialogRev.asReversed()
        val prompt = buildString {
            for (m in ordered) append(renderMessage(m))
            append(suffix)
        }
        return FormattedPrompt(
            templateId = templateId,
            prompt = prompt,
            estimatedTokens = estimateTokenCount(prompt),
            droppedMessages = dropped,
            stopSequences = stopSequences()
        )
    }

    companion object {
        val SUPPORTED_TEMPLATES: Set<String> = setOf("chatml", "qwen2-chat", "llama3-chat", "gemma-chat", "plain")

        fun estimateTokenCount(text: String): Int {
            if (text.isEmpty()) return 0
            val utf8Len = text.toByteArray(Charsets.UTF_8).size
            val words = text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
            return maxOf(1, words, (utf8Len + 2) / 3)
        }
    }
}

data class ParsedToolCall(
    val toolId: String,
    val arguments: Map<String, JsonElement>
)

data class ParsedModelOutput(
    val cleanText: String,
    val toolCalls: List<ParsedToolCall>,
    val rejectedBlocks: Int = 0
)

object ModelToolCallParser {
    private val TOOL_CALL_RE = Regex("<tool_call>\\s*(\\{.*?\\})\\s*</tool_call>", setOf(RegexOption.DOT_MATCHES_ALL))
    private val TOOL_ID_RE = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
    private const val MAX_TOOL_JSON_BYTES = 8192
    private const val MAX_TOOL_CALLS = 4
    private val parserJson = Json { ignoreUnknownKeys = false }

    fun parse(rawText: String): ParsedModelOutput {
        val proposals = mutableListOf<ParsedToolCall>()
        var rejected = 0

        for (match in TOOL_CALL_RE.findAll(rawText)) {
            val blob = match.groupValues[1]
            if (proposals.size >= MAX_TOOL_CALLS || blob.toByteArray(Charsets.UTF_8).size > MAX_TOOL_JSON_BYTES) {
                rejected++
                continue
            }
            val parsed = runCatching { parserJson.parseToJsonElement(blob) }.getOrNull()
            if (parsed !is JsonObject) {
                rejected++
                continue
            }
            val toolId = (parsed["tool_id"] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
            val argsElem = parsed["arguments"]
            val argsObj = when (argsElem) {
                null -> JsonObject(emptyMap())
                is JsonObject -> argsElem
                else -> {
                    rejected++
                    continue
                }
            }
            if (toolId == null || !TOOL_ID_RE.matches(toolId)) {
                rejected++
                continue
            }
            proposals.add(ParsedToolCall(toolId = toolId, arguments = argsObj.toMap()))
        }

        val clean = TOOL_CALL_RE.replace(rawText, "").trim()
        return ParsedModelOutput(
            cleanText = clean,
            toolCalls = proposals.toList(),
            rejectedBlocks = rejected
        )
    }
}
