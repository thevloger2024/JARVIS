"""Run all tests and print a Markdown P1 table from actual outcomes."""
import platform
import re
import sys
import unittest


class Result(unittest.TextTestResult):
    outcomes: dict = {}

    def _set(self, test, value):
        match = re.search(r"test_p1_t(\d\d)", test.id())
        if match:
            self.outcomes[f"P1-T{match[1]}"] = value

    def addSuccess(self, test):
        super().addSuccess(test)
        self._set(test, "PASS")

    def addFailure(self, test, err):
        super().addFailure(test, err)
        self._set(test, "FAIL")

    def addError(self, test, err):
        super().addError(test, err)
        self._set(test, "FAIL")

    def addSkip(self, test, reason):
        super().addSkip(test, reason)
        self._set(test, "BLOCKED")

    def addSubTest(self, test, subtest, err):
        super().addSubTest(test, subtest, err)
        if err:
            self._set(test, "FAIL")


suite = unittest.defaultTestLoader.discover("tests", top_level_dir=".")
result = unittest.TextTestRunner(resultclass=Result, verbosity=1).run(suite)
print(f"Environment: Python {platform.python_version()}, {platform.system()} {platform.machine()}")
print("Command: cd brain && python -m tests.run_report\n\n| Test | Result |\n|---|---|")
for n in range(1, 51):
    key = f"P1-T{n:02d}"
    print(f"| {key} | {Result.outcomes.get(key, 'NOT RUN')} |")
sys.exit(not result.wasSuccessful())
