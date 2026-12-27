#!/usr/bin/env python3
"""Every `run:` block in the workflows must be valid bash.

The UI QA job costs ~30 minutes of emulator time, so a publish step that dies on
a bash syntax error wastes the whole run: the screenshots are captured and the
validator passes, and then the last step fails before anything reaches the
review folder. That happened for real - a multi-line `for x in a b\\n c d; do`
list is a syntax error in bash, because a YAML block scalar keeps the newline.

This gate parses the YAML and runs `bash -n` on each `run:` block, so the
failure is caught in the first minute instead of the last.

Usage:  python3 .github/scripts/check_workflow_syntax.py [--root .]
"""

from __future__ import annotations

import argparse
import glob
import os
import subprocess
import sys

try:
    import yaml
except ImportError:  # pragma: no cover - the gate installs it in CI
    print("FAIL: pyyaml is required (pip install pyyaml)")
    sys.exit(1)


def run_blocks(node, path=""):
    """Yield (location, script) for every `run:` in a workflow document."""
    if isinstance(node, dict):
        for key, value in node.items():
            if key == "run" and isinstance(value, str):
                yield f"{path}/run", value
            else:
                yield from run_blocks(value, f"{path}/{key}")
    elif isinstance(node, list):
        for index, value in enumerate(node):
            yield from run_blocks(value, f"{path}[{index}]")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", default=".")
    args = parser.parse_args()

    pattern = os.path.join(args.root, ".github", "workflows", "*.y*ml")
    files = sorted(glob.glob(pattern))
    if not files:
        print("FAIL: no workflow files found")
        return 1

    failures = 0
    checked = 0
    for path in files:
        try:
            with open(path, encoding="utf-8") as handle:
                doc = yaml.safe_load(handle)
        except yaml.YAMLError as exc:
            print(f"FAIL: {path} is not valid YAML: {exc}")
            failures += 1
            continue

        for location, script in run_blocks(doc):
            checked += 1
            result = subprocess.run(
                ["bash", "-n"], input=script, text=True, capture_output=True
            )
            if result.returncode != 0:
                failures += 1
                first = (result.stderr or "").strip().splitlines()
                detail = first[0] if first else "bash -n failed"
                print(f"FAIL: {path}{location}: {detail}")

    if failures:
        print(f"\n{failures} of {checked} run blocks are not valid bash")
        return 1
    print(f"PASS: {checked} run blocks in {len(files)} workflows are valid bash")
    return 0


if __name__ == "__main__":
    sys.exit(main())
