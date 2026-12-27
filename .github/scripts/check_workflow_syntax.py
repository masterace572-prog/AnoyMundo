#!/usr/bin/env python3
"""Every `run:` block in the workflows must be valid bash.

The UI QA job costs ~30 minutes of emulator time, so a publish step that dies on
a bash syntax error wastes the whole run: the screenshots are captured and the
validator passes, and then the last step fails before anything reaches the
review folder. That happened for real - a multi-line `for x in a b\\n c d; do`
list is a syntax error in bash, because a YAML block scalar keeps the newline.

This gate runs `bash -n` on every `run:` block, so the failure is caught in the
first minute instead of the last.

The blocks are found with a line scanner rather than a YAML parser on purpose:
the runner's Python is externally managed, so `pip install pyyaml` fails there
and a dependency would make this gate the thing that breaks the build. Workflow
files are machine-written and consistently indented, which is all the scanner
needs.

Usage:  python3 .github/scripts/check_workflow_syntax.py [--root .]
"""

from __future__ import annotations

import argparse
import glob
import os
import re
import subprocess
import sys

# `run:` is usually its own key, but a one-step job writes `- run: |` on the
# same line as the list dash, so the dash has to be allowed for.
BLOCK_START = re.compile(r"^(\s*)(?:-\s+)?run:\s*\|[+-]?\s*$")
SINGLE_LINE = re.compile(r"^\s*(?:-\s+)?run:\s*(.+?)\s*$")


def iter_run_scripts(lines):
    """Yield (line_number, script) for every `run:` in a workflow file."""
    index = 0
    total = len(lines)
    while index < total:
        line = lines[index].rstrip("\n")

        match = BLOCK_START.match(line)
        if match:
            # Indentation is measured from where the key itself starts, so a
            # `- run: |` line counts the dash as part of the key column.
            key_indent = line.index("run:")
            start = index + 1
            index += 1
            block = []
            while index < total:
                current = lines[index].rstrip("\n")
                if not current.strip():
                    block.append("")
                    index += 1
                    continue
                indent = len(current) - len(current.lstrip())
                if indent <= key_indent:
                    break
                block.append(current)
                index += 1
            # A YAML block scalar strips the indentation of its first line.
            base = min(
                (len(b) - len(b.lstrip()) for b in block if b.strip()),
                default=0,
            )
            script = "\n".join(b[base:] if b.strip() else "" for b in block)
            yield start + 1, script
            continue

        single = SINGLE_LINE.match(line)
        if single and not single.group(1).startswith("|"):
            yield index + 1, single.group(1)
        index += 1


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
        with open(path, encoding="utf-8") as handle:
            lines = handle.readlines()

        for line_number, script in iter_run_scripts(lines):
            checked += 1
            result = subprocess.run(
                ["bash", "-n"], input=script, text=True, capture_output=True
            )
            if result.returncode != 0:
                failures += 1
                detail = (result.stderr or "").strip().splitlines()
                first = detail[0] if detail else "bash -n failed"
                print(f"FAIL: {path}:{line_number}: {first}")

    if failures:
        print(f"\n{failures} of {checked} run blocks are not valid bash")
        return 1
    print(f"PASS: {checked} run blocks in {len(files)} workflows are valid bash")
    return 0


if __name__ == "__main__":
    sys.exit(main())
