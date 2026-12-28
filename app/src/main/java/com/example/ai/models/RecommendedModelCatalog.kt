package com.example.ai.models

/**
 * Curated, license-verified offline LLM candidates for the local JARVIS Mind Engine.
 * Zero model weights are bundled in Git or downloaded silently by the app.
 */
data class RecommendedModelEntry(
    val modelId: String,
    val displayName: String,
    val format: String,
    val quantization: String,
    val estimatedSizeMb: Long,
    val estimatedRamMb: Long,
    val contextTokens: Int,
    val chatTemplateId: String,
    val license: String,
    val languages: String,
    val statusNote: String,
    val pocoM6Safe: Boolean
)

object RecommendedModelCatalog {
    val entries: List<RecommendedModelEntry> = listOf(
        RecommendedModelEntry(
            modelId = "MODEL-CAND-006",
            displayName = "Qwen3-0.6B (GGUF Q4_0)",
            format = "gguf",
            quantization = "Q4_0",
            estimatedSizeMb = 429L,
            estimatedRamMb = 950L,
            contextTokens = 2048,
            chatTemplateId = "qwen2-chat",
            license = "Apache-2.0",
            languages = "English · Hindi · Hinglish (multilingual)",
            statusNote = "Recommended first local Mind candidate (ggml-org GGUF). Import from SD card / local storage with SHA-256 manifest.",
            pocoM6Safe = true
        ),
        RecommendedModelEntry(
            modelId = "MODEL-CAND-006-Q8",
            displayName = "Qwen3-0.6B (GGUF Q8_0)",
            format = "gguf",
            quantization = "Q8_0",
            estimatedSizeMb = 805L,
            estimatedRamMb = 1450L,
            contextTokens = 2048,
            chatTemplateId = "qwen2-chat",
            license = "Apache-2.0",
            languages = "English · Hindi · Hinglish",
            statusNote = "Higher precision variant; tight on 4 GB RAM target (POCO M6 5G) when running alongside Mithi v1 Edge.",
            pocoM6Safe = false
        ),
        RecommendedModelEntry(
            modelId = "JARVIS-CUSTOM-COLAB",
            displayName = "Owner-Trained JARVIS Persona GGUF",
            format = "gguf",
            quantization = "Q4_0",
            estimatedSizeMb = 430L,
            estimatedRamMb = 950L,
            contextTokens = 2048,
            chatTemplateId = "chatml",
            license = "Owner-controlled (trained in Colab/Kaggle)",
            languages = "Hindi · English · Hinglish + <tool_call>",
            statusNote = "Produced by training/llm/jarvis_persona_sft_colab.ipynb + export_manifest.py. Import via SHA-256 verified manifest.",
            pocoM6Safe = true
        )
    )

    fun compatibleWithRam(availRamMb: Long): List<RecommendedModelEntry> =
        entries.filter { availRamMb >= it.estimatedRamMb }
}
