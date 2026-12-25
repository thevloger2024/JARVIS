"""Standard-library host-side contract test; not an Android runtime test."""

import unittest

from jarvis_python_probe import runtime_probe


class RuntimeProbeContractTest(unittest.TestCase):
    def test_runtime_probe_contract(self):
        result = runtime_probe()
        self.assertEqual(result["language"], "Python")
        self.assertTrue(result["implementation"])
        self.assertIsInstance(result["major"], int)
        self.assertIsInstance(result["minor"], int)
        self.assertTrue(result["deterministic_check"])


if __name__ == "__main__":
    unittest.main()
