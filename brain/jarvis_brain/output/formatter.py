"""Response builder ensuring uncertainty, provenance, and truthful capability claims."""

from __future__ import annotations

from jarvis_brain.domain import (
    BackendKind,
    LanguageResult,
    ModelRuntimeState,
    ResponsePayload,
    ToolResult,
)


class OutputFormatter:
    """Formats validated local responses with honest model/backend/truncation metadata."""

    def build(
        self,
        *,
        request_id: str,
        status: str,
        text: str,
        lang: LanguageResult,
        was_truncated: bool,
        intent: str,
        model_used: bool,
        model_state: ModelRuntimeState,
        actual_backend: BackendKind,
        contract_only: bool,
        tool_results: tuple[ToolResult, ...] = (),
        sources: tuple[str, ...] = (),
        uncertainty: str | None = None,
        warnings: tuple[str, ...] = (),
        error: dict[str, object] | None = None,
        task_id: str | None = None,
    ) -> ResponsePayload:
        all_warnings = list(warnings)
        if was_truncated and not any("truncat" in w.lower() for w in all_warnings):
            all_warnings.append("Input exceeded max_input_chars and was explicitly bounded.")
        if contract_only and model_used:
            all_warnings.append("Response produced by contract-only test adapter (not real LLM weights).")

        return ResponsePayload(
            request_id=request_id,
            status=status,
            text=text,
            language=lang.language,
            original_text=lang.original_text,
            normalized_text=lang.normalized_text,
            was_truncated=was_truncated,
            intent=intent,
            model_used=model_used,
            model_state=model_state,
            actual_backend=actual_backend,
            contract_only=contract_only,
            tool_results=tool_results,
            sources=sources,
            uncertainty=uncertainty,
            warnings=tuple(all_warnings),
            error=error,
            task_id=task_id,
        )
