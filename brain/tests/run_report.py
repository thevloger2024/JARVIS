"""Run tests and aggregate duplicate P1 identifiers without hiding failures."""
import platform
import re
import sys
import unittest
from collections import defaultdict


class Result(unittest.TextTestResult):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.outcomes: dict[str, list[str]] = defaultdict(list)

    def _set(self, test, value):
        match = re.search(r"test_p1_t(\d\d)", test.id())
        if match:
            self.outcomes[f"P1-T{match[1]}"].append(value)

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

    def outcome_for(self, key: str) -> str:
        values = self.outcomes.get(key, [])
        if not values:
            return "NOT RUN"
        if "FAIL" in values:
            status = "FAIL"
        elif "BLOCKED" in values:
            status = "BLOCKED"
        else:
            status = "PASS"
        if len(values) > 1:
            return f"{status} ({len(values)} test instances)"
        return status


def main() -> int:
    suite = unittest.defaultTestLoader.discover("tests", top_level_dir=".")
    result = unittest.TextTestRunner(resultclass=Result, verbosity=1).run(suite)
    print(f"Environment: Python {platform.python_version()}, {platform.system()} {platform.machine()}")
    print("Command: cd brain && python -m tests.run_report\n\n| Test | Result |\n|---|---|")
    for number in range(1, 51):
        key = f"P1-T{number:02d}"
        print(f"| {key} | {result.outcome_for(key)} |")
    return 0 if result.wasSuccessful() else 1


if __name__ == "__main__":
    raise SystemExit(main())
