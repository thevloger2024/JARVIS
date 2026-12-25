"""Script and Hinglish heuristics. This is routing metadata, not language understanding."""
import re
from dataclasses import dataclass

_ROMAN_HINDI = frozenset("hai hain kya kaise karo kar mera meri mujhe batao nahi aur ka ki ko se "
                         "abhi kal aaj band chalu kholo samay kitna hua do".split())
_ENGLISH = frozenset("the is are what time please open close set my show tell status help".split())


@dataclass(frozen=True)
class LanguageInfo:
    label: str
    has_devanagari: bool
    has_latin: bool


def detect(text: str) -> LanguageInfo:
    dev = bool(re.search(r"[\u0900-\u097f]", text))
    words = re.findall(r"[a-z]+", text.lower())
    latin = bool(words)
    hindi = any(w in _ROMAN_HINDI for w in words)
    english = any(w in _ENGLISH for w in words)
    if dev and latin:
        label = "mixed"
    elif dev:
        label = "hi-Deva"
    elif hindi and english:
        label = "hinglish"
    elif hindi:
        label = "hi-Latn"
    else:
        label = "en" if latin else "unknown"
    return LanguageInfo(label, dev, latin)

# JarvisMind components (additive re-exports).
from .entities import extract_dates, extract_numbers  # noqa: E402,F401
from .router import LanguageRouter  # noqa: E402,F401
