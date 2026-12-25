import logging
import tempfile
import unittest
from pathlib import Path

from jarvis_brain.contracts import BrainError

logging.getLogger("jarvis_brain").addHandler(logging.NullHandler())
logging.getLogger("jarvis_brain").propagate = False


class Base(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)

    def code(self, expected, fn, *args, **kwargs):
        with self.assertRaises(BrainError) as ctx:
            fn(*args, **kwargs)
        self.assertEqual(ctx.exception.code.value, expected)
