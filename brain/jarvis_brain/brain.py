import datetime

from . import language, output, planning
from .configuration import Limits
from .contracts import BrainError, Code
from .diagnostics import Diagnostics
from .input import parse_request
from .models import ModelManager
from .output import Response, Status


class Brain:
    def __init__(self, model: ModelManager | None = None, limits: Limits = Limits()):
        self.model, self.limits = model, limits
        self.diagnostics = Diagnostics()

    def health(self) -> dict:
        if self.model is None:
            state = "UNAVAILABLE"
        else:
            state = "LOADED" if self.model.backend else "CONFIGURED_NOT_LOADED"
        return {"model": state, "network": "none", "errors": dict(self.diagnostics.counts)}

    def handle(self, payload: object, cancel: planning.CancelToken | None = None) -> Response:
        request_id = ""
        try:
            request = parse_request(payload, self.limits)
            request_id = request.request_id
            intent = planning.route(request.normalized)
            if intent == "time.now":
                text = datetime.datetime.now().strftime("%H:%M")
            elif intent == "brain.status":
                text = f"model={self.health()['model']}"
            elif intent == "help":
                text = "commands: time, status, help"
            elif self.model is None:
                raise BrainError(Code.MODEL_UNAVAILABLE, "no local model configured")
            else:
                parts, size = [], 0
                for chunk in self.model.stream(request.normalized, cancel, self.limits.task_timeout_s):
                    size += len(chunk)
                    if size > self.limits.max_output_chars:
                        raise BrainError(Code.INVALID_OUTPUT, "output limit")
                    parts.append(chunk)
                return output.validate(Response(request_id, Status.OK, "".join(parts), uncertain=True),
                                       self.limits.max_output_chars)
            label = language.detect(request.original).label
            return Response(request_id, Status.OK, text, sources=("local-rule", f"lang:{label}"))
        except BrainError as exc:
            self.diagnostics.record(request_id, exc.code)
            status = {Code.CANCELLED: Status.CANCELLED, Code.MODEL_UNAVAILABLE: Status.UNAVAILABLE,
                      Code.MODEL_MISSING: Status.UNAVAILABLE}.get(exc.code, Status.FAILED)
            return Response(request_id, status, exc.code.value, exc.code.value)
