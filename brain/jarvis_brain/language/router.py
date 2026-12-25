"""Deterministic Hindi / English / Hinglish script detection and normalization."""

from __future__ import annotations

import re
import unicodedata

from jarvis_brain.domain import LanguageResult, LanguageTag, ScriptType

_WHITESPACE_RE = re.compile(r"\s+")
_LATIN_TOKEN_RE = re.compile(r"[A-Za-z]+")

# Conservative Roman Hindi cue vocabulary for deterministic Hinglish detection.
_ROMAN_HINDI_CUES = frozenset(
    {
        "kya",
        "hai",
        "hain",
        "hoon",
        "hun",
        "ho",
        "tha",
        "thi",
        "the",
        "mera",
        "meri",
        "mere",
        "tera",
        "teri",
        "aap",
        "aapka",
        "tum",
        "yeh",
        "ye",
        "woh",
        "wo",
        "batao",
        "batana",
        "karo",
        "karna",
        "kare",
        "karke",
        "nahi",
        "nahin",
        "na",
        "haan",
        "han",
        "aur",
        "lekin",
        "kyun",
        "kaise",
        "kab",
        "kahan",
        "kaun",
        "abhi",
        "aaj",
        "kal",
        "bhai",
        "yaar",
        "theek",
        "thik",
        "accha",
        "achha",
        "samajh",
        "samjhao",
        "dikhana",
        "dikhao",
        "bhejo",
        "khole",
        "kholo",
        "band",
        "chalu",
        "sunao",
        "bolo",
        "yaad",
        "rakhna",
        "madad",
        "kitna",
        "kitne",
        "time",  # kept only via paired cue logic below
    }
)
_ROMAN_HINDI_STRICT = _ROMAN_HINDI_CUES - {"time"}

# Canonical lightweight Roman Hinglish spelling normalization map.
_ROMAN_NORMALIZATION_MAP = {
    "nhi": "nahi",
    "nhin": "nahin",
    "kr": "kar",
    "kro": "karo",
    "krna": "karna",
    "plz": "please",
    "pls": "please",
    "h": "hai",
    "btado": "batao",
    "btao": "batao",
    "kese": "kaise",
    "kyu": "kyun",
    "achha": "accha",
    "thik": "theek",
    "suno": "suno",
    "msg": "message",
}


def _is_devanagari(ch: str) -> bool:
    code = ord(ch)
    if 0x0964 <= code <= 0x096F:  # dandas and Devanagari digits are language-neutral here
        return False
    return (0x0900 <= code <= 0x097F) or (0xA8E0 <= code <= 0xA8FF)


def _is_latin_alpha(ch: str) -> bool:
    return ("A" <= ch <= "Z") or ("a" <= ch <= "z")


class LanguageRouter:
    """Detects script and language without altering or losing original Unicode text."""

    def analyze(self, text: str) -> LanguageResult:
        original = text
        nfc = unicodedata.normalize("NFC", text)

        deva_count = 0
        latin_count = 0
        other_alpha_count = 0
        for ch in nfc:
            if _is_devanagari(ch):
                deva_count += 1
            elif _is_latin_alpha(ch):
                latin_count += 1
            elif ch.isalpha():
                other_alpha_count += 1

        total_script_chars = deva_count + latin_count + other_alpha_count
        if total_script_chars == 0:
            normalized = _WHITESPACE_RE.sub(" ", nfc).strip()
            return LanguageResult(
                language=LanguageTag.UNKNOWN,
                script=ScriptType.OTHER,
                original_text=original,
                normalized_text=normalized,
                code_switched=False,
                devanagari_ratio=0.0,
                latin_ratio=0.0,
            )

        deva_ratio = deva_count / total_script_chars
        latin_ratio = latin_count / total_script_chars

        # Mixed Devanagari + Latin script (e.g., "मेरा status check करो")
        if deva_count > 0 and latin_count > 0:
            normalized = self._normalize_mixed(nfc)
            return LanguageResult(
                language=LanguageTag.HINGLISH_MIXED,
                script=ScriptType.MIXED,
                original_text=original,
                normalized_text=normalized,
                code_switched=True,
                devanagari_ratio=round(deva_ratio, 4),
                latin_ratio=round(latin_ratio, 4),
                detected_tokens=self._extract_hindi_cues(nfc),
            )

        # Pure Devanagari Hindi
        if deva_count > 0 and latin_count == 0:
            normalized = _WHITESPACE_RE.sub(" ", nfc).strip()
            return LanguageResult(
                language=LanguageTag.HINDI,
                script=ScriptType.DEVANAGARI,
                original_text=original,
                normalized_text=normalized,
                code_switched=False,
                devanagari_ratio=round(deva_ratio, 4),
                latin_ratio=0.0,
            )

        # Latin script: distinguish English vs Roman Hinglish code-switch
        cues = self._extract_hindi_cues(nfc)
        normalized = self._normalize_latin(nfc, is_hinglish=bool(cues))
        if cues:
            lower_tokens = [t.lower() for t in _LATIN_TOKEN_RE.findall(nfc)]
            english_like = any(t not in _ROMAN_HINDI_STRICT and len(t) > 2 for t in lower_tokens)
            return LanguageResult(
                language=LanguageTag.HINGLISH_ROMAN,
                script=ScriptType.LATIN,
                original_text=original,
                normalized_text=normalized,
                code_switched=english_like,
                devanagari_ratio=0.0,
                latin_ratio=round(latin_ratio, 4),
                detected_tokens=cues,
            )

        if latin_count > 0:
            return LanguageResult(
                language=LanguageTag.ENGLISH,
                script=ScriptType.LATIN,
                original_text=original,
                normalized_text=normalized,
                code_switched=False,
                devanagari_ratio=0.0,
                latin_ratio=round(latin_ratio, 4),
            )

        return LanguageResult(
            language=LanguageTag.UNKNOWN,
            script=ScriptType.OTHER,
            original_text=original,
            normalized_text=_WHITESPACE_RE.sub(" ", nfc).strip(),
            code_switched=False,
            devanagari_ratio=round(deva_ratio, 4),
            latin_ratio=round(latin_ratio, 4),
        )

    def _extract_hindi_cues(self, text: str) -> tuple[str, ...]:
        tokens = _LATIN_TOKEN_RE.findall(text)
        found: list[str] = []
        seen: set[str] = set()
        for tok in tokens:
            low = tok.lower()
            mapped = _ROMAN_NORMALIZATION_MAP.get(low, low)
            if mapped in _ROMAN_HINDI_STRICT and mapped not in seen:
                seen.add(mapped)
                found.append(mapped)
        return tuple(found)

    def _normalize_latin(self, text: str, *, is_hinglish: bool) -> str:
        collapsed = _WHITESPACE_RE.sub(" ", text).strip()
        if not is_hinglish:
            # Check if shorthand tokens would reveal Hinglish cues
            words = collapsed.split(" ")
            mapped_words = [
                _ROMAN_NORMALIZATION_MAP.get(w.lower(), w.lower()) for w in words
            ]
            if any(mw in _ROMAN_HINDI_STRICT for mw in mapped_words):
                return " ".join(mapped_words)
            return collapsed
        words = collapsed.split(" ")
        normalized_words = [
            _ROMAN_NORMALIZATION_MAP.get(w.lower(), w.lower()) for w in words
        ]
        return " ".join(normalized_words)

    def _normalize_mixed(self, text: str) -> str:
        collapsed = _WHITESPACE_RE.sub(" ", text).strip()
        parts: list[str] = []
        for token in collapsed.split(" "):
            if all(_is_latin_alpha(ch) for ch in token) and token:
                low = token.lower()
                parts.append(_ROMAN_NORMALIZATION_MAP.get(low, low))
            else:
                parts.append(token)
        return " ".join(parts)

    def route_with_context(
        self,
        text: str,
        *,
        previous_language: LanguageTag | None = None,
    ) -> LanguageResult:
        """Analyze text and fall back to previous_language only for ambiguous inputs."""
        result = self.analyze(text)
        if (
            result.language == LanguageTag.UNKNOWN
            and previous_language is not None
            and previous_language != LanguageTag.UNKNOWN
        ):
            return LanguageResult(
                language=previous_language,
                script=result.script,
                original_text=result.original_text,
                normalized_text=result.normalized_text,
                code_switched=result.code_switched,
                devanagari_ratio=result.devanagari_ratio,
                latin_ratio=result.latin_ratio,
                detected_tokens=result.detected_tokens,
            )
        return result
