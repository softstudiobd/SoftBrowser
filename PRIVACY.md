# Privacy — Soft Browser

Soft Browser is built so that your data stays yours.

## Data that never leaves your device

- **Autofill profile** (name, parents' names, address, NID, phone,
  email, education, photo, signature, …) — stored in the app's private
  storage on your phone. It is only filled into a web form when you
  use that form, exactly as if you typed it yourself.
- **Saved site usernames/passwords** — stored on the device, per site.
- **Bookmarks, history, downloads list, settings** — on the device.
- **Profile backup files** — created only when you export one. A backup
  contains your profile, so treat it like a personal document and do
  not share it.

The developer receives **nothing**: no analytics, no crash reporting
service, no advertising ID, no tracking SDKs, no Google services.
Crash logs stay on the device and are shown to you; you choose whether
to copy/share them.

## Network requests the app itself makes

Apart from the websites you visit, the app contacts only:

1. **Your chosen search engine** (Google, DuckDuckGo or Bing) when you
   search from the address bar or home page.
2. **Home-page card content** — a Quran ayat from
   `api.alquran.cloud` and a hadis from the `fawazahmed0/hadith-api`
   dataset on `cdn.jsdelivr.net`, refreshed at most every 6 hours
   (or when you tap “নতুন”). No personal data is sent; if the network
   fails, an offline collection is used instead.
3. **Update check (GitHub flavor only)** — `api.github.com` is asked
   for the latest Soft Browser release, at the interval you choose in
   Settings (can be turned off). The **F-Droid flavor contains no
   update checker at all**; F-Droid delivers its updates.
4. **Translate** — only when you tap Translate, the page address is
   opened in Google Translate.

Websites you visit can see your IP address and whatever the page
itself collects, as in any browser. Shields (ad/tracker blocking),
HTTPS upgrade and incognito tabs help, but no browser can make a
website blind.

## Permissions

| Permission | Why |
| ---------- | --- |
| Internet, network state | Browsing; knowing when you are online |
| Location | Only when a website asks and you allow it |
| Camera, microphone | Only when a website asks (e.g. video calls, photo upload) and you allow it |
| Notifications | Update-available notification (GitHub flavor only) |
| Install packages | Installing a Soft Browser update you downloaded (GitHub flavor only; removed in the F-Droid flavor) |

Location, camera and microphone are requested at runtime and, by
default, you are asked per website before anything is granted
(Settings → Site permissions can change this to always allow/block).

## Honest limits

- Profile data and saved passwords are stored in the app's private
  storage, protected by Android's app sandbox, but they are **not
  additionally encrypted**. Anyone with full access to your unlocked
  phone (or a rooted device) could read them. The exported profile
  backup is a plain JSON file — keep it private.
- Autofill works by filling forms on sites you visit, so a site can
  read the values filled into its own form — that is the point of
  autofill. Saved logins are only ever given to the exact site they
  belong to, and the profile is never exposed in incognito tabs.
- Incognito tabs do not save history or tabs and do not use the
  profile, but they share the browser's cookie store with normal tabs.
