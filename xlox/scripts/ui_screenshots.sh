#!/bin/sh
# UI QA harness for the Android loader (2.1 redesign).
# Runs with cwd = xlox/ on a booted emulator (animations off = reduced motion).
# Screenshots -> $SHOT_DIR (default docs/ui-redesign/after); traces -> ../qa-logs.
#
# Real walkthrough: splash -> live update gate (required / downloading / done)
# -> sign in (empty, keyboard, malformed, key visible) -> airplane mode (gate
# check failed + offline notice) -> sign out confirm -> sign in again.
# Debug-only extras (BuildConfig.DEBUG) render the remaining states with sample
# data: every update-gate state, sign-in loading / wrong key / maintenance /
# success, home expired / notes / skeletons / launch states / Snackbar.
# Then: animations on (live splash frames + screenrecord), font 0.85 and 2.0,
# 360 dp phone, tablet, minified release build.
set -eu

LOG=../qa-logs/emulator-trace.txt
OUT=${SHOT_DIR:-docs/ui-redesign/after}
APK=app/build/outputs/apk/anoylv10/debug/app-anoylv10-debug.apk
RELEASE_APK=app/build/outputs/apk/anoylv10/release/app-anoylv10-release.apk
# Without the signing secrets Gradle names the release build *-unsigned.apk.
[ -f "$RELEASE_APK" ] || RELEASE_APK=app/build/outputs/apk/anoylv10/release/app-anoylv10-release-unsigned.apk
PKG=com.xlox
# Keep the display awake: screencap writes no frame while it is asleep, which
# blanked single captures scattered through the walkthrough.
adb shell svc power stayon true >/dev/null 2>&1 || true
adb shell input keyevent 224 >/dev/null 2>&1 || true   # wake up

mkdir -p ../qa-logs "$OUT"
rm -f "$OUT"/*.png "$OUT"/*.mp4 "$OUT"/INDEX.txt
: > "$LOG"

log() { echo "$*"; echo "$*" >> "$LOG" || true; }
fatal() { echo "::error::$*"; log "FATAL: $*"; exit 1; }

APKSIGNER=$(ls "${ANDROID_SDK_ROOT:-${ANDROID_HOME:-/nonexistent}}"/build-tools/*/apksigner 2>/dev/null | sort | tail -1 || true)
keytool -genkeypair -keystore /tmp/qa.keystore -alias qa -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass android -keypass android -dname "CN=Anoy UI QA" >/dev/null 2>&1 || true

# The loader ships arm64-v8a JNI only. On the x86_64 emulator build an
# ABI-neutral, re-signed copy (native libs removed). Every JNI call is
# guarded, so every screen still renders.
install_apk() {
    src="$1"
    adb uninstall $PKG >/dev/null 2>&1 || true
    if out=$(adb install -r -g "$src" 2>&1); then
        log "install ok: $src"
        return 0
    fi
    log "direct install failed ($out); stripping native libs"
    test -n "$APKSIGNER" || fatal "apksigner not found"
    cp "$src" /tmp/qa-unsigned.apk
    zip -q -d /tmp/qa-unsigned.apk 'lib/arm64-v8a/*' >/dev/null 2>&1 || true
    "$APKSIGNER" sign --ks /tmp/qa.keystore --ks-pass pass:android --key-pass pass:android \
        --out /tmp/qa-signed.apk /tmp/qa-unsigned.apk >> "$LOG" 2>&1 || fatal "cannot re-sign $src"
    out=$(adb install -r -g /tmp/qa-signed.apk 2>&1) || fatal "install failed: $out"
    log "ABI-neutral install ok: $src"
}

grant() {
    adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow >/dev/null 2>&1 || true
    adb shell pm grant $PKG android.permission.READ_EXTERNAL_STORAGE >/dev/null 2>&1 || true
    adb shell pm grant $PKG android.permission.WRITE_EXTERNAL_STORAGE >/dev/null 2>&1 || true
    adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
}

focus() { adb shell dumpsys window 2>/dev/null | grep -m1 'mCurrentFocus' | tr -d '\r' || true; }

# Emulator flake (run 74): a "System UI isn't responding" dialog can sit over
# every screen from boot. Dismiss another app's ANR dialog ("Wait"); an ANR
# of Anoy itself is left on screen and logged so the run fails visibly.
dismiss_anr() {
    f=$(adb shell dumpsys window 2>/dev/null | grep -m1 'mCurrentFocus=' | tr -d '\r' || true)
    case "$f" in
        *"Not Responding: com.xlox"*) log "ERROR: Anoy itself is not responding: $f" ;;
        *"Not Responding"*)
            log "dismissing a system ANR dialog: $f"
            xy=$(dump_ui | python3 -c '
import re, sys
m = re.search(r"text=\"Wait\"[^>]*bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", sys.stdin.read())
print("%d %d" % ((int(m.group(1)) + int(m.group(3))) // 2, (int(m.group(2)) + int(m.group(4))) // 2) if m else "")
')
            # shellcheck disable=SC2086
            if [ -n "$xy" ]; then adb shell input tap $xy; else adb shell input keyevent 4; fi
            sleep 1 ;;
    esac
    return 0
}

# Every capture is recorded in INDEX.txt (name, bytes, focused window) so a
# blank frame can be diagnosed from the published review set alone.
# Text that measures a few pixels is clipped or invisible: a screenshot's file
# size cannot see that, so the hierarchy's measured bounds are checked instead.
clip_check() { # $1 = label for the log
    bad=$(dump_ui | python3 scripts/check_clipped.py)
    if [ -n "$bad" ]; then log "CLIP $1: $bad"; else log "clip check $1: ok"; fi
}

shot() {
    name="$1"
    dismiss_anr
    sleep 0.4
    # adb exec-out over the CI pipe truncates the PNG (run 88: 0-byte files
    # from the middle of the walkthrough on), so capture to the device and pull.
    # A capture taken before the surface has a frame writes nothing, so retry
    # (and fall back to the pipe) before giving up on the frame.
    try=0
    while [ "$try" -lt 3 ]; do
        try=$((try + 1))
        adb shell input keyevent 224 >/dev/null 2>&1 || true   # wake up
        sleep 0.5
        adb shell screencap -p /sdcard/anoy_qa.png >/dev/null 2>&1 || true
        adb pull /sdcard/anoy_qa.png "$OUT/$name.png" >/dev/null 2>&1 || true
        [ -s "$OUT/$name.png" ] && break
        adb exec-out screencap -p > "$OUT/$name.png" 2>/dev/null || true
        [ -s "$OUT/$name.png" ] && break
        log "WARN: $name produced no frame (attempt $try)"
        sleep 1
    done
    bytes=$(wc -c < "$OUT/$name.png" 2>/dev/null || echo 0)
    f=$(focus)
    log "focus for $name: $f"
    log "captured $name.png ($bytes bytes)"
    printf '%s\t%s\t%s\n' "$name" "$bytes" "$f" >> "$OUT/INDEX.txt" || true
}

dump_ui() {
    # No stale screen: a dump that can't reach an idle UI leaves nothing behind.
    adb shell rm -f /sdcard/ui.xml >/dev/null 2>&1 || true
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
    adb shell cat /sdcard/ui.xml 2>/dev/null || true
}

# Prints "x y" (centre) of the node with the given resource id, or nothing.
centre_of() {
    dump_ui | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"resource-id=\"com\.xlox:id/%s\"[^>]*?bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"" % sys.argv[1], xml)
if m:
    x1, y1, x2, y2 = map(int, m.groups())
    print((x1 + x2) // 2, (y1 + y2) // 2)
' "$1"
}

has_id() { dump_ui | grep -q "com.xlox:id/$1\""; }

texts() { dump_ui | grep -o 'text="[^"]*"' | grep -v 'text=""' | tr '\n' ' '; }

node_text() { # $1 = view id: its text
    dump_ui | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"<node[^>]*resource-id=\"com\.xlox:id/%s\"[^>]*>" % sys.argv[1], xml)
t = re.search(r" text=\"([^\"]*)\"", m.group(0)) if m else None
print(t.group(1).replace("&#10;", " | ").replace("\n", " | ") if t else "missing")
' "$1"
}

tap_id() {
    xy=$(centre_of "$1")
    if [ -z "$xy" ]; then log "WARN: $1 not on screen"; return 1; fi
    # shellcheck disable=SC2086
    adb shell input tap $xy
}

wait_for_id() {
    id="$1"; secs="$2"; i=0
    while [ "$i" -lt "$secs" ]; do
        if has_id "$id"; then return 0; fi
        sleep 1; i=$((i + 1))
    done
    return 1
}

wait_gone() {
    id="$1"; secs="$2"; i=0
    while [ "$i" -lt "$secs" ]; do
        if ! has_id "$id"; then return 0; fi
        sleep 1; i=$((i + 1))
    done
    return 1
}

stop_app() { adb shell am force-stop $PKG >/dev/null 2>&1 || true; }

hide_keyboard() { adb shell input keyevent 111 >/dev/null 2>&1 || true; sleep 0.6; }

# Opens sign in and waits until the (live) update gate has let it through.
# Extra arguments are passed to am start (e.g. --es qa_result wrong).
open_login() {
    stop_app
    # shellcheck disable=SC2068
    adb shell am start -W -n $PKG/.LogAct $@ >> "$LOG" 2>&1 || log "WARN: am start LogAct failed"
    dismiss_anr
    sleep 1
    wait_gone gateTitle 45 || log "WARN: update sheet still visible"
    wait_for_id keyField 10 || log "WARN: sign-in form missing"
    hide_keyboard
}

# Update-gate state rendered by the debug preview (no network).
open_gate() {
    stop_app
    adb shell am start -W -n $PKG/.LogAct --es qa_gate "$1" >> "$LOG" 2>&1 || log "WARN: gate preview failed"
    dismiss_anr
    wait_for_id gateTitle 10 || log "WARN: gate preview $1 missing"
    sleep 1.2
}

# Home with sample data (debug builds; no native session needed).
open_home() {
    stop_app
    # shellcheck disable=SC2068
    adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true $@ >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
    dismiss_anr
    wait_for_id primaryAction 10 || log "WARN: home missing"
    sleep 1.5
}

# Home preview, then Settings via the header gear (Figma V3).
open_settings() {
    # shellcheck disable=SC2068
    open_home $@
    tap_id settingsButton || true
    wait_for_id settingsPage 6 || log "WARN: settings page missing"
    sleep 0.8
}

# Scrolls the Settings page back to its top. The approved licence card is the
# first thing under the title, so anything opened from it -- the account sheet,
# and Sign out inside it -- is only reachable from the top of the page.
scroll_settings_top() {
    xy=$(centre_of settingsScroll)
    if [ -z "$xy" ]; then log "WARN: settingsScroll not on screen"; return 1; fi
    x=${xy% *}; y=${xy#* }
    for _ in 1 2 3; do
        adb shell input swipe "$x" $((y - 500)) "$x" $((y + 500)) 250 >/dev/null 2>&1 || true
        sleep 0.5
    done
    sleep 0.6
}

# Scrolls the Settings page to its end (the bottom rows of the App and Support
# groups).
scroll_settings() {
    xy=$(centre_of settingsScroll)
    if [ -z "$xy" ]; then log "WARN: settingsScroll not on screen"; return 1; fi
    x=${xy% *}; y=${xy#* }
    for _ in 1 2 3; do
        adb shell input swipe "$x" $((y + 500)) "$x" $((y - 500)) 250 >/dev/null 2>&1 || true
        sleep 0.5
    done
    sleep 0.6
}

# One short scroll of the Settings page, for walking down to a row.
scroll_settings_step() {
    xy=$(centre_of settingsScroll)
    [ -z "$xy" ] && return 1
    x=${xy% *}; y=${xy#* }
    adb shell input swipe "$x" "$y" "$x" $((y - 420)) 220 >/dev/null 2>&1 || return 1
    sleep 0.5
}

screen_h() {
    adb shell wm size 2>/dev/null | tr -d '\r' | grep -o '[0-9]*x[0-9]*' | head -1 | cut -dx -f2
}

# Scrolls Settings until $1 is inside the viewport. The Appearance card sits
# below the licence card, so it is off-screen on a phone at the default size.
scroll_settings_to() {
    i=0
    while [ "$i" -lt 12 ]; do
        xy=$(centre_of "$1")
        if [ -n "$xy" ]; then
            y=${xy#* }
            h=$(screen_h)
            if [ -n "$h" ] && [ "$y" -gt 200 ] && [ "$y" -lt $((h - 200)) ]; then return 0; fi
        fi
        scroll_settings_step || return 1
        i=$((i + 1))
    done
    return 1
}

# The Canvas switch's own state: on | off | missing.
canvas_switch_state() {
    dump_ui | python3 -c '
import re, sys
xml = sys.stdin.read()
for rid in ("settingsCanvas", "settingsCanvasRow"):
    m = re.search(r"<node[^>]*resource-id=\"com\.xlox:id/%s\"[^>]*>" % rid, xml)
    if m and "checked=" in m.group(0):
        print("on" if "checked=\"true\"" in m.group(0) else "off")
        break
else:
    print("missing")
'
}

# Compares the off/on pair of one screen. A verdict is logged, never fatal:
# the walkthrough continues so every other capture still lands.
canvas_check() { # $1 = label, $2 = off png, $3 = on png
    out=$(python3 scripts/canvas_pixels.py "$OUT/$2" "$OUT/$3" --label "$1" 2>&1) || true
    log "$out"
    case "$out" in *"verdict=PASS"*) ;; *) log "CANVAS CHECK FAILED: $1" ;; esac
}

airplane() {
    adb shell cmd connectivity airplane-mode "$1" >/dev/null 2>&1 \
        || adb shell settings put global airplane_mode_on "$([ "$1" = enable ] && echo 1 || echo 0)" >/dev/null 2>&1 || true
    sleep 3
    log "airplane mode $1"
}

log "=== emulator QA started $(date -u) ==="
test -f "$APK" || fatal "debug APK missing at $APK"
adb wait-for-device
# No crash / ANR dialogs from other processes over the screenshots (Anoy's own
# crashes are still caught from logcat by the validator).
adb shell settings put global hide_error_dialogs 1 >/dev/null 2>&1 || true
dismiss_anr
adb shell settings put system font_scale 1.0 >/dev/null 2>&1 || true
adb shell settings put secure show_ime_with_hard_keyboard 1 >/dev/null 2>&1 || true
adb logcat -c || true

install_apk "$APK"
grant

# Startup diagnostics. Crash dialogs are hidden, so a crash looks exactly like
# a launcher screenshot; keep the process log of the first activity instead.
# QA_STARTUP_ONLY=1 stops here, so a startup failure can be diagnosed in
# minutes instead of a full walkthrough.
adb logcat -c >/dev/null 2>&1 || true
adb shell am force-stop $PKG >/dev/null 2>&1 || true
adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true >> "$LOG" 2>&1 || true
sleep 4
startup_pid=$(adb shell pidof $PKG 2>/dev/null | tr -d '\r')
startup_focus=$(adb shell dumpsys window 2>/dev/null | grep -E 'mCurrentFocus|mFocusedApp' | tr -d '\r' | tr '\n' '|')
# The dumpsys key for the resumed activity changed across Android versions:
# older images print "mResumedActivity"/"topResumedActivity", newer ones print
# "ResumedActivity:" or a bare "Resumed:". Matching only the old spelling made
# the check see an empty string on a newer image and abort the whole capture
# while the app was in fact resumed and on screen (QA #158). Match every
# spelling, and fall back to mFocusedApp, which names the same activity.
startup_resumed=$(adb shell dumpsys activity activities 2>/dev/null | grep -m5 -iE 'mResumedActivity|topResumedActivity|ResumedActivity|Resumed:|mFocusedApp' | tr -d '\r' | tr '\n' '|')
log "startup pid: $startup_pid"
log "startup focus: $startup_focus"
log "startup resumed: $startup_resumed"
log "startup xlox activities: $(adb shell dumpsys activity activities 2>/dev/null | grep -iE 'com\.xlox|Hist +#' | head -20 | tr -d '\r' | tr '\n' '|')"
log "startup logcat count: $(adb logcat -d -v brief 2>/dev/null | wc -l)"
log "startup logcat crash: $(adb logcat -d -v brief 2>/dev/null | grep -iE 'AndroidRuntime|FATAL|Fatal signal|libc *:|DEBUG *:|xlox' | tail -40 | tr -d '\r' | tr '\n' '|')"
log "startup logcat tail: $(adb logcat -d -v brief 2>/dev/null | tail -20 | tr -d '\r' | tr '\n' '|')"
# Fail fast: if the app never reaches the foreground every capture would be the
# launcher, which is a wasted hour of emulator time and a useless artifact.
case "$startup_resumed" in
    *com.xlox*) ;;
    *) fatal "the app did not come to the foreground ($startup_resumed); the logcat above says why" ;;
esac
case "${QA_STARTUP_ONLY:-0}" in
    1|true|yes)
        log "QA_STARTUP_ONLY: stopping after the startup diagnostic"
        exit 0
        ;;
esac

# ---------------------------------------------------------------- 1. splash
# Figma V3: one static centered group (112dp Velocity A, ANOY 35/800, HAX 16/700)
# that fades in together, version bottom-center. There is no film, so the QA
# checks the resting frame, the reduced-motion hold and the live cold start.
stop_app
adb shell am start -W -n $PKG/.SplashActivity --ez qa_hold true >> "$LOG" 2>&1 || fatal "cannot start SplashActivity"
sleep 0.3
shot splash_reduced_welcome
sleep 1.7
shot splash
clip_check splash

# Normal update: changelog, Update now + Not now; a simulated download ends in
# a clear failure with Retry; Not now continues to sign in.
stop_app
adb shell am start -n $PKG/.SplashActivity --es qa_app_update available >> "$LOG" 2>&1 || true
if wait_for_id appUpdatePrimary 20; then
    sleep 0.8
    shot app_update_normal
    log "app update normal texts: $(texts)"
    tap_id appUpdatePrimary || true
    sleep 1.5
    shot app_update_downloading
    i=0
    while [ $i -lt 20 ]; do
        case "$(texts)" in *"text=\"Retry\""*) break ;; esac
        sleep 0.5; i=$((i + 1))
    done
    shot app_update_failed
    log "app update failed texts: $(texts)"
    tap_id appUpdateLater || true
    sleep 2
    log "app update not now focus: $(focus)"
else
    log "WARN: app update screen did not open"
fi
# Mandatory: no Not now, back does not leave.
stop_app
adb shell am start -n $PKG/.SplashActivity --es qa_app_update mandatory >> "$LOG" 2>&1 || true
if wait_for_id appUpdatePrimary 20; then
    sleep 0.8
    shot app_update_mandatory
    log "app update mandatory texts: $(texts)"
    adb shell input keyevent 4 || true
    sleep 1.2
    log "app update mandatory back focus: $(focus)"
else
    log "WARN: mandatory update screen did not open"
fi
# Installing state, straight from the screen's own preview.
stop_app
adb shell am start -W -n $PKG/.AppUpdateActivity --es app_update_name 2.4.0 --ei app_update_code 99 \
    --es app_update_url https://github.com/masterace572-prog/AnoyMundo/releases/download/sample/Anoy.apk \
    --ez qa_update_preview true --es qa_update_state installing >> "$LOG" 2>&1 || true
sleep 1.5
shot app_update_state_installing
log "app update installing texts: $(texts)"
stop_app
adb shell am start -W -n $PKG/.AppUpdateActivity --es app_update_name 2.4.0 --ei app_update_code 99 \
    --es app_update_url https://github.com/masterace572-prog/AnoyMundo/releases/download/sample/Anoy.apk \
    --ez qa_update_preview true --es qa_update_state downloading >> "$LOG" 2>&1 || true
sleep 1.5
log "app update downloading texts: $(texts)"

# ------------------------------------------- 2. cold start + live update gate
stop_app
adb shell am start -n $PKG/.SplashActivity >> "$LOG" 2>&1 || fatal "cannot start SplashActivity"
sleep 0.8
shot splash_live_cold
if wait_for_id gateAction 40; then
    shot live_gate_required
    log "gate texts: $(texts)"
    tap_id gateAction || true
    sleep 0.3
    shot live_gate_downloading
    i=0
    while [ $i -lt 90 ]; do
        t=$(texts)
        case "$t" in *"up to date"*) shot live_gate_done; break ;; esac
        has_id gateTitle || break
        sleep 0.5; i=$((i + 1))
    done
    if wait_gone gateTitle 90; then log "update gate passed"; else shot live_gate_stuck; log "WARN: update did not finish"; fi
else
    log "WARN: no update action shown (already current or check failed)"
    shot live_gate_state
    wait_gone gateTitle 45 && log "update gate passed" || true
fi
log "gate result focus: $(focus)"
log "splash live log: $(adb logcat -d -v tag -s SplashActivity:V 2>/dev/null | grep -E 'Checking for an app update|App is up to date|App update' | tail -4 | tr -d '\r' | tr '\n' '|')"

# ------------------------------------------------------- 3. sign in (real)
wait_for_id keyField 10 || log "WARN: sign-in form missing after the gate"
hide_keyboard
shot login
clip_check login
log "login texts: $(texts)"
log "login button: $(node_text login)"
tap_id userkey || tap_id keyField || true
sleep 1.5
log "keyboard state: $(adb shell dumpsys input_method | grep -m1 -E 'mInputShown|isInputViewShown' | tr -d '\r')"
shot login_keyboard
adb shell input keyevent 66 || true          # Done on an empty field
sleep 1
shot login_error_empty
# The Done key closes the IME and drops focus, so typing now would go nowhere
# and the field would still be empty -- which reproduces the *same* error and
# makes this frame byte-identical to the one above. Refocus the field first.
tap_id userkey || tap_id keyField || true
sleep 0.8
adb shell input text 'ab' || true
log "malformed key typed:$(key_text)"
hide_keyboard
tap_id login || true
sleep 1.2
shot login_error_malformed
tap_id toggleKey || true
sleep 0.8
shot login_key_visible

# ------------------------------------------------- 4. airplane mode (real)
# Figma V3: the splash never blocks on the update check. Offline it must still
# hand off to sign in - no dead end, no fake "up to date" state.
airplane enable
stop_app
adb shell am start -n $PKG/.SplashActivity >> "$LOG" 2>&1 || true
if wait_for_id keyField 45 || wait_for_id gateTitle 5; then
    log "splash offline: handed off to sign in"
else
    log "WARN: splash offline did not reach sign in"
fi
log "splash offline texts: $(texts)"
log "splash offline focus: $(focus)"
airplane disable
sleep 2
stop_app
airplane enable
stop_app
adb shell am start -W -n $PKG/.LogAct >> "$LOG" 2>&1 || true
if wait_for_id gateAction 30; then
    sleep 1
    shot gate_check_failed_live
    log "offline gate texts: $(texts)"
fi
airplane disable
tap_id gateAction || true                    # Try again -> passes
wait_gone gateTitle 45 || log "WARN: gate did not pass after Try again"
wait_for_id keyField 10 || true
airplane enable
tap_id userkey || true
adb shell input text 'ANOY-7D-QA7K2' || true
hide_keyboard
tap_id login || true
sleep 1.5
shot login_offline
# A network failure must keep its own inline notice, never the dedicated
# maintenance screen, so dump what it shows for the QA assertion below.
log "login offline texts: $(texts)"
airplane disable

# --------------------------------------- 5. sign-in states (debug extras)
for r in loading wrong maintenance server vpn success; do
    open_login --es qa_result "$r"
    sleep 1.6
    shot "login_$r"
    # The approved maintenance answer is a dedicated screen, not an inline
    # notice, so dump what it actually shows for the QA assertion below.
    if [ "$r" = "maintenance" ]; then
        log "login maintenance texts: $(texts)"
        # A gone screen does not appear in the dump at all, so its presence here
        # is the proof the dedicated screen is the one on screen.
        if has_id maintenanceScreen; then
            log "login maintenance ids: screen-shown"
        else
            log "login maintenance ids: screen-missing"
        fi
    fi
done
# Success hands off to home (real 400 ms hold, then the home screen).
open_login --es qa_result ok
wait_for_id primaryAction 15 || log "WARN: success did not reach home"
sleep 1.5
shot login_ok_home

# -------------------------------------------- 6. update-gate states (sheet)
for g in checking required downloading downloading_unknown installing done check_failed download_failed; do
    open_gate "$g"
    shot "gate_$g"
done

# ------------------------------------------------------------- 7. home
open_home
shot home
clip_check home
adb shell input swipe 540 1700 540 400 400 || true
sleep 1
shot home_scrolled
open_home --es qa_note "''"
shot home_note_empty
open_home --es qa_note "'SERVER UPDATE TONIGHT. PLAY ON THE NEW VERSION ONLY 🔥'"
shot home_note_custom
open_home --es qa_expiry past
shot home_expired
open_home --es qa_expiry hours
shot home_under_day
# IST: the panel's expiry instant (ISO UTC, as /connect sends it) must read in
# Indian time on this UTC emulator - the same text the website shows.
# The exact expiry lives in the account sheet, opened from the licence card at the top of Settings.
open_settings --es qa_expiry 2026-11-14T17:00:00.000Z
tap_id settingsAccountRow || true
sleep 1.2
log "expiry_ist texts: $(texts)"
shot account_expiry_ist
open_home --ez qa_loading true
shot home_loading
open_home --es qa_status "'Unsafe - detection active'"
shot home_server_warning
open_home --es qa_action preparing
shot home_preparing
open_home --es qa_action launching
shot home_launching
open_home --es qa_action error
shot home_error
open_home --es qa_action snackbar
sleep 0.5
shot home_snackbar

# Sign out (real): confirm sheet, then back to sign in. "Sign out" keeps the
# saved key (field filled); "Forget this key" removes it (field empty).
key_text() { # " text=<field text> len=<n>" of the licence key field
    dump_ui | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"<node[^>]*resource-id=\"com\.xlox:id/userkey\"[^>]*>", xml)
t = re.search(r" text=\"([^\"]*)\"", m.group(0)) if m else None
print(" text=%s len=%d" % (t.group(1), len(t.group(1))) if t else " missing")
'
}
saved_key() { adb shell run-as $PKG cat shared_prefs/settings.xml 2>/dev/null | grep -c 'name="USER"' || true; }
open_settings --es qa_saved_key ANOY-30D-QA7K2
shot home_settings
clip_check settings
log "settings texts: $(texts)"
log "settings storage texts: $(texts)"
log "settings appearance texts: $(texts)"
log "settings account row: $(has_id settingsAccountRow && echo present || echo gone)"
scroll_settings || true
shot home_settings_bottom
log "settings bottom texts: $(texts)"

# ------------------------------------- 5a2. Canvas ON / OFF on all three screens
# One shared preference, off by default, applied to Login, Home and Settings.
# Each pair is the same screen state captured twice, so the pixel comparison can
# only see the artwork. A "view is VISIBLE" flag cannot prove that: one opaque
# page background would hide the tile and the capture would still look right.
# `qa_canvas` (debug only) stores the preference exactly as the switch would.
open_login --ez qa_canvas false
shot canvas_login_off
open_login --ez qa_canvas true
shot canvas_login_on
canvas_check canvas_login canvas_login_off.png canvas_login_on.png

open_home --ez qa_canvas false
shot canvas_home_off
open_home --ez qa_canvas true
shot canvas_home_on
canvas_check canvas_home canvas_home_off.png canvas_home_on.png

open_settings --ez qa_canvas false
shot canvas_settings_off
open_settings --ez qa_canvas true
shot canvas_settings_on
canvas_check canvas_settings canvas_settings_off.png canvas_settings_on.png

# The real switch, in place: toggled from Settings, followed back to Home, and
# kept across a cold start. A rapid off-on-off must end where the switch is.
open_settings --es qa_saved_key ANOY-30D-QA7K2 --ez qa_canvas false
scroll_settings_to settingsCanvasRow || log "WARN: Canvas row not reachable"
tap_id settingsCanvasRow || true
sleep 0.9
log "canvas switch after toggle: $(canvas_switch_state)"
shot canvas_settings_toggled_on
tap_id settingsBackButton || true
wait_for_id primaryAction 6 || log "WARN: back to home failed"
sleep 0.8
shot canvas_home_toggled_on
stop_app
open_settings --es qa_saved_key ANOY-30D-QA7K2
scroll_settings_to settingsCanvasRow || log "WARN: Canvas row not reachable after cold start"
log "canvas switch after cold start: $(canvas_switch_state)"
shot canvas_settings_cold_start
tap_id settingsCanvasRow || true
sleep 0.2
tap_id settingsCanvasRow || true
sleep 0.2
tap_id settingsCanvasRow || true
sleep 0.9
log "canvas switch after rapid off-on-off: $(canvas_switch_state)"
shot canvas_settings_rapid

# The licence card is at the TOP of Settings; the page was just scrolled to its
# end, so go back up before tapping it or the tap lands on nothing.
scroll_settings_top || true
tap_id settingsAccountRow || true
sleep 1.2
tap_id accountSignOut || true
sleep 1.2
shot home_signout_sheet
log "signout sheet texts: $(texts)"
tap_id signOutConfirm || true
wait_for_id keyField 45 || log "WARN: sign out did not reach sign in"
wait_gone gateTitle 45 || true
hide_keyboard
shot signout_done
log "signout focus: $(focus)"
log "signout key field:$(key_text)"
log "signout saved key: $(saved_key)"
open_settings --es qa_saved_key ANOY-30D-QA7K2
scroll_settings_top || true
tap_id settingsAccountRow || true
sleep 1.0
tap_id accountSignOut || true
sleep 1.2
tap_id signOutForget || true
wait_for_id keyField 45 || log "WARN: forget this key did not reach sign in"
wait_gone gateTitle 45 || true
hide_keyboard
shot forget_key_done
log "forget focus: $(focus)"
log "forget key field:$(key_text)"
log "forget saved key: $(saved_key)"

# ------------------------------------- 5b. the two approved support sheets
# Both live in Settings, and both carry the full licence key or a description of
# the problem, so both are captured to prove what the user is shown before
# anything leaves the phone.

# HWID reset preview: recipient, full-key disclosure, the exact message, and an
# explicit Copy request that the app never performs on its own.
open_settings --es qa_saved_key ANOY-30D-QA7K2
scroll_settings_top || true
tap_id settingsAccountRow || true
sleep 1.0
tap_id hwidResetRow || true
sleep 1.2
shot hwid_reset_preview
log "hwid reset texts: $(texts)"
log "hwid reset message: $(node_text hwidResetPreviewText)"

# Report a problem: the user's own words plus the allowlisted diagnostics,
# reviewed before the app hands anything to Telegram.
open_settings --es qa_saved_key ANOY-30D-QA7K2
tap_id reportProblemRow || true
sleep 1.2
shot report_problem_sheet
log "report problem texts: $(texts)"
log "report problem diagnostics: $(node_text reportProblemPreview)"
log "report facts view: $(dump_ui | grep -o 'resource-id="com.xlox:id/reportProblemPreview"[^>]*' | head -1)"
log "report editor view: $(dump_ui | grep -o 'resource-id="com.xlox:id/reportProblemInput"[^>]*' | head -1)"

# Storage: the approved sheet shows the cache size, the library size and a
# Clear cache action. Both sizes are measured, so the rows must carry a real
# figure rather than a dash.
open_settings --es qa_saved_key ANOY-30D-QA7K2
tap_id settingsStorageRow || true
sleep 1.2
shot storage_sheet
log "storage sheet texts: $(texts)"
log "storage cache: $(node_text storageCacheValue)"
log "storage library: $(node_text storageLibraryValue)"

# Crash recovery: one dismissible prompt after a confirmed previous crash, on
# the next stable start. The debug hook asks for it directly, so the screen is
# capturable without crashing the emulator.
stop_app
adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --ez qa_crash_prompt true >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
dismiss_anr
wait_for_id crashPromptReview 20 || log "WARN: crash prompt not shown"
sleep 1.0
shot crash_prompt
log "crash prompt texts: $(texts)"

# Launch result handling (debug qa_launch simulates the container's answer;
# the emulator has no BGMI). The text dump after each must not contain the
# launch error unless the game truly did not start.
launch_case() {
    stop_app
    adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_launch "$1" >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
    sleep "$2"
}
launch_case started 4
log "launch started target focus: $(focus)"
adb shell input keyevent 4 || true            # back from the stand-in "game"
sleep 2
shot home_launch_started_return
log "launch started texts: $(texts)"
launch_case started_polish_throws 4
adb shell input keyevent 4 || true
sleep 2
shot home_launch_polish_throws_return
log "launch started_polish_throws texts: $(texts)"
launch_case null_running 4
shot home_launch_null_running
log "launch null_running texts: $(texts)"
launch_case null_dead 7
shot home_launch_failed
log "launch null_dead texts: $(texts)"
launch_case throws 7
log "launch throws texts: $(texts)"

# Game closed outside Anoy (qa_game_ms: the stand-in game "closes" 12 s after
# the launch): home shows Stop while it runs, then Launch again - no error.
stop_app
adb logcat -c || true
adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_launch started --el qa_game_ms 12000 >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
sleep 4
log "game_closed target focus: $(focus)"
adb shell input keyevent 4 || true            # back to home while the game still runs
sleep 2
log "game_closed running texts: $(texts)"
sleep 14
shot home_game_closed
log "game_closed after texts: $(texts)"
log "game_closed log: $(adb logcat -d -v tag -s MAct:V 2>/dev/null | grep -E 'Game:|Container state changed|Launch failed' | tr -d '\r' | tr '\n' '|')"

# Licence refresh on return to home (qa_refresh simulates the panel's answer;
# the refresh itself, the countdown and the card are the real code).
licence_return() { # $1 = qa_refresh, $2 = screenshot, $3 = "account" to shoot the Account sheet
    stop_app
    adb logcat -c || true
    adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_refresh "$1" >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
    sleep 3
    log "licence_$1 before texts: $(texts)"
    adb shell am start -W -a android.settings.SETTINGS >> "$LOG" 2>&1 || true
    sleep 1.5
    adb shell input keyevent 4 || true
    sleep 1
    case "$(focus)" in
        *com.xlox*) ;;
        *) log "licence_$1: back did not return to Anoy, bringing its task forward"
           adb shell am start -n $PKG/.MAct >> "$LOG" 2>&1 || true ;;
    esac
    sleep 2
    if [ "${3:-}" = "account" ]; then
        # A failed refresh is deliberately invisible on home: it keeps the last
        # known expiry and adds nothing to the page, so a plain home frame here
        # would duplicate an earlier one and prove nothing. The only visible
        # trace is the quiet "Offline - last checked" line in the Account sheet,
        # which is what this case captures instead.
        tap_id settingsButton || true
        wait_for_id settingsPage 6 || log "WARN: settings page missing"
        sleep 0.8
        tap_id settingsAccountRow || true
        sleep 1.2
        log "licence_$1 account texts: $(texts)"
        shot "$2"
        log "licence_$1 after texts: $(texts)"
        # This branch returns instead of falling through, so the log line has to
        # be captured here: the QA check reads it to prove the failed refresh
        # kept the last known time rather than signing out.
        log "licence_$1 log: $(adb logcat -d -v tag -s MAct:V 2>/dev/null | grep -E 'Licence|No active session' | tr -d '\r' | tr '\n' '|')"
        return 0
    fi
    shot "$2"
    log "licence_$1 after texts: $(texts)"
    log "licence_$1 log: $(adb logcat -d -v tag -s MAct:V 2>/dev/null | grep -E 'Licence|No active session' | tr -d '\r' | tr '\n' '|')"
}
licence_return extend home_licence_extended
licence_return soon home_licence_soon
licence_return fail home_licence_offline_account account
licence_return expired home_licence_expired_by_panel



# TalkBack text of the compact header expiry (one sentence).
open_home
log "licence summary description: $(dump_ui | grep -o 'resource-id="com.xlox:id/licenceSummary"[^>]*' | grep -o 'content-desc="[^"]*"')"

adb logcat -d > ../qa-logs/logcat.txt 2>/dev/null || true

# ------------------------------------------------ 8. animations on (live)
adb shell settings put global window_animation_scale 1.0 || true
adb shell settings put global transition_animation_scale 1.0 || true
adb shell settings put global animator_duration_scale 1.0 || true
stop_app
( adb shell screenrecord --time-limit 6 /sdcard/splash.mp4 >/dev/null 2>&1 || true ) &
REC=$!
sleep 0.5
adb shell am start -n $PKG/.SplashActivity >> "$LOG" 2>&1 || true
sleep 0.5
shot anim_splash_t05
sleep 0.5
shot anim_splash_t10
sleep 0.5
shot anim_splash_t15
sleep 0.5
shot anim_splash_t20
wait $REC 2>/dev/null || true
adb pull /sdcard/splash.mp4 "$OUT/anim_splash.mp4" >/dev/null 2>&1 && log "screenrecord ok" || log "WARN: screenrecord unavailable"
wait_gone gateTitle 45 || true
wait_for_id keyField 10 || true
hide_keyboard
shot anim_login
open_gate checking
shot anim_gate_checking
open_gate done
sleep 0.2
shot anim_gate_done
open_home --ez qa_loading true
shot anim_home_loading
adb shell settings put global window_animation_scale 0.0 || true
adb shell settings put global transition_animation_scale 0.0 || true
adb shell settings put global animator_duration_scale 0.0 || true

# ---------------------------------------------------------- 9. font scale
for fs in 0.85 2.0; do
    tag=$(echo "$fs" | tr -d '.')
    adb shell settings put system font_scale "$fs"
    sleep 1
    open_login
    shot "login_font$tag"
    open_home
    shot "home_font$tag"
    adb shell input swipe 540 1700 540 400 400 || true
    sleep 1
    shot "home_font${tag}_scrolled"
    open_gate required
    shot "gate_font$tag"
done
adb shell settings put system font_scale 1.0

# ------------------------------------------------- 10. 360 dp and tablet
# Reuse the existing four-size sweep. Capture tablet Canvas pairs in this same boot.
size_pass() {
    label="$1"; size="$2"; density="$3"
    adb shell wm size "$size" || true
    adb shell wm density "$density" || true
    sleep 3
    stop_app
    adb shell am start -W -n $PKG/.SplashActivity --ez qa_hold true >> "$LOG" 2>&1 || true
    sleep 2
    shot "splash_$label"
    open_login
    shot "login_$label"
    open_home
    shot "home_$label"
    open_settings
    shot "settings_$label"
    open_gate required
    shot "gate_$label"
}
# The four screens at 360 / 390 / 412 dp: the Figma frames are 390 dp, so the
# two neighbours prove the layout holds on a small and a large phone.
size_pass 360 720x1440 320
size_pass 390 780x1560 320
size_pass 412 824x1648 320
# Set an explicit OFF state for the reference frames, independent of prior tests.
open_login --ez qa_canvas false
size_pass tablet 1600x2560 320
# The base tablet frames double as the OFF controls. Compare each with ON.
for screen in login home settings; do
    "open_$screen" --ez qa_canvas true
    shot "canvas_${screen}_tablet_on"
    canvas_check "canvas_${screen}_tablet" "${screen}_tablet.png" "canvas_${screen}_tablet_on.png"
done
adb shell wm size reset || true
adb shell wm density reset || true
sleep 2

# Typical 20:9 phone (411 x 914 dp): each visible game action belongs inside
# its own card, not a pinned bottom panel. Measured from bounds, not eyeballed.
adb shell wm size 1080x2400 || true
adb shell wm density 420 || true
sleep 3
open_home --ez qa_canvas false
shot home_typical
dump_ui | python3 -c '
import re, sys
xml = sys.stdin.read()
def box(i):
    m = re.search(r"resource-id=\"com\.xlox:id/%s\"[^>]*?bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"" % i, xml)
    return tuple(map(int, m.groups())) if m else None
for card_id, action_id in (("gameCard", "primaryAction"), ("airGameCard", "airPrimaryAction")):
    card, action = box(card_id), box(action_id)
    if card and action:
        inside = card[0] <= action[0] < action[2] <= card[2] and card[1] <= action[1] < action[3] <= card[3]
        print("%s action: %s" % (card_id, "inside its card" if inside else "OUTSIDE its card"))
    else:
        print("%s/action bounds missing or offscreen" % card_id)
' | while read -r line; do log "typical phone: $line"; done
adb shell wm size reset || true
adb shell wm density reset || true
sleep 2

# Launcher icon: app drawer, recents and every icon-shape overlay available.
stop_app
adb shell am start -W -n $PKG/.SplashActivity >> "$LOG" 2>&1 || true
sleep 1.5
adb shell input keyevent 187 || true          # recents
sleep 2
adb shell screencap -p /sdcard/anoy_qa_icon.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_icon.png "$OUT/icon_recents.png" >/dev/null 2>&1 || true
log "captured icon_recents.png"
adb shell input keyevent 3 || true            # home
sleep 1
for shape in default circle squircle roundedrect teardrop; do
    if [ "$shape" != default ]; then
        adb shell cmd overlay enable-exclusive --category "com.android.theme.icon.$shape" >> "$LOG" 2>&1 \
            || { log "icon shape overlay $shape unavailable"; continue; }
        sleep 3
    fi
    adb shell input keyevent 3 || true
    sleep 1
    adb shell input swipe 540 1900 540 300 300 || true   # open the app drawer
    sleep 2
    adb shell screencap -p /sdcard/anoy_qa_icon.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_icon.png "$OUT/icon_drawer_$shape.png" >/dev/null 2>&1 || true
    log "captured icon_drawer_$shape.png"
    log "drawer icon $shape: $(dump_ui | grep -o 'content-desc="Anoy[^"]*"[^>]*bounds="[^"]*"' | head -1)"
    adb shell input keyevent 3 || true
done
for shape in circle squircle roundedrect teardrop; do
    adb shell cmd overlay disable "com.android.theme.icon.$shape" >/dev/null 2>&1 || true
done

adb logcat -d > ../qa-logs/logcat-sizes.txt 2>/dev/null || true

# ------------------------------------------ Game OBB copy before launch
# The real AppManager + container storage. qa_action obb_copy runs the
# copy-then-launch that follows the pre-checks (no activated container here);
# qa_launch=started makes "the game" a stand-in screen (Settings).
# Stock Android 11+ only lets "installer" apps read another app's
# Android/obb folder; Anoy does not ask for that. obb0 checks the honest
# message on such a phone; obb1/obb2 simulate a phone where Android allows the
# read (test-only appops switch, the app itself is unchanged).
#   obb0: folder blocked - clear message, no launch.
#   obb1: first install - must copy main + patch with progress, then launch.
#   obb2: second tap   - truly current: skip the copy, then launch.
#   obb3: no game OBB  - missing-files message, no launch.
GAME=com.pubg.imobile
GOBB=/sdcard/Android/obb/$GAME
obb_log() { adb logcat -d -v tag -s AppManager:V MAct:V 2>/dev/null | grep -E '^./AppManager|^./MAct.*Launch' | grep -v '	at ' | tr -d '\r' | tr '\n' '|'; }
obb_start() {
    adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_action obb_copy --es qa_launch started >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
}
obb_case() { # $1 = tag
    stop_app
    adb logcat -c || true
    obb_start
    sleep 0.7
    adb shell screencap -p /sdcard/anoy_qa_obb.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_obb.png "$OUT/home_$1_mid.png" >/dev/null 2>&1 || true
    sleep 0.3
    adb shell screencap -p /sdcard/anoy_qa_obb.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_obb.png "$OUT/home_$1_mid2.png" >/dev/null 2>&1 || true
    log "$1 mid texts: $(texts)"
    sleep 7
    log "$1 focus: $(focus)"
    log "$1 log: $(obb_log)"
}
stop_app
adb shell pm clear $PKG >/dev/null 2>&1 || true   # fresh install: empty container
grant
adb shell rm -rf $GOBB >/dev/null 2>&1 || true
adb shell mkdir -p $GOBB >/dev/null 2>&1 || log "WARN: could not create the OBB folder"
adb shell dd if=/dev/zero of=$GOBB/main.20.$GAME.obb bs=1048576 count=320 >/dev/null 2>&1 || log "WARN: could not create main OBB"
adb shell dd if=/dev/zero of=$GOBB/main.19.$GAME.obb bs=1048576 count=2 >/dev/null 2>&1 || true   # older main: ignored
adb shell dd if=/dev/zero of=$GOBB/patch.20.$GAME.obb bs=1048576 count=24 >/dev/null 2>&1 || log "WARN: could not create patch OBB"
log "obb source listing: $(adb shell ls -l $GOBB 2>&1 | tr -d '\r' | tr '\n' '|')"

# The installed / ready home state: the OBB is present, every permission is
# granted and the preview treats the game as installed (qa_game).
stop_app
# qa_game marks the package as the preview target, so it counts as installed
# and its library as available - without qa_launch, which would start the
# launch flow and leave the screen.
adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_game $GAME >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
sleep 3
shot home_ready
clip_check home_ready
log "home ready texts: $(texts)"
stop_app
adb shell appops set $PKG REQUEST_INSTALL_PACKAGES default >/dev/null 2>&1 || true
adb logcat -c || true
obb_start
sleep 4
log "obb0 focus: $(focus)"
log "obb0 texts: $(texts)"
log "obb0 log: $(obb_log)"
adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >> "$LOG" 2>&1 || log "WARN: appops REQUEST_INSTALL_PACKAGES failed"
obb_case obb1
obb_case obb2
stop_app
adb shell rm -rf $GOBB >/dev/null 2>&1 || true
adb logcat -c || true
obb_start
sleep 4
log "obb3 focus: $(focus)"
shot home_obb3_missing
log "obb3 texts: $(texts)"
log "obb3 log: $(obb_log)"
stop_app
grant

# ------------------------------------------- Permissions asked by Launch
# Launch with All files access, Files and Install unknown apps missing must
# ask for each in turn (settings page, runtime dialog, settings page) and,
# once all are granted, carry on into the real OBB copy and launch.
# qa_action permissions_copy = Launch after the activation / library checks
# (the emulator has no activated container); qa_launch=started = stand-in game.
tap_res() { # $1 = resource-id regex (any package)
    xy=$(dump_ui | python3 -c '
import re, sys
xml = sys.stdin.read()
m = re.search(r"resource-id=\"(?:%s)\"[^>]*?bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"" % sys.argv[1], xml)
if m:
    x1, y1, x2, y2 = map(int, m.groups())
    print((x1 + x2) // 2, (y1 + y2) // 2)
' "$1")
    if [ -z "$xy" ]; then log "WARN: no $1 on screen"; return 1; fi
    # shellcheck disable=SC2086
    adb shell input tap $xy
}
ALLOW_RE='com\.android\.permissioncontroller:id/permission_allow(?:_all|_foreground_only)?_button'
DENY_RE='com\.android\.permissioncontroller:id/permission_deny(?:_and_dont_ask_again)?_button'
perm_reset() { # fresh install state: nothing granted, nothing asked
    stop_app
    adb shell pm clear $PKG >/dev/null 2>&1 || true
    adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE deny >/dev/null 2>&1 || true
    adb shell appops set $PKG REQUEST_INSTALL_PACKAGES deny >/dev/null 2>&1 || true
    adb shell pm revoke $PKG android.permission.READ_EXTERNAL_STORAGE >/dev/null 2>&1 || true
    adb shell pm revoke $PKG android.permission.WRITE_EXTERNAL_STORAGE >/dev/null 2>&1 || true
}
perm_start() {
    adb logcat -c || true
    adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_action permissions_copy --es qa_launch started >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
    sleep 3
}
perm_explain() { # $1 = name: screenshot + texts of the explanation sheet, then Continue
    sleep 1
    adb shell screencap -p /sdcard/anoy_qa_perm.png >/dev/null 2>&1 || true
    adb pull /sdcard/anoy_qa_perm.png "$OUT/$1.png" >/dev/null 2>&1 || true
    log "$1 focus: $(focus)"
    log "$1 texts: $(texts)"
    tap_id permExplainContinue || true
    sleep 2.5
}
perm_log() { adb logcat -d -v tag -s AppManager:V MAct:V StorageAccess:V 2>/dev/null | grep -E '^./AppManager|^./StorageAccess|^./MAct.*(Launch|Permission)' | grep -v '	at ' | tr -d '\r' | tr '\n' '|'; }

# Allow all three; the container copy is removed first so the copy really runs.
adb shell mkdir -p $GOBB >/dev/null 2>&1 || log "WARN: could not create the OBB folder"
adb shell dd if=/dev/zero of=$GOBB/main.20.$GAME.obb bs=1048576 count=64 >/dev/null 2>&1 || log "WARN: could not create main OBB"
perm_reset
adb shell rm -rf /sdcard/Android/obb/$PKG/scopedStorage >> "$LOG" 2>&1 || log "WARN: could not clear the container OBB"
perm_start
log "perm_allow pid before: $(adb shell pidof $PKG | tr -d '\r')"
perm_explain perm_explain_all_files
log "perm_allow step1 focus: $(focus)"
adb shell screencap -p /sdcard/anoy_qa_perm_all_files.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_perm_all_files.png "$OUT/perm_all_files.png" >/dev/null 2>&1 || true
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow >/dev/null 2>&1 || true
adb shell input keyevent 4 || true
sleep 3
log "perm_allow step2 focus: $(focus)"
adb shell screencap -p /sdcard/anoy_qa_perm_files.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_perm_files.png "$OUT/perm_files.png" >/dev/null 2>&1 || true
for i in 1 2 3 4; do
    case "$(focus)" in
        *permissioncontroller*) tap_res "$ALLOW_RE" || true; sleep 2 ;;
        *) break ;;
    esac
done
perm_explain perm_explain_install
log "perm_allow step3 focus: $(focus)"
adb shell screencap -p /sdcard/anoy_qa_perm_install.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_perm_install.png "$OUT/perm_install.png" >/dev/null 2>&1 || true
adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
adb shell input keyevent 4 || true
sleep 1.2
adb shell screencap -p /sdcard/anoy_qa_perm.png >/dev/null 2>&1 || true
adb pull /sdcard/anoy_qa_perm.png "$OUT/home_perm_restarting.png" >/dev/null 2>&1 || true
sleep 8
log "perm_allow final focus: $(focus)"
log "perm_allow pid after: $(adb shell pidof $PKG | tr -d '\r')"
log "perm_allow log: $(perm_log)"
# After the restart (sign in is not possible here) home continues the Launch:
# the remembered Launch runs the copy in the fresh process, then launches.
stop_app
adb logcat -c || true
adb shell am start -W -n $PKG/.MAct --ez qa_preview true --ez qa_freeze_clock true --es qa_launch started >> "$LOG" 2>&1 || log "WARN: am start MAct failed"
sleep 8
log "perm_resume focus: $(focus)"
log "perm_resume log: $(perm_log)"
log "perm_allow granted: $(adb shell dumpsys package $PKG | grep -E 'android.permission.(READ_EXTERNAL_STORAGE|WRITE_EXTERNAL_STORAGE|RECORD_AUDIO|ACCESS_FINE_LOCATION|POST_NOTIFICATIONS|BLUETOOTH_CONNECT): granted=' | tr -d ' \r' | sort -u | tr '\n' ' ')"

# Refuse Files: message, no copy, no launch.
perm_reset
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow >/dev/null 2>&1 || true
perm_start
log "perm_files_deny prompt focus: $(focus)"
for i in 1 2 3 4; do
    case "$(focus)" in
        *permissioncontroller*) tap_res "$DENY_RE" || true; sleep 2 ;;
        *) break ;;
    esac
done
sleep 1
log "perm_files_deny focus: $(focus)"
log "perm_files_deny texts: $(texts)"
log "perm_files_deny log: $(perm_log)"

# Refuse Install unknown apps: message, no copy, no launch.
perm_reset
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow >/dev/null 2>&1 || true
adb shell pm grant $PKG android.permission.READ_EXTERNAL_STORAGE >/dev/null 2>&1 || true
adb shell pm grant $PKG android.permission.WRITE_EXTERNAL_STORAGE >/dev/null 2>&1 || true
perm_start
perm_explain perm_install_deny_explain
log "perm_install_deny prompt focus: $(focus)"
adb shell input keyevent 4 || true
sleep 3
log "perm_install_deny focus: $(focus)"
shot home_perm_install_denied
log "perm_install_deny texts: $(texts)"
log "perm_install_deny log: $(perm_log)"

# Refuse All files access: message, no copy, no launch.
perm_reset
perm_start
perm_explain perm_all_files_deny_explain
log "perm_all_files_deny prompt focus: $(focus)"
adb shell input keyevent 4 || true
sleep 3
log "perm_all_files_deny focus: $(focus)"
log "perm_all_files_deny texts: $(texts)"
log "perm_all_files_deny log: $(perm_log)"

# "Not now" on the explanation: no settings page, the existing message, no copy.
perm_reset
perm_start
sleep 1
log "perm_not_now sheet focus: $(focus)"
tap_id permExplainNotNow || true
sleep 2
log "perm_not_now focus: $(focus)"
shot home_perm_not_now
log "perm_not_now texts: $(texts)"
log "perm_not_now log: $(perm_log)"
stop_app
adb shell rm -rf $GOBB >/dev/null 2>&1 || true
grant

# ------------------------------------ Help and Settings > Licence / Updates
# Help: "?" in the header opens three tips; Copy support info previews what
# it copies (2.3.1: including the licence key, status and IST expiry), the
# first-run tips show once only.
# Settings (2.3.1): the licence key is masked, the eye reveals it, a tap
# copies it ("Copied"); Check for app updates (sample answers); the
# re-download confirmation and the "installed" library sheet.
help_log() { adb logcat -d -v tag -s MAct:V 2>/dev/null | grep -E 'Help:|Access:|Permission|Launch' | grep -v '	at ' | tr -d '\r' | tr '\n' '|'; }
stop_app
adb shell pm clear $PKG >/dev/null 2>&1 || true
grant
adb logcat -c || true
# Figma V3: the header shows a day-granular membership pill, so the two frames
# below are stable by design. They prove the pill comes from the real expiry.
stop_app
adb shell am start -W -n $PKG/.MAct --ez qa_preview true >> "$LOG" 2>&1 || true
sleep 2.5
shot home_clock_a
log "home_clock_a texts: $(texts)"
sleep 2
shot home_clock_b
log "home_clock_b texts: $(texts)"
# 2.2.0: Help never opens on its own - only from the "?" button.
open_home
sleep 1.5
log "help_first first: $(has_id helpRoot && echo shown || echo none)"
log "home texts: $(texts)"
open_home
sleep 1.5
log "help_first second: $(has_id helpRoot && echo shown || echo none)"
log "help_first log: $(help_log)"
open_settings --es qa_action error
tap_id helpButton || true
sleep 1.2
shot help_sheet
log "help sheet texts: $(texts)"
# Approved: the three FAQs are expandable. Their answers start hidden; tapping
# each question reveals it. Capture both states, then collapse again so the
# rest of the walkthrough sees the same layout it expects.
log "help faq collapsed: $(texts)"
for faq in helpQSignin helpQPhone helpQWrong; do
    tap_id "$faq" || true
    sleep 0.4
done
log "help faq expanded: $(texts)"
shot help_faq_expanded
for faq in helpQSignin helpQPhone helpQWrong; do
    tap_id "$faq" || true
    sleep 0.4
done
log "help faq recollapsed: $(texts)"
# Approved Help: "Review details" is the row that opens the sheet showing what
# a report carries. It replaced the old "Copy support info" row.
tap_id helpReviewDetails || true
sleep 1.2
shot help_support_info
log "help support info: $(node_text supportInfoText)"
log "help support texts: $(texts)"
# Support facts are read-only. Capture the actual class for the validator.
log "help support draft: $(dump_ui | grep -o 'resource-id="com.xlox:id/supportInfoText"[^>]*' | head -1)"
tap_id supportInfoCopy || true
sleep 0.4
# 2.3.0: the Copy button reads "Copied" (held 4 s under qa_freeze_clock, ~800 ms
# otherwise), then the sheet closes: read the screen first, screenshot after.
copied_texts=""
for i in 1 2 3; do
    copied_texts=$(texts)
    case "$copied_texts" in *'text="Copied"'*) break ;; esac
    sleep 0.3
done
log "help copied texts: $copied_texts"
shot help_support_copied
log "help log: $(help_log)"
# Settings > licence card > Account: masked key, eye reveals it, a tap copies it.
adb logcat -c || true
open_settings --es qa_saved_key ANOY-30D-QA7K2
tap_id settingsAccountRow || true
sleep 1.2
log "licence masked: $(node_text licenceKeyValue)"
log "licence card description: $(dump_ui | grep -o 'resource-id="com.xlox:id/licenceKeyRow"[^>]*' | grep -o 'content-desc="[^"]*"')"
log "licence settings texts: $(texts)"
shot settings_licence
tap_id licenceKeyEye || true
sleep 0.6
log "licence revealed: $(node_text licenceKeyValue)"
shot settings_key_revealed
tap_id licenceKeyRow || true
sleep 0.4
# "Copied" holds 6 s under qa_freeze_clock (~1.2 s otherwise): read first.
log "licence copied: $(node_text licenceKeyValue)"
shot settings_key_copied
adb shell input keyevent 4 || true   # close the account sheet
sleep 0.8
# Check for app updates: up to date / couldn't check / a newer version.
# Approved: App info owns the version and the update information, so the check
# now runs from Settings > App > App info rather than from the Settings list.
# Device info: approved, the sheet carries ONLY the model and the Android
# version. The library version is not device information.
open_settings
tap_id settingsDeviceRow || true
sleep 1.2
log "device info texts: $(texts)"
shot device_info_sheet
adb shell input keyevent 4 || true
sleep 0.8
open_settings --es qa_app_check current
tap_id settingsAboutRow || true
sleep 1.2
log "app info texts: $(texts)"
shot app_info_sheet
tap_id checkUpdateRow || true
# "Up to date" holds 8 s under qa_freeze_clock (3 s otherwise).
sleep 1.4
log "app check current: $(node_text checkUpdateValue)"
shot settings_update_current
adb shell input keyevent 4 || true
sleep 0.8
open_settings --es qa_app_check failed
tap_id settingsAboutRow || true
sleep 1.2
tap_id checkUpdateRow || true
sleep 1.6
log "app check failed: $(node_text checkUpdateValue)"
shot settings_update_failed
adb shell input keyevent 4 || true
sleep 0.8
open_settings --es qa_app_check available
tap_id settingsAboutRow || true
sleep 1.2
tap_id checkUpdateRow || true
wait_for_id appUpdatePrimary 8 || log "WARN: update screen missing"
sleep 1
log "app check available focus: $(focus)"
log "app check available texts: $(texts)"
shot settings_update_available
tap_id appUpdateLater || true
sleep 1.5
log "app check not now focus: $(focus)"
# Approved: the check now runs from Settings > App > App info, so "Not now"
# returns to the Settings page with its App info sheet still on top. Either
# view proves you came back to where you started; Home's primaryAction must
# not be what you land on.
log "app check not now settings: $(has_id settingsPage && echo shown || echo gone)"
log "app check not now appinfo: $(has_id appInfoSheetRoot && echo shown || echo gone)"
log "app check not now home: $(has_id primaryAction && echo shown || echo gone)"
# Re-download library: the confirmation, then Cancel (no download in QA).
# Approved: the library read-out and its re-download live on App status.
open_settings
tap_id settingsStatusRow || true
sleep 1.2
log "app status texts: $(texts)"
shot app_status_sheet
tap_id statusRedownloadRow || true
sleep 1.2
log "redownload sheet texts: $(texts)"
shot settings_redownload_confirm
tap_id redownloadCancel || true
sleep 0.8
log "redownload cancel: $(has_id redownloadRoot && echo open || echo closed)"
# Exercise the real Done button after cancelling the nested confirmation.
if has_id statusRoot && tap_id statusDoneButton; then
    log "app status done: tapped"
else
    log "app status done: missing"
fi
wait_for_id settingsPage 5 || log "WARN: Done failed to return to Settings"
log "app status settings: $(has_id settingsPage && echo shown || echo missing)"
log "app status closed: $(has_id statusRoot && echo open || echo closed)"
# The library sheet's "installed" state after a re-download (debug preview).
open_gate redownloaded
log "redownload done texts: $(texts)"
shot gate_redownloaded
stop_app

# ------------------------------------- 11. minified release build (real flow)
if [ -f "$RELEASE_APK" ]; then
    adb logcat -c || true
    install_apk "$RELEASE_APK"
    grant
    adb shell am start -W -n $PKG/.SplashActivity >> "$LOG" 2>&1 || log "WARN: release launch failed"
    sleep 3
    if wait_for_id gateAction 30; then
        tap_id gateAction || true
        wait_gone gateTitle 90 || log "WARN: release update did not finish"
    fi
    wait_gone gateTitle 30 || true
    sleep 2
    hide_keyboard
    log "release focus: $(focus)"
    shot release_login
    adb logcat -d > ../qa-logs/release-logcat.txt 2>/dev/null || true
else
    log "WARN: release APK missing at $RELEASE_APK"
fi

log "=== emulator QA finished $(date -u) ==="
