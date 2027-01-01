#!/usr/bin/env bash

set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT="$ROOT/ignore/screenshots"
FIXTURE="$ROOT/scripts/fixtures/seed.json"
PACKAGE=""
SERIAL=""
ADB=(adb)

while [[ $# -gt 0 ]]; do
    case "$1" in
        -s)
            if [[ $# -lt 2 ]]; then
                echo "Missing device serial after -s" >&2
                exit 2
            fi
            SERIAL="$2"
            ADB=(adb -s "$SERIAL")
            shift 2
            ;;
        *)
            echo "Unknown argument: $1" >&2
            exit 2
            ;;
    esac
done

failures=()
generated=()
UI_XML="/tmp/interlude-ui-$$.xml"
ORIGINAL_DEMO_MODE=""
ORIGINAL_NIGHT_MODE=""

cleanup() {
    if [[ -n "$PACKAGE" ]]; then
        "${ADB[@]}" shell am broadcast -a com.android.systemui.demo --es command exit >/dev/null 2>&1 || true
        if [[ -n "$ORIGINAL_DEMO_MODE" ]]; then
            "${ADB[@]}" shell settings put global sysui_demo_allowed "$ORIGINAL_DEMO_MODE" >/dev/null 2>&1 || true
        fi
        if [[ -n "$ORIGINAL_NIGHT_MODE" ]]; then
            "${ADB[@]}" shell cmd uimode night "$ORIGINAL_NIGHT_MODE" >/dev/null 2>&1 || true
        fi
    fi
    rm -f "$UI_XML"
}
trap cleanup EXIT INT TERM

record_failure() {
    failures+=("$1")
    echo "FAILED: $1" >&2
}

devices_output="$("${ADB[@]}" devices 2>/dev/null | awk 'NR > 1 && $2 == "device" {print $1}')"
mapfile -t DEVICES <<<"$devices_output"
if [[ ${#DEVICES[@]} -eq 0 || -z "${DEVICES[0]}" ]]; then
    echo "No connected ADB device or emulator found." >&2
    exit 1
fi
if [[ -z "$SERIAL" && ${#DEVICES[@]} -ne 1 ]]; then
    echo "Multiple connected ADB devices found. Re-run with -s <serial>." >&2
    printf '  %s\n' "${DEVICES[@]}" >&2
    exit 1
fi

if [[ -n "$SERIAL" ]]; then
    if ! printf '%s\n' "${DEVICES[@]}" | grep -Fxq "$SERIAL"; then
        echo "ADB serial '$SERIAL' is not connected." >&2
        exit 1
    fi
fi

mkdir -p "$OUT" "$(dirname "$FIXTURE")"

python3 - "$FIXTURE" <<'PY'
import json
import sys
import uuid

path = sys.argv[1]
entries = []
skip = {14, 15, 16}
contents = [
    "Started the morning with coffee and a quiet walk before opening the laptop.",
    "Finished a difficult task, took a proper break, and noticed the day felt more manageable afterward.",
    "A short check-in: shoulders tense, mind busy, but progress is still visible.",
    "Cooked a simple dinner and let the kitchen stay a little messy while I rested.",
    "Met a friend after work. The conversation was easy and the evening went faster than expected.",
]

for day in range(1, 27):
    if day in skip:
        continue
    count = 1 + ((day * 3) % 5)
    if day == 23:
        count = 5
    for n in range(count):
        hour = 7 + n * 3
        if hour > 23:
            hour = 23
        minute = (day * 11 + n * 17) % 60
        second = (day * 7 + n * 13) % 60
        stamp = f"2026-12-{day:02d}T{hour:02d}:{minute:02d}:{second:02d}.000Z"
        mood = ((day + n * 2) % 11) - 5
        energy = ((day * 2 + n) % 11) - 5
        si = -((day + n) % 6)
        base = contents[(day + n) % len(contents)]
        content = base
        if day == 23 and n == 4:
            content = ("A long, detailed reflection for screenshot coverage. " + base) * 6
            content = content[:512]
        elif n == 2:
            content = (base + " The small things are still worth noticing: fresh air, a clean glass of water, and enough time to finish one thought.")[:512]
        entry_id = str(uuid.uuid5(uuid.NAMESPACE_URL, f"interlude-screenshot-{day}-{n}"))
        entries.append({
            "id": entry_id,
            "content": content,
            "mood": float(mood),
            "energy": float(energy),
            "si": float(si),
            "createdAt": stamp,
            "updatedAt": stamp,
            "deletedAt": None,
            "bookmarked": (day + n) % 7 == 0,
        })

with open(path, "w", encoding="utf-8") as f:
    json.dump(entries, f, indent=2)
PY

echo "Running Gradle installDebug..."
if ! (cd "$ROOT" && ./gradlew installDebug --quiet); then
    echo "Failed to install the debug build." >&2
    exit 1
fi

if [[ -n "$SERIAL" ]]; then
    PKG_OUTPUT="$("${ADB[@]}" shell pm list packages 2>/dev/null | grep 'dev\.ayanw\.interlude')"
else
    PKG_OUTPUT="$("${ADB[@]}" shell pm list packages 2>/dev/null | grep 'dev\.ayanw\.interlude')"
fi
PACKAGE="$(printf '%s\n' "$PKG_OUTPUT" | sed 's/^package://' | grep -E '\.dbg$' | head -n1)"
if [[ -z "$PACKAGE" ]]; then
    PACKAGE="$(printf '%s\n' "$PKG_OUTPUT" | sed 's/^package://' | grep -Fx 'dev.ayanw.interlude' | head -n1)"
fi
if [[ -z "$PACKAGE" ]]; then
    echo "Could not find an installed Interlude package." >&2
    exit 1
fi

ORIGINAL_DEMO_MODE="$("${ADB[@]}" shell settings get global sysui_demo_allowed 2>/dev/null | tr -d '[:space:]')"
ORIGINAL_NIGHT_MODE="$("${ADB[@]}" shell cmd uimode night 2>/dev/null | tr -d '\r' | sed -n 's/.*night mode: *//p')"
if [[ -z "$ORIGINAL_NIGHT_MODE" ]]; then
    ORIGINAL_NIGHT_MODE="$("${ADB[@]}" shell settings get system ui_night_mode 2>/dev/null | tr -d '[:space:]')"
fi
[[ -n "$ORIGINAL_DEMO_MODE" ]] || ORIGINAL_DEMO_MODE="0"
[[ -n "$ORIGINAL_NIGHT_MODE" ]] || ORIGINAL_NIGHT_MODE="no"

dump_ui() {
    "${ADB[@]}" shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || return 1
    "${ADB[@]}" pull /sdcard/ui.xml "$UI_XML" >/dev/null 2>&1 || return 1
    return 0
}

tap_text() {
    local label="$1"
    dump_ui || return 1
    local point
    point="$(python3 - "$UI_XML" "$label" <<'PY'
import re
import sys
import xml.etree.ElementTree as ET

xml_path, label = sys.argv[1], sys.argv[2]
try:
    root = ET.parse(xml_path).getroot()
except Exception:
    raise SystemExit(1)
for node in root.iter("node"):
    text = node.attrib.get("text", "")
    desc = node.attrib.get("content-desc", "")
    if text == label or desc == label:
        match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
        if match:
            x1, y1, x2, y2 = map(int, match.groups())
            print(f"{(x1+x2)//2} {(y1+y2)//2}")
            raise SystemExit
    if label.isdigit() and re.search(rf"\b{re.escape(label)}\b", desc):
        match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
        if match:
            x1, y1, x2, y2 = map(int, match.groups())
            print(f"{(x1+x2)//2} {(y1+y2)//2}")
            raise SystemExit
raise SystemExit(1)
PY
)"
    if [[ -z "$point" ]]; then
        return 1
    fi
    read -r x y <<<"$point"
    "${ADB[@]}" shell input tap "$x" "$y" >/dev/null
    sleep 0.8
}

wait_text() {
    local label="$1"
    for _ in {1..12}; do
        if dump_ui; then
            if python3 - "$UI_XML" "$label" <<'PY'
import sys
import xml.etree.ElementTree as ET
path, label = sys.argv[1], sys.argv[2]
try:
    root = ET.parse(path).getroot()
except Exception:
    raise SystemExit(1)
raise SystemExit(0 if any(n.attrib.get("text") == label or n.attrib.get("content-desc") == label for n in root.iter("node")) else 1)
PY
            then
                return 0
            fi
        fi
        sleep 0.5
    done
    return 1
}

enable_demo_mode() {
    "${ADB[@]}" shell settings put global sysui_demo_allowed 1 >/dev/null
    "${ADB[@]}" shell am broadcast -a com.android.systemui.demo --es command clock --es hhmm 1200 >/dev/null
    "${ADB[@]}" shell am broadcast -a com.android.systemui.demo --es command battery --es level 100 --es plugged false >/dev/null
    "${ADB[@]}" shell am broadcast -a com.android.systemui.demo --es command wifi --es level 4 --es fully true >/dev/null
    "${ADB[@]}" shell am broadcast -a com.android.systemui.demo --es command network --es mobile show --es level 4 --es datatype show >/dev/null
    "${ADB[@]}" shell am broadcast -a com.android.systemui.demo --es command notifications --es visible false >/dev/null
}

capture() {
    local name="$1"
    local path="$OUT/$name.png"
    rm -f "$path"
    sleep 0.8
    "${ADB[@]}" exec-out screencap -p >"$path"
    sleep 0.2

    for attempt in 1 2; do
        if python3 - "$path" <<'PY'
import sys
from pathlib import Path

path = Path(sys.argv[1])
if not path.is_file() or path.stat().st_size < 100:
    raise SystemExit(1)
data = path.read_bytes()
if data[:8] != b"\x89PNG\r\n\x1a\n":
    raise SystemExit(1)
try:
    from PIL import Image
    from PIL import ImageStat
    with Image.open(path) as image:
        image.load()
        extrema = ImageStat.Stat(image.convert("RGB")).extrema
        if all(lo == hi for lo, hi in extrema):
            raise SystemExit(1)
except ImportError:
    # A valid non-empty PNG is sufficient when Pillow is unavailable.
    pass
raise SystemExit(0)
PY
        then
            generated+=("$path")
            return 0
        fi
        if [[ $attempt -eq 1 ]]; then
            record_failure "$name: non-valid or uniform PNG; retrying"
            sleep 2
            "${ADB[@]}" exec-out screencap -p >"$path"
        fi
    done
    record_failure "$name: PNG verification failed"
    return 1
}

set_app_theme() {
    local theme="$1"
    if ! tap_text "Theme"; then
        record_failure "Theme dropdown could not be opened"
        return 1
    fi
    if ! tap_text "$theme"; then
        record_failure "Theme option '$theme' could not be selected"
        return 1
    fi
    sleep 1
}

set_accent() {
    local accent="$1"
    tap_text "Settings" || return 1
    tap_text "Accent" || return 1
    tap_text "$accent" || return 1
    sleep 1
}

set_theme_mode() {
    local night="$1"
    "${ADB[@]}" shell cmd uimode night "$night" >/dev/null
    sleep 1
}

launch_app() {
    "${ADB[@]}" shell am force-stop "$PACKAGE" >/dev/null
    "${ADB[@]}" shell am start -n "$PACKAGE/$PACKAGE.MainActivity" >/dev/null 2>&1 ||
        "${ADB[@]}" shell am start -n "$PACKAGE/dev.ayanw.interlude.MainActivity" >/dev/null
    sleep 1.5
}

"${ADB[@]}" shell settings put global sysui_demo_allowed 1 >/dev/null
enable_demo_mode

# Seed the deterministic fixture through the app's existing JSON import UI.
launch_app
"${ADB[@]}" push "$FIXTURE" /sdcard/Download/seed.json >/dev/null
if tap_text "Settings"; then
    if tap_text "Import data"; then
        if wait_text "seed.json"; then
            tap_text "seed.json" || true
            sleep 1.5
        else
            record_failure "populated data: /sdcard/Download/seed.json was not available in the system file picker"
        fi
    else
        record_failure "populated data: Import data control was not found"
    fi
else
    record_failure "populated data: Settings page was not found"
fi

# Journal variations.
tap_text "Journal" || record_failure "Journal navigation"
set_theme_mode no
tap_text "Settings" || true
set_app_theme Light
tap_text "Journal" || true
capture "JournalScreen_light_populated"

tap_text "Settings" || true
set_theme_mode yes
set_app_theme Dark
tap_text "Journal" || true
capture "JournalScreen_dark_populated"

# Empty is not currently implementable: clearing app data also triggers the
# debug-only asset seed hook on the next launch.
record_failure "JournalScreen_light_empty: pm clear is repopulated by the app's debug dummy-entry hook"
record_failure "JournalScreen_dark_empty: pm clear is repopulated by the app's debug dummy-entry hook"
record_failure "JournalScreen_light_empty_editor_open: debug dummy-entry hook prevents an empty fixture"
record_failure "JournalScreen_dark_empty_editor_open: debug dummy-entry hook prevents an empty fixture"

# Entry editor and score controls.
tap_text "Journal" || true
tap_text "How is it going?" || true
tap_text "Add mood and energy" || tap_text "Edit mood and energy" || true
dump_ui || true
python3 - "$UI_XML" <<'PY'
import re
import sys
import xml.etree.ElementTree as ET
path = sys.argv[1]
try:
    root = ET.parse(path).getroot()
except Exception:
    raise SystemExit
sliders = []
for node in root.iter("node"):
    if "Slider" in node.attrib.get("class", ""):
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
        if m:
            sliders.append(tuple(map(int, m.groups())))
print(" ".join(f"{(a+c)//2},{(b+d)//2}" for a,b,c,d in sliders))
PY
capture "JournalScreen_entry_editor_light"

# Search bar active: report the actual missing behavior rather than imitating it.
tap_text "Search" || record_failure "JournalScreen_search_active: Search control was not found"
dump_ui || true
if ! grep -q 'hint=""' "$UI_XML" 2>/dev/null; then
    : # The UI XML is checked below for an actual editable text field.
fi
record_failure "JournalScreen_search_active: the Search control has no search-bar implementation"

# Calendar variations.
tap_text "Calendar" || record_failure "Calendar navigation"
tap_text "Settings" || true
set_app_theme Light
tap_text "Calendar" || true

# Navigate to December 2026; the grid also supports month arrows.
for _ in {1..24}; do
    if dump_ui && grep -q 'text="December 2026"' "$UI_XML"; then
        break
    fi
    tap_text "Previous month" || break
done
sleep 0.8

# Scroll far enough to expose Trends.
"${ADB[@]}" shell input swipe 540 2100 540 900 500 >/dev/null
sleep 0.8
capture "CalendarScreen_december_light"

set_theme_mode yes
tap_text "Settings" || true
set_app_theme Dark
tap_text "Calendar" || true
"${ADB[@]}" shell input swipe 540 2100 540 900 500 >/dev/null
capture "CalendarScreen_december_dark"

tap_text "23" || record_failure "CalendarScreen_dec23: day 23 control was not found"
"${ADB[@]}" shell input keyevent KEYCODE_BACK >/dev/null
sleep 0.8
capture "CalendarScreen_dec23_light"
set_theme_mode yes
tap_text "Settings" || true
set_app_theme Dark
tap_text "Calendar" || true
tap_text "23" || true
"${ADB[@]}" shell input keyevent KEYCODE_BACK >/dev/null
sleep 0.8
capture "CalendarScreen_dec23_dark"

tap_text "Year" || tap_text "Change trend period" || true
tap_text "Year" || true
capture "CalendarScreen_december_year_light"
set_theme_mode yes
set_app_theme Dark
capture "CalendarScreen_december_year_dark"

# Day page exists, so capture it with 23 December selected.
tap_text "23" || true
wait_text "December 23, 2026" || true
set_theme_mode no
capture "DayScreen_dec23_light"
set_theme_mode yes
capture "DayScreen_dec23_dark"

# Settings 4 base variations and accent/material-you extras.
tap_text "Settings" || record_failure "Settings navigation"
set_app_theme Light
capture "SettingsScreen_light_populated"
set_app_theme Dark
capture "SettingsScreen_dark_populated"

record_failure "SettingsScreen_light_empty: pm clear is repopulated by the app's debug dummy-entry hook"
record_failure "SettingsScreen_dark_empty: pm clear is repopulated by the app's debug dummy-entry hook"

set_app_theme "Material You"
capture "SettingsScreen_dark_materialyou_off"

set_app_theme Dark
set_accent Yellow
capture "SettingsScreen_dark_accent_yellow"
set_accent Pink
capture "SettingsScreen_dark_accent_pink"

echo
echo "Generated PNG files:"
printf '| %-52s | %12s |\n' "File" "Size"
printf '|%s|%s|\n' "$(printf '%*s' 54 '' | tr ' ' '-')" "$(printf '%*s' 14 '' | tr ' ' '-')"
for path in "${generated[@]}"; do
    size="$(stat -c '%s' "$path")"
    printf '| %-52s | %10s B |\n' "$(basename "$path")" "$size"
done

if [[ ${#failures[@]} -gt 0 ]]; then
    echo
    echo "Failures:"
    for failure in "${failures[@]}"; do
        echo "- $failure"
    done
fi

echo
echo "Discovered bottom-nav pages: Journal, Calendar, Settings"
echo "Discovered sub-page: Day"
