// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (c) 2026 Razibul Islam
package com.softstudio.softbrowser;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.net.http.SslError;
import android.os.*;
import android.provider.MediaStore;
import android.database.Cursor;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private ProfileStore store;
    private SharedPreferences prefs;
    private LinearLayout root, toolbar;
    private FrameLayout webHolder;
    private EditText addressBar;
    private TextView tabBtn;
    private ProgressBar progress;
    private final List<WebView> tabs = new ArrayList<>();
    private int currentTab = 0;
    private boolean dark = true, desktop = false, jsOn = true, imagesOn = true;
    private boolean adBlock = true, webDark = false, restoreTabs = true;
    private boolean cookiesOn = true, popupBlock = true, orientLock = false;
    private boolean keepScreenOn = false, exitConfirm = true;
    private boolean httpsUpgrade = true, trackerBlock = true, autoplay = true;
    private boolean safeBrowsing = true, downloadAsk = false, fingerprintShield = false;
    private boolean toolbarBottom = false, startupHomepage = false;
    private boolean autoResizeImg = true;
    // v2.0 advanced adblock + advanced browser
    private boolean cosmeticBlock = true, cookieBannerHide = false, strictMode = false;
    private boolean dataSaver = false, prefetchOn = true, clearOnExit = false;
    private boolean webrtcBlock = false, downloadRename = false;
    private int fingerprintLevel = 0; // 0 off, 1 basic, 2 strict
    private String cacheModePref = "default", referrerPolicy = "default";
    private String mixedContentMode = "compat", certMode = "ask";
    private final java.util.Set<String> shieldsOff = new java.util.HashSet<>();
    private final List<String> customRules = new ArrayList<>();
    private final java.util.Set<String> filterHosts = new java.util.HashSet<>();
    private String filterListUrl = "";
    private long blockedTotal = 0, blockedAds = 0, blockedTrackers = 0;
    private final java.util.Map<String, long[]> blockedPerSite = new java.util.HashMap<>();
    private final java.util.Map<WebView, String> tabGroups =
        Collections.synchronizedMap(new WeakHashMap<>());
    private String themeMode = "system", cookieMode = "allow", locationMode = "ask";
    private String cameraMicMode = "ask", notifMode = "ask", translateLang = "bn";
    private String appLang = "bn"; // full app UI language: bn | en
    private PermissionRequest pendingPerm;
    private String pendingDlUrl = "", pendingDlName = "", pendingDlMime = "";
    private static final String[] TRACKER_HOSTS = {"google-analytics.com","googletagmanager.com",
        "connect.facebook.net","analytics.twitter.com","hotjar.com","mixpanel.com","segment.io",
        "amplitude.com","fullstory.com","clarity.ms","mc.yandex.ru","bat.bing.com","ads.linkedin.com",
        "analytics.google.com","ssl.google-analytics.com","stats.g.doubleclick.net","sb.scorecardresearch.com",
        "b.scorecardresearch.com","pixel.facebook.com","graph.facebook.com","connect.facebook.com",
        "static.ads-twitter.com","analytics.yahoo.com","comscore.com","chartbeat.com","parsely.com",
        "newrelic.com","nr-data.net","sentry.io","bugsnag.com","loggly.com","mouseflow.com",
        "crazyegg.com","inspectlet.com","luckyorange.com","smartlook.com","contentsquare.net",
        "quantummetric.com","decibelinsight.net","sessioncam.com","clicktale.net","optimizely.com",
        "abtasty.com","vwo.com","kissmetrics.com","heap.io","heapanalytics.com","pendo.io",
        "fullstory.com","logrocket.io","smartrecording","yandex.ru/metrika","mc.yandex.com",
        "matomo.cloud","piwik.pro","plausible.io","fathom","simpleanalytics","umami.is",
        "branch.io","app.link","adjust.com","appsflyer.com","kochava.com","singular.net",
        "onesignal.com","pushwoosh.com","braze.com","iterable.com","customer.io","klaviyo.com",
        "mailchimp.com","hubspot.com","marketo.net","pardot.com","eloqua.com","salesforce.com/sfdc",
        "drift.com","intercom.io","crisp.chat","tawk.to","livechatinc.com","zendesk.com/embeddable"};
    private String lastClosedUrl = "";
    private View customView; private WebChromeClient.CustomViewCallback customCb;
    private TextView reloadBtn; private boolean loading = false;
    private String searchEngine = "google", homepage = "", uaMode = "mobile", customUa = "";
    private final Set<WebView> incognitoTabs = Collections.newSetFromMap(new WeakHashMap<>());
    private static final String[] AD_HOSTS = {"doubleclick.net","googlesyndication.com","googleadservices.com",
        "adservice.google.","pagead2.googlesyndication.com","connect.facebook.net","ads.yahoo.com",
        "amazon-adsystem.com","adnxs.com","taboola.com","outbrain.com","scorecardresearch.com",
        "quantserve.com","adsrvr.org","criteo.com","pubmatic.com","rubiconproject.com","moatads.com",
        "ad.doubleclick.net","googleads.g.doubleclick.net","tpc.googlesyndication.com",
        "adnxs-simple.com","ib.adnxs.com","secure.adnxs.com","ads.amazon.com","aax.amazon-adsystem.com",
        "c.amazon-adsystem.com","z-na.amazon-adsystem.com","adsrvr.org","match.adsrvr.org",
        "ads.pubmatic.com","image6.pubmatic.com","prebid.org","adsystem","adform.net","adform.com",
        "smartadserver.com","casalemedia.com","indexww.com","openx.net","openx.com","sovrn.com",
        "lijit.com","bidswitch.net","contextweb.com","pulsepoint.com","sharethrough.com",
        "triplelift.com","yieldmo.com","33across.com","teads.tv","teads.com","spotxchange.com",
        "spotx.tv","springserve.com","freewheel.com","innovid.com","sizmek.com","flashtalking.com",
        "mediamath.com","turn.com","dataxu.com","rocketfuel.com","adroll.com","adroll.net",
        "criteo.net","static.criteo.net","bidder.criteo.com","gumgum.com","kargo.com","nativo.com",
        "revcontent.com","mgid.com","content.ad","zergnet.com","adblade.com","adRecover.com",
        "ezoic.com","ezoic.net","mediavine.com","adthrive.com","sheknows.com","nitropay.com",
        "playwire.com","venatus.com","setupad.com","admixer.net","buysellads.com","carbonads.com",
        "ethicalads.io","infolinks.com","kontera.com","vibrantmedia.com","skimresources.com",
        "viglink.com","sovrn.co","popads.net","popcash.net","propellerads.com","adsterra.com",
        "exoclick.com","juicyads.com","trafficjunky.net","hilltopads.net","clickadu.com",
        "richads.com","pushground.com","evadav.com","galaksion.com","adcash.com","bidvertiser.com",
        "yllix.com","ad-maven.com","admaven.com","monetag.com","onclkds.com","onclickalgo.com",
        "adskeeper.com","adnow.com","leadsdoubler.com","dianomi.com","plista.com","ligatus.com",
        "smartclip.net","spot.im","disqus.com","disquscdn.com","addthis.com","sharethis.com",
        "onesignal.com","subscribers.com","pushengage.com","foxpush.com","izooto.com","gravitec.net"};
    private ValueCallback<Uri[]> fileCallback;
    private String lastFileField = "";
    // Photo/signature upload state: kind + requirement detected from
    // the page text near the field (0 = not detected).
    private String fileKind = "", fileFormat = "jpg", fileDomain = "";
    private int fileW = 0, fileH = 0, fileMaxKB = 0;
    private boolean fileIncognito = false;
    private static final int REQ_FILE = 41, REQ_PHOTO = 42, REQ_SIG = 43, REQ_EXPORT = 44, REQ_IMPORT = 45, REQ_DL_SAVE = 46, REQ_PERM = 47, REQ_VARIANT = 48, REQ_IMG_TOOL = 49;
    // Offline Image Tools state
    private String toolSrcPath = "", toolFormat = "jpg", toolUnit = "KB";
    private int toolW = 300, toolH = 300, toolQuality = 90;
    private double toolMax = 0; // in toolUnit, 0 = no limit
    private String pendingImportJson = "";
    private ProfileStore.Profile editingProfile;
    private EditText photoPathView, sigPathView;
    private String pendingPhoto = "", pendingSig = "";
    private String variantAddKind = "photo";
    // GitHub update system (v2.2)
    private static final String DEFAULT_UPDATE_REPO = "softstudiobd/SoftBrowser";
    private long updateDlId = -1;
    private String pendingInstallName = "";
    private BroadcastReceiver updateDlReceiver;

    // Soft, eye-friendly palette: muted tones, no harsh saturation.
    private int bg() { return dark ? 0xFF151A24 : 0xFFF5F6F8; }
    private int barBg() { return dark ? 0xFF1D2431 : 0xFFFCFCFD; }
    private int fg() { return dark ? 0xFFE6EAF1 : 0xFF2B3442; }
    private int muted() { return dark ? 0xFFA3AEC0 : 0xFF6E7787; }
    private int accent() { return dark ? 0xFF93B8E8 : 0xFF5B84C4; }
    private int cardBg() { return dark ? 0xFF1D2431 : 0xFFFFFFFF; }
    private int softLine() { return dark ? 0xFF2C3547 : 0xFFE2E6ED; }
    /** Blend a saturated color toward the background -> soft pastel. */
    private int soft(int color) {
        int base = dark ? 0x1D2431 : 0xFFFFFF;
        double keep = dark ? 0.38 : 0.20;
        int r = (int) (((color >> 16) & 0xFF) * keep + ((base >> 16) & 0xFF) * (1 - keep));
        int g = (int) (((color >> 8) & 0xFF) * keep + ((base >> 8) & 0xFF) * (1 - keep));
        int b = (int) ((color & 0xFF) * keep + (base & 0xFF) * (1 - keep));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
    /** Readable soft version of a color for glyphs/text on pastel. */
    private int softInk(int color) {
        if (dark) { // lighten toward soft white
            int r = (int) (((color >> 16) & 0xFF) * 0.55 + 0xE6 * 0.45);
            int g = (int) (((color >> 8) & 0xFF) * 0.55 + 0xEA * 0.45);
            int b = (int) ((color & 0xFF) * 0.55 + 0xF1 * 0.45);
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        return color;
    }
    /** Any text long-press selectable/copyable. */
    private TextView selectable(TextView t) {
        t.setTextIsSelectable(true);
        t.setLongClickable(true);
        return t;
    }
    private boolean systemDark() {
        return (getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }
    private boolean resolveDark(String mode) {
        return "dark".equals(mode) || ("system".equals(mode) && systemDark());
    }
    private String themeLabel() {
        if ("light".equals(themeMode)) return L("Light", "হালকা");
        if ("dark".equals(themeMode)) return L("Dark", "গাঢ়");
        return L("System", "সিস্টেম") + " (" + (dark ? L("Dark", "গাঢ়") : L("Light", "হালকা")) + ")";
    }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        CrashLog.install(this);
        // Theme first (before super) so dialogs/widgets inflate with the
        // right Light/Dark theme. Default is System on fresh install /
        // when no theme choice was ever saved.
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        themeMode = prefs.getString("thememode",
            prefs.contains("dark") ? (prefs.getBoolean("dark", false) ? "dark" : "light")
                                   : "system");
        if (!"light".equals(themeMode) && !"dark".equals(themeMode)) themeMode = "system";
        dark = resolveDark(themeMode);
        int themeRes = getResources().getIdentifier(
            dark ? "AppThemeDark" : "AppThemeLight", "style", getPackageName());
        if (themeRes != 0) setTheme(themeRes);
        super.onCreate(b);
        store = new ProfileStore(this);
        httpsUpgrade = prefs.getBoolean("httpsupgrade", true);
        trackerBlock = prefs.getBoolean("trackerblock", true);
        autoplay = prefs.getBoolean("autoplay", true);
        safeBrowsing = prefs.getBoolean("safebrowsing", true);
        downloadAsk = prefs.getBoolean("downloadask", false);
        fingerprintShield = prefs.getBoolean("fingerprint", false);
        toolbarBottom = prefs.getBoolean("toolbarbottom", false);
        startupHomepage = prefs.getBoolean("startuphomepage", false);
        autoResizeImg = prefs.getBoolean("autoresizeimg", true);
        cosmeticBlock = prefs.getBoolean("cosmeticblock", true);
        cookieBannerHide = prefs.getBoolean("cookiebanner", false);
        strictMode = prefs.getBoolean("strictmode", false);
        dataSaver = prefs.getBoolean("datasaver", false);
        prefetchOn = prefs.getBoolean("prefetch", true);
        clearOnExit = false; prefs.edit().putBoolean("clearonexit", false).apply();
        webrtcBlock = prefs.getBoolean("webrtcblock", false);
        downloadRename = prefs.getBoolean("downloadrename", false);
        fingerprintLevel = prefs.getInt("fingerprintlevel", fingerprintShield ? 1 : 0);
        cacheModePref = prefs.getString("cachemode", "default");
        referrerPolicy = prefs.getString("referrerpolicy", "default");
        mixedContentMode = prefs.getString("mixedcontent", "compat");
        certMode = prefs.getString("certmode", "ask");
        filterListUrl = prefs.getString("filterlisturl", "");
        blockedTotal = prefs.getLong("blockedtotal", 0);
        blockedAds = prefs.getLong("blockedads", 0);
        blockedTrackers = prefs.getLong("blockedtrackers", 0);
        try {
            JSONArray so = new JSONArray(prefs.getString("shieldsoff", "[]"));
            for (int i = 0; i < so.length(); i++) shieldsOff.add(so.optString(i));
            JSONArray cr = new JSONArray(prefs.getString("customrules", "[]"));
            for (int i = 0; i < cr.length(); i++) customRules.add(cr.optString(i));
            JSONArray fh = new JSONArray(prefs.getString("filterhosts", "[]"));
            for (int i = 0; i < fh.length(); i++) filterHosts.add(fh.optString(i));
            JSONObject bp = new JSONObject(prefs.getString("blockedpersite", "{}"));
            Iterator<String> bk = bp.keys();
            while (bk.hasNext()) { String k = bk.next(); JSONArray v = bp.optJSONArray(k);
                if (v != null) blockedPerSite.put(k, new long[]{v.optLong(0), v.optLong(1)}); }
        } catch (Exception ignored) {}
        cookieMode = prefs.getString("cookiemode", prefs.getBoolean("cookies", true) ? "allow" : "block");
        cookiesOn = !"block".equals(cookieMode);
        locationMode = prefs.getString("locationmode", "ask");
        cameraMicMode = prefs.getString("cameramicmode", "ask");
        notifMode = prefs.getString("notifmode", "ask");
        translateLang = prefs.getString("translatelang", "bn");
        appLang = prefs.getString("applang", "bn");
        if (!"en".equals(appLang)) appLang = "bn";
        desktop = prefs.getBoolean("desktop", false);
        jsOn = prefs.getBoolean("js", true);
        imagesOn = prefs.getBoolean("images", true);
        adBlock = prefs.getBoolean("adblock", true);
        webDark = prefs.getBoolean("webdark", false);
        restoreTabs = prefs.getBoolean("restore", true);
        searchEngine = prefs.getString("engine", "google");
        homepage = prefs.getString("homepage", "");
        popupBlock = prefs.getBoolean("popupblock", true);
        orientLock = prefs.getBoolean("orientlock", false);
        keepScreenOn = prefs.getBoolean("keepscreen", false);
        exitConfirm = prefs.getBoolean("exitconfirm", true);
        CookieManager.getInstance().setAcceptCookie(cookiesOn);
        applyWindowPrefs();
        uaMode = prefs.getString("uamode", desktop ? "desktop" : "mobile");
        customUa = prefs.getString("customua", "");
        buildUi();
        boolean restored = false;
        boolean themeRestore = prefs.getBoolean("themerestore", false);
        if (themeRestore) prefs.edit().putBoolean("themerestore", false).apply();
        if (startupHomepage && !themeRestore) { openHome(); restored = true; }
        else if (restoreTabs || themeRestore) {
            try {
                JSONArray a = new JSONArray(prefs.getString("tabs", "[]"));
                for (int i = 0; i < a.length(); i++) {
                    String u = a.optString(i);
                    if (!u.isEmpty() && !u.contains("softbrowser.home")) { newTab(u, false); restored = true; }
                }
                if (restored) switchTab(Math.min(prefs.getInt("currenttab", tabs.size() - 1), tabs.size() - 1));
            } catch (Exception ignored) {}
        }
        if (!restored) openHome();
        // No profile selector at launch: default/active profile is used
        // silently. Profiles are managed from the menu (👤 Profile).
        // No manual profile entry required: profile auto-creates
        // from the first website form fill-up.
        Intent i = getIntent();
        if (i != null && Intent.ACTION_VIEW.equals(i.getAction()) && i.getData() != null)
            loadUrl(i.getData().toString());
        if (CrashLog.hasPending(this))
            root.postDelayed(() -> showCrashLog(true), 600);
        if (BuildConfig.SELF_UPDATE) {
            registerUpdateReceiver();
            if (i != null && i.getBooleanExtra("open_update", false))
                root.postDelayed(this::showPendingUpdate, 800);
            else if (prefs.getBoolean("update_auto", true))
                root.postDelayed(() -> checkForUpdates(false), 1800);
            prefs.edit().remove("update_repo").remove("update_interval_h").apply();
            registerNetUpdateCheck();
        }
    }

    private TextView btn(String text, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(16); t.setTextColor(fg());
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        android.util.TypedValue tv = new android.util.TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true);
        t.setBackgroundResource(tv.resourceId);
        t.setOnClickListener(l);
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(40)));
        return t;
    }

    // ---- Modern colored icon chips (Chrome/Brave settings style) ----
    // Every setting/feature gets its own unique glyph on a colored
    // rounded chip; white glyph stays readable in Dark/Light/System.
    private TextView iconChip(String glyph, int color) {
        TextView t = new TextView(this);
        t.setText(glyph); t.setTextSize(16); t.setTextColor(softInk(color));
        t.setGravity(Gravity.CENTER); t.setIncludeFontPadding(false);
        GradientDrawable d = new GradientDrawable();
        d.setColor(soft(color)); d.setCornerRadius(dp(11));
        d.setStroke(dp(1), softLine());
        t.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
        lp.rightMargin = dp(12);
        t.setLayoutParams(lp);
        t.setClickable(false); t.setFocusable(false); t.setLongClickable(false);
        return t;
    }
    private TextView iconChipFor(String title) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        Object[][] m = {
            {"check for updates", "🔄", 0xFF16A34A}, {"auto-check update", "🔔", 0xFF2563EB},
            {"github repo", "🐙", 0xFF111827}, {"check interval", "🕘", 0xFF0891B2},
            {"rename before", "✎", 0xFF0F766E}, {"update filter", "🔄", 0xFF65A30D},
            {"homepage on startup", "🚀", 0xFF0284C7}, {"clear data on exit", "🚪", 0xFF0F766E},
            {"profile", "👤", 0xFF7C3AED}, {"saved login", "🔐", 0xFFB45309},
            {"photo", "🖼", 0xFFDB2777}, {"image tool", "🎛", 0xFF9333EA},
            {"auto-resize", "↔", 0xFFC026D3}, {"export", "⬆", 0xFF059669},
            {"import", "⬇", 0xFF0891B2}, {"rename / edit", "✎", 0xFF7C3AED},
            {"search engine", "🔍", 0xFF2563EB}, {"homepage", "⌂", 0xFF0284C7},
            {"default browser", "🧭", 0xFF4F46E5}, {"ad-block", "🚫", 0xFFDC2626},
            {"tracker", "👁", 0xFFEA580C}, {"https", "🔒", 0xFF059669},
            {"block scripts", "⛔", 0xFFB91C1C}, {"fingerprint", "🫆", 0xFF6D28D9},
            {"clear", "🧹", 0xFF0F766E}, {"cookie banner", "🍪", 0xFF92400E},
            {"cookies", "🍪", 0xFFB45309}, {"safe browsing", "🛡", 0xFF16A34A},
            {"cosmetic", "✂", 0xFFE11D48}, {"pop-up", "🪟", 0xFF9333EA},
            {"pop-ups", "🪟", 0xFF9333EA}, {"strict", "🧱", 0xFF991B1B},
            {"custom block", "📏", 0xFFBE123C}, {"whitelist", "✅", 0xFF15803D},
            {"blocked counter", "🔢", 0xFFC2410C}, {"filter list", "🧾", 0xFFA16207},
            {"update filter", "🔄", 0xFF65A30D}, {"shields", "🛡", 0xFF16A34A},
            {"javascript", "JS", 0xFFCA8A04}, {"images", "🌄", 0xFF0891B2},
            {"autoplay", "▶", 0xFFE11D48}, {"location", "📍", 0xFFDC2626},
            {"camera", "🎥", 0xFF7C3AED}, {"notification", "🔔", 0xFFF59E0B},
            {"desktop", "🖥", 0xFF334155}, {"user-agent", "🕵", 0xFF475569},
            {"data saver", "📉", 0xFF059669}, {"prefetch", "⚡", 0xFFD97706},
            {"cache", "🗄", 0xFF78716C}, {"webrtc", "📡", 0xFF0369A1},
            {"referrer", "↩", 0xFF6D28D9}, {"mixed content", "⚠", 0xFFB45309},
            {"certificate", "📜", 0xFF15803D}, {"per-site", "🌐", 0xFF2563EB},
            {"theme", "🎨", 0xFFDB2777}, {"web dark", "🌙", 0xFF1E3A8A},
            {"dark ui", "🌙", 0xFF1E3A8A}, {"text size", "🔤", 0xFF0F766E},
            {"page zoom", "🔎", 0xFF0284C7}, {"toolbar", "🧰", 0xFF57534E},
            {"keep screen", "☀", 0xFFF59E0B}, {"lock portrait", "📱", 0xFF4F46E5},
            {"restore tabs", "↺", 0xFF0891B2}, {"confirm on exit", "🚪", 0xFFB91C1C},
            {"tab group", "🗂", 0xFF7C3AED}, {"download", "⬇", 0xFF059669},
            {"ask where", "📁", 0xFFD97706}, {"rename before", "✎", 0xFF0F766E},
            {"translate", "🌍", 0xFF0284C7}, {"crash", "🧾", 0xFFDC2626}, {"help", "❓", 0xFF0284C7},
            {"ব্যবহার", "❓", 0xFF0284C7},
            {"soft browser", "ℹ", 0xFF2563EB}, {"bookmark", "⭐", 0xFFF59E0B},
            {"history", "🕘", 0xFF78716C}, {"find", "🔍", 0xFF2563EB},
            {"reader", "📖", 0xFFB45309}, {"share", "↗", 0xFF059669},
            {"copy link", "⧉", 0xFF475569}, {"pdf", "📄", 0xFFDC2626},
            {"screenshot", "📸", 0xFFDB2777}, {"forward", "→", 0xFF334155},
            {"back", "‹", 0xFF334155}, {"reload", "⟳", 0xFF0284C7},
            {"home", "⌂", 0xFF0284C7}, {"autofill", "⚡", 0xFFD97706},
            {"incognito", "🕶", 0xFF111827}, {"new tab", "＋", 0xFF16A34A},
            {"duplicate", "⧉", 0xFF7C3AED}, {"reopen", "↩", 0xFF0891B2},
            {"close tab", "✕", 0xFFDC2626}, {"settings", "⚙", 0xFF475569},
        };
        for (Object[] e : m)
            if (t.contains((String) e[0])) return iconChip((String) e[1], (Integer) e[2]);
        return iconChip("⚙", 0xFF475569);
    }

    private void buildUi() {
        // Minimal Via-like UI: a single compact top bar with the
        // address/search pill; web content fills the rest.
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg());
        // Keep the system status bar (network/WiFi/time/battery) always
        // visible: no fullscreen/immersive mode. On Android 15+
        // (targetSdk 35) edge-to-edge is enforced, so pad the content by
        // the status/navigation bar insets instead of drawing under them.
        if (Build.VERSION.SDK_INT >= 30)
            getWindow().setDecorFitsSystemWindows(true);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setStatusBarColor(barBg());
        getWindow().setNavigationBarColor(bg());
        View decor = getWindow().getDecorView();
        int vis = decor.getSystemUiVisibility();
        vis &= ~View.SYSTEM_UI_FLAG_FULLSCREEN;
        vis &= ~View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        vis &= ~View.SYSTEM_UI_FLAG_IMMERSIVE;
        vis &= ~View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        vis &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        vis &= ~View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!dark) vis |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        else vis &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        decor.setSystemUiVisibility(vis);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(!dark ? light : 0, light);
            }
        }
        root.setFitsSystemWindows(true);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top, bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets sb = insets.getInsets(WindowInsets.Type.statusBars());
                Insets nb = insets.getInsets(WindowInsets.Type.navigationBars());
                top = sb.top; bottom = nb.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            v.setPadding(0, top, 0, bottom);
            return insets;
        });
        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setBackgroundColor(barBg());
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(6), dp(6), dp(2), dp(6));
        toolbar.setElevation(dp(3));

        // Address pill with reload icon inside its right end
        FrameLayout pill = new FrameLayout(this);
        GradientDrawable addrBg = new GradientDrawable();
        addrBg.setColor(dark ? 0xFF151A24 : 0xFFEEF1F5);
        addrBg.setCornerRadius(dp(20));
        addrBg.setStroke(dp(1), softLine());
        pill.setBackground(addrBg);
        addressBar = new EditText(this);
        addressBar.setHint(t("Search or type URL"));
        addressBar.setTextSize(13); addressBar.setSingleLine(true);
        addressBar.setTextColor(fg());
        addressBar.setHintTextColor(muted());
        addressBar.setBackground(null);
        addressBar.setPadding(dp(14), 0, dp(38), 0);
        addressBar.setGravity(Gravity.CENTER_VERTICAL);
        addressBar.setSelectAllOnFocus(true);
        addressBar.setLongClickable(true);
        addressBar.setTextIsSelectable(true);
        addressBar.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        addressBar.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        addressBar.setOnEditorActionListener((v, a, e) -> { go(addressBar.getText().toString()); return true; });
        addressBar.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) {}
            public void afterTextChanged(android.text.Editable e) {
                if (addressBar.hasFocus()) showSuggestions(e.toString());
            }
        });
        pill.addView(addressBar, new FrameLayout.LayoutParams(-1, dp(40)));
        TextView reload = btn("⟳", v -> { if (!tabs.isEmpty()) { if (loading) web().stopLoading(); else web().reload(); } });
        reloadBtn = reload;
        reload.setTextSize(15);
        FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(dp(38), dp(40));
        rp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        pill.addView(reload, rp);
        // Home button right with the address/search bar
        TextView homeBtn = btn("⌂", v -> openHome());
        homeBtn.setTextSize(18); homeBtn.setTextColor(accent());
        homeBtn.setContentDescription(t("Home"));
        toolbar.addView(homeBtn);
        toolbar.addView(pill, new LinearLayout.LayoutParams(0, dp(40), 1));

        TextView fillBtn = btn("⚡", v -> autofill(true));
        fillBtn.setTextColor(dark ? 0xFFE3C27A : 0xFFB98A3E);
        fillBtn.setContentDescription(t("Autofill"));
        toolbar.addView(fillBtn);
        tabBtn = btn("▦", v -> showTabs());
        tabBtn.setTextSize(14); tabBtn.setContentDescription(t("Tabs"));
        toolbar.addView(tabBtn);
        TextView menuBtn = btn("⋮", v -> showMenu());
        menuBtn.setContentDescription(t("Menu"));
        toolbar.addView(menuBtn);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100); progress.setVisibility(View.GONE);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(accent()));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(
            softLine()));
        root.addView(progress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));
        webHolder = new FrameLayout(this);
        webHolder.setBackgroundColor(bg());
        root.addView(webHolder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        if (toolbarBottom) {
            root.removeView(toolbar); root.removeView(progress);
            root.addView(progress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));
            root.addView(toolbar, new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        setContentView(root);
    }

    private WebView web() {
        if (tabs.isEmpty()) {
            WebView w = makeWebView(false);
            tabs.add(w);
            if (webHolder != null) webHolder.addView(w, new FrameLayout.LayoutParams(-1, -1));
            currentTab = 0;
            return w;
        }
        if (currentTab < 0) currentTab = 0;
        if (currentTab >= tabs.size()) currentTab = tabs.size() - 1;
        return tabs.get(currentTab);
    }

    private WebView makeWebView() { return makeWebView(false); }
    private WebView makeWebView(boolean incognito) {
        WebView w = new WebView(this);
        w.setBackgroundColor(bg());
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(jsOn);
        s.setDomStorageEnabled(true);
        s.setLoadsImagesAutomatically(imagesOn);
        s.setBlockNetworkImage(!imagesOn);
        s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
        s.setSupportZoom(true);
        s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(!popupBlock);
        w.setInitialScale(prefs.getInt("pageZoom", 0));
        s.setAllowFileAccess(true); s.setAllowContentAccess(true);
        s.setMediaPlaybackRequiresUserGesture(!autoplay);
        if (Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(safeBrowsing);
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, "allow".equals(cookieMode));
        s.setTextZoom(prefs.getInt("textZoom", 100));
        if (Build.VERSION.SDK_INT >= 29)
            s.setForceDark(webDark ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF);
        s.setCacheMode("no_cache".equals(cacheModePref) ? WebSettings.LOAD_NO_CACHE
            : "cache_else".equals(cacheModePref) ? WebSettings.LOAD_CACHE_ELSE_NETWORK
            : "cache_only".equals(cacheModePref) ? WebSettings.LOAD_CACHE_ONLY
            : WebSettings.LOAD_DEFAULT);
        s.setMixedContentMode("never".equals(mixedContentMode) ? WebSettings.MIXED_CONTENT_NEVER_ALLOW
            : "always".equals(mixedContentMode) ? WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            : WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        if (dataSaver && isMetered()) {
            s.setLoadsImagesAutomatically(false); s.setBlockNetworkImage(true);
        }
        if (incognito) { s.setCacheMode(WebSettings.LOAD_NO_CACHE); s.setDomStorageEnabled(false); }
        applyUa(w);
        w.addJavascriptInterface(new Bridge(w, incognito), "SoftBridge");
        w.setWebViewClient(new Client());
        w.setWebChromeClient(new Chrome());
        w.setDownloadListener((url, ua, cd, mime, len) -> download(url, cd, mime));
        w.setLongClickable(true);
        w.setOnLongClickListener(v -> longPress(w));
        return w;
    }

    private void applyWindowPrefs() {
        if (keepScreenOn) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(orientLock
            ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }
    private void applyUa(WebView w) {
        String ua = WebSettings.getDefaultUserAgent(this);
        if ("desktop".equals(uaMode)) ua = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36";
        else if ("custom".equals(uaMode) && !customUa.isEmpty()) ua = customUa;
        if (fingerprintShield || fingerprintLevel >= 1)
            ua = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36";
        w.getSettings().setUserAgentString(ua);
    }
    private volatile boolean homeCardFetching = false;

    /** Load the home page always from the very top, so the full
     *  date card + title are visible (no retained scroll). */
    private void loadHome(WebView w) {
        try {
            w.scrollTo(0, 0);
            w.loadDataWithBaseURL("https://softbrowser.home/", homeHtml(), "text/html", "UTF-8", null);
            w.post(() -> { try { w.scrollTo(0, 0); } catch (Throwable ignored) {} });
        } catch (Throwable ignored) {}
    }
    /** Replace only the ayat/hadis card in place (keeps scroll). */
    private void updateHomeCardDom() {
        runOnUiThread(() -> {
            try {
                String u = web().getUrl();
                if (u == null || !u.contains("softbrowser.home")) return;
                String html = HomeContent.cardHtml(prefs, dark);
                web().evaluateJavascript("(function(){var c=document.getElementById('qcard');"
                    + "if(c){var d=document.createElement('div');d.innerHTML="
                    + org.json.JSONObject.quote(html)
                    + ";c.parentNode.replaceChild(d.firstChild,c);}})()", null);
            } catch (Throwable ignored) {}
        });
    }
    private void homeCardLoading(boolean on) {
        runOnUiThread(() -> {
            try {
                String u = web().getUrl();
                if (u == null || !u.contains("softbrowser.home")) return;
                web().evaluateJavascript("(function(){var b=document.getElementById('qnew');"
                    + "var s=document.getElementById('qsrc');"
                    + (on ? "if(b){b.disabled=true;b.textContent='⏳ লোড হচ্ছে…';b.style.opacity=.6;}"
                          + "if(s)s.textContent='🌐 নেট থেকে নতুন আনা হচ্ছে…';"
                         : "if(b){b.disabled=false;b.textContent='⟳ নতুন';b.style.opacity=1;}")
                    + "})()", null);
            } catch (Throwable ignored) {}
        });
    }

    /** 'নতুন' click (force) always fetches a fresh ayat/hadis from
     *  the net; the 6-hour auto update does the same when online.
     *  No-repeat history is respected. On net failure: toast +
     *  unseen offline fallback with note. */
    private void fetchHomeCard(boolean force) {
        if (homeCardFetching) { if (force) toast("⏳ লোড হচ্ছে…"); return; }
        if (!force && !HomeContent.needsFetch(prefs)) return;
        long nowMs = System.currentTimeMillis();
        if (!force && nowMs - prefs.getLong("homeFetchTry", 0) < 60000) return;
        prefs.edit().putLong("homeFetchTry", nowMs).apply();
        homeCardFetching = true;
        if (force) homeCardLoading(true);
        new Thread(() -> {
            boolean ok = false;
            try {
                long slot = HomeContent.hourSlot();
                boolean wantHadis;
                if (force) { // alternate type vs what is on screen
                    String cur = "";
                    try { cur = new org.json.JSONObject(prefs.getString("homeCard", "{}")).optString("type"); }
                    catch (Exception ignored) {}
                    wantHadis = !"হাদিস".equals(cur);
                } else wantHadis = slot % 2 != 0;
                org.json.JSONObject o = HomeContent.fetchItem(slot, HomeContent.shownSet(prefs), wantHadis);
                if (o == null && force) // one retry with the other type
                    o = HomeContent.fetchItem(slot, HomeContent.shownSet(prefs), !wantHadis);
                if (o != null) {
                    o.put("slot", slot);
                    HomeContent.markShown(prefs, o.optString("key"));
                    prefs.edit().putString("homeCard", o.toString()).apply();
                    ok = true;
                    updateHomeCardDom();
                    if (force) { String tp = o.optString("type");
                        runOnUiThread(() -> toast("🌐 নেট থেকে নতুন " + tp + " এসেছে")); }
                }
            } catch (Throwable ignored) {}
            if (!ok) {
                // Net failed: unseen offline item so the click still
                // brings something new, clearly noted as offline.
                boolean slotStale = false;
                try {
                    org.json.JSONObject cur = new org.json.JSONObject(prefs.getString("homeCard", "{}"));
                    slotStale = cur.optLong("slot", -1) != HomeContent.hourSlot();
                } catch (Exception ignored) { slotStale = true; }
                if (force || slotStale) {
                    HomeContent.nextFallback(prefs);
                    updateHomeCardDom();
                } else homeCardLoading(false);
                if (force) runOnUiThread(() -> toast("⚠ নেট থেকে আনা যায়নি — অফলাইন সংগ্রহ থেকে নতুন দেওয়া হলো"));
            }
            homeCardFetching = false;
        }).start();
    }
    private void openHome() {
        fetchHomeCard(false);
        if (homepage != null && homepage.startsWith("http")) {
            if (tabs.isEmpty()) newTab(homepage, false); else loadUrl(homepage);
        } else if (tabs.isEmpty()) newTab(homeHtml(), true);
        else loadHome(web());
    }

    private void newTab(String url, boolean isHome) { newTab(url, isHome, false); }
    private void newTab(String url, boolean isHome, boolean incognito) {
        WebView w = makeWebView(incognito);
        if (incognito) incognitoTabs.add(w);
        tabs.add(w);
        webHolder.addView(w, new FrameLayout.LayoutParams(-1, -1));
        switchTab(tabs.size() - 1);
        if (isHome) loadHome(w);
        else w.loadUrl(url);
    }

    private void switchTab(int i) {
        if (tabs.isEmpty()) return;
        currentTab = Math.max(0, Math.min(i, tabs.size() - 1));
        for (int j = 0; j < tabs.size(); j++)
            tabs.get(j).setVisibility(j == i ? View.VISIBLE : View.GONE);
        String u = web().getUrl();
        addressBar.setText(u == null || u.contains("softbrowser.home") ? "" : u);
        if (tabBtn != null) tabBtn.setText(tabs.size() > 1 ? "▦" + tabs.size() : "▦");
    }

    private void loadUrl(String url) { try { if (url != null && !url.isEmpty()) web().loadUrl(url); } catch (Throwable ignored) {} }

    private void go(String q) {
        if (q == null) return;
        q = q.trim().replace("🔒 ", "").replace("⚠ ", ""); if (q.isEmpty()) return;
        if (q.matches("(?i)^https?://.*")) loadUrl(q);
        else if (q.contains(".") && !q.contains(" ")) loadUrl("https://" + q);
        else {
            String base = "bing".equals(searchEngine) ? "https://www.bing.com/search?q="
                : "duck".equals(searchEngine) ? "https://duckduckgo.com/?q="
                : "https://www.google.com/search?q=";
            loadUrl(base + Uri.encode(q));
        }
    }

    private void autofill(boolean force) {
        try {
            ProfileStore.Profile p = store.active();
            int fieldCount = 0;
            for (ProfileStore.Profile q : store.profiles)
                if (q != null) fieldCount = Math.max(fieldCount, q.fields.size());
            if (fieldCount == 0) {
                toast("প্রোফাইলে কোনো তথ্য নেই — আগে restore/তৈরি করুন");
                return;
            }
            WebView w = web();
            String url = w.getUrl();
            if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
                toast("আগে ফর্মের পেজটা খুলুন, তারপর Autofill চাপুন");
                return;
            }
            // Profile goes straight into the call: no bridge
            // round-trip that could return empty.
            JSONObject profJson = new JSONObject();
            ProfileStore.Profile richest = null;
            for (ProfileStore.Profile q : store.profiles)
                if (q != null && (richest == null
                        || q.fields.size() > richest.fields.size())) richest = q;
            if (richest != null)
                for (java.util.Map.Entry<String, List<String>> e
                        : richest.fields.entrySet())
                    profJson.put(e.getKey(), new JSONArray(e.getValue()));
            w.evaluateJavascript(AutofillJs.SCRIPT, null);
            w.postDelayed(() -> { try { w.evaluateJavascript(
                "window.__softAutofill ? window.__softAutofill(" + force + ","
                    + profJson.toString() + ") : -1", v -> {
                    int n = -1;
                    try { n = Integer.parseInt(String.valueOf(v).trim()); }
                    catch (Exception ignored) {}
                    if (n > 0) toast("Autofill ⚡ " + n + "টা ঘর পূরণ হয়েছে");
                    else if (n == 0) toast("এই পেজে মিলে এমন ঘর পাওয়া যায়নি");
                    else toast("Autofill চালু হয়নি — পেজ reload করে আবার চাপুন");
                }); } catch (Throwable ignored) {} }, 250);
        } catch (Throwable ignored) {}
    }


    // ---------- App language (full Bangla / full English) ----------
    private boolean bn() { return !"en".equals(appLang); }
    private String L(String en, String bnText) { return bn() ? bnText : en; }
    private static final java.util.Map<String,String> TR = new java.util.HashMap<>();
    private static final java.util.Map<String,String> TR_EN = new java.util.HashMap<>();
    static {
        String[][] pairs = {
        {"Profile","প্রোফাইল"},{"Profiles","প্রোফাইল"},{"Bookmarks","বুকমার্ক"},{"History","হিস্ট্রি"},
        {"Downloads","ডাউনলোড"},{"Find","খুঁজুন"},{"Reader","রিডার"},{"Translate","অনুবাদ"},
        {"Copy link","লিংক কপি"},{"PDF","পিডিএফ"},{"Screenshot","স্ক্রিনশট"},{"Autofill","অটোফিল"},
        {"Image tools","ছবির টুল"},{"Image tools (resize, offline)","ছবির টুল (রিসাইজ, অফলাইন)"},
        {"Tabs","ট্যাব"},{"New tab","নতুন ট্যাব"},{"New incognito tab","নতুন ইনকগনিটো ট্যাব"},
        {"Duplicate tab","ট্যাবের কপি"},{"Reopen closed tab","বন্ধ ট্যাব আবার খুলুন"},
        {"Close tab","ট্যাব বন্ধ করুন"},{"Browser","ব্রাউজার"},{"Tab groups","ট্যাব গ্রুপ"},
        {"Settings","সেটিংস"},{"Back","পেছনে"},{"Forward","সামনে"},{"Reload","রিলোড"},
        {"Bookmark","বুকমার্ক"},{"Share","শেয়ার"},{"Home","হোম"},{"Menu","মেনু"},
        {"Search or type URL","খুঁজুন বা ওয়েব ঠিকানা লিখুন"},
        {"Autofill & profiles","অটোফিল ও প্রোফাইল"},{"Basics","সাধারণ"},
        {"Shields / Privacy & security","সুরক্ষা / প্রাইভেসি ও নিরাপত্তা"},
        {"Site settings","সাইট সেটিংস"},{"Advanced","অ্যাডভান্সড"},{"Appearance","চেহারা"},
        {"Tabs & startup","ট্যাব ও স্টার্টআপ"},{"Languages & translate","ভাষা ও অনুবাদ"},
        {"About","সম্পর্কে"},{"Done","হয়ে গেছে"},{"Close","বন্ধ করুন"},{"Cancel","বাতিল"},
        {"Save","সেভ করুন"},{"Delete","মুছে ফেলুন"},{"OK","ঠিক আছে"},{"Clear","মুছুন"},
        {"Copy","কপি"},{"App language","অ্যাপের ভাষা"},
        {"Photo & signature","ছবি ও স্বাক্ষর"},{"Saved logins","সেভ করা লগইন"},
        {"Export profile (backup)","প্রোফাইল এক্সপোর্ট (ব্যাকআপ)"},
        {"Import / restore profile","প্রোফাইল ইমপোর্ট / রিস্টোর"},
        {"Auto-resize photo/signature","ছবি/স্বাক্ষর অটো-রিসাইজ"},
        {"Search engine","সার্চ ইঞ্জিন"},{"Homepage","হোমপেজ"},{"Default browser","ডিফল্ট ব্রাউজার"},
        {"Ad-block","বিজ্ঞাপন ব্লক"},{"Tracker blocking","ট্র্যাকার ব্লক"},
        {"Privacy & security","প্রাইভেসি ও নিরাপত্তা"},{"Clear browsing data","ব্রাউজিং তথ্য মুছুন"},
        {"Cookies","কুকি"},{"Allow all","সব অনুমতি দিন"},{"Block third-party","তৃতীয় পক্ষ ব্লক করুন"},
        {"Block all","সব ব্লক করুন"},{"HTTPS upgrade","HTTPS আপগ্রেড"},{"Safe Browsing","নিরাপদ ব্রাউজিং"},
        {"Advanced ad-block","অ্যাডভান্সড বিজ্ঞাপন ব্লক"},{"Cosmetic filtering","কসমেটিক ফিল্টারিং"},
        {"Hide cookie banners","কুকি ব্যানার লুকান"},{"Strict mode","কঠোর মোড"},
        {"Pop-up / popunder blocker","পপ-আপ ব্লকার"},{"Custom block rules","নিজের ব্লক নিয়ম"},
        {"Whitelisted sites","অনুমোদিত সাইট"},{"Filter list URL","ফিল্টার তালিকার লিংক"},
        {"Blocked counter","ব্লকের হিসাব"},{"JavaScript","জাভাস্ক্রিপ্ট"},{"Images","ছবি"},
        {"Autoplay","অটোপ্লে"},{"Location","অবস্থান"},{"Camera & microphone","ক্যামেরা ও মাইক্রোফোন"},
        {"Notifications","নোটিফিকেশন"},{"User-agent","ইউজার-এজেন্ট"},{"Ask","জিজ্ঞেস করুন"},
        {"Allow","অনুমতি দিন"},{"Block","ব্লক করুন"},{"Mobile","মোবাইল"},{"Desktop","ডেস্কটপ"},
        {"Custom…","নিজের মতো…"},{"Custom UA","নিজের ইউজার-এজেন্ট"},{"Custom user-agent","নিজের ইউজার-এজেন্ট"},
        {"Data saver","ডেটা সাশ্রয়"},{"Prefetch links","লিংক আগে লোড"},{"Cache mode","ক্যাশ মোড"},
        {"Default","ডিফল্ট"},{"Cache else network","ক্যাশ, না হলে নেটওয়ার্ক"},{"No cache","ক্যাশ নয়"},
        {"Cache only","শুধু ক্যাশ"},{"Clear data on exit","বের হলে তথ্য মুছুন"},
        {"Fingerprint protection","ফিঙ্গারপ্রিন্ট সুরক্ষা"},{"Off","বন্ধ"},
        {"Basic (generic UA)","সাধারণ (সাধারণ ইউজার-এজেন্ট)"},
        {"Strict (UA + navigator/canvas)","কঠোর (ইউজার-এজেন্ট + ন্যাভিগেটর/ক্যানভাস)"},
        {"WebRTC leak protection","WebRTC লিক সুরক্ষা"},{"Referrer policy","রেফারার নীতি"},
        {"No referrer","রেফারার নয়"},{"Same origin","একই সাইট"},{"Strict origin","কঠোর সাইট"},
        {"Mixed content (http on https)","মিশ্র কনটেন্ট (https-এ http)"},
        {"Mixed content","মিশ্র কনটেন্ট"},{"Compatibility","সামঞ্জস্য"},{"Always allow","সবসময় অনুমতি"},
        {"Never allow","কখনো অনুমতি নয়"},{"Certificate errors","সার্টিফিকেট ত্রুটি"},
        {"Ask me","আমাকে জিজ্ঞেস করুন"},{"Block always","সবসময় ব্লক"},{"Proceed always","সবসময় এগিয়ে যান"},
        {"Theme","থিম"},{"Light","হালকা"},{"Dark","গাঢ়"},{"System","সিস্টেম"},
        {"Web dark mode","ওয়েব ডার্ক মোড"},{"Text size","লেখার আকার"},{"Text zoom","লেখার জুম"},
        {"Default page zoom","ডিফল্ট পেজ জুম"},{"Auto","অটো"},
        {"Toolbar at bottom","নিচে টুলবার"},{"Keep screen on","স্ক্রিন চালু রাখুন"},
        {"Lock portrait","পোর্ট্রেট লক"},{"Restore tabs","ট্যাব ফিরিয়ে আনুন"},
        {"Homepage on startup","শুরুতে হোমপেজ"},{"Confirm on exit","বের হওয়ার আগে জিজ্ঞেস করুন"},
        {"Ask where to save","কোথায় সেভ হবে জিজ্ঞেস করুন"},
        {"Rename before download","ডাউনলোডের আগে নাম বদলান"},
        {"Open Downloads folder","ডাউনলোড ফোল্ডার খুলুন"},
        {"Translate pages to","পেজ অনুবাদ করুন"},{"Translate to","অনুবাদ করুন"},
        {"Developer","ডেভেলপার"},{"App","অ্যাপ"},{"Update settings","আপডেট সেটিংস"},
        {"Check for updates","আপডেট চেক করুন"},{"Auto-check update","অটো আপডেট চেক"},
        {"GitHub repo","GitHub রিপো"},{"Check interval","চেকের ব্যবধান"},
        {"Every 6 hours","প্রতি ৬ ঘণ্টায়"},{"Every 12 hours","প্রতি ১২ ঘণ্টায়"},
        {"Daily","প্রতিদিন"},{"Weekly","প্রতি সপ্তাহে"},{"Crash log","ক্র্যাশ লগ"},
        {"Help","সাহায্য"},{"Help / ব্যবহার বিধি","সাহায্য / ব্যবহার বিধি"},
        {"Block ad hosts","বিজ্ঞাপনের হোস্ট ব্লক করুন"},
        {"Block analytics/tracker hosts","অ্যানালিটিক্স/ট্র্যাকার হোস্ট ব্লক করুন"},
        {"History, cache, cookies, form data — by time range","হিস্ট্রি, ক্যাশ, কুকি, ফর্মের তথ্য — সময় অনুযায়ী"},
        {"Always upgrade http:// to https://","সবসময় http:// থেকে https:// করুন"},
        {"WebView safe-browsing checks","WebView নিরাপদ ব্রাউজিং যাচাই"},
        {"Hide ad boxes/banners left on the page (CSS)","পেজে রয়ে যাওয়া বিজ্ঞাপনের বাক্স/ব্যানার লুকান (CSS)"},
        {"Block windows sites open without your tap","আপনার ট্যাপ ছাড়া সাইট যেসব উইন্ডো খোলে তা ব্লক করুন"},
        {"Allow sites to run JavaScript","সাইটকে জাভাস্ক্রিপ্ট চালাতে দিন"},
        {"Load images on pages","পেজে ছবি লোড করুন"},
        {"Allow media to autoplay with sound","শব্দসহ মিডিয়া অটোপ্লে হতে দিন"},
        {"Force dark on web pages","ওয়েব পেজে জোর করে ডার্ক করুন"},
        {"Address bar at the bottom (Chrome/Brave style)","ঠিকানার বার নিচে (Chrome/Brave ধরনের)"},
        {"Don't let the screen sleep","স্ক্রিন ঘুমাতে দেবেন না"},
        {"Keep portrait orientation","পোর্ট্রেট অবস্থায় রাখুন"},
        {"Reopen tabs on restart","আবার চালু হলে ট্যাব খুলুন"},
        {"Open homepage instead of restored tabs","ফিরিয়ে আনা ট্যাবের বদলে হোমপেজ খুলুন"},
        {"Ask before closing","বন্ধ করার আগে জিজ্ঞেস করুন"},
        {"Choose the file location for each download","প্রতিটি ডাউনলোডের ফাইলের জায়গা বেছে নিন"},
        {"Make Soft Browser the default browser app","Soft Browser-কে ডিফল্ট ব্রাউজার করুন"},
        {"Username/password per site (this device only)","সাইট অনুযায়ী ইউজারনেম/পাসওয়ার্ড (শুধু এই ডিভাইসে)"},
        {"Save profiles to a file on device","ডিভাইসের ফাইলে প্রোফাইল সেভ করুন"},
        {"Restore profiles from a backup file","ব্যাকআপ ফাইল থেকে প্রোফাইল ফিরিয়ে আনুন"},
        {"Soft Browser home","Soft Browser হোম"},
        {"Long-press a profile to see its history","হিস্ট্রি দেখতে প্রোফাইলে চেপে ধরে রাখুন"},
        {"＋ New profile","＋ নতুন প্রোফাইল"},{"New Profile","নতুন প্রোফাইল"},
        {"Edit Profile","প্রোফাইল এডিট"},{"Profile Name","প্রোফাইলের নাম"},
        {"Photo file","ছবির ফাইল"},{"Signature file","স্বাক্ষরের ফাইল"},
        {"Choose image","ছবি বেছে নিন"},{"Gallery not found","গ্যালারি পাওয়া যায়নি"},
        {"Copied ✓","কপি হয়েছে ✓"},{"Cleared ✓","মোছা হয়েছে ✓"},
        {"Profile saved ✓","প্রোফাইল সেভ হয়েছে ✓"},{"Profile deleted","প্রোফাইল মোছা হয়েছে"},
        {"Login deleted","লগইন মোছা হয়েছে"},{"No saved logins yet","এখনো সেভ করা লগইন নেই"},
        {"Saved logins (this device only)","সেভ করা লগইন (শুধু এই ডিভাইসে)"},
        {"No closed tab","বন্ধ ট্যাব নেই"},{"Last tab","শেষ ট্যাব"},
        {"No page to translate","অনুবাদের পেজ নেই"},{"Reader failed","রিডার ব্যর্থ হয়েছে"},
        {"PDF failed","পিডিএফ ব্যর্থ হয়েছে"},{"Share failed","শেয়ার ব্যর্থ হয়েছে"},
        {"Find in page","পেজে খুঁজুন"},{"Find text","লেখা খুঁজুন"},{"Next","পরেরটি"},
        {"Clear data?","তথ্য মুছবেন?"},{"Time range","সময়ের সীমা"},
        {"Last hour","গত এক ঘণ্টা"},{"Last 24 hours","গত ২৪ ঘণ্টা"},
        {"Last 7 days","গত ৭ দিন"},{"All time","সব সময়"},
        {"Browsing history","ব্রাউজিং হিস্ট্রি"},{"Cached images & files","ক্যাশ করা ছবি ও ফাইল"},
        {"Cookies & site data","কুকি ও সাইটের তথ্য"},{"Form data","ফর্মের তথ্য"},
        {"Export not available","এক্সপোর্ট পাওয়া যাচ্ছে না"},
        {"Import not available","ইমপোর্ট পাওয়া যাচ্ছে না"},
        {"Invalid profile file","প্রোফাইল ফাইল ঠিক নয়"},{"Import failed","ইমপোর্ট ব্যর্থ হয়েছে"},
        {"Folder open failed","ফোল্ডার খোলা যায়নি"},
        {"Save & update","সেভ ও আপডেট"},{"Reset counter","হিসাব রিসেট করুন"},
        {"Width","প্রস্থ"},{"Height","উচ্চতা"},
        {"Autofill now","এখনই অটোফিল করুন"},{"Profile history","প্রোফাইলের হিস্ট্রি"},
        {"Backup / restore","ব্যাকআপ / রিস্টোর"},
        {"Whole app in this language","পুরো অ্যাপ এই ভাষায়"},
        };
        for (String[] pr : pairs) { TR.put(pr[0], pr[1]); TR_EN.put(pr[1], pr[0]); }
        // mixed originals -> pure Bangla / pure English
        String[][] mixed = {
        {"Help / ব্যবহার বিধি","সাহায্য / ব্যবহার বিধি","Help / User guide"},
        {"Auto (form fill করলেই তৈরি হবে)","অটো (ফর্ম পূরণ করলেই তৈরি হবে)","Auto (created when you fill a form)"},
        {"Auto profile (form fill করলেই তৈরি হবে)","অটো প্রোফাইল (ফর্ম পূরণ করলেই তৈরি হবে)","Auto profile (created when you fill a form)"},
        {"প্রোফাইল তৈরি হলে এখানে ছবি/স্বাক্ষর বসবে","প্রোফাইল তৈরি হলে এখানে ছবি/স্বাক্ষর বসবে","Photo/signature will appear here once a profile exists"},
        {"ON = exact না থাকলে অটো রিসাইজ করে সেভ হবে (default) • OFF = exact সাইজের ফাইলই লাগবে",
         "চালু = হুবহু সাইজ না থাকলে অটো রিসাইজ করে সেভ হবে (ডিফল্ট) • বন্ধ = হুবহু সাইজের ফাইলই লাগবে",
         "ON = auto-resize and save if exact size is missing (default) • OFF = exact-size file required"},
        {"Annoyance filter: cookie/consent banner লুকাও","বিরক্তি ফিল্টার: কুকি/সম্মতি ব্যানার লুকান","Annoyance filter: hide cookie/consent banners"},
        {"Block third-party scripts/iframes (কিছু সাইট ভাঙতে পারে)","তৃতীয় পক্ষের স্ক্রিপ্ট/আইফ্রেম ব্লক করুন (কিছু সাইট ভাঙতে পারে)","Block third-party scripts/iframes (some sites may break)"},
        {"Hosts-format list (যেমন StevenBlack hosts)","হোস্ট ফরম্যাটের তালিকা (যেমন StevenBlack hosts)","Hosts-format list (e.g. StevenBlack hosts)"},
        {"Mobile data-তে images বন্ধ (WiFi-তে চলবে)","মোবাইল ডেটায় ছবি বন্ধ (WiFi-তে চলবে)","Images off on mobile data (on with WiFi)"},
        {"Page-এর same-site link আগেই load করে রাখো","পেজের একই সাইটের লিংক আগেই লোড করে রাখুন","Preload same-site links on the page"},
        {"App বন্ধ করলে cache/cookies/history মুছে যাবে","অ্যাপ বন্ধ করলে ক্যাশ/কুকি/হিস্ট্রি মুছে যাবে","Cache/cookies/history are cleared when the app closes"},
        {"RTCPeerConnection বন্ধ — IP leak কমবে (video call সাইট ভাঙতে পারে)","RTCPeerConnection বন্ধ — আইপি লিক কমবে (ভিডিও কল সাইট ভাঙতে পারে)","RTCPeerConnection off — less IP leak (video-call sites may break)"},
        {"Download শুরুর আগে নাম বদলাও","ডাউনলোড শুরুর আগে নাম বদলান","Rename before the download starts"},
        {"Device-এর Downloads folder খোলো","ডিভাইসের ডাউনলোড ফোল্ডার খুলুন","Open the device Downloads folder"},
        {"Last crash log dekho / copy / share","শেষ ক্র্যাশ লগ দেখুন / কপি / শেয়ার","View / copy / share the last crash log"},
        {"সব ফিচার ও সেটিংসের গাইড (বাংলা / English)","সব ফিচার ও সেটিংসের গাইড (বাংলা / ইংরেজি)","Guide to all features and settings (Bangla / English)"},
        {"আগে ফর্ম ফিলাপে প্রোফাইল তৈরি হবে, বা Profiles থেকে বানাও","আগে ফর্ম পূরণে প্রোফাইল তৈরি হবে, বা প্রোফাইল থেকে বানান","A profile is created on first form fill, or make one from Profiles"},
        {"আগে প্রোফাইল তৈরি হবে","আগে প্রোফাইল তৈরি হবে","A profile must exist first"},
        {"কোনো ছবি/স্বাক্ষর সেভ নেই","কোনো ছবি/স্বাক্ষর সেভ নেই","No photo/signature saved"},
        {"＋ Photo যোগ করো (exact সাইজের ফাইল)","＋ ছবি যোগ করুন (হুবহু সাইজের ফাইল)","＋ Add photo (exact-size file)"},
        {"＋ Signature যোগ করো (exact সাইজের ফাইল)","＋ স্বাক্ষর যোগ করুন (হুবহু সাইজের ফাইল)","＋ Add signature (exact-size file)"},
        {"এই সাইজের ফাইলটা profile থেকে মুছে ফেলবে?","এই সাইজের ফাইলটা প্রোফাইল থেকে মুছে ফেলবেন?","Delete this size file from the profile?"},
        {"প্রতিটা ঘরে একাধিক মান দিতে পারো — প্রতি লাইনে একটা করে। Autofill-এর সময় বেছে নিতে পারবে।",
         "প্রতিটি ঘরে একাধিক মান দিতে পারবেন — প্রতি লাইনে একটি করে। অটোফিলের সময় বেছে নিতে পারবেন।",
         "Each field can hold multiple values — one per line. You can choose during autofill."},
        {"🖼 ছবি সিলেক্ট করো (Photo)","🖼 ছবি বেছে নিন","🖼 Choose photo"},
        {"✍ স্বাক্ষর সিলেক্ট করো (Signature)","✍ স্বাক্ষর বেছে নিন","✍ Choose signature"},
        {"🖼✍ Exact সাইজের ছবি/স্বাক্ষর (300×300, 600×600...)","🖼✍ হুবহু সাইজের ছবি/স্বাক্ষর (৩০০×৩০০, ৬০০×৬০০...)","🖼✍ Exact-size photo/signature (300×300, 600×600...)"},
        {"Edit কোনটা?","কোনটা এডিট করবেন?","Which one to edit?"},
        {"👤 কোন প্রোফাইল দিয়ে ঢুকবে?","👤 কোন প্রোফাইল দিয়ে ঢুকবেন?","👤 Which profile will you use?"},
        {"🕘 History (কী কী বদলেছে)","🕘 হিস্ট্রি (কী কী বদলেছে)","🕘 History (what changed)"},
        {"✏ Rename profile","✏ প্রোফাইলের নাম বদলান","✏ Rename profile"},
        {"📝 Edit fields & values (add/remove)","📝 তথ্য এডিট করুন (যোগ/বাদ)","📝 Edit fields & values (add/remove)"},
        {"🖼✍ Photo & signature variants","🖼✍ ছবি ও স্বাক্ষরের সাইজ","🖼✍ Photo & signature variants"},
        {"🔐 Saved logins","🔐 সেভ করা লগইন","🔐 Saved logins"},
        {"🗑 Delete profile","🗑 প্রোফাইল মুছে ফেলুন","🗑 Delete profile"},
        {"🗑 Delete profile?","🗑 প্রোফাইল মুছে ফেলবেন?","🗑 Delete profile?"},
        {"🗑 Delete","🗑 মুছে ফেলুন","🗑 Delete"},
        {"👤 Profile","👤 প্রোফাইল","👤 Profile"},
        {"👤 Profiles","👤 প্রোফাইল","👤 Profiles"},
        {"⚙ Settings","⚙ সেটিংস","⚙ Settings"},
        {"‹ Settings","‹ সেটিংস","‹ Settings"},
        {"🖼 Image tools","🖼 ছবির টুল","🖼 Image tools"},
        {"🗂 Tabs","🗂 ট্যাব","🗂 Tabs"},{"⚙ Browser","⚙ ব্রাউজার","⚙ Browser"},
        {"❓ Help / ব্যবহার বিধি","❓ সাহায্য / ব্যবহার বিধি","❓ Help / User guide"},
        {"📁 Open Downloads folder","📁 ডাউনলোড ফোল্ডার খুলুন","📁 Open Downloads folder"},
        {"🧾 Crash log","🧾 ক্র্যাশ লগ","🧾 Crash log"},
        {"👨‍💻 Developer","👨‍💻 ডেভেলপার","👨‍💻 Developer"},
        {"📱 App","📱 অ্যাপ","📱 App"},{"🐙 GitHub","🐙 GitHub","🐙 GitHub"},
        {"⚠ App crashed last time — crash log","⚠ গতবার অ্যাপ ক্র্যাশ করেছিল — ক্র্যাশ লগ","⚠ App crashed last time — crash log"},
        {"Crash log copied ✓","ক্র্যাশ লগ কপি হয়েছে ✓","Crash log copied ✓"},
        {"Clear / Close","মুছুন / বন্ধ করুন","Clear / Close"},
        {"Share crash log","ক্র্যাশ লগ শেয়ার করুন","Share crash log"},
        {"Cache, cookies, history মুছে যাবে। Profile থাকবে।","ক্যাশ, কুকি, হিস্ট্রি মুছে যাবে। প্রোফাইল থাকবে।","Cache, cookies and history will be cleared. Profile stays."},
        {"আপডেট চেক হচ্ছে…","আপডেট চেক হচ্ছে…","Checking for updates…"},
        {"আপডেট নেই, সর্বশেষ ভার্সন চলছে","আপডেট নেই, সর্বশেষ ভার্সন চলছে","No update — you are on the latest version"},
        };
        for (String[] m : mixed) { TR.put(m[0], m[1]); TR_EN.put(m[0], m[2]); }
    }
    private String t(String s) {
        if (s == null) return "";
        String v = bn() ? TR.get(s) : TR_EN.get(s);
        if (v != null) return v;
        if (!bn()) { String r = TR_EN.get(s); return r != null ? r : s; }
        // dynamic strings: translate known fragments in Bangla mode
        String out = s;
        String[][] frag = {
            {"Active: ","সক্রিয়: "},{" — switch/rename/edit/delete"," — বদলান/নাম/এডিট/মুছুন"},
            {" rules — add / edit / delete","টি নিয়ম — যোগ / এডিট / মুছুন"},
            {" sites (shields down)","টি সাইট (সুরক্ষা বন্ধ)"},{" hosts","টি হোস্ট"},
            {"মোট ","মোট "},{" (ads "," (বিজ্ঞাপন "},{" • trackers "," • ট্র্যাকার "},
            {"Ad-block on","বিজ্ঞাপন ব্লক চালু"},{"Ad-block off","বিজ্ঞাপন ব্লক বন্ধ"},
            {"Cookies: ","কুকি: "},{"Images on","ছবি চালু"},{"Images off","ছবি বন্ধ"},
            {"Data saver on","ডেটা সাশ্রয় চালু"},{"Data saver off","ডেটা সাশ্রয় বন্ধ"},
            {"Blocked ","ব্লক হয়েছে "},{"Web dark on","ওয়েব ডার্ক চালু"},{"Web dark off","ওয়েব ডার্ক বন্ধ"},
            {"Restore tabs on","ট্যাব ফিরিয়ে আনা চালু"},{"Restore tabs off","ট্যাব ফিরিয়ে আনা বন্ধ"},
            {"Ask where to save","কোথায় সেভ হবে জিজ্ঞেস করুন"},{"Downloads folder","ডাউনলোড ফোল্ডার"},
            {"Translate to: ","অনুবাদ: "},{"Profile imported ✓ (","প্রোফাইল ইমপোর্ট হয়েছে ✓ ("},
            {"Renamed: ","নাম বদলেছে: "},{"Profile: ","প্রোফাইল: "},
            {"Error: ","ত্রুটি: "},{"Deleted","মোছা হয়েছে"},
            {" (file missing)"," (ফাইল নেই)"},{"Saved: ","সেভ করা: "},
            {"Username: ","ইউজারনেম: "},{"Password: ","পাসওয়ার্ড: "},
            {"Tabs (","ট্যাব ("},{"＋ New tab","＋ নতুন ট্যাব"},{"🕶 Incognito","🕶 ইনকগনিটো"},
            {"New tab","নতুন ট্যাব"},{" (Android app permission)"," (অ্যান্ড্রয়েড অ্যাপ অনুমতি)"},
            {"WebView browser","WebView ব্রাউজার"},
        };
        for (String[] f : frag) out = out.replace(f[0], f[1]);
        return out;
    }
    private String[] trArr(String[] a) { String[] o = new String[a.length];
        for (int i = 0; i < a.length; i++) o[i] = t(a[i]); return o; }
    private void toast(String s) { try { Toast.makeText(this, t(s), Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {} }

    private void ensurePerm(String perm) {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(perm)
                != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{perm}, REQ_PERM);
    }
    private void grantPerm(PermissionRequest req) {
        List<String> need = new ArrayList<>();
        for (String r : req.getResources()) {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)
                && checkSelfPermission(android.Manifest.permission.CAMERA)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED)
                need.add(android.Manifest.permission.CAMERA);
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)
                && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED)
                need.add(android.Manifest.permission.RECORD_AUDIO);
        }
        if (need.isEmpty() || Build.VERSION.SDK_INT < 23) { req.grant(req.getResources()); return; }
        pendingPerm = req;
        requestPermissions(need.toArray(new String[0]), REQ_PERM);
    }
    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] grants) {
        super.onRequestPermissionsResult(code, perms, grants);
        if (pendingPerm != null) {
            boolean ok = grants.length > 0;
            for (int g : grants) if (g != android.content.pm.PackageManager.PERMISSION_GRANTED) ok = false;
            if (ok) pendingPerm.grant(pendingPerm.getResources()); else pendingPerm.deny();
            pendingPerm = null;
        }
    }
    private PopupWindow suggestPopup;
    // Address suggestions: at most 3 compact rows (title + site name
    // only, never the full long address). The panel has a drag handle
    // and slides up/down between 3 snap places: under the toolbar,
    // middle, and just above the keyboard. It never covers the
    // keyboard. The chosen place is remembered.
    private int suggestPos = -1; // 0 top, 1 middle, 2 above keyboard
    private int[] suggestSnapYs(int panelH) {
        android.graphics.Rect vis = new android.graphics.Rect();
        root.getWindowVisibleDisplayFrame(vis); // bottom = keyboard top
        int[] loc = new int[2]; toolbar.getLocationOnScreen(loc);
        int top = toolbarBottom ? vis.top + dp(8) : loc[1] + toolbar.getHeight() + dp(4);
        int bottom = Math.max(top, vis.bottom - panelH - dp(8));
        int mid = top + Math.max(0, (bottom - top) / 2);
        return new int[]{top, mid, bottom};
    }
    private void showSuggestions(String q) {
        q = q.trim().replace("🔒 ", "").replace("⚠ ", "").toLowerCase(Locale.ROOT);
        if (q.length() < 2) { if (suggestPopup != null) suggestPopup.dismiss(); return; }
        List<String[]> matches = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String key : new String[]{"bookmarks", "history"}) {
            for (String[] e : getList(key)) {
                if (e == null || e.length < 2 || e[0] == null || e[1] == null) continue;
                String u = e[1].toLowerCase(Locale.ROOT);
                if (u.contains("/sorry/") || u.contains("google_abuse")) continue;
                if (!(e[0].toLowerCase(Locale.ROOT).contains(q) || u.contains(q))) continue;
                if (!seen.add(u)) continue;
                matches.add(e);
                if (matches.size() >= 3) break;
            }
            if (matches.size() >= 3) break;
        }
        if (matches.isEmpty()) { if (suggestPopup != null) suggestPopup.dismiss(); return; }
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable bgd = new android.graphics.drawable.GradientDrawable();
        bgd.setColor(barBg()); bgd.setCornerRadius(dp(14));
        bgd.setStroke(dp(1), softLine());
        lay.setBackground(bgd); lay.setPadding(dp(8), dp(2), dp(8), dp(6));
        lay.setElevation(dp(6));
        // drag handle
        TextView handle = new TextView(this);
        handle.setText("━"); handle.setTextSize(10); handle.setTextColor(muted());
        handle.setGravity(Gravity.CENTER); handle.setPadding(0, dp(2), 0, dp(2));
        lay.addView(handle);
        for (String[] e : matches) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(6), dp(7), dp(6), dp(7));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setClickable(false); texts.setFocusable(false);
            TextView title = rowText(e[0], 13, fg());
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            String host = hostOf(e[1]);
            TextView site = rowText(host.isEmpty() ? e[1] : host, 11, muted());
            site.setSingleLine(true);
            site.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(title); texts.addView(site);
            row.addView(rowText("↗", 13, muted()));
            row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            makeRowTappable(row, () -> {
                if (suggestPopup != null) suggestPopup.dismiss();
                loadUrl(e[1]);
            });
            lay.addView(row);
        }
        if (suggestPopup != null) suggestPopup.dismiss();
        int width = toolbar.getWidth() - dp(16);
        suggestPopup = new PopupWindow(lay, width, ViewGroup.LayoutParams.WRAP_CONTENT, false);
        suggestPopup.setOutsideTouchable(true);
        lay.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        final int panelH = lay.getMeasuredHeight();
        if (suggestPos < 0) suggestPos = prefs.getInt("suggestpos", 0);
        int[] ys = suggestSnapYs(panelH);
        suggestPopup.showAtLocation(root, Gravity.NO_GRAVITY, dp(8), ys[suggestPos]);
        // slide up/down with the handle; release snaps to nearest place
        final float[] downY = new float[1];
        final int[] startY = new int[1];
        handle.setOnTouchListener((v, ev) -> {
            if (suggestPopup == null || !suggestPopup.isShowing()) return false;
            int[] snaps = suggestSnapYs(panelH);
            switch (ev.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downY[0] = ev.getRawY();
                    startY[0] = snaps[suggestPos];
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    int y = startY[0] + (int) (ev.getRawY() - downY[0]);
                    y = Math.max(snaps[0], Math.min(snaps[2], y));
                    suggestPopup.update(dp(8), y, width, ViewGroup.LayoutParams.WRAP_CONTENT);
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    int y = startY[0] + (int) (ev.getRawY() - downY[0]);
                    int best = 0;
                    for (int i = 1; i < 3; i++)
                        if (Math.abs(snaps[i] - y) < Math.abs(snaps[best] - y)) best = i;
                    suggestPos = best;
                    prefs.edit().putInt("suggestpos", best).apply();
                    suggestPopup.update(dp(8), snaps[best], width,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                    return true;
                }
            }
            return false;
        });
    }


    // ---------- v2.0 Advanced adblock / browser helpers ----------
    private boolean isMetered() {
        try {
            android.net.ConnectivityManager cm =
                (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Exception e) { return false; }
    }
    private String baseDomain(String host) {
        if (host == null) return "";
        String h = host.toLowerCase(Locale.ROOT);
        if (h.startsWith("www.")) h = h.substring(4);
        String[] parts = h.split("\\.");
        if (parts.length <= 2) return h;
        String last2 = parts[parts.length - 2] + "." + parts[parts.length - 1];
        if (last2.matches(".*\\.(co|com|org|net|gov|edu|ac)\\.[a-z]{2}"))
            return parts[parts.length - 3] + "." + last2;
        return last2;
    }
    private boolean shieldsDown(String host) {
        return shieldsOff.contains(baseDomain(host)) || shieldsOff.contains(host);
    }
    private void saveShieldsState() {
        try {
            JSONObject bp = new JSONObject();
            for (Map.Entry<String, long[]> e : blockedPerSite.entrySet())
                bp.put(e.getKey(), new JSONArray().put(e.getValue()[0]).put(e.getValue()[1]));
            prefs.edit().putString("shieldsoff", new JSONArray(shieldsOff).toString())
                .putString("customrules", new JSONArray(customRules).toString())
                .putString("filterhosts", new JSONArray(filterHosts).toString())
                .putString("blockedpersite", bp.toString())
                .putLong("blockedtotal", blockedTotal)
                .putLong("blockedads", blockedAds)
                .putLong("blockedtrackers", blockedTrackers).apply();
        } catch (Exception ignored) {}
    }
    private void countBlocked(String pageHost, boolean tracker) {
        blockedTotal++;
        if (tracker) blockedTrackers++; else blockedAds++;
        String key = baseDomain(pageHost);
        if (!key.isEmpty()) {
            long[] v = blockedPerSite.get(key);
            if (v == null) { v = new long[2]; blockedPerSite.put(key, v); }
            v[tracker ? 1 : 0]++;
        }
        if (blockedTotal % 10 == 0) saveShieldsState();
    }
    private boolean hostMatches(String host, String[] list) {
        for (String h : list) if (host.contains(h)) return true;
        return false;
    }
    private boolean customRuleHit(String host, String url) {
        for (String r : customRules) {
            String rule = r.trim().toLowerCase(Locale.ROOT);
            if (rule.isEmpty()) continue;
            if (host.contains(rule) || url.toLowerCase(Locale.ROOT).contains(rule)) return true;
        }
        return false;
    }
    private JSONObject perSite() {
        try { return new JSONObject(prefs.getString("persite", "{}")); }
        catch (Exception e) { return new JSONObject(); }
    }
    private void applyPerSite(WebView w, String url) {
        try {
            String host = baseDomain(hostOf(url));
            if (host.isEmpty()) return;
            JSONObject o = perSite().optJSONObject(host);
            WebSettings st = w.getSettings();
            if (o == null) {
                st.setJavaScriptEnabled(jsOn);
                boolean img = imagesOn && !(dataSaver && isMetered());
                st.setLoadsImagesAutomatically(img); st.setBlockNetworkImage(!img);
                return;
            }
            if (o.has("js")) st.setJavaScriptEnabled(o.optBoolean("js"));
            if (o.has("images")) {
                boolean img = o.optBoolean("images");
                st.setLoadsImagesAutomatically(img); st.setBlockNetworkImage(!img);
            }
            if (o.has("desktop")) {
                String ua = o.optBoolean("desktop")
                    ? "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
                    : WebSettings.getDefaultUserAgent(this);
                st.setUserAgentString(ua);
            }
            if (o.has("dark") && Build.VERSION.SDK_INT >= 29)
                st.setForceDark(o.optBoolean("dark") ? WebSettings.FORCE_DARK_ON
                    : WebSettings.FORCE_DARK_OFF);
        } catch (Exception ignored) {}
    }
    private boolean perSiteDark(String url) {
        try {
            JSONObject o = perSite().optJSONObject(baseDomain(hostOf(url)));
            return o != null && o.has("dark") ? o.optBoolean("dark") : webDark;
        } catch (Exception e) { return webDark; }
    }
    private void injectAdvanced(WebView w, String url) {
        String host = hostOf(url);
        boolean down = shieldsDown(host);
        StringBuilder js = new StringBuilder("(function(){try{");
        if (!down && cosmeticBlock && adBlock) {
            js.append("var c=document.createElement('style');c.id='__softcosmetic';")
              .append("c.textContent='")
              .append("ins.adsbygoogle,.adsbygoogle,[id^=\\\"google_ads\\\"],[id^=\\\"div-gpt-ad\\\"],")
              .append("[class*=\\\"ad-slot\\\"],[class*=\\\"adslot\\\"],[class*=\\\"advert\\\"],")
              .append("[id*=\\\"advert\\\"],[class~=\\\"ad\\\"],[id~=\\\"ad\\\"],[class*=\\\"banner-ad\\\"],")
              .append("[id*=\\\"banner_ad\\\"],[class*=\\\"sponsored\\\"],[data-ad],[data-ads],")
              .append("iframe[src*=\\\"doubleclick\\\"],iframe[src*=\\\"googlesyndication\\\"],")
              .append("iframe[src*=\\\"amazon-adsystem\\\"],a[href*=\\\"taboola\\\"],a[href*=\\\"outbrain\\\"],")
              .append(".taboola,.outbrain,#taboola-below-article-thumbnails,[class*=\\\"mgid\\\"],")
              .append("[id*=\\\"mgid\\\"],[class*=\\\"popunder\\\"],[class*=\\\"sticky-ad\\\"]")
              .append("{display:none!important;visibility:hidden!important;height:0!important}';")
              .append("if(!document.getElementById('__softcosmetic')&&document.head)document.head.appendChild(c);");
        }
        if (!down && cookieBannerHide) {
            js.append("var b=document.createElement('style');b.id='__softcookie';")
              .append("b.textContent='[id*=\\\"cookie\\\" i],[class*=\\\"cookie\\\" i],")
              .append("[id*=\\\"consent\\\" i],[class*=\\\"consent\\\" i],[class*=\\\"gdpr\\\" i],")
              .append("#onetrust-banner-sdk,.cc-window,.cookie-banner,.cookie-notice")
              .append("{display:none!important}';")
              .append("if(!document.getElementById('__softcookie')&&document.head)document.head.appendChild(b);");
        }
        if (webrtcBlock) {
            js.append("try{window.RTCPeerConnection=undefined;window.webkitRTCPeerConnection=undefined;")
              .append("window.RTCDataChannel=undefined;")
              .append("if(navigator.mediaDevices)navigator.mediaDevices.getUserMedia=function(){return Promise.reject(new Error('blocked'));};}catch(e){}");
        }
        if (fingerprintLevel >= 2) {
            js.append("try{Object.defineProperty(navigator,'hardwareConcurrency',{get:function(){return 4;}});")
              .append("Object.defineProperty(navigator,'deviceMemory',{get:function(){return 4;}});")
              .append("Object.defineProperty(navigator,'maxTouchPoints',{get:function(){return 5;}});")
              .append("Object.defineProperty(navigator,'plugins',{get:function(){return [];}});")
              .append("Object.defineProperty(navigator,'languages',{get:function(){return ['en-US','en'];}});")
              .append("var _t=HTMLCanvasElement.prototype.toDataURL;")
              .append("HTMLCanvasElement.prototype.toDataURL=function(){try{var x=this.getContext('2d');")
              .append("if(x){x.fillStyle='rgba(0,0,0,0.01)';x.fillRect(0,0,1,1);}}catch(e){}return _t.apply(this,arguments);};}catch(e){}");
        }
        if (!"default".equals(referrerPolicy)) {
            String pol = "no_referrer".equals(referrerPolicy) ? "no-referrer"
                : "same_origin".equals(referrerPolicy) ? "same-origin" : "strict-origin-when-cross-origin";
            js.append("var m=document.createElement('meta');m.name='referrer';m.content='")
              .append(pol).append("';if(document.head)document.head.appendChild(m);");
        }
        boolean searchHost = host.contains("google.") || host.contains("bing.com")
            || host.contains("duckduckgo.com");
        if (prefetchOn && !searchHost) {
            js.append("try{var seen={},n=0,ls=document.querySelectorAll('a[href]');")
              .append("for(var i=0;i<ls.length&&n<10;i++){var h=ls[i].href;")
              .append("if(h&&(h.indexOf('/search')>=0||h.indexOf('google_abuse')>=0))continue;")
              .append("if(h&&h.indexOf(location.origin)===0&&!seen[h]){seen[h]=1;n++;")
              .append("var l=document.createElement('link');l.rel='prefetch';l.href=h;")
              .append("document.head&&document.head.appendChild(l);}}}catch(e){}");
        } else {
            js.append("document.querySelectorAll('link[rel=prefetch],link[rel=prerender]')")
              .append(".forEach(function(l){l.remove();});");
        }
        js.append("}catch(e){}})()");
        w.evaluateJavascript(js.toString(), null);
    }
    private void updateFilterList() {
        if (filterListUrl.isEmpty()) { toast("আগে filter list URL দাও"); return; }
        toast("Filter list downloading…");
        new Thread(() -> {
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                    new java.net.URL(filterListUrl).openConnection();
                c.setConnectTimeout(15000); c.setReadTimeout(30000);
                c.setRequestProperty("User-Agent", "SoftBrowser/" + currentVersionName());
                BufferedReader br = new BufferedReader(
                    new InputStreamReader(c.getInputStream(), "UTF-8"));
                java.util.Set<String> hosts = new java.util.HashSet<>();
                String line;
                while ((line = br.readLine()) != null && hosts.size() < 30000) {
                    line = line.trim().toLowerCase(Locale.ROOT);
                    if (line.isEmpty() || line.startsWith("#") || line.startsWith("!")
                            || line.startsWith("[")) continue;
                    if (line.startsWith("||")) {
                        line = line.substring(2);
                        int cut = line.length();
                        for (char ch : new char[]{'^', '/', '$', '*', ':'}) {
                            int i = line.indexOf(ch); if (i >= 0 && i < cut) cut = i;
                        }
                        line = line.substring(0, cut);
                    } else {
                        String[] parts = line.split("\\s+");
                        line = parts[parts.length - 1];
                        int hash = line.indexOf('#'); if (hash >= 0) line = line.substring(0, hash);
                    }
                    line = line.trim();
                    if (line.contains(".") && line.matches("[a-z0-9.\\-]+")
                            && !line.equals("localhost")) hosts.add(line);
                }
                br.close();
                runOnUiThread(() -> {
                    if (hosts.isEmpty()) { toast("Filter list empty / parse failed"); return; }
                    filterHosts.clear(); filterHosts.addAll(hosts);
                    saveShieldsState();
                    toast("Filter list updated ✓ " + hosts.size() + " hosts");
                    web().reload();
                });
            } catch (Exception e) {
                runOnUiThread(() -> toast("Filter list update failed"));
            }
        }).start();
    }
    private void showShieldsPanel() { try { showShieldsPanelInner(); } catch (Throwable e) { toast("Error: " + e.getClass().getSimpleName()); } }
    private void showShieldsPanelInner() {
        String host = hostOf(web().getUrl());
        String base = baseDomain(host);
        long[] v = blockedPerSite.get(base);
        long siteAds = v == null ? 0 : v[0], siteTr = v == null ? 0 : v[1];
        boolean down = shieldsDown(host);
        new AlertDialog.Builder(this).setTitle(t("🛡 Shields — ") + (base.isEmpty() ? "this site" : base))
            .setMessage(t("এই সাইটে blocked: ads ") + siteAds + " • trackers " + siteTr
                + "\nসব মিলিয়ে blocked: " + blockedTotal
                + " (ads " + blockedAds + " • trackers " + blockedTrackers + ")"
                + "\nAd-block: " + (adBlock ? "on" : "off")
                + " • Tracker: " + (trackerBlock ? "on" : "off")
                + " • Strict: " + (strictMode ? "on" : "off")
                + "\nShields এই সাইটে: " + (down ? "DOWN (whitelisted)" : "UP"))
            .setPositiveButton(down ? "Shields UP করো" : "Shields down (whitelist)", (d, i) -> {
                if (down) shieldsOff.remove(base); else shieldsOff.add(base);
                saveShieldsState(); web().reload();
                toast(down ? "🛡 Shields up" : "Shields down for " + base);
            })
            .setNeutralButton(t("Per-site settings"), (d, i) -> showPerSiteSettings())
            .setNegativeButton(t("Close"), null).show();
    }
    private void showPerSiteSettings() {
        String base = baseDomain(hostOf(web().getUrl()));
        if (base.isEmpty()) { toast("কোনো সাইট খোলা নেই"); return; }
        JSONObject all = perSite();
        JSONObject o = all.optJSONObject(base);
        if (o == null) o = new JSONObject();
        final JSONObject fo = o;
        String[] labels = {"JavaScript", "Images", "Desktop mode", "Web dark"};
        String[] keys = {"js", "images", "desktop", "dark"};
        boolean[] cur = {fo.optBoolean("js", jsOn), fo.optBoolean("images", imagesOn),
            fo.optBoolean("desktop", desktop), fo.optBoolean("dark", webDark)};
        new AlertDialog.Builder(this).setTitle(t("🌐 Per-site — ") + base)
            .setMultiChoiceItems(labels, cur, (d, i, c) -> cur[i] = c)
            .setPositiveButton(t("Save & reload"), (d, i) -> {
                try {
                    for (int k = 0; k < keys.length; k++) fo.put(keys[k], cur[k]);
                    all.put(base, fo);
                    prefs.edit().putString("persite", all.toString()).apply();
                } catch (Exception ignored) {}
                applyPerSite(web(), web().getUrl()); web().reload();
                toast("Per-site settings saved ✓");
            })
            .setNeutralButton(t("Reset site"), (d, i) -> {
                all.remove(base);
                prefs.edit().putString("persite", all.toString()).apply();
                applyPerSite(web(), web().getUrl()); web().reload();
            })
            .setNegativeButton(t("Cancel"), null).show();
    }
    private void showCustomRules() {
        List<String> names = new ArrayList<>();
        for (String r : customRules) names.add("🚫 " + r);
        names.add("＋ Add rule (domain / keyword)");
        new AlertDialog.Builder(this).setTitle(t("Custom block rules (") + customRules.size() + ")")
            .setItems(names.toArray(new String[0]), (d, i) -> {
                if (i == customRules.size()) {
                    EditText e = new EditText(this);
                    e.setHint(t("যেমন: ads.example.com বা /banner/"));
                    new AlertDialog.Builder(this).setTitle(t("Add block rule")).setView(e)
                        .setPositiveButton(t("Add"), (d2, j) -> {
                            String r = e.getText().toString().trim().toLowerCase(Locale.ROOT);
                            if (!r.isEmpty() && !customRules.contains(r)) {
                                customRules.add(r); saveShieldsState(); web().reload();
                                toast("Rule added ✓");
                            }
                        }).setNegativeButton(t("Cancel"), null).show();
                } else {
                    final String rule = customRules.get(i);
                    EditText e = new EditText(this); e.setText(rule);
                    new AlertDialog.Builder(this).setTitle(t("Edit rule")).setView(e)
                        .setPositiveButton(t("Save"), (d2, j) -> {
                            String r = e.getText().toString().trim().toLowerCase(Locale.ROOT);
                            if (!r.isEmpty()) { customRules.set(i, r); saveShieldsState(); web().reload(); }
                        })
                        .setNeutralButton(t("🗑 Delete"), (d2, j) -> {
                            customRules.remove(i); saveShieldsState(); web().reload();
                            toast("Rule deleted");
                        })
                        .setNegativeButton(t("Cancel"), null).show();
                }
            }).show();
    }
    private void showWhitelist() {
        List<String> names = new ArrayList<>();
        for (String h : shieldsOff) names.add("⚪ " + h + " (shields down)");
        if (names.isEmpty()) { toast("Whitelist empty — Shields panel থেকে সাইট যোগ করো"); return; }
        new AlertDialog.Builder(this).setTitle(t("Whitelisted sites"))
            .setItems(names.toArray(new String[0]), (d, i) -> {
                String h = new ArrayList<>(shieldsOff).get(i);
                shieldsOff.remove(h); saveShieldsState(); web().reload();
                toast("Shields up: " + h);
            }).show();
    }
    private void showTabGroups() {
        java.util.Map<String, Integer> groups = new java.util.LinkedHashMap<>();
        for (int i = 0; i < tabs.size(); i++) {
            String g = tabGroups.get(tabs.get(i));
            if (g != null && !g.isEmpty() && !groups.containsKey(g)) groups.put(g, i);
        }
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, Integer> e : groups.entrySet()) {
            int cnt = 0;
            for (WebView w : tabs) if (e.getKey().equals(tabGroups.get(w))) cnt++;
            names.add("🗂 " + e.getKey() + " (" + cnt + " tabs)");
        }
        names.add("＋ এই ট্যাবকে group-এ দাও");
        new AlertDialog.Builder(this).setTitle(t("Tab groups"))
            .setItems(names.toArray(new String[0]), (d, i) -> {
                if (i < groups.size()) {
                    switchTab(new ArrayList<>(groups.values()).get(i));
                } else {
                    EditText e = new EditText(this);
                    e.setHint(t("Group name"));
                    String curG = tabGroups.get(web());
                    if (curG != null) e.setText(curG);
                    new AlertDialog.Builder(this).setTitle(t("Tab group")).setView(e)
                        .setPositiveButton(t("Save"), (d2, j) -> {
                            String g = e.getText().toString().trim();
                            if (g.isEmpty()) tabGroups.remove(web());
                            else tabGroups.put(web(), g);
                            toast(g.isEmpty() ? "Group removed" : "🗂 Group: " + g);
                        })
                        .setNeutralButton(t("Remove group"), (d2, j) -> tabGroups.remove(web()))
                        .setNegativeButton(t("Cancel"), null).show();
                }
            }).show();
    }

    // ---------- Bridge ----------
    public class Bridge {
        private final WebView owner;
        private final boolean incognito;
        Bridge(WebView owner, boolean incognito) {
            this.owner = owner; this.incognito = incognito;
        }
        // Origin binding: the bridge only serves the page actually
        // loaded in its own WebView. A site (or an ad iframe inside
        // it) cannot ask for another site's saved login, and the
        // profile is never exposed in incognito tabs or on the
        // app's own home/reader pages.
        private String currentHost() {
            try {
                String u = owner == null ? null : owner.getUrl();
                if (u == null) return "";
                String h = Uri.parse(u).getHost();
                return h == null ? "" : h.toLowerCase(Locale.ROOT);
            } catch (Throwable e) { return ""; }
        }
        private boolean isWebPage() {
            try {
                String u = owner == null ? null : owner.getUrl();
                if (u == null || !(u.startsWith("http://") || u.startsWith("https://")))
                    return false;
                String h = currentHost();
                return !h.isEmpty() && !h.equals("softbrowser.home")
                    && !h.equals("softbrowser.reader");
            } catch (Throwable e) { return false; }
        }
        private boolean domainMatches(String domain) {
            return domain != null && isWebPage()
                && domain.trim().equalsIgnoreCase(currentHost());
        }
        private boolean sensitiveKey(String k) {
            return k.contains("password") || k.contains("passwd")
                || k.contains("captcha") || k.contains("otp");
        }
        private String cleanKey(String key) {
            if (key == null) return null;
            String k = key.trim().toLowerCase(Locale.ROOT);
            if (k.isEmpty() || sensitiveKey(k)) return null;
            return k.length() > 60 ? k.substring(0, 60) : k;
        }
        @JavascriptInterface public String getProfileJson() {
            if (incognito || !isWebPage()) return "{}";
            try {
                JSONObject o = new JSONObject();
                ProfileStore.Profile p = store.active();
                if (p == null || p.fields.isEmpty())
                    for (ProfileStore.Profile q : store.profiles)
                        if (q != null && !q.fields.isEmpty()
                                && (p == null || q.fields.size() > p.fields.size()))
                            p = q;
                if (p != null) for (Map.Entry<String, List<String>> e : p.fields.entrySet())
                    o.put(e.getKey(), new JSONArray(e.getValue()));
                return o.toString();
            } catch (Exception e) { return "{}"; }
        }
        @JavascriptInterface public void saveField(String key, String value) {
            updateField(key, "", value);
        }
        private java.util.LinkedHashMap<String, String> parseForm(String json) {
            java.util.LinkedHashMap<String, String> d = new java.util.LinkedHashMap<>();
            try {
                JSONObject o = new JSONObject(json);
                Iterator<String> it = o.keys();
                while (it.hasNext()) {
                    String raw = it.next();
                    String k = cleanKey(raw);
                    String v = o.optString(raw, "").trim();
                    if (k != null && v.length() >= 2) d.put(k, v);
                }
            } catch (Exception ignored) {}
            return d;
        }
        // Fully automatic: detect filled form data, auto-create the
        // profile if none exists (or a new one for a different
        // person), then keep it updated. No manual entry needed.
        private void detectAndSave(java.util.LinkedHashMap<String, String> d,
                                   String changedKey, String oldValue,
                                   boolean announce) {
            if (d.isEmpty()) return;
            ProfileStore.ResolveResult r = store.resolveForData(d);
            store.applyData(r.profile, d, changedKey, oldValue);
            if (r.created) toast("Profile auto-created: " + r.profile.name + " ✓");
            else if (announce) toast("Profile auto-saved ✓");
        }
        // Field filled/changed on a website: detect the whole form
        // (for identity) and auto-create/update the profile.
        @JavascriptInterface public void detectForm(String json, String key,
                                                   String oldValue, String value) {
            if (incognito || !isWebPage()) return;
            runOnUiThread(() -> {
                java.util.LinkedHashMap<String, String> d =
                    json == null ? new java.util.LinkedHashMap<>() : parseForm(json);
                String k = cleanKey(key);
                if (k != null && value != null && value.trim().length() >= 2)
                    d.put(k, value.trim());
                detectAndSave(d, k, oldValue, false);
            });
        }
        // Editing a field auto-edits the profile (auto-created if none).
        @JavascriptInterface public void updateField(String key, String oldValue, String value) {
            detectForm(null, key, oldValue, value);
        }
        // Form submit: whole form auto-saves into the profile.
        @JavascriptInterface public void saveForm(String json) {
            if (incognito || json == null || !isWebPage()) return;
            runOnUiThread(() -> detectAndSave(parseForm(json), null, "", true));
        }
        @JavascriptInterface public void requestChoice(String token, String label, String valuesJson) {
            if (incognito || !isWebPage() || token == null
                    || !token.matches("[A-Za-z0-9_]{1,32}")) return;
            runOnUiThread(() -> {
                try {
                    JSONArray a = new JSONArray(valuesJson);
                    String[] vals = new String[a.length()];
                    for (int i = 0; i < a.length(); i++) vals[i] = a.optString(i);
                    new AlertDialog.Builder(MainActivity.this)
                        .setTitle(t("কোনটা বসবে? / Choose value"))
                        .setItems(vals, (d, which) -> web().evaluateJavascript(
                            "window.__softFill && window.__softFill('" + token + "'," +
                            JSONObject.quote(vals[which]) + ")", null))
                        .setNegativeButton(t("Skip"), null).show();
                } catch (Exception ignored) {}
            });
        }
        @JavascriptInterface public void refreshHomeCard() {
            // Only the app's own home page may trigger a refresh.
            if (!"softbrowser.home".equals(currentHost())) return;
            fetchHomeCard(true);
        }
        @JavascriptInterface public void saveDownload(String b64, String mime) {
            saveBlobDownload(b64, mime);
        }
        @JavascriptInterface public boolean hasProfile() { if (incognito || !isWebPage()) return false; try { return store != null && !store.profiles.isEmpty(); } catch (Throwable e) { return false; } }
        // Per-site credential saving (local only, never incognito).
        @JavascriptInterface public void saveLogin(String domain, String user, String pass) {
            if (incognito || pass == null || pass.isEmpty() || !domainMatches(domain)) return;
            runOnUiThread(() -> { store.saveLogin(domain, user, pass); });
        }
        @JavascriptInterface public String getLoginJson(String domain) {
            if (incognito || !domainMatches(domain)) return "{}";
            try {
                String[] e = store.loginFor(domain);
                if (e == null || e.length < 3) return "{}";
                return new JSONObject().put("username", e[1]).put("password", e[2]).toString();
            } catch (Exception ex) { return "{}"; }
        }
        @JavascriptInterface public void fileField(String label) {
            fileField(label, "{}");
        }
        // JS reports the upload field label + the photo/signature
        // requirement detected from the page text near the field:
        // {kind, w, h, maxKB, format, accept, label}
        @JavascriptInterface public void fileField(String label, String specJson) {
            if (incognito || !isWebPage()) return;
            lastFileField = label == null ? "" : label.toLowerCase(Locale.ROOT);
            fileKind = ""; fileW = 0; fileH = 0; fileMaxKB = 0; fileFormat = "jpg";
            try {
                JSONObject o = new JSONObject(specJson == null ? "{}" : specJson);
                fileKind = o.optString("kind", "");
                fileW = o.optInt("w", 0); fileH = o.optInt("h", 0);
                fileMaxKB = o.optInt("maxKB", 0);
                fileFormat = "png".equals(o.optString("format")) ? "png" : "jpg";
            } catch (Exception ignored) {}
            if (fileKind.isEmpty()) {
                if (lastFileField.contains("signature") || lastFileField.contains("স্বাক্ষর")
                        || lastFileField.contains("sign")) fileKind = "signature";
                else if (lastFileField.contains("photo") || lastFileField.contains("ছবি")
                        || lastFileField.contains("picture") || lastFileField.contains("image"))
                    fileKind = "photo";
            }
        }
    }

    // ---------- WebView clients ----------
    private class Client extends WebViewClient {
        @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r) {
            if (r == null || r.getUrl() == null) return false;
            String u = r.getUrl().toString();
            if (httpsUpgrade && u.startsWith("http://")
                    && !u.contains("://localhost") && !u.contains("://127.0.0.1")) {
                w.loadUrl("https://" + u.substring(7)); return true;
            }
            if (u.startsWith("blob:") || u.startsWith("data:")) {
                downloadBlob(w, u); return true;
            }
            if (u.startsWith("http://") || u.startsWith("https://")) {
                if (r.isForMainFrame() && isDownloadableUrl(u)) {
                    download(u, null, mimeForUrl(u)); return true;
                }
                return false;
            }
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch (Exception e) { toast("No app for link"); }
            return true;
        }
        @Override public WebResourceResponse shouldInterceptRequest(WebView w, WebResourceRequest r) {
          try {
            if (r == null || r.getUrl() == null) return null;
            String host = r.getUrl().getHost();
            if (host == null) return null;
            host = host.toLowerCase(Locale.ROOT);
            String pageHost = hostOf(w.getUrl());
            if (shieldsDown(pageHost) || shieldsDown(host)) return null;
            String url = r.getUrl().toString();
            boolean blocked = false, tracker = false;
            if (adBlock && hostMatches(host, AD_HOSTS)) blocked = true;
            if (!blocked && trackerBlock && hostMatches(host, TRACKER_HOSTS)) {
                blocked = true; tracker = true;
            }
            if (!blocked && adBlock && filterHosts.contains(host)) blocked = true;
            if (!blocked && customRuleHit(host, url)) blocked = true;
            if (!blocked && strictMode && !r.isForMainFrame()
                    && !baseDomain(host).equals(baseDomain(pageHost))) {
                String dest = "";
                try { dest = String.valueOf(r.getRequestHeaders().get("Sec-Fetch-Dest")); }
                catch (Exception ignored) {}
                String u = url.toLowerCase(Locale.ROOT);
                if ("script".equals(dest) || "iframe".equals(dest)
                        || u.contains(".js?") || u.endsWith(".js")) {
                    blocked = true; tracker = true;
                }
            }
            if (blocked) {
                countBlocked(pageHost, tracker);
                return new WebResourceResponse("text/plain", "utf-8",
                    new ByteArrayInputStream(new byte[0]));
            }
            return null;
          } catch (Throwable e) { return null; }
        }
        @Override public void onPageStarted(WebView w, String url, Bitmap favicon) {
            applyPerSite(w, url);
            if (!incognitoTabs.contains(w)) addHistory(null, url);
        }
        @Override public void onPageFinished(WebView w, String url) {
            if (url == null) url = "";
            if (!tabs.isEmpty() && w == web() && addressBar != null && !addressBar.hasFocus())
                addressBar.setText(url.contains("softbrowser.home") ? ""
                    : (url.startsWith("https://") ? "🔒 " : "⚠ ") + url);
            if (url.contains("softbrowser.home")) {
                w.scrollTo(0, 0);
                w.evaluateJavascript("window.scrollTo(0,0)", null);
                if (addressBar != null) addressBar.setHint(t("Search or type URL"));
                fetchHomeCard(false); // 6-hour rollover: fresh from net
            }
            if (!incognitoTabs.contains(w)) addHistory(w.getTitle(), url);
            if (perSiteDark(url)) w.evaluateJavascript(
                "(function(){var s=document.createElement('style');s.id='__softdark';"
                + "s.innerHTML='html{filter:invert(0.92) hue-rotate(180deg);background:#111}img,video{filter:invert(1) hue-rotate(180deg)}';"
                + "if(!document.getElementById('__softdark'))document.head.appendChild(s);})()", null);
            try { CookieManager.getInstance().flush(); } catch (Throwable ignored) {}
            injectAdvanced(w, url);
            // Any text copyable: long-press selects text on any page,
            // even sites that disable selection. Paste works in fields.
            w.evaluateJavascript("(function(){try{var st=document.createElement('style');"
                + "st.id='__softcopy';st.innerHTML='*{-webkit-user-select:text!important;"
                + "user-select:text!important}input,textarea{-webkit-user-select:text!important}';"
                + "if(!document.getElementById('__softcopy'))"
                + "(document.head||document.documentElement).appendChild(st);}catch(e){}})()", null);
            w.evaluateJavascript(AutofillJs.SCRIPT, null);
        }
        @Override public void onReceivedSslError(WebView w, SslErrorHandler h, SslError e) {
            if ("block".equals(certMode)) { h.cancel(); toast("🔒 Certificate blocked"); return; }
            if ("proceed".equals(certMode)) { h.proceed(); return; }
            if (isFinishing() || isDestroyed()) { h.cancel(); return; }
            new AlertDialog.Builder(MainActivity.this)
                .setTitle(t("SSL Certificate Error"))
                .setMessage(t("Site certificate is not trusted. Continue anyway?"))
                .setPositiveButton(t("Continue"), (d, i) -> h.proceed())
                .setNegativeButton(t("Cancel"), (d, i) -> h.cancel()).show();
        }
    }

    private class Chrome extends WebChromeClient {
        @Override public void onProgressChanged(WebView w, int p) {
            if (tabs.isEmpty() || w != web() || progress == null) return;
            progress.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
            progress.setProgress(p);
            loading = p < 100;
            if (reloadBtn != null) reloadBtn.setText(loading ? "✕" : "⟳");
        }
        @Override public void onReceivedTitle(WebView w, String t) { try { if (!tabs.isEmpty() && w == web() && addressBar != null) addressBar.setHint(t); } catch (Throwable ignored) {} }
        @Override public void onShowCustomView(View view, CustomViewCallback cb) {
            customView = view; customCb = cb;
            webHolder.addView(view, new FrameLayout.LayoutParams(-1, -1));
            view.setVisibility(View.VISIBLE);
        }
        @Override public void onHideCustomView() {
            if (customView != null) webHolder.removeView(customView);
            customView = null;
            if (customCb != null) { customCb.onCustomViewHidden(); customCb = null; }
        }
        @Override public boolean onCreateWindow(WebView w, boolean dialog, boolean user, Message msg) {
            if (popupBlock && !user) {
                countBlocked(hostOf(w.getUrl()), false); saveShieldsState();
                return false;
            }
            WebView nw = makeWebView();
            tabs.add(nw);
            webHolder.addView(nw, new FrameLayout.LayoutParams(-1, -1));
            switchTab(tabs.size() - 1);
            WebView.WebViewTransport tr = (WebView.WebViewTransport) msg.obj;
            tr.setWebView(nw); msg.sendToTarget();
            return true;
        }
        @Override public void onGeolocationPermissionsShowPrompt(String origin,
                GeolocationPermissions.Callback cb) {
            if ("block".equals(locationMode)) { cb.invoke(origin, false, false); return; }
            if ("allow".equals(locationMode)) { ensurePerm(android.Manifest.permission.ACCESS_FINE_LOCATION); cb.invoke(origin, true, false); return; }
            new AlertDialog.Builder(MainActivity.this)
                .setTitle(t("📍 Location"))
                .setMessage(origin + " wants your location. Allow?")
                .setPositiveButton(t("Allow"), (d, i) -> { ensurePerm(android.Manifest.permission.ACCESS_FINE_LOCATION); cb.invoke(origin, true, false); })
                .setNegativeButton(t("Block"), (d, i) -> cb.invoke(origin, false, false))
                .setOnCancelListener(d -> cb.invoke(origin, false, false)).show();
        }
        @Override public void onPermissionRequest(PermissionRequest req) {
            String[] res = req.getResources();
            boolean camMic = false;
            for (String r : res) if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)
                    || PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) camMic = true;
            if (!camMic) { req.deny(); return; }
            if ("block".equals(cameraMicMode)) { req.deny(); return; }
            if ("allow".equals(cameraMicMode)) { grantPerm(req); return; }
            new AlertDialog.Builder(MainActivity.this)
                .setTitle(t("🎥 Camera / microphone"))
                .setMessage(req.getOrigin() + " wants camera/microphone. Allow?")
                .setPositiveButton(t("Allow"), (d, i) -> grantPerm(req))
                .setNegativeButton(t("Block"), (d, i) -> req.deny())
                .setOnCancelListener(d -> req.deny()).show();
        }
        @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams params) {
            if (fileCallback != null) fileCallback.onReceiveValue(null);
            fileCallback = cb;
            fileIncognito = incognitoTabs.contains(w);
            fileDomain = hostOf(w.getUrl());
            ProfileStore.Profile p = store.active();
            boolean sig = "signature".equals(fileKind);
            boolean photo = "photo".equals(fileKind);
            String kind = sig ? "signature" : "photo";
            if (p != null) migrateLegacyImages(p);
            // Requirement: detected from page text, else remembered
            // per-site rule. NO defaults, NO auto-resize: only an
            // exact-resolution saved variant auto-fills.
            int needW = fileW, needH = fileH, needKB = fileMaxKB;
            String needFmt = fileFormat;
            boolean detected = fileW > 0 && fileH > 0;
            String[] rule = (p != null && (photo || sig))
                ? p.imageRuleFor(fileDomain, kind) : null;
            if (!detected && rule != null) {
                needW = parseIntSafe(rule[2]); needH = parseIntSafe(rule[3]);
                needKB = parseIntSafe(rule[4]); needFmt = rule[5];
                detected = needW > 0 && needH > 0;
            }
            if ((photo || sig) && detected && p != null && !fileIncognito) {
                String[] v = p.variantFor(kind, needW, needH, needKB, needFmt);
                if (v == null) v = p.variantFor(kind, needW, needH, needKB, "");
                if (v != null) {
                    // Exact variant saved: always auto-fill, no asking.
                    if (rule == null) { p.saveImageRule(fileDomain, kind, needW, needH, needKB, needFmt); store.save(); }
                    toast((sig ? "✍ Signature" : "🖼 Photo") + " auto " + needW + "×" + needH + " ✓");
                    fileCallback.onReceiveValue(new Uri[]{Uri.fromFile(new File(v[5]))});
                    fileCallback = null;
                    return true;
                }
            }
            // Optional auto-resize (default OFF): only when user turned
            // it ON and no exact variant exists, resize nearest saved
            // variant to the required size/KB and save it as a variant.
            if (autoResizeImg && (photo || sig) && detected && p != null && !fileIncognito) {
                String[] near = nearestVariant(p, kind, needW, needH);
                if (near != null) {
                    File gen = makeImageVariant(near[5], kind, needW, needH, needKB, needFmt);
                    if (gen != null) {
                        p.saveVariant(kind, needW, needH, needKB, needFmt, gen.getAbsolutePath());
                        if (rule == null) p.saveImageRule(fileDomain, kind, needW, needH, needKB, needFmt);
                        store.save();
                        toast((sig ? "✍ Signature" : "🖼 Photo") + " auto-resize " + needW + "×" + needH + " ✓");
                        fileCallback.onReceiveValue(new Uri[]{Uri.fromFile(gen)});
                        fileCallback = null;
                        return true;
                    }
                }
            }
            final int dw = needW, dh = needH, dk = needKB;
            final String df = needFmt;
            final boolean det = detected;
            List<String> opts = new ArrayList<>();
            final List<Runnable> actions = new ArrayList<>();
            if ((photo || sig) && p != null) {
                // Offer every saved variant of this kind (exact files,
                // never resized). The needed resolution is marked.
                for (String[] v : p.imageVariants) {
                    if (v == null || v.length < 6 || v[0] == null || v[5] == null || !v[0].equals(kind) || !new File(v[5]).exists()) continue;
                    final String[] vv = v;
                    boolean exact = det && v[1].equals(String.valueOf(dw)) && v[2].equals(String.valueOf(dh));
                    opts.add((sig ? "✍ " : "🖼 ") + v[1] + "×" + v[2] + " " + v[4].toUpperCase(Locale.ROOT)
                        + (exact ? " ✓ (এই সাইটের সাইজ)" : ""));
                    actions.add(() -> attachVariant(kind, vv, det ? dw : parseIntSafe(vv[1]),
                        det ? dh : parseIntSafe(vv[2]), dk, df));
                }
            } else if (p != null) {
                for (String[] v : p.imageVariants) {
                    if (!new File(v[5]).exists()) continue;
                    final String[] vv = v;
                    opts.add(("signature".equals(v[0]) ? "✍ Signature " : "🖼 Photo ")
                        + v[1] + "×" + v[2]);
                    actions.add(() -> attachVariant(v[0], vv, parseIntSafe(v[1]), parseIntSafe(v[2]), 0, v[4]));
                }
            }
            opts.add((photo || sig) && det
                ? "📁 Gallery থেকে " + dw + "×" + dh + " ফাইল দাও (profile-এ সেভ হবে, পরেরবার অটো)"
                : "📁 Gallery / Files থেকে নাও" + ((photo || sig) ? " (profile-এ সেভ হবে)" : ""));
            actions.add(() -> pickUploadFile());
            new AlertDialog.Builder(MainActivity.this)
                .setTitle(photo || sig
                    ? (sig ? "✍ Signature upload" : "🖼 Photo upload")
                        + (det ? " — লাগবে " + dw + "×" + dh + (dk > 0 ? ", ≤" + dk + "KB" : "")
                               + ", " + df.toUpperCase(Locale.ROOT) : "")
                    : "Upload file")
                .setItems(opts.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .setOnCancelListener(d -> { if (fileCallback != null) { fileCallback.onReceiveValue(null); fileCallback = null; } })
                .show();
            return true;
        }
    }

    // ---------- Photo / signature exact-resolution variants ----------
    // NO auto-resize: profile keeps each resolution as its own file
    // (photo 300x300, photo 600x600, signature 300x80...). A site
    // needing 300x300 auto-fills only from a saved 300x300; needing
    // 600x600 with none saved asks once, saves that exact file, and
    // auto-fills forever after.
    private String hostOf(String url) {
        try {
            String h = Uri.parse(url == null ? "" : url).getHost();
            return h == null ? "" : h.toLowerCase(Locale.ROOT);
        } catch (Exception e) { return ""; }
    }
    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
    private void pickUploadFile() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(Intent.createChooser(i, "Choose file"), REQ_FILE); }
        catch (Exception e) {
            if (fileCallback != null) { fileCallback.onReceiveValue(null); fileCallback = null; }
        }
    }
    // Actual pixel size of an image file (EXIF rotation applied).
    private int[] imageDims(String path) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            if (o.outWidth <= 0 || o.outHeight <= 0) return null;
            int w = o.outWidth, h = o.outHeight;
            try {
                android.media.ExifInterface ex = new android.media.ExifInterface(path);
                int ori = ex.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
                if (ori == android.media.ExifInterface.ORIENTATION_ROTATE_90
                        || ori == android.media.ExifInterface.ORIENTATION_ROTATE_270) {
                    int t = w; w = h; h = t;
                }
            } catch (Exception ignored) {}
            return new int[]{w, h};
        } catch (Exception e) { return null; }
    }
    private String imageFormatOf(String path) {
        String p = path == null ? "" : path.toLowerCase(Locale.ROOT);
        return p.endsWith(".png") ? "png" : "jpg";
    }
    // Old single photo/signature become variants at their real size.
    private void migrateLegacyImages(ProfileStore.Profile p) {
        boolean changed = false;
        String[][] legacy = {{"photo", p.photoPath}, {"signature", p.signaturePath}};
        for (String[] l : legacy) {
            if (l[1] == null || l[1].isEmpty() || !new File(l[1]).exists()) continue;
            int[] d = imageDims(l[1]);
            if (d == null) continue;
            if (p.variantFor(l[0], d[0], d[1], 0, "") == null) {
                p.saveVariant(l[0], d[0], d[1], 0, imageFormatOf(l[1]), l[1]);
                changed = true;
            }
        }
        if (changed) store.save();
    }
    // Attach a saved exact variant as-is; remember this site's need.
    private void attachVariant(String kind, String[] v, int needW, int needH,
                               int needKB, String needFmt) {
        File f = new File(v[5]);
        if (!f.exists()) { toast("ফাইল পাওয়া গেল না, Gallery থেকে নাও"); pickUploadFile(); return; }
        ProfileStore.Profile p = store.active();
        if (p != null && !fileDomain.isEmpty() && !fileIncognito && needW > 0 && needH > 0) {
            p.saveImageRule(fileDomain, kind, needW, needH, needKB, needFmt);
            store.save();
        }
        if (fileCallback != null) {
            fileCallback.onReceiveValue(new Uri[]{Uri.fromFile(f)});
            fileCallback = null;
        }
        toast(("signature".equals(kind) ? "✍ Signature " : "🖼 Photo ")
            + v[1] + "×" + v[2] + " ✓");
    }
    private String[] nearestVariant(ProfileStore.Profile p, String kind, int w, int h) {
        String[] best = null; long bestScore = Long.MAX_VALUE;
        for (String[] v : p.imageVariants) {
            if (!v[0].equals(kind) || !new File(v[5]).exists()) continue;
            long score = Math.abs((long) parseIntSafe(v[1]) - w)
                       + Math.abs((long) parseIntSafe(v[2]) - h);
            if (score < bestScore) { bestScore = score; best = v; }
        }
        return best;
    }
    // Exact direct scale, NO letterbox: output bitmap is exactly
    // w x h filled edge-to-edge by the picture. For JPEG, any
    // transparency is flattened onto WHITE (never black).
    private Bitmap exactScale(Bitmap src, int w, int h, boolean forJpeg) {
        Bitmap scaled = Bitmap.createScaledBitmap(src, w, h, true);
        if (!forJpeg || !scaled.hasAlpha()) return scaled;
        Bitmap flat = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(flat);
        c.drawColor(0xFFFFFFFF);
        c.drawBitmap(scaled, 0, 0, null);
        return flat;
    }
    // Resize code (only used when auto-resize toggle is ON): the
    // ORIGINAL FULL picture, direct scale to exact w×h. NO crop,
    // NO padding, NO white border, NO background fill — picture
    // stays same-to-same, only the resolution changes.
    private File makeImageVariant(String origPath, String kind, int w, int h,
                                  int maxKB, String format) {
        try {
            if (origPath == null || origPath.isEmpty() || w <= 0 || h <= 0 || w > 6000 || h > 6000) return null;
            Bitmap src = decodeRotated(origPath);
            if (src == null) return null;
            boolean png = "png".equals(format);
            Bitmap out = exactScale(src, w, h, !png);
            byte[] bytes = null;
            if (png) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                out.compress(Bitmap.CompressFormat.PNG, 100, bos);
                bytes = bos.toByteArray();
                if (maxKB > 0 && bytes.length > maxKB * 1024) { png = false; bytes = null; }
            }
            if (bytes == null) {
                out = exactScale(src, w, h, true);
                int[] qualities = {92, 85, 78, 70, 62, 54, 46, 38, 30, 22, 15, 10};
                for (int q : qualities) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    out.compress(Bitmap.CompressFormat.JPEG, q, bos);
                    bytes = bos.toByteArray();
                    if (maxKB <= 0 || bytes.length <= maxKB * 1024) break;
                }
            }
            File dir = new File(getFilesDir(), "image_variants");
            dir.mkdirs();
            File f = new File(dir, kind + "_" + w + "x" + h + "_" + System.currentTimeMillis()
                + "." + (png ? "png" : "jpg"));
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(bytes); fos.close();
            return f;
        } catch (Throwable e) { return null; }
    }
    private Bitmap decodeRotated(String path) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            int sample = 1;
            while (Math.max(o.outWidth, o.outHeight) / (sample * 2) >= 1024) sample *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeFile(path, o);
            if (bmp == null) return null;
            try {
                android.media.ExifInterface ex = new android.media.ExifInterface(path);
                int ori = ex.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
                int deg = ori == android.media.ExifInterface.ORIENTATION_ROTATE_90 ? 90
                    : ori == android.media.ExifInterface.ORIENTATION_ROTATE_180 ? 180
                    : ori == android.media.ExifInterface.ORIENTATION_ROTATE_270 ? 270 : 0;
                if (deg != 0) {
                    Matrix mx = new Matrix(); mx.postRotate(deg);
                    bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), mx, true);
                }
            } catch (Exception ignored) {}
            return bmp;
        } catch (Throwable e) { return null; }
    }
    // Copy a picked image into the profile as a variant under its
    // ACTUAL resolution (never resized). Returns saved path or "".
    private String saveVariantToProfile(Uri uri, String kind, int needKB) {
        try {
            String mime = getContentResolver().getType(uri);
            if (mime == null || !mime.startsWith("image/")) return "";
            String fmt = mime.contains("png") ? "png" : "jpg";
            File out = new File(getFilesDir(),
                "profile_" + kind + "_" + System.currentTimeMillis() + "." + fmt);
            InputStream in = getContentResolver().openInputStream(uri);
            FileOutputStream o = new FileOutputStream(out);
            byte[] b = new byte[8192]; int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
            in.close(); o.close();
            int[] d = imageDims(out.getAbsolutePath());
            if (d == null) return "";
            if (!fileIncognito) {
                ProfileStore.Profile p = store.ensureActive();
                p.saveVariant(kind, d[0], d[1], needKB, fmt, out.getAbsolutePath());
                if ("signature".equals(kind)) p.signaturePath = out.getAbsolutePath();
                else p.photoPath = out.getAbsolutePath();
                store.save();
            }
            return out.getAbsolutePath();
        } catch (Exception e) { return ""; }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_EXPORT && res == RESULT_OK && data != null && data.getData() != null) {
            try {
                JSONObject root = new JSONObject();
                root.put("app", "SoftBrowser"); root.put("version", 1);
                root.put("active", store.activeId);
                JSONArray a = new JSONArray();
                for (ProfileStore.Profile p : store.profiles) {
                    JSONObject o = p.toJson();
                    o.put("photo_b64", fileToB64(p.photoPath));
                    o.put("signature_b64", fileToB64(p.signaturePath));
                    JSONArray ivb = new JSONArray();
                    for (String[] v : p.imageVariants) ivb.put(new JSONObject()
                        .put("kind", v[0]).put("w", v[1]).put("h", v[2])
                        .put("maxKB", v[3]).put("format", v[4])
                        .put("b64", fileToB64(v[5])));
                    o.put("imageVariants_b64", ivb);
                    a.put(o);
                }
                root.put("profiles", a);
                OutputStream o = getContentResolver().openOutputStream(data.getData());
                o.write(root.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                o.close();
                toast("Profile exported ✓");
            } catch (Exception e) { toast("Export failed"); }
            return;
        }
        if (req == REQ_IMPORT && res == RESULT_OK && data != null && data.getData() != null) {
            try {
                InputStream in = getContentResolver().openInputStream(data.getData());
                pendingImportJson = new String(ProfileStore.readAll(in),
                    java.nio.charset.StandardCharsets.UTF_8);
                new AlertDialog.Builder(this).setTitle(t("Import profile"))
                    .setMessage(t("Replace current profiles, or merge with them?"))
                    .setPositiveButton(t("Merge"), (d, i) -> doImport(false))
                    .setNeutralButton(t("Replace all"), (d, i) -> doImport(true))
                    .setNegativeButton(t("Cancel"), null).show();
            } catch (Exception e) { toast("Import failed"); }
            return;
        }
        if (req == REQ_DL_SAVE && res == RESULT_OK && data != null && data.getData() != null) {
            final Uri dest = data.getData(); final String src = pendingDlUrl;
            new Thread(() -> {
                try {
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(src).openConnection();
                    c.setRequestProperty("User-Agent", web().getSettings().getUserAgentString());
                    InputStream in = c.getInputStream();
                    OutputStream o = getContentResolver().openOutputStream(dest);
                    byte[] b = new byte[16384]; int n;
                    while ((n = in.read(b)) > 0) o.write(b, 0, n);
                    in.close(); o.close();
                    runOnUiThread(() -> toast("Downloaded ✓ " + pendingDlName));
                } catch (Exception e) { runOnUiThread(() -> toast("Download failed")); }
            }).start();
            return;
        }
        if (req == REQ_IMG_TOOL) {
            if (res == RESULT_OK && data != null && data.getData() != null) {
                String copied = copyPickedToCache(data.getData());
                if (!copied.isEmpty()) {
                    toolSrcPath = copied;
                    int[] d = imageDims(copied);
                    if (d != null) { toolW = d[0]; toolH = d[1]; }
                } else toast("ছবি নেওয়া গেল না");
            }
            showImageTools();
            return;
        }
        if (req == REQ_FILE) {
            if (fileCallback != null) {
                Uri[] r = null;
                if (res == RESULT_OK && data != null && data.getData() != null) {
                    Uri picked = data.getData();
                    boolean imgKind = "photo".equals(fileKind) || "signature".equals(fileKind);
                    String mime = null;
                    try { mime = getContentResolver().getType(picked); } catch (Exception ignored) {}
                    if (imgKind && mime != null && mime.startsWith("image/")) {
                        // Save the exact file as a variant under its
                        // actual resolution (NO resize), remember the
                        // site's need, upload the file as-is. Next
                        // time this resolution auto-fills.
                        String saved = saveVariantToProfile(picked, fileKind, fileMaxKB);
                        int[] d = saved.isEmpty() ? null : imageDims(saved);
                        ProfileStore.Profile p = store.active();
                        if (p != null && !fileDomain.isEmpty() && !fileIncognito
                                && fileW > 0 && fileH > 0) {
                            p.saveImageRule(fileDomain, fileKind, fileW, fileH, fileMaxKB, fileFormat);
                            store.save();
                        }
                        if (!saved.isEmpty() && d != null) {
                            r = new Uri[]{Uri.fromFile(new File(saved))};
                            boolean exact = fileW <= 0 || (d[0] == fileW && d[1] == fileH);
                            toast(("signature".equals(fileKind) ? "✍ Signature " : "🖼 Photo ")
                                + d[0] + "×" + d[1] + " profile-এ সেভ + upload ✓"
                                + (exact ? "" : " (সাইটে লাগবে " + fileW + "×" + fileH + ")"));
                        } else r = new Uri[]{picked};
                    } else r = new Uri[]{picked};
                }
                fileCallback.onReceiveValue(r); fileCallback = null;
            }
        } else if ((req == REQ_PHOTO || req == REQ_SIG || req == REQ_VARIANT)
                && res == RESULT_OK && data != null && data.getData() != null) {
            String kind = req == REQ_VARIANT ? variantAddKind
                : (req == REQ_PHOTO ? "photo" : "signature");
            String saved = saveVariantToProfile(data.getData(), kind, 0);
            int[] d = saved.isEmpty() ? null : imageDims(saved);
            if (d != null) {
                if (req == REQ_PHOTO) { pendingPhoto = saved; if (photoPathView != null) photoPathView.setText(pendingPhoto); }
                if (req == REQ_SIG) { pendingSig = saved; if (sigPathView != null) sigPathView.setText(pendingSig); }
                toast(("signature".equals(kind) ? "✍ Signature " : "🖼 Photo ")
                    + d[0] + "×" + d[1] + " profile-এ সেভ ✓");
                if (req == REQ_VARIANT && store.active() != null) showImageVariants();
            } else toast("File save failed");
        }
    }

    // ---------- Menu ----------
    private void showCrashLog(boolean fromCrash) {
        try {
            String log = CrashLog.read(this);
            if (log == null || log.isEmpty()) {
                if (!fromCrash) toast("No crash log ✓");
                CrashLog.clearPending(this);
                return;
            }
            TextView tv = new TextView(this);
            tv.setText(log); tv.setTextSize(11); tv.setTextColor(fg());
            tv.setPadding(dp(14), dp(10), dp(14), dp(10));
            tv.setTextIsSelectable(true);
            tv.setTypeface(android.graphics.Typeface.MONOSPACE);
            ScrollView sv = new ScrollView(this);
            sv.setBackgroundColor(barBg()); sv.addView(tv);
            new AlertDialog.Builder(this)
                .setTitle(fromCrash ? "⚠ App crashed last time — crash log" : "🧾 Crash log")
                .setView(sv)
                .setPositiveButton(t("Copy"), (d, i) -> { copy(log); CrashLog.clearPending(this); toast("Crash log copied ✓"); })
                .setNeutralButton(t("Share"), (d, i) -> { CrashLog.clearPending(this); shareText(log); })
                .setNegativeButton(t("Clear / Close"), (d, i) -> CrashLog.clearAll(this))
                .setOnCancelListener(d -> CrashLog.clearPending(this))
                .show();
        } catch (Throwable ignored) {}
    }
    private void shareText(String text) {
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT, text);
            i.putExtra(Intent.EXTRA_SUBJECT, "Soft Browser crash log");
            startActivity(Intent.createChooser(i, "Share crash log"));
        } catch (Throwable e) { toast("Share failed"); }
    }

    private void showMenu() { try { showMenuInner(); } catch (Throwable e) { toast("Error: " + e.getClass().getSimpleName()); } }
    private void showMenuInner() {
        // Chrome-like menu sheet: icon + label rows
        // Profile is the app's main feature: first in the grid.
        // Most-needed settings live here in the menu too (front),
        // with their ON/OFF state shown.
        String[][] grid = {
            {"⚡","Autofill"},{"🔖","Bookmarks"},{"🕘","History"},{"⬇","Downloads"},
            {"🖥", desktop ? "Desktop ✓" : "Desktop"},
            {"🚫", adBlock ? "Ad-block ✓" : "Ad-block"},
            {"🌙", webDark ? "Web dark ✓" : "Web dark"},
            {"⚙","Settings"},
            {"🔍","Find"},{"📖","Reader"},{"🌐","Translate"},{"⧉","Copy link"},
            {"📄","PDF"},{"📸","Screenshot"}
        };
        int[] gridAction = {34,13,14,15,23,35,36,26,16,17,18,22,19,20};
        String[][] list = {
            {"","🖼 Image tools"},
            {"🖼","Image tools (resize, offline)"},
            {"","🗂 Tabs"},
            {"＋","New tab"},{"🕶","New incognito tab"},{"⧉","Duplicate tab"},
            {"↩","Reopen closed tab"},{"✕","Close tab"},
            {"","⚙ Browser"},
            {"🛡", L("Shields (blocked: ", "সুরক্ষা (ব্লক: ") + blockedTotal + ")"},{"🗂","Tab groups"},
            {"❓","Help / ব্যবহার বিধি"}
        };
        int[] listAction = {-1,29,-1,4,5,6,7,8,-1,30,31,33};
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL); lay.setBackgroundColor(barBg());
        sv.addView(lay);
        AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();
        // top row: back / forward / reload / bookmark / info like Chrome
        LinearLayout top = new LinearLayout(this); top.setOrientation(LinearLayout.HORIZONTAL);
        top.setPadding(dp(8), dp(8), dp(8), dp(4));
        String[][] topBtns = {{"‹","Back"},{"›","Forward"},{"⟳","Reload"},{"⭐","Bookmark"},{"↗","Share"}};
        int[] topAction = {9,10,11,12,21};
        for (int i = 0; i < topBtns.length; i++) {
            final int act = topAction[i];
            TextView t = new TextView(this);
            t.setText(topBtns[i][0]); t.setTextSize(20);
            t.setTextColor(i == 3 ? (dark ? 0xFFE3C27A : 0xFFB98A3E) : fg());
            t.setGravity(Gravity.CENTER); t.setContentDescription(topBtns[i][1]);
            t.setOnClickListener(v -> { dlg.dismiss(); menuAction(act); });
            top.addView(t, new LinearLayout.LayoutParams(0, dp(44), 1));
        }
        lay.addView(top);
        // grid
        for (int r = 0; r < grid.length; r += 4) {
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(8), dp(4), dp(8), dp(4));
            for (int c = r; c < Math.min(r + 4, grid.length); c++) {
                final int act = gridAction[c];
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);
                TextView ic = iconChipFor(grid[c][1]);
                ic.setText(grid[c][0]);
                ((LinearLayout.LayoutParams) ic.getLayoutParams()).rightMargin = 0;
                TextView lb = new TextView(this); lb.setText(t(grid[c][1])); lb.setTextSize(10);
                lb.setGravity(Gravity.CENTER); lb.setTextColor(fg());
                cell.addView(ic); cell.addView(lb);
                cell.setPadding(0, dp(8), 0, dp(8));
                cell.setOnClickListener(v -> { dlg.dismiss(); menuAction(act); });
                row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
            }
            lay.addView(row);
        }
        View div = new View(this); div.setBackgroundColor(dark ? 0xFF2E4A7A : 0xFFD8DEE9);
        lay.addView(div, new LinearLayout.LayoutParams(-1, dp(1)));
        for (int i = 0; i < list.length; i++) {
            final int act = listAction[i];
            if (act == -1) { // group header
                TextView h = new TextView(this); h.setText(t(list[i][1])); h.setTextSize(11);
                h.setTextColor(accent());
                h.setTypeface(null, android.graphics.Typeface.BOLD);
                h.setPadding(dp(16), dp(14), dp(16), dp(2));
                lay.addView(h);
                continue;
            }
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(11), dp(16), dp(11));
            TextView ic = iconChipFor(list[i][1]);
            if (!list[i][0].isEmpty() && !"☑".equals(list[i][0]) && !"☐".equals(list[i][0]))
                ic.setText(list[i][0]);
            row.addView(ic);
            TextView lb = new TextView(this); lb.setText(t(list[i][1])); lb.setTextSize(14);
            lb.setTextColor(fg());
            row.addView(lb, new LinearLayout.LayoutParams(0, -2, 1));
            android.util.TypedValue tv = new android.util.TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
            row.setBackgroundResource(tv.resourceId);
            row.setOnClickListener(v -> { dlg.dismiss(); menuAction(act); });
            lay.addView(row);
        }
        dlg.show();
        if (dlg.getWindow() != null) {
            android.view.WindowManager.LayoutParams lp = dlg.getWindow().getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.85);
            dlg.getWindow().setAttributes(lp);
        }
    }

    private void menuAction(int i) { try { menuActionInner(i); } catch (Throwable e) { toast("Error: " + e.getClass().getSimpleName()); } }
    private void menuActionInner(int i) {
        switch (i) {
            case 0: showProfileSelector(false); break;
            case 1: showSavedLogins(); break;
            case 2: autofill(true); break;
            case 3: openHome(); break;
            case 4: newTab("https://www.google.com", false); break;
            case 5: newTab("https://www.google.com", false, true); toast("🕶 Incognito tab"); break;
            case 6: if (web().getUrl() != null) newTab(web().getUrl(), false, incognitoTabs.contains(web())); break;
            case 7: if (!lastClosedUrl.isEmpty()) { newTab(lastClosedUrl, false); lastClosedUrl = ""; }
                    else toast("No closed tab"); break;
            case 8: closeTab(currentTab); break;
            case 9: if (web().canGoBack()) web().goBack(); break;
            case 10: if (web().canGoForward()) web().goForward(); break;
            case 11: if (loading) web().stopLoading(); else web().reload(); break;
            case 12: addBookmark(); break;
            case 13: showBookmarks(); break;
            case 14: showHistory(); break;
            case 15: downloadsList(); break;
            case 16: findInPage(); break;
            case 17: readerMode(); break;
            case 18: translatePage(); break;
            case 19: savePdf(); break;
            case 20: screenshot(); break;
            case 21: share(web().getUrl()); break;
            case 22: copy(web().getUrl()); break;
            case 23: desktop = !desktop; uaMode = desktop ? "desktop" : "mobile";
                     prefs.edit().putBoolean("desktop", desktop).putString("uamode", uaMode).apply();
                     for (WebView w : tabs) applyUa(w); web().reload(); break;
            case 24: dark = !dark; themeMode = dark ? "dark" : "light";
                     prefs.edit().putBoolean("dark", dark).putString("thememode", themeMode).apply(); saveTabsState(true); recreate(); break;
            case 25: clearBrowsingData(); break;
            case 26: showSettings(); break;
            case 27: exportProfile(); break;
            case 28: importProfile(); break;
            case 29: showImageTools(); break;
            case 30: showShieldsPanel(); break;
            case 31: showTabGroups(); break;
            case 32: showCrashLog(false); break;
            case 33: showHelp(); break;
            case 34: showAutofillHub(); break;
            case 35: adBlock = !adBlock;
                     prefs.edit().putBoolean("adblock", adBlock).apply();
                     toast(adBlock ? "Ad-block ON" : "Ad-block OFF"); web().reload(); break;
            case 36: webDark = !webDark;
                     prefs.edit().putBoolean("webdark", webDark).apply();
                     applyToTabs(w -> { if (Build.VERSION.SDK_INT >= 29)
                         w.getSettings().setForceDark(webDark
                             ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF); });
                     toast(webDark ? "Web dark ON" : "Web dark OFF"); web().reload(); break;
        }
    }

    private String fileToB64(String path) {
        try {
            if (path == null || path.isEmpty()) return "";
            byte[] b = ProfileStore.readAll(new FileInputStream(path));
            return android.util.Base64.encodeToString(b, android.util.Base64.NO_WRAP);
        } catch (Exception e) { return ""; }
    }
    private String b64ToFile(String b64, String name) {
        try {
            if (b64 == null || b64.isEmpty()) return "";
            File out = new File(getFilesDir(), name);
            FileOutputStream o = new FileOutputStream(out);
            o.write(android.util.Base64.decode(b64, android.util.Base64.DEFAULT)); o.close();
            return out.getAbsolutePath();
        } catch (Exception e) { return ""; }
    }
    private void exportProfile() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "softbrowser-profile.json");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(i, REQ_EXPORT); }
        catch (Exception e) { toast("Export not available"); }
    }
    private void importProfile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(i, REQ_IMPORT); }
        catch (Exception e) { toast("Import not available"); }
    }
    private void doImport(boolean replace) {
        try {
            JSONObject root;
            JSONArray a;
            String trimmed = pendingImportJson.trim();
            if (trimmed.startsWith("[")) {
                a = new JSONArray(trimmed); root = new JSONObject();
            } else {
                root = new JSONObject(trimmed);
                a = root.optJSONArray("profiles");
                if (a == null) { a = new JSONArray(); a.put(root); }
            }
            List<ProfileStore.Profile> imported = new ArrayList<>();
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i); if (o == null) continue;
                ProfileStore.Profile p = ProfileStore.Profile.fromJson(o);
                long t = System.currentTimeMillis() + i;
                String ph = b64ToFile(o.optString("photo_b64"), "imported_" + t + "_photo.jpg");
                String sg = b64ToFile(o.optString("signature_b64"), "imported_" + t + "_sig.jpg");
                if (!ph.isEmpty()) p.photoPath = ph;
                if (!sg.isEmpty()) p.signaturePath = sg;
                JSONArray ivb = o.optJSONArray("imageVariants_b64");
                if (ivb != null) {
                    p.imageVariants.clear();
                    for (int j = 0; j < ivb.length(); j++) {
                        JSONObject v = ivb.optJSONObject(j);
                        if (v == null) continue;
                        String fmt = "png".equals(v.optString("format")) ? "png" : "jpg";
                        String path = b64ToFile(v.optString("b64"),
                            "imported_" + t + "_" + v.optString("kind") + "_"
                            + v.optString("w") + "x" + v.optString("h") + "." + fmt);
                        if (!path.isEmpty()) p.saveVariant(v.optString("kind"),
                            parseIntSafe(v.optString("w")), parseIntSafe(v.optString("h")),
                            parseIntSafe(v.optString("maxKB")), fmt, path);
                    }
                }
                imported.add(p);
            }
            if (replace) store.profiles.clear();
            ProfileStore.Profile lastImported = null;
            for (ProfileStore.Profile p : imported) {
                // Same profile imported again merges into the existing
                // one (edit in place), never a duplicate copy.
                ProfileStore.Profile match = null;
                for (ProfileStore.Profile ex : store.profiles)
                    if (ex.id.equals(p.id)) { match = ex; break; }
                if (match != null) {
                    store.mergeInto(match, p);
                    match.recordHistory("profile", "", match.name, "import-merge");
                    lastImported = match;
                } else {
                    p.recordHistory("profile", "", p.name, "import");
                    store.profiles.add(p);
                    lastImported = p;
                }
            }
            store.mergeDuplicates();
            // The restored profile with the most fields becomes
            // active, so Autofill uses it right away.
            ProfileStore.Profile richest = null;
            for (ProfileStore.Profile q : store.profiles)
                if (q != null && (richest == null
                        || q.fields.size() > richest.fields.size())) richest = q;
            if (richest != null && !richest.fields.isEmpty())
                store.activeId = richest.id;
            else if (lastImported != null && store.profiles.contains(lastImported))
                store.activeId = lastImported.id;
            store.save();
            int fc = richest == null ? 0 : richest.fields.size();
            toast("Profile restore ✓ " + fc + "টা তথ্য");
            autofill(false);
        } catch (Exception e) { toast("Import failed"); }
    }


    // Full Autofill hub from the three-dot menu (Profile lives inside).
    private void showAutofillHub() {
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setBackgroundColor(bg());
        sv.addView(lay);
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(t("⚡ ") + t("Autofill")).setView(sv)
            .setPositiveButton(t("Close"), null).create();
        ProfileStore.Profile p = store.active();
        choiceRow(lay, "👤 " + t("Profile"),
            p == null ? t("Auto (form fill করলেই তৈরি হবে)")
                      : t("Active: " + p.name + " — switch/rename/edit/delete"),
            () -> { dlg.dismiss(); showProfileSelector(false); });
        choiceRow(lay, "⚡ " + t("Autofill now"),
            L("Fill this page's form from the profile", "প্রোফাইল থেকে এই পেজের ফর্ম পূরণ করুন"),
            () -> { dlg.dismiss(); autofill(true); });
        choiceRow(lay, "🔐 " + t("Saved logins"),
            t("Username/password per site (this device only)"),
            () -> { dlg.dismiss(); showSavedLogins(); });
        choiceRow(lay, "🖼✍ " + t("Photo & signature"),
            p == null ? t("প্রোফাইল তৈরি হলে এখানে ছবি/স্বাক্ষর বসবে") : variantSummary(p),
            () -> { dlg.dismiss();
                    if (store.active() != null) showImageVariants();
                    else toast(t("আগে প্রোফাইল তৈরি হবে")); });
        switchRow(lay, t("Auto-resize photo/signature"),
            t("ON = exact না থাকলে অটো রিসাইজ করে সেভ হবে (default) • OFF = exact সাইজের ফাইলই লাগবে"),
            autoResizeImg, v -> {
            autoResizeImg = v; prefs.edit().putBoolean("autoresizeimg", v).apply(); });
        choiceRow(lay, "🕘 " + t("Profile history"),
            L("What changed, when, how many times", "কী বদলেছে, কখন, কতবার"),
            () -> { dlg.dismiss();
                    if (store.active() != null) showProfileHistory(store.active());
                    else toast(t("আগে প্রোফাইল তৈরি হবে")); });
        lay.addView(secHead(t("Backup / restore")));
        choiceRow(lay, "⬆ " + t("Export profile (backup)"),
            t("Save profiles to a file on device"),
            () -> { dlg.dismiss(); exportProfile(); });
        choiceRow(lay, "⬇ " + t("Import / restore profile"),
            t("Restore profiles from a backup file"),
            () -> { dlg.dismiss(); importProfile(); });
        dlg.show();
    }
    private void showSavedLogins() {
        ProfileStore.Profile p = store.active();
        if (p == null || p.logins.isEmpty()) { toast("No saved logins yet"); return; }
        String[] names = new String[p.logins.size()];
        for (int i = 0; i < names.length; i++)
            names[i] = "🔐 " + p.logins.get(i)[0] + "\n" + p.logins.get(i)[1] + "  ••••••";
        new AlertDialog.Builder(this).setTitle(t("Saved logins (this device only)"))
            .setItems(names, (d, i) -> new AlertDialog.Builder(this)
                .setTitle(p.logins.get(i)[0])
                .setMessage(t("Username: ") + p.logins.get(i)[1] + "\nPassword: " + p.logins.get(i)[2])
                .setPositiveButton(t("OK"), null)
                .setNeutralButton(t("🗑 Delete"), (d2, j) -> {
                    p.logins.remove(i); store.save(); toast("Login deleted");
                }).show())
            .show();
    }

    private void readerMode() {
        web().evaluateJavascript(
            "(function(){var t=document.body?document.body.innerText:'';return t.substring(0,60000);})()",
            v -> {
                try {
                    String text = new JSONArray("[" + v + "]").optString(0);
                    String esc = text.replace("&", "&amp;").replace("<", "&lt;")
                        .replace("\n", "<br>");
                    String html = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                        + "<style>body{font-family:serif;font-size:17px;line-height:1.7;margin:18px;"
                        + (dark ? "background:#111;color:#eee" : "background:#fff;color:#111")
                        + "}</style></head><body>" + esc + "</body></html>";
                    newTab("about:blank", false);
                    web().loadDataWithBaseURL("https://softbrowser.reader/",
                        html, "text/html", "UTF-8", null);
                } catch (Exception e) { toast("Reader failed"); }
            });
    }
    private void translatePage() {
        String u = web().getUrl();
        if (u == null || !u.startsWith("http")) { toast("No page to translate"); return; }
        loadUrl("https://translate.google.com/translate?sl=auto&tl=" + translateLang + "&u=" + Uri.encode(u));
    }
    private void savePdf() {
        try {
            android.print.PrintManager pm = (android.print.PrintManager) getSystemService(PRINT_SERVICE);
            String name = (web().getTitle() == null ? "page" : web().getTitle());
            pm.print(name, web().createPrintDocumentAdapter(name), null);
        } catch (Exception e) { toast("PDF failed"); }
    }

    private void zoomDialog() {
        String[] z = {"80%","90%","100%","110%","125%","150%"};
        new AlertDialog.Builder(this).setTitle(t("Text zoom")).setItems(z, (d, i) -> {
            int v = Integer.parseInt(z[i].replace("%", ""));
            prefs.edit().putInt("textZoom", v).apply();
            for (WebView w : tabs) w.getSettings().setTextZoom(v);
        }).show();
    }

    private void findInPage() {
        EditText e = new EditText(this); e.setHint(t("Find text"));
        new AlertDialog.Builder(this).setTitle(t("Find in page")).setView(e)
            .setPositiveButton(t("Find"), (d, i) -> web().findAllAsync(e.getText().toString()))
            .setNeutralButton(t("Next"), (d, i) -> web().findNext(true))
            .setNegativeButton(t("Close"), (d, i) -> web().clearMatches()).show();
    }

    private void share(String url) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT, url == null ? "" : url);
        try { startActivity(Intent.createChooser(i, "Share")); } catch (Throwable e) { toast("Share failed"); }
    }
    private void copy(String s) {
        ClipboardManager c = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (c == null) return;
        c.setPrimaryClip(ClipData.newPlainText("link", s == null ? "" : s));
        toast("Copied ✓");
    }
    private void clearData() {
        new AlertDialog.Builder(this).setTitle(t("Clear data?"))
            .setMessage(t("Cache, cookies, history মুছে যাবে। Profile থাকবে।"))
            .setPositiveButton(t("Clear"), (d, i) -> {
                for (WebView w : tabs) { w.clearCache(true); w.clearHistory(); w.clearFormData(); }
                CookieManager.getInstance().removeAllCookies(null);
                WebStorage.getInstance().deleteAllData();
                prefs.edit().remove("history").apply();
                toast("Cleared ✓");
            }).setNegativeButton(t("Cancel"), null).show();
    }

    private void showTabs() {
        // Chrome-like tab switcher: cards with title, url, close ✕
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL); lay.setBackgroundColor(bg());
        lay.setPadding(dp(10), dp(10), dp(10), dp(10));
        sv.addView(lay);
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(t("Tabs (") + tabs.size() + ")").setView(sv)
            .setPositiveButton(t("＋ New tab"), (d, i) -> newTab("https://www.google.com", false))
            .setNeutralButton(t("🕶 Incognito"), (d, i) -> newTab("https://www.google.com", false, true))
            .setNegativeButton(t("Close"), null).create();
        for (int i = 0; i < tabs.size(); i++) {
            final int idx = i;
            WebView w = tabs.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable cd = new GradientDrawable();
            cd.setColor(barBg()); cd.setCornerRadius(dp(14));
            cd.setStroke(dp(i == currentTab ? 2 : 1), i == currentTab ? accent()
                : (dark ? 0xFF2E4A7A : 0xFFD8DEE9));
            card.setBackground(cd);
            card.setPadding(dp(14), dp(12), dp(6), dp(12));
            LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(this);
            String title = w.getTitle();
            String grp = tabGroups.get(w);
            t.setText((incognitoTabs.contains(w) ? "🕶 " : "")
                + (grp != null && !grp.isEmpty() ? "🗂 " + grp + " • " : "")
                + (title == null || title.isEmpty() ? "New tab" : title));
            t.setTextSize(14); t.setTextColor(fg()); t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            TextView u = new TextView(this);
            String url = w.getUrl();
            u.setText(url == null || url.contains("softbrowser.home") ? "softbrowser.home" : url);
            u.setTextSize(11); u.setTextColor(muted());
            u.setSingleLine(true); u.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(t); texts.addView(u);
            card.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            TextView x = new TextView(this); x.setText("✕"); x.setTextSize(16);
            x.setTextColor(fg()); x.setGravity(Gravity.CENTER);
            x.setOnClickListener(v -> { dlg.dismiss(); closeTab(idx); });
            card.addView(x, new LinearLayout.LayoutParams(dp(40), dp(44)));
            card.setOnClickListener(v -> { dlg.dismiss(); switchTab(idx); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(8);
            lay.addView(card, lp);
        }
        dlg.show();
    }
    private void closeTab(int i) {
        if (tabs.size() <= 1) { toast("Last tab"); return; }
        if (i < 0 || i >= tabs.size()) return;
        WebView w = tabs.remove(i);
        if (!incognitoTabs.contains(w) && w.getUrl() != null
                && !w.getUrl().contains("softbrowser.home")) lastClosedUrl = w.getUrl();
        if (incognitoTabs.remove(w)) {
            w.clearCache(true); w.clearHistory(); w.clearFormData();
            CookieManager.getInstance().removeSessionCookies(null);
        }
        webHolder.removeView(w); w.destroy();
        switchTab(Math.max(0, Math.min(i, tabs.size() - 1)));
    }

    // ---------- Bookmarks / History ----------
    private List<String[]> getList(String key) {
        List<String[]> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(prefs.getString(key, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                out.add(new String[]{o.optString("t"), o.optString("u"), o.optString("f"), o.optString("ts")});
            }
        } catch (Exception ignored) {}
        return out;
    }
    private void putList(String key, List<String[]> list) {
        try {
            JSONArray a = new JSONArray();
            for (String[] s : list) { if (s == null || s.length < 2) continue; a.put(new JSONObject().put("t", s[0] == null ? "" : s[0]).put("u", s[1] == null ? "" : s[1])
                .put("f", s.length > 2 && s[2] != null ? s[2] : "").put("ts", s.length > 3 && s[3] != null ? s[3] : "")); }
            prefs.edit().putString(key, a.toString()).commit();
        } catch (Exception ignored) {}
    }
    private void addBookmark() {
        EditText e = new EditText(this); e.setHint(t("Folder (optional)"));
        new AlertDialog.Builder(this).setTitle(t("⭐ Add bookmark")).setView(e)
            .setPositiveButton(t("Add"), (d, i) -> {
                List<String[]> l = getList("bookmarks");
                l.add(0, new String[]{web().getTitle() == null ? "Page" : web().getTitle(),
                    web().getUrl(), e.getText().toString().trim()});
                putList("bookmarks", l); toast("Bookmark added ⭐");
            }).setNegativeButton(t("Cancel"), null).show();
    }
    private void showBookmarks() {
        List<String[]> l = getList("bookmarks");
        if (l.isEmpty()) { toast("Bookmarks empty"); return; }
        String[] names = new String[l.size()];
        for (int i = 0; i < l.size(); i++)
            names[i] = (l.get(i).length > 2 && !l.get(i)[2].isEmpty() ? "📁 " + l.get(i)[2] + " / " : "")
                + l.get(i)[0] + "\n" + l.get(i)[1];
        new AlertDialog.Builder(this).setTitle(t("🔖 Bookmarks"))
            .setItems(names, (d, i) -> loadUrl(l.get(i)[1]))
            .setNeutralButton(t("✏ Edit/Delete…"), (d, i) ->
                new AlertDialog.Builder(this).setTitle(t("কোনটা?"))
                    .setItems(names, (d2, j) -> {
                        EditText e = new EditText(this); e.setText(l.get(j)[0]);
                        new AlertDialog.Builder(this).setTitle(t("Edit bookmark")).setView(e)
                            .setPositiveButton(t("Save"), (d3, k) -> {
                                l.get(j)[0] = e.getText().toString(); putList("bookmarks", l);
                            })
                            .setNeutralButton(t("🗑 Delete"), (d3, k) -> {
                                l.remove(j); putList("bookmarks", l); toast("Deleted");
                            }).setNegativeButton(t("Cancel"), null).show();
                    }).show())
            .show();
    }
    // Chrome-style history: grouped by time (last hour, today,
    // yesterday, last 7 days, older), newest first. Tap opens,
    // long-press deletes that one entry, Clear all deletes all.
    private void showHistory() {
        List<String[]> l = getList("history");
        if (l.isEmpty()) { toast("History empty"); return; }
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL); lay.setBackgroundColor(barBg());
        sv.addView(lay);
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(t("🕘 History (") + l.size() + ")").setView(sv)
            .setNeutralButton(t("Clear all"), (d, j) -> {
                prefs.edit().remove("history").apply(); toast("Cleared");
            })
            .setNegativeButton(t("Cancel"), null).create();
        long now = System.currentTimeMillis();
        long hour = 3600_000L, day = 24 * hour;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        long today0 = cal.getTimeInMillis();
        String[] groups = {"Last hour", "Today", "Yesterday", "Last 7 days", "Older"};
        java.text.SimpleDateFormat tf = new java.text.SimpleDateFormat("hh:mm a", Locale.US);
        java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("dd MMM, hh:mm a", Locale.US);
        String lastGroup = "";
        for (String[] h : l) {
            long ts = 0;
            try { ts = Long.parseLong(h[3]); } catch (Exception ignored) {}
            String g = ts >= now - hour ? groups[0]
                : ts >= today0 ? groups[1]
                : ts >= today0 - day ? groups[2]
                : ts >= today0 - 7 * day ? groups[3] : groups[4];
            if (!g.equals(lastGroup)) {
                lastGroup = g;
                TextView head = secHead(g);
                lay.addView(head);
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(9), dp(12), dp(9));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setClickable(false); texts.setFocusable(false);
            TextView title = rowText(h[0] == null || h[0].isEmpty() ? h[1] : h[0], 13, fg());
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            String host = hostOf(h[1]);
            String when = ts > 0 ? (ts >= today0 - day ? tf.format(new java.util.Date(ts))
                : df.format(new java.util.Date(ts))) : "";
            TextView sub = rowText((host.isEmpty() ? h[1] : host)
                + (when.isEmpty() ? "" : "  •  " + when), 11, muted());
            sub.setSingleLine(true);
            sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(title); texts.addView(sub);
            row.addView(iconChipFor("history"));
            row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            TextView del = rowText("✕", 15, muted());
            del.setPadding(dp(10), dp(6), dp(4), dp(6));
            row.addView(del);
            final String[] entry = h;
            makeRowTappable(row, () -> { dlg.dismiss(); loadUrl(entry[1]); });
            del.setClickable(true);
            del.setOnClickListener(v -> {
                List<String[]> cur = getList("history");
                cur.removeIf(x -> x[1].equals(entry[1]));
                putList("history", cur);
                lay.removeView(row);
                toast("Deleted");
            });
            row.setOnLongClickListener(v -> {
                List<String[]> cur = getList("history");
                cur.removeIf(x -> x[1].equals(entry[1]));
                putList("history", cur);
                lay.removeView(row);
                toast("Deleted");
                return true;
            });
            lay.addView(row);
        }
        dlg.show();
    }
    private void addHistory(String title, String url) {
        if (url == null || url.contains("softbrowser.home")) return;
        String lu = url.toLowerCase(Locale.ROOT);
        if (lu.contains("/sorry/") || lu.contains("google_abuse")) return;
        List<String[]> l = getList("history");
        l.removeIf(s -> s[1].equals(url));
        l.add(0, new String[]{title == null ? url : title, url, "", String.valueOf(System.currentTimeMillis())});
        while (l.size() > 200) l.remove(l.size() - 1);
        putList("history", l);
    }
    private void showList(String title, String key) {
        List<String[]> l = getList(key);
        if (l.isEmpty()) { toast(title + " empty"); return; }
        String[] names = new String[l.size()];
        for (int i = 0; i < l.size(); i++) names[i] = l.get(i)[0] + "\n" + l.get(i)[1];
        new AlertDialog.Builder(this).setTitle(title)
            .setItems(names, (d, i) -> loadUrl(l.get(i)[1]))
            .setNeutralButton(t("Clear all"), (d, i) -> { prefs.edit().remove(key).apply(); toast("Cleared"); })
            .show();
    }

    private void download(String url, String cd, String mime) {
        if (downloadRename && !downloadAsk) {
            EditText e = new EditText(this);
            e.setText(URLUtil.guessFileName(url, cd, mime));
            new AlertDialog.Builder(this).setTitle(t("⬇ Download name")).setView(e)
                .setPositiveButton(t("Download"), (d, i) -> {
                    String name = e.getText().toString().trim();
                    if (name.isEmpty()) name = URLUtil.guessFileName(url, cd, mime);
                    startDownload(url, mime, name);
                }).setNegativeButton(t("Cancel"), null).show();
            return;
        }
        if (downloadAsk) {
            pendingDlUrl = url; pendingDlMime = mime == null ? "*/*" : mime;
            pendingDlName = URLUtil.guessFileName(url, cd, mime);
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.setType(pendingDlMime); i.putExtra(Intent.EXTRA_TITLE, pendingDlName);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            try { startActivityForResult(i, REQ_DL_SAVE); return; }
            catch (Exception e) { toast("Save picker unavailable"); }
        }
        startDownload(url, mime, URLUtil.guessFileName(url, cd, mime));
    }
    private boolean isDownloadableUrl(String u) {
        String lu = u.toLowerCase(Locale.ROOT).split("[?#]")[0];
        String[] ext = {".pdf", ".zip", ".rar", ".7z", ".tar", ".gz", ".apk",
            ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".mp3", ".mp4",
            ".mkv", ".avi", ".mov", ".wav", ".epub", ".exe", ".msi", ".dmg",
            ".iso", ".csv", ".txt", ".bin"};
        for (String e : ext) if (lu.endsWith(e)) return true;
        return false;
    }
    private String mimeForUrl(String u) {
        String lu = u.toLowerCase(Locale.ROOT).split("[?#]")[0];
        int dot = lu.lastIndexOf('.');
        if (dot > 0) {
            String m = android.webkit.MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(lu.substring(dot + 1));
            if (m != null) return m;
        }
        return "*/*";
    }
    // blob:/data: files exist only inside the page: read them in JS
    // and save the bytes into Downloads.
    private void downloadBlob(WebView w, String u) {
        toast("Downloading…");
        String js = "(function(){fetch(" + JSONObject.quote(u) + ")"
            + ".then(function(r){return r.blob();})"
            + ".then(function(b){var fr=new FileReader();"
            + "fr.onload=function(){SoftBridge.saveDownload("
            + "String(fr.result).split(',')[1]||'', b.type||'');};"
            + "fr.readAsDataURL(b);})"
            + ".catch(function(e){SoftBridge.saveDownload('','');});})()";
        w.evaluateJavascript(js, null);
    }
    void saveBlobDownload(String b64, String mime) {
        runOnUiThread(() -> {
            try {
                if (b64 == null || b64.isEmpty()) { toast("Download failed"); return; }
                String ext = android.webkit.MimeTypeMap.getSingleton()
                    .getExtensionFromMimeType(mime == null ? "" : mime);
                String name = "download-" + System.currentTimeMillis()
                    + (ext == null ? "" : "." + ext);
                byte[] bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
                if (Build.VERSION.SDK_INT >= 29) {
                    android.content.ContentValues cv = new android.content.ContentValues();
                    cv.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, name);
                    if (mime != null && !mime.isEmpty())
                        cv.put(android.provider.MediaStore.Downloads.MIME_TYPE, mime);
                    cv.put(android.provider.MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS);
                    Uri uri = getContentResolver().insert(
                        android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    try (java.io.OutputStream os = getContentResolver().openOutputStream(uri)) {
                        os.write(bytes);
                    }
                    showDownloadDone(name, uri, mime);
                } else {
                    ensurePerm(android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
                    File out = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS), name);
                    try (java.io.FileOutputStream os = new java.io.FileOutputStream(out)) {
                        os.write(bytes);
                    }
                    showDownloadDone(name, Uri.fromFile(out), mime);
                }
            } catch (Exception e) { toast("Download failed"); }
        });
    }
    // Chrome-like: download finished -> Open / view it right away.
    private void showDownloadDone(String name, Uri uri, String mime) {
        if (isFinishing() || isDestroyed()) { toast("Downloaded: " + name); return; }
        new AlertDialog.Builder(this)
            .setTitle(t("⬇ Download complete"))
            .setMessage(name)
            .setPositiveButton(t("Open"), (d, i) -> openDownloaded(uri, mime))
            .setNegativeButton(t("Close"), null).show();
    }
    private void openDownloaded(Uri uri, String mime) {
        try {
            Intent in = new Intent(Intent.ACTION_VIEW);
            in.setDataAndType(uri, (mime == null || mime.isEmpty()) ? "*/*" : mime);
            in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(in);
        } catch (Exception e) { toast("কোনো app দিয়ে খোলা যায়নি"); }
    }
    private void startDownload(String url, String mime, String name) {
        try {
            // Permission is asked when the download starts, only
            // what that download needs.
            if (Build.VERSION.SDK_INT >= 33)
                ensurePerm(android.Manifest.permission.POST_NOTIFICATIONS);
            if (Build.VERSION.SDK_INT <= 28)
                ensurePerm(android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
            if (name == null || name.isEmpty())
                name = URLUtil.guessFileName(url, null, mime);
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
            if (mime != null && !mime.isEmpty() && !"*/*".equals(mime))
                r.setMimeType(mime);
            r.addRequestHeader("User-Agent", web().getSettings().getUserAgentString());
            String cookies = CookieManager.getInstance().getCookie(url);
            if (cookies != null && !cookies.isEmpty())
                r.addRequestHeader("Cookie", cookies);
            if (web().getUrl() != null)
                r.addRequestHeader("Referer", web().getUrl());
            r.setAllowedOverMetered(true);
            r.setAllowedOverRoaming(true);
            r.setTitle(name); r.setDescription("Soft Browser download");
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            long id = ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            prefs.edit().putString("dl_" + id, name).apply();
            registerUpdateReceiver();
            toast("Downloading: " + name);
        } catch (Exception e) { toast("Download failed"); }
    }

    private boolean longPress(WebView w) {
        WebView.HitTestResult r = w.getHitTestResult();
        String extra = r.getExtra();
        if (extra == null) return false;
        int type = r.getType();
        if (type == WebView.HitTestResult.SRC_ANCHOR_TYPE || type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE
                || type == WebView.HitTestResult.IMAGE_TYPE) {
            String[] opts = {"Open in new tab", "Copy link", "Share link", "Download"};
            new AlertDialog.Builder(this).setTitle(extra)
                .setItems(trArr(opts), (d, i) -> {
                    if (i == 0) newTab(extra, false);
                    else if (i == 1) copy(extra);
                    else if (i == 2) share(extra);
                    else download(extra, null, null);
                }).show();
            return true;
        }
        return false;
    }

    // ---------- Settings / Downloads / Screenshot ----------
    // ---------- Chrome/Brave-style Settings ----------
    private TextView secHead(String t) {
        TextView v = new TextView(this); v.setText(t(t)); v.setTextSize(13);
        v.setTextColor(accent()); v.setPadding(dp(16), dp(18), dp(16), dp(4));
        v.setClickable(false); v.setFocusable(false);
        v.setTypeface(null, android.graphics.Typeface.BOLD); return v;
    }
    // Plain row text: never selectable/clickable, so a tap anywhere on
    // the row (title, summary, icon or arrow) triggers the row action.
    private TextView rowText(String text, float size, int color) {
        TextView v = new TextView(this);
        v.setText(t(text)); v.setTextSize(size); v.setTextColor(color);
        v.setClickable(false); v.setFocusable(false); v.setLongClickable(false);
        v.setTextIsSelectable(false);
        return v;
    }
    private void makeRowTappable(View row, Runnable action) {
        android.util.TypedValue tv = new android.util.TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
        row.setBackgroundResource(tv.resourceId);
        row.setClickable(true); row.setFocusable(true);
        if (action != null) row.setOnClickListener(v -> action.run());
    }
    private View switchRow(LinearLayout lay, String title, String summary, boolean val,
                           java.util.function.Consumer<Boolean> onChange) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(8), dp(12), dp(8));
        LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
        texts.setClickable(false); texts.setFocusable(false);
        texts.addView(rowText(title, 14, fg()));
        texts.addView(rowText(summary, 11, muted()));
        row.addView(iconChipFor(title));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(this); sw.setChecked(val); sw.setFocusable(false);
        sw.setOnCheckedChangeListener((b, checked) -> onChange.accept(checked));
        row.addView(sw);
        makeRowTappable(row, () -> sw.setChecked(!sw.isChecked()));
        lay.addView(row); return row;
    }
    private void choiceRow(LinearLayout lay, String title, String summary, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(9), dp(16), dp(9));
        LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
        texts.setClickable(false); texts.setFocusable(false);
        texts.addView(rowText(title, 14, fg()));
        texts.addView(rowText(summary, 11, muted()));
        row.addView(iconChipFor(title));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        TextView chev = rowText("›", 20, muted());
        if (onClick != null) row.addView(chev);
        makeRowTappable(row, onClick);
        lay.addView(row);
    }
    private void pick(String title, String[] labels, int sel, java.util.function.IntConsumer cb) {
        new AlertDialog.Builder(this).setTitle(t(title))
            .setSingleChoiceItems(trArr(labels), sel, (d, i) -> { cb.accept(i); d.dismiss(); }).show();
    }
    private void applyToTabs(java.util.function.Consumer<WebView> c) { for (WebView w : tabs) c.accept(w); }

    // Chrome/Brave-style order: Browser first, then You & autofill,
    // Privacy & security, and About last. The 4th column is search
    // keywords (deep setting names) so Settings search finds settings
    // that live inside a category.
    private static final String[][] SETTINGS_CATS = {
        {"🏠","Basics","Search engine, homepage, default browser",
         "search engine homepage default browser start page language translate bangla english restore tabs startup confirm exit"},
        {"🎨","Appearance","Theme, dark mode, text size, toolbar",
         "theme dark light system web dark text size zoom toolbar bottom keep screen on portrait"},
        {"⬇","Downloads","Downloads list, save location",
         "download ask where save rename folder"},
        {"👤","Autofill & profiles","Profiles, logins, photo/signature, image tools, backup",
         "profile autofill login password photo signature image resize backup restore export import history"},
        {"🛡","Privacy & security","Ad-block, cookies, permissions, clear data",
         "ad-block tracker cookies clear browsing data https upgrade safe browsing pop-up javascript images location camera microphone notifications"},
        {"ℹ","About","Version, updates, help",
         "about version update check crash log help developer github"}
    };
    // Group header shown before the category at that index (null = same group)
    private static final String[] SETTINGS_GROUPS = {
        "Browser", null, null,
        "You & autofill",
        "Privacy & security",
        "About"
    };

    private static final int[] SETTINGS_IDS = {1, 4, 6, 0, 2, 8};
    private String catTitle(int sec) {
        for (int i = 0; i < SETTINGS_IDS.length; i++)
            if (SETTINGS_IDS[i] == sec) return SETTINGS_CATS[i][0] + " " + t(SETTINGS_CATS[i][1]);
        return t("⚙ Settings");
    }
    private void showSettings() { try { showSettingsInner(); } catch (Throwable e) { toast("Error: " + e.getClass().getSimpleName()); } }
    private void showSettingsInner() {
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setBackgroundColor(bg());
        sv.addView(lay);
        AlertDialog dlg = new AlertDialog.Builder(this).setTitle(t("⚙ Settings")).setView(sv)
            .setPositiveButton(t("Done"), null).create();
        String[] summaries = {
            searchEngine + " • " + (homepage.isEmpty() ? "Soft Browser home" : homepage),
            themeLabel() + (webDark ? " • Web dark on" : " • Web dark off"),
            downloadAsk ? "Ask where to save" : "Downloads folder",
            store.active() == null ? "Auto profile (form fill করলেই তৈরি হবে)"
                : "Active: " + store.active().name,
            (adBlock ? "Ad-block on" : "Ad-block off") + " • Cookies: " + cookieMode,
            "Soft Browser " + currentVersionName()
        };
        // Search box: finds categories by name and by the deep
        // setting names inside them (Chrome/Brave style).
        EditText search = new EditText(this);
        search.setHint(t("Search settings"));
        search.setSingleLine(true);
        search.setTextSize(14);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.setMargins(dp(16), dp(12), dp(16), dp(4));
        lay.addView(search, slp);
        final java.util.List<View> catRows = new java.util.ArrayList<>();
        final java.util.List<View> groupHeads = new java.util.ArrayList<>();
        final java.util.List<Integer> groupOf = new java.util.ArrayList<>();
        int curGroup = -1;
        int[] catColors = {0xFF0284C7, 0xFFDB2777, 0xFF059669,
            0xFF7C3AED, 0xFF16A34A, 0xFF475569};
        for (int i = 0; i < SETTINGS_CATS.length; i++) {
            final int sec = i;
            if (SETTINGS_GROUPS[i] != null) {
                curGroup++;
                TextView head = secHead(SETTINGS_GROUPS[i]);
                lay.addView(head);
                groupHeads.add(head);
            }
            groupOf.add(curGroup);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(13), dp(12), dp(13));
            TextView ic = iconChip(SETTINGS_CATS[i][0], catColors[i % catColors.length]);
            ic.setTextSize(18);
            row.addView(ic);
            LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
            texts.setClickable(false); texts.setFocusable(false);
            texts.addView(rowText(SETTINGS_CATS[i][1], 15, fg()));
            texts.addView(rowText(summaries[i], 11, muted()));
            row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(rowText("›", 20, muted()));
            makeRowTappable(row, () -> { dlg.dismiss(); showSettingsSection(SETTINGS_IDS[sec]); });
            lay.addView(row);
            catRows.add(row);
            if (i < SETTINGS_CATS.length - 1 && SETTINGS_GROUPS[i + 1] == null) {
                View div = new View(this);
                div.setBackgroundColor(softLine());
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, dp(1));
                dlp.leftMargin = dp(64);
                lay.addView(div, dlp);
                catRows.add(div);
                groupOf.add(curGroup);
            }
        }
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) {
                String q = c == null ? "" : c.toString().trim().toLowerCase(Locale.ROOT);
                boolean[] groupVisible = new boolean[groupHeads.size()];
                int rowIdx = 0;
                for (int i = 0; i < SETTINGS_CATS.length; i++) {
                    String hay = (SETTINGS_CATS[i][1] + " " + SETTINGS_CATS[i][2] + " "
                        + SETTINGS_CATS[i][3] + " " + t(SETTINGS_CATS[i][1]))
                        .toLowerCase(Locale.ROOT);
                    boolean show = q.isEmpty() || hay.contains(q);
                    catRows.get(rowIdx++).setVisibility(show ? View.VISIBLE : View.GONE);
                    if (show) groupVisible[groupOf.get(rowIdx - 1)] = true;
                    if (i < SETTINGS_CATS.length - 1 && SETTINGS_GROUPS[i + 1] == null)
                        catRows.get(rowIdx++).setVisibility(show ? View.VISIBLE : View.GONE);
                }
                for (int g = 0; g < groupHeads.size(); g++)
                    groupHeads.get(g).setVisibility(groupVisible[g] ? View.VISIBLE : View.GONE);
            }
            @Override public void afterTextChanged(android.text.Editable e) {}
        });
        dlg.show();
    }

    private void showSettingsSection(final int sec) {
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setBackgroundColor(bg());
        sv.addView(lay);
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(catTitle(sec)).setView(sv)
            .setNeutralButton(t("‹ Settings"), (d, i) -> showSettings())
            .setPositiveButton(t("Done"), null).create();
        switch (sec) {
            case 0: {
        lay.addView(secHead("Profile"));
        choiceRow(lay, "Profiles", store.active() == null ? "Auto (form fill করলেই তৈরি হবে)"
            : "Active: " + store.active().name + " — switch/rename/edit/delete",
            () -> showProfileSelector(false));
        choiceRow(lay, "Saved logins", "Username/password per site (this device only)",
            this::showSavedLogins);
        lay.addView(secHead("Photo & signature"));
        choiceRow(lay, "Photo & signature", store.active() == null ? "প্রোফাইল তৈরি হলে এখানে ছবি/স্বাক্ষর বসবে"
            : variantSummary(store.active())
               + " — exact সাইজ অটো ফিল, রিসাইজ হয় না",
            () -> { if (store.active() != null) showImageVariants();
                    else toast("আগে ফর্ম ফিলাপে প্রোফাইল তৈরি হবে, বা Profiles থেকে বানাও"); });
        switchRow(lay, "Auto-resize photo/signature",
            "ON = exact না থাকলে অটো রিসাইজ করে সেভ হবে (default) • OFF = exact সাইজের ফাইলই লাগবে",
            autoResizeImg, v -> {
            autoResizeImg = v; prefs.edit().putBoolean("autoresizeimg", v).apply(); });
        lay.addView(secHead("Backup / restore"));
        choiceRow(lay, "Export profile (backup)", "Save profiles to a file on device",
            this::exportProfile);
        choiceRow(lay, "Import / restore profile", "Restore profiles from a backup file",
            this::importProfile);

break; }
            case 1: {
        lay.addView(secHead("General"));
        switchRow(lay, "Desktop mode", "Desktop site দেখাও / Show desktop sites",
            desktop, v -> {
            desktop = v; uaMode = v ? "desktop" : "mobile";
            prefs.edit().putBoolean("desktop", v).putString("uamode", uaMode).apply();
            applyToTabs(this::applyUa); web().reload(); });
        choiceRow(lay, "Search engine", searchEngine, () ->
            pick("Search engine", new String[]{"Google","Bing","DuckDuckGo"},
                "bing".equals(searchEngine) ? 1 : "duck".equals(searchEngine) ? 2 : 0, j -> {
                    searchEngine = new String[]{"google","bing","duck"}[j];
                    prefs.edit().putString("engine", searchEngine).apply(); dlg.dismiss(); showSettingsSection(sec);
                }));
        choiceRow(lay, "Homepage", homepage.isEmpty() ? "Soft Browser home" : homepage, () -> {
            EditText e = new EditText(this); e.setText(homepage);
            e.setHint(t("https://example.com (খালি = default home)"));
            new AlertDialog.Builder(this).setTitle(t("Homepage")).setView(e)
                .setPositiveButton(t("Save"), (d2, j) -> {
                    homepage = e.getText().toString().trim();
                    prefs.edit().putString("homepage", homepage).apply();
                    dlg.dismiss(); showSettingsSection(sec);
                }).setNegativeButton(t("Cancel"), null).show();
        });
        choiceRow(lay, "Default browser", "Make Soft Browser the default browser app", () -> {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    android.app.role.RoleManager rm = (android.app.role.RoleManager) getSystemService(ROLE_SERVICE);
                    if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_BROWSER)
                            && !rm.isRoleHeld(android.app.role.RoleManager.ROLE_BROWSER)) {
                        startActivityForResult(rm.createRequestRoleIntent(
                            android.app.role.RoleManager.ROLE_BROWSER), REQ_PERM); return;
                    }
                }
                startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
            } catch (Exception e) { toast("Open Android Settings > Apps > Default apps"); }
        });
        lay.addView(secHead("Language"));
        choiceRow(lay, "App language", bn() ? "বাংলা" : "English", () ->
            pick("App language", new String[]{"বাংলা","English"}, bn() ? 0 : 1, j -> {
                    appLang = j == 0 ? "bn" : "en";
                    prefs.edit().putString("applang", appLang)
                        .putString("help_lang", appLang).apply();
                    dlg.dismiss(); saveTabsState(true); recreate();
                }));
        lay.addView(secHead("Tabs & startup"));
        switchRow(lay, "Restore tabs", "Reopen tabs on restart", restoreTabs, v -> {
            restoreTabs = v; prefs.edit().putBoolean("restore", v).apply();
            if (!v) prefs.edit().remove("tabs").apply(); });
        lay.addView(secHead("Exit"));
        switchRow(lay, "Confirm on exit", "Ask before closing", exitConfirm, v -> {
            exitConfirm = v; prefs.edit().putBoolean("exitconfirm", v).apply(); });


                        break; }
            case 2: {
        lay.addView(secHead("Shields"));
        switchRow(lay, "Ad-block", "Block ad hosts", adBlock, v -> {
            adBlock = v; prefs.edit().putBoolean("adblock", v).apply(); web().reload(); });
        switchRow(lay, "Tracker blocking", "Block analytics/tracker hosts", trackerBlock, v -> {
            trackerBlock = v; prefs.edit().putBoolean("trackerblock", v).apply(); web().reload(); });
        switchRow(lay, "Pop-up / popunder blocker", "Block windows sites open without your tap",
            popupBlock, v -> {
            popupBlock = v; prefs.edit().putBoolean("popupblock", v).apply();
            applyToTabs(w -> w.getSettings().setJavaScriptCanOpenWindowsAutomatically(!v)); });
        lay.addView(secHead("Privacy"));
        choiceRow(lay, "Cookies", "allow".equals(cookieMode) ? "Allow all"
            : "thirdparty".equals(cookieMode) ? "Block third-party" : "Block all", () ->
            pick("Cookies", new String[]{"Allow all","Block third-party","Block all"},
                "allow".equals(cookieMode) ? 0 : "thirdparty".equals(cookieMode) ? 1 : 2, j -> {
                    cookieMode = new String[]{"allow","thirdparty","block"}[j];
                    cookiesOn = !"block".equals(cookieMode);
                    prefs.edit().putString("cookiemode", cookieMode).putBoolean("cookies", cookiesOn).apply();
                    CookieManager.getInstance().setAcceptCookie(cookiesOn);
                    if (!cookiesOn) CookieManager.getInstance().removeAllCookies(null);
                    applyToTabs(w -> CookieManager.getInstance()
                        .setAcceptThirdPartyCookies(w, "allow".equals(cookieMode)));
                    web().reload(); dlg.dismiss(); showSettingsSection(sec);
                }));
        choiceRow(lay, "Clear browsing data", "History, cache, cookies, form data — by time range",
            this::clearBrowsingData);
        lay.addView(secHead("Security"));
        switchRow(lay, "HTTPS upgrade", "Always upgrade http:// to https://", httpsUpgrade, v -> {
            httpsUpgrade = v; prefs.edit().putBoolean("httpsupgrade", v).apply(); });
        switchRow(lay, "Safe Browsing", "WebView safe-browsing checks", safeBrowsing, v -> {
            safeBrowsing = v; prefs.edit().putBoolean("safebrowsing", v).apply();
            applyToTabs(w -> { if (Build.VERSION.SDK_INT >= 26)
                w.getSettings().setSafeBrowsingEnabled(v); }); });
        lay.addView(secHead("Site permissions"));
        switchRow(lay, "JavaScript", "Allow sites to run JavaScript", jsOn, v -> {
            jsOn = v; prefs.edit().putBoolean("js", v).apply();
            applyToTabs(w -> w.getSettings().setJavaScriptEnabled(v)); web().reload(); });
        switchRow(lay, "Images", "Load images on pages", imagesOn, v -> {
            imagesOn = v; prefs.edit().putBoolean("images", v).apply();
            applyToTabs(w -> { w.getSettings().setLoadsImagesAutomatically(v);
                w.getSettings().setBlockNetworkImage(!v); }); web().reload(); });
        choiceRow(lay, "Location", locationMode, () ->
            pick("Location", new String[]{"Ask","Allow","Block"},
                "allow".equals(locationMode) ? 1 : "block".equals(locationMode) ? 2 : 0, j -> {
                    locationMode = new String[]{"ask","allow","block"}[j];
                    prefs.edit().putString("locationmode", locationMode).apply();
                    dlg.dismiss(); showSettingsSection(sec);
                }));
        choiceRow(lay, "Camera & microphone", cameraMicMode, () ->
            pick("Camera & microphone", new String[]{"Ask","Allow","Block"},
                "allow".equals(cameraMicMode) ? 1 : "block".equals(cameraMicMode) ? 2 : 0, j -> {
                    cameraMicMode = new String[]{"ask","allow","block"}[j];
                    prefs.edit().putString("cameramicmode", cameraMicMode).apply();
                    dlg.dismiss(); showSettingsSection(sec);
                }));
        choiceRow(lay, "Notifications", notifMode + " (Android app permission)", () ->
            pick("Notifications", new String[]{"Ask","Allow","Block"},
                "allow".equals(notifMode) ? 1 : "block".equals(notifMode) ? 2 : 0, j -> {
                    notifMode = new String[]{"ask","allow","block"}[j];
                    prefs.edit().putString("notifmode", notifMode).apply();
                    if ("allow".equals(notifMode) && Build.VERSION.SDK_INT >= 33)
                        ensurePerm(android.Manifest.permission.POST_NOTIFICATIONS);
                    dlg.dismiss(); showSettingsSection(sec);
                }));
                        break; }
            case 4: {
        lay.addView(secHead("Theme"));
        choiceRow(lay, "Theme", themeLabel() + " — Light / Dark / System", () ->
            pick("Theme", new String[]{"Light","Dark","System"},
                "light".equals(themeMode) ? 0 : "dark".equals(themeMode) ? 1 : 2, j -> {
                    themeMode = new String[]{"light","dark","system"}[j];
                    prefs.edit().putString("thememode", themeMode)
                        .putBoolean("dark", "dark".equals(themeMode)).apply();
                    dlg.dismiss(); saveTabsState(true); recreate();
                }));
        switchRow(lay, "Web dark mode", "Force dark on web pages", webDark, v -> {
            webDark = v; prefs.edit().putBoolean("webdark", v).apply();
            applyToTabs(w -> { if (Build.VERSION.SDK_INT >= 29)
                w.getSettings().setForceDark(v ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF); });
            web().reload(); });
        lay.addView(secHead("Reading"));
        choiceRow(lay, "Text size", prefs.getInt("textZoom", 100) + "%", () -> zoomDialog());
        switchRow(lay, "Toolbar at bottom", "Address bar at the bottom (Chrome/Brave style)",
            toolbarBottom, v -> {
            toolbarBottom = v; prefs.edit().putBoolean("toolbarbottom", v).apply();
            dlg.dismiss(); recreate(); });
break; }
            case 6: {
        lay.addView(secHead("Saving"));
        switchRow(lay, "Ask where to save", "Choose the file location for each download",
            downloadAsk, v -> {
            downloadAsk = v; prefs.edit().putBoolean("downloadask", v).apply(); });
        switchRow(lay, "Rename before download", "Download শুরুর আগে নাম বদলাও", downloadRename, v -> {
            downloadRename = v; prefs.edit().putBoolean("downloadrename", v).apply(); });
        choiceRow(lay, "📁 Open Downloads folder", "Device-এর Downloads folder খোলো", () -> {
            try { startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)); }
            catch (Exception e) { toast("Folder open failed"); }
        });
break; }
            case 8: {
        String wv = "";
        try { if (Build.VERSION.SDK_INT >= 26 && WebView.getCurrentWebViewPackage() != null)
            wv = " • WebView " + WebView.getCurrentWebViewPackage().versionName; } catch (Exception ignored) {}
        choiceRow(lay, "Soft Browser " + currentVersionName(), "WebView browser" + wv, null);
        lay.addView(secHead("Developer"));
        choiceRow(lay, "👨‍💻 Developer", "Razibul Islam", null);
        choiceRow(lay, "🐙 GitHub", "github.com/softstudiobd/SoftBrowser", () -> loadUrl("https://github.com/softstudiobd/SoftBrowser"));
        lay.addView(secHead("Updates"));
        if (!BuildConfig.SELF_UPDATE) {
            choiceRow(lay, "Updates",
                "F-Droid থেকে আপডেট আসবে / Updates are delivered by F-Droid", null);
        } else {
        choiceRow(lay, "Check for updates",
            "New version থাকলে জানাবে / Checks GitHub for a new version",
            () -> checkForUpdates(true));
        switchRow(lay, "Auto-check update",
            "Net এলেই নিজে check করবে / Checks automatically when online",
            prefs.getBoolean("update_auto", true), v -> {
            prefs.edit().putBoolean("update_auto", v).apply();
            if (v) checkForUpdates(false); });
        }
        choiceRow(lay, "🧾 Crash log", "Last crash log dekho / copy / share", () -> showCrashLog(false));
        lay.addView(secHead("Help"));
        choiceRow(lay, "❓ Help / ব্যবহার বিধি",
            "সব ফিচার ও সেটিংসের গাইড (বাংলা / English)", () -> showHelp());
                break; }
        }
        dlg.show();
    }

    private void clearBrowsingData() {
        String[] ranges = {"Last hour", "Last 24 hours", "Last 7 days", "All time"};
        String[] kinds = {"Browsing history", "Cached images & files", "Cookies & site data", "Form data"};
        boolean[] checked = {true, true, true, false};
        new AlertDialog.Builder(this).setTitle(t("Clear browsing data"))
            .setMultiChoiceItems(kinds, checked, (d, i, c) -> checked[i] = c)
            .setPositiveButton(t("Clear"), (d, i) ->
                new AlertDialog.Builder(this).setTitle(t("Time range"))
                    .setItems(ranges, (d2, j) -> {
                        long span = new long[]{3600_000L, 86400_000L, 7 * 86400_000L, Long.MAX_VALUE}[j];
                        if (checked[0]) {
                            long cutoff = System.currentTimeMillis() - span;
                            List<String[]> l = getList("history");
                            l.removeIf(h -> {
                                long ts = 0;
                                try { ts = Long.parseLong(h.length > 3 ? h[3] : "0"); } catch (Exception ignored) {}
                                return ts == 0 || ts >= cutoff;
                            });
                            putList("history", l);
                            applyToTabs(WebView::clearHistory);
                        }
                        if (checked[1]) applyToTabs(w -> w.clearCache(true));
                        if (checked[2]) {
                            CookieManager.getInstance().removeAllCookies(null);
                            WebStorage.getInstance().deleteAllData();
                        }
                        if (checked[3]) applyToTabs(WebView::clearFormData);
                        toast("Cleared ✓");
                    }).show())
            .setNegativeButton(t("Cancel"), null).show();
    }

    private void downloadsList() {
        try {
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            Cursor c = dm.query(new DownloadManager.Query());
            List<String> names = new ArrayList<>(); final List<Long> ids = new ArrayList<>();
            if (c != null) {
                while (c.moveToNext()) {
                    String title = c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE));
                    int st = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    String stTxt = st == DownloadManager.STATUS_SUCCESSFUL ? "✓ Done"
                        : st == DownloadManager.STATUS_RUNNING ? "⬇ Running"
                        : st == DownloadManager.STATUS_FAILED ? "✕ Failed" : "…";
                    names.add(stTxt + "  " + title);
                    ids.add(c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)));
                }
                c.close();
            }
            if (names.isEmpty()) { toast("No downloads"); return; }
            new AlertDialog.Builder(this).setTitle(t("⬇ Downloads"))
                .setItems(names.toArray(new String[0]), (d, i) -> {
                    Uri uri = dm.getUriForDownloadedFile(ids.get(i));
                    if (uri != null)
                        openDownloaded(uri, dm.getMimeTypeForDownloadedFile(ids.get(i)));
                    else toast("File not ready yet");
                })
                .setNeutralButton(t("Clear list"), (d, i) -> {
                    for (long id : ids) dm.remove(id);
                    toast("Downloads cleared");
                }).show();
        } catch (Exception e) { toast("Downloads list failed"); }
    }

    private void screenshot() {
        try {
            WebView w = web();
            Bitmap bmp = Bitmap.createBitmap(Math.max(1, w.getWidth()), Math.max(1, w.getHeight()), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            w.draw(canvas);
            String name = "SoftBrowser_" + System.currentTimeMillis() + ".png";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                v.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SoftBrowser");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                OutputStream o = getContentResolver().openOutputStream(uri);
                bmp.compress(Bitmap.CompressFormat.PNG, 100, o); o.close();
            } else {
                File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "SoftBrowser");
                dir.mkdirs();
                File f = new File(dir, name);
                FileOutputStream o = new FileOutputStream(f);
                bmp.compress(Bitmap.CompressFormat.PNG, 100, o); o.close();
            }
            toast("📸 Saved: Pictures/SoftBrowser/" + name);
        } catch (Exception e) { toast("Screenshot failed"); }
    }

    // ---------- Offline Image Tools ----------
    // Select a picture, change ONLY its resolution (direct scale to
    // exact W×H — NO crop, NO border, NO padding, NO background
    // fill; the full original picture stays same-to-same), set a
    // custom max file size, then download / save to profile / share.
    // Fully offline.
    private String copyPickedToCache(Uri uri) {
        try {
            String mime = getContentResolver().getType(uri);
            if (mime == null || !mime.startsWith("image/")) return "";
            String ext = mime.contains("png") ? "png" : "jpg";
            File out = new File(getCacheDir(), "imgtool_src." + ext);
            InputStream in = getContentResolver().openInputStream(uri);
            FileOutputStream o = new FileOutputStream(out);
            byte[] b = new byte[16384]; int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
            in.close(); o.close();
            return imageDims(out.getAbsolutePath()) == null ? "" : out.getAbsolutePath();
        } catch (Exception e) { return ""; }
    }
    private String fmtSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.ROOT, "%.2f MB", bytes / 1048576.0);
    }
    private Bitmap decodeForTool(String path, int tw, int th) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            int sample = 1;
            while (o.outWidth / (sample * 2) >= Math.max(1, tw)
                    && o.outHeight / (sample * 2) >= Math.max(1, th)) sample *= 2;
            o.inJustDecodeBounds = false; o.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeFile(path, o);
            if (bmp == null) return null;
            try {
                android.media.ExifInterface ex = new android.media.ExifInterface(path);
                int ori = ex.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
                int deg = ori == android.media.ExifInterface.ORIENTATION_ROTATE_90 ? 90
                    : ori == android.media.ExifInterface.ORIENTATION_ROTATE_180 ? 180
                    : ori == android.media.ExifInterface.ORIENTATION_ROTATE_270 ? 270 : 0;
                if (deg != 0) {
                    Matrix mx = new Matrix(); mx.postRotate(deg);
                    bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), mx, true);
                }
            } catch (Exception ignored) {}
            return bmp;
        } catch (Throwable e) { return null; }
    }
    // Generate resized bytes: direct scale, no crop/border/padding.
    // Returns null on failure; sets toolLastInfo with result text.
    private String toolLastInfo = "";
    private byte[] toolOutputBytes() {
        try {
            if (toolSrcPath.isEmpty() || !new File(toolSrcPath).exists()) {
                toast("আগে ছবি সিলেক্ট করো"); return null;
            }
            if (toolW < 1 || toolH < 1 || toolW > 10000 || toolH > 10000) {
                toast("সঠিক Width × Height দাও (1–10000)"); return null;
            }
            Bitmap src = decodeForTool(toolSrcPath, toolW, toolH);
            if (src == null) { toast("ছবি পড়া গেল না"); return null; }
            Bitmap out = exactScale(src, toolW, toolH, !"png".equals(toolFormat));
            long maxBytes = toolMax <= 0 ? 0
                : (long) (toolMax * ("MB".equals(toolUnit) ? 1048576.0 : 1024.0));
            byte[] bytes;
            if ("png".equals(toolFormat)) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                out.compress(Bitmap.CompressFormat.PNG, 100, bos);
                bytes = bos.toByteArray();
            } else {
                bytes = null;
                for (int q = toolQuality; q >= 5; q -= 5) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    out.compress(Bitmap.CompressFormat.JPEG, q, bos);
                    bytes = bos.toByteArray();
                    if (maxBytes <= 0 || bytes.length <= maxBytes) break;
                }
            }
            toolLastInfo = toolW + "×" + toolH + " • " + toolFormat.toUpperCase(Locale.ROOT)
                + " • " + fmtSize(bytes.length)
                + (maxBytes > 0 && bytes.length > maxBytes
                    ? " ⚠ max " + fmtSize(maxBytes) + "-এর নিচে নামানো গেল না (সাইজ/ফরম্যাট বদলাও)" : " ✓");
            return bytes;
        } catch (Exception e) { toast("Resize failed"); return null; }
    }
    private Uri saveBytesToPictures(byte[] bytes, String name) {
        try {
            String mime = "png".equals(toolFormat) ? "image/png" : "image/jpeg";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                v.put(MediaStore.Images.Media.MIME_TYPE, mime);
                v.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/SoftBrowser");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return null;
                OutputStream o = getContentResolver().openOutputStream(uri);
                o.write(bytes); o.close();
                return uri;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), "SoftBrowser");
            dir.mkdirs();
            File f = new File(dir, name);
            FileOutputStream o = new FileOutputStream(f);
            o.write(bytes); o.close();
            ContentValues v = new ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            v.put(MediaStore.Images.Media.MIME_TYPE, mime);
            v.put(MediaStore.Images.Media.DATA, f.getAbsolutePath());
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            return uri != null ? uri : Uri.fromFile(f);
        } catch (Exception e) { return null; }
    }
    private void showZoomView(Bitmap bmp, String title) {
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(bmp);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setAdjustViewBounds(true);
        iv.setBackgroundColor(bg());
        final float[] scale = {1f};
        android.view.ScaleGestureDetector sgd = new android.view.ScaleGestureDetector(this,
            new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(android.view.ScaleGestureDetector d) {
                    scale[0] = Math.max(1f, Math.min(6f, scale[0] * d.getScaleFactor()));
                    iv.setScaleX(scale[0]); iv.setScaleY(scale[0]);
                    return true;
                }
            });
        iv.setOnTouchListener((v, e) -> { sgd.onTouchEvent(e); return true; });
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setBackgroundColor(bg());
        // Height matches image aspect at dialog width: no top/bottom bars.
        int vw = (int) (getResources().getDisplayMetrics().widthPixels * 0.92);
        int vh = bmp.getWidth() > 0 ? Math.round(vw * (float) bmp.getHeight() / bmp.getWidth()) : dp(300);
        vh = Math.max(dp(80), Math.min(vh, (int) (getResources().getDisplayMetrics().heightPixels * 0.7)));
        lay.addView(iv, new LinearLayout.LayoutParams(-1, vh));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button zin = new Button(this); zin.setText(t("＋ Zoom"));
        zin.setOnClickListener(v -> { scale[0] = Math.min(6f, scale[0] * 1.3f);
            iv.setScaleX(scale[0]); iv.setScaleY(scale[0]); });
        Button zout = new Button(this); zout.setText(t("－ Zoom"));
        zout.setOnClickListener(v -> { scale[0] = Math.max(1f, scale[0] / 1.3f);
            iv.setScaleX(scale[0]); iv.setScaleY(scale[0]); });
        row.addView(zin, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(zout, new LinearLayout.LayoutParams(0, -2, 1));
        lay.addView(row);
        new AlertDialog.Builder(this).setTitle(title).setView(lay)
            .setPositiveButton(t("Close"), null).show();
    }
    private void showImageTools() { try { showImageToolsInner(); } catch (Throwable e) { toast("Error: " + e.getClass().getSimpleName()); } }
    private void showImageToolsInner() {
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(16), dp(10), dp(16), dp(10));
        lay.setBackgroundColor(bg());
        sv.addView(lay);

        TextView note = new TextView(this);
        note.setText(t("ছবি যেমন আছে তেমনই থাকবে — crop হবে না, border/padding যোগ হবে না। শুধু resolution বদলাবে। Offline কাজ করে।"));
        note.setTextSize(12); note.setTextColor(muted());
        lay.addView(note);

        ImageView preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setAdjustViewBounds(true);
        preview.setMaxHeight(dp(320));
        preview.setBackgroundColor(bg());
        lay.addView(preview, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setTextSize(13); info.setTextColor(fg()); info.setPadding(0, dp(8), 0, dp(4));
        lay.addView(info);
        if (!toolSrcPath.isEmpty() && new File(toolSrcPath).exists()) {
            int[] d = imageDims(toolSrcPath);
            Bitmap bmp = decodeForTool(toolSrcPath, 800, 800);
            if (bmp != null) preview.setImageBitmap(bmp);
            info.setText("Original: " + (d == null ? "?" : d[0] + "×" + d[1])
                + " • " + fmtSize(new File(toolSrcPath).length())
                + "  (ছবিতে ট্যাপ করলে বড় করে দেখা যাবে)");
            preview.setOnClickListener(v -> {
                Bitmap full = decodeForTool(toolSrcPath, 1600, 1600);
                if (full != null) showZoomView(full, "🖼 " + (d == null ? "" : d[0] + "×" + d[1]));
            });
        } else info.setText(t("কোনো ছবি সিলেক্ট করা নেই"));

        final AlertDialog[] dlgRef = new AlertDialog[1];
        Button pickBtn = new Button(this);
        pickBtn.setText(t("🖼 Device থেকে ছবি সিলেক্ট করো"));
        pickBtn.setOnClickListener(v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            pickImage(REQ_IMG_TOOL);
        });
        lay.addView(pickBtn);

        // Width x Height
        TextView whLabel = new TextView(this);
        whLabel.setText(t("Resolution (pixel) — Width × Height"));
        whLabel.setTextSize(13); whLabel.setTextColor(fg()); whLabel.setPadding(0, dp(12), 0, dp(2));
        lay.addView(whLabel);
        LinearLayout whRow = new LinearLayout(this);
        whRow.setOrientation(LinearLayout.HORIZONTAL); whRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText wEt = new EditText(this);
        wEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        wEt.setText(String.valueOf(toolW)); wEt.setHint(t("Width"));
        TextView xTv = new TextView(this); xTv.setText(t(" × ")); xTv.setTextSize(16); xTv.setTextColor(fg());
        EditText hEt = new EditText(this);
        hEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        hEt.setText(String.valueOf(toolH)); hEt.setHint(t("Height"));
        whRow.addView(wEt, new LinearLayout.LayoutParams(0, -2, 1));
        whRow.addView(xTv);
        whRow.addView(hEt, new LinearLayout.LayoutParams(0, -2, 1));
        lay.addView(whRow);

        // Preset chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        String[][] presets = {{"300×300","300","300"},{"600×600","600","600"},
            {"300×80 ✍","300","80"},{"600×160 ✍","600","160"},
            {"Passport 413×531","413","531"},{"240×240","240","240"},
            {"120×120","120","120"},{"1000×1000","1000","1000"}};
        for (String[] p : presets) {
            Button chip = new Button(this); chip.setText(p[0]); chip.setTextSize(12);
            chip.setOnClickListener(v -> { wEt.setText(p[1]); hEt.setText(p[2]); });
            chips.addView(chip);
        }
        hsv.addView(chips);
        lay.addView(hsv);

        // Max file size
        TextView maxLabel = new TextView(this);
        maxLabel.setText(t("Max file size (এর নিচে compress হবে, 0 = limit নেই)"));
        maxLabel.setTextSize(13); maxLabel.setTextColor(fg()); maxLabel.setPadding(0, dp(12), 0, dp(2));
        lay.addView(maxLabel);
        LinearLayout maxRow = new LinearLayout(this);
        maxRow.setOrientation(LinearLayout.HORIZONTAL); maxRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText maxEt = new EditText(this);
        maxEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
            | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        maxEt.setText(toolMax <= 0 ? "" : (toolMax == Math.floor(toolMax)
            ? String.valueOf((long) toolMax) : String.valueOf(toolMax)));
        maxEt.setHint(t("যেমন 100"));
        Button unitBtn = new Button(this); unitBtn.setText(toolUnit);
        unitBtn.setOnClickListener(v -> {
            toolUnit = "KB".equals(toolUnit) ? "MB" : "KB";
            unitBtn.setText(toolUnit);
        });
        maxRow.addView(maxEt, new LinearLayout.LayoutParams(0, -2, 1));
        maxRow.addView(unitBtn);
        lay.addView(maxRow);
        HorizontalScrollView hsv2 = new HorizontalScrollView(this);
        LinearLayout chips2 = new LinearLayout(this);
        chips2.setOrientation(LinearLayout.HORIZONTAL);
        String[][] maxPresets = {{"No limit","","KB"},{"20 KB","20","KB"},{"50 KB","50","KB"},
            {"100 KB","100","KB"},{"200 KB","200","KB"},{"500 KB","500","KB"},{"1 MB","1","MB"}};
        for (String[] p : maxPresets) {
            Button chip = new Button(this); chip.setText(p[0]); chip.setTextSize(12);
            chip.setOnClickListener(v -> { maxEt.setText(p[1]); toolUnit = p[2]; unitBtn.setText(p[2]); });
            chips2.addView(chip);
        }
        hsv2.addView(chips2);
        lay.addView(hsv2);

        // Format + quality
        LinearLayout fmtRow = new LinearLayout(this);
        fmtRow.setOrientation(LinearLayout.HORIZONTAL); fmtRow.setGravity(Gravity.CENTER_VERTICAL);
        fmtRow.setPadding(0, dp(10), 0, 0);
        TextView fmtLabel = new TextView(this);
        fmtLabel.setText(t("Format:  ")); fmtLabel.setTextSize(13); fmtLabel.setTextColor(fg());
        Button jpgBtn = new Button(this); jpgBtn.setText(t("JPG"));
        Button pngBtn = new Button(this); pngBtn.setText(t("PNG"));
        Runnable fmtUi = () -> {
            jpgBtn.setAlpha("jpg".equals(toolFormat) ? 1f : 0.45f);
            pngBtn.setAlpha("png".equals(toolFormat) ? 1f : 0.45f);
        };
        jpgBtn.setOnClickListener(v -> { toolFormat = "jpg"; fmtUi.run(); });
        pngBtn.setOnClickListener(v -> { toolFormat = "png"; fmtUi.run(); });
        fmtUi.run();
        fmtRow.addView(fmtLabel);
        fmtRow.addView(jpgBtn, new LinearLayout.LayoutParams(0, -2, 1));
        fmtRow.addView(pngBtn, new LinearLayout.LayoutParams(0, -2, 1));
        lay.addView(fmtRow);

        TextView qLabel = new TextView(this);
        qLabel.setText("JPG quality: " + toolQuality);
        qLabel.setTextSize(13); qLabel.setTextColor(fg()); qLabel.setPadding(0, dp(10), 0, 0);
        lay.addView(qLabel);
        SeekBar qBar = new SeekBar(this);
        qBar.setMax(90); qBar.setProgress(toolQuality - 10);
        qBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                toolQuality = p + 10; qLabel.setText("JPG quality: " + toolQuality);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        lay.addView(qBar);

        TextView result = new TextView(this);
        result.setTextSize(13); result.setTextColor(accent());
        result.setPadding(0, dp(10), 0, dp(4));
        lay.addView(result);

        Runnable readInputs = () -> {
            toolW = parseIntSafe(wEt.getText().toString());
            toolH = parseIntSafe(hEt.getText().toString());
            try { toolMax = Double.parseDouble(maxEt.getText().toString().trim()); }
            catch (Exception e) { toolMax = 0; }
        };

        Button previewBtn = new Button(this);
        previewBtn.setText(t("👁 Resize করে Preview দেখো"));
        previewBtn.setOnClickListener(v -> {
            readInputs.run();
            byte[] bytes = toolOutputBytes();
            if (bytes == null) return;
            result.setText("Result: " + toolLastInfo);
            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (bmp != null) showZoomView(bmp, "Result " + toolLastInfo);
        });
        lay.addView(previewBtn);

        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        Button dlBtn = new Button(this); dlBtn.setText(t("⬇ Download"));
        dlBtn.setOnClickListener(v -> {
            readInputs.run();
            byte[] bytes = toolOutputBytes();
            if (bytes == null) return;
            result.setText("Result: " + toolLastInfo);
            String name = "SoftBrowser_" + toolW + "x" + toolH + "_"
                + System.currentTimeMillis() + "." + toolFormat;
            Uri uri = saveBytesToPictures(bytes, name);
            toast(uri != null ? "⬇ Saved: Pictures/SoftBrowser/" + name : "Save failed");
        });
        Button shareBtn = new Button(this); shareBtn.setText(t("↗ Share"));
        shareBtn.setOnClickListener(v -> {
            readInputs.run();
            byte[] bytes = toolOutputBytes();
            if (bytes == null) return;
            result.setText("Result: " + toolLastInfo);
            String name = "SoftBrowser_" + toolW + "x" + toolH + "_"
                + System.currentTimeMillis() + "." + toolFormat;
            Uri uri = saveBytesToPictures(bytes, name);
            if (uri == null) { toast("Share failed"); return; }
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("png".equals(toolFormat) ? "image/png" : "image/jpeg");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try { startActivity(Intent.createChooser(i, "Share image")); }
            catch (Exception e) { toast("Share failed"); }
        });
        actRow.addView(dlBtn, new LinearLayout.LayoutParams(0, -2, 1));
        actRow.addView(shareBtn, new LinearLayout.LayoutParams(0, -2, 1));
        lay.addView(actRow);

        Button profBtn = new Button(this);
        profBtn.setText(t("👤 Save to profile"));
        profBtn.setOnClickListener(v -> {
            readInputs.run();
            byte[] bytes = toolOutputBytes();
            if (bytes == null) return;
            result.setText("Result: " + toolLastInfo);
            saveToolToProfile(bytes);
        });
        lay.addView(profBtn);

        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(t("🖼 Image tools (offline)")).setView(sv)
            .setPositiveButton(t("Close"), null).create();
        dlgRef[0] = dlg;
        dlg.show();
        if (dlg.getWindow() != null) {
            android.view.WindowManager.LayoutParams lp = dlg.getWindow().getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.96);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.92);
            dlg.getWindow().setAttributes(lp);
        }
    }
    // All profiles listed; whichever is selected gets the image,
    // as photo or signature variant at this exact resolution.
    private void saveToolToProfile(final byte[] bytes) {
        List<String> names = new ArrayList<>();
        for (ProfileStore.Profile p : store.profiles)
            names.add((p.id.equals(store.activeId) ? "● " : "○ ") + p.name);
        names.add(t("＋ New profile"));
        new AlertDialog.Builder(this)
            .setTitle(t("👤 কোন profile-এ সেভ হবে?"))
            .setItems(names.toArray(new String[0]), (d, i) -> {
                final ProfileStore.Profile p;
                if (i == store.profiles.size()) {
                    p = new ProfileStore.Profile("p" + System.currentTimeMillis(), "My Profile");
                    store.profiles.add(p);
                    if (store.activeId == null || store.activeId.isEmpty()) store.activeId = p.id;
                    store.save();
                } else p = store.profiles.get(i);
                new AlertDialog.Builder(this)
                    .setTitle(p.name + " — কিসে সেভ হবে?")
                    .setItems(new String[]{"🖼 Photo " + toolW + "×" + toolH,
                                           "✍ Signature " + toolW + "×" + toolH}, (d2, j) -> {
                        String kind = j == 1 ? "signature" : "photo";
                        try {
                            File dir = new File(getFilesDir(), "image_variants");
                            dir.mkdirs();
                            File f = new File(dir, kind + "_" + toolW + "x" + toolH
                                + "_" + System.currentTimeMillis() + "." + toolFormat);
                            FileOutputStream o = new FileOutputStream(f);
                            o.write(bytes); o.close();
                            int maxKB = toolMax <= 0 ? 0
                                : (int) Math.round(toolMax * ("MB".equals(toolUnit) ? 1024 : 1));
                            p.saveVariant(kind, toolW, toolH, maxKB, toolFormat,
                                f.getAbsolutePath());
                            if ("signature".equals(kind)) p.signaturePath = f.getAbsolutePath();
                            else p.photoPath = f.getAbsolutePath();
                            store.save();
                            toast("👤 " + p.name + " profile-এ "
                                + ("signature".equals(kind) ? "✍ Signature " : "🖼 Photo ")
                                + toolW + "×" + toolH + " সেভ ✓");
                        } catch (Exception e) { toast("Profile save failed"); }
                    }).show();
            }).show();
    }


    // ---------- Help / ব্যবহার বিধি (বাংলা default, English toggle) ----------
    private void showHelp() { try { showHelpInner(); } catch (Throwable e) { toast("Error: " + e.getClass().getSimpleName()); } }
    private void showHelpInner() {
        final String[] lang = {prefs.getString("help_lang", appLang)};
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg());
        // soft language toggle (বাংলা default)
        LinearLayout toggle = new LinearLayout(this);
        toggle.setOrientation(LinearLayout.HORIZONTAL);
        toggle.setPadding(dp(14), dp(12), dp(14), dp(4));
        Button bnBtn = new Button(this); bnBtn.setText(t("বাংলা"));
        Button enBtn = new Button(this); enBtn.setText(t("English"));
        for (Button b : new Button[]{bnBtn, enBtn}) {
            b.setTextSize(14); b.setAllCaps(false);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(42), 1);
            blp.rightMargin = dp(6); toggle.addView(b, blp);
        }
        root.addView(toggle);
        EditText search = new EditText(this);
        search.setSingleLine(true); search.setTextSize(13);
        search.setTextColor(fg()); search.setHintTextColor(muted());
        search.setLongClickable(true); search.setTextIsSelectable(true);
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(cardBg()); sbg.setCornerRadius(dp(14));
        sbg.setStroke(dp(1), softLine()); search.setBackground(sbg);
        search.setPadding(dp(14), dp(8), dp(14), dp(8));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.setMargins(dp(14), dp(6), dp(14), dp(2));
        root.addView(search, slp);
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(14), dp(8), dp(14), dp(20));
        sv.addView(lay);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        // category per topic index: {bn, en, color}
        final Object[][] cats = {
            {"👤 প্রোফাইল ও অটোফিল", "👤 Profile & autofill", 0xFF7C6BB0},
            {"👤 প্রোফাইল ও অটোফিল", "👤 Profile & autofill", 0xFF7C6BB0},
            {"👤 প্রোফাইল ও অটোফিল", "👤 Profile & autofill", 0xFF7C6BB0},
            {"👤 প্রোফাইল ও অটোফিল", "👤 Profile & autofill", 0xFF7C6BB0},
            {"🗂 ব্রাউজিং", "🗂 Browsing", 0xFF5B84C4},
            {"🛡 সুরক্ষা ও অ্যাড-ব্লক", "🛡 Protection & ad-block", 0xFF5E9C7B},
            {"⚙ সেটিংস", "⚙ Settings", 0xFF7A8699},
            {"⬇ প্রতিদিনের কাজ", "⬇ Everyday tools", 0xFFC29A5B},
            {"⬇ প্রতিদিনের কাজ", "⬇ Everyday tools", 0xFFC29A5B},
            {"🏠 হোম ও থিম", "🏠 Home & theme", 0xFF6FA8A0},
            {"🏠 হোম ও থিম", "🏠 Home & theme", 0xFF6FA8A0},
            {"🔄 আপডেট ও সাপোর্ট", "🔄 Updates & support", 0xFF8A7BB8},
            {"🔄 আপডেট ও সাপোর্ট", "🔄 Updates & support", 0xFF8A7BB8},
            {"🔒 প্রাইভেসি", "🔒 Privacy", 0xFF5E9C7B},
            {"📋 কপি ও পেস্ট", "📋 Copy & paste", 0xFFB07A9C},
        };
        Runnable render = () -> {
            boolean bn = "bn".equals(lang[0]);
            search.setHint(bn ? "🔍 গাইডে খুঁজুন…" : "🔍 Search the guide…");
            for (int i = 0; i < 2; i++) {
                Button b = i == 0 ? bnBtn : enBtn;
                boolean on = (i == 0) == bn;
                GradientDrawable d = new GradientDrawable();
                d.setColor(on ? soft(accent()) : cardBg());
                d.setCornerRadius(dp(14)); d.setStroke(dp(1), softLine());
                b.setBackground(d);
                b.setTextColor(on ? softInk(accent()) : muted());
                b.setTypeface(null, on ? android.graphics.Typeface.BOLD
                                       : android.graphics.Typeface.NORMAL);
            }
            String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
            lay.removeAllViews();
            // intro card
            TextView intro = selectable(new TextView(this));
            intro.setText(bn ? "Soft Browser-এর সব ফিচার টপিক অনুযায়ী সাজানো আছে। "
                    + "যেকোনো লেখা লং-প্রেস করে কপি করা যাবে।"
                : "Every Soft Browser feature, organized by topic. "
                    + "Long-press any text to copy it.");
            intro.setTextSize(12.5f); intro.setTextColor(muted());
            intro.setLineSpacing(0, 1.3f);
            GradientDrawable ibg = new GradientDrawable();
            ibg.setColor(soft(accent())); ibg.setCornerRadius(dp(14));
            intro.setBackground(ibg);
            intro.setPadding(dp(14), dp(10), dp(14), dp(10));
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
            ilp.bottomMargin = dp(6); lay.addView(intro, ilp);
            String[][] topics = helpTopics(bn);
            String lastCat = "";
            boolean any = false;
            for (int ti = 0; ti < topics.length; ti++) {
                String[] topic = topics[ti];
                if (!q.isEmpty() && !(topic[0] + topic[1]).toLowerCase(Locale.ROOT).contains(q))
                    continue;
                any = true;
                Object[] cat = cats[Math.min(ti, cats.length - 1)];
                String catName = (String) cat[bn ? 0 : 1];
                int catColor = (Integer) cat[2];
                if (!catName.equals(lastCat)) {
                    lastCat = catName;
                    LinearLayout ch = new LinearLayout(this);
                    ch.setOrientation(LinearLayout.HORIZONTAL);
                    ch.setGravity(Gravity.CENTER_VERTICAL);
                    ch.setPadding(dp(2), dp(16), dp(2), dp(6));
                    View bar = new View(this);
                    GradientDrawable bd = new GradientDrawable();
                    bd.setColor(softInk(catColor)); bd.setCornerRadius(dp(3));
                    bar.setBackground(bd);
                    ch.addView(bar, new LinearLayout.LayoutParams(dp(5), dp(20)));
                    TextView ct = selectable(new TextView(this));
                    ct.setText("  " + catName); ct.setTextSize(15);
                    ct.setTypeface(null, android.graphics.Typeface.BOLD);
                    ct.setTextColor(softInk(catColor));
                    ch.addView(ct);
                    lay.addView(ch);
                }
                // topic card with soft left stripe
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(cardBg()); cbg.setCornerRadius(dp(16));
                cbg.setStroke(dp(1), softLine());
                card.setBackground(cbg);
                View stripe = new View(this);
                GradientDrawable sd = new GradientDrawable();
                sd.setColor(soft(catColor));
                sd.setCornerRadii(new float[]{dp(16),dp(16),0,0,0,0,dp(16),dp(16)});
                stripe.setBackground(sd);
                card.addView(stripe, new LinearLayout.LayoutParams(dp(7), -1));
                LinearLayout body = new LinearLayout(this);
                body.setOrientation(LinearLayout.VERTICAL);
                body.setPadding(dp(12), dp(10), dp(12), dp(12));
                TextView h = selectable(new TextView(this));
                h.setText(topic[0]); h.setTextSize(14.5f);
                h.setTypeface(null, android.graphics.Typeface.BOLD);
                h.setTextColor(fg());
                h.setPadding(0, 0, 0, dp(5));
                body.addView(h);
                for (String line : topic[1].split("\n")) {
                    if (line.trim().isEmpty()) continue;
                    TextView b = selectable(new TextView(this));
                    b.setText(highlight(line, catColor));
                    b.setTextSize(13f); b.setTextColor(fg());
                    b.setLineSpacing(0, 1.35f);
                    b.setPadding(0, dp(1), 0, dp(1));
                    body.addView(b);
                }
                card.addView(body, new LinearLayout.LayoutParams(0, -2, 1));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
                clp.bottomMargin = dp(8);
                lay.addView(card, clp);
            }
            if (!any) {
                TextView none = new TextView(this);
                none.setText(bn ? "কিছু পাওয়া যায়নি।" : "Nothing found.");
                none.setTextColor(muted()); none.setTextSize(13);
                none.setPadding(dp(4), dp(16), dp(4), dp(4));
                lay.addView(none);
            }
            sv.scrollTo(0, 0);
        };
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) {}
            public void afterTextChanged(android.text.Editable e) { render.run(); }
        });
        bnBtn.setOnClickListener(v -> {
            lang[0] = "bn";
            prefs.edit().putString("help_lang", "bn").apply();
            render.run();
        });
        enBtn.setOnClickListener(v -> {
            lang[0] = "en";
            prefs.edit().putString("help_lang", "en").apply();
            render.run();
        });
        render.run();
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(t("❓ Help / ব্যবহার বিধি"))
            .setView(root)
            .setPositiveButton(t("Close"), null)
            .create();
        dlg.show();
        if (dlg.getWindow() != null) {
            android.view.WindowManager.LayoutParams lp = dlg.getWindow().getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.96);
            lp.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.92);
            dlg.getWindow().setAttributes(lp);
        }
    }
    /** Soft highlighter: quoted names / menu paths get a pastel mark. */
    private CharSequence highlight(String line, int color) {
        android.text.SpannableString sp = new android.text.SpannableString(line);
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("'[^']{1,40}'|Settings → [^•\n,;]+|Menu → [^•\n,;]+|মেনু → [^•\n,;]+")
            .matcher(line);
        while (m.find()) {
            sp.setSpan(new android.text.style.BackgroundColorSpan(soft(color)),
                m.start(), m.end(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sp.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                m.start(), m.end(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sp;
    }
    // Each topic: {heading, body}. bn=true Bangla, false English.
    private String[][] helpTopics(boolean bn) {
        if (bn) return new String[][]{
            {"👤 প্রোফাইল ও অটোফিল (অ্যাপের প্রধান ফিচার)",
             "• মেনুর সবার উপরে 👤 Profile — ট্যাপ করলে প্রোফাইলের তালিকা আসবে।\n"
             + "• প্রথমবার কোনো ওয়েবসাইটের ফর্ম পূরণ করলেই প্রোফাইল নিজে নিজে তৈরি হয়ে যাবে — হাতে কিছু বসাতে হবে না।\n"
             + "• এরপর যেকোনো ওয়েবসাইটে ফর্ম খুললেই তথ্য অটো বসে যাবে। উপরের ⚡ বাটনে ট্যাপ করলেও অটোফিল হবে।\n"
             + "• ফর্মে কিছু এডিট করে সাবমিট দিলে একই প্রোফাইলটাই আপডেট হবে — বারবার নতুন/ডুপ্লিকেট প্রোফাইল তৈরি হবে না। সর্বশেষ যা বসাবে সেটাই থাকবে।\n"
             + "• নতুন প্রোফাইল শুধু তুমি নিজে '＋ New profile' চাপলে বা ব্যাকআপ ইমপোর্ট করলেই তৈরি হবে।\n"
             + "• প্রোফাইলের উপর লং-প্রেস (চেপে ধরে রাখা) করলে History দেখা যাবে — কখন, কোন তথ্য, কতবার বদলেছে (আগের → নতুন)।\n"
             + "• একটা ঘরে একাধিক মান থাকলে (যেমন দুইটা মোবাইল নম্বর) অটোফিলের সময় কোনটা বসবে তা বেছে নিতে পারবে।\n"
             + "• ইউজারনেম-পাসওয়ার্ড: কোনো সাইটে লগইন করলে সেই সাইটের জন্য সেভ হয়ে যাবে, পরেরবার অটো বসবে। ক্যাপচা/OTP সেভ হয় না।"},
            {"🖼✍ ছবি, স্বাক্ষর ও রেজোলিউশন",
             "• প্রোফাইলে ছবি/স্বাক্ষর প্রতিটা রেজোলিউশন অনুযায়ী আলাদা করে সেভ থাকে (যেমন ছবি 300×300, 600×600; স্বাক্ষর 300×80)।\n"
             + "• সাইটে যে রেজোলিউশন লাগবে সেটা সেভ থাকলে আপলোডের ঘরে ট্যাপ করলেই অটো বসে যাবে।\n"
             + "• Auto-resize অন থাকলে (ডিফল্ট অন) exact সাইজ না থাকলে অ্যাপ নিজে সেই সাইজে বানিয়ে সেভ করে নেবে — পরেরবার অটো। ছবি কাটবে না, বর্ডার আসবে না, শুধু রেজোলিউশন বদলাবে।\n"
             + "• Settings → Autofill & profiles থেকে ছবি/স্বাক্ষর যোগ, দেখা ও ডিলিট করা যায়।"},
            {"🎛 Image tools (অফলাইন ছবি রিসাইজ)",
             "• মেনু → Image tools: ডিভাইস থেকে ছবি সিলেক্ট করে ভিউ করা, কাস্টম Width×Height পিক্সেল আর সর্বোচ্চ KB/MB সিলেক্ট করে রিসাইজ করা যায়।\n"
             + "• ছবি same-to-same থাকবে — কাটবে না, সাদা/কালো বার আসবে না, শুধু রেজোলিউশন বদলাবে।\n"
             + "• রিসাইজ করা ছবি ডাউনলোড, শেয়ার, অথবা প্রোফাইলের তালিকা থেকে যেকোনো প্রোফাইলে সেভ করা যায়। ইন্টারনেট ছাড়াই চলে।"},
            {"💾 প্রোফাইল ব্যাকআপ ও রিস্টোর",
             "• Settings → Autofill & profiles → Export backup: পুরো প্রোফাইল (তথ্য, ছবি, স্বাক্ষর, সেভ করা লগইন) একটা ফাইলে ডিভাইসে সেভ হবে।\n"
             + "• Import/restore: সেই ফাইল সিলেক্ট করলেই প্রোফাইল ফিরে আসবে (Merge = আগেরটার সাথে মিশবে, Replace = আগের সব বাদ দিয়ে নতুনটা)। একই প্রোফাইল আবার ইমপোর্ট করলে ডুপ্লিকেট হবে না, আগেরটাই আপডেট হবে।\n"
             + "• ফোন বদলালে বা অ্যাপ ডিলিট করলে ব্যাকআপ ফাইল দিয়েই সব ফেরত পাবে। ফাইলটা কারো সাথে শেয়ার করো না — তোমার সব তথ্য থাকে এতে।"},
            {"🗂 ট্যাব ও ইনকগনিটো",
             "• উপরের ▦ বাটনে সব ট্যাব কার্ড আকারে দেখা যাবে; মেনু থেকে New tab, Duplicate tab (একই পেজ আরেকটা ট্যাবে), Reopen closed tab (বন্ধ করা ট্যাব ফেরত), Close tab।\n"
             + "• Incognito tab: এই ট্যাবে হিস্ট্রি সেভ হয় না, প্রোফাইলে কিছু সেভ হয় না, ট্যাব বন্ধ করলে কুকি/ক্যাশ মুছে যায়।\n"
             + "• Tab groups দিয়ে ট্যাবগুলোকে দল বানিয়ে রাখা যায়। অ্যাপ আবার খুললে আগের ট্যাব ফিরে আসবে (Settings → Tabs & startup)।"},
            {"🛡 অ্যাড-ব্লক, Shields ও Advanced",
             "• মেনু → Shields: এই সাইটে কয়টা বিজ্ঞাপন/ট্র্যাকার ব্লক হয়েছে দেখা যাবে; কোনো সাইটে সমস্যা হলে Shields down করে সেই সাইটের জন্য বন্ধ রাখা যায় (whitelist)।\n"
             + "• Settings → Shields / Privacy: Ad-block, Tracker blocking, HTTPS upgrade (http কে https বানায়), Cookie banner hide, Pop-up blocker, Strict mode।\n"
             + "• Custom block rules: নিজে ডোমেইন/কীওয়ার্ড যোগ করে ব্লক করা যায়। Filter list URL দিলে বাইরের ব্লকলিস্ট আপডেট হয়।\n"
             + "• Advanced সেকশনে: Custom user-agent, Per-site settings (সাইট অনুযায়ী JS/ছবি/Desktop/Dark মনে থাকে), Data saver, Cache mode, WebRTC protection, Fingerprint protection ইত্যাদি।"},
            {"⚙ সেটিংসের ক্যাটাগরি",
             "• Autofill & profiles — প্রোফাইল, ছবি/স্বাক্ষর, সেভ করা লগইন, ব্যাকআপ/রিস্টোর (সবার আগে, সবচেয়ে দরকারি)।\n"
             + "• Basics — Search engine, Homepage, Default browser করা।\n"
             + "• Shields / Privacy & security — অ্যাড-ব্লক, কুকি, Clear browsing data, Safe Browsing।\n"
             + "• Site settings — JavaScript, Images, Pop-ups, Autoplay, Location, Camera & mic, Notifications, Desktop mode, User-agent।\n"
             + "• Appearance — Theme (Dark/Light/System), Web dark mode, Text size, Page zoom, Toolbar উপরে/নিচে।\n"
             + "• Tabs & startup, Downloads, Languages & translate, About — বাকি সব সাজানো আছে। প্রতিটা সেটিংস এক জায়গাতেই আছে, ডুপ্লিকেট নেই।"},
            {"⬇ ডাউনলোড, 🔖 বুকমার্ক, 🕘 হিস্ট্রি",
             "• কোনো ফাইলে ট্যাপ করলে ডাউনলোড হবে; মেনু → Downloads-এ তালিকা, খোলা ও ডিলিট করা যায়। 'Ask where to save' অন থাকলে কোথায় সেভ হবে জিজ্ঞেস করবে।\n"
             + "• ⭐ বাটনে বুকমার্ক; মেনু → Bookmarks-এ সব বুকমার্ক। History-তে আগে দেখা পেজ, সার্চও করা যায়।\n"
             + "• অ্যাড্রেস বারে টাইপ করলে হিস্ট্রি/বুকমার্ক থেকে সাজেশন আসবে। 🔒 আইকন মানে নিরাপদ (https) সাইট।"},
            {"📖 Reader, 🌐 Translate, 📄 PDF, 📸 Screenshot, 🔍 Find",
             "• Reader: লেখা-ভরা পেজকে পরিষ্কার পড়ার মতো করে দেখায়।\n"
             + "• Translate: পেজটা তোমার বাছাই করা ভাষায় অনুবাদ করে দেখায়।\n"
             + "• PDF: বর্তমান পেজ PDF ফাইল হিসেবে সেভ করে। Screenshot: পেজের ছবি Pictures/SoftBrowser ফোল্ডারে সেভ হয়।\n"
             + "• Find: পেজের ভেতরে কোনো শব্দ খুঁজে বের করে। Copy link / Share দিয়ে লিংক কপি বা পাঠানো যায়।"},
            {"🏠 হোম পেজ",
             "• উপরে রঙিন কার্ডে বাংলা, আরবি (হিজরি) ও ইংরেজি তারিখ, বাংলা ঋতু আর আজকের সরকারি ছুটির তথ্য থাকে।\n"
             + "• শর্টকাটের নিচে কুরআনের আয়াত/হাদিস কার্ড — আরবি, বাংলা ও ইংরেজি অর্থ আর রেফারেন্সসহ। প্রতি ৬ ঘণ্টায় নতুন আসে, একইটা আর রিপিট হয় না। '⟳ নতুন' বাটনে ট্যাপ করলে নেট থেকে সাথে সাথে নতুন আসবে।"},
            {"🎨 থিম",
             "• Settings → Appearance → Theme: Dark, Light বা System (ডিফল্ট System — ফোনের থিম অনুযায়ী নিজে বদলায়)।\n"
             + "• Web dark mode আলাদা: ওয়েবসাইটগুলোকে ডার্ক করে দেখায়। Text size ও Page zoom দিয়ে লেখা বড়-ছোট করা যায়।"},
            {"🔄 আপডেট সিস্টেম",
             "• Settings → About → Check for updates: GitHub-এ নতুন ভার্সন আছে কিনা চেক করে।\n"
             + "• Auto-check অন থাকলে অ্যাপ খুললেই নিজে চেক করে; নতুন রিলিজ আসলে নোটিফিকেশন আসবে, ট্যাপ করে Download & Install করলেই আপডেট হয়ে যাবে।"},
            {"🧾 ক্র্যাশ লগ",
             "• অ্যাপ ক্র্যাশ করলে পরেরবার খুললেই পপআপে ক্র্যাশ লগ দেখাবে — Copy বা Share করে পাঠানো যাবে।\n"
             + "• যেকোনো সময় Settings → About → Crash log থেকে শেষ লগ দেখা যায়।"},
            {"🔒 প্রাইভেসি",
             "• তোমার প্রোফাইল, পাসওয়ার্ড, ছবি — সব শুধু তোমার ফোনেই থাকে, কোথাও পাঠানো হয় না।\n"
             + "• ব্যাকআপ ফাইল আর প্রোফাইল ফাইল কারো সাথে শেয়ার করো না। ইনকগনিটো ট্যাবে কিছুই সেভ হয় না।\n"
             + "• Developer: Razibul Islam"},
            {"📋 কপি ও পেস্ট",
             "• যেকোনো ওয়েব পেজের লেখা লং-প্রেস (চেপে ধরে রাখা) করলেই সিলেক্ট হবে, তারপর Copy চাপলেই কপি হবে — সাইটে সিলেকশন বন্ধ থাকলেও কাজ করবে।\n"
             + "• এই গাইড, সেটিংস, প্রোফাইলের তথ্য, ক্র্যাশ লগ — সব লেখাই লং-প্রেস করে কপি করা যাবে।\n"
             + "• অ্যাড্রেস বার, সার্চ বক্স আর ফর্মের ঘরে লং-প্রেস করে Paste করা যাবে। লিংকের উপর লং-প্রেস করলে 'Copy link' অপশন আসবে।"},
        };
        return new String[][]{
            {"👤 Profile & autofill (the main feature)",
             "• 👤 Profile is first in the menu — tap it to see your profiles.\n"
             + "• The first time you fill a form on any website, your profile is created automatically — nothing to enter by hand.\n"
             + "• After that, forms on every website fill automatically. You can also tap the ⚡ button at the top.\n"
             + "• Editing a form and submitting updates the same profile in place — no duplicate profiles are ever created. The latest value you enter is what stays.\n"
             + "• A new profile is created only when you tap '＋ New profile' yourself or import a backup.\n"
             + "• Long-press a profile to see its History — when each field changed, how many times, old → new value.\n"
             + "• If a field has multiple values (e.g. two mobile numbers), you choose which one to fill.\n"
             + "• Username/password: logging in to a site saves it for that site and autofills next time. Captcha/OTP are never saved."},
            {"🖼✍ Photo, signature & resolution",
             "• Photo/signature are stored per exact resolution (e.g. photo 300×300, 600×600; signature 300×80).\n"
             + "• If the size a site needs is saved, tapping the upload field attaches it automatically.\n"
             + "• With Auto-resize ON (default), a missing size is generated and saved automatically — next time it is automatic. The picture is never cropped and no border is added; only the resolution changes.\n"
             + "• Manage them in Settings → Autofill & profiles."},
            {"🎛 Image tools (offline resize)",
             "• Menu → Image tools: pick a picture from the device, preview it, set custom Width×Height pixels and max KB/MB, and resize.\n"
             + "• The picture stays same-to-same — no crop, no white/black bars, only the resolution changes.\n"
             + "• Download, share, or save the result into any profile from the profile list. Works fully offline."},
            {"💾 Profile backup & restore",
             "• Settings → Autofill & profiles → Export backup saves the whole profile (data, photo, signature, saved logins) as a file on your device.\n"
             + "• Import/restore brings it back from that file (Merge = combine, Replace = start fresh). Importing the same profile again updates it — no duplicates.\n"
             + "• Use the backup when changing phones. Never share the file — it contains all your information."},
            {"🗂 Tabs & incognito",
             "• The ▦ button shows all tabs as cards. Menu: New tab, Duplicate tab, Reopen closed tab, Close tab.\n"
             + "• Incognito tab: no history is saved, nothing goes into your profile, cookies/cache are cleared when the tab closes.\n"
             + "• Tab groups organize tabs. Tabs are restored when you reopen the app (Settings → Tabs & startup)."},
            {"🛡 Ad-block, Shields & Advanced",
             "• Menu → Shields shows how many ads/trackers were blocked on this site; lower Shields for a site that breaks (whitelist).\n"
             + "• Settings → Shields / Privacy: Ad-block, Tracker blocking, HTTPS upgrade, Cookie banner hide, Pop-up blocker, Strict mode.\n"
             + "• Custom block rules let you block your own domains/keywords. A filter-list URL updates external blocklists.\n"
             + "• Advanced: custom user-agent, per-site settings (JS/images/Desktop/Dark remembered per site), data saver, cache mode, WebRTC and fingerprint protection."},
            {"⚙ Settings categories",
             "• Autofill & profiles — profiles, photo/signature, saved logins, backup/restore (first, most needed).\n"
             + "• Basics — search engine, homepage, set as default browser.\n"
             + "• Shields / Privacy & security — ad-block, cookies, clear browsing data, Safe Browsing.\n"
             + "• Site settings — JavaScript, images, pop-ups, autoplay, location, camera & mic, notifications, desktop mode, user-agent.\n"
             + "• Appearance — theme (Dark/Light/System), web dark mode, text size, page zoom, toolbar position.\n"
             + "• Tabs & startup, Downloads, Languages & translate, About. Every setting lives in exactly one place — no duplicates."},
            {"⬇ Downloads, 🔖 Bookmarks, 🕘 History",
             "• Tapping a file downloads it; Menu → Downloads lists, opens and deletes downloads. 'Ask where to save' asks for a location first.\n"
             + "• ⭐ bookmarks the page; Menu → Bookmarks lists them. History shows visited pages and is searchable.\n"
             + "• Typing in the address bar suggests from history/bookmarks. 🔒 means a secure (https) site."},
            {"📖 Reader, 🌐 Translate, 📄 PDF, 📸 Screenshot, 🔍 Find",
             "• Reader shows text pages in a clean reading view.\n"
             + "• Translate shows the page in your chosen language.\n"
             + "• PDF saves the current page as a PDF file. Screenshot saves the page image to Pictures/SoftBrowser.\n"
             + "• Find searches text inside the page. Copy link / Share copies or sends the link."},
            {"🏠 Home page",
             "• The colorful card on top shows Bangla, Arabic (Hijri) and English dates, the Bangla season and today's government holiday info.\n"
             + "• Below the shortcuts is a Quran ayat / Hadis card with Arabic, Bangla and English meaning and reference. A new one comes every 6 hours and never repeats; tap '⟳ নতুন' for a new one from the internet instantly."},
            {"🎨 Theme",
             "• Settings → Appearance → Theme: Dark, Light or System (default System — follows your phone).\n"
             + "• Web dark mode is separate: it darkens websites. Text size and page zoom make text bigger or smaller."},
            {"🔄 Update system",
             "• Settings → About → Check for updates checks GitHub for a new version.\n"
             + "• With Auto-check ON the app checks on open; a new release brings a notification — tap Download & Install to update."},
            {"🧾 Crash log",
             "• If the app crashes, the next launch shows the crash log in a popup — Copy or Share it.\n"
             + "• Anytime: Settings → About → Crash log."},
            {"🔒 Privacy",
             "• Your profile, passwords and photos stay only on your phone — nothing is sent anywhere.\n"
             + "• Never share your backup/profile file. Nothing is saved in incognito tabs.\n"
             + "• Developer: Razibul Islam"},
            {"📋 Copy & paste",
             "• Long-press any text on any web page to select it, then tap Copy — works even on sites that disable selection.\n"
             + "• This guide, settings, profile fields and the crash log are all long-press copyable.\n"
             + "• Long-press the address bar, search box or any form field to Paste. Long-press a link for 'Copy link'."},
        };
    }

    // ---------- Profiles UI ----------
    private void showProfileSelector(boolean atStart) {
        // Tap = manage/switch, long-press = change history.
        android.widget.ListView lv = new android.widget.ListView(this);
        List<String> names = new ArrayList<>();
        for (ProfileStore.Profile p : store.profiles)
            names.add((p.id.equals(store.activeId) ? "● " : "○ ") + p.name);
        names.add("＋ New profile");
        android.widget.ArrayAdapter<String> ad = new android.widget.ArrayAdapter<>(
            this, android.R.layout.simple_list_item_1, names);
        lv.setAdapter(ad);
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(atStart ? "👤 কোন প্রোফাইল দিয়ে ঢুকবে?" : "👤 Profiles")
            .setMessage(t("Long-press a profile to see its history"))
            .setView(lv)
            .setCancelable(!atStart)
            .create();
        lv.setOnItemClickListener((parent, view, i, id) -> {
            dlg.dismiss();
            if (i == store.profiles.size()) editProfile(null);
            else showProfileManage(store.profiles.get(i));
        });
        lv.setOnItemLongClickListener((parent, view, i, id) -> {
            if (i < store.profiles.size()) {
                dlg.dismiss();
                showProfileHistory(store.profiles.get(i));
                return true;
            }
            return false;
        });
        dlg.show();
    }
    // Profile change history: what changed, when, how many times.
    private void showProfileHistory(ProfileStore.Profile p) {
        StringBuilder sb = new StringBuilder();
        sb.append("মোট ").append(p.history.size()).append("টি পরিবর্তন\n");
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        for (String[] h : p.history) counts.merge(h[1], 1, Integer::sum);
        for (java.util.Map.Entry<String, Integer> e : counts.entrySet())
            sb.append("• ").append(fieldLabel(e.getKey())).append(": ")
              .append(e.getValue()).append(" বার\n");
        sb.append("\n");
        java.text.SimpleDateFormat fmt =
            new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
        for (int i = p.history.size() - 1; i >= 0; i--) {
            String[] h = p.history.get(i);
            long ts = 0;
            try { ts = Long.parseLong(h[0]); } catch (Exception ignored) {}
            sb.append("🕘 ").append(ts > 0 ? fmt.format(new java.util.Date(ts)) : "")
              .append("  [").append(h[4]).append("]\n")
              .append(fieldLabel(h[1])).append(": ")
              .append(h[2].isEmpty() ? "(খালি)" : h[2])
              .append("  →  ").append(h[3].isEmpty() ? "(খালি)" : h[3])
              .append("\n\n");
        }
        if (p.history.isEmpty()) sb.append("এখনো কোনো পরিবর্তনের হিস্ট্রি নেই।");
        TextView tv = new TextView(this);
        tv.setText(sb.toString()); tv.setTextSize(13); tv.setTextColor(fg());
        tv.setPadding(dp(16), dp(10), dp(16), dp(10));
        tv.setTextIsSelectable(true);
        ScrollView sv = new ScrollView(this); sv.addView(tv);
        new AlertDialog.Builder(this)
            .setTitle(t("🕘 History — ") + p.name)
            .setView(sv)
            .setPositiveButton(t("Close"), null)
            .setNeutralButton(t("👤 Profile"), (d, i) -> showProfileManage(p))
            .show();
    }
    private String fieldLabel(String key) {
        if (key == null) return "";
        if (key.startsWith("login:")) return "🔐 Login (" + key.substring(6) + ") password";
        if ("profile".equals(key)) return "Profile";
        if ("profile_name".equals(key)) return "Profile name";
        for (String[] def : ProfileStore.FIELD_DEFS)
            if (def[0].equals(key)) return def[1];
        return key;
    }
    // Full profile control: switch, rename, edit any field/value,
    // photo/signature variants, saved logins, delete profile.
    private void showProfileManage(ProfileStore.Profile p) {
        boolean active = p.id.equals(store.activeId);
        String[] opts = {
            (active ? "● Active profile" : "○ Switch to this profile"),
            "✏ Rename profile",
            "📝 Edit fields & values (add/remove)",
            "🖼✍ Photo & signature variants",
            "🔐 Saved logins",
            "🕘 History (কী কী বদলেছে)",
            "🗑 Delete profile"
        };
        new AlertDialog.Builder(this)
            .setTitle(t("👤 ") + p.name)
            .setItems(trArr(opts), (d, i) -> {
                switch (i) {
                    case 0:
                        store.activeId = p.id; store.save();
                        toast("Profile: " + p.name); autofill(false);
                        break;
                    case 1: renameProfile(p); break;
                    case 2: editProfile(p); break;
                    case 3:
                        store.activeId = p.id; store.save(); showImageVariants();
                        break;
                    case 4:
                        store.activeId = p.id; store.save(); showSavedLogins();
                        break;
                    case 5: showProfileHistory(p); break;
                    case 6: deleteProfile(p); break;
                }
            })
            .show();
    }
    private void renameProfile(ProfileStore.Profile p) {
        EditText et = new EditText(this);
        et.setText(p.name); et.setSelection(et.getText().length());
        new AlertDialog.Builder(this)
            .setTitle(t("✏ Rename profile"))
            .setView(et)
            .setPositiveButton(t("Save"), (d, i) -> {
                String n = et.getText().toString().trim();
                if (!n.isEmpty()) { p.recordHistory("profile_name", p.name, n, "manual");
                    p.name = n; store.save(); toast("Renamed: " + n); }
                showProfileManage(p);
            })
            .setNegativeButton(t("Cancel"), (d, i) -> showProfileManage(p))
            .show();
    }
    private void deleteProfile(ProfileStore.Profile p) {
        new AlertDialog.Builder(this)
            .setTitle(t("🗑 Delete profile?"))
            .setMessage(t("\"") + p.name + "\" profile, এর সব তথ্য, saved login আর ছবি/স্বাক্ষর মুছে যাবে।")
            .setPositiveButton(t("Delete"), (d, i) -> {
                store.profiles.remove(p);
                store.activeId = store.profiles.isEmpty() ? "" : store.profiles.get(0).id;
                store.save(); toast("Profile deleted");
                showProfileSelector(false);
            })
            .setNegativeButton(t("Cancel"), (d, i) -> showProfileManage(p))
            .show();
    }
    private void pickProfileToEdit() {
        String[] names = new String[store.profiles.size()];
        for (int i = 0; i < names.length; i++) names[i] = store.profiles.get(i).name;
        new AlertDialog.Builder(this).setTitle(t("Edit কোনটা?"))
            .setItems(names, (d, i) -> editProfile(store.profiles.get(i))).show();
    }

    private String variantSummary(ProfileStore.Profile p) {
        migrateLegacyImages(p);
        List<String> parts = new ArrayList<>();
        for (String[] v : p.imageVariants)
            parts.add(("signature".equals(v[0]) ? "✍ " : "🖼 ") + v[1] + "×" + v[2]);
        return parts.isEmpty() ? "কোনো ছবি/স্বাক্ষর সেভ নেই" : String.join(", ", parts);
    }
    // Saved exact-resolution variants: list, add, delete.
    private void showImageVariants() {
        ProfileStore.Profile p = store.active();
        if (p == null) { toast("আগে প্রোফাইল তৈরি হবে"); return; }
        migrateLegacyImages(p);
        List<String> opts = new ArrayList<>();
        for (String[] v : p.imageVariants)
            opts.add(("signature".equals(v[0]) ? "✍ Signature " : "🖼 Photo ")
                + v[1] + "×" + v[2] + " " + v[4].toUpperCase(Locale.ROOT)
                + (new File(v[5]).exists() ? "" : " (file missing)"));
        opts.add(t("＋ Photo যোগ করো (exact সাইজের ফাইল)"));
        opts.add(t("＋ Signature যোগ করো (exact সাইজের ফাইল)"));
        new AlertDialog.Builder(this)
            .setTitle(t("🖼✍ Photo & signature — exact সাইজ"))
            .setItems(opts.toArray(new String[0]), (d, i) -> {
                if (i == p.imageVariants.size()) { variantAddKind = "photo"; pickImage(REQ_VARIANT); }
                else if (i == p.imageVariants.size() + 1) { variantAddKind = "signature"; pickImage(REQ_VARIANT); }
                else {
                    String[] v = p.imageVariants.get(i);
                    new AlertDialog.Builder(this)
                        .setTitle(("signature".equals(v[0]) ? "✍ Signature " : "🖼 Photo ") + v[1] + "×" + v[2])
                        .setMessage(t("এই সাইজের ফাইলটা profile থেকে মুছে ফেলবে?"))
                        .setPositiveButton(t("🗑 Delete"), (d2, j) -> {
                            p.imageVariants.remove(i); store.save();
                            toast("Deleted"); showImageVariants();
                        })
                        .setNegativeButton(t("Cancel"), (d2, j) -> showImageVariants())
                        .show();
                }
            })
            .show();
    }

    private void editProfile(ProfileStore.Profile existing) {
        editingProfile = existing;
        pendingPhoto = existing == null ? "" : existing.photoPath;
        pendingSig = existing == null ? "" : existing.signaturePath;
        ScrollView sv = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(14), dp(8), dp(14), dp(8));
        TextView hint = new TextView(this);
        hint.setText(t("প্রতিটা ঘরে একাধিক মান দিতে পারো — প্রতি লাইনে একটা করে। Autofill-এর সময় বেছে নিতে পারবে।"));
        hint.setTextSize(12); lay.addView(hint);
        EditText nameEt = field(lay, "Profile Name", existing == null ? "" : existing.name);
        Map<String, EditText> editors = new LinkedHashMap<>();
        for (String[] def : ProfileStore.FIELD_DEFS) {
            String val = "";
            if (existing != null && existing.fields.containsKey(def[0]))
                val = String.join("\n", existing.fields.get(def[0]));
            editors.put(def[0], field(lay, def[1], val));
        }
        // custom fields captured by auto-save
        if (existing != null) for (Map.Entry<String, List<String>> e : existing.fields.entrySet()) {
            if (!editors.containsKey(e.getKey()))
                editors.put(e.getKey(), field(lay, "Saved: " + e.getKey(), String.join("\n", e.getValue())));
        }
        photoPathView = field(lay, "Photo file", pendingPhoto);
        Button pb = new Button(this); pb.setText(t("🖼 ছবি সিলেক্ট করো (Photo)"));
        pb.setOnClickListener(v -> pickImage(REQ_PHOTO)); lay.addView(pb);
        sigPathView = field(lay, "Signature file", pendingSig);
        Button sb = new Button(this); sb.setText(t("✍ স্বাক্ষর সিলেক্ট করো (Signature)"));
        sb.setOnClickListener(v -> pickImage(REQ_SIG)); lay.addView(sb);
        if (existing != null) {
            Button vb = new Button(this);
            vb.setText(t("🖼✍ Exact সাইজের ছবি/স্বাক্ষর (300×300, 600×600...)"));
            vb.setOnClickListener(v -> showImageVariants()); lay.addView(vb);
        }
        sv.addView(lay);
        AlertDialog.Builder b = new AlertDialog.Builder(this)
            .setTitle(existing == null ? "New Profile" : "Edit Profile")
            .setView(sv)
            .setPositiveButton(t("Save"), (d, i) -> {
                ProfileStore.Profile p = existing;
                java.util.Map<String, String> before = new java.util.LinkedHashMap<>();
                String oldName = "";
                if (p == null) {
                    p = new ProfileStore.Profile("p" + System.currentTimeMillis(),
                        nameEt.getText().toString().trim().isEmpty() ? "Profile" : nameEt.getText().toString().trim());
                    store.profiles.add(p);
                    p.recordHistory("profile", "", p.name, "manual-create");
                } else {
                    oldName = p.name;
                    for (java.util.Map.Entry<String, List<String>> e : p.fields.entrySet())
                        before.put(e.getKey(), e.getValue().isEmpty() ? "" : e.getValue().get(0));
                    p.name = nameEt.getText().toString().trim();
                    p.recordHistory("profile_name", oldName, p.name, "manual");
                }
                p.fields.clear();
                for (Map.Entry<String, EditText> e : editors.entrySet())
                    for (String line : e.getValue().getText().toString().split("\n"))
                        p.add(e.getKey(), line);
                p.photoPath = photoPathView.getText().toString().trim();
                p.signaturePath = sigPathView.getText().toString().trim();
                for (java.util.Map.Entry<String, EditText> e : editors.entrySet()) {
                    List<String> now = p.fields.get(e.getKey());
                    String after = (now == null || now.isEmpty()) ? "" : now.get(0);
                    String was = before.containsKey(e.getKey()) ? before.get(e.getKey()) : "";
                    if (!was.equals(after))
                        p.recordHistory(e.getKey(), was, after, "manual");
                }
                store.mergeDuplicates();
                store.activeId = p.id; store.save();
                toast("Profile saved ✓");
            })
            .setNegativeButton(t("Cancel"), null);
        if (existing != null) b.setNeutralButton(t("🗑 Delete"), (d, i) -> {
            store.profiles.remove(existing);
            store.activeId = store.profiles.isEmpty() ? "" : store.profiles.get(0).id;
            store.save(); toast("Profile deleted");
        });
        b.show();
    }

    private EditText field(LinearLayout lay, String label, String value) {
        TextView t = new TextView(this);
        t.setText(label); t.setTextSize(12); t.setTextColor(muted()); t.setPadding(0, dp(8), 0, 0);
        lay.addView(t);
        EditText e = new EditText(this);
        e.setText(value); e.setTextSize(13); e.setTextColor(fg()); e.setHintTextColor(muted());
        lay.addView(e);
        return e;
    }
    private void pickImage(int req) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(Intent.createChooser(i, "Choose image"), req); }
        catch (Exception e) { toast("Gallery not found"); }
    }

    private String homeHtml() {
        String bg = dark ? "#0B1226" : "#F2F4F8", card = dark ? "#14213F" : "#FFFFFF",
               fg = dark ? "#fff" : "#111", sub = dark ? "#9FB0CC" : "#6B7280";
        String engine = "bing".equals(searchEngine) ? "https://www.bing.com/search"
            : "duck".equals(searchEngine) ? "https://duckduckgo.com/" : "https://www.google.com/search";
        String[][] links = {
            {"G","Google","https://www.google.com"},{"▶","YouTube","https://m.youtube.com"},
            {"W","Wikipedia","https://en.wikipedia.org"},{"🐙","GitHub","https://github.com"},
            {"D","DuckDuckGo","https://duckduckgo.com"},{"B","Bing","https://www.bing.com"},
            {"F","Facebook","https://m.facebook.com"},{"R","Reddit","https://www.reddit.com"}
        };
        StringBuilder s = new StringBuilder("<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>*{box-sizing:border-box}html{margin:0;padding:0;scroll-behavior:auto}"
            + "body{background:" + bg + ";color:" + fg + ";font-family:sans-serif;margin:0;padding:18px 16px 28px;text-align:center}"
            + ".logo{font-size:30px;font-weight:bold;margin:14px 0 4px}"
            + ".logo span{color:#2563EB}.tag{font-size:12px;color:" + sub + ";margin-bottom:22px}"
            + "form{display:flex;background:" + card + ";border-radius:26px;padding:4px 6px 4px 18px;"
            + "box-shadow:0 2px 10px rgba(0,0,0,.18);margin:0 auto 26px;max-width:520px}"
            + "input{flex:1;border:0;outline:0;background:transparent;color:" + fg + ";font-size:15px}"
            + "button{border:0;background:linear-gradient(135deg,#2563EB,#7C3AED);color:#fff;border-radius:22px;padding:10px 18px;font-size:14px}"
            + ".g{display:grid;grid-template-columns:repeat(4,1fr);gap:14px 6px;max-width:520px;margin:auto}"
            + "a{color:" + fg + ";text-decoration:none;font-size:11px}"
            + ".ic{width:52px;height:52px;line-height:52px;margin:0 auto 5px;border-radius:50%;"
            + "background:" + card + ";font-size:20px;font-weight:bold;color:#2563EB;"
            + "box-shadow:0 1px 6px rgba(0,0,0,.15)}"
            + ".datecard{max-width:520px;margin:0 auto 8px;border-radius:18px;padding:12px 14px;text-align:left;color:#fff;"
            + "background:linear-gradient(135deg,#059669,#2563EB 55%,#7C3AED);box-shadow:0 6px 20px rgba(37,99,235,.35)}"
            + ".drow{display:flex;align-items:center;gap:8px;padding:3px 0;flex-wrap:wrap}"
            + ".dlab{font-size:10px;font-weight:bold;color:#fff;border-radius:10px;padding:2px 8px;min-width:52px;text-align:center}"
            + ".dval{font-size:14px;font-weight:bold}.dsub{font-size:11px;opacity:.85}"
            + ".holrow{display:flex;align-items:center;gap:8px;flex-wrap:wrap;margin-top:8px;padding:8px 10px;"
            + "border-radius:12px;background:rgba(255,255,255,.20);border:1px solid rgba(255,255,255,.35)}"
            + ".qcard{max-width:520px;margin:26px auto 0;border-radius:20px;padding:16px;text-align:left;"
            + "background:" + card + ";box-shadow:0 4px 18px rgba(0,0,0,.18);"
            + "border-top:5px solid #059669}"
            + ".qhead{display:flex;align-items:center;gap:8px;margin-bottom:10px}"
            + ".qbadge{background:linear-gradient(135deg,#059669,#0EA5E9);color:#fff;font-size:12px;"
            + "font-weight:bold;border-radius:12px;padding:3px 12px}"
            + ".qsrc{font-size:11px;color:" + sub + ";flex:1}"
            + ".qref{border:0;background:#2563EB;color:#fff;border-radius:14px;padding:5px 12px;font-size:12px}"
            + ".qref:disabled{background:#93C5FD}"
            + ".qar{font-size:21px;line-height:1.9;text-align:right;color:" + fg + ";margin-bottom:10px}"
            + ".qbn{font-size:15px;line-height:1.65;color:" + fg + ";margin-bottom:8px}"
            + ".qen{font-size:13px;line-height:1.55;color:" + sub + ";margin-bottom:10px}"
            + ".qref2{font-size:12px;font-weight:bold;color:#059669;margin-bottom:6px}"
            + ".foot{max-width:520px;margin:22px auto 0;font-size:11px;color:" + sub + ";line-height:1.7}"
            + ".foot a{color:#2563EB;font-size:11px;font-weight:bold}"
            + "</style></head><body>"
            + HomeContent.dateHeaderHtml(dark)
            + "<div class='logo'>Soft <span>Browser</span></div>"
            + "<div class='tag'>⚡ প্রোফাইল দিয়ে ফরম অটো পূরণ হয়</div>"
            + "<form action='" + engine + "' method='get'>"
            + "<input name='q' placeholder='Search or type URL' autocomplete='off'>"
            + "<button>Search</button></form><div class='g'>");
        for (String[] l : links)
            s.append("<a href='").append(l[2]).append("'><div class='ic'>").append(l[0])
             .append("</div>").append(l[1]).append("</a>");
        s.append("</div>").append(HomeContent.cardHtml(prefs, dark))
         .append("<div class='foot'>Soft Browser v").append(currentVersionName())
         .append(" • Developer: <b>Razibul Islam</b><br>")
         .append("<a href='https://github.com/softstudiobd/SoftBrowser'>github.com/softstudiobd/SoftBrowser</a>")
         .append("</div>")
         .append("</body></html>");
        return s.toString();
    }

    // ---------- GitHub update system (v2.2) ----------
    private String currentVersionName() {
        try {
            String v = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception ignored) {}
        return "2.7";
    }
    private String updateIntervalLabel(int h) {
        return h == 6 ? "Every 6 hours" : h == 12 ? "Every 12 hours"
            : h == 168 ? "Weekly" : "Daily";
    }
    private static int compareVersions(String a, String b) {
        String[] pa = a.replaceFirst("^[vV]", "").split("[^0-9]+");
        String[] pb = b.replaceFirst("^[vV]", "").split("[^0-9]+");
        for (int i = 0; i < Math.max(pa.length, pb.length); i++) {
            int x = i < pa.length && !pa[i].isEmpty() ? Integer.parseInt(pa[i]) : 0;
            int y = i < pb.length && !pb[i].isEmpty() ? Integer.parseInt(pb[i]) : 0;
            if (x != y) return Integer.compare(x, y);
        }
        return 0;
    }
    private boolean netCheckRegistered = false;
    private String updateDialogShownTag = "";
    private void registerNetUpdateCheck() {
        if (netCheckRegistered || !BuildConfig.SELF_UPDATE) return;
        netCheckRegistered = true;
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager)
                getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) return;
            cm.registerDefaultNetworkCallback(new android.net.ConnectivityManager.NetworkCallback() {
                @Override public void onAvailable(android.net.Network n) {
                    if (!prefs.getBoolean("update_auto", true)) return;
                    // small delay so the connection settles; background
                    // thread inside, never blocks or lags the UI
                    root.postDelayed(() -> checkForUpdates(false), 2500);
                }
            });
        } catch (Throwable ignored) {}
    }
    private void checkForUpdates(boolean manual) {
        if (!BuildConfig.SELF_UPDATE) {
            if (manual) toast("আপডেট F-Droid থেকে আসবে / Updates come from F-Droid");
            return;
        }
        if (!manual) {
            long last = prefs.getLong("update_last_check", 0);
            if (System.currentTimeMillis() - last < 3 * 60_000L) return;
        }
        if (manual) toast("আপডেট চেক হচ্ছে…");
        String repo = DEFAULT_UPDATE_REPO;
        new Thread(() -> {
            try {
                // No api.github.com (its unauthenticated rate limit on
                // shared mobile IPs made checks silently fail).
                // github.com/.../releases/latest redirects to the
                // newest tag; read the tag from the redirect.
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                    new java.net.URL("https://github.com/" + repo
                        + "/releases/latest").openConnection();
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(10000); c.setReadTimeout(15000);
                c.setRequestProperty("User-Agent", "SoftBrowser/" + currentVersionName());
                int code = c.getResponseCode();
                String loc = c.getHeaderField("Location");
                String tag = "";
                if (loc != null && loc.contains("/releases/tag/"))
                    tag = loc.substring(loc.indexOf("/releases/tag/") + 14)
                        .split("[/?#]")[0].trim();
                if (tag.isEmpty()) {
                    if (manual) runOnUiThread(() -> toast(
                        "আপডেট চেক করা যায়নি (code " + code + ")"));
                    return;
                }
                String htmlUrl = "https://github.com/" + repo + "/releases/tag/" + tag;
                String apkName = "SoftBrowser-" + tag + ".apk";
                String apkUrl = "https://github.com/" + repo
                    + "/releases/download/" + tag + "/" + apkName;
                String notes = "";
                try { // release notes are best-effort only
                    java.net.HttpURLConnection a = (java.net.HttpURLConnection)
                        new java.net.URL("https://api.github.com/repos/" + repo
                            + "/releases/tags/" + tag).openConnection();
                    a.setConnectTimeout(8000); a.setReadTimeout(10000);
                    a.setRequestProperty("Accept", "application/vnd.github+json");
                    a.setRequestProperty("User-Agent", "SoftBrowser/" + currentVersionName());
                    if (a.getResponseCode() == 200) {
                        StringBuilder sb = new StringBuilder();
                        try (BufferedReader r = new BufferedReader(
                                new InputStreamReader(a.getInputStream(), "UTF-8"))) {
                            String line; while ((line = r.readLine()) != null) sb.append(line);
                        }
                        notes = new JSONObject(sb.toString()).optString("body", "").trim();
                    }
                } catch (Exception ignored) {}
                prefs.edit().putLong("update_last_check", System.currentTimeMillis()).apply();
                String latest = tag.replaceFirst("^[vV]", "");
                if (!latest.isEmpty() && compareVersions(latest, currentVersionName()) > 0) {
                    JSONObject pend = new JSONObject();
                    pend.put("tag", tag); pend.put("notes", notes);
                    pend.put("apkUrl", apkUrl); pend.put("apkName", apkName);
                    pend.put("htmlUrl", htmlUrl);
                    prefs.edit().putString("update_pending", pend.toString()).apply();
                    final String fTag = tag, fNotes = notes, fUrl = apkUrl,
                        fName = apkName, fHtml = htmlUrl;
                    runOnUiThread(() -> {
                        notifyUpdate(fTag);
                        // App updates itself: download starts on its
                        // own (once per version); when done, Android
                        // asks to Install. No silent install exists
                        // for normal apps.
                        if (fUrl != null && !fUrl.isEmpty()
                                && !fTag.equals(prefs.getString("update_autodl", ""))) {
                            prefs.edit().putString("update_autodl", fTag).apply();
                            toast("নতুন update " + fTag + " download হচ্ছে…");
                            downloadUpdate(fUrl, fName, fTag);
                        } else if (manual || !fTag.equals(updateDialogShownTag)) {
                            updateDialogShownTag = fTag;
                            showUpdateDialog(fTag, fNotes, fUrl, fName, fHtml);
                        }
                    });
                } else {
                    // previous/same version: never offer it again
                    prefs.edit().remove("update_pending")
                        .remove("update_notified").apply();
                    if (manual) runOnUiThread(() ->
                        toast("আপডেট নেই — latest v" + latest
                            + ", আপনার v" + currentVersionName()));
                }
            } catch (Exception e) {
                if (manual) runOnUiThread(() ->
                    toast("আপডেট চেক করা যায়নি (নেট সমস্যা)"));
            }
        }).start();
    }
    private void showPendingUpdate() {
        try {
            JSONObject pend = new JSONObject(prefs.getString("update_pending", "{}"));
            String tag = pend.optString("tag", "");
            if (tag.isEmpty()
                    || compareVersions(tag, currentVersionName()) <= 0) {
                prefs.edit().remove("update_pending").apply();
                checkForUpdates(true); return;
            }
            showUpdateDialog(tag, pend.optString("notes", ""),
                pend.optString("apkUrl", ""), pend.optString("apkName", ""),
                pend.optString("htmlUrl", ""));
        } catch (Exception e) { checkForUpdates(true); }
    }
    // Only what changed in this update, not the full release page.
    private static String whatsNewOnly(String notes) {
        if (notes == null) return "";
        int a = notes.indexOf("What's new");
        if (a >= 0) {
            int start = notes.indexOf("\n", a);
            int end = notes.indexOf("\n###", start);
            String part = notes.substring(start + 1, end > start ? end : notes.length()).trim();
            if (!part.isEmpty()) return part;
        }
        String t = notes.trim();
        return t.length() > 600 ? t.substring(0, 600) + "…" : t;
    }
    private void showUpdateDialog(String tag, String notes, String apkUrl,
                                  String apkName, String htmlUrl) {
        if (isFinishing()) return;
        String msg = "Soft Browser " + tag + " এসেছে (এখন v" + currentVersionName() + ")"
            + (notes == null || notes.isEmpty() ? "" : "\n\n" + whatsNewOnly(notes));
        AlertDialog.Builder b = new AlertDialog.Builder(this)
            .setTitle(t("🔄 Update available"))
            .setMessage(msg)
            .setNegativeButton(t("Later"), null);
        if (apkUrl != null && !apkUrl.isEmpty()) {
            b.setPositiveButton(t("Download & Install"),
                (d, i) -> downloadUpdate(apkUrl, apkName, tag));
        } else if (htmlUrl != null && !htmlUrl.isEmpty()) {
            b.setPositiveButton(t("Open release page"), (d, i) -> loadUrl(htmlUrl));
        }
        b.show();
    }
    private void notifyUpdate(String tag) {
        try {
            if (tag.equals(prefs.getString("update_notified", ""))) return;
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ensurePerm(android.Manifest.permission.POST_NOTIFICATIONS);
                return; // dialog still shows; notification next time if granted
            }
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26)
                nm.createNotificationChannel(new NotificationChannel(
                    "updates", "App updates", NotificationManager.IMPORTANCE_DEFAULT));
            Intent i = new Intent(this, MainActivity.class);
            i.putExtra("open_update", true);
            i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(this, 7001, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "updates") : new Notification.Builder(this);
            nb.setSmallIcon(getApplicationInfo().icon)
                .setContentTitle("Soft Browser update available " + tag)
                .setContentText("নতুন ভার্সন এসেছে — ট্যাপ করে ডাউনলোড ও ইনস্টল করো")
                .setAutoCancel(true).setContentIntent(pi);
            nm.notify(7001, nb.build());
            prefs.edit().putString("update_notified", tag).apply();
        } catch (Throwable ignored) {}
    }
    private void downloadUpdate(String apkUrl, String apkName, String tag) {
        try {
            String name = (apkName == null || apkName.isEmpty())
                ? "SoftBrowser-" + tag + ".apk" : apkName;
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir != null) { File old = new File(dir, name); if (old.exists()) old.delete(); }
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(apkUrl));
            r.setMimeType("application/vnd.android.package-archive");
            r.setTitle(name); r.setDescription("Soft Browser update " + tag);
            r.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, name);
            updateDlId = ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            prefs.edit().putString("update_dl_name", name).apply();
            toast("আপডেট ডাউনলোড হচ্ছে: " + name);
        } catch (Exception e) { toast("Download failed"); }
    }
    private void registerUpdateReceiver() {
        if (updateDlReceiver != null) return;
        updateDlReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context ctx, Intent i) {
                long id = i.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                if (id == -1) return;
                if (updateDlId == -1 || id != updateDlId) {
                    // Normal download finished: offer to open it.
                    try {
                        DownloadManager dm2 = (DownloadManager)
                            getSystemService(DOWNLOAD_SERVICE);
                        Cursor c2 = dm2.query(
                            new DownloadManager.Query().setFilterById(id));
                        if (c2 != null && c2.moveToFirst()) {
                            int st2 = c2.getInt(c2.getColumnIndexOrThrow(
                                DownloadManager.COLUMN_STATUS));
                            String title = c2.getString(c2.getColumnIndexOrThrow(
                                DownloadManager.COLUMN_TITLE));
                            if (st2 == DownloadManager.STATUS_SUCCESSFUL) {
                                Uri uri = dm2.getUriForDownloadedFile(id);
                                String mime = dm2.getMimeTypeForDownloadedFile(id);
                                showDownloadDone(title == null ? "file" : title, uri, mime);
                            } else if (st2 == DownloadManager.STATUS_FAILED) {
                                toast("Download failed: " + title);
                            }
                        }
                        if (c2 != null) c2.close();
                    } catch (Throwable ignored) {}
                    return;
                }
                try {
                    DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    Cursor c = dm.query(new DownloadManager.Query().setFilterById(id));
                    if (c != null && c.moveToFirst()) {
                        int st = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                        if (st == DownloadManager.STATUS_SUCCESSFUL) {
                            String name = prefs.getString("update_dl_name", "");
                            if (!name.isEmpty()) installApk(name);
                        } else if (st == DownloadManager.STATUS_FAILED) {
                            toast("আপডেট ডাউনলোড ব্যর্থ হয়েছে");
                        }
                    }
                    if (c != null) c.close();
                } catch (Throwable ignored) {}
            }
        };
        IntentFilter f = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= 33)
            registerReceiver(updateDlReceiver, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(updateDlReceiver, f);
    }
    private boolean canInstallApks() {
        return Build.VERSION.SDK_INT < 26
            || getPackageManager().canRequestPackageInstalls();
    }
    private void installApk(String fileName) {
        try {
            if (!canInstallApks()) {
                pendingInstallName = fileName;
                new AlertDialog.Builder(this)
                    .setTitle(t("Install permission লাগবে"))
                    .setMessage(t("আপডেট ইনস্টল করতে Soft Browser-কে ")
                        + "\"Install unknown apps\" permission দিতে হবে।")
                    .setPositiveButton(t("Settings খোলো"), (d, i) -> {
                        try {
                            startActivity(new Intent(
                                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + getPackageName())));
                        } catch (Exception e) { toast("Settings খোলা যায়নি"); }
                    }).setNegativeButton(t("Later"), null).show();
                return;
            }
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(ApkFileProvider.uriFor(fileName),
                "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) { toast("Installer খোলা যায়নি"); }
    }

    private void saveTabsState(boolean themeRestore) {
        try {
            JSONArray a = new JSONArray();
            int cur = 0;
            for (int i = 0; i < tabs.size(); i++) {
                WebView w = tabs.get(i);
                if (incognitoTabs.contains(w)) continue;
                String u = w.getUrl();
                if (u != null && u.startsWith("http") && !u.contains("softbrowser.home")) {
                    if (i == currentTab) cur = a.length();
                    a.put(u);
                }
            }
            prefs.edit().putString("tabs", a.toString())
                .putInt("currenttab", cur).putBoolean("themerestore", themeRestore).apply();
        } catch (Exception ignored) {}
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration c) {
        super.onConfigurationChanged(c);
        // System theme: follow the phone live when it switches dark/light.
        if ("system".equals(themeMode) && resolveDark(themeMode) != dark) {
            saveTabsState(true);
            recreate();
        }
    }
    @Override protected void onResume() {
        super.onResume();
        fetchHomeCard(false);
        // Back from "install unknown apps" settings: continue install.
        if (!pendingInstallName.isEmpty() && canInstallApks()) {
            String name = pendingInstallName; pendingInstallName = "";
            installApk(name);
        }
    }
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        if (i != null && i.getBooleanExtra("open_update", false)) showPendingUpdate();
    }
    @Override protected void onPause() {
        super.onPause();
        try { CookieManager.getInstance().flush(); } catch (Throwable ignored) {}
        if (restoreTabs) saveTabsState(false);
    }
    @Override public void onBackPressed() {
        if (customView != null) {
            webHolder.removeView(customView); customView = null;
            if (customCb != null) { customCb.onCustomViewHidden(); customCb = null; }
            return;
        }
        if (!tabs.isEmpty() && web().canGoBack()) web().goBack();
        else if (exitConfirm) new AlertDialog.Builder(this).setTitle(t("Exit Soft Browser?"))
            .setPositiveButton(t("Exit"), (d, i) -> finish())
            .setNegativeButton(t("Cancel"), null).show();
        else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        try { if (updateDlReceiver != null) unregisterReceiver(updateDlReceiver); }
        catch (Throwable ignored) {}
        try { saveShieldsState(); } catch (Throwable ignored) {}
        if (clearOnExit && isFinishing()) {
            for (WebView w : tabs) { w.clearCache(true); w.clearHistory(); w.clearFormData(); }
            CookieManager.getInstance().removeAllCookies(null);
            WebStorage.getInstance().deleteAllData();
            prefs.edit().remove("history").remove("tabs").apply();
        }
        for (WebView w : new ArrayList<>(tabs)) { try { w.destroy(); } catch (Throwable ignored) {} }
        super.onDestroy();
    }
}
