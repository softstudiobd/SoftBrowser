# F-Droid submission — Soft Browser

Status: **prepared, not yet submitted.** F-Droid does not accept an
uploaded APK; it clones this public repository, builds the app on its
own servers and signs it with the F-Droid key. Submission is a merge
request to [fdroiddata](https://gitlab.com/fdroid/fdroiddata).

## What is already in place

- Public source repository with a free licence
  (GPL-3.0-or-later, see `LICENSE` and the SPDX headers in every
  source file).
- Zero external dependencies, no trackers, no analytics, no
  proprietary libraries; plain Java on the system WebView.
- A dedicated **`fdroid` build flavor** (`assembleFdroidRelease`):
  the built-in GitHub update checker is compiled out and the
  `REQUEST_INSTALL_PACKAGES` / `POST_NOTIFICATIONS` permissions are
  removed, because F-Droid delivers updates itself.
- Fastlane listing metadata in `fastlane/metadata/android/`
  (`en-US` + `bn`: title, short/full description, changelog, icon,
  feature graphic).
- Draft fdroiddata metadata in
  `metadata/com.softstudio.softbrowser.yml`
  (Internet category, `UpdateCheckMode: Tags`,
  `AutoUpdateMode: Version`, Gradle flavor `fdroid`).
- Release tags match `versionName` (`v2.3` for versionName `2.3`),
  and `versionName`/`versionCode` are plain literals in
  `app/build.gradle`, as F-Droid's update checker requires.

## Remaining steps

1. Add real phone screenshots to
   `fastlane/metadata/android/en-US/images/phoneScreenshots/`
   (and `bn/`) and tag a release containing them — F-Droid reads
   listing metadata from the latest tagged release.
2. Fork `fdroid/fdroiddata` on GitLab, branch
   `com.softstudio.softbrowser`, and add
   `metadata/com.softstudio.softbrowser.yml` with the build
   `commit:` set to the **full commit hash** of the release tag.
3. Run `fdroid rewritemeta`, `fdroid lint`, `fdroid checkupdates`
   and a test `fdroid build`, or let the fork's CI pipelines check it.
4. Open the merge request (“New App: com.softstudio.softbrowser”)
   and answer packager questions.

Notes for reviewers: `usesCleartextTraffic` is enabled because this
is a browser and some sites are still http-only; HTTPS upgrade is on by default. Location, camera and
microphone are requested at runtime, per website, with an
Ask/Allow/Block setting. The home-page ayat/hadis card is fetched
from `api.alquran.cloud` / the `fawazahmed0/hadith-api` dataset at
most every 6 hours, with a bundled offline fallback.
