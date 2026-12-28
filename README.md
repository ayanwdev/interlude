<div align="center">

<img src=".github/icon.svg" width="112" height="112" alt="Interlude logo">

# Interlude

**A minimal, offline interstitial journal.**<br>
Jot down what you're doing and how you feel, between tasks.

### Local-only · No account

[![Latest pre-release](https://img.shields.io/github/v/release/ayanwdev/interlude?include_prereleases&label=Download&color=3480E8)](https://github.com/ayanwdev/interlude/releases/latest)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-4E8F3A?logo=android&logoColor=white)](#install)
[![License: GPL-3.0](https://img.shields.io/github/license/ayanwdev/interlude?color=387CDA)](LICENSE)

</div>

## Features

- **Quick capture:** an always-visible composer for notes up to 512 characters.
- **Timeline:** entries grouped by date, with to-the-second timestamps.
- **Mood and energy:** optional sliders from `−5.0` to `+5.0`, plus a suicidal ideation slider you can turn on or off.
- **Entry actions:** edit, copy, bookmark or delete with a long press.
- **Bookmarks and trash:** restore deleted entries within 30 days.
- **Import and export:** back up and restore your entries as JSON.
- **Themes:** Auto, Material You (Android 12+), AMOLED, dark and light, with five accent colors.
- **Developer mode:** copy full entry JSON and export diagnostic logs.
- **Private:** no internet permission, accounts, ads or analytics.

> Interlude is a journal, not a medical or crisis tool, and nobody monitors your entries. If you might be in danger, contact local emergency services or find a helpline at [findahelpline.com](https://findahelpline.com).

## Install

Interlude is **not available on any app store yet**. Download the latest pre-release APK from [GitHub Releases](https://github.com/ayanwdev/interlude/releases/latest) (Android 8+, API 26+) and install it on your device, allowing installs from that source when prompted.

Pre-release and debug builds use their own application IDs and names (**Interlude Dev** and **Interlude Debug**), so they can be installed alongside a release build.

## Learn more

- [Source code](https://github.com/ayanwdev/interlude) and [issues](https://github.com/ayanwdev/interlude/issues) — bugs and ideas live on GitHub
- [Privacy by design](app/src/main/AndroidManifest.xml): no internet permission is declared; entries and settings never leave your device
- [Building from source](AGENTS.md): `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, and `./gradlew lintDebug` (or `./gradlew assemblePreRelease` for the pre-release variant). Requires JDK 25 for the Gradle daemon and Android SDK API 37.
- [Project notes](AGENTS.md): package layout, build and toolchain constraints, and R8 setup
- [License](LICENSE): GNU General Public License v3.0

## License

[GPL-3.0](LICENSE).
