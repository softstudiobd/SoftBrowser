# Contributing to Soft Browser

Thank you for your interest in Soft Browser! Bug reports, feature ideas
and pull requests are all welcome.

## Reporting bugs

Please use the [issue tracker](https://github.com/softstudiobd/SoftBrowser/issues)
and include your phone model, Android version, Soft Browser version and,
for crashes, the crash log from Settings → Crash log. Never post your
profile backup file, passwords or personal documents in an issue.

## Building

Requirements: JDK 17 and the Android SDK (platform 35). No API keys,
no extra setup, no external dependencies.

```bash
./gradlew assembleFullRelease    # GitHub flavor (with update checker)
./gradlew assembleFdroidRelease  # F-Droid flavor (no self-updater)
```

APKs are written to `app/build/outputs/apk/<flavor>/release/`.
Release APKs built this way are unsigned; sign with your own key to
install a release build, or use `assembleFullDebug` for testing.

## Project layout

- `app/src/main/java/com/softstudio/softbrowser/`
  - `MainActivity.java` — browser UI, tabs, settings, shields, downloads
  - `ProfileStore.java` — autofill profile storage on the device
  - `AutofillJs.java` — form detection/filling script injected into pages
  - `HomeContent.java` — home page dates, holidays, ayat/hadis card
  - `CrashLog.java` — on-device crash log shown on next launch
  - `ApkFileProvider.java` — file provider for update APK installs
- `app/src/fdroid/` — F-Droid flavor manifest overlay
- `fastlane/metadata/android/` — store listing texts (en-US, bn)
- `metadata/` — draft F-Droid (fdroiddata) metadata

## Ground rules

- Keep it dependency-free: plain Java and the Android framework only.
  No trackers, analytics, ads or proprietary libraries — ever.
- User data stays on the device. Nothing may be sent to the developer
  or any third party beyond what a web page itself requests.
- Every source file carries the SPDX header
  `GPL-3.0-or-later` with the copyright notice; keep it that way.
- Match the existing code style (the UI is built in code, no XML layouts).
- Test on a real device when you can, and say in the pull request what
  you tested.

## Licence

By contributing, you agree that your contribution is licensed under the
[GNU General Public License v3.0 or later](LICENSE), the same licence
as the rest of the project.
