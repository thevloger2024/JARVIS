import sys
import threading
from pathlib import Path

BRAIN_ROOT = str(Path(__file__).resolve().parents[2])
if BRAIN_ROOT not in sys.path:
    sys.path.insert(0, BRAIN_ROOT)

from jarvis_brain import Brain
from jarvis_brain.models import Manifest
from jarvis_brain.planning import CancelToken

from tests.base import Base
from tests.fixtures.fakes import FakeEngine, manager, manifest_data


class Models(Base):
    def test_p1_t17(self):
        data = manifest_data()
        del data["sha256"]
        self.code("INVALID_MANIFEST", Manifest.parse, data)
        self.code("INVALID_MANIFEST", Manifest.parse, manifest_data(file_name="../m.bin"))

    def test_p1_t18(self):
        self.code("MODEL_MISSING", manager(self.root, write=False).load)

    def test_p1_t19(self):
        self.code("MODEL_INTEGRITY_FAILURE", manager(self.root, sha256="0" * 64).load)

    def test_p1_t20(self):
        self.code("UNSUPPORTED_FORMAT", manager(self.root, model_format="gguf").load)

    def test_p1_t21(self):
        self.code("TEMPLATE_MISMATCH", manager(self.root, chat_template="other").load)

    def test_p1_t22(self):
        engine = FakeEngine()
        engine.load = lambda path, backend: "cpu"
        self.assertEqual(manager(self.root, engine, "gpu").load(), "cpu")

    def test_p1_t23(self):
        m = manager(self.root, FakeEngine(fail=("gpu", "npu")))
        self.assertEqual("".join(m.stream("hi")), "abc")
        self.assertEqual(m.backend, "cpu")

    def test_p1_t24(self):
        engine = FakeEngine(fail=("gpu",))
        self.assertEqual(manager(self.root, engine, "gpu").load(), "cpu")
        self.assertEqual(engine.loads, ["gpu", "cpu"])

    def test_p1_t25(self):
        engine = FakeEngine(fail=("npu", "cpu"))
        self.code("BACKEND_UNAVAILABLE", manager(self.root, engine, "npu").load)
        self.assertEqual(engine.loads, ["npu", "cpu"])

    def test_p1_t26(self):
        self.skipTest("BLOCKED: needs the Android host; Python cannot verify its main thread")

    def test_p1_t27(self):
        engine = FakeEngine()
        brain = Brain(manager(self.root, engine))
        brain.handle({"text": "help"})
        self.assertEqual(engine.loads, [])
        brain.handle({"text": "tell a story"})
        self.assertEqual(engine.loads, ["cpu"])

    def test_p1_t28(self):
        engine = FakeEngine()
        m = manager(self.root, engine)
        m.load()
        m.unload()
        self.assertEqual((m.backend, engine.unloads), (None, 1))

    def test_p1_t29(self):
        engine = FakeEngine()
        self.code("LOW_MEMORY", manager(self.root, engine, ram=1).load)
        self.assertEqual(engine.loads, [])

    def test_p1_t30(self):
        self.code("THERMAL_DEFERRED", list, manager(self.root, hot=True).stream("hi"))

    def test_p1_t31(self):
        self.code("CONTEXT_BUDGET", list, manager(self.root).stream("x" * 101))

    def test_p1_t32(self):
        chunks = tuple(str(i) for i in range(200))
        self.assertEqual(tuple(manager(self.root, FakeEngine(chunks=chunks)).stream("hi")), chunks)

    def test_p1_t33(self):
        m = manager(self.root, FakeEngine(delay=0.5))
        self.code("TIMEOUT", list, m.stream("hi", timeout_s=0.05))

    def test_p1_t34(self):
        engine = FakeEngine(crash=True)
        m = manager(self.root, engine)
        self.code("RUNTIME_CRASH", list, m.stream("hi"))
        self.assertIsNone(m.backend)
        engine.crash = False
        self.assertEqual("".join(m.stream("hi", CancelToken())), "abc")
