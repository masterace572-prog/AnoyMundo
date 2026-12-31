# Project memory — permanent rules

Saved once, followed on every later change. If a request conflicts with a rule
here, flag the conflict instead of silently breaking the rule.

## UI is inviolable — match it, never reinvent it

The shipped UI was carefully approved screen by screen. New features must look
like they were always part of the app:

- Sheets: `@style/Sheet.Draggable` root, `SheetHandle`, `Text.TitleM` header
  with the `@+id/sheetClose` close button (wired centrally by `Ui.sheet()` —
  do not wire it per caller), `bg_well` cards, `Row.Dashboard` rows with
  `RowDivider` between them.
- Buttons: `Widget.Anoy.Button.Sheet` (primary), `Widget.Anoy.Button.Exit`
  (danger/secondary), `Widget.Anoy.Button.Control` (neutral/cancel).
- Text: existing `Text.*` styles only (`Text.Mono.Key` for IDs/keys,
  `Text.Caption` for status lines, `Text.BodyS` for sheet messages).
- Spacing: existing `space_*` dimens only. No raw framework widgets, no
  unstyled Material defaults, no one-off colours/fonts/radii.
- Feedback: `Ui.snackbar(...)` for transient messages, bottom sheets for
  confirmations (mirror `confirmSignOut()`), `Ui.tap/confirm` haptics.
- Strings: add to `xlox/app/src/main/res/values/strings.xml`. Brand-specific
  text belongs in the flavour overlay (`xlox/app/src/kenny/res/values/`),
  never hardcoded in Java. Feature strings shared by both flavours go in the
  main file.
- Before pushing Android UI changes, run `ui_quality_gate.py` and
  `check_branding.py` (CI runs both anyway).

## In-container hooks fail open, always

- Anything installed in the virtual game process (`BoxApplication` callbacks,
  `utils/Game*Routing`-style classes) must be wrapped so a failure logs and
  leaves the original SDK behaviour untouched. A hook may never block or
  crash the game launch.
- Prefer the Mundo public API (`MetaCore.addServiceInterpreter` chaining)
  over reflection into the closed AAR. Never patch or repackage the AAR.
- Log only class/message kinds — never Intent data, keys, or user content.

## Hard limits (from REPO_MAP.md — never change casually)

- Licensing protocol and `POST /connect`; JNI/native contract
  (`jni/`, `panel_config.h`); launch flow and OBB copy; container SDK;
  `targetSdk 28`, `minSdk 21`; application IDs and the signing key.
- Two and only two immutable Owner channels; CI never publishes to the panel
  or promotes a live release by itself.

## Working habits

- Mirror the neighbouring code's style (helpers in `utils/`, state through
  `Prefs` or a small dedicated class, `Log` tags per class).
- Every new util gets a Robolectric unit test under `xlox/app/src/test/`.
- Version bumps (`versionCode`/`versionName`) happen at release time, not
  while a feature is being device-tested.
- Cross-process state (host ↔ virtual game process) must be read fresh from
  disk each time — SharedPreferences in-memory copies are per-process.
