"""The cells of the mod, one per Minecraft version and loader, and what every test script shares."""
import pathlib
import time

ROOT = pathlib.Path(__file__).resolve().parents[2]


def all_cells():
    return sorted(f"{f.parts[-3]}-{f.parts[-2]}" for f in (ROOT / "versions").glob("*/*/gradle.properties"))


def properties(cell):
    lines = (ROOT / "versions" / cell.replace("-", "/", 1) / "gradle.properties").read_text().splitlines()
    return dict(line.split("=", 1) for line in lines if "=" in line)


def built_jar(cell):
    lines = (ROOT / "gradle.properties").read_text().splitlines()
    version = next(line.split("=", 1)[1].strip() for line in lines if line.startswith("mod_version="))
    return ROOT / "build/jars" / f"custom_clear_lag-{cell}-{version}.jar"


def until(condition, seconds=10):
    """Waits for the condition. A file still being written, or not there yet, only means "not yet"."""
    end = time.time() + seconds
    while time.time() < end:
        try:
            if condition():
                return True
        except (OSError, ValueError, KeyError):
            pass
        time.sleep(0.2)
    return False


def report(cell, problems):
    print("FAIL" if problems else "OK  ", cell, "; ".join(problems), flush=True)
    return not problems
