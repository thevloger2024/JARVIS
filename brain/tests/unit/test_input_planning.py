import shutil
import subprocess
import sys
import threading
from pathlib import Path

from jarvis_brain import Brain
from jarvis_brain.input import parse_request
from jarvis_brain.language import detect
from jarvis_brain.planning import CancelToken, Checkpoint, Executor, Task, TaskGraph, route

from ..base import Base

SRC = Path(__file__).resolve().parents[2]


class InputPlanning(Base):
    def test_p1_t01(self):
        shutil.copytree(SRC / "jarvis_brain", self.root / "jarvis_brain",
                        ignore=shutil.ignore_patterns("__pycache__"))
        subprocess.run([sys.executable, "-c", "import jarvis_brain"], cwd=self.root, check=True)

    def test_p1_t02(self):
        brain = Brain()
        self.assertEqual(brain.health()["model"], "UNAVAILABLE")
        self.assertEqual(brain.handle({"text": "write a poem"}).code, "MODEL_UNAVAILABLE")

    def test_p1_t03(self):
        for bad in (None, {}, {"text": 1}, {"text": "a", "x": 1}, "a"):
            self.code("INVALID_INPUT", parse_request, bad)

    def test_p1_t04(self):
        self.assertEqual(parse_request({"text": "मुझे समय बताओ"}).original, "मुझे समय बताओ")

    def test_p1_t05(self):
        text = "मेरा phone का status बताओ"
        self.assertEqual(parse_request({"text": text}).normalized, text)
        self.assertEqual(detect(text).label, "mixed")

    def test_p1_t06(self):
        text = "  Mera  status show karo "
        request = parse_request({"text": text})
        self.assertEqual((request.original, request.normalized), (text, "Mera status show karo"))
        self.assertEqual(detect(text).label, "hinglish")

    def test_p1_t07(self):
        self.code("INVALID_INPUT", parse_request, {"text": "  "})

    def test_p1_t08(self):
        self.code("INPUT_TOO_LONG", parse_request, {"text": "a" * 8001})

    def test_p1_t09(self):
        self.assertEqual(route("What time is it?"), "time.now")
        self.assertEqual(route("समय"), "time.now")

    def test_p1_t10(self):
        self.assertIsNone(route("delete everything"))
        self.assertIsNone(route("helpful story"))

    def test_p1_t11(self):
        graph = TaskGraph([Task("b", "x", ("a",)), Task("a", "x")])
        self.assertEqual(graph.order, ["a", "b"])
        self.code("INVALID_GRAPH", TaskGraph, [Task(str(i), "x") for i in range(33)])

    def test_p1_t12(self):
        self.code("INVALID_GRAPH", TaskGraph, [Task("a", "x", ("b",)), Task("b", "x", ("a",))])

    def test_p1_t13(self):
        def fail():
            raise RuntimeError
        ex = Executor()
        self.code("TASK_FAILED", ex.run, TaskGraph([Task("a", "x")]), {"x": fail})
        self.assertEqual(ex.attempts["a"], 3)

    def test_p1_t14(self):
        token, release = CancelToken(), threading.Event()
        self.addCleanup(release.set)
        threading.Timer(0.05, token.cancel).start()
        self.code("CANCELLED", Executor().run, TaskGraph([Task("a", "x")]), {"x": release.wait}, token)

    def test_p1_t15(self):
        self.assertEqual(Checkpoint("f", ["b", "a"]).dumps(), Checkpoint("f", ["a", "b"]).dumps())

    def test_p1_t16(self):
        graph = TaskGraph([Task("a", "x")])
        raw = Checkpoint(graph.fingerprint, ["a"]).dumps()
        self.assertEqual(Checkpoint.resume(raw, graph).completed, ["a"])
        for other in (TaskGraph([Task("a", "y")]), TaskGraph([Task("z", "x")])):
            self.code("INCOMPATIBLE_CHECKPOINT", Checkpoint.resume, raw, other)
        self.code("INCOMPATIBLE_CHECKPOINT", Checkpoint.resume, "{", graph)
