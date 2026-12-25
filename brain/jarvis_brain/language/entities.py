"""Typed number and date extraction/normalization for Hindi, English, and Hinglish.

Preserves raw matched surface text while exposing deterministic normalized values
(Western digits from Devanagari, canonical ISO or relative date tokens).
Pure Python 3.11 stdlib only.
"""

from __future__ import annotations

import re
from dataclasses import dataclass

_DEVANAGARI_DIGITS = str.maketrans("०१२३४५६७८९", "0123456789")

_NUMBER_RE = re.compile(r"(?<![A-Za-z0-9_.])([0-9०-९]+(?:[.,][0-9०-९]+)?)(?![A-Za-z0-9_])")
_ISO_DATE_RE = re.compile(r"\b(\d{4}-\d{2}-\d{2})\b")
_DMY_DATE_RE = re.compile(r"\b([0-3]?[0-9])[/-]([0-1]?[0-9])[/-](\d{4})\b")

_RELATIVE_DATES: tuple[tuple[str, str, str], ...] = (
    ("आज", "today", "hi"),
    ("कल", "kal_ambiguous", "hi"),
    ("परसों", "parso_ambiguous", "hi"),
    ("aaj", "today", "hi-Latn"),
    ("kal", "kal_ambiguous", "hi-Latn"),
    ("parso", "parso_ambiguous", "hi-Latn"),
    ("parsoon", "parso_ambiguous", "hi-Latn"),
    ("today", "today", "en"),
    ("tomorrow", "tomorrow", "en"),
    ("yesterday", "yesterday", "en"),
)

_NUMBER_WORDS: dict[str, float] = {
    "zero": 0.0,
    "one": 1.0,
    "two": 2.0,
    "three": 3.0,
    "four": 4.0,
    "five": 5.0,
    "six": 6.0,
    "seven": 7.0,
    "eight": 8.0,
    "nine": 9.0,
    "ten": 10.0,
    "ek": 1.0,
    "do": 2.0,
    "teen": 3.0,
    "chaar": 4.0,
    "char": 4.0,
    "paanch": 5.0,
    "panch": 5.0,
    "chhah": 6.0,
    "chhe": 6.0,
    "saat": 7.0,
    "aath": 8.0,
    "nau": 9.0,
    "das": 10.0,
    "एक": 1.0,
    "दो": 2.0,
    "तीन": 3.0,
    "चार": 4.0,
    "पाँच": 5.0,
    "पांच": 5.0,
    "दस": 10.0,
}

_LATIN_OR_DEVA_WORD_RE = re.compile(r"[A-Za-z\u0900-\u097F]+")


@dataclass(frozen=True)
class NumberEntity:
    """Extracted numeric literal or word with original surface string preserved."""

    raw_text: str
    normalized_digits: str
    value: float
    script: str
    is_word: bool = False


@dataclass(frozen=True)
class DateEntity:
    """Extracted absolute or relative date expression preserving original text."""

    raw_text: str
    normalized: str
    kind: str  # "iso" | "dmy" | "relative"
    ambiguous: bool = False
    language_hint: str = "und"


def extract_numbers(text: str) -> tuple[NumberEntity, ...]:
    """Extract Western digits, Devanagari digits, and basic EN/HI/Hinglish number words."""
    if not text:
        return ()
    results: list[NumberEntity] = []
    # Avoid extracting date sub-segments as standalone numbers by masking ISO/DMY dates.
    masked = _ISO_DATE_RE.sub(lambda m: " " * len(m.group(0)), text)
    masked = _DMY_DATE_RE.sub(lambda m: " " * len(m.group(0)), masked)

    for match in _NUMBER_RE.finditer(masked):
        raw = match.group(1)
        has_deva = any("\u0966" <= ch <= "\u096f" for ch in raw)
        ascii_num = raw.translate(_DEVANAGARI_DIGITS).replace(",", "")
        try:
            value = float(ascii_num)
        except ValueError:
            continue
        results.append(
            NumberEntity(
                raw_text=raw,
                normalized_digits=ascii_num,
                value=value,
                script="devanagari" if has_deva else "latin",
                is_word=False,
            )
        )

    for match in _LATIN_OR_DEVA_WORD_RE.finditer(masked):
        word = match.group(0)
        low = word.lower()
        if low in _NUMBER_WORDS:
            val = _NUMBER_WORDS[low]
            has_deva = any("\u0900" <= ch <= "\u097f" for ch in word)
            results.append(
                NumberEntity(
                    raw_text=word,
                    normalized_digits=str(int(val)) if val.is_integer() else str(val),
                    value=val,
                    script="devanagari" if has_deva else "latin",
                    is_word=True,
                )
            )
    return tuple(results)


def extract_dates(text: str) -> tuple[DateEntity, ...]:
    """Extract ISO dates, DD/MM/YYYY dates, and EN/HI/Hinglish relative date tokens."""
    if not text:
        return ()
    results: list[DateEntity] = []
    normalized_digits = text.translate(_DEVANAGARI_DIGITS)

    for match in _ISO_DATE_RE.finditer(normalized_digits):
        start, end = match.span(1)
        results.append(
            DateEntity(
                raw_text=text[start:end],
                normalized=match.group(1),
                kind="iso",
                ambiguous=False,
                language_hint="und",
            )
        )

    for match in _DMY_DATE_RE.finditer(normalized_digits):
        day = int(match.group(1))
        month = int(match.group(2))
        year = int(match.group(3))
        if 1 <= day <= 31 and 1 <= month <= 12:
            start, end = match.span(0)
            results.append(
                DateEntity(
                    raw_text=text[start:end],
                    normalized=f"{year:04d}-{month:02d}-{day:02d}",
                    kind="dmy",
                    ambiguous=False,
                    language_hint="en-IN",
                )
            )

    tokens = {tok.lower() for tok in _LATIN_OR_DEVA_WORD_RE.findall(text)}
    for surface, canonical, lang_hint in _RELATIVE_DATES:
        if surface.lower() in tokens:
            results.append(
                DateEntity(
                    raw_text=surface,
                    normalized=canonical,
                    kind="relative",
                    ambiguous=canonical.endswith("_ambiguous"),
                    language_hint=lang_hint,
                )
            )
    return tuple(results)
