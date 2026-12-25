#!/usr/bin/env python3
"""Explicitly download the official Piper Hindi Rohan medium voice to local storage.

The model is not downloaded automatically by JARVIS. Run this script deliberately.
"""
from __future__ import annotations
import argparse
import hashlib
import os
import tempfile
import urllib.request
from pathlib import Path

BASE = "https://huggingface.co/rhasspy/piper-voices/resolve/main/hi/hi_IN/rohan/medium"
FILES = {
    "hi_IN-rohan-medium.onnx": (62_950_044, "d63d31559a4ccce62be938ab252a4804"),
    "hi_IN-rohan-medium.onnx.json": (5_041, "b4aeeef53e2c469def82769aa4ce19eb"),
    "MODEL_CARD": (359, "03084fa6c2367cf7d6aaba2a0bd79b71"),
}

def download_verified(name: str, target: Path) -> None:
    expected_size, expected_md5 = FILES[name]
    url = f"{BASE}/{name}"
    target.parent.mkdir(parents=True, exist_ok=True)
    fd, temporary = tempfile.mkstemp(prefix=target.name + ".", dir=target.parent)
    os.close(fd)
    temp_path = Path(temporary)
    digest = hashlib.md5()
    size = 0
    try:
        request = urllib.request.Request(url, headers={"User-Agent": "MARK37-JARVIS-voice-installer/1.0"})
        with urllib.request.urlopen(request, timeout=60) as response, temp_path.open("wb") as output:
            while True:
                chunk = response.read(1024 * 1024)
                if not chunk:
                    break
                size += len(chunk)
                if size > expected_size:
                    raise RuntimeError(f"{name}: download exceeds expected size")
                digest.update(chunk)
                output.write(chunk)
        if size != expected_size or digest.hexdigest() != expected_md5:
            raise RuntimeError(f"{name}: integrity check failed (size={size}, md5={digest.hexdigest()})")
        temp_path.replace(target)
        print(f"Verified {name}: {size} bytes")
    finally:
        temp_path.unlink(missing_ok=True)

def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", default="models/hi_IN-rohan-medium",
                        help="directory for the local model files")
    args = parser.parse_args()
    output = Path(args.output).expanduser().resolve()
    for filename in FILES:
        download_verified(filename, output / filename)
    print(f"\nHindi model installed at: {output}")
    print("Review MODEL_CARD and dataset license before enabling rights_verified=True.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
