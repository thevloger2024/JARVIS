"""JARVIS Mind public API, loaded lazily to avoid package import cycles."""
from importlib import import_module

__version__ = "0.1.0-phase1"

_EXPORTS = {
    "Brain": (".brain", "Brain"),
    "BrainError": (".contracts", "BrainError"),
    "Code": (".contracts", "Code"),
    "Limits": (".configuration", "Limits"),
    "ContextManager": (".context", "ContextManager"),
    "Item": (".context", "Item"),
    "Privacy": (".context", "Privacy"),
    "Diagnostics": (".diagnostics", "Diagnostics"),
    "Request": (".input", "Request"),
    "parse_request": (".input", "parse_request"),
    "LanguageInfo": (".language", "LanguageInfo"),
    "detect_language": (".language", "detect"),
    "Ledger": (".learning", "Ledger"),
    "Lesson": (".learning", "Lesson"),
    "MemoryStore": (".memory", "MemoryStore"),
    "Record": (".memory", "Record"),
    "Engine": (".models", "Engine"),
    "Manifest": (".models", "Manifest"),
    "ModelManager": (".models", "ModelManager"),
    "Resources": (".models", "Resources"),
    "Response": (".output", "Response"),
    "Status": (".output", "Status"),
    "CancelToken": (".planning", "CancelToken"),
    "Checkpoint": (".planning", "Checkpoint"),
    "Executor": (".planning", "Executor"),
    "Task": (".planning", "Task"),
    "TaskGraph": (".planning", "TaskGraph"),
    "Policy": (".policy", "Policy"),
    "Risk": (".policy", "Risk"),
    "Broker": (".tools", "Broker"),
    "Tool": (".tools", "Tool"),
    "ToolAuditRecord": (".tools", "ToolAuditRecord"),
    # JarvisMind API (additive).
    "ApprovalDecision": (".domain", "ApprovalDecision"),
    "BackendKind": (".domain", "BackendKind"),
    "ContextItem": (".domain", "ContextItem"),
    "DeviceSnapshot": (".domain", "DeviceSnapshot"),
    "ErrorCode": (".domain", "ErrorCode"),
    "JarvisMind": (".mind", "JarvisMind"),
    "LanguageTag": (".domain", "LanguageTag"),
    "MemoryCategory": (".domain", "MemoryCategory"),
    "MindConfig": (".domain", "MindConfig"),
    "MindError": (".domain", "MindError"),
    "ModelRuntimeState": (".domain", "ModelRuntimeState"),
    "PrivacyClass": (".domain", "PrivacyClass"),
    "RawRequest": (".domain", "RawRequest"),
    "RecoveryClass": (".domain", "RecoveryClass"),
    "ResourceMetrics": (".domain", "ResourceMetrics"),
    "RetentionPolicy": (".domain", "RetentionPolicy"),
    "ReviewStatus": (".domain", "ReviewStatus"),
    "RiskLevel": (".domain", "RiskLevel"),
    "ScriptType": (".domain", "ScriptType"),
    "TaskStatus": (".domain", "TaskStatus"),
    "ThermalState": (".domain", "ThermalState"),
    "ToolProposal": (".domain", "ToolProposal"),
}

__all__ = list(_EXPORTS)


def __getattr__(name: str):
    """Resolve public symbols on first access, not during package initialization."""
    try:
        module_name, attribute = _EXPORTS[name]
    except KeyError:
        raise AttributeError(f"module {__name__!r} has no attribute {name!r}") from None
    value = getattr(import_module(module_name, __name__), attribute)
    globals()[name] = value
    return value


def __dir__():
    return sorted(set(globals()) | set(__all__))
