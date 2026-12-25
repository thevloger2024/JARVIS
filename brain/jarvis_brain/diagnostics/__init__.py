"""Logs carry ids and codes only, never request, memory or model text."""
import logging
from collections import Counter

from ..contracts import Code

log = logging.getLogger("jarvis_brain")


class Diagnostics:
    def __init__(self):
        self.counts: Counter = Counter()

    def record(self, request_id: str, code: Code) -> None:
        self.counts[code.value] += 1
        log.warning("request=%s code=%s", request_id, code.value)

    def recovery_request(self, code: Code) -> str:
        """A suggestion for the host. Never performs destructive actions."""
        if code in (Code.RUNTIME_CRASH, Code.TIMEOUT, Code.BACKEND_UNAVAILABLE):
            return "unload_and_retry_later"
        if code in (Code.LOW_MEMORY, Code.THERMAL_DEFERRED):
            return "defer"
        return "none"

# JarvisMind components (additive re-exports).
from .service import DiagnosticsService, HealthReport  # noqa: E402,F401
