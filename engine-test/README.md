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

## Core improvements (background / smoothness / device ID / login)

Engine-side only; the app copy is unchanged beyond the earlier adapter
points (its login-callback alias is removed — the core now owns those
schemes via `com.featurestic.mundo.FBLoginAbility` →
`MundoIntermediaryActivity`).

- **Background survival:** `MundoKeepAliveService` foreground service
  (low-importance notification + partial wake lock) starts on virtual
  launch and stops when the last guest activity is destroyed or the app
  is force-stopped. Host `onTrimMemory` is forwarded to the guest
  Application so the guest sheds caches instead of dying under pressure.
- **Smoothness:** interpreter lookups no longer copy the registry map on
  every binder call (`getServiceInterpreter` direct get); the per-activity
  guest path probe (reflection + IO) runs once per process;
  `GameNetworkOptimizer.init` is now actually wired from
  `attachBaseContext` (DNS cache TTL + pre-warm + Wi-Fi low-latency lock,
  released on force-stop/last-activity-destroy).
- **Android ID:** the content-provider proxy now dispatches registered
  `content`/`settings`/`providers` interpreters (chained into
  `invokeProviderDefault`, preserving guest identity rewriting), so the
  loader's existing Device ID changer works through the core.
  `Settings.Secure` reads via provider `call()` are rewritten; the legacy
  `query()` cursor path stays fail-open (original ID).
- **Login:** core owns `fbconnect`/`twittersdk`/… callbacks via its
  manifest alias into `MundoIntermediaryActivity` (with a
  `PackageState.guestPackage` fallback), complementing the existing
  instrumentation routing (Google → `MundoGoogleAuthActivity`, OAuth
  browser URLs → contained `MundoOAuthWebActivity`, callbacks relayed
  into the guest through stub activities).

## Background-crash fixes (round 2)

- Keep-alive no longer stops during normal guest activity transitions:
  `unregisterGuestActivity` only stops it when no virtual session is
  active (`sActivePackage` empty too). Previously the service could die
  seconds after launch, leaving the game killable in the background.
- `killAppByPkg` / `killAllApps` facade paths now stop the keep-alive
  and release the Wi-Fi lock (killAllApps also force-stops the active
  guest instead of being a no-op).
- Keep-alive notification uses a framework small icon only (host
  adaptive launcher icons are invalid notification icons) and
  `startForeground` failures fall back to a minimal notification
  instead of killing the host process.
- Trim-memory forwarding only runs while a guest activity is alive;
  streamproof guard never touches destroyed activities.
- Core crash recorder: last uncaught Java exception (classes + frames
  only, no messages) is written to
  `Android/data/<host>/files/mundo_last_crash.txt` for phone-only
  diagnosis. Native crashes leave no file — that absence is itself the
  signal the fault is native-side.

## Performance round (hot-path optimization + error surfacing)

- `NativeCore.redirectPath` (invoked from native hooks on hooked
  `UnixFileSystem` operations — i.e. constantly during asset streaming)
  now caches resolved redirects in a bounded `ConcurrentHashMap`.
  Previously every OBB/data poll paid string building + `Files.exists`
  stats, and the first 200 also opened/wrote/closed a debug log file
  from inside the IO path. The hot-path file logging is removed
  (`debugLog` remains for one-off diagnostics).
- `VirtualStorageContext` caches ensured OBB/files/cache dirs per
  wrapper instance — repeat calls skip `exists()` stats entirely.
- `MundoInstrumentation`: `execStartActivity` reflective Method cached;
  native VFS hooks installed once per instrumentation instead of on
  every activity create/resume; guest `AssetManager` (with its native
  cookie) cached per source APK instead of rebuilt per activity.
- `PackageManagerProxy`: removed a per-call `Log.d` in the
  ApplicationInfo rewrite path.
- Error surfacing: stub activity shows a toast when virtual bootstrap
  fails instead of silently finishing to a black screen.

## AAR-contract alignment round

Comparing facade behaviour against the compiled Mundo AAR from the
loader's point of view:

- `isAppRunning` now answers from virtual-session state
  (`MundoEngine.isGuestSessionActive`: tracked guest activities, or the
  guest Application exists for the active package) instead of OS
  process lists, which can never contain the in-process guest. The
  loader's 4-second launch-confirmation poll now sees the running game
  immediately instead of reporting a launch failure.
- Keep-alive service now also starts from `VirtualProcessBootstrap`
  success — the loader's splash-intent launch path never passed
  through `launchVirtualApp`, so background protection was inactive
  for the whole session. `FOREGROUND_SERVICE` is declared by the
  engine manifest itself.
- `killAppByPkg` for the active guest now finishes its activities via
  `forceStopApp` (the observable equivalent of the AAR's guest-process
  kill) instead of a no-op `killBackgroundProcesses` on a package with
  no process.
- Launch path: bootstrap log no longer lists OBB/data directories on
  the launch thread; instrumentation caches reflective `Field`s
  (wrapper resources/theme, activity application, base context,
  package-info, base resources) instead of resolving them per activity.

## Tasks / permissions / OEM robustness round

- **Separate recents cards:** all stub activities declare
  `taskAffinity="${applicationId}.mundo.game"`, so the virtual game
  lives in its own task — recents shows the loader card and the game
  card as two instances, like the compiled-SDK build.
- **No white system permission dialogs:** guest permission queries are
  auto-granted in both proxies (`checkPermission` by guest package in
  the PM proxy; all permissions during an active guest session in the
  AM proxy, previously storage-only). The framework therefore never
  launches PermissionController into the game.
- **PackageManager hook robustness (latest Android / Samsung / Vivo /
  iQOO):** PM installation is retried on later bootstraps until a
  holder accepts the proxy, with a fallback that takes the live
  IPackageManager from the stub activity's PackageManager instance
  when ActivityThread holders are unreachable.
- **Keep-alive cleanup:** swiping the game task away from recents now
  ends the virtual session (`onTaskRemoved` -> force-stop) instead of
  leaving an orphan foreground service.
- **Native load diagnostics:** `libmoot.so`/`libc++_shared.so` in this
  extraction are 4 KB-aligned (PT_LOAD p_align 0x1000), so 16 KB-page
  devices (Android 15+ select hardware) reject them; load failure is
  now logged and the guarded Java fallback carries the engine. Note
  the native layer also refuses to install hooks on/after
  2027-01-01 (device-local, per MundoNative javadoc) — after that the
  engine runs on the same Java fallback by design.

## FPS unlock / display profile / low-end round

- **120 FPS unlock (BGMI/PUBG family):** new `MundoDisplayProfile` in
  the core. Krafton gates BGMI's "Ultra Extreme" (120 FPS) option on a
  certified device-model whitelist plus a display reporting a 120 Hz
  mode, so outside the loader non-listed phones are capped at 60 FPS in
  the game's settings. For `com.pubg.imobile` / `com.tencent.ig` /
  `com.rekoo.pubgm` the profile, applied before the guest Application
  starts and restored when the session ends:
  - presents a certified flagship model profile through `android.os.Build`
    (Galaxy S24 Ultra: `SM-S928B` / samsung / e3q / e3qx / qcom),
  - patches the default Display's info so Java refresh-rate queries
    report up to 120 Hz (synthetic 120 Hz mode added only if the panel
    exposes none),
  - requests the best real display mode ≤120 Hz on every guest window
    (`setPreferredDisplayModeId` + `setPreferredRefreshRate`), so the
    system actually runs the panel at that rate while gaming.
  In-game steps are unchanged: Graphics = Smooth, Frame Rate =
  Ultra Extreme. Actual FPS remains bounded by the physical panel
  (a 60 Hz-only screen cannot show 120 FPS) and by GPU/thermals; the
  engine unlocks the option and the display request, it cannot create
  refresh modes the hardware does not have.
- **Diagnostics:** each apply writes `mundo_display_profile.txt` next to
  `mundo_last_crash.txt` (spoofed model, real max refresh, best mode,
  target FPS); the crash report gains a `display=` line.
- **Low-end smoothness:** the PackageManager proxy no longer copies two
  metadata Bundles on every guest package query (in-place merge with
  copy-merge fallback), resolves the sandbox path and credential field
  once per process, and the 11-host DNS pre-warm moved from loader
  start-up to first guest launch. `GameNetworkOptimizer.getTargetFps()`
  (previously dead code) is now set from the real display modes.
- **Flagships / latest Android:** mode selection uses only real system
  modes (60/90/120/144 panels all handled, capped at 120), APIs are
  version-guarded (23/30), and all framework patching is by-name
  reflective with full restore on session end, so the loader's own
  identity (Android ID included) is untouched outside the game.

## Deep correctness / smooth-experience round

End-to-end audit of the core after the FPS-unlock round; fixes:

- **Same-process relaunch:** the display profile is now re-applied on
  every bootstrap. Previously, after a force-stop restored it, a
  relaunch in the same (still-bootstrapped) process skipped the
  `!alreadyBootstrapped` block and ran without the FPS profile.
- **Host/guest identity isolation:** the Build model spoof is suspended
  whenever a host (loader/stub/auth) activity is in the foreground and
  resumed for guest activities (Instrumentation start/create/resume/
  pause). The loader header/device sheets therefore always show the
  real manufacturer/model, while the guest reads the profile model
  during its own lifecycle. Spoof success now requires `Build.MODEL`
  to read back as the profile value.
- **Display mode selection:** the best real mode is chosen by closeness
  to the 120 Hz target at the physical size (exact 120 when present,
  panel max below, nearest above for 60/144-only panels), with the
  current mode as fallback and `getRealSize` when the current mode is
  unavailable. When the panel has a real 120 Hz mode but the current
  default mode is lower, the reported default mode is corrected to it.
  Synthetic modes are never fabricated with a 0x0 size.
- **Window/surface requests, proper order:** guest windows now use the
  public `LayoutParams.preferredDisplayModeId/preferredRefreshRate`
  path first (only when a value changes, so no forced relayouts), with
  the hidden Window methods as fallback; `applyToActivity` also sets
  the preferred mode directly on guest SurfaceView surfaces.
- **Binder hot paths:** ActivityManager/provider interpreter resolution
  is cached per `Method`, tagged with a registry generation that bumps
  on every `addServiceInterpreter`, so late registrations still apply
  immediately while steady-state calls cost one map lookup.
- **Keep-alive:** the partial wake lock is now screen-aware (released
  on screen-off, reacquired on screen-on) — foreground-service
  importance keeps the process alive without heating low-end devices
  overnight. Notification-channel creation is shared by both builders.
- **Launch smoothness:** orphan-OBB cleanup is deferred 5 s off the
  launch path; bootstrap logging no longer stats directories;
  per-activity info logs removed; `getExternalMediaDirs` cached;
  the display-profile file is written on a daemon thread.
- **Diagnostics:** native VFS-hook installation results are recorded
  (`nativeLoaded` / `vfsHooksInstalled` in the crash report), which
  distinguishes "library loaded but hooks refused" (e.g. the binary's
  post-2026 date cutoff, after which only the Java fallback runs)
  from a load failure (16 KB-page devices).


## Social login round (Facebook Chrome-first + Google hardening)

- New `MundoOAuthBridgeActivity`: guest web-login VIEW intents are routed
  here instead of a bare WebView. Facebook launches a real browser
  (stable Chrome preferred via Auth-Tab capability detection, reusing the
  Chrome Facebook session) and only falls back to an embedded WebView when
  no provider exists. Twitter/X/Discord/Apple/etc. keep the same bridge
  with generic result delivery.
- New `OAuthSessionStore` + `OAuthCallbackValidator`: the bridge registers
  the expected `fbconnect://cct.<guest>` redirect (15-minute TTL, also
  mirrored to SharedPreferences so a process restart while Chrome is open
  still validates). Callbacks are claimed only on scheme/authority/state
  match.
- New exported `MundoFacebookCallbackActivity` (`fbconnect` /
  `itopfacebook*`): validates and completes the session, then the bridge
  (or the callback activity itself if the bridge is gone) hands the
  callback to the guest Facebook CustomTabMain/CustomTab activity through
  the stub pipeline, plus as the bridge activity result.
- `FacebookWebViewViewportFix` applied to guest Facebook/CustomTab
  activities so in-guest WebView verification stays usable.
- Google: guest-bundled `SignInHubActivity` is no longer hijacked (it must
  run in-process to save the account); genuine GMS sign-in/account-picker
  intents are intercepted. Server client-id/scopes fall back to the values
  captured during intent preparation (deep extras scan), so token exchange
  no longer depends on the config-parcel path. Back navigation in the auth
  WebView goes back instead of cancelling.
- `VirtualProcessBootstrap.bootstrap()` now returns a three-state result
  so the bootstrap stub no longer shows the "failed to start" toast after
  a successful launch (or after a stub-delivered login callback).

- Fix follow-up: some devices' browsers abort the Auth Tab/Custom Tab
  launch instantly (unknown auth extras) and returned control with no
  callback, which previously cancelled the login entirely. The bridge now
  sends Auth Tab extras only to providers advertising the Auth Tab
  category, pre-resolves the exact launch intent, and falls back to the
  embedded WebView on ANY provider return without a callback / launch
  failure — the WebView path is the known-working baseline, so the
  external browser step can never make login worse. Bridge decisions are
  logged to `mundo_oauth_diag.txt` in the app external files dir.

- Restore follow-up: FB web login worked at `1c8549f` (#12) and broke at
  `f048566` (#13). That round's PackageManager-hook rewrite could report
  success via a per-activity `mPM` fallback while the global
  `sPackageManager` holder still pointed at the real PackageManager, so
  `queryIntentActivities(setPackage(guest))` silently returned nothing
  and the login callback relay dropped the result. Fixes: the global
  holder is authoritative again (plus an already-hooked guard against
  double-wrapping on retry); callback delivery now checks the guest
  registry (`PackageState.guestPackageInfo.activities`) before PM and
  falls back to direct known-component dispatch through the stub
  pipeline (used by both the WebView relay and the intermediary).
  Routing is restored to the proven WebView activity and the
  FBLoginAbility alias to the intermediary; the Chrome-first bridge
  stays in-tree dormant until the baseline is re-confirmed on device.
- From-scratch reset: the entire login path (instrumentation routing,
  stub bootstrap, BinderHooks, PM/AM proxies, OAuth WebView flow,
  intermediary, Google auth activity/helper, manifest) is restored
  byte-for-byte to the last-known-good #12 (`1c8549f`) state. The
  Chrome-first bridge and callback activity remain in-tree but dormant
  (undeclared, unreferenced). Consequence: post-#12 login-path features
  rolled back with it - stub taskAffinity, permission auto-grant in the
  proxies, PM interpreter/metadata caches, and the display-profile
  lifecycle hooks in instrumentation/bootstrap (MundoDisplayProfile
  itself is retained; re-integrating FPS hooks cleanly is the next step
  once the #12 login baseline is re-confirmed on device).

- Google login round (on the verified #12 baseline; FB/Twitter WebView
  routing untouched): the guest's bundled `SignInHubActivity` is no
  longer hijacked (it must run in-process to save the account); genuine
  GMS sign-in/account-picker intents are intercepted on the next hop.
  Server client-id/scopes now have fallbacks (deep extras scan at
  capture time + activity-level fallbacks to the captured values), the
  stale `oauth_token` cookie is cleared at the domain root too, back
  navigation in the auth WebView goes back instead of cancelling, and
  the ActivityThread result-callback install flag is only set after a
  successful install (so a transient failure retries next bootstrap).

- microG-style Google identity: the token engine already speaks the
  microG master-token protocol; the container now also answers
  Play-services package queries itself (version floored to 240913000
  with real signatures preserved, minimal fabrication only when Play
  services is absent) and reports the same version in the guest's
  `com.google.android.gms.version` client meta-data, so bundled
  availability checks never raise "out of date / update Play services"
  dialogs. An expired master token now re-authenticates quietly via
  EmbeddedSetup with the account email prefilled instead of deleting
  the saved account.
