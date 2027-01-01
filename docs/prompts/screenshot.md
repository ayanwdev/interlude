take a screenshot of every page in the app and store them in the ignore directory in png format.

- each screenshot should be named as its Page composable, followed by the variation, e.g. `JournalScreen_dark_populated.png`
- save to `/ignore/screenshots/`. Create it if missing, and make sure `ignore/` is in .gitignore. Overwrite existing files on each run.
- capture from the running app with adb on a connected device or
  emulator: `adb exec-out screencap -p > file.png`. Do not use
  Roborazzi, Paparazzi or any other test library, and don't add
  dependencies to the app.
- put the whole flow in one script, `scripts/screenshots.sh`, so it can
  be rerun with one command. Check `adb devices` first and stop with a
  clear message if there is no device or more than one (use `-s` if the
  user passes a serial).

Setup
- install and launch the debug build (`./gradlew installDebug`), then
  start it with `adb shell am start -n <package>/<MainActivity>`.
- turn on demo mode for a clean status bar: enable it with
  `adb shell settings put global sysui_demo_allowed 1` and use the
  `com.android.systemui.demo` broadcasts (clock 1200, full battery,
  full wifi and signal, no notifications). Turn it off when the script
  ends, even on failure (use `trap`).
- switch theme with `adb shell cmd uimode night yes|no`, and wait ~1s
  after each switch. Restore the original mode at the end.

Navigating
- don't hardcode pixel coordinates. Use
  `adb shell uiautomator dump /sdcard/ui.xml`, pull it, and find
  elements by text or content-desc (e.g. "Calendar", "Settings",
  "Journal", the day numbers), then tap the center of their bounds.
  Write one small helper `tap_text "<label>"` and reuse it.
- wait for the UI to settle after every action (sleep 0.8s, or poll the
  dump until the expected text shows).
- discover the pages by reading the nav graph, not by guessing, and list
  what you found at the end. Skip pages that don't exist yet (e.g. the
  Day page).

Data
- populated variations need seed data. Check whether the app's
  import-data feature (or a debug-only seed hook) can load a file. If
  so, generate a deterministic fixture `scripts/fixtures/seed.json` in
  the app's export format and push it with `adb push`, then import it
  through the UI. If neither is possible, tell me what is missing and
  stop. Don't change app code on your own.
- the fixture: realistic entries across December 2026 (1-5 per day on
  most days, a few days with none, none after 26 Dec), mood and energy
  varying across -5..+5 with one gap of 2-3 days, some entries near the
  512 character limit.
- empty variations: clear the data with `adb shell pm clear <package>`,
  then relaunch and get past any first-run screen.
- the real device date will decide "today". If it isn't 26 Dec 2026,
  don't change the system clock. Just note it in the summary, and use
  the December month and the 23rd as specified below.

Variations for every page
1. light_populated
2. dark_populated
3. light_empty
4. dark_empty
- Settings: also dark_materialyou_off, and dark_accent_<name> for the
  first and last fixed accents (change them through the UI).
- Journal: also the entry editor open, mood/energy sliders at a
  non-zero value, and the search bar active.

Calendar page (extra, in addition to the 4 variations)
- `CalendarScreen_december_light.png` / `_dark.png`: December 2026
  visible (navigate with the month arrows), Month trend mode, nothing
  selected.
- `CalendarScreen_dec23_light.png` / `_dark.png`: same, with 23 December
  tapped (accent border).
- `CalendarScreen_december_year_light.png` / `_dark.png`: Year trend mode
  (use the Month/Year dropdown).
- If the Day page exists, also `DayScreen_dec23_light.png` / `_dark.png`
  (tap the 23rd). If not, skip it and mention that in the summary.
- the Trends section is below the fold, so scroll with
  `adb shell input swipe` (or capture a second shot after scrolling)
  so the graph is visible in the screenshot.

Output
- when done, print a table of every generated file with its size, plus
  any page or variation that failed and why.
- verify each PNG is non-empty and not an all-black frame. Retry once
  after a longer wait if it is.
- keep the script idempotent: rerunning it leaves the device in its
  original state (theme restored, demo mode off).
