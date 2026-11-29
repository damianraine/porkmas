#!/usr/bin/env bash
# Smoke-test Porkmas on Android TV / Fire TV (API 30+) with adb keyevents.
set -euo pipefail
PKG=tv.porkmas.app
ACTIVITY="${PKG}/.MainActivity"

adb wait-for-device
adb shell am start -n "${ACTIVITY}" -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER
sleep 2

send() { adb shell input keyevent "$1"; sleep 0.4; }

# Main menu → Kids trivia setup
send 23   # DPAD_CENTER (Fire TV OK on many builds)
send 4    # BACK

# Family trivia via down + select (KEYCODE_ENTER = 66)
send 20
send 66
sleep 1
send 4

# Settings
send 19
send 19
send 23
sleep 1
send 4

echo "TV smoke key sequence completed for ${PKG}"