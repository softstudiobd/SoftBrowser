<p align="center">
  <img src="docs/icon.png" width="128" alt="Soft Browser icon">
</p>

<h1 align="center">Soft Browser</h1>

<p align="center">
  <b>Fast browser with autofill profiles, ad-block and offline image tools</b><br>
  অটোফিল প্রোফাইল, অ্যাড-ব্লক ও অফলাইন ছবির টুলসসহ দ্রুত ব্রাউজার
</p>

<p align="center">
  <a href="https://github.com/softstudiobd/SoftBrowser/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/softstudiobd/SoftBrowser"></a>
  <a href="LICENSE"><img alt="License: GPL-3.0-or-later" src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg"></a>
  <a href="https://github.com/softstudiobd/SoftBrowser/actions/workflows/build.yml"><img alt="Build" src="https://github.com/softstudiobd/SoftBrowser/actions/workflows/build.yml/badge.svg"></a>
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-green.svg">
</p>

<p align="center">
  Developer / ডেভেলপার: <b>Razibul Islam</b> (Soft Studio BD)
</p>

![Soft Browser](docs/feature-graphic.png)

Soft Browser একটি ছোট, দ্রুত WebView ব্রাউজার, যার প্রধান ফিচার
**অটোফিল প্রোফাইল**। একবার যেকোনো ওয়েবসাইটের ফর্ম পূরণ করলেই
প্রোফাইল নিজে তৈরি হয়ে যায়, এরপর সব ওয়েবসাইটের ফর্ম অটো পূরণ হয়।

Soft Browser is a compact, fast WebView browser built around an
**autofill profile** system that works on web forms everywhere. Fill a
form once and your profile is created automatically; after that, forms
on all websites fill automatically — including photo and signature
uploads at the exact size each site asks for.

- Package: `com.softstudio.softbrowser` · Version 2.3 (versionCode 30)
- Android 7.0+ (minSdk 24), target SDK 35, plain Java
- **No external dependencies**, no account, no trackers, no analytics,
  no proprietary libraries — rendering uses your phone's system WebView
- Licence: **GPL-3.0-or-later** — see [Licence](#licence--লাইসেন্স)

## Download / ডাউনলোড

- **GitHub Release (signed APK):**
  [latest release](https://github.com/softstudiobd/SoftBrowser/releases/latest)
  — download `SoftBrowser-v2.3.apk` and install it. This build can
  check GitHub for updates itself (Settings → Update settings).
- **F-Droid:** submission is prepared (dedicated `fdroid` flavor +
  fastlane metadata) — see [docs/FDROID.md](docs/FDROID.md). F-Droid
  builds from this source and signs with its own key, so an F-Droid
  install cannot update over the GitHub APK (or vice versa); uninstall
  first if you switch channels.
- **Build from source:** see [Build](#build--বিল্ড).

## Features / ফিচার

### 👤 Autofill profiles / অটোফিল প্রোফাইল

- **Auto-create:** no profile is bundled. Filling a website form once
  creates your profile automatically — no manual entry needed.
- **One profile edits in place** (duplicates merge automatically);
  extra profiles can be created/imported and switched.
- **74 fields** for the details web forms commonly ask: name (EN/BN),
  father's/mother's name (EN/BN), date of birth, NID, birth
  registration, mobile, email, present + permanent address
  (division/district/upazila/post office/post code/village),
  SSC/Dakhil, HSC/Alim, Diploma and Degree/Honours results, experience,
  quota, blood group, height/weight and more. Field labels are matched
  in English and Bangla.
- **Auto-fill on page load** plus a ⚡ toolbar button; a field with
  several saved values asks which one to use. Change history is kept
  per profile (long-press to view).
- **Sensitive fields are never captured or filled:** password, captcha,
  OTP, verification code, card number, CVV, PIN.
- **Per-site saved logins:** username/password are saved on the device
  and filled only on that exact site; view/delete them in Settings.
  Nothing is saved or filled in incognito tabs.
- **Backup/restore:** export the profile to a file and import it later
  (Merge or Replace). The backup is a plain JSON file containing your
  profile — **keep it private, never share it.**

### 🖼 Photo, signature & image tools / ছবি ও স্বাক্ষর

- Photo and signature are stored **per exact resolution + format**
  (e.g. photo 300×300, signature 300×80). The size a site requires is
  detected from the page (English or Bangla), remembered per site, and
  an exact saved variant **fills the upload automatically**.
- Optional auto-resize (on by default): the nearest saved image is
  scaled to the required size/KB. Pictures are never cropped and no
  border is added — only the resolution changes.
- **Offline Image tools:** custom Width×Height, presets (300×300,
  600×600, 300×80, Passport 413×531, …), max KB/MB, JPG quality or PNG,
  then save to `Pictures/SoftBrowser`, share, or save into a profile.
  Fully offline.

### 🛡 Shields / অ্যাড-ব্লক ও প্রাইভেসি

- Ad-block and tracker blocking (on by default) with blocked counters
  and a per-site Shields panel (whitelist).
- Cosmetic filtering, optional cookie-banner hiding, pop-up blocker,
  custom block rules and a downloadable filter-list URL.
- HTTPS upgrade (on by default), Safe Browsing, cookie controls,
  strict mode (third-party scripts/iframes/cookies), clear browsing
  data by type and time range, clear-on-exit.
- Per-site settings (JavaScript, images, desktop mode, web dark) and
  site permissions for location / camera / microphone
  (Ask / Allow / Block, asked per website by default).
- Advanced: data saver, cache mode, fingerprint protection, WebRTC
  leak protection, referrer policy, mixed-content and
  certificate-error modes.

### 🌐 Browsing / ব্রাউজিং

- Tabs with card switcher, tab groups, **incognito tabs**, tab restore,
  default-browser support.
- Address/search bar with local suggestions; search engines
  **Google (default), Bing, DuckDuckGo**.
- Bookmarks (with folders), searchable history, downloads with
  ask-where-to-save and rename options.
- Find in page, **reader mode**, translate (বাংলা default; English,
  हिन्दी, العربية, اردو), save page as PDF, screenshot, share,
  long-press link/image menu, fullscreen video, pinch + text zoom.
- Any text is long-press copyable, even on sites that block selection;
  paste works in the address bar and forms.

### 🏠 Home page / হোম পেজ

- Bangla date + season, Arabic (Hijri) date, English date and
  Bangladesh government-holiday info (including the next holiday).
- Shortcuts to popular websites.
- A **Quran ayat / Hadis card** that refreshes every 6 hours without
  repeating, fetched online with a bundled offline fallback.

### 🎨 Appearance, help & more / থিম ও হেল্প

- Dark / Light / **System** theme (System by default), soft
  eye-friendly colors, web dark mode, toolbar top/bottom.
- Settings organised in categories, each row with its own icon, no
  duplicates.
- **Bilingual in-app help guide** (বাংলা default, English toggle) with
  search.
- Update checker with notification (GitHub build only; the F-Droid
  build has none).
- Crash log shown on next launch with Copy/Share — it never leaves
  the device unless you share it.

## Privacy / প্রাইভেসি

আপনার প্রোফাইল, পাসওয়ার্ড ও ছবি শুধু আপনার ডিভাইসেই থাকে;
ডেভেলপারের কাছে কিছু পাঠানো হয় না। ফ্রেশ ইনস্টলে কোনো প্রোফাইল
থাকে না — প্রথম ফর্ম ফিলাপেই তৈরি হয়।

Your profile, passwords and photos stay only on your device; nothing
is sent to the developer and a fresh install contains no personal
data. The app itself contacts only your chosen search engine, the
home-page ayat/hadis sources (at most every 6 hours), and — in the
GitHub build only — `api.github.com` for the update check. Full
details, the permission table and honest limits (on-device storage is
sandbox-protected but not additionally encrypted; the profile backup
is a plain file) are in **[PRIVACY.md](PRIVACY.md)**.

## Build / বিল্ড

Requirements: JDK 17, Android SDK (platform 35). Gradle wrapper
included (Gradle 8.7, AGP 8.5.2). No API keys or extra setup.

```bash
./gradlew assembleFullRelease    # GitHub flavor (update checker included)
./gradlew assembleFdroidRelease  # F-Droid flavor (no self-updater)
# APKs: app/build/outputs/apk/<flavor>/release/
```

Or open the project in Android Studio / Android IDE and run it.
Version is declared in `app/build.gradle` (`versionCode` /
`versionName`). Locally built release APKs are unsigned; the signed
APK is on the Releases page. Project layout and contribution rules:
[CONTRIBUTING.md](CONTRIBUTING.md).

## F-Droid

Fastlane metadata is in `fastlane/metadata/android/` (`en-US` and
`bn`), and a draft fdroiddata file is in
`metadata/com.softstudio.softbrowser.yml`. The `fdroid` flavor
compiles out the self-updater and removes the install/notification
permissions, since F-Droid delivers updates itself. Submission steps
and status: [docs/FDROID.md](docs/FDROID.md).

## Changelog

See [CHANGELOG.md](CHANGELOG.md). Release notes for each version are
also on the
[Releases](https://github.com/softstudiobd/SoftBrowser/releases) page.

## Licence / লাইসেন্স

এটি **Razibul Islam-এর নিজের অ্যাপ**, **GNU General Public License
v3.0 or later (GPL-3.0-or-later)** লাইসেন্সে প্রকাশিত:

- কেউ কপি/ব্যবহার/পরিবর্তন করলে **copyright ও ক্রেডিট নোটিস**
  (Razibul Islam) অবশ্যই রাখতে হবে।
- **সোর্স কোড পাবলিক থাকতে হবে** — পরিবর্তিত সংস্করণ বিতরণ করলে তার
  সোর্সও একই GPL-3.0-or-later লাইসেন্সে প্রকাশ করতে হবে (copyleft)।
- বাণিজ্যিক ব্যবহার GPL-এ অনুমোদিত; তবে ক্রেডিট ও সোর্স-প্রকাশের শর্ত
  সব ক্ষেত্রেই প্রযোজ্য।

This is Razibul Islam's own app under the **GNU General Public License
v3.0 or later (GPL-3.0-or-later)**: copyright/credit notices must stay,
the source must stay public, and derivatives must use the same licence
(copyleft). Commercial use is allowed under the GPL, subject to those
conditions. Full text: [LICENSE](LICENSE). The app icon and artwork in
this repository are covered by the same licence.

SPDX: `SPDX-License-Identifier: GPL-3.0-or-later`
Copyright (c) 2026 Razibul Islam
