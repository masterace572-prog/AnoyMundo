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


# A positional parameter past $1 written bare is an unbound variable under
# `set -u`, and the shell aborts the whole script at that line. In a 30-minute
# capture run that loses every frame after it, so a call site that passes fewer
# arguments than the function dereferences is checked here.
FUNC_DEF = re.compile(r"^\s*([A-Za-z_][A-Za-z0-9_]*)\(\)\s*\{")
# ${3:-x}, ${3:?x} and ${3-x} supply a default and are safe.
SAFE_PARAM = re.compile(r"\$\{[2-9][:?]?[-}]")
BARE_PARAM = re.compile(r"(?<![\w$])\$\{?([2-9])\}?")


def strip_comment(line: str) -> str:
    """Drop a trailing # comment, ignoring # inside quotes."""
    quote = None
    for index, char in enumerate(line):
        if char in "\"'":
            if quote is None:
                quote = char
            elif quote == char:
                quote = None
        elif char == "#" and quote is None and (index == 0 or line[index - 1] in " \t"):
            return line[:index]
    return line


def function_bodies(lines):
    """Yield (name, body_lines) for every shell function in a script."""
    current = None
    depth = 0
    for line in lines:
        match = FUNC_DEF.match(line)
        if match and current is None:
            current = (match.group(1), [])
            depth = line.count("{") - line.count("}")
            continue
        if current is None:
            continue
        current[1].append(line)
        depth += line.count("{") - line.count("}")
        if depth <= 0:
            yield current
            current = None


def check_unbound_positionals(path: str) -> list[str]:
    with open(path, encoding="utf-8") as handle:
        lines = handle.readlines()

    bodies = dict(function_bodies(lines))
    # Highest positional each function dereferences without a default.
    needed = {}
    for name, body in bodies.items():
        text = "\n".join(strip_comment(line) for line in body)
        text = SAFE_PARAM.sub("", text)
        params = [int(m.group(1)) for m in BARE_PARAM.finditer(text)]
        if params:
            needed[name] = max(params)

    problems = []
    for number, raw in enumerate(lines, start=1):
        line = strip_comment(raw).strip()
        if not line or line.startswith("if ") or line.startswith("while "):
            continue
        words = line.split()
        name = words[0]
        if name not in needed or name in bodies and line.startswith(name + "()"):
            continue
        if line.startswith(name + "("):
            continue
        # Only count a call when the line starts with the function name and is
        # not itself a definition, an assignment or a keyword.
        supplied = len(words) - 1
        if supplied < needed[name]:
            problems.append(
                f"{path}:{number}: `{name}` dereferences ${needed[name]} but is "
                f"called with {supplied} argument(s) under set -u"
            )
    return problems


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

    # The capture script runs under `set -eu` for half an hour; an unbound
    # positional parameter aborts it and loses every later frame.
    capture = os.path.join(args.root, "xlox", "scripts", "ui_screenshots.sh")
    unbound = check_unbound_positionals(capture) if os.path.exists(capture) else []

    if failures or unbound:
        for problem in unbound:
            print(f"FAIL: {problem}")
        print(f"\n{failures} of {checked} run blocks are not valid bash"
              f"{f', {len(unbound)} unbound positionals' if unbound else ''}")
        return 1
    print(f"PASS: {checked} run blocks in {len(files)} workflows are valid bash")
    return 0


if __name__ == "__main__":
    sys.exit(main())
