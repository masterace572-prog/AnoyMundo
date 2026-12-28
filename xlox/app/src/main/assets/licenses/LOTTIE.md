# Lottie animations — provenance

The app ships two small Lottie animations in `res/raw/`, both on the splash
status line (2.3.7; splash only since 2.3.8), played by `com.xlox.ui.Motion`:

| File | Use | Length | Size |
|---|---|---|---|
| `anoy_arc.json` | Quiet white arc: splash "Checking for updates…" (loop) | 2.4 s (144 frames) | ~1 KB |
| `anoy_check.json` | Amber #FFB016 ring + tick that draw in, then hold: splash "Up to date" (one-shot) | 0.7 s (42 frames) | ~2 KB |
| `anoy_maintenance.json` | The crane on the dedicated maintenance screen (loop) | 3.2 s (96 frames) | ~17 KB |

`anoy_arc` and `anoy_check` are **original work authored in this repository** for
the loader family. They are not derived from LottieFiles or any third-party
animation. They are generated as plain JSON by `xlox/scripts/lottie_art.py`
(Python, no After Effects), which is the source of truth: edit the script and
re-run it rather than editing the JSON by hand.

`anoy_maintenance` is different: it is the approved design's own embedded asset,
extracted verbatim from the `anoy-maintenance` data block of
`design-reference/Anoy-Approved.html`. It is 220 x 168 at 30 fps with three
layers (Lift, Rig, Foundation) and no embedded images. Its frame rate and frame
count are fixed by that source, so `ui_quality_gate.py` pins them rather than
expecting the 60 fps used by the two generated animations. Do not re-time or
re-author it: it is the visual authority for the maintenance screen.

The main splash film uses real TextViews (`SplashActivity`); only the small
status line uses Lottie. Anoy's launcher/system-splash wordmarks retain their
original bundled Inter outlines (SIL OFL 1.1, see `OFL-Inter.txt`). KennyPvt
instead uses project-owner-supplied image artwork for its launcher and initial
startup badge; its flavor includes separate provenance in `KENNY_ARTWORK.md`.
`xlox/scripts/kenny_icons.py` prepares only that flavor's images; the historical
`brand_wordmark.py` entry point delegates to it and cannot restore old vectors.

Art direction: stroke only (1.75–2 dp), off-white on the near-black canvas,
amber `#FFB016` only for the done check; no fills, glow, bounce or overshoot; 60 fps, simple paths
and trim paths only. Under reduced motion (animator scale 0) nothing moves:
the arc is one still frame and the one-shots show their last frame. No images, no masks, no expressions, so they render identically in
hardware mode on API 21–37.

Licence: same terms as the rest of this repository.

## Player

The animations are played by **lottie-android** 6.7.1
(https://github.com/airbnb/lottie-android).

    Copyright 2018 Airbnb, Inc.

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.

## Other components shipped with the app

- Material Components for Android 1.13.0 — Apache License 2.0
  (https://github.com/material-components/material-components-android)
- AndroidX AppCompat / Core / Core SplashScreen — Apache License 2.0
- Lucide icons — ISC licence, see `LUCIDE-ISC.txt`
- Inter and JetBrains Mono — SIL Open Font License 1.1, see `OFL-*.txt`

## Velocity A splash

`anoy_velocity.json` animates the existing Anoy Velocity A mark and gold
swoosh from the project's approved artwork. The 112 × 112 composition uses
four vector shapes at 60 fps for 84 frames. The native wordmark uses the
existing Inter font. No third-party animation, embedded images or remote
files are used.
