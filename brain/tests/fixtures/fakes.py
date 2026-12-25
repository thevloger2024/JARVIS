"""TEST FIXTURES ONLY. FakeEngine is not AI inference."""
import hashlib
import time

from jarvis_brain.models import Manifest, ModelManager, Resources


class FakeEngine:
    formats = frozenset({"fake"})
    templates = {"fake-tok": "fake-tmpl"}

    def __init__(self, fail=(), chunks=("a", "b", "c"), delay=0.0, crash=False):
        self.fail, self.chunks, self.delay, self.crash = fail, chunks, delay, crash
        self.loads, self.unloads = [], 0

    def load(self, path, backend):
        self.loads.append(backend)
        if backend in self.fail:
            raise RuntimeError("init failed")
        return backend

    def generate(self, prompt, cancel):
        for chunk in self.chunks:
            time.sleep(self.delay)
            yield chunk
        if self.crash:
            raise RuntimeError("boom")

    def unload(self):
        self.unloads += 1


def manifest_data(**changes):
    data = dict(model_id="fake", version="0", file_name="m.bin", model_format="fake",
                sha256=hashlib.sha256(b"fake").hexdigest(), tokenizer="fake-tok",
                chat_template="fake-tmpl", context_tokens=100, estimated_ram_mb=10)
    data.update(changes)
    return data


def manager(root, engine=None, backend="cpu", ram=100, hot=False, write=True, **changes):
    if write:
        (root / "m.bin").write_bytes(b"fake")
    return ModelManager(Manifest.parse(manifest_data(**changes)), root, engine or FakeEngine(),
                        lambda: Resources(ram, hot), backend)
