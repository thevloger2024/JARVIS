"""Minimal standard-library-only runtime probe for the JARVIS Python pack."""


def runtime_probe():
    import platform
    import sys

    return {
        "language": "Python",
        "version": platform.python_version(),
        "implementation": platform.python_implementation(),
        "major": sys.version_info.major,
        "minor": sys.version_info.minor,
        "deterministic_check": (7 * 6) == 42,
    }


def main():
    return runtime_probe()
