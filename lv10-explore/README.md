# Mundo LV10 — readable exploration copy

This folder holds a copy of the **original, unmodified** Mundo LV10
engine AAR (same file as the project-root `mundo-release-lv10_patched.aar`
and the one now bundled in `xlox/app/libs/`), opened up so its
features can be studied and future changes planned against real code
instead of guesses.

- `mundo-release-lv10-original.aar` — byte-identical copy
  (SHA256 `444ddceef8473690057a824ee36d967737861bb92d64a7619d44a9ece263f6e4`, 7,351,592 bytes)
- `javap/` — readable bytecode dumps for **all 522 classes**
  (one `.txt` per class, package paths mirrored; constant-pool
  references resolved to class/method/field names). Generated with
  the pure-Python `javatools` javap — 522/522 parsed, 0 errors.
- `INDEX.md` — package map, public API surface, largest classes,
  native library notes.
- `AndroidManifest.decoded.xml` — the AAR manifest (it ships as
  plain XML inside this AAR).

> Full Java-source decompile (CFR/Fernflower) needs a JDK. This
> sandbox only has a JRE, so the in-repo reference is exact javap
> bytecode. On any machine with a JDK:
> `java -jar cfr.jar classes.jar --outputdir decompiled`
> produces `.java` files from the same `classes.jar`.

## What the engine is

LV10 is a VirtualApp-style container: Android apps run inside the
loader's process space through proxy stub components, with the
engine's own package/activity/storage management and native hooks.
Package `top.bienvenido.mundo`, minSdk 21.

### Manifest (AndroidManifest.decoded.xml)

- 51 activities: `MundoIntermediary`, `MundoSplashLauncher`, and
  the proxy stubs `MundoActivity$Companion$STUB`, `STUB1…` plus
  `…H` half-screen variants — guest activities are mapped onto
  these stubs.
- 1 activity-alias: `top.bienvenido.mundo.FBLoginAbility` →
  `MundoIntermediary` (receives `fbconnect://` and related returns).
- 25 providers: `MundoSupervisorProvider` + `MundoProvider` stubs
  STUB1–24 (per-process hosting).
- 25 services (stub services), 1 receiver.
- Permissions: INTERNET, REORDER_TASKS, ACCESS_NETWORK_STATE,
  USE_LOOPBACK_INTERFACE.

### Public API — `net_62v.external` (9 classes, 104 public methods)

This is the surface the loader app uses; full signatures are in
`INDEX.md` and per-class dumps under `javap/net_62v/external/`:

- `MetaCore` — engine core entry points, incl. the service
  interpreter chaining API (`addServiceInterpreter`) the loader's
  web routing hooks into.
- `MetaActivityManager` — launching guest activities/apps,
  splash launches, task handling.
- `MetaPackageManager` — guest package queries/resolution.
- `MetaStorageManager` — virtual data/external storage paths.
- `MetaApplicationInstaller` — clone/install guest APKs into the
  container.
- `MetaActivationManager` — SDK activation/licence state and
  remote server URL (activation subsystem in
  `top/bienvenido/mundo/common/initialize`: `Sm3` hashing,
  `OfflineActivationServer`, `MNative`).
- `IMundoProcessCallback` — host lifecycle callbacks from the
  guest process, including `shouldInterpretFacebookBrowser()`.
- `抓手`, `赋能` — two obfuscated helpers in the same package.

### Obfuscated core — `top/bienvenido/mundo/manifest` + `date_24323`

- `manifest` (101 classes): the stub components above plus
  `MundoIntermediary` (453 insns) which receives provider returns
  and forwards them into the guest.
- `top/bienvenido/date_24323` (395 classes, Chinese identifiers):
  the engine internals — activity launch wrapping, process
  management, delivery gates (see `xlox/scripts/patch_mundo_gate.py`
  for the known gate sites in `公关`, `边界`, `高地`).
  Largest: `公关` (2877 insns), `边界` (1783), `合力` (1659),
  `段位` (1585), `格局` (1392).

### Native libraries (arm64-v8a only)

- `libmundoproxy.so` (16,514,296 bytes) — core proxy/native hooks.
- `libixord1fyrx8dy.so` (1,154,352 bytes) — secondary native lib
  (obfuscated name).
- No `Java_*` exports: natives are bound via `RegisterNatives`.

## How to make changes from here

1. **Read the dumps**: `javap/<package>/<Class>.txt` is exact —
   signatures, fields, and every instruction with resolved
   constant-pool references. Start from `INDEX.md`.
2. **Prefer host-side hooks**: most loader behaviour can change
   through `net_62v.external` APIs (e.g. `MetaCore` interpreter
   chaining) without touching the AAR at all.
3. **Bytecode patching** (proven path in this repo): edit the
   relevant classes inside `classes.jar` with a script like
   `xlox/scripts/patch_mundo_gate.py`, rezip the AAR (keep
   `META-INF/com/android/build/gradle/aar-metadata.properties`
   minCompileSdk handling in mind — see the build.gradle note),
   and drop it into `xlox/app/libs/`.
4. **Full source rebuild is not practical**: obfuscated Chinese
   identifiers, Kotlin `Companion` stubs and native registration
   make a clean-source rebuild a rewrite, not a recompile.
   Decompiled Java (CFR, command above) is a reading aid.
