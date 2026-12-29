#!/usr/bin/env python3
"""Report visible text that measures almost nothing.

A screenshot's file size says nothing about clipping: a label squeezed to a
few pixels wide still produces a perfectly large PNG. This reads the UI
hierarchy uiautomator dumps and reports every *visible* TextView whose measured
bounds are smaller than a glyph, which is what "clipped text" looks like in
bounds terms.

Usage:  adb shell uiautomator dump ... | python3 scripts/check_clipped.py
        (or: python3 scripts/check_clipped.py dump.xml)
Prints one line per offender, nothing when the screen is clean. Exits 0 either
way: the caller decides whether that is a failure (the harness logs "CLIP").
"""
from __future__ import annotations

import re
import sys

# A glyph needs at least this many pixels in both directions at the smallest
# supported font scale; anything below it cannot be read.
MIN_SIDE = 8

NODE = re.compile(r"<node[^>]*>")
TEXT = re.compile(r' text="([^"]*)"')
BOUNDS = re.compile(r"bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"")


def main() -> int:
    xml = sys.stdin.read() if len(sys.argv) < 2 else open(sys.argv[1], encoding="utf-8").read()
    offenders = []
    for match in NODE.finditer(xml):
        node = match.group(0)
        if 'visible="false"' in node:
            continue
        text = TEXT.search(node)
        if not text or not text.group(1).strip():
            continue
        box = BOUNDS.search(node)
        if not box:
            continue
        x1, y1, x2, y2 = map(int, box.groups())
        if x2 - x1 < MIN_SIDE or y2 - y1 < MIN_SIDE:
            offenders.append("%r %dx%dpx" % (text.group(1)[:24], x2 - x1, y2 - y1))
    if offenders:
        print("; ".join(offenders))
    return 0


if __name__ == "__main__":
    sys.exit(main())
