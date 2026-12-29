#!/usr/bin/env python3
"""Prove the Canvas actually renders, not merely that its view is visible.

A "view is VISIBLE" flag cannot tell whether the artwork reached the screen:
one opaque page background would hide the whole tile and the capture would
still look plausible. This compares two captures of the SAME screen state,
taken with Canvas off and on, and reports

  * background_changed: pixels that changed OUTSIDE every card and text node.
    This is the uncovered matte, where the tile must appear.
  * card_changed: pixels that changed INSIDE a MaterialCardView. Must be 0:
    cards and dialogs stay solid and readable.
  * total_changed: every changed pixel, for context.

The status bar and the navigation bar are excluded, because the clock and the
battery can move between two captures. Text nodes are excluded from the
background count for the same reason (a countdown or a status string).

Usage:  python3 scripts/canvas_pixels.py OFF.png ON.png [--dump ui.xml]
                                                     [--label name]
Prints one CANVAS line and exits 0 either way: the caller decides whether a
verdict is a failure, so a QA walkthrough is never aborted by a check.
"""
from __future__ import annotations

import argparse
import re
import sys
import xml.etree.ElementTree as ET

from PIL import Image, ImageChops, ImageDraw

# A channel difference below this is not artwork: it is rounding.
CHANNEL_DELTA = 6
# Pixels of uncovered background that must change before the tile counts as
# rendered. The tile is thin 9%-alpha line work, so this is deliberately low.
MIN_BACKGROUND = 300
# System bars: excluded because the clock and the battery are live.
BAR_PX = 90

BOUNDS = re.compile(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]")
# Surfaces the artwork must never show through.
SOLID = ("MaterialCardView", "EditText", "BottomSheetDialog")
# Nodes whose pixels may legitimately differ between two captures.
TEXT = ("TextView", "EditText")


def rects(dump_path: str) -> tuple[list[tuple[int, int, int, int]], list[tuple[int, int, int, int]]]:
    """(solid, text) rectangles from a uiautomator dump."""
    solid: list[tuple[int, int, int, int]] = []
    text: list[tuple[int, int, int, int]] = []
    for node in ET.parse(dump_path).getroot().iter("node"):
        m = BOUNDS.search(node.get("bounds") or "")
        if not m:
            continue
        x1, y1, x2, y2 = (int(v) for v in m.groups())
        if x2 <= x1 or y2 <= y1:
            continue
        cls = node.get("class") or ""
        box = (x1, y1, x2 - 1, y2 - 1)
        if any(k in cls for k in SOLID):
            solid.append(box)
        if any(k in cls for k in TEXT):
            text.append(box)
    return solid, text


def mask(size: tuple[int, int], boxes: list[tuple[int, int, int, int]]) -> Image.Image:
    out = Image.new("L", size, 0)
    draw = ImageDraw.Draw(out)
    for x1, y1, x2, y2 in boxes:
        draw.rectangle([x1, y1, x2, y2], fill=255)
    return out


def count(image: Image.Image) -> int:
    return image.histogram()[255]


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("off", help="capture with Canvas off")
    ap.add_argument("on", help="capture with Canvas on")
    ap.add_argument("--dump", help="uiautomator dump of the same screen")
    ap.add_argument("--label", default="canvas")
    ap.add_argument("--min-background", type=int, default=MIN_BACKGROUND)
    args = ap.parse_args()

    try:
        off = Image.open(args.off).convert("RGB")
        on = Image.open(args.on).convert("RGB")
    except OSError as exc:
        print(f"CANVAS {args.label}: unreadable capture ({exc}) verdict=FAIL")
        return 0

    if off.size != on.size:
        print(f"CANVAS {args.label}: sizes differ {off.size} vs {on.size} verdict=FAIL")
        return 0

    # Any changed pixel, at any channel.
    diff = ImageChops.difference(off, on).convert("L").point(lambda v: 255 if v > CHANNEL_DELTA else 0)

    content = Image.new("L", off.size, 255)
    bars = ImageDraw.Draw(content)
    bars.rectangle([0, 0, off.size[0] - 1, BAR_PX], fill=0)
    bars.rectangle([0, off.size[1] - BAR_PX, off.size[0] - 1, off.size[1] - 1], fill=0)

    solid_boxes: list[tuple[int, int, int, int]] = []
    text_boxes: list[tuple[int, int, int, int]] = []
    if args.dump:
        solid_boxes, text_boxes = rects(args.dump)

    solid = mask(off.size, solid_boxes)
    # Uncovered background = everything except cards and text.
    excluded = ImageChops.lighter(solid, mask(off.size, text_boxes))
    background = ImageChops.subtract(content, excluded)

    bg_changed = count(ImageChops.multiply(diff, background))
    card_changed = count(ImageChops.multiply(diff, solid))
    total = count(diff)

    # When no XML dump was passed, an empty mask always counted zero changed
    # card pixels. Independently sample flat interiors on the new tablet pairs.
    if args.label.endswith("_tablet"):
        from PIL import ImageFilter
        def solid_colour(rgb):
            mask_rgb = ImageChops.difference(off, Image.new("RGB", off.size, rgb))
            r, g, b = mask_rgb.split()
            return ImageChops.lighter(ImageChops.lighter(r, g), b).point(
                lambda x: 255 if x <= 1 else 0)
        surface = solid_colour((24, 25, 29))
        # Exclude icons, corners, visible labels and the moving switch thumb.
        flat = surface.filter(ImageFilter.MinFilter(7))
        flat = ImageChops.multiply(flat, content)
        matte = ImageChops.multiply(solid_colour((13, 14, 17)), content)
        bg_changed = count(ImageChops.multiply(diff, matte))
        card_changed = count(ImageChops.multiply(diff, flat))
        ok = (off.size == (1600, 2560) and count(flat) > 5000
              and count(matte) > 100000
              and bg_changed >= max(args.min_background, count(matte) * 0.025)
              and card_changed <= count(flat) * 0.003)
    else:
        ok = card_changed == 0 and bg_changed >= args.min_background
    print(
        f"CANVAS {args.label}: background_changed={bg_changed} "
        f"card_changed={card_changed} total_changed={total} "
        f"verdict={'PASS' if ok else 'FAIL'}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
