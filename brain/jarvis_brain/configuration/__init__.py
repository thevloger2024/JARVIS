from dataclasses import dataclass


@dataclass(frozen=True)
class Limits:
    max_input_chars: int = 8000
    max_output_chars: int = 16000
    max_context_chars: int = 4000
    max_tasks: int = 32
    max_retries: int = 2
    task_timeout_s: float = 30.0
