# New feature ideas (post-revert to main 4.5.0 baseline)

Suggestions only — nothing here is implemented yet. Ordered by
value-for-effort for this loader (virtual BGMI container, login
is the fragile part, so reliability features come first).

## Reliability first

1. **Launch Doctor (pre-flight check screen)**
   One screen before Play: engine library loaded?, game OBB
   found?, free space OK?, battery exemption on? Green/red ticks.
   Most "game not opening" reports become self-diagnosable.
2. **Safe Mode toggle**
   Launch the game with a completely clean container (no login
   helpers, no identity tweaks). Lets users isolate whether a
   crash (e.g. Android 17) comes from the base loader or from
   add-ons — and keeps a guaranteed-clean fallback.
3. **Auto-fix OBB after game updates**
   BGMI updates often break the host/container OBB link. A
   "Fix files" button that re-links `Android/obb` both ways and
   verifies size would save the most common support queries.
4. **In-app changelog**
   A short "What's new" sheet after each loader update (from a
   bundled text or the release notes), so users notice fixes
   instead of re-reporting old issues.

## Daily-use upgrades

5. **Dual space (alt account)**
   Two containers with a switcher on Home: main account and an
   alt. Each keeps its own game data, so no log-out/login dance.
6. **One-tap cache cleaner**
   Clears only the game's cache (never data/OBB), shows MB freed.
   Container sizes are currently invisible to users.
7. **Server ping check**
   Tiny latency readout for BGMI's IN/SG endpoints on Home
   before launch — "is it the network or the loader?" answered
   at a glance.
8. **OEM battery guide**
   Brand-wise steps (Samsung, Xiaomi, OnePlus, iQOO...) with a
   shortcut button straight to the system battery settings for
   the loader. Background kills are the top silent failure.

## Polish

9. **Rename + icon picker for the virtual game**
   Long-press the game card: custom name/icon inside the loader
   only. Pure UI, zero engine risk.
10. **Clipboard link catcher**
    If the user copies a game login/link URL, offer "Open in
    game" once from Home. Small, occasionally gold.
11. **Playtime stats**
    Last session length + total playtime on Home (local only).
12. **Accent presets**
    3–4 loader-wide accent colour choices in Settings (added to
    `colors.xml` so the palette gate stays happy).

## Explicitly not suggested

- Any new browser/login-helper round until the base is proven
  stable on device again (that is what this revert is for).
- Notifications/ads/analytics SDKs — keep the loader light and
  offline-friendly.
