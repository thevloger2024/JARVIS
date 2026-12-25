import json
import threading
import time

from jarvis_brain import Broker, BrainError, Manifest, MemoryStore, ModelManager, Policy, Tool
from jarvis_brain.contracts import Code
from ..base import Base
from ..fixtures.fakes import FakeEngine, manager


class Phase1Regressions(Base):
    def test_lazy_public_exports(self):
        self.assertTrue(callable(Broker))
        self.assertTrue(callable(ModelManager))
        self.assertTrue(callable(MemoryStore))
        self.assertTrue(callable(Manifest))

    def test_model_manager_load_is_single_flight(self):
        engine = FakeEngine()
        original_load = engine.load
        calls = []

        def slow_load(path, backend):
            calls.append(backend)
            time.sleep(0.04)
            return original_load(path, backend)

        engine.load = slow_load
        model = manager(self.root, engine)
        results, failures = [], []

        def invoke():
            try:
                results.append(model.load())
            except Exception as exc:
                failures.append(exc)

        workers = [threading.Thread(target=invoke) for _ in range(8)]
        for worker in workers:
            worker.start()
        for worker in workers:
            worker.join(timeout=2)
        self.assertFalse(failures)
        self.assertTrue(all(not worker.is_alive() for worker in workers))
        self.assertEqual(results, ["cpu"] * 8)
        self.assertEqual(calls, ["cpu"])

    def test_duplicate_tool_id_rejected(self):
        broker = Broker(Policy())
        tool = Tool("file.read", {}, lambda: "ok")
        broker.register(tool)
        with self.assertRaises(ValueError):
            broker.register(tool)

    def test_tool_handler_failure_is_typed_and_audited(self):
        def crash():
            raise RuntimeError("private detail must not be logged")

        broker = Broker(Policy())
        broker.register(Tool("test.crash", {}, crash))
        with self.assertRaises(BrainError) as caught:
            broker.call("test.crash", {})
        self.assertIs(caught.exception.code, Code.TOOL_EXECUTION_FAILED)
        self.assertEqual(broker.audit[-1].outcome, "failed")
        self.assertEqual(broker.audit[-1].code, "TOOL_EXECUTION_FAILED")
        self.assertNotIn("private detail", repr(broker.audit))

    def test_tool_timeout_is_typed_and_audited(self):
        started, release = threading.Event(), threading.Event()
        self.addCleanup(release.set)

        def wait_forever():
            started.set()
            release.wait()
            return "done"

        broker = Broker(Policy())
        broker.register(Tool("test.wait", {}, wait_forever, timeout_s=0.03))
        with self.assertRaises(BrainError) as caught:
            broker.call("test.wait", {})
        self.assertIs(caught.exception.code, Code.TIMEOUT)
        self.assertTrue(started.wait(timeout=1))
        self.assertEqual(broker.audit[-1].code, "TIMEOUT")
        self.assertEqual(broker.audit[-1].outcome, "failed")

    def test_memory_v0_json_migrates_to_versioned_envelope(self):
        path = self.root / "memory.json"
        store = MemoryStore(path)
        record_id = store.admit("remember blue", "user_stated", "preference")
        current = json.loads(path.read_text("utf-8"))
        self.assertEqual(current["schema_version"], 1)
        path.write_text(json.dumps(current["records"]), encoding="utf-8")
        migrated = MemoryStore(path)
        self.assertIn(record_id, migrated.records)
        self.assertEqual(json.loads(path.read_text("utf-8"))["schema_version"], 1)

    def test_corrupt_memory_is_preserved(self):
        path = self.root / "corrupt.json"
        original = "{ this is not valid JSON"
        path.write_text(original, encoding="utf-8")
        with self.assertRaises(BrainError):
            MemoryStore(path)
        self.assertEqual(path.read_text("utf-8"), original)

    def test_expired_memory_is_pruned_from_disk(self):
        path = self.root / "expiry.json"
        store = MemoryStore(path)
        record_id = store.admit("temporary preference", "user_stated", "test", ttl_s=1)
        record = store.records[record_id]
        self.assertEqual(store.search("temporary", now=record.expires_at + 1), [])
        self.assertEqual(json.loads(path.read_text("utf-8"))["records"], [])

    def test_sensitive_memory_is_never_persisted(self):
        path = self.root / "sensitive.json"
        store = MemoryStore(path)
        with self.assertRaises(BrainError):
            store.admit("private data", "user_stated", "test", privacy=2)
        self.assertFalse(path.exists())

    def test_failed_memory_write_rolls_back_in_memory_state(self):
        path = self.root / "missing-parent" / "memory.json"
        store = MemoryStore(path)
        with self.assertRaises(BrainError):
            store.admit("do not retain on failed write", "user_stated", "test")
        self.assertEqual(store.records, {})
        self.assertEqual(store.index, {})

    def test_delete_removes_entire_correction_chain(self):
        store = MemoryStore(self.root / "chain.json")
        first = store.admit("one", "user_stated", "test")
        second = store.correct(first, "two")
        third = store.correct(second, "three")
        store.delete(second)
        self.assertEqual(store.records, {})
        self.assertEqual(json.loads((self.root / "chain.json").read_text("utf-8"))["records"], [])
