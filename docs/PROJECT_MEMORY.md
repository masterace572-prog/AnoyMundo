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
- Strings: add to `xlox/app/src/main/res/values/strings.xml`, never
  hardcoded in Java. There is a single brand (Anoy); both build variants
  share the same resources.
- Before pushing Android UI changes, run `ui_quality_gate.py` and
  `check_branding.py` (CI runs both anyway).

## In-container hooks fail open, always

- Anything installed in the virtual game process (`BoxApplication` callbacks,
  `utils/Game*Routing`-style classes) must be wrapped so a failure logs and
  leaves the original SDK behaviour untouched. A hook may never block or
  crash the game launch.
- Prefer the Mundo public API (`MetaCore.addServiceInterpreter` chaining)
  over reflection into the closed AAR. The one sanctioned exception is
  `xlox/scripts/patch_mundo_gate.py` (see "Mundo native delivery gate"
  below): it applies asserted gate and Android class-token bytecode sites
  in each Mundo AAR. Any other AAR change must update the pinned SHA-256
  values in `test_runtime_fixes.py` in the same commit.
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

## Mundo native delivery gate (34597 / 15699) — login returns

Reverse-engineered from the compiled AARs (disassembly of the
`date_24323` engine classes):

- Every activity-launch wrap (`(Intent,String,IBinder,ActivityInfo)`),
  the stub-pool allocator `(String,String,String)`, one `(String,I)I`
  helper, and the `()Z` flag getters are gated on
  `Boolean.parseBoolean(MNative.get(<gate>, null).toString())`:
  gate **34597** (normal core, `ldc`) / **15699** (lv10, `sipush`);
  class resolution uses **34604**/**15706** with hex keys. LV10 has four
  raw-byte-verified sites whose result feeds `Class.getConstructor` and is
  also used as its own constructor parameter type. The following casts and
  signatures require `ComponentName` (five-argument `公关.赋能`), `ActivityInfo`
  (the wrapper), `Intent` (`公关.响应`), and `ApplicationInfo` (`高地.赋能`).
  These sites are replaced by their existing `Class` constants; do not patch
  the numeric `体系.闭环` calls into class tokens.
- A null/non-"true" answer makes the wrap return **null**; callers
  (`i6`-family `(Intent,String)V` helper, `MundoIntermediary` launch
  helper) silently return without starting anything. This is why
  FB/Twitter web-login completed in the browser but nothing landed in
  BGMI, on both flavors, with no crash or log.
- `xlox/scripts/patch_mundo_gate.py` flips each gate `ifne` to an
  unconditional `goto` past the null/-11 return and turns the `()Z`
  getters into `iconst_1; ireturn`. It replaces each ten-byte native
  class-token sequence with `ldc_w Class` plus seven NOPs, preserving all
  branch and exception offsets. It asserts the exact bytes at every site,
  aborts on drift, and is idempotent; `--check` verifies a patched AAR.
  `test_runtime_fixes.py` enforces the pinned bundled AAR hash, `--check`,
  and byte-for-byte reproducibility from the tracked original AAR.
- Delivery chain after the fix: app WebView return → core-owned
  `FBLoginAbility` alias → `MundoIntermediary` (fbconnect direct,
  others via `android.intent.extra.INTENT`) → `i6` wrap → stub
  `ActivityInfo` + binder transplant (`x0` extras
  `mundo_base_bundle`/`mundo_base_string`) → guest activity.
- Open item: the Facebook app's key-hash list must contain the release
  signer's base64 SHA-1 (CI step "Print Facebook key hash for the
  release signer") or Facebook itself rejects the login.
- Provider auth can still escape as a Custom Tab **locked to the
  browser package** (`setPackage("com.android.chrome")`): a
  package-locked intent cannot be preempted by chooser priority or
  manifest filters, and the compiled core's service-interpreter chain
  does not reliably fire for it. `utils/ProviderLoginBinderProxy`
  therefore wraps both activity managers — `IActivityManager`
  (`gDefault`) and `IActivityTaskManager` (generic static-Singleton
  scan; modern Android routes starts through `activity_task`) —
  plus the `ServiceManager` binder cache, with reflective proxies
  (installed from host startup,
  virtual-process start, and post-init) and rewrites provider-entry
  VIEW intents in `startActivity*` to the contained loader WebView,
  delegating every other call untouched (the container's stub swap
  still runs in the delegate). Fully reflective on purpose: the
  compileSdk 36 stubs already changed the `Instrumentation` method
  signatures, so subclassing them is not version-stable. Layer order:
  binder-proxy intercept → AMS service-interpreter hook → manifest
  catcher (`ProviderLoginCatcherActivity`, provider OAuth paths only)
  → contained loader WebView (the built-in locked browser; no
  external browser app is bundled or used for provider login) →
  direct guest delivery (core intermediary fallback). Install
  outcomes and intercept hits (host names only, never URLs) surface
  via `ProviderLoginBinderProxy.statusSummary()` in
  `LibManager.diagnostics()` and the `MAct` support sheet
  ("Login fix:" line) for on-device diagnosis; the proxy is also
  re-asserted immediately before every game launch in `MAct`.
  On-device evidence (Android 17 / API 37, SM-S921B): proxies
  installed (`already`) yet zero hits — the container core can
  capture the real service before the wrap, so
  `utils/ProviderLoginInstrumentation` adds the same rewrite at
  `execStartActivity` (runtime-probed reflective delegate; the
  compileSdk 36 stubs no longer expose it). Status is persisted to
  `login_fix_status.txt` (process name + pid + counters) so the host
  support sheet can report the guest process state: `seen/view`
  hosts distinguish "never reached the funnel" from policy misses.
  Device evidence round 2 (same device): guest process
  `com.pubg.imobile` reported all layers `already` with hits/view
  still zero — the core captured the real services before the wraps.
  Both layers therefore also splice into delegate fields of proxies
  the core already installed (order-independent), and the status
  line carries outermost chain class names (`ichain`/`achain`).
  Device evidence round 3: `ichain=w achain=$Proxy12`, still
  hits/view zero — `w` is not in either Mundo AAR (guest-SDK/core
  dex loaded at runtime) and late init overwrites one-shot wraps
  (presence in a delegate field does not guarantee invocation).
  Round 3: instrumentation always takes the outermost slot and a
  1s guard thread in the guest process re-asserts all layers plus
  periodic service-interpreter re-chaining; status gains `re=`
  (wrap-event count) and depth-4 chain walks.
  Device evidence round 4: `proc=com.xlox:stub2 ... ichain=w
  achain=$Proxy15>出击>$Proxy4 re=2 hits=0`. Root causes found:
  (1) release R8 renamed ProviderLoginInstrumentation to `w` and
  renamed its hidden execStartActivity override, so ART never
  dispatched to it (superclass impl ran) — fixed with a proguard
  keep; (2) the engine handler (`出击`) translates intents before
  delegating, so surgery inside its delegate only saw translated
  stub intents — services now always take the outermost singleton
  slot, guard thread restores within 1s.
  Device evidence round 5: guest proc, `ichain=
  ProviderLoginInstrumentation` (keep works), `view=in-comm1.globh.com`
  hits=0 — funnels fire for some HTTPS VIEWs but no login intent
  matched/was seen. Round 5 adds shape diagnostics: `starts=`
  (ATM/AMS handler count), `execs=` (instrumentation dispatch
  count), `seen=<action>/<scheme>/<host>/<targetPkg>` for the last
  externally-visible start (host/package only, never path/query).
  Device evidence round 6: guest `seen=VIEW/https/
  in-comm1.globh.com/com.android.chrome starts=6 execs=3 hits=0` —
  Chrome-targeted VIEW starts DO traverse both funnels, but the
  SDK broker host is no provider domain so policy passed it
  through to Chrome. User directed full lock-in: no external
  browser for guest web starts. Round 6: GameWebPolicy.
  isLockedExternalWeb (known browser packages or untargeted
  http/https VIEW, game-target excluded) applied in both the
  proxy funnel and the service-interpreter layer; auth-entry
  handling unchanged. FB/X clone parity via the same funnels.
  Device evidence round 7: host proc `hits=14 ... seen=VIEW/https/
  in-comm1.globh.com/com.xlox` — lock-in works, external web starts
  now target the loader instead of Chrome. Round 7 adds WebView
  flow counters (opens/pages/callbacks/returned/errors/last host)
  via GameWebLoginActivity.webLoginSummary(), shown as a `Web
  login:` support line, to verify the return dispatch completes
  the sign-in inside the cloned game.

ROUND8: device `Web login: opens=5 pages=6 callbacks=5 returned=5
errors=0 last=in-comm1.globh.com`, game still not logged in. Pages
never left the broker host: https broker redirects were consumed
as callbacks (mayBeCallback allows https) and dispatched returns
before the provider page loaded. Fix: http/https always LOAD_WEB
in the loader WebView (isWebPage guard in GameWebNavigator); only
app-scheme callbacks forward to the game. Summary gains direct=/
inter= delivery counters and cb=<scheme>://<host> last-callback
shape. GameWebFlowTest updated accordingly.

ROUND9: device `opens=1 pages=6 callbacks=1 returned=1 direct=0
inter=1 cb=itoptwitter1450://twitter-auth` — real X callback
scheme is itoptwitter1450 (not twittersdk), direct probe missed
(BROWSABLE category), intermediary handoff taken. Round 9:
multi-probe guest-handler resolution (BROWSABLE+DEFAULT, DEFAULT
only, unpackaged) with probe=ok1/ok2/ok3/none diagnostic; direct
delivery first when a handler resolves, intermediary fallback.

ROUND10: device `cb=itoptwitter1450://twitter-auth probe=none
direct=0 inter=1`, game still not logged in. Full RE of the
delivery chain (normal + lv10 AARs): MundoIntermediary dispatcher
(EXTRA_INTENT inner + java.lang.String user extra, o5.query,
single-candidate launch helper i6 wrap only when user non-null,
multi-candidate AlertDialog), o5 core query (component static /
package map / all-packages via Function4 e5 -> i0 impl y1 ->
IntentResolver port v0 with scheme/type/action indexes), and
MetaPackageManager.resolveActivityInfo delegating to the same o5
query. Implicit query returns none for the SDK callback on device
despite correct shapes. Round 10 restores the device-verified
f4e6ec9 mechanism (resolve handler, explicit component,
NEW_TASK|SINGLE_TOP, MetaActivityManager.launchIntent) with a
proper resolution sweep: 7 intent-shape query variants with hit
counts (q=), activity-list name scan fallback (act=/named=),
probe= records the winning shape; intermediary remains fallback.
Proper error handling: 7s watchdog after dispatch surfaces the
existing styled error + new Try again button (same
Widget.Anoy.Button.Text style) that reloads the initial login URL;
close button unchanged.

## 4.5.0 clean release (X/Twitter dropped, LV10 permanent)

User decision: abandon all X/Twitter login work (rounds 3-10
login-fix hacks never achieved device-verified in-game X login).
Deleted: ProviderLoginBinderProxy, ProviderLoginInstrumentation,
ProviderLoginCatcherActivity, browser-lock (isLockedExternalWeb/
BROWSERS), resolution sweep + watchdog + diagnostics counters in
GameWebLoginActivity, "Login fix:"/"Web login:" support lines.
GameWebLoginActivity reverted to the clean baseline: resolve the
guest handler (BROWSABLE+DEFAULT -> DEFAULT -> bare probes),
primitive extras, NEW_TASK|SINGLE_TOP, delivery via
MetaActivityManager.launchIntent(scoped, USER), core intermediary
fallback for fbconnect. Twitter hosts/schemes removed from
GameWebPolicy/GameLoginRouter/manifest alias; Facebook clone in
the loader WebView is the baseline flow again.
Removed the normal 'anoy' flavor + mundo-release.aar permanently:
'anoylv10' is the only flavor (versionCode 45 / versionName 4.5.0).
patch_mundo_gate.py is LV10-only (gate 15699 sipush). CI builds one
signed APK; the release asset keeps the panel-expected name
Anoy-XLOX-loader.apk (content is the LV10 build), so the panel
update flow is unchanged. Device-ID changer untouched.

Merge note: PR #15 merged arena/8caf8b48-anoymundo into main
(merge commit 765ff37) so the 4.5.0 LV10 release and the panel
site deploy from main. First main build hit a Maven Central 429
downloading a Robolectric jar (infra flake; same tree was green
on the arena branch) — retriggered via this follow-up merge.

## FB clone + Via login helper (from JALBA analysis)

User uploaded JALBA.zip (another Mundo loader, normal AAR) whose
Facebook login works by cloning the REAL Facebook app
(com.facebook.katana/lite) into the virtual space
(MetaApplicationInstaller.cloneApp/installAppByPath(s), splits
staged; MetaActivityManager.launchAppWithSplash) — no WebView and
no intent interception. LV10 exposes the identical APIs/signatures
(verified in the AAR). Ported as utils/GuestApps in our code style.

New login flow:
- GameWebRouting now also contains EVERY guest web link
  (GameWebPolicy.isGuestWebLink), so nothing opens in host Chrome.
- Auth-entry links with no in-game handler open the choice screen
  in GameWebLoginActivity (app-styled): "Facebook app login"
  clones FB from the device then hands the original game intent
  back to the engine (launchIntent, user "0"); "Web login" clones
  the bundled Via APK (assets/via.apk, single-APK, no splits) into
  the virtual space as a login helper (never a host browser) and
  opens the link there. Clone failures show plain errors with the
  other route still available; the contained WebView remains the
  last-resort fallback. Manifest gained <queries> for katana/lite.
- If Facebook app login is chosen the FB app is cloned; web login
  does not clone Facebook at all.

4.5.1 follow-up (same day): user removed the login choice screen.
Facebook is now ALWAYS the cloned app (pre-cloned at setup via
GuestApps.prepareLoginHelpers from MAct permissionsGranted/onCreate,
so the first in-game attempt works); missing FB shows a proper
error + Try again instead of any web variant. Web login (Via
helper) serves every non-Facebook auth link (Discord, Twitter web,
generic OAuth) and all plain game links. Twitter APP login is
untouched (non-web starts pass through to the engine/host as
before). GameWebPolicy.isFacebookAuth distinguishes FB entries.

Redesign landed (4.5.1, code 46, CI 53154852320 SUCCESS): choice screen
removed; FB auth goes straight to cloned FB (redispatch original intent,
launch fallback, proper error + Try again if FB missing/failed);
GuestApps.prepareLoginHelpers pre-clones FB+Via at setup
(MAct permissionsGranted + onCreate; guest_login_helpers pref remembers
success; silent retries, never blocks setup); Via handles all non-FB web
logins/links; Twitter app flow untouched. Awaiting user device test.

4.5.2 error-handling hardening (code 47): GuestApps now verifies clone
completeness (base+splits readable/non-empty), refreshes a stale clone
when the host FB/Via was updated (uninstallAppFully inside the virtual
space only, never the game) after a free-space check (keeps the old
clone when refresh has no space; NO_SPACE otherwise), polls after each
install attempt (engine may finish async), dedupes concurrent
ensure* calls into one run per helper, and a watchdog (120s FB / 90s
Via) reports TIMED_OUT + interrupts instead of an endless spinner.
Via asset extraction is atomic (tmp+sync+ZIP-verify+rename) with a
delete-and-re-extract retry, and host-Via failure falls through to the
bundled APK. prepareLoginHelpers always re-verifies on a worker now
(the guest_login_helpers flags are records, not skip gates), so an
updated app or a cleared virtual space re-clones automatically at
setup. DeviceIdentity saves are fsynced (file + directory), verified
by read-back before reporting success, guarded by a time-bounded
cross-process file lock, and corrupt state self-heals to "original";
markApplied/markCleared failures are logged. GameDeviceIdentity fails
open instead of throwing when invoked pre-chaining. FB failure panel
messages are now specific (not-installed / no-space / too-long /
prepare-failed) with Try again; misleading "continue with web login"
text removed. OBB random folder explained: the engine's virtual
storage root inside Android/obb/com.xlox/<generated id>/... — stable
per install, different per device, never delete/rename.
4.5.2 shipped: CI 53156824766 SUCCESS after two compile-fix rounds
(SDK36 removed ApplicationInfo.versionCode + PackageInfo.longVersionCode
-> PackageInfoCompat; Os.open returns FileDescriptor). Release
loaders-v4.5.2-47 published (Latest, asset 13,634,501 B). Note: push
events preserve an existing same-tag release; each version bump creates
its own tag/release. Awaiting user device test of 4.5.2.

4.5.3: Via first-run welcome no longer needs a manual Agree tap.
Reverse-engineered bundled Via 5.6.1 (androguard): Shell activity gate
reads int pref "agreement2" (default 0) from SharedPreferences file
"settings" (backend class h.a.y.j.e); Agree writes 1 via settings
D(1)->E2 (dual-write to in-memory cache f + settings file). Resolution
falls through cache->settings, so seeding settings.xml suffices.
GuestApps.preAgreeVia writes/merges agreement2=1 (atomic tmp+rename,
preserving other entries, no-op when already 1) into the clone's
shared_prefs via MetaStorageManager.obtainAppDataDir(VIA, 0) (+String
overload fallback), called on every successful installVia path
including the already-cloned setup pass. Fail-open: any failure keeps
the manual tap. Version 4.5.3 (48).

4.5.4 crash-hardening for latest Android (code 49): GameWebRouting.redirect
wrapped so it can never throw into the game's startActivity; GameWebCallRouter
fails open on redirector throwables and returns primitive defaults when
unchained; GameWebLoginActivity creates its fallback WebView lazily
(FrameLayout container) so FB/Via paths never touch WebView (a broken
WebView provider can no longer break login), navigate() never throws
into clients, engine calls catch Throwable; GuestApps.prepareLoginHelpers
memoizes successful verification for 5 min per process (login-time ensure
still verifies for real). Host app has no FGS/receivers; CI native-alignment
gate covers 16KB page devices. Awaiting device test.

4.5.5 crash diagnostics for Android 17 launch crashes (code 50): user on
Android 17 / Samsung S24 sees BGMI launch crash + host "Something went
wrong with Anoy" dialog. No stack was obtainable before (CrashSignal
records only a marker, prompt suppressed in loops). Added CrashLog:
sanitized (URLs redacted, truncated) stack to crash_last.txt in the
app-specific external files dir (crash_prev.txt rotation), written by
the CrashSignal handler now installed at Application startup in every
process (double-install guarded; crash counter resets on clean start).
BoxApplication static lib load + attachBaseContext engine call broadened
to Throwable. Support report now includes the redacted loader load error
(LibManager.lastLoadError) for Android 17 read-only/alignment refusals;
crash stacks stay OUT of the report per privacy rule (user shares the
file manually). Next step needs the user's crash_last.txt / report.

4.5.6 (code 51): user clarified the crash is the GAME process at launch
on Android 17 (host fine), and no crash_last.txt was found (guest
external dir is container-redirected; native guest crashes never reach
the Java handler). Hardened the guest entry: BoxApplication's virtual
process callback now runs fully inside an outer Throwable guard with
CrashLog capture; LibManager.diagnostics can never throw and reports
enabled=; CrashLog mirrors to internal files dir as well as external.
Added Settings > App > "Loader library" toggle (LibManager.KEY_LIB_ENABLED,
default on): off = game launches without System.load of the panel
library — the bisect that separates library-native crashes from engine
Android-17 incompatibility, and a workaround either way. Awaiting user
bisect result + crash_last.txt (search filename in file manager).

4.5.7 (code 52): Via Twitter/Discord authorize no longer stops on the
"open in app?" confirmation. Reverse-engineered bundled Via 5.6.1: the
prompt is built in Lh/a/v/s8$j;->I(...) when a cross-domain http(s)
redirect is not pre-approved (per-site rule, else webflag bit
0x08000000 in settings.xml; default 96495261 has it off) — OK calls
J(tabId,url) -> d.a.q(url), which opens the game. No preference
auto-opens (bit on = load inside Via instead), so utils/ViaPatch now
bytecode-patches classes.dex at clone time: locates s8$j.I by
name/descriptor, verifies the exact opcodes around insns+172..280,
replaces the dialog block with invoke-direct J + return 3 (nop fill),
fixes dex SHA-1/Adler32, rebuilds the APK with signatures stripped.
Fail-open: any layout mismatch installs the original; an engine
rejection writes via-ao.disabled and retries the original once.
Host-cloned Via path unchanged (unpatched). Verified offline by
mirroring the patch in Python + androguard disassembly of the patched
method. Android 17 crash bisect (4.5.6 Loader library toggle) remains
parked pending the user's device result.

4.5.8 (code 53): delivery of the 4.5.7 auto-open patch to devices
whose Via clone already exists (installVia early-returned on a
cloned+fresh Via, so the patched build would never install).
ViaPatch.needsRefresh (no via-ao.installed / via-ao.disabled marker)
makes installVia uninstall the old clone once and install the
patched build; every successful install path (patched, original
fallback, host clone, fresh retry) settles the marker, so the
refresh happens exactly once and never loops. The one-time cost is
the old clone's session data (agreement re-seeded by preAgreeVia).

4.6.0 (code 54): bundled Via deleted (asset, ViaPatch, all clone/pre-agree
machinery in GuestApps). Web logins now use the loader's own contained
browser (GameWebLoginActivity): header bar with Back + read-only URL
(displayUrl strips query/fragment) + Close ("Back to game"); fbconnect
and other scheme redirects are handed to the virtual game by the existing
navigate()/returnToVirtualGame delivery. Facebook login defaults to this
browser on every Android version; the cloned FB app is optional via
Settings > App > "Facebook app login" (default off; turning it on shows
a warning — Android 17-specific crash-risk text on API 37+) with manual
"Install Facebook clone" / "Remove Facebook clone" rows (status text,
confirm dialogs, async GuestApps.ensureFacebook/removeFacebook with
snackbar feedback). Setup pre-clone runs only while the toggle is on.
Loader library toggle removed per user (library always loads;
KEY_LIB_ENABLED/isLibEnabled gone, diagnostics no longer reports
enabled=). User's device test pending: FB weblogin redirect into the
game + Twitter/Discord authorize in the built-in browser (no OK prompt
anywhere now — redirects hand off directly).

4.6.1 (code 55): device report — Twitter weblogin completed and the
game opened, but nobody stayed logged in; FB weblogin also misbehaved
around tokens. Cause found in returnToVirtualGame: it launched the
resolved guest handler directly FIRST, dropping the game's pending
login transaction (activity-result linkage), so callbacks arrived
with no session. Delivery order flipped: engine core intermediary
(MundoIntermediary handoff) first — it preserves the transaction and
cold-starts the handler itself — direct launch only as fallback.
FB settings collapsed to one switch per user: ON = install clone
(after warning), OFF = uninstall clone; install/remove rows removed.
FB weblogin "token" error exact text still unconfirmed (asked user
for screenshot/wording; a relay prompt for an external AI was also
provided) — if it persists after this delivery fix, next suspects
are FB dialog requirements in embedded WebView (display/app settings).

4.6.2 (code 56): Facebook web login now uses a Chrome Custom Tab
(androidx.browser 1.8.0) — FB rejects OAuth in embedded WebViews
(external review consensus). The fbconnect:// redirect is captured
by the existing core FBLoginAbility alias (MundoIntermediary), which
delivers it into the guest with the transaction intact; an app-side
capture activity was considered and rejected as a duplicate handler.
GameWebLoginActivity stays non-exported (compiled-manifest checks
unchanged); deliverReturn extracted as a shared static. Scheme-only
callback logs (intermediary vs direct) added for device diagnosis —
no tokens/URLs logged. Twitter session fix (4.6.1 intermediary-first)
awaits user retest; if still lost, next suspects per external review:
guest process idle-kill during the browser round-trip.

4.6.3 (code 57): Via helper restored for non-Facebook web logins.
User device report on 4.6.2: Twitter weblogin completes in the
built-in browser but the game session is never established
(intermediary-first delivery did not fix it); user: "via wala seen
hi best tha, kamse kam kar raha tha login wo". Restored from 4.5.8:
bundled via.apk asset (blob-identical), ViaPatch auto-open build,
GuestApps Via machinery (ensureVia/openLinkInVia/preAgreeVia/
verifyApk, parallel Via watchdog so the FB machinery is untouched),
setup pre-clone of Via in prepareLoginHelpers. GameWebLoginActivity:
non-FB web logins open in cloned Via; contained browser only as
fallback (helper unavailable -> game_login_helper_fallback text +
built-in page). FB paths unchanged (Custom Tab default, clone
optional via switch) — FB without clone still shows the same red
warning per user; exact error screenshot still requested.

4.6.4 (code 58): Chrome Custom Tab removed entirely per user
report (Chrome caused the login failure on device). Facebook web
login (clone OFF) now uses the cloned Via helper like Twitter;
contained browser only as fallback. androidx.browser dependency
dropped; startCustomTabFlow/startBrowserFlow deleted
(fallbackToWebView supersedes).
Also checked per user: (a) tuyafeng/Via on GitHub is a
localization-only repo (no releases, no APK in tree) — latest Via
APK is only distributed via via-browser.com, unreachable from the
sandbox; user to upload latest via.apk into the repo (root or
incoming/) and it will be swapped in. Current bundled Via 5.6.1
stays (proven on user device).
(b) Root mundo-release-lv10_patched.aar verified as the UNPATCHED
original (patch_mundo_gate --check fails: goto bypass missing at
pc 36); xlox/app/libs AAR is the gate-patched build. Per the RE
docstring in patch_mundo_gate.py, unpatched LV10 gates return
null when the native flag is not "true" and the intermediary
silently drops fbconnect returns — swapping to the original
would regress Facebook delivery, so the patched AAR is kept.

4.6.4 addendum: user uploaded Via_7.7.0.apk at repo root
(ce48b50) — verified mark.via.gp 7.7.0 (verCode 20261222,
minSdk 21) vs bundled 5.6.1. Swapped into assets/via.apk; root
duplicate removed. ViaPatch auto-open site (h/a/v/s8$j) does not
exist in 7.7.0 (fully re-obfuscated, 7688 classes) — tryPatch is
fail-open and returns null, so original 7.7.0 installs and the
auto-open confirm may need a manual tap. Added asset fingerprint
(via-asset.stamp CRC32): existing clones refresh once when the
bundled asset changes, and extraction never reuses the previous
asset's file.

4.6.5 (code 59): Twitter via Via 7.7.0 now works on device; FB
weblogin in Via completes but never reflects in game and the game
does not auto-open. User checked original BGMI outside the loader:
Open supported links is enabled with h5.battlegroundsmobileindia.com
verified. Diagnosis: the FB return lands on that h5 https App Link
(not only fbconnect://); inside the Via clone the https return is
just loaded as a page (and any fbconnect return is resolved
guest-side, bypassing the host MundoIntermediary), so the game
never receives it. Routing was traced and clears fbconnect/h5
returns in the game process (contain() is https-auth-entry only).
Fix: FB web login (clone OFF) returns to the contained browser
where the return can be intercepted — fbconnect via the navigator,
h5 https via new GameWebPolicy.isGameWebReturn checked first in
navigateInternal, both delivered by deliverReturn
(intermediary-first). WebView UA "; wv"/"Version/4.0" tokens
stripped so the FB dialog loads (stock WebView UA got the error
page). Twitter/non-FB unchanged on cloned Via.

4.6.6 (code 60): user screenshot (Via 7.7.0, iTOP Web Login ->
"Login success!" + bottom bar "Allow website to open BGMI? OK")
proved the return DOES fire from Via — it stops at Via's external-
open confirmation. User wants FB also via Via (Twitter/iTOP works
through Via) and auto-open without the tap. RE'd Via 7.7.0 with
androguard: Lek(WebViewClient).shouldOverrideUrlLoading delegates
via Lek.a -> de0$a$a.a -> Lg5.n/I -> Lmark/via/browser/d$q;.n
(Fragment). d$q.n prompt block: insn73 new-instance Lrp; (listener
<init>(d$q,I,String) @276 invoke-direct), insn75 @282 invoke-static
ab2.t(ctx,textStr,res,res,listener) shows the bar, insn76 return 1.
Lrp.onClick calls static d$q.J(d$q,I,String,View) which opens the
URL (tab-id checked) — View param unused. No branch targets
insns 73-76 (verified by raw unit-offset walk). New ViaPatch site2
(patchDex77): replaces insns 276..288 with const/4 v3,#0 +
invoke-static J{v6,v7,v8,v3} + NOPs; anchors = opcodes at
272/276/282/288 (0x0522/0x4070/0x5571/0x010f) + initId (34069) +
promptId (351) method refs, registers=9, tries=0. Simulated in
python on the bundled dex and re-disassembled with androguard:
correct. Also fixed site1 invoke word-count encoding (0x0370 ->
0x3070; count is bits 12-15 per 7.7.0 compiler bytes — site1 may
never have applied on device, fail-open covered it). FB web login
back to Via (contained browser + h5 capture remain fallback only).

4.6.7 (code 61): user device report after 4.6.6 — Twitter via Via
works but the "Allow website to open BGMI?" prompt still appears
and OK sometimes does not log in / game does not auto-launch; FB
still not reflecting. Root cause: clones installed by 4.6.4
(7.7.0, patch not yet existing) carry the settled marker
(via-ao.installed) and the asset CRC is unchanged in 4.6.6, so
installVia early-returned forever and the auto-open patch never
installed. Fix: ViaPatch per-asset patch state (via-ao.patched /
via-ao.attempted stamped with the bundled-asset CRC):
needsPatchRefresh triggers exactly one clone refresh per asset
when the patched marker does not match; markAttempted on every
successful install path prevents retry loops when patching is
unavailable/rejected. User screenshots also show original-game
paths: FB = in-game dialog (native FB login), X = Chrome Custom
Tab authorize — loader equivalents remain Via clone (web) and FB
clone (native, toggle ON). Chrome cloning rejected: same VA
return-delivery problem plus heavy footprint; contained browser
already exists as fallback.

4.6.8 (code 62): Astra 6.3 max review relayed by user. Verdict
cross-checked against codebase: our Via->guest return IS the
guest-to-guest path (a) Astra prefers; auto-confirm fires the
identical intent as the manual tap (verified in Via bytecode:
listener onClick -> static J), so transaction semantics are
unchanged by removing the tap. Host WebView (b) already demoted
to fallback; Chrome Custom Tab (c) already removed per user
order + VA App-Link limits. New evidence needed per Astra:
transaction lifetime / activity recreation — Twitter OAuth1
request-token secret lives in the game process, so a process
death during the Via round-trip opens BGMI without a session;
Android 17 BAL also limits auto-foreground. Added non-sensitive
lifecycle diagnostics only: Web login start (fb/clone/user/PID),
Via helper ready/unavailable, contained-browser use, callback
delivery (scheme/gameRunning/gamePid) in GameWebLoginActivity,
callback-scheme sightings in game process (GameWebRouting).
No URLs/tokens logged; no behaviour change. Next: user tests
4.6.7/4.6.8 — prompt gone? PID stable across login? If PID
changes, keep-alive mitigation is the follow-up; if PID stable
but callback scheme never seen in game, back to delivery path.

4.6.9 (code 63): prompt still present on device after 4.6.7.
Caller scan of ab2.t/u in Via 7.7.0: only ONE external-open
prompt site exists (d$q.n, already patched) — so the running
clone must be unpatched. Two bypass paths found in installVia:
(1) fresh install with host Via present clones the HOST build
(unpatched) and 4.6.7 marked it attempted, blocking the bundled
patch forever; (2) same for pre-4.6.7 host clones. Fix:
needsPatchRefresh gains a one-time force generation (rescue
refresh even when attempted==stamp, consumed by the next
bundled install's markers); host-clone path is skipped while a
patch refresh is pending and no longer writes attempted.
Support report gains "Via clone: cloned=.. patched=.. attempted=
.. forced=.. disabled=.." (booleans only) via
GuestApps.viaCloneState/ViaPatch.patchState so the next device
report shows the state without logcat. viaAssetStamp falls back
to asset length if CRC read fails.

4.6.10 (code 64): user parked FB weblogin ("leave it, TW fine") but
asked for one new attempt: own browser, no Chrome, logins must
work in it, else fall back. Verified origin/main is 4.5.0 (host
WebView, no Via/FB clones at all) — reverting there now would
break the working TW-via-Via path, so the attempt is isolated:
new LoginBrowserActivity (dedicated screen, Close + read-only
address, palette colours, LinearProgressIndicator) used ONLY for
Facebook web login when the FB clone switch is off. Versus the
4.6.5 contained browser it adds popup hosting
(setSupportMultipleWindows true + onCreateWindow child WebView),
the same FB UA strip, and direct delivery of the bgmi https
return host + fbconnect schemes via GameWebLoginActivity.
deliverReturn. Twitter/generic logins stay on cloned Via
unchanged; contained WebView remains last-resort fallback.
Manifest entry non-exported, mirroring GameWebLoginActivity.
If FB still does not log in on device, per user order FB web
login is dropped entirely (FB = clone switch only) — TW path
untouched either way.

4.6.11 (code 65): user order — remove Via entirely and run
Twitter/iTOP login in the loader login browser too. Deleted
assets/via.apk, ViaPatch.java, and all Via machinery in
GuestApps (installVia/ensureVia/openLinkInVia/preAgreeVia/
asset stamps/watchdog twins/unused imports); prepareLoginHelpers
now pre-clones only the optional Facebook helper; support-report
Via line removed. GameWebLoginActivity routing: cloned-Facebook
(when enabled) else LoginBrowserActivity for EVERY web login
(Facebook web, Twitter/iTOP, generic); contained WebView stays
last-resort fallback. Branding gate inverted (Via absent).
Note for device retest: host-browser Twitter sessions failed in
the 4.6.0 era; the new browser adds popup hosting the old
contained one lacked. If TW session drops again, the remaining
fixes are guest-side delivery or restoring Via — user call.

4.5.0-66 revert: user ordered a return to the main-branch source
without any browser/login fix rounds. The whole xlox/ tree was
restored from origin/main (4.5.0, PR #17 merge); arena-only files
(LoginBrowserActivity, GuestApps, CrashLog) deleted. Only
deviation: versionCode 45 -> 66 (versionName stays 4.5.0) so the
build installs over the 4.6.x line instead of being blocked as a
downgrade; test version asserts updated to match. CI workflow
and docs/ intentionally kept from the arena branch (release
pipeline + this history). All 4.5.1-4.6.11 work remains in git
history on this branch if ever needed again.

4.5.0-67: user order — Facebook must use the same link-opening
path as Twitter, FB's own path removed completely, then merge
to main. Found the sole difference in the main baseline:
GameWebRouting preferred the game's embedded handler (which
only Facebook resolves inside BGMI, and which fails in the
container) and let resolved game-target intents proceed
unchanged; Twitter fell through to the loader WebView, the
path that works. Removed both branches plus their imports:
every authentication entry now opens GameWebLoginActivity
identically. Test asserts inverted (no resolveActivityInfo /
inGame preference), Java flow test renamed. versionCode 67.

4.5.0-68: user clarification with screenshots — the working
Twitter web login is the cloned Via browser (Via menu visible
in shot), while Facebook still opened the loader-made browser
("game web login" header). Restored the proven 4.6.9 Via stack
from git history (e9e4ba0: assets/via.apk 7.7.0, ViaPatch with
auto-open sites + force refresh, GuestApps clone machinery)
onto the main baseline: GameWebLoginActivity now opens every
auth entry in cloned Via via ensureVia/openLinkInVia, with the
contained WebView load as fallback when the helper cannot be
prepared/launched. GameWebRouting keeps the code-67 unified
routing (no embedded-handler preference). Manifest <queries>
for mark.via.gp/facebook packages; gitignore negations for the
asset. FB-clone settings path intentionally not wired: FB uses
exactly the Twitter path, per user order.

Clean stable (4.5.0-69): user closed the whole browser/login-fix
chase — no Via, no FB clone, no made browser; Mundo runs fully
stock so the app stays crash-free. Removed the code-68 Via
restore (asset, ViaPatch, GuestApps, activity Via flow, manifest
queries) back to the main baseline, and replaced the gate-patched
libs AAR with the original unmodified Mundo LV10 AAR from the
project root (sha256 444ddcee...263f6e4, byte-identical to root
copy; runtime test now enforces that identity instead of the old
gate-patch check). versionCode 69. Old fix-era releases deleted
per user order; only this clean stable release is kept. Merge to
main is parked until the user tests and approves.

4.5.0-70 proper revert: user spotted Facebook still opening the
loader "game web login" screen — correct: the clean-stable build
kept the merged code-67 routing (embedded-handler preference
removed), so FB landed in GameWebLoginActivity like everything
else. The "game web login" screen itself is main's original
loader activity (our LoginBrowserActivity was already deleted),
but FB reaching it was the un-reverted 67 change. GameWebRouting
now restored byte-identical from original main 1220964 (embedded
handler preferred again, resolved game targets left alone), so
FB uses Mundo/game's own handler exactly as stock main does.
versionCode 70; the -69 release is deleted as superseded.

LV10 decompile + FB knob (4.5.0-71): proper CFR decompile now
runs in CI (.github/workflows/decompile-lv10.yml, JDK21+CFR0.152,
commits sources back to lv10-explore/decompiled/, 521 files).
Exploration found the engine's own FB switch: IMundoProcessCallback
.shouldInterpretFacebookBrowser() (default false, loader never
overrode). When true, engine init (段位.响应 -> 留存.赋能) disables
FB SDK LoginBehavior native modes (katana/lite/instagram/gettoken)
for PUBG-family guests incl com.pubg.imobile, forcing browser
fallback inside the container. Integrated host-side only:
BoxApplication returns true; AAR remains unmodified original.
Full findings in lv10-explore/FEATURE_REPORT.md (gate 15699
options, MetaCore crash-log APIs as next candidate). versionCode 71.

4.5.0-72: MetaCore crash-report APIs integrated from the
decompiled sources — enableCrashReport() at host startup
(BoxApplication, guarded), obtainAllCrashLogs() census (count +
KB only, never contents/paths) in the allowlisted support
snapshot (MAct.engineCrashSummary). clearAllCrashLogFiles left
unwired. Gate-15699 AAR patch deliberately NOT re-applied:
stock activation already delivers returns on device (TW works),
and the clean-AAR policy stands; revisit only if FB/TW returns
drop on the FB-knob build.

4.5.0-73: device evidence after the FB knob — FB browser login
completes, but on redirect the game lands on a blank BGMI-titled
screen: the return is dropped at delivery gate 15699 (decompiled
公关 wrap returns null unless MNative flag parses true). Applied
patch_mundo_gate.py to the root original: patched classes
verified byte-identical to the proven patched AAR (0 differing
classes.jar entries; only aar-metadata minCompileSdk 37 vs 36 —
build metadata gate already disabled). Bundled sha ecf1f8dc...
versionCode 73. FB knob + crash census unchanged. The bundled `-73` AAR is
sha256 ecf1f8dc356869ac73c2cf4cd5dc2281642524f7b70f5dc839ff377daa956c31.
This did not fix the device redirect; do not reship `-73` unchanged.

4.5.0-74 candidate (current branch, not yet device-tested): raw `jawa`
inspection and call-site census identified four native 15706 class-token
sites. `patch_mundo_gate.py` now patches only the four 10-byte sequences
(ldc_w key/sipush/swap/invokestatic -> ldc_w Android Class + seven NOPs):
ComponentName, ActivityInfo, Intent, and ApplicationInfo. The required class
choices are supported by the raw constructor signatures, self-referential
Class arrays, and following casts. All other native keys, including
`体系.闭环` numeric results, remain unchanged. Also fixed the old
constant-pool reader to unpack reference indices as two u2 values (>HH), and
made gate recognition idempotent.
The bundled AAR alone changed, from ecf1f8dc... to
559ea1edb9cd51ca3ccfb0bdc9cde78e8a1b1f817312f667b35036310b1ceae7.
Original and bundled patching paths produce identical classes.jar entries.
The root `mundo-release-lv10_patched.aar` duplicate remains unpatched and
is not the file referenced by Gradle. versionCode 74. Independent `javap`
and `jawa` parsing pass; the full local runtime script still needs JDK/javac
in CI. Awaiting the user's FB redirect device test; native behavior and the
actual redirect remain unverified until that test.
