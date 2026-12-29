#!/usr/bin/env python3
"""Measure the captured screenshots instead of trusting that they exist.

The QA run asserts that a file is present and non-trivial in size. That cannot
tell a clipped button from a fine one, nor an invisible wordmark from a rendered
one - both are just "a PNG with content". This reads the pixels back and reports
the numbers a reviewer would look at:

  * the frame is the size the display configuration asked for;
  * the frame is not a flat colour (a blank or a crash dialog);
  * login: the left and right content margin, in dp - the tablet clipping was a
    margin of 0 px where the phones had ~48;
  * splash: gold pixels for HAX and light pixels for ANOY, and the vertical gap
    between the two bands - HAX was hidden by android:alpha="0" while the group
    faded, which no byte count can see.

Usage:  python3 xlox/scripts/review_shots.py [--root xlox/docs/ui-redesign-review]
"""

from __future__ import annotations

import argparse
import os
import sys

try:
    from PIL import Image
except ImportError:  # pragma: no cover
    print("FAIL: pillow is required (pip install pillow)")
    sys.exit(1)

# size_pass label -> (pixels wide, pixels tall, dpi). One design unit is one dp
# at the reference width, so px / (dpi / 160) = dp.
CONFIGS = {
    "360": (720, 1440, 320),
    "390": (780, 1560, 320),
    "412": (824, 1648, 320),
    "tablet": (1600, 2560, 320),
}
SCREENS = ("splash", "login", "home", "settings", "gate")

# The canvas is #0B0B0D-ish; anything clearly brighter is content.
BRIGHT = 60
# HAX gold, #FFBC49, with tolerance for the emulator's colour conversion.
GOLD = (255, 188, 73)
GOLD_TOLERANCE = 70


def is_gold(pixel) -> bool:
    r, g, b = pixel[0], pixel[1], pixel[2]
    return (abs(r - GOLD[0]) < GOLD_TOLERANCE
            and abs(g - GOLD[1]) < GOLD_TOLERANCE
            and abs(b - GOLD[2]) < GOLD_TOLERANCE
            and r > b + 60)


def content_columns(image) -> tuple[int, int]:
    """Leftmost and rightmost column holding anything brighter than the canvas."""
    grey = image.convert("L")
    width, height = grey.size
    # Skip the status bar and the navigation bar: those are system chrome, and
    # counting them would hide a clipped content edge.
    top = int(height * 0.06)
    bottom = int(height * 0.92)
    left, right = width, -1
    for x in range(width):
        column = grey.crop((x, top, x + 1, bottom))
        if column.getextrema()[1] > BRIGHT:
            if left == width:
                left = x
            right = x
    return left, right


def gold_bands(image) -> list[tuple[int, int]]:
    """Contiguous row ranges that contain gold pixels."""
    pixels = image.convert("RGB").load()
    width, height = image.size
    rows = []
    for y in range(height):
        if any(is_gold(pixels[x, y]) for x in range(0, width, 2)):
            rows.append(y)
    if not rows:
        return []
    bands = []
    start = previous = rows[0]
    for row in rows[1:]:
        if row - previous > 4:
            bands.append((start, previous))
            start = row
        previous = row
    bands.append((start, previous))
    return bands


def review(root: str) -> int:
    problems = 0
    for label, (want_w, want_h, dpi) in CONFIGS.items():
        dp_per_px = 160.0 / dpi
        folder = os.path.join(root, label)
        for screen in SCREENS:
            path = os.path.join(folder, f"{screen}_{label}.png")
            if not os.path.exists(path):
                print(f"FAIL  {screen}_{label}: missing")
                problems += 1
                continue
            image = Image.open(path).convert("RGB")
            width, height = image.size
            notes = [f"{width}x{height}"]
            if (width, height) != (want_w, want_h):
                print(f"FAIL  {screen}_{label}: {width}x{height}, expected {want_w}x{want_h}")
                problems += 1
                continue
            grey = image.convert("L")
            lo, hi = grey.getextrema()
            if hi - lo < 12:
                print(f"FAIL  {screen}_{label}: flat frame (grey range {lo}..{hi})")
                problems += 1
                continue
            notes.append(f"range {lo}..{hi}")

            if screen == "login":
                left, right = content_columns(image)
                if right < 0:
                    print(f"FAIL  {screen}_{label}: no content found")
                    problems += 1
                    continue
                margin_l = left * dp_per_px
                margin_r = (width - 1 - right) * dp_per_px
                notes.append(f"margin L {margin_l:.0f}dp R {margin_r:.0f}dp")
                # The tablet bug was a 0 px margin: Continue and Telegram were
                # measured against their own child and squeezed to nothing.
                if margin_l < 8 or margin_r < 8:
                    print(f"FAIL  {screen}_{label}: content touches the edge "
                          f"(L {margin_l:.0f}dp R {margin_r:.0f}dp)")
                    problems += 1
                    continue

            if screen == "splash":
                bands = gold_bands(image)
                gold_px = sum(1 for _ in bands)
                notes.append(f"gold bands {bands}")
                if not bands:
                    print(f"FAIL  {screen}_{label}: no gold HAX band - the wordmark "
                          f"did not render")
                    problems += 1
                    continue
                # HAX is the lower gold band. ANOY must overlap its rows on the left.
                pixels = image.convert("RGB").load()
                first, last = bands[-1]
                overlap = 0
                for y in range(first, last + 1):
                    gold = next((x for x in range(width) if is_gold(pixels[x, y])), width)
                    if gold < width and any(min(pixels[x, y]) > 185 for x in range(gold)):
                        overlap += 1
                notes.append(f"ANOY and HAX share {overlap} rows")
                if len(bands) < 2 or overlap < max(4, (last - first + 1) * 0.65):
                    print(f"FAIL  {screen}_{label}: missing mark or misaligned wordmark")
                    problems += 1
                    continue

            print(f"PASS  {screen}_{label}: " + ", ".join(notes))

    print()
    print(f"{'FAIL' if problems else 'PASS'}: {problems} problem(s)")
    return 1 if problems else 0


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", default="xlox/docs/ui-redesign-review")
    return review(parser.parse_args().root)


if __name__ == "__main__":
    sys.exit(main())
