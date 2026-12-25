import ast
import logging
import os
import socket
import subprocess
from pathlib import Path
from unittest import mock

import jarvis_brain
from jarvis_brain import Brain
from jarvis_brain.context import ContextManager, Item, Privacy
from jarvis_brain.contracts import BrainError
from jarvis_brain.learning import Ledger, Lesson
from jarvis_brain.memory import MemoryStore
from jarvis_brain.policy import Policy, Risk
from jarvis_brain.tools import Broker, Tool

from ..base import Base
from ..fixtures.fakes import FakeEngine, manager


def no_network():
    return mock.patch.object(socket, "socket", side_effect=AssertionError("network used"))


class Security(Base):
    def broker(self, risk=Risk.LOW):
        self.calls = []
        broker = Broker(Policy())
        broker.register(Tool("file.read", {"path": str}, lambda path: self.calls.append(path),
                             risk, path_args=frozenset({"path"})))
        return broker

    def test_p1_t35(self):
        with no_network():
            response = Brain(manager(self.root)).handle({"text": "tell a story"})
        self.assertEqual(response.text, "abc")

    def test_p1_t36(self):
        forbidden = (
            "socket", "urllib", "http", "requests", "httpx", "aiohttp",
            "urllib3", "openai", "google.generativeai", "google.genai",
        )
        package_root = Path(jarvis_brain.__file__).parent
        for path in package_root.rglob("*.py"):
            tree = ast.parse(path.read_text("utf-8"), filename=str(path))
            for node in ast.walk(tree):
                imported = []
                if isinstance(node, ast.Import):
                    imported.extend(alias.name for alias in node.names)
                elif isinstance(node, ast.ImportFrom) and node.module:
                    imported.append(node.module)
                for module in imported:
                    if any(module == name or module.startswith(name + ".") for name in forbidden):
                        self.fail(f"network-capable import {module!r} in {path.relative_to(package_root)}")

    def test_p1_t37(self):
        with no_network() as sock:
            response = Brain(manager(self.root, FakeEngine(fail=("cpu",)))).handle({"text": "story"})
        self.assertEqual(response.code, "BACKEND_UNAVAILABLE")
        sock.assert_not_called()

    def test_p1_t38(self):
        self.broker().call("file.read", {"path": "a.txt"})
        self.assertEqual(self.calls, ["a.txt"])
        with self.assertRaises(ValueError):
            Broker(Policy()).register(Tool("Bad Id", {}, print))

    def test_p1_t39(self):
        self.code("UNKNOWN_TOOL", self.broker().call, "shell.run", {})

    def test_p1_t40(self):
        broker = self.broker(Risk.HIGH)
        self.code("POLICY_DENIED", broker.call, "file.read", {"path": "a"})
        self.code("POLICY_DENIED", broker.call, "file.read", {"path": "a"}, "yes")
        broker.call("file.read", {"path": "a"}, approved=True)
        self.assertEqual(self.calls, ["a"])

    def test_p1_t41(self):
        for args in ({}, {"path": 1}, {"path": "a", "x": 1}):
            self.code("INVALID_ARGUMENTS", self.broker().call, "file.read", args)

    def test_p1_t42(self):
        for path in ("../x", "a/../../x", "/etc/passwd", "..\\x", "C:\\x", "~/x"):
            self.code("INVALID_ARGUMENTS", self.broker().call, "file.read", {"path": path})

    def test_p1_t43(self):
        engine = FakeEngine(chunks=("rm -rf /",))
        with mock.patch.object(os, "system") as system, mock.patch.object(subprocess, "Popen") as popen:
            self.assertEqual(Brain(manager(self.root, engine)).handle({"text": "story"}).text, "rm -rf /")
        system.assert_not_called()
        popen.assert_not_called()

    def test_p1_t44(self):
        context = ContextManager()
        context.add(Item("1", "secret diary", "user"))
        self.assertEqual(context.select("diary"), [])
        self.assertEqual(len(context.select("diary", Privacy.PERSONAL)), 1)
        with self.assertLogs("jarvis_brain", logging.WARNING) as logs:
            Brain().handle({"text": "secret diary"})
        self.assertNotIn("diary", "".join(logs.output))

    def test_p1_t45(self):
        store = MemoryStore()
        for kwargs in (dict(source="x", purpose="p"), dict(source="user_stated", purpose=""),
                       dict(source="user_stated", purpose="p", ttl_s=-1),
                       dict(source="user_stated", purpose="p", privacy=Privacy.SENSITIVE)):
            self.code("MEMORY_REJECTED", store.admit, "fact", **kwargs)

    def test_p1_t46(self):
        # Admission boundary only: Brain has no memory adapter yet.
        store = MemoryStore()
        self.code("MEMORY_REJECTED", store.admit, "guess", "model_output", "p")
        self.assertEqual(store.records, {})

    def test_p1_t47(self):
        store = MemoryStore(self.root / "mem.json")
        old = store.admit("colour red", "user_stated", "pref")
        new = store.correct(old, "colour blue")
        record = MemoryStore(store.path).records[new]
        self.assertEqual((record.source, record.corrects), ("user_correction", old))
        self.assertEqual([r.record_id for r in store.search("colour")], [new])

    def test_p1_t48(self):
        store = MemoryStore(self.root / "mem.json")
        old = store.admit("colour red", "user_stated", "pref")
        new = store.correct(old, "colour blue")
        store.delete(new)
        self.assertEqual((store.records, store.index, MemoryStore(store.path).records), ({}, {}, {}))

    def test_p1_t49(self):
        lesson = Lesson("L1", "t", "p", "c", "s", "a", "v1", (), "", 0.5, "owner")
        self.code("NO_EVIDENCE", Ledger().admit, lesson)

    def test_p1_t50(self):
        # Repeat complete deterministic brain, tool and memory contracts 50 times.
        for _ in range(50):
            engine = FakeEngine()
            brain = Brain(manager(self.root, engine))
            self.assertEqual(brain.handle({"text": "help"}).status.value, "ok")
            self.assertEqual(brain.handle({"text": "tell a story"}).text, "abc")
            self.assertEqual(engine.loads, ["cpu"])

            broker = self.broker()
            broker.call("file.read", {"path": "repeat.txt"})
            self.assertEqual(self.calls, ["repeat.txt"])

            store = MemoryStore()
            original = store.admit("colour red", "user_stated", "preference")
            corrected = store.correct(original, "colour blue")
            self.assertEqual([r.record_id for r in store.search("colour")], [corrected])
            store.delete(corrected)
            self.assertEqual(store.records, {})
