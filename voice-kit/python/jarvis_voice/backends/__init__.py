"""Local synthesis backend adapters."""
from .indicf5 import IndicF5Backend
from .piper import PiperCliBackend

__all__ = ["IndicF5Backend", "PiperCliBackend"]
