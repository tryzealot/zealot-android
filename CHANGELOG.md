# Changelog

Check [GitHub Releases](https://github.com/tryzealot/zealot-android/releases)
for published versions.

## Unreleased

Changes for the next release will be added here.

## 0.4.1

**Fixes a startup crash in minified apps.** With `v0.4.0`, R8 could remove the constructor that Room uses to open the WorkManager database. The SDK now ships the required keep rules.

### What's Changed

- Keep the configured colors and typeface when the update sheet is minimized. The button shows localized download progress when the file size is known and a check mark when the APK is ready.
- Show a rotating indicator while checking for updates and preparing installation. Improve line wrapping at large font sizes and make scrollable release notes easier to spot.
- Ignore taps on dismissed prompts and handle the Activity losing its window while the sheet opens.
- Keep release links available when WorkManager has not been initialized or the download request exceeds its input size limit.

### Upgrade

Change the dependency version from `v0.4.0` to `v0.4.1`. No source or manifest changes are required. If you added a keep rule for `androidx.work.impl.WorkDatabase_Impl` solely to work around the startup crash, you can remove it after upgrading.

### Versions and Dependencies

- Android API 21 or later with `compileSdk` 37 or later.
- Dependencies remain OkHttp `5.5.1`, AndroidX Core `1.13.1` and WorkManager `2.10.5`.
- Built with JDK `17`, Gradle `9.9.2` and Android Gradle Plugin `9.5.2`.

## 0.4.0

### What's Changed

- Add lifecycle-aware update checks and automatic Activity prompts. **Later** suppresses automatic prompts for the selected build and channel for the current app process, while an explicit `checkNow()` can show the deferred release again.
- Add optional in-app APK download and installation for Zealot-distributed builds, with WorkManager, a minimizable bottom sheet, notification progress, APK verification, cancellation and restart recovery.
- Expose `UpdatePrompts.downloadsEnabled` so an app can check whether in-app downloads are available. Unsupported installations keep the release-link flow and report the reason in the log.
- Localize the built-in update UI in English, Simplified Chinese, German, French and Russian. Add `setLocale(Locale)` for a per-instance override.
- Allow apps to customize the in-app update sheet with Android colors and a custom typeface.
- Keep the update sheet inside system insets and make long release notes fully scrollable.
- Add one-call update prompts for an Activity with light and dark themes, app branding, animated release notes and manual checks.
- Add an opt-in update check that follows Activity resume and pause events. It retries after an error or cancellation and stops after the first successful result.
- Verify JVM compatibility with the checked-in API baseline generated from the published `v0.3.1` AAR and build independent Java and Kotlin consumers in debug and release with R8.

### Upgrade

Apps using `v0.3.1` can replace the dependency version with `v0.4.0`. Existing Kotlin and Java entry points remain available. APK downloads are opt-in and require the manifest setup described in the [automatic updates guide](documentation/automatic-updates.md#download-apks-in-the-app).

### Versions and Dependencies

- Minimum Android API: 21. Minimum `compileSdk` for consuming apps: 37.
- Published dependencies: OkHttp `5.5.1`, AndroidX Core `1.13.1`, and WorkManager `2.10.5`.
- SDK build toolchain: JDK `17`, Gradle `9.9.2`, and Android Gradle Plugin `9.5.2`.

## 0.3.1

### What's Changed

- Update OkHttp to 5.5.1 and align MockWebServer with it. Update the build to
  Android Gradle Plugin 9.5.2 and Gradle 9.9.2, and the tests to Robolectric 4.18.1.
- Document the versioning and release process.
- Publish stable releases after CI verifies the tagged JitPack artifact in an independent Android app, including a release build with R8.
- Document the verified upstream Gradle dependency and link to release notes from the README.

### Upgrade

Apps using the accepted `0.3.0` build can replace the dependency SHA with
`v0.3.1`. Existing Kotlin and Java calls continue to work.

### Versions and Dependencies

- Minimum Android API: 21. Minimum `compileSdk` for consuming apps: 37.
- Published dependencies: OkHttp `5.5.1` and Kotlin standard library `2.2.10`.
- SDK build toolchain: JDK `17`, Gradle `9.9.2`, and Android Gradle Plugin `9.5.2`.

## 0.3.0 — Accepted upstream

- Add typed update results and cancellable checks for Kotlin and Java callers.
- Allow apps to supply their own OkHttp client, callback executor and update UI, or customize the built-in dialog.
- Validate update responses and release links, and distinguish network and server errors from an up-to-date result.
- Modernize the build and verify the published SDK in an independent Android app with R8. [PR #3](https://github.com/tryzealot/zealot-android/pull/3)

The minimum Android version is API 21 and the consuming app requires
`compileSdk` 37 or newer. The SDK now depends on OkHttp 5.5.0. The package
`im.ews.zealot` and legacy entry points remain available. See
[migration notes](documentation/migration.md#upgrade-from-020).

[Full Changelog](https://github.com/tryzealot/zealot-android/compare/2ee4b3a9e0ded0b670484b2343e1cfecb23958ab...e8a168e75f552a133111ffc3bd320967e04c1972)
