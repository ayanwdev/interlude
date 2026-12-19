Add a Gradle task `assemblePreRelease` that builds a signed release-style APK whose application ID has the suffix `_pre`, then switch the GitHub workflow to use it.

1. Inspect the repo first: the app module, Gradle DSL (Kotlin or Groovy), the AGP version, the existing `release` build type and signing config, and `.github/workflows/prerelease.yml`.

2. In the app module's build.gradle.kts:
- Add a build type named `preRelease`. Gradle then generates `assemblePreRelease` automatically, so don't hand-write a custom task unless this approach turns out to be impossible.
- Use `initWith(getByName("release"))` so minification and other release settings carry over. Set `matchingFallbacks += "release"`.
- Set `applicationIdSuffix = "_pre"` on it, so the package becomes `dev.ayanw.journalapp_pre`. Don't change `namespace`, and leave the `release` and `debug` application IDs unchanged.
- Give it the same signing config as `release`, under the same condition (only when `KEYSTORE_FILE` is set), so local builds without the keystore still work.
- Leave the APK filename at the default.

3. Check that nothing breaks with the new application ID: look for hardcoded package names in the manifest, FileProvider authorities, ContentProviders, deep links or ProGuard rules. Use `${applicationId}` where needed.

4. Update the workflow:
- Replace `./gradlew assembleRelease` with `./gradlew assemblePreRelease`.
- Keep the VERSION_SUFFIX/VERSION_CODE steps, the keystore decode step and the signing env vars as they are.

5. Verify: run `./gradlew assemblePreRelease` locally and confirm the APK builds. Use adb to confirm the package name ends in `_pre`. Confirm that `assembleRelease` and `assembleDebug` still build. If the keystore isn't available locally, say so, and check that the build succeeds unsigned.

Don't commit or push. Finish by listing the files you changed and the exact APK path.
