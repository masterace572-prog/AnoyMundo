#!/usr/bin/env bash
# Capture production layouts with sample data on a running emulator.
set -euo pipefail
out=${1:?output directory}
mkdir -p "$out"
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
capture() {
    local package=$1 screen=$2 theme=$3 file=$4
    adb shell am force-stop "$package"
    adb shell am start -W -n "$package/com.xlox.review.ReviewActivity" --es screen "'$screen'" --es theme "$theme" >/dev/null
    adb shell uiautomator dump /sdcard/review-window.xml >/dev/null
    adb shell cat /sdcard/review-window.xml | grep -F "package=\"$package\"" >/dev/null
    adb exec-out screencap -p > "$out/$file.png"
}
for brand in anoy kenny; do
    package=com.xlox.review
    if [[ $brand == kenny ]]; then package=com.kennypvt.review; fi
    adb install -r "review/build/outputs/apk/$brand/debug/review-$brand-debug.apk"
    for theme in DARK LIGHT AMOLED; do
        for screen in "Sign in" Home Settings; do
            capture "$package" "$screen" "$theme" "$brand-$theme-${screen// /-}"
        done
    done
done
for screen in Splash "App update" "Library update" Connection Help "Sign out"; do
    capture com.xlox.review "$screen" DARK "anoy-DARK-${screen// /-}"
done
adb shell settings put system font_scale 2.0
adb shell wm size 640x1136
adb shell wm density 320
capture com.xlox.review "Sign in" LIGHT "anoy-small-2x-login"
capture com.xlox.review "Settings" LIGHT "anoy-small-2x-settings"
adb shell settings put system font_scale 1
adb shell wm size reset
adb shell wm density reset
