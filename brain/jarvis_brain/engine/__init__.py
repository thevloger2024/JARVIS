"""JARVIS Phase 1 Local AI Engine & Host Bridge Contract (Gate G4).

Author: Gemini
Scope: Runtime-neutral bridge DTOs, UTF-8 incremental stream decoder,
chat template formatter, untrusted tool-call parser, thread-safe local engine
bridge, high-level LocalAIEngine facade, and jarvis_brain.models.Engine adapter.
Offline-only; no model weights and no network code.
"""

from .bridge import (
    EngineBridgeError,
    LocalEngineBridge,
    LocalModelEngineAdapter,
    NativeHostDriver,
    UnavailableHostDriver,
)
from .dto import (
    BRIDGE_PROTOCOL_VERSION,
    EngineBackend,
    EngineErrorCode,
    EngineErrorEnvelope,
    EngineGenerateEnvelope,
    EngineGenerateResult,
    EngineHealthSnapshot,
    EngineLoadEnvelope,
    EngineLoadResponse,
    EngineTelemetry,
    EngineTokenChunk,
)
from .runtime import EngineChatResult, LocalAIEngine
from .templates import (
    SUPPORTED_CHAT_TEMPLATES,
    ChatMessage,
    ChatTemplateFormatter,
    FormattedPrompt,
    estimate_token_count,
)
from .tool_parser import ParsedModelOutput, ParsedToolCall, parse_model_output
from .utf8_stream import Utf8StreamDecoder

__all__ = [
    "BRIDGE_PROTOCOL_VERSION",
    "SUPPORTED_CHAT_TEMPLATES",
    "ChatMessage",
    "ChatTemplateFormatter",
    "EngineBackend",
    "EngineBridgeError",
    "EngineChatResult",
    "EngineErrorCode",
    "EngineErrorEnvelope",
    "EngineGenerateEnvelope",
    "EngineGenerateResult",
    "EngineHealthSnapshot",
    "EngineLoadEnvelope",
    "EngineLoadResponse",
    "EngineTelemetry",
    "EngineTokenChunk",
    "FormattedPrompt",
    "LocalAIEngine",
    "LocalEngineBridge",
    "LocalModelEngineAdapter",
    "NativeHostDriver",
    "ParsedModelOutput",
    "ParsedToolCall",
    "UnavailableHostDriver",
    "Utf8StreamDecoder",
    "estimate_token_count",
    "parse_model_output",
]
