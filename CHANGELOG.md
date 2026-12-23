# Changelog

All notable changes to Soft Browser are documented here.
Version names match the Git tags (`v2.3` = versionName `2.3`) and the
`versionCode` in `app/build.gradle`.

## [2.5] — 2026-12-23 (versionCode 32)

- Address-bar suggestions redesigned: at most **3 compact rows**,
  title + site name only (never the full long address), and the
  panel **slides up/down between 3 snap places** (under the toolbar,
  middle, just above the keyboard) with a drag handle; it never
  covers the keyboard and remembers its place.
- Fewer search **security checks**: link prefetch no longer runs on
  search-engine pages (the burst of prefetched searches looked
  automated), security-check pages no longer enter history, and
  cookies are flushed so a solved check stays solved.
- **Default language is English** on a fresh install (a saved
  language choice is unchanged).
- **Theme readability fixed**: stronger contrast in the Light theme
  (muted text, accent, gold button, settings icon chips, hints and
  home-page labels) so text is readable everywhere.
- **Best quality always**: images load at the highest available
  resolution and videos request the highest available quality
  (including YouTube HD); the data saver no longer blocks images,
  and the image tool's JPG quality now defaults to 100.

## [2.4] — 2026-12-21 (versionCode 31)

- Settings reorganized Chrome/Brave style: grouped categories
  (Browser, You & autofill, Privacy & security, About), a
  **Search settings** box that finds deep settings by name, and
  subsection headers inside every category.
- Fixed settings rows so a tap **anywhere on the row** (title,
  summary, icon or arrow) works — previously only the arrow area
  responded.
- Home-page shortcuts are general websites only.

## [2.3] — 2026-12-21 (versionCode 30)

- Soft colors everywhere, with a calmer eye-friendly palette.
- Any text can be long-pressed to copy; paste works in the address bar
  and in web forms.
- Reorganized bilingual (বাংলা / English) in-app help guide with search
  and soft highlighters.
- F-Droid-ready: fastlane metadata (English + বাংলা), GPL-3.0-or-later
  licence file, and a dedicated `fdroid` build flavor without the
  self-updater (F-Droid delivers updates itself).
- Public source release on GitHub with the signed APK on the
  [Releases](https://github.com/softstudiobd/SoftBrowser/releases) page.

## Earlier versions

Versions before 2.3 were developed and distributed privately by the
author. 2.3 is the first public open-source release.
