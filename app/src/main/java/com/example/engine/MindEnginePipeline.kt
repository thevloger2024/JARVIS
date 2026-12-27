package com.example.engine

import com.example.core.bridge.BrainExecutionStatus
import com.example.core.bridge.BrainRequest
import com.example.core.bridge.BrainResponse
import com.example.core.bridge.JarvisBrainBridge
import com.example.core.bridge.KotlinOfflineBrainBridge
import com.example.data.model.AgentRecord
import com.example.data.model.ChatMessage
import com.example.data.model.DeviceAudit
import com.example.data.model.LanguagePack
import com.example.data.model.MemoryItem
import com.example.data.model.PowerMode
import com.example.data.model.TaskRecord
import java.util.UUID

data class MindPipelineOutcome(
    val brainResponse: BrainResponse,
    val engineResult: EngineGenerationResult? = null,
    val usedLocalLlm: Boolean = false
)

/**
 * Unified JARVIS Mind + Engine pipeline.
 * - First checks offline policy & deterministic safety via [JarvisBrainBridge].
 * - When an approved local inference engine driver + model are loaded in [EngineCoordinator],
 *   formats conversation context with [ChatTemplateFormatter], streams tokens through
 *   [EngineCoordinator.generateChat], and parses untrusted `<tool_call>` JSON proposals.
 * - When no LLM is loaded (`MODEL_UNAVAILABLE` — current baseline), transparently uses the
 *   deterministic offline router with zero fake neural responses and zero cloud fallback.
 */
class MindEnginePipeline(
    val coordinator: EngineCoordinator = EngineCoordinator(),
    val bridge: JarvisBrainBridge = KotlinOfflineBrainBridge()
) {
    suspend fun processTurn(
        userText: String,
        history: List<ChatMessage>,
        localeHint: String?,
        audit: DeviceAudit?,
        powerMode: PowerMode,
        agents: List<AgentRecord>,
        packs: List<LanguagePack>,
        memories: List<MemoryItem>,
        tasks: List<TaskRecord>,
        voiceSummary: String,
        maxPromptTokens: Int = 1024
    ): MindPipelineOutcome {
        val bridgeResponse = bridge.process(
            request = BrainRequest(text = userText, localeHint = localeHint),
            audit = audit,
            powerMode = powerMode,
            agents = agents,
            packs = packs,
            memories = memories,
            tasks = tasks,
            voiceSummary = voiceSummary
        )

        // Never bypass policy rejections or input validation failures.
        if (bridgeResponse.status == BrainExecutionStatus.POLICY_BLOCKED ||
            bridgeResponse.status == BrainExecutionStatus.INPUT_REJECTED
        ) {
            return MindPipelineOutcome(brainResponse = bridgeResponse, usedLocalLlm = false)
        }

        // Only invoke local neural inference if an approved model is actively loaded & ready.
        if (!coordinator.isModelReady()) {
            return MindPipelineOutcome(
                brainResponse = bridgeResponse.copy(
                    sourceNote = "${bridgeResponse.sourceNote} · Engine ${coordinator.snapshot.value.lifecycle.label}"
                ),
                usedLocalLlm = false
            )
        }

        // Build bounded chat history preserving Hindi/English/Hinglish Unicode cleanly.
        val systemPrompt = MindChatMessage(
            role = "system",
            content = "You are MARK 37 JARVIS, a strictly offline personal AI assistant. " +
                "Reply concisely in the owner's language (English, Hindi, or Hinglish). " +
                "Never claim cloud access. Voice state: $voiceSummary"
        )
        val turnMessages = buildList {
            add(systemPrompt)
            for (msg in history.takeLast(8)) {
                add(MindChatMessage(role = if (msg.isUser) "user" else "assistant", content = msg.text))
            }
            add(MindChatMessage(role = "user", content = bridgeResponse.normalizedText))
        }

        val gen = coordinator.generateChat(
            invocationId = "mind-${UUID.randomUUID().toString().take(8)}",
            messages = turnMessages,
            audit = audit,
            powerMode = powerMode,
            maxPromptTokens = maxPromptTokens
        )

        if (gen.error != null || gen.parsed.cleanText.isBlank()) {
            val warnMsg = gen.error?.let { "Engine fallback (${it.code.name}): ${it.message}" }
                ?: "Engine returned empty text; fell back to deterministic router."
            return MindPipelineOutcome(
                brainResponse = bridgeResponse.copy(
                    warnings = bridgeResponse.warnings + warnMsg,
                    sourceNote = "${bridgeResponse.sourceNote} · Fallback (${gen.error?.code?.name ?: "EMPTY"})"
                ),
                engineResult = gen,
                usedLocalLlm = false
            )
        }

        val toolNote = if (gen.parsed.toolCalls.isNotEmpty()) {
            " · ${gen.parsed.toolCalls.size} untrusted tool proposal(s) awaiting Policy Gate"
        } else {
            ""
        }
        return MindPipelineOutcome(
            brainResponse = bridgeResponse.copy(
                replyText = gen.parsed.cleanText,
                agentBadge = "Local Engine · ${gen.actualBackend.name}",
                sourceNote = "${coordinator.snapshot.value.runtimeName} (${coordinator.currentTemplateId()}) · ${gen.latencyMs} ms$toolNote",
                status = BrainExecutionStatus.OK
            ),
            engineResult = gen,
            usedLocalLlm = true
        )
    }
}
