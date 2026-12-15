# AGENTS.md

## Project

Early-stage single-module Android app (`:app`) in Kotlin + Jetpack Compose Material3.
Application ID/namespace: `dev.ayanw.journalapp`.

- Entrypoint: `app/src/main/java/dev/ayanw/journalapp/MainActivity.kt`
- Mood model: `Mood.kt` (10 moods, IDs 0–9, mapped to `res/drawable/ic_mood_*.xml`)
- Theme: `ui/theme/` (Material3, dynamic color on Android 12+)
- Source Twemoji SVGs live in `twemoji-svg/`; mood vector drawables are derived from them.

## Build & test

Use the Gradle wrapper (Gradle 9.6.0, AGP 9.5.3, Kotlin 2.2.10):

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest   # requires a running device/emulator
./gradlew lintDebug
```

Single unit test:

```bash
./gradlew testDebugUnitTest --tests "dev.ayanw.journalapp.ExampleUnitTest"
```

## Toolchain constraints

- Gradle daemon requires JDK 25 (`gradle/gradle-daemon-jvm.properties`); foojay toolchain resolver downloads it automatically if missing. Do not assume the system JDK works.
- `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`. `compileSdk` uses AGP 9's block DSL (`compileSdk { version = release(37) }`) — don't rewrite to `compileSdk = 37`.
- Java source/target compatibility stays at 11.
- `local.properties` is gitignored and machine-specific (`sdk.dir=/home/ayanw/Media/Android`); recreate it on a new machine.
- Android SDK components for API 37 must be installed at that `sdk.dir`.

## R8 / release

- Release optimization is enabled via AGP's built-in `optimization { enable = true; packageScope = ... }` in `app/build.gradle.kts`.
- Project keep rules belong in `app/src/main/keepRules/*.keep` (AGP merges the whole directory). There is no `proguard-rules.pro`.

## Notes

- Compose BOM is `2026.02.01`; `MainActivity` uses the newer state-based `TextField` API (`rememberTextFieldState`) rather than `value`/`onValueChange`.
- No CI workflows or pre-commit hooks exist yet; run build/tests locally before finishing.
