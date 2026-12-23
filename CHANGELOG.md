# Changelog

All notable changes to Soft Browser are documented here.
Version names match the Git tags (`v2.3` = versionName `2.3`) and the
`versionCode` in `app/build.gradle`.

## [2.7] — 2026-12-23 (versionCode 34)

- Settings slimmed to essentials only: **6 categories** (Basics,
  Appearance, Downloads, Autofill & profiles, Privacy & security,
  About), duplicate/unneeded rows removed, **Desktop mode** switch
  in Basics at the front.
- Update check: stale settings from old installs cleared; manual
  check reports latest vs installed version.

## [2.6] — 2026-12-23 (versionCode 33)

- Same app as v2.5; released to verify auto-update detection.

## [2.5] — 2026-12-23 (versionCode 32)

- Address-bar suggestions redesigned: at most **3 compact rows**,
  title + site name only (never the full long address), and the
  panel **slides up/down between 3 snap places** (under the toolbar,
  middle, just above the keyboard) with a drag handle; it never
  covers the keyboard and remembers its place.
- **Auto update check whenever the network arrives** (and on app
  open), background-only with no lag; only a strictly newer version
  is offered, a previous version is never detected again.
- Settings cleaned: duplicate rows removed, Tabs & startup and
  Language merged into Basics, nothing buried deep.
- Fewer search **security checks**: link prefetch no longer runs on
  search-engine pages (the burst of prefetched searches looked
  automated), security-check pages no longer enter history, and
  cookies are flushed so a solved check stays solved.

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
