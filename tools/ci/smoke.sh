#!/usr/bin/env bash
# Rauchtest im Emulator: installiert Release- und Debug-APK, misst die Kaltstartzeit,
# öffnet eine Lektion und prüft, dass nichts abstürzt.
# Ergebnisse erscheinen als Hinweise (Annotations) im Build.
set -u
RELEASE_APK=$1
DEBUG_APK=$2
ACT=app.hablapana.MainActivity
fail=0

note() { echo "::notice title=$1::$2"; echo "- **$1:** $2" >> "${GITHUB_STEP_SUMMARY:-/dev/null}"; }

crashed() {
  adb logcat -d -b crash 2>/dev/null | grep -q "Process: $1" && return 0
  adb logcat -d 2>/dev/null | grep -A20 "FATAL EXCEPTION" | grep -q "$1" && return 0
  return 1
}

coldstart() { # paket -> Millisekunden
  adb shell am force-stop "$1"; sleep 2
  adb shell am start -W -n "$1/$ACT" | tr -d '\r' | awk '/TotalTime/ {print $2}'
  sleep 3
}

ui_texts() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb pull /sdcard/ui.xml ui.xml >/dev/null 2>&1
  python3 -I - <<'PY'
import re, html
try: x = open("ui.xml", encoding="utf-8").read()
except OSError: x = ""
t = [html.unescape(m) for m in re.findall(r' text="([^"]+)"', x)]
print(" | ".join(t[:14]))
PY
}

tap_start() { # tippt auf "Los geht's" bzw. "Weiterlernen"
  python3 -I - <<'PY' > tap.txt
import re, html
x = open("ui.xml", encoding="utf-8").read()
for node in re.findall(r'<node [^>]*>', x):
    m = re.search(r' text="([^"]*)"', node)
    if m and re.search(r"Los geht|Weiterlernen", html.unescape(m.group(1))):
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if b:
            a, c, d, e = map(int, b.groups()); print((a + d) // 2, (c + e) // 2); break
PY
  if [ -s tap.txt ]; then adb shell input tap $(cat tap.txt); sleep 4; return 0; fi
  return 1
}

check() { # apk paket name
  local apk=$1 pkg=$2 name=$3
  adb logcat -c
  adb install -r "$apk" >/dev/null || { echo "::error::$name: Installation fehlgeschlagen"; fail=1; return; }
  adb shell am start -W -n "$pkg/$ACT" >/dev/null; sleep 6   # erster Start: Profil wird installiert
  local first; first=$(coldstart "$pkg")
  # Was das Pixel im Leerlauf von selbst macht: Code nach dem Baseline-Profil vorkompilieren
  adb shell cmd package compile -f -m speed-profile "$pkg" >/dev/null 2>&1
  local t1 t2 t3; t1=$(coldstart "$pkg"); t2=$(coldstart "$pkg"); t3=$(coldstart "$pkg")
  note "$name Kaltstart" "frisch installiert ${first} ms · optimiert ${t1} / ${t2} / ${t3} ms"
  local home; home=$(ui_texts)
  note "$name Startseite" "$home"
  if tap_start; then note "$name Lektion" "$(ui_texts)"; else echo "::warning::$name: Startknopf nicht gefunden"; fi
  if crashed "$pkg"; then
    echo "::error title=$name abgestürzt::$(adb logcat -d -b crash | tail -40 | tr '\n' ' ' | cut -c1-3500)"
    fail=1
  fi
  adb shell am force-stop "$pkg"
}

OLD_APK=${3:-}
adb wait-for-device
# Zum Vergleich: die bisherige Release-Version (wird danach durch die neue ersetzt)
if [ -n "$OLD_APK" ] && [ -s "$OLD_APK" ]; then check "$OLD_APK" app.hablapana "Release alt (1.0.0)"; adb uninstall app.hablapana >/dev/null; fi
check "$RELEASE_APK" app.hablapana "Release"
check "$DEBUG_APK" app.hablapana.debug "Debug"
exit $fail
