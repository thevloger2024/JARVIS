"""Incremental UTF-8 byte-stream decoder for native token piece streaming.

Native inference engines (such as llama.cpp) emit raw token byte pieces that
can split multi-byte UTF-8 sequences (e.g., 3-byte Devanagari Hindi characters
or 4-byte emoji) across consecutive callbacks. This decoder buffers incomplete
trailing sequences until complete codepoints arrive.
"""

from __future__ import annotations

import codecs


class Utf8StreamDecoder:
    """Stateful incremental UTF-8 decoder preserving multi-byte script boundaries."""

    def __init__(self, *, errors: str = "strict") -> None:
        if errors not in ("strict", "replace"):
            raise ValueError("errors must be 'strict' or 'replace'")
        self._errors = errors
        self._decoder = codecs.getincrementaldecoder("utf-8")(errors=errors)

    def feed(self, chunk: bytes | bytearray | str) -> str:
        """Decode the next raw byte piece or pass through an already-decoded string."""
        if isinstance(chunk, str):
            return chunk
        if isinstance(chunk, (bytes, bytearray)):
            return self._decoder.decode(bytes(chunk), final=False)
        raise TypeError(f"Expected bytes, bytearray, or str, got {type(chunk).__name__}")

    def flush(self) -> str:
        """Finalize stream decoding, raising UnicodeDecodeError on truncated UTF-8 in strict mode."""
        return self._decoder.decode(b"", final=True)

    def reset(self) -> None:
        """Reset internal incomplete-byte buffer for reuse."""
        self._decoder.reset()
