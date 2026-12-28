#!/usr/bin/env python3
"""Static checks for the Android UI (2.1 brief, updated for the 2.3.0 spec).

Runs on a plain checkout (no Android SDK needed). Exits non-zero when a gate
fails and prints a PASS/FAIL line for every gate.

Gates
  1. Every resource referenced from Java / XML exists.
  2. Format strings get the right number of arguments in getString().
  3. Shared/Anoy UI stays wordmark-only: no ic_anoy / logo images or bitmap
     resources except the two bundled game icons. Kenny-only launcher/splash
     artwork has a separate, exact 20-file bitmap allowlist (owner request).
  4. Colours only come from the palette in values/colors.xml.
  5. Text never gets a filled background (2.3.0: no chips at all; only the
     danger error block and the hairline help circle, which are controls).
  6. Window and screens use the V3 canvas, primary text is off-white #F8F8FA,
     primary buttons are amber with the 14 dp radius.
  7. Layouts contain no hardcoded user-visible text or raw text sizes.
  8. Brief rules: no purple / teal / bg_tile_*, no emoji, no default spinner,
     no Toast, no dynamic colour; Material / splashscreen / Lottie present at
     minSdk-21-compatible versions; FacebookActivity / designsystem stay gone.
  9. Lottie files: 60 fps, under 60 KB, provenance + licences in assets/licenses.
 10. Every MaterialButton uses an Anoy button style.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path
from xml.dom import minidom

ROOT = Path(__file__).resolve().parents[1]  # xlox/
APP = ROOT / "app"
MAIN = APP / "src/main"
RES = MAIN / "res"
JAVA = MAIN / "java"

failures: list[str] = []
checks = 0


def gate(name: str, problems: list[str]) -> None:
    global checks
    checks += 1
    if problems:
        failures.append(name)
        print(f"FAIL  {name}")
        for p in problems[:25]:
            print(f"        - {p}")
        if len(problems) > 25:
            print(f"        ... and {len(problems) - 25} more")
    else:
        print(f"PASS  {name}")


def rel(p: Path) -> str:
    return str(p.relative_to(ROOT))


xml_files = sorted(RES.rglob("*.xml")) + [MAIN / "AndroidManifest.xml"]
java_files = sorted(JAVA.rglob("*.java"))
layouts = sorted(RES.glob("layout*/*.xml"))

# ---------------------------------------------------------------- inventory
defined: dict[str, set[str]] = {}
strings: dict[str, str] = {}
palette: dict[str, str] = {}


def define(kind: str, name: str) -> None:
    defined.setdefault(kind, set()).add(name)


parse_errors = []
for f in sorted(RES.glob("values*/*.xml")):
    try:
        doc = minidom.parse(str(f))
    except Exception as exc:  # noqa: BLE001
        parse_errors.append(f"{rel(f)}: {exc}")
        continue
    for node in doc.documentElement.childNodes:
        if node.nodeType != node.ELEMENT_NODE:
            continue
        kind = node.tagName
        name = node.getAttribute("name")
        if kind == "item":
            kind = node.getAttribute("type")
        if kind == "string":
            strings[name] = "".join(c.toxml() for c in node.childNodes)
        if kind == "color" and f.parent.name == "values":
            palette[name] = "".join(c.toxml() for c in node.childNodes).strip()
        define(kind, name)
for d in RES.iterdir():
    kind = d.name.split("-")[0]
    if kind == "values" or not d.is_dir():
        continue
    for f in d.iterdir():
        define(kind, f.stem)
for f in layouts:
    for m in re.finditer(r"@\+id/(\w+)", f.read_text()):
        define("id", m.group(1))

for f in xml_files:
    try:
        minidom.parse(str(f))
    except Exception as exc:  # noqa: BLE001
        parse_errors.append(f"{rel(f)}: {exc}")
gate("All XML files are well-formed", parse_errors)

# ------------------------------------------------------- 1. references exist
missing = []
for f in java_files:
    for m in re.finditer(r"(?<![\w.])R\.(\w+)\.(\w+)", f.read_text()):
        kind, name = m.groups()
        pool = defined.get(kind, set())
        if kind == "style":
            pool = {n.replace(".", "_") for n in pool}
        if kind != "styleable" and name not in pool:
            missing.append(f"{rel(f)}: R.{kind}.{name}")
for f in xml_files:
    for m in re.finditer(r'"@(\w+)/([\w.]+)"', f.read_text()):
        kind, name = m.groups()
        if kind in ("android", "tools"):
            continue
        if name not in defined.get(kind, set()):
            missing.append(f"{rel(f)}: @{kind}/{name}")
for f in sorted(RES.glob("values*/styles.xml")):
    for m in re.finditer(r'<style name="([\w.]+)"(?: parent="([^"]*)")?', f.read_text()):
        name, parent = m.groups()
        if parent is None and "." in name and name.rsplit(".", 1)[0] not in defined.get("style", set()):
            missing.append(f"{rel(f)}: implicit parent of {name}")
gate("Every referenced resource exists", missing)

# ---------------------------------------------------- 2. format arguments


def needed_args(text: str) -> int:
    positional = re.findall(r"%(\d+)\$", text)
    if positional:
        return max(int(x) for x in positional)
    return len(re.findall(r"%(?!%)[-#+ 0,(]*\d*(?:\.\d+)?[sdfx]", text))


def call_args(src: str, start: int) -> int:
    depth, count, i = 1, 1, start
    while i < len(src) and depth:
        c = src[i]
        if c == '"':
            i += 1
            while src[i] != '"':
                i += 2 if src[i] == "\\" else 1
        elif c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        elif c == "," and depth == 1:
            count += 1
        i += 1
    return count


arg_problems = []
for f in java_files:
    src = f.read_text()
    for m in re.finditer(r"getString\(\s*R\.string\.(\w+)\s*([,)])", src):
        name = m.group(1)
        if name not in strings:
            continue
        got = call_args(src, m.end()) if m.group(2) == "," else 0
        need = needed_args(strings[name])
        if got != need:
            arg_problems.append(f"{rel(f)}: {name} needs {need} args, got {got}")
gate("Format strings receive the right number of arguments", arg_problems)

# ------------------------------------------------- 2b. vector paths parse
bad_paths = []
for f in xml_files:
    src = f.read_text()
    if "<vector" not in src:
        continue
    for m in re.finditer(r'android:pathData="([^"]*)"', src):
        d = m.group(1)
        if re.search(r"NaN|undefined|Infinity", d) or not re.match(r"^\s*[Mm]", d):
            bad_paths.append(f"{rel(f)}: {d[:60]}")
        # Lint's InvalidVectorPath check rejects a number written with a leading
        # dot (".2"): it crashes on some pre-Marshmallow devices. Approved SVG
        # path data copied verbatim often carries them, so write 0.2 instead.
        if re.search(r"(?<![0-9])\.[0-9]", d):
            bad_paths.append(f"{rel(f)}: path data uses a leading-dot number: {d[:60]}")
# Every command must be followed by the right number of numbers, parsed the
# way android.util.PathParser parses them: whitespace and commas separate, a
# letter starts its own token, and a '-' or '+' only starts a new number after
# a digit or a '.'. Compact SVG arc data breaks that last rule: a browser reads
# "a4 4 0 014-4" as rx=4 ry=4 rot=0 large=0 sweep=1 x=4 y=-4, but PathParser
# reads "014" as one number and throws
# "a needs to be followed by a multiple of 7 floats" while the drawable is
# inflated, which crashes the app on the screen that shows it. Write the arc
# flags and coordinates out separately ("a4 4 0 0 1 4 -4").
PATH_ARITY = {"M": 2, "m": 2, "L": 2, "l": 2, "H": 1, "h": 1, "V": 1, "v": 1,
              "C": 6, "c": 6, "S": 4, "s": 4, "Q": 4, "q": 4, "T": 2, "t": 2,
              "A": 7, "a": 7, "Z": 0, "z": 0}


def path_tokens(d):
    out, cur = [], ""

    def flush():
        nonlocal cur
        if cur:
            out.append(cur)
            cur = ""

    for ch in d:
        if ch in " \t\r\n,":
            flush()
        elif ch.isalpha():
            flush()
            cur = ch
        elif cur and cur[-1].isalpha():
            flush()
            cur = ch
        elif ch in "-+" and cur and (cur[-1].isdigit() or cur[-1] == "."):
            flush()
            cur = ch
        else:
            cur += ch
    flush()
    return out


def path_problems(d):
    toks = path_tokens(d)
    i, cmd, problems = 0, None, []
    while i < len(toks):
        t = toks[i]
        if re.fullmatch(r"[A-Za-z]", t):
            if t not in PATH_ARITY:
                return ["unknown path command %r" % t]
            cmd = t
            i += 1
            if cmd in "Zz":
                continue
        if cmd is None:
            return ["number %r before any path command" % t]
        need = PATH_ARITY[cmd]
        group = toks[i:i + need]
        if len(group) < need:
            return ["%s needs %d numbers, found %d (%s)"
                    % (cmd, need, len(group), " ".join(toks[i:]))]
        for g in group:
            try:
                float(g)
            except ValueError:
                return ["%s: %r is not a number" % (cmd, g)]
        i += need
        if cmd in "Mm":  # a moveto is followed by implicit linetos
            cmd = "l" if cmd == "m" else "L"
    return problems


for f in xml_files:
    src = f.read_text()
    if "<vector" not in src:
        continue
    for m in re.finditer(r'android:pathData="([^"]*)"', src):
        for problem in path_problems(m.group(1)):
            bad_paths.append("%s: %s" % (rel(f), problem))

gate("Vector drawables have valid path data", bad_paths)

# ----------------------------------- 2c. layout attributes that crash at inflation
from xml.dom import minidom as _md
crashy = []
for f in xml_files:
    if "/layout" not in str(f):
        continue
    def walk(node):
        for c in node.childNodes:
            if c.nodeType != c.ELEMENT_NODE:
                continue
            if (c.getAttribute("android:ellipsize") in ("middle", "start")
                    and c.getAttribute("android:maxLines") == "1"):
                crashy.append(f"{rel(f)}: use singleLine=true, not maxLines=1, with middle/start ellipsize")
            if c.getAttribute("android:addStatesFromChildren") == "true":
                for k in c.getElementsByTagName("*"):
                    if k.getAttribute("android:duplicateParentState") == "true":
                        crashy.append(f"{rel(f)}: addStatesFromChildren parent with duplicateParentState child")
            walk(c)
    walk(_md.parse(str(f)))
gate("No layout attribute combinations that crash on inflation", crashy)

# ------------------------------- 2d. float attributes must not take a dimension
# pivotX/pivotY and the scale/rotation/alpha family are float attributes: AAPT
# rejects "0dp" with "'0dp' is incompatible with attribute pivotX (attr)
# float|fraction" and the whole resource link fails before any Java compiles.
# That reads as a ~15s build failure with no compiler error, which is exactly
# how this slipped through: a dimension that looks harmless next to its
# dimension-typed siblings. Only whole numbers, decimals, fractions and
# resource references are legal here.
FLOAT_ATTRS = ("pivotX", "pivotY", "scaleX", "scaleY", "rotation", "rotationX",
               "rotationY", "translationX", "translationY", "alpha", "cameraDistance",
               "stateListAnimator")
DIM_RE = re.compile(r"^-?\d+(\.\d+)?(px|dp|dip|sp|pt|in|mm)$")
float_dims = []
for f in xml_files:
    if "/layout" not in str(f) and "/drawable" not in str(f):
        continue
    for m in re.finditer(r'android:(' + "|".join(FLOAT_ATTRS) + r')="([^"]*)"', f.read_text()):
        if DIM_RE.match(m.group(2)):
            float_dims.append(f"{rel(f)}: android:{m.group(1)}=\"{m.group(2)}\" takes a float, not a dimension")
gate("Float attributes do not take a dimension", float_dims)

# --------------------------------------------- 2e. XML comments stay legal
# "--" is not allowed inside an XML comment, and aapt reports it only as a
# resource-linking failure far from the file that caused it. An em-dash habit
# in a prose comment is enough to break the build.
bad_comments = []
for f in xml_files:
    for m in re.finditer(r"<!--(.*?)-->", f.read_text(), re.S):
        if "--" in m.group(1):
            bad_comments.append(f"{rel(f)}: \"--\" inside an XML comment")
gate("XML comments contain no double hyphen", bad_comments)

# ------------------------------------------------------------ 3. no logo
logo = []
for p in MAIN.rglob("*"):
    if p.is_file() and re.search(r"ic_anoy|logo", p.name, re.I):
        logo.append(rel(p))
    # Game-art-only exception: the original BGMI icon.
    # This does not permit shared application/launcher branding bitmaps.
    if p.is_file() and p.suffix.lower() in {".png", ".jpg", ".jpeg", ".webp"} and "res" in p.parts \
            and p.relative_to(RES).as_posix() not in {
                "drawable-nodpi/ic_game_bgmi.png"}:
        logo.append(f"bitmap resource {rel(p)}")
for f in xml_files + java_files:
    if re.search(r"ic_anoy|@drawable/logo|R\.drawable\.logo|@mipmap/", f.read_text()):
        logo.append(f"{rel(f)} references a logo/mipmap")
gate("Shared/Anoy UI remains wordmark-only (two game icons excepted)", logo)

# Owner-requested exception: Kenny's supplied launcher/system-splash artwork
# lives ONLY in its flavor. Do not broaden the shared/Anoy bitmap exception.
kenny_res = APP / "src/kenny/res"
kenny_bitmaps = {p.relative_to(kenny_res).as_posix() for p in kenny_res.rglob("*")
                 if p.is_file() and p.suffix.lower() in {".png", ".jpg", ".jpeg", ".webp"}}
allowed_kenny_bitmaps = {f"drawable-{density}/kenny_{name}.png"
                         for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
                         for name in ("launcher_legacy", "launcher_round", "launcher_foreground", "splash_badge")}
gate("Kenny bitmap exception is limited to density-specific launcher/startup artwork",
     ["Unexpected or missing Kenny bitmap: " + name
      for name in sorted(kenny_bitmaps ^ allowed_kenny_bitmaps)])

# ------------------------------------------------------- 4. palette only
raw_colour = []
allowed_raw = {RES / "values/colors.xml"}
for f in xml_files:
    if f in allowed_raw:
        continue
    for m in re.finditer(r'"(#[0-9A-Fa-f]{3,8})"', f.read_text()):
        raw_colour.append(f"{rel(f)}: {m.group(1)}")
for f in java_files:
    for m in re.finditer(r"Color\.(parseColor|rgb|argb)\(|0x[Ff]{2}[0-9A-Fa-f]{6}", f.read_text()):
        raw_colour.append(f"{rel(f)}: {m.group(0)}")
gate("Colours come only from values/colors.xml", raw_colour)

# --------------------------------------------- 5. no background behind text
text_bg = []
# Error block, Help control and the owner-requested bottom navigation controls.
# bg_nav_focus is a keyboard/press affordance, not a background on content text.
TEXT_BG_ALLOWED = ("@drawable/bg_error_block", "@drawable/bg_help_circle", "@drawable/bg_nav_focus")
text_tags = ("TextView", "EditText", "CheckedTextView")
for f in layouts:
    doc = minidom.parse(str(f))
    for tag in text_tags:
        for el in doc.getElementsByTagName(tag):
            if tag == "EditText":
                continue  # the input field shape is a control, not text styling
            bg = el.getAttribute("android:background")
            if bg in TEXT_BG_ALLOWED:
                continue  # a control shape, not text styling
            if bg and bg not in ("@null", "@android:color/transparent"):
                text_bg.append(f"{rel(f)}: <{tag} id={el.getAttribute('android:id')}> background={bg}")
styles_src = (RES / "values/styles.xml").read_text()
for m in re.finditer(r'<style name="(Text\.[\w.]*)"[^>]*>(.*?)</style>', styles_src, re.S):
    if re.search(r'name="android:background"', m.group(2)):
        text_bg.append(f"style {m.group(1)} sets a background")
for f in java_files:
    src = f.read_text()
    for m in re.finditer(r"(\w+)\.setBackground(Color|Resource|Drawable)?\(", src):
        var = m.group(1).lower()
        if any(k in var for k in ("text", "label", "title", "message", "value", "note", "footer", "error")):
            text_bg.append(f"{rel(f)}: {m.group(0)}")
for chip in sorted(RES.glob("drawable/bg_chip_*.xml")):
    text_bg.append(f"{rel(chip)}: 2.3.0 has no chips or pills - status is a 6 dp dot + text")
gate("Text has no filled background of its own", text_bg)

# --------------------------------------------- 6. V3 near-black / off-white / amber theme


def colour(name: str) -> str:
    return palette.get(name, "").upper()


theme = []

# The approved palette (Anoy-Approved.html). These are exact values, not a
# range: the matte surface, the card paper, the rule colour, the two text
# tones, the flat white action with its ink, and the reserved gold.
APPROVED = {
    "black": ("#0D0E11", "#FF0D0E11"),            # matte canvas
    "background": ("#0D0E11", "#FF0D0E11"),        # matte canvas
    "surface_1": ("#18191D", "#FF18191D"),         # card paper
    "hairline": ("#2A2B30", "#FF2A2B30"),          # rules
    "white": ("#F7F7F9", "#FFF7F7F9"),             # main text
    "text_primary": ("#F7F7F9", "#FFF7F7F9"),      # main text
    "text_secondary": ("#A6A7B0", "#FFA6A7B0"),    # secondary text
    "action_light": ("#F4F4F6", "#FFF4F4F6"),      # flat white primary action
    "action_light_text": ("#101114", "#FF101114"), # ink on the white action
    "blue": ("#FFBC49", "#FFFFBC49"),              # reserved gold
    "accent": ("#FFBC49", "#FFFFBC49"),            # reserved gold
}
for name, allowed in APPROVED.items():
    if colour(name) not in allowed:
        theme.append(f"@color/{name} is {colour(name)} (approved value is {allowed[0]})")

if not re.search(r'<style name="AppTheme"[^>]*>.*?name="android:windowBackground">@color/background<', styles_src, re.S):
    theme.append("AppTheme windowBackground is not @color/background")
if not re.search(r'name="android:textColorPrimary">@color/(white|text_primary)<', styles_src):
    theme.append("primary text colour is not the approved off-white")

# Neutral diagnostics remain monochrome. Home uses dedicated semantic tokens.
for name, expected in (("home_safe", "#FF69C995"), ("home_unsafe", "#FFEF7777"),
                       ("home_shield", "#FF75B2FF"), ("home_announcement", "#FFF4B968")):
    if colour(name) != expected:
        theme.append(f"@color/{name} must be {expected}")
for name in ("success", "ah_success"):
    if colour(name) not in ("#A6A7B0", "#FFA6A7B0"):
        theme.append(f"@color/{name} is {colour(name)} (approved status is monochrome)")
m_btn = re.search(r'<style name="Widget.Anoy.Button" [^>]*>(.*?)</style>', styles_src, re.S)
btn_bg = (RES / "color/button_bg.xml").read_text() if (RES / "color/button_bg.xml").exists() else ""
if not m_btn or "@color/button_bg" not in m_btn.group(1) or "@dimen/button_radius" not in m_btn.group(1):
    theme.append("Widget.Anoy.Button is not a button_bg tinted rounded control")
# Approved .cta is a WHITE control on #101114 text, not an amber one:
#   .cta{min-height:52px;background:#f4f4f6;color:#101114;font-weight:650}
if "@color/action_light" not in btn_bg:
    theme.append("color/button_bg is not the approved white .cta fill (#f4f4f6)")
if "@color/blue" in btn_bg or "@color/accent" in btn_bg:
    theme.append("color/button_bg still carries the old amber accent")
if colour("action_light") not in ("#F4F4F6", "#FFF4F4F6"):
    theme.append(f"@color/action_light is {colour('action_light')} (approved .cta is #F4F4F6)")
if colour("action_light_text") not in ("#101114", "#FF101114"):
    theme.append(f"@color/action_light_text is {colour('action_light_text')} (approved .cta text is #101114)")
if not re.search(r'<dimen name="button_radius">14dp<', (RES / "values/dimens.xml").read_text()):
    theme.append("button_radius must be 14dp (V3 spec)")
for f in layouts:
    src = f.read_text()
    # Root element only. No background at all is fine: the theme window uses the
    # V3 canvas (checked above), and not repainting it avoids overdraw.
    from xml.dom import minidom
    root = minidom.parseString(src.encode()).documentElement
    root_bg = root.getAttribute("android:background")
    # Sheet layouts (dialog_*, sheet_*) inherit the sheet surface.
    if root_bg and root_bg not in ("@color/black", "@color/background") and not (
            f.name.startswith(("sheet_", "dialog_")) and root_bg == "@drawable/bg_sheet"):
        theme.append(f"{rel(f)}: root background {root_bg}")
gate("Near-black canvas, off-white text, approved white .cta buttons", theme)

# -------------------------------------------- 7. layouts use resources only
literals = []
for f in layouts:
    src = f.read_text()
    for m in re.finditer(r'android:(text|hint|contentDescription)="([^"@?][^"]*)"', src):
        literals.append(f"{rel(f)}: {m.group(1)}=\"{m.group(2)}\"")
    for m in re.finditer(r'android:textSize="([^"@?][^"]*)"', src):
        literals.append(f"{rel(f)}: textSize=\"{m.group(1)}\" (use a Text.* style or @dimen)")
gate("Layouts use string resources and the type scale", literals)

# ----------------------------------------------------------- 8. brief rules
rules = []
gradle = (APP / "build.gradle").read_text()
need_deps = {
    "com.google.android.material:material:1.13.0": "Material 1.13.0 (newest with minSdk 21)",
    "com.airbnb.android:lottie:6.7.1": "Lottie 6.7.1",
    "androidx.core:core-splashscreen:1.0.1": "core-splashscreen 1.0.1 (1.2.0 needs minSdk 23)",
}
for dep, why in need_deps.items():
    if dep not in gradle:
        rules.append(f"app/build.gradle must depend on {why}")
if not re.search(r"minSdk 21\b", gradle) or not re.search(r"targetSdk 28\b", gradle):
    rules.append("minSdk must stay 21 and targetSdk 28")
if "buildConfig true" not in gradle:
    rules.append("app/build.gradle must enable buildFeatures.buildConfig (BuildConfig is used)")
EMOJI = re.compile("[\U0001F000-\U0001FAFF\u2600-\u27BF\u2B00-\u2BFF\uFE0F]")
for f in java_files + xml_files:
    src = f.read_text()
    for bad in ("FacebookActivity", "designsystem", "android.widget.Toast", "Toast.makeText", "DynamicColors",
                "<ProgressBar", "android.widget.ProgressBar", "bg_tile_", "purple", "teal"):
        if bad in src:
            rules.append(f"{rel(f)} mentions {bad}")
    if EMOJI.search(src):
        rules.append(f"{rel(f)} contains an emoji character")
    for hexc in re.findall(r"#(?:FF)?([0-9A-Fa-f]{6})\b", src):
        if hexc.upper() in {"AF52DE", "BF5AF2", "6750A4", "D0BCFF", "5AC8FA", "64D2FF", "30B0C7", "40C8E0"}:
            rules.append(f"{rel(f)} uses a purple/teal colour #{hexc}")
if "SplashScreen.installSplashScreen(this)" not in (JAVA / "com/xlox/SplashActivity.java").read_text():
    rules.append("SplashActivity must install the core-splashscreen")
if not re.search(r'<style name="AppTheme" parent="Theme.Material3.Dark.NoActionBar"', styles_src):
    rules.append("AppTheme must extend Theme.Material3.Dark.NoActionBar")
if (RES / "values-night").exists():
    rules.append("values-night must not exist (dark only)")
manifest = (MAIN / "AndroidManifest.xml").read_text()
if not re.search(r'\.SplashActivity"[^>]*>\s*<intent-filter>\s*<action android:name="android.intent.action.MAIN"', manifest):
    rules.append("SplashActivity is not the launcher activity")
gate("Brief rules: palette, no emoji / spinner / Toast / dynamic colour; deps pinned", rules)

# ------------------------------------------------------------ 9. Lottie budget
# The two in-repo status animations are authored at 60 fps. The maintenance
# crane is not: it is the approved design's own embedded asset, extracted
# verbatim from design-reference/Anoy-Approved.html (script id="anoy-maintenance"),
# so its frame rate and frame count are fixed by that source and must not be
# "corrected". Each entry therefore pins the exact properties of its source.
import json as _json
lottie = []
raw_dir = RES / "raw"
LOTTIE_SPEC = {
    "anoy_velocity": {"fr": 60, "op": 84, "w": 112, "h": 112, "layers": 2, "assets": False},
    "anoy_arc": {"fr": 60, "assets": False},
    "anoy_check": {"fr": 60, "assets": False},
    "anoy_maintenance": {"fr": 30, "op": 96, "w": 220, "h": 168,
                         "layers": 3, "assets": False},
}
for name, spec in LOTTIE_SPEC.items():
    f = raw_dir / f"{name}.json"
    if not f.exists():
        lottie.append(f"missing res/raw/{name}.json")
        continue
    data = _json.loads(f.read_text())
    if f.stat().st_size >= 60 * 1024:
        lottie.append(f"{name}.json is {f.stat().st_size} bytes (limit 60 KB)")
    if data.get("fr") != spec["fr"]:
        lottie.append(f"{name}.json frame rate is {data.get('fr')} "
                      f"(the approved source is {spec['fr']})")
    if spec["assets"] is False and data.get("assets"):
        lottie.append(f"{name}.json embeds assets (images)")
    for key in ("op", "w", "h", "layers"):
        want = spec.get(key)
        if want is None:
            continue
        got = len(data.get("layers", [])) if key == "layers" else data.get(key)
        if got != want:
            lottie.append(f"{name}.json {key} is {got} (the approved source is {want})")
lic = MAIN / "assets/licenses"
for need in ("LOTTIE.md", "LUCIDE-ISC.txt"):
    if not (lic / need).exists():
        lottie.append(f"missing assets/licenses/{need}")
gate("Lottie: pinned to each source's frame rate, < 60 KB, no images; "
     "provenance and licences shipped", lottie)

# ------------------------------------------- 9b. approved design-token parity
# The approved HTML's CSS is the visual authority. These are its literal values,
# checked against the Android tokens so the redesign cannot silently drift.
# (The HTML's letter-spacing is in em; Android's is the same em ratio.)
dimens_src = (RES / "values/dimens.xml").read_text()
colors_src = (RES / "values/colors.xml").read_text()
styles_v28 = (RES / "values-v28/styles.xml").read_text()


def _dim(name):
    m = re.search(r'<dimen name="%s">([^<]+)</dimen>' % re.escape(name), dimens_src)
    return m.group(1) if m else None


def _colour(name):
    m = re.search(r'<color name="%s">#?([0-9A-Fa-f]{6,8})</color>' % re.escape(name), colors_src)
    return m.group(1).upper() if m else None


def _style_block(name, src):
    m = re.search(r'<style name="%s"[^>]*>(.*?)</style>' % re.escape(name), src, re.S)
    return m.group(1) if m else ""


def _item(block, key):
    m = re.search(r'name="%s">([^<]+)</item>' % re.escape(key), block)
    return m.group(1) if m else None


def _resolve(v):
    return _dim(v.split("/")[1]) if v and v.startswith("@dimen/") else v


parity = []
# CSS custom properties and the dimensions the approved layout maths depends on.
TOKEN_DIMS = [
    ("--field", "button_radius", "14dp"),
    ("--field", "ah_action_radius", "14dp"),
    ("--card", "radius_card", "18dp"),
    (".crown 40x40", "ah_crown_box", "40dp"),
    (".ver right", "splash_version_end", "23dp"),
    (".ver top", "splash_version_top", "28dp"),
    (".lock svg margin", "splash_anoy_gap", "16dp"),
    (".lock em margin", "splash_hax_gap", "8dp"),
    (".row min-height", "ah_settings_row", "53dp"),
    ("summary padding", "help_faq_summary_pad", "16dp"),
    ("details p pull-up", "help_faq_summary_pad_open", "11dp"),
    ("crane width", "maintenance_crane_width", "220dp"),
    ("crane height", "maintenance_crane_height", "168dp"),
]
for label, name, want in TOKEN_DIMS:
    got = _dim(name)
    if got != want:
        parity.append(f"{label}: @dimen/{name} is {got!r}, approved is {want}")

TOKEN_COLOURS = [
    ("--gold", "accent", "FFBC49"),
    ("--muted", "text_secondary", "A6A7B0"),
    ("--border", "ah_divider", "2A2B30"),
    ("--paper", "surface_1", "18191D"),
    ("--base", "background", "0D0E11"),
    (".cta background", "action_light", "F4F4F6"),
    (".cta color", "action_light_text", "101114"),
    (".danger color", "danger", "FFA49E"),
    (".crown background", "accent_tint", "2E261A"),
    (".draft border", "ah_draft_border", "34353C"),
    (".fine color", "ah_fine", "AAABB4"),
]
for label, name, want in TOKEN_COLOURS:
    got = _colour(name)
    if got not in (want, "FF" + want):
        parity.append(f"{label}: @color/{name} is #{got}, approved is #{want}")

# Typography: size / letter-spacing, and the exact weight where the approved
# design names one (h1 680, .lock 810, .lock em 700, .cta 650, .brand 780).
TOKEN_TYPE = [
    ("h1", "Text.Dashboard.SettingsTitle.V3", "26sp", "-0.045", "680"),
    ("h2", "Text.Dashboard.Title", "21sp", "-0.035", "660"),
    (".lock", "Text.Splash.Anoy", "35sp", "0.035", "810"),
    (".lock em", "Text.Splash.Hax", "16sp", "0.41", "700"),
    (".cta", "TextAppearance.Anoy.Button", "15sp", "-0.018", None),
    ("summary", "Text.Help.Summary", "14sp", None, None),
    (".fine", "Text.Fine", "12sp", None, None),
    (".brand", "Text.Dashboard.Brand", "21sp", "-0.035", "780"),
]
for label, name, size, track, weight in TOKEN_TYPE:
    block = _style_block(name, styles_src)
    got_size = _resolve(_item(block, "android:textSize"))
    got_track = _item(block, "android:letterSpacing")
    if got_size != size:
        parity.append(f"{label}: {name} size is {got_size!r}, approved is {size}")
    if track is not None and got_track != track:
        parity.append(f"{label}: {name} letter-spacing is {got_track!r}, approved is {track}")
    if weight is not None:
        got_weight = _item(_style_block(name, styles_v28), "android:textFontWeight")
        if got_weight != weight:
            parity.append(f"{label}: {name} weight is {got_weight!r}, approved is {weight}")
gate("Approved design tokens: colours, dimensions and typography match the HTML CSS", parity)

# ---------------------------------------------------------- 10. button styles
btns = []
for f in layouts:
    doc = minidom.parse(str(f))
    for el in doc.getElementsByTagName("com.google.android.material.button.MaterialButton"):
        if not el.getAttribute("style").startswith("@style/Widget.Anoy.Button"):
            btns.append(f"{rel(f)}: {el.getAttribute('android:id')} has style {el.getAttribute('style')!r}")
    for tag in ("Button", "ProgressBar"):
        for el in doc.getElementsByTagName(tag):
            btns.append(f"{rel(f)}: plain <{tag}> {el.getAttribute('android:id')}")
gate("Buttons are MaterialButtons with Anoy styles", btns)

# ------------------------------------------- 10b. runtime drawable assignments
# A layout can carry the approved drawable while the Java code overwrites it at
# runtime, which no XML check can see. The launch action used to set ic_play
# (a rounded outline) even though ah_play (the solid approved mark) ships in the
# same drawable folder, so the screen showed the wrong glyph. These are the
# drawables whose approved replacement is a different file.
RUNTIME_DRAWABLE_REPLACEMENTS = {
    "ic_play": "ah_play",
}
runtime = []
for f in java_files:
    src = f.read_text()
    for old_name, new_name in RUNTIME_DRAWABLE_REPLACEMENTS.items():
        for m in re.finditer(r"R\.drawable\.%s\b" % old_name, src):
            line = src[:m.start()].count("\n") + 1
            runtime.append("%s:%d assigns R.drawable.%s; the approved mark is %s"
                           % (rel(f), line, old_name, new_name))
gate("Runtime drawable assignments use the approved drawables", runtime)

# ------------------------------------------- 11. branding is never invisible
# A wordmark view that keeps android:alpha="0" in the layout is invisible for
# good: the animator only fades the parent, so the child never comes back.
invisible = []
splash = RES / "layout/activity_splash.xml"
if splash.exists():
    doc = minidom.parse(str(splash))

    def descendants(el):
        for node in el.childNodes:
            if node.nodeType == node.ELEMENT_NODE:
                yield node
                yield from descendants(node)

    lockup = [e for e in doc.getElementsByTagName("LinearLayout")
              if e.getAttribute("android:id") == "@+id/splashLockup"]
    if not lockup:
        invisible.append("activity_splash.xml: no @+id/splashLockup group")
    for group in lockup:
        for el in descendants(group):
            ident = el.getAttribute("android:id")
            if el.getAttribute("android:alpha") == "0":
                invisible.append(
                    f"activity_splash.xml: {ident or el.tagName} keeps android:alpha=\"0\" "
                    f"inside the lockup, so it can never appear")
styles_xml = (RES / "values/styles.xml").read_text()
for style, want in (("Text.Splash.Anoy", "android:textAllCaps\">true"),
                    ("Text.Splash.Hax", "@color/accent")):
    block = re.search(r'<style name="%s".*?</style>' % re.escape(style), styles_xml, re.S)
    if not block or want not in block.group(0):
        invisible.append(f"styles.xml: {style} is not the approved splash wordmark")
strings_xml = (RES / "values/strings.xml").read_text()
if re.search(r'<string name="splash_hax">HAX</string>', strings_xml) is None:
    invisible.append('strings.xml: splash_hax must read "HAX"')
gate("Splash branding is visible and approved", invisible)

# ------------------------------------- 12. one width cap per view hierarchy
# Ui.maxWidth() centres a view by padding it against its parent's width. Calling
# it on a view *and* on a child of that view measures the same width twice and
# squeezes the child (tablet login: Continue / Telegram clipped).
parents: dict[str, str] = {}
for f in layouts:
    doc = minidom.parse(str(f))
    stack = []

    def walk(node, owner_id):
        for child in node.childNodes:
            if child.nodeType != child.ELEMENT_NODE:
                continue
            ident = child.getAttribute("android:id")
            if ident:
                parents[f"{f.name}:{ident}"] = owner_id
            walk(child, ident or owner_id)

    walk(doc.documentElement, "")
cap = []
for java in JAVA.rglob("*.java"):
    text = java.read_text()
    for m in re.finditer(r"Ui\.maxWidth\(findViewById\(R\.id\.(\w+)\)", text):
        target, layout = m.group(1), None
        for f in layouts:
            if f'@+id/{target}' in f.read_text():
                layout = f.name
                break
        if not layout:
            continue
        ancestor = parents.get(f"{layout}:@+id/{target}", "")
        while ancestor:
            if (java.read_text().count(f"Ui.maxWidth(findViewById(R.id.{ancestor.lstrip('@+id/')})")
                    or re.search(r"Ui\.maxWidth\(findViewById\(R\.id\.%s\)"
                                 % re.escape(ancestor.lstrip('@+id/')), text)):
                cap.append(f"{rel(java)}: Ui.maxWidth on {target} nests inside {ancestor}")
                break
            ancestor = parents.get(f"{layout}:{ancestor}", "")
gate("Width caps are not nested (tablet login clipping)", cap)

# --------------------------------------------- 13. text cannot collapse away
# A 0dp width with no weight measures nothing: the label renders as an empty
# strip, which no file-size check can see.
squeezed = []
for f in layouts:
    doc = minidom.parse(str(f))
    for tag in ("TextView", "Switch", "com.google.android.material.button.MaterialButton"):
        for el in doc.getElementsByTagName(tag):
            node, hidden = el, False
            while node is not None and node.nodeType == node.ELEMENT_NODE:
                if node.getAttribute("android:visibility") == "gone":
                    hidden = True  # a deliberately collapsed placeholder
                    break
                node = node.parentNode
            if hidden:
                continue
            if el.getAttribute("android:layout_width") == "0dp" and not el.getAttribute("android:layout_weight"):
                squeezed.append(f"{rel(f)}: <{tag}> {el.getAttribute('android:id')} is 0dp wide with no weight")
gate("No 0dp-wide text without a weight", squeezed)

# ------------------------------------- 14. text modifier styles keep their size
# A style like `Text.BodyS.Medium` is meant to be "Body S, but medium weight".
# Declared without `parent=`, it inherits nothing: the TextView falls back to the
# theme default size, so the sheet it is used in renders at a different size from
# its siblings. That is invisible in a screenshot diff of file sizes and easy to
# miss by eye, so it is checked here.
orphan_text = []
for style_file in sorted(RES.glob("values*/styles.xml")):
    doc = minidom.parse(str(style_file))
    for el in doc.getElementsByTagName("style"):
        name = el.getAttribute("name")
        if not name.startswith("Text."):
            continue
        if el.getAttribute("parent"):
            continue
        sizes = [c for c in el.childNodes
                 if c.nodeType == c.ELEMENT_NODE
                 and c.getAttribute("name") in ("android:textSize", "textSize")]
        if not sizes:
            orphan_text.append(f"{rel(style_file)}: {name} has no parent and no textSize")
gate("Text modifier styles inherit their base size", orphan_text)

print()
print(f"{checks - len(failures)}/{checks} gates passed")
sys.exit(1 if failures else 0)
