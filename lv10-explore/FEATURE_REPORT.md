# LV10 feature exploration report

Based on the CFR-decompiled Java sources in `decompiled/`
(521 files, produced by `.github/workflows/decompile-lv10.yml`).

## 1. Facebook login knob — FOUND and integrated (4.5.0-71)

The engine ships a host-controlled switch for exactly our FB problem:

- `net_62v/external/IMundoProcessCallback.shouldInterpretFacebookBrowser()`
  — interface default `false`; the loader never overrode it.
- Engine init path (`段位.响应()`, decompiled
  `date_24323/段位.java`): if the host callback returns `true`, it
  calls `留存.赋能()`.
- `留存.赋能()` (decompiled `date_24323/留存.java`): only for guest
  packages in its built-in list — `com.rekoo.pubgm`,
  `com.pubg.krmobile`, `com.vng.pubgmobile`, **`com.pubg.imobile`**
  (BGMI), `com.tencent.ig` — it reflectively sets the Facebook
  SDK's `LoginBehavior.NATIVE_WITH_FALLBACK` singleton flags
  `allowsGetTokenAuth`, `allowsKatanaAuth`,
  `allowsFacebookLiteAuth`, `allowsInstagramAppAuth` to `false`.

Effect: the game's FB SDK stops trying native-app auth (katana /
Lite / Instagram / get-token), which cannot work for a cloned
guest with no real Facebook app, and falls back to its browser
interpretation inside the container. This is an engine-designed
host integration point — no AAR modification, no extra browser.

Integrated host-side in `BoxApplication`:
`shouldInterpretFacebookBrowser() { return true; }`
(guarded try/catch in the engine means a missing FB SDK in some
guest build degrades to a no-op).

Device test still needed to confirm FB sign-in completes with it.

## 2. Native delivery gate 15699 (login return dropping)

- `公关.中台()` and a second wrap site read
  `Boolean.parseBoolean(MNative.赋能(15699, null))` and drop the
  wrapped start (return `null`) unless the native side answers
  `"true"`. `MNative` is `ioctl` into `libixord1fyrx8dy.so`
  (activation subsystem; `MNative.赋能(15698, …)` first pushes the
  offline activation server URL via ioctl 15700).
- This is the gate `xlox/scripts/patch_mundo_gate.py` used to
  bypass on the old patched AAR. On the current **unmodified**
  AAR the behaviour is stock/activation-dependent.
- Update (4.5.0-73): option (b) applied after device evidence —
  FB browser login completed but the redirect landed on a blank
  BGMI screen (return dropped at this gate). Bundled AAR is now
  the root original with only these gate sites patched
  (`patch_mundo_gate.py --check` clean; patched classes verified
  byte-identical to the previously proven patched build).
- Options considered:
  a. Leave stock (previous clean-stable policy).
  b. Re-apply the proven bytecode gate patch to a *copy* of the
     AAR (mods the engine file — reverses the clean-AAR decision;
     needs an explicit user call).
  c. Poke `MNative.ioctl(15699, "true")` from the host —
     semantics unverified (the wrapper is used as a getter by the
     engine; the native side likely ties the flag to activation
     state). Not recommended without reversing the `.so`.

## 3. Other engine APIs worth integrating later

From `net_62v/external/MetaCore.java` (loader currently uses
`addServiceInterpreter` via `GameWebRouting`/`GameDeviceIdentity`):

- `enableCrashReport()` / `obtainAllCrashLogs()` /
  `clearAllCrashLogFiles()` — engine-side crash logs.
  **Integrated in 4.5.0-72**: enabled at host startup, and the
  support snapshot carries a count/size census (contents stay
  on device). `clearAllCrashLogFiles()` not wired yet.
- `getHostContext()`, `registerCoreCallback(Runnable)`,
  `attachMetaBase(Context)` — lifecycle helpers; check overlap
  with current `BoxApplication` wiring before adopting.
- `MetaActivationManager` (+ `OfflineActivationServer`, SM3 in
  `common/initialize`) — activation is currently stock and
  working; no action suggested.
- `MetaActivityManager.acquirePreloadNextProcess()` — preload
  next guest process; possible cold-start improvement, needs a
  device A/B before adopting.

## 4. Structure recap

- `top/bienvenido/date_24323` (395 classes): engine internals.
  Largest: `公关` (launch wraps + gates), `边界`, `合力`, `段位`
  (package/process init + FB knob call site), `格局`.
- `top/bienvenido/mundo/manifest` (101): proxy stub activities /
  providers / services, `MundoIntermediary` return forwarding,
  `FBLoginAbility` alias target.
- Native: `libmundoproxy.so` (16.5 MB) + `libixord1fyrx8dy.so`
  (1.15 MB, activation/ioctl), arm64-v8a only, RegisterNatives.
