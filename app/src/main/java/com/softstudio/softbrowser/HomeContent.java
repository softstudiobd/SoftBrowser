// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (c) 2026 Razibul Islam
package com.softstudio.softbrowser;

import android.content.SharedPreferences;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/** Home page date header (Bangla / Hijri / English) and the
 *  6-hourly Quran ayat / Hadis card. Fetches from free public APIs
 *  when online, caches per 6-hour slot, and falls back to a bundled
 *  collection of well-known verified texts offline. */
public class HomeContent {

    // ---------- dates ----------
    private static final String[] BN_MONTHS = {"বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন",
        "কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র"};
    private static final String[] BN_SEASONS = {"গ্রীষ্ম","গ্রীষ্ম","বর্ষা","বর্ষা","শরৎ","শরৎ",
        "হেমন্ত","হেমন্ত","শীত","শীত","বসন্ত","বসন্ত"};
    private static final String[] BN_DAYS = {"রবিবার","সোমবার","মঙ্গলবার","বুধবার","বৃহস্পতিবার","শুক্রবার","শনিবার"};
    private static final String[] BN_GREG_MONTHS = {"জানুয়ারি","ফেব্রুয়ারি","মার্চ","এপ্রিল","মে","জুন",
        "জুলাই","আগস্ট","সেপ্টেম্বর","অক্টোবর","নভেম্বর","ডিসেম্বর"};
    private static final String[] AR_MONTHS = {"محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة",
        "رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
    private static final String[] AR_MONTHS_EN = {"Muharram","Safar","Rabi al-Awwal","Rabi al-Thani",
        "Jumada al-Ula","Jumada al-Akhirah","Rajab","Shaban","Ramadan","Shawwal","Dhul-Qadah","Dhul-Hijjah"};
    private static final String[] AR_DAYS = {"الأحد","الاثنين","الثلاثاء","الأربعاء","الخميس","الجمعة","السبت"};

    static String bnNum(int n) {
        String s = String.valueOf(n); StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) b.append(c >= '0' && c <= '9' ? (char) ('০' + c - '0') : c);
        return b.toString();
    }
    static String arNum(int n) {
        String s = String.valueOf(n); StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) b.append(c >= '0' && c <= '9' ? (char) ('٠' + c - '0') : c);
        return b.toString();
    }

    /** Bangladesh revised Bangla calendar: year starts 14 April;
     *  first five months 31 days, Falgun 29 (30 in leap year),
     *  the rest 30. Returns {day, monthIndex0, year}. */
    static int[] banglaDate(Calendar c) {
        int y = c.get(Calendar.YEAR);
        Calendar start = Calendar.getInstance();
        start.set(y, Calendar.APRIL, 14, 0, 0, 0); start.set(Calendar.MILLISECOND, 0);
        int by;
        if (c.before(start)) { by = y - 594; start.set(y - 1, Calendar.APRIL, 14, 0, 0, 0); }
        else by = y - 593;
        start.set(Calendar.MILLISECOND, 0);
        Calendar day = (Calendar) c.clone();
        day.set(Calendar.HOUR_OF_DAY, 0); day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0); day.set(Calendar.MILLISECOND, 0);
        int diff = (int) Math.round((day.getTimeInMillis() - start.getTimeInMillis()) / 86400000.0);
        boolean leap = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
        int[] lens = {31,31,31,31,31,30,30,30,30,30, leap ? 30 : 29, 30};
        int m = 0;
        while (m < 11 && diff >= lens[m]) { diff -= lens[m]; m++; }
        return new int[]{diff + 1, m, by};
    }

    /** Tabular (Kuwaiti) Hijri conversion. May differ ±1 day from
     *  local moon sighting. Returns {day, monthIndex0, year}. */
    static int[] hijriDate(Calendar c) {
        int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH) + 1, d = c.get(Calendar.DAY_OF_MONTH);
        int jd = (1461 * (y + 4800 + (m - 14) / 12)) / 4
               + (367 * (m - 2 - 12 * ((m - 14) / 12))) / 12
               - (3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4 + d - 32075;
        int l = jd - 1948440 + 10632;
        int n = (l - 1) / 10631;
        l = l - 10631 * n + 354;
        int j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238);
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29;
        int hm = (24 * l) / 709;
        int hd = l - (709 * hm) / 24;
        int hy = 30 * n + j - 30;
        return new int[]{hd, hm - 1, hy};
    }

    // ---------- Bangladesh government holidays (offline) ----------
    // General + executive-order holidays for 2026-2027, bundled offline.
    // Update this list every year from the Ministry of Public
    // Administration gazette. Islamic dates are moon-dependent and
    // marked সম্ভাব্য. Hill-district-only and bank-only holidays omitted.
    // Format: yyyy-MM-dd|name|moon(1/0)
    private static final String[] HOLIDAYS = {
        "2026-02-04|শবে বরাত|1",
        "2026-02-11|জাতীয় সংসদ নির্বাচন|0",
        "2026-02-12|জাতীয় সংসদ নির্বাচন-পরবর্তী ছুটি|0",
        "2026-02-21|শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস|0",
        "2026-03-17|শবে কদর|1",
        "2026-03-18|ঈদুল ফিতরের ছুটি|1",
        "2026-03-19|ঈদুল ফিতরের ছুটি|1",
        "2026-03-20|জুমাতুল বিদা ও ঈদুল ফিতরের ছুটি|1",
        "2026-03-21|ঈদুল ফিতর|1",
        "2026-03-22|ঈদুল ফিতরের ছুটি|1",
        "2026-03-23|ঈদুল ফিতরের ছুটি|1",
        "2026-03-26|স্বাধীনতা ও জাতীয় দিবস|0",
        "2026-04-14|পহেলা বৈশাখ (বাংলা নববর্ষ)|0",
        "2026-05-01|মে দিবস ও বুদ্ধ পূর্ণিমা|0",
        "2026-05-25|ঈদুল আযহার ছুটি|1",
        "2026-05-26|ঈদুল আযহার ছুটি|1",
        "2026-05-27|ঈদুল আযহার ছুটি|1",
        "2026-05-28|ঈদুল আযহা|1",
        "2026-05-29|ঈদুল আযহার ছুটি|1",
        "2026-05-30|ঈদুল আযহার ছুটি|1",
        "2026-05-31|ঈদুল আযহার ছুটি|1",
        "2026-06-26|আশুরা|1",
        "2026-08-05|জুলাই গণঅভ্যুত্থান দিবস|0",
        "2026-08-26|ঈদে মিলাদুন্নবী (সা.)|1",
        "2026-09-04|জন্মাষ্টমী|0",
        "2026-10-20|দুর্গাপূজা (মহানবমী)|0",
        "2026-10-21|দুর্গাপূজা (বিজয়া দশমী)|0",
        "2026-10-22|দুর্গাপূজার ছুটি|0",
        "2026-11-07|জাতীয় বিপ্লব ও সংহতি দিবস|0",
        "2026-12-16|বিজয় দিবস|0",
        "2026-12-25|বড়দিন|0",
        "2027-01-24|শবে বরাত|1",
        "2027-02-21|শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস|0",
        "2027-03-05|জুমাতুল বিদা|1",
        "2027-03-07|শবে কদর|1",
        "2027-03-08|ঈদুল ফিতরের ছুটি|1",
        "2027-03-09|ঈদুল ফিতরের ছুটি|1",
        "2027-03-10|ঈদুল ফিতর|1",
        "2027-03-11|ঈদুল ফিতরের ছুটি|1",
        "2027-03-12|ঈদুল ফিতরের ছুটি|1",
        "2027-03-26|স্বাধীনতা ও জাতীয় দিবস|0",
        "2027-04-14|পহেলা বৈশাখ (বাংলা নববর্ষ)|0",
        "2027-05-01|মে দিবস|0",
        "2027-05-15|ঈদুল আযহার ছুটি|1",
        "2027-05-16|ঈদুল আযহার ছুটি|1",
        "2027-05-17|ঈদুল আযহা|1",
        "2027-05-18|ঈদুল আযহার ছুটি|1",
        "2027-05-19|ঈদুল আযহার ছুটি|1",
        "2027-05-20|ঈদুল আযহার ছুটি ও বুদ্ধ পূর্ণিমা|1",
        "2027-06-16|আশুরা|1",
        "2027-08-05|জুলাই গণঅভ্যুত্থান দিবস|0",
        "2027-08-15|ঈদে মিলাদুন্নবী (সা.)|1",
        "2027-08-25|জন্মাষ্টমী|0",
        "2027-10-09|দুর্গাপূজা (মহানবমী)|0",
        "2027-10-10|দুর্গাপূজা (বিজয়া দশমী)|0",
        "2027-11-07|জাতীয় বিপ্লব ও সংহতি দিবস|0",
        "2027-12-16|বিজয় দিবস|0",
        "2027-12-25|বড়দিন|0"
    };

    private static String dateKey(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }
    private static String[] holidayOn(String key) {
        for (String h : HOLIDAYS) {
            String[] p = h.split("\\|", -1);
            if (p[0].equals(key)) return p;
        }
        return null;
    }
    private static String holidayName(String[] h) {
        return h[1] + ("1".equals(h[2]) ? " (সম্ভাব্য)" : "");
    }
    static boolean isHolidayToday() {
        Calendar today = Calendar.getInstance();
        int dow = today.get(Calendar.DAY_OF_WEEK);
        return holidayOn(dateKey(today)) != null
            || dow == Calendar.FRIDAY || dow == Calendar.SATURDAY;
    }
    static String holidayLine() {
        Calendar today = Calendar.getInstance();
        String[] todayHol = holidayOn(dateKey(today));
        if (todayHol != null) return "আজ সরকারি ছুটি: " + holidayName(todayHol);
        int dow = today.get(Calendar.DAY_OF_WEEK);
        if (dow == Calendar.FRIDAY || dow == Calendar.SATURDAY)
            return "আজ সাপ্তাহিক ছুটি (" + BN_DAYS[dow - 1] + ")";
        // Not a holiday today: small line with the next holiday
        // (government or weekend, whichever comes first).
        Calendar c = (Calendar) today.clone();
        for (int i = 0; i < 370; i++) {
            c.add(Calendar.DAY_OF_YEAR, 1);
            String[] h = holidayOn(dateKey(c));
            int d = c.get(Calendar.DAY_OF_WEEK);
            if (h != null || d == Calendar.FRIDAY || d == Calendar.SATURDAY) {
                String name = h != null ? holidayName(h) : "সাপ্তাহিক ছুটি";
                String date = BN_DAYS[d - 1] + " " + bnNum(c.get(Calendar.DAY_OF_MONTH))
                    + " " + BN_GREG_MONTHS[c.get(Calendar.MONTH)];
                if (c.get(Calendar.YEAR) != today.get(Calendar.YEAR))
                    date += " " + bnNum(c.get(Calendar.YEAR));
                return "পরবর্তী ছুটি: " + date + " — " + name;
            }
        }
        return "পরবর্তী ছুটি: তথ্য নেই";
    }

    public static String dateHeaderHtml(boolean dark) {
        Calendar c = Calendar.getInstance();
        int dow = c.get(Calendar.DAY_OF_WEEK) - 1;
        int[] bn = banglaDate(c), hj = hijriDate(c);
        String en = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(c.getTime());
        String bnLine = BN_DAYS[dow] + ", " + bnNum(bn[0]) + " " + BN_MONTHS[bn[1]] + " " + bnNum(bn[2])
            + " বঙ্গাব্দ • ঋতু: " + BN_SEASONS[bn[1]];
        String arLine = AR_DAYS[dow] + "، " + arNum(hj[0]) + " " + AR_MONTHS[hj[1]] + " " + arNum(hj[2]) + " هـ";
        String hjEn = hj[0] + " " + AR_MONTHS_EN[hj[1]] + " " + hj[2] + " AH";
        return "<div class='datecard'>"
            + "<div class='drow'><span class='dlab' style='background:#059669'>বাংলা</span>"
            + "<span class='dval'>" + esc(bnLine) + "</span></div>"
            + "<div class='drow'><span class='dlab' style='background:#7C3AED'>العربية</span>"
            + "<span class='dval' dir='rtl'>" + esc(arLine) + "</span>"
            + "<span class='dsub'>" + esc(hjEn) + "</span></div>"
            + "<div class='drow'><span class='dlab' style='background:#2563EB'>English</span>"
            + "<span class='dval'>" + esc(en) + "</span></div>"
            + "<div class='holrow'><span class='dlab' style='background:#D97706'>ছুটি</span>"
            + "<span class='dval'" + (isHolidayToday() ? "" : " style='font-size:11px;font-weight:normal'")
            + ">" + esc(holidayLine()) + "</span></div></div>";
    }

    // ---------- ayat / hadis ----------
    // Bundled offline fallback: well-known texts with verified refs.
    // {type, arabic, bangla, english, reference}
    private static final String[][] FALLBACK = {
        {"আয়াত","قُلْ هُوَ ٱللَّهُ أَحَدٌ",
         "বলুন, তিনি আল্লাহ, এক।",
         "Say: He is Allah, the One.",
         "সূরা আল-ইখলাস ১১২:১ · Surah Al-Ikhlas 112:1"},
        {"আয়াত","إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
         "নিশ্চয়ই কষ্টের সাথে স্বস্তি আছে।",
         "Indeed, with hardship comes ease.",
         "সূরা আশ-শারহ ৯৪:৬ · Surah Ash-Sharh 94:6"},
        {"আয়াত","فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
         "অতএব তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব; আর আমার কৃতজ্ঞতা প্রকাশ করো, অকৃতজ্ঞ হয়ো না।",
         "So remember Me, I will remember you; be grateful to Me and do not deny Me.",
         "সূরা আল-বাকারা ২:১৫২ · Surah Al-Baqarah 2:152"},
        {"আয়াত","وَقُل رَّبِّ زِدْنِى عِلْمًا",
         "আর বলুন: হে আমার রব! আমার জ্ঞান বাড়িয়ে দিন।",
         "And say: My Lord, increase me in knowledge.",
         "সূরা ত্বা-হা ২০:১১৪ · Surah Ta-Ha 20:114"},
        {"হাদিস","إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
         "সকল কাজ নিয়তের ওপর নির্ভরশীল, আর প্রত্যেক ব্যক্তি তাই পাবে যা সে নিয়ত করেছে।",
         "Actions are but by intentions, and every person shall have only that which he intended.",
         "সহীহ বুখারী ১ · Sahih al-Bukhari 1"},
        {"হাদিস","الطُّهُورُ شَطْرُ الْإِيمَانِ",
         "পবিত্রতা ঈমানের অর্ধেক।",
         "Purity is half of faith.",
         "সহীহ মুসলিম ২২৩ · Sahih Muslim 223"},
        {"হাদিস","لَا يُؤْمِنُ أَحَدُكُمْ حَتَّىٰ يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
         "তোমাদের কেউ ততক্ষণ পূর্ণ মুমিন হতে পারবে না, যতক্ষণ না সে তার ভাইয়ের জন্য তা-ই পছন্দ করে যা নিজের জন্য পছন্দ করে।",
         "None of you truly believes until he loves for his brother what he loves for himself.",
         "সহীহ বুখারী ১৩ · Sahih al-Bukhari 13"},
        {"আয়াত","إِنَّ ٱللَّهَ مَعَ ٱلصَّٰبِرِينَ",
         "নিশ্চয়ই আল্লাহ ধৈর্যশীলদের সাথে আছেন।",
         "Indeed, Allah is with the patient.",
         "সূরা আল-বাকারা ২:১৫৩ · Surah Al-Baqarah 2:153"},
    };

    static long hourSlot() { return System.currentTimeMillis() / 21600000L; } // 6-hour slot

    private static JSONObject fallbackItem(long slot) {
        String[] f = FALLBACK[(int) Math.floorMod(slot, FALLBACK.length)];
        try {
            return new JSONObject().put("type", f[0]).put("ar", f[1]).put("bn", f[2])
                .put("en", f[3]).put("ref", f[4])
                .put("slot", slot).put("src", "offline").put("key", "fb:" + f[4]);
        } catch (Exception e) { return new JSONObject(); }
    }

    // Shown-history: a reference once shown is never shown again;
    // the history resets only after the whole collection is used up.
    public static java.util.Set<String> shownSet(SharedPreferences prefs) {
        java.util.Set<String> set = new java.util.HashSet<>();
        try {
            JSONArray a = new JSONArray(prefs.getString("homeShown", "[]"));
            for (int i = 0; i < a.length(); i++) set.add(a.optString(i));
        } catch (Exception ignored) {}
        return set;
    }
    public static void markShown(SharedPreferences prefs, String key) {
        if (key == null || key.isEmpty()) return;
        java.util.Set<String> set = shownSet(prefs);
        if (set.add(key))
            prefs.edit().putString("homeShown", new JSONArray(set).toString()).apply();
    }

    /** Current 6-hour item: cached online item if for this slot,
     *  else bundled fallback rotated, skipping already-shown. */
    public static JSONObject currentItem(SharedPreferences prefs) {
        long slot = hourSlot();
        try {
            String s = prefs.getString("homeCard", "");
            if (!s.isEmpty()) {
                JSONObject o = new JSONObject(s);
                if (o.optLong("slot", -1) == slot) return o;
            }
        } catch (Exception ignored) {}
        java.util.Set<String> shown = shownSet(prefs);
        int start = (int) Math.floorMod(slot, FALLBACK.length);
        for (int i = 0; i < FALLBACK.length; i++) {
            JSONObject o = fallbackItem(slot + i);
            if (!shown.contains(o.optString("key"))) {
                try { o.put("slot", slot); } catch (Exception ignored) {}
                markShown(prefs, o.optString("key"));
                prefs.edit().putString("homeCard", o.toString()).apply();
                return o;
            }
        }
        // Whole bundled collection shown: reset history, start again.
        prefs.edit().remove("homeShown").apply();
        JSONObject o = fallbackItem(slot);
        markShown(prefs, o.optString("key"));
        prefs.edit().putString("homeCard", o.toString()).apply();
        return o;
    }

    /** A new unseen bundled item (offline fallback after a failed
     *  net fetch). Never repeats until the bundle is exhausted. */
    public static JSONObject nextFallback(SharedPreferences prefs) {
        long slot = hourSlot();
        String curKey = "";
        try { curKey = new JSONObject(prefs.getString("homeCard", "{}")).optString("key"); }
        catch (Exception ignored) {}
        java.util.Set<String> shown = shownSet(prefs);
        int start = new Random().nextInt(FALLBACK.length);
        for (int i = 0; i < FALLBACK.length; i++) {
            JSONObject o = fallbackItem(slot);
            String[] f = FALLBACK[(start + i) % FALLBACK.length];
            try {
                o.put("type", f[0]).put("ar", f[1]).put("bn", f[2]).put("en", f[3])
                 .put("ref", f[4]).put("key", "fb:" + f[4]);
            } catch (Exception ignored) {}
            if (!shown.contains(o.optString("key")) && !o.optString("key").equals(curKey)) {
                markShown(prefs, o.optString("key"));
                prefs.edit().putString("homeCard", o.toString()).apply();
                return o;
            }
        }
        prefs.edit().remove("homeShown").apply();
        JSONObject o = fallbackItem(slot);
        if (o.optString("key").equals(curKey)) o = fallbackItem(slot + 1);
        try { o.put("slot", slot); } catch (Exception ignored) {}
        markShown(prefs, o.optString("key"));
        prefs.edit().putString("homeCard", o.toString()).apply();
        return o;
    }

    public static boolean needsFetch(SharedPreferences prefs) {
        try {
            String s = prefs.getString("homeCard", "");
            if (s.isEmpty()) return true;
            JSONObject o = new JSONObject(s);
            return o.optLong("slot", -1) != hourSlot() || !"online".equals(o.optString("src"));
        } catch (Exception e) { return true; }
    }

    private static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(8000);
        c.setRequestProperty("User-Agent", "SoftBrowser/2.3");
        c.setRequestProperty("Accept", "application/json");
        if (c.getResponseCode() != 200) { c.disconnect(); throw new IOException("HTTP " + c.getResponseCode()); }
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder b = new StringBuilder(); String line;
            while ((line = r.readLine()) != null) b.append(line);
            return b.toString();
        } finally { c.disconnect(); }
    }

    /** Fetch a fresh item for the current hour slot from free APIs.
     *  Alternate ayat / hadis by slot. Returns null on failure. */
    public static JSONObject fetchItem(long slot, java.util.Set<String> shown) {
        return fetchItem(slot, shown, slot % 2 != 0);
    }

    /** Fresh random item from the net (never seeded, so every
     *  'নতুন' click really fetches a new one). wantHadis picks the
     *  type; shown-history is always respected. Null on failure. */
    public static JSONObject fetchItem(long slot, java.util.Set<String> shown, boolean wantHadis) {
        Random rnd = new Random();
        try {
            if (!wantHadis) { // Quran ayat
              for (int attempt = 0; attempt < 6; attempt++) {
                int ayah = 1 + rnd.nextInt(6236);
                for (int t = 0; t < 50 && shown.contains("ayat:" + ayah); t++)
                    ayah = 1 + rnd.nextInt(6236);
                if (shown.contains("ayat:" + ayah)) continue;
                JSONObject root = new JSONObject(get(
                    "https://api.alquran.cloud/v1/ayah/" + ayah
                    + "/editions/quran-uthmani,bn.bengali,en.asad"));
                JSONArray data = root.getJSONArray("data");
                if (data.length() < 3) continue;
                if (data.getJSONObject(0).optString("text").length() > 900
                        || data.getJSONObject(1).optString("text").length() > 900) continue;
                JSONObject ar = data.getJSONObject(0);
                JSONObject surah = ar.getJSONObject("surah");
                String ref = "সূরা " + surah.optString("englishName") + " "
                    + bnNum(surah.optInt("number")) + ":" + bnNum(ar.optInt("numberInSurah"))
                    + " · Surah " + surah.optString("englishName") + " "
                    + surah.optInt("number") + ":" + ar.optInt("numberInSurah")
                    + " (" + surah.optString("revelationType") + ")";
                return new JSONObject().put("type", "আয়াত")
                    .put("ar", ar.optString("text"))
                    .put("bn", data.getJSONObject(1).optString("text"))
                    .put("en", data.getJSONObject(2).optString("text"))
                    .put("ref", ref)
                    .put("slot", slot).put("src", "online").put("key", "ayat:" + ayah);
              }
              return null;
            } else { // Hadis (Bukhari / Muslim)
                boolean bukhari = rnd.nextBoolean();
                String book = bukhari ? "bukhari" : "muslim";
                String bookBn = bukhari ? "সহীহ বুখারী" : "সহীহ মুসলিম";
                String bookEn = bukhari ? "Sahih al-Bukhari" : "Sahih Muslim";
                int max = bukhari ? 7563 : 3033;
                for (int attempt = 0; attempt < 8; attempt++) {
                    int num = 1 + rnd.nextInt(max);
                    if (shown.contains("hadis:" + book + ":" + num)) continue;
                    try {
                        String base = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/";
                        JSONObject ar = new JSONObject(get(base + "ara-" + book + "/" + num + ".json"));
                        JSONObject bn = new JSONObject(get(base + "ben-" + book + "/" + num + ".json"));
                        JSONObject en = new JSONObject(get(base + "eng-" + book + "/" + num + ".json"));
                        String arT = ar.getJSONArray("hadiths").getJSONObject(0).optString("text");
                        String bnT = bn.getJSONArray("hadiths").getJSONObject(0).optString("text");
                        String enT = en.getJSONArray("hadiths").getJSONObject(0).optString("text");
                        if (arT.isEmpty() || bnT.isEmpty() || enT.isEmpty()) continue;
                        if (arT.length() > 900 || bnT.length() > 900 || enT.length() > 900) continue;
                        return new JSONObject().put("type", "হাদিস")
                            .put("ar", arT).put("bn", bnT).put("en", enT)
                            .put("ref", bookBn + " " + bnNum(num) + " · " + bookEn + " " + num)
                            .put("slot", slot).put("src", "online")
                            .put("key", "hadis:" + book + ":" + num);
                    } catch (Exception ignored) {}
                }
                return null;
            }
        } catch (Exception e) { return null; }
    }

    public static String cardHtml(SharedPreferences prefs, boolean dark) {
        JSONObject o = currentItem(prefs);
        String src = "online".equals(o.optString("src")) ? "🌐 অনলাইন থেকে" : "📦 অফলাইন সংগ্রহ";
        return "<div class='qcard' id='qcard'>"
            + "<div class='qhead'><span class='qbadge'>" + esc(o.optString("type")) + "</span>"
            + "<span class='qsrc' id='qsrc'>" + src + "</span>"
            + "<button class='qref' id='qnew' onclick='SoftBridge.refreshHomeCard()'>⟳ নতুন</button></div>"
            + "<div class='qar' dir='rtl'>" + esc(o.optString("ar")) + "</div>"
            + "<div class='qbn'>" + esc(o.optString("bn")) + "</div>"
            + "<div class='qen'>" + esc(o.optString("en")) + "</div>"
            + "<div class='qref2'>📖 " + esc(o.optString("ref")) + "</div>"
            + "</div>";
    }

    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
