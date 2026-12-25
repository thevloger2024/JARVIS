"""JarvisMind — main Phase 1 local-first, offline-only brain orchestrator."""

from __future__ import annotations

import uuid
from typing import Any, Callable

from jarvis_brain.agents import AgentRegistry, build_default_agent_registry
from jarvis_brain.context import ContextBuilder
from jarvis_brain.diagnostics import DiagnosticsService, HealthReport
from jarvis_brain.domain import (
    ApprovalDecision,
    BackendKind,
    ContextItem,
    DeviceSnapshot,
    ErrorCode,
    LanguageTag,
    MemoryCategory,
    MindConfig,
    MindError,
    ModelRuntimeState,
    RawRequest,
    ResponsePayload,
    RetentionPolicy,
    Severity,
    TaskStatus,
    ToolProposal,
    ToolResult,
)
from jarvis_brain.input import InputParser
from jarvis_brain.knowledge import KnowledgeStore
from jarvis_brain.language import LanguageRouter
from jarvis_brain.learning import ExperienceLedger
from jarvis_brain.memory.store import MemoryStore
from jarvis_brain.models import (
    GenerationRequest,
    ModelAdapter,
    ModelManifest,
    ModelRuntimeManager,
    UnavailableModelAdapter,
)
from jarvis_brain.output import OutputFormatter
from jarvis_brain.planning import CancellationToken, IntentRouter, TaskNode, TaskPlanner
from jarvis_brain.planning.planner import MEMORY_FORGET_PREFIXES, MEMORY_RECALL_PREFIXES, MEMORY_SAVE_PREFIXES
from jarvis_brain.policy import PolicyEvaluator
from jarvis_brain.tools import ToolBroker, build_default_broker


def _describe(tool_id: str, output: dict[str, Any]) -> str:
    """Turn a built-in tool result into a readable reply."""
    if tool_id == "system.status":
        return f"Status: {output.get('status')}. Model: {output.get('model_state', 'unknown')}."
    if tool_id == "system.help":
        return "Commands: " + ", ".join(output.get("commands", []))
    if tool_id == "system.clock":
        return f"Time (UTC): {output.get('utc_iso')}"
    if tool_id == "system.capabilities":
        return "Offline only. Languages: " + ", ".join(output.get("languages", [])) + ". No model bundled."
    return f"Completed local command '{tool_id}'."


class JarvisMind:
    """Cohesive local orchestration pipeline keeping model, policy, tools, and memory separate."""

    def __init__(
        self,
        *,
        config: MindConfig | None = None,
        model_adapter: ModelAdapter | None = None,
        model_manifest: ModelManifest | None = None,
        memory_db_path: str | None = None,
        clock_provider: Callable[[], str] | None = None,
    ) -> None:
        self.config = config or MindConfig()
        self.diagnostics = DiagnosticsService()
        self.policy = PolicyEvaluator(self.config)
        self.input_parser = InputParser(max_input_chars=self.config.max_input_chars)
        self.language_router = LanguageRouter()
        self.context_builder = ContextBuilder(max_context_tokens=self.config.max_context_tokens)
        self.intent_router = IntentRouter()
        self.planner = TaskPlanner(
            max_steps=self.config.max_plan_steps,
            max_retries=self.config.max_retries,
        )
        self.memory = MemoryStore(db_path=memory_db_path)
        self.knowledge = KnowledgeStore()
        self.ledger = ExperienceLedger()
        self.output = OutputFormatter()
        self.agents: AgentRegistry = build_default_agent_registry(self.diagnostics)

        adapter = model_adapter if model_adapter is not None else UnavailableModelAdapter()
        self.model_manager = ModelRuntimeManager(
            adapter=adapter,
            config=self.config,
            manifest=model_manifest,
        )
        self.tools: ToolBroker = build_default_broker(
            self.policy,
            status_provider=self._status_snapshot,
            clock_provider=clock_provider,
        )
        self.last_task_status: TaskStatus = TaskStatus.PENDING

    def _status_snapshot(self) -> dict[str, Any]:
        h = self.health()
        return {
            "status": h.status,
            "offline_only": h.offline_only,
            "model_state": h.model_state.value,
            "actual_backend": h.actual_backend.value,
            "warnings": list(h.warnings),
        }

    def health(self) -> HealthReport:
        return self.diagnostics.health(
            offline_only=self.config.offline_only,
            model_state=self.model_manager.state,
            actual_backend=self.model_manager.actual_backend,
        )

    def handle(
        self,
        raw: RawRequest | dict[str, Any],
        *,
        device: DeviceSnapshot | None = None,
        context_items: tuple[ContextItem, ...] = (),
        approval: ApprovalDecision | None = None,
        cancel_token: CancellationToken | None = None,
        private_values: tuple[str, ...] = (),
    ) -> ResponsePayload:
        """Process a single request end-to-end strictly offline with typed error handling."""
        dev = device or DeviceSnapshot()
        self.policy.ensure_offline_only()

        # 1. Input parsing & validation
        parsed = self.input_parser.parse(raw)

        # 2. Language detection & normalization (original text preserved)
        lang = self.language_router.analyze(parsed.bounded_text)
        warnings: list[str] = []
        if parsed.was_truncated:
            warnings.append(
                f"Input length {parsed.original_length} exceeded max_input_chars="
                f"{self.config.max_input_chars}; bounded to {parsed.bounded_length} chars."
            )

        # Collect private values for generic log redaction
        redact_secrets = tuple(private_values) + tuple(
            item.content for item in context_items if item.is_private
        )

        # 3. Context assembly (generic logs never copy private context bodies)
        bundle = self.context_builder.build(
            context_items,
            include_private=False,
        )
        self.diagnostics.record(
            component="mind",
            event_type="request_received",
            summary=f"Request {parsed.request_id} routed (lang={lang.language.value})",
            payload={
                "request_id": parsed.request_id,
                "source": parsed.source,
                "was_truncated": parsed.was_truncated,
                "context_items_count": len(bundle.items),
                "context_dropped_count": len(bundle.dropped_item_ids),
            },
            private_values=redact_secrets,
        )

        # 4. Intent routing (deterministic commands do NOT lazy-load the model)
        intent_match = self.intent_router.route(lang, force_model=parsed.require_model)
        task_id = f"task-{uuid.uuid4().hex[:10]}"
        graph = self.planner.build_graph(
            task_id,
            [TaskNode(node_id="n1", action=intent_match.intent)],
        )

        tool_results: list[ToolResult] = []
        sources: list[str] = []
        model_used = False
        uncertainty: str | None = None
        response_text = ""
        status = "ok"
        error_dict: dict[str, Any] | None = None

        try:
            def _run_node(_node: TaskNode) -> dict[str, Any]:
                nonlocal tool_results, sources, model_used, uncertainty, response_text, status, error_dict
                if intent_match.proposed_tool is not None:
                    res = self.tools.invoke(intent_match.proposed_tool, approval=approval)
                    tool_results.append(res)
                    sources.append(f"tool:{res.tool_id}")
                    response_text = (
                        _describe(res.tool_id, res.output)
                        if res.ok
                        else f"Local command '{intent_match.intent}' failed."
                    )
                    return res.output

                if intent_match.intent == "memory_forget":
                    original = parsed.bounded_text.strip()
                    prefix = next((p for p in MEMORY_FORGET_PREFIXES if original.lower().startswith(p)), "")
                    body = original[len(prefix):].strip() if prefix else ""
                    sources.append("local_memory")
                    hits = [
                        e for e in self.memory.search(body, limit=50)
                        if body.casefold() in e.content.casefold()
                    ]
                    # Delete only when the target is unambiguous.
                    if len(hits) == 1:
                        self.memory.delete(hits[0].memory_id)
                        response_text = f"Forgot: {hits[0].content}"
                        return {"deleted": 1}
                    response_text = (
                        "More than one memory matches; be more specific:\n"
                        + "\n".join(e.content for e in hits[:5])
                        if hits else "No matching memory found."
                    )
                    return {"deleted": 0}

                if intent_match.intent in ("memory_save", "memory_recall"):
                    saving = intent_match.intent == "memory_save"
                    prefixes = MEMORY_SAVE_PREFIXES if saving else MEMORY_RECALL_PREFIXES
                    # Take the body from the original text to keep its case and script.
                    original = parsed.bounded_text.strip()
                    prefix = next((p for p in prefixes if original.lower().startswith(p)), "")
                    body = original[len(prefix):].strip() if prefix else ""
                    sources.append("local_memory")
                    if saving:
                        entry = self.memory.admit(
                            content=body,
                            category=MemoryCategory.NOTE,
                            source="user_command",
                            purpose="user_requested_note",
                            retention=RetentionPolicy.UNTIL_DELETED,
                            reviewed_by_user=True,
                        )
                        response_text = f"Saved to local memory: {entry.content}"
                        return {"memory_id": entry.memory_id}
                    found = self.memory.search(body, limit=5)
                    response_text = (
                        "\n".join(e.content for e in found) if found else "No matching memory found."
                    )
                    return {"matches": len(found)}

                if intent_match.requires_model:
                    requested_backend = parsed.requested_backend or self.config.default_backend
                    gen_req = GenerationRequest(
                        prompt=lang.normalized_text,
                        max_tokens=min(128, self.config.max_kv_cache_tokens),
                        context_tokens=bundle.total_tokens,
                        requested_backend=requested_backend,
                        timeout_s=self.config.inference_timeout_s,
                    )
                    gen_res = self.model_manager.run_inference(gen_req, device=dev)
                    model_used = True
                    response_text = gen_res.text
                    sources.append("local_model")
                    warnings.extend(gen_res.warnings)
                    return {"backend": gen_res.actual_backend.value, "contract_only": gen_res.contract_only}

                # Unknown intent: never invent a tool, never call cloud.
                status = "unmatched_intent"
                uncertainty = "No deterministic local command matched and no model call was requested."
                response_text = "No matching deterministic local command found."
                return {"intent": "unknown"}

            self.planner.execute(graph, _run_node, cancel_token=cancel_token)
            self.last_task_status = graph.status
        except MindError as exc:
            self.last_task_status = (
                TaskStatus.CANCELLED if exc.code == ErrorCode.TASK_CANCELLED else TaskStatus.FAILED
            )
            self.diagnostics.record_error(
                "mind", exc, private_values=redact_secrets, task_id=task_id
            )
            status = "error" if exc.severity in (Severity.ERROR, Severity.CRITICAL) else "degraded"
            error_dict = exc.to_dict()
            response_text = exc.message
            uncertainty = "Local execution did not complete; no cloud fallback was attempted."

        return self.output.build(
            request_id=parsed.request_id,
            status=status,
            text=response_text,
            lang=lang,
            was_truncated=parsed.was_truncated,
            intent=intent_match.intent,
            model_used=model_used,
            model_state=self.model_manager.state,
            actual_backend=self.model_manager.actual_backend,
            contract_only=self.model_manager.adapter.contract_only,
            tool_results=tuple(tool_results),
            sources=tuple(sources),
            uncertainty=uncertainty,
            warnings=tuple(warnings),
            error=error_dict,
            task_id=task_id,
        )

    def invoke_tool(
        self,
        proposal: ToolProposal,
        *,
        approval: ApprovalDecision | None = None,
    ) -> ToolResult:
        """Direct entry point for policy-checked tool broker calls."""
        return self.tools.invoke(proposal, approval=approval)

    def close(self) -> None:
        """Release adapter-owned resources and close local memory DB."""
        self.model_manager.unload()
        self.memory.close()
