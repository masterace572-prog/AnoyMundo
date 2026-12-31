# engine-test — Anoy loader on the extracted open-source engine

TEST SANDBOX ONLY. The original `xlox/` project (compiled Mundo AAR) is
untouched and remains the production build. This folder is a copy:

- `app/` — byte-for-byte copy of `xlox/app` except:
  - `libs/mundo-release.aar` removed, replaced by `implementation project(':engine')`
  - `BoxApplication.attachBaseContext` also calls `MetaCore.attachMetaBase(this)`
    (the extracted engine initializes from that call / its supervisor provider)
- `engine/` — the `engine` module from `FEATURESTIC-LUND.zip` (root of repo),
  with compatibility adapters so it exposes the exact `net_62v.external` API
  surface the app was compiled against:
  - `MetaCore.addServiceInterpreter` returns the previous handler (or a
    default forwarder), matching the compiled SDK's chaining contract
  - `ActivityManagerProxy` dispatch extracted to `invokeDefault(...)` so
    chained interpreters still get the engine's own stub wrapping/rewrite
  - `MetaPackageManager.resolveActivityInfo(...)` overloads added
  - `MetaActivityManager` overloads/adapters added (`isAppRunning(pkg,user)`,
    `launchIntent(intent,user)`, `launchActivityExistingAppProcess`,
    `obtainSplashLaunchIntent`)
  - `MetaActivationManager` stub (extracted engine has no activation step)
  - `minSdk` lowered 24 → 21 to match the app
  - manifest: removed the duplicate `FBLoginAbility` alias (the app's own
    `top.bienvenido.mundo.FBLoginAbility` → `GameLoginCallbackActivity`
    already owns `fbconnect`/`twittersdk`/`imobile1450`) and the exported
    `ACTION_CHOOSER` filter on the intermediary activity
  - only `arm64-v8a` prebuilt `libmoot.so`/`libc++_shared.so` kept
    (the app is arm64-only)

Build: `.github/workflows/build-engine-test.yml` (push to this branch with
`engine-test/**` changes). Artifacts only — nothing is published.

Known semantic differences vs the compiled Mundo AAR (watch on device):
- `setProcessLifecycleCallback` fires `onInitialized()` immediately at
  registration in the extracted engine (compiled SDK fires it after init).
- Service interpreters are dispatched by the engine's activity proxy;
  `content`/`settings` interpreter keys are registered but not dispatched
  by this engine build (device-identity hook stays fail-open/inert).
- Guest callback is `onCreate(guestPkg, guestPkg)`; `GameTarget.forProcess`
  matches on the package token, so BGMI selection still works.
- `MetaStorageManager.obtainAppExternalStorageDir` returns the external
  root (compiled-SDK contract the app relies on for OBB paths), not the
  extracted engine's guest data dir.
