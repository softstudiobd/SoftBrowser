// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (c) 2026 Razibul Islam
package com.softstudio.softbrowser;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ProfileStore {
    public static class Profile {
        public String id, name;
        public LinkedHashMap<String, List<String>> fields = new LinkedHashMap<>();
        public String photoPath = "", signaturePath = "";
        // Exact-resolution photo/signature variants, NO auto-resize:
        // each entry {kind(photo|signature), width, height,
        //             maxKB(0=none), format(jpg|png), path}
        // A 300x300 photo only fills a 300x300 requirement; a
        // 600x600 requirement needs its own saved 600x600 file.
        public List<String[]> imageVariants = new ArrayList<>();
        public String[] variantFor(String kind, int w, int h, int maxKB, String format) {
            for (String[] v : imageVariants) {
                if (v == null || v.length < 6 || v[0] == null || v[1] == null || v[2] == null || v[4] == null || v[5] == null) continue;
                if (!v[0].equals(kind)) continue;
                if (w > 0 && !v[1].equals(String.valueOf(w))) continue;
                if (h > 0 && !v[2].equals(String.valueOf(h))) continue;
                if (format != null && !format.isEmpty() && !v[4].equals(format)) continue;
                if (maxKB > 0) {
                    try { if (new java.io.File(v[5]).length() > (long) maxKB * 1024) continue; }
                    catch (Exception e) { continue; }
                }
                if (new java.io.File(v[5]).exists()) return v;
            }
            return null;
        }
        public void saveVariant(String kind, int w, int h, int maxKB, String format, String path) {
            if (kind == null || w <= 0 || h <= 0 || path == null || path.isEmpty()) return;
            String fmt = "png".equals(format) ? "png" : "jpg";
            for (String[] v : imageVariants) {
                if (v == null || v.length < 6 || v[0] == null || v[1] == null || v[2] == null || v[4] == null) continue;
                if (v[0].equals(kind) && v[1].equals(String.valueOf(w))
                        && v[2].equals(String.valueOf(h)) && v[4].equals(fmt)) {
                    v[3] = String.valueOf(Math.max(0, maxKB)); v[5] = path; return;
                }
            }
            imageVariants.add(new String[]{kind, String.valueOf(w), String.valueOf(h),
                String.valueOf(Math.max(0, maxKB)), fmt, path});
        }
        // Per-site saved logins (local device storage only):
        // each entry {domain, username, password}
        public List<String[]> logins = new ArrayList<>();
        // Change history (newest last, capped): {tsMillis, field, old, new, source}
        public List<String[]> history = new ArrayList<>();
        public void recordHistory(String field, String oldV, String newV, String source) {
            if (field == null) return;
            String o = oldV == null ? "" : oldV.trim();
            String n = newV == null ? "" : newV.trim();
            if (o.equals(n)) return;
            String fl = field.toLowerCase(Locale.ROOT);
            if (fl.contains("password") || fl.contains("login")) {
                if (!o.isEmpty()) o = "••••••";
                if (!n.isEmpty()) n = "••••••";
            }
            if (o.length() > 120) o = o.substring(0, 120) + "…";
            if (n.length() > 120) n = n.substring(0, 120) + "…";
            history.add(new String[]{String.valueOf(System.currentTimeMillis()),
                field, o, n, source == null ? "" : source});
            while (history.size() > 200) history.remove(0);
        }
        // Remembered photo/signature requirements per site, learned
        // once (detected from the page or chosen by the user) and
        // then always auto-applied on that site:
        // each entry {domain, kind(photo|signature), width, height,
        //             maxKB(0=none), format(jpg|png)}
        public List<String[]> siteImageRules = new ArrayList<>();
        public String[] imageRuleFor(String domain, String kind) {
            if (domain == null || kind == null) return null;
            for (String[] r : siteImageRules)
                if (r != null && r.length >= 6 && r[0] != null && r[1] != null && r[0].equalsIgnoreCase(domain) && r[1].equals(kind)) return r;
            return null;
        }
        public void saveImageRule(String domain, String kind, int w, int h,
                                  int maxKB, String format) {
            if (domain == null || domain.isEmpty() || kind == null || w <= 0 || h <= 0) return;
            String[] r = imageRuleFor(domain, kind);
            if (r == null) {
                r = new String[6];
                siteImageRules.add(r);
            }
            r[0] = domain; r[1] = kind;
            r[2] = String.valueOf(w); r[3] = String.valueOf(h);
            r[4] = String.valueOf(Math.max(0, maxKB));
            r[5] = "png".equals(format) ? "png" : "jpg";
        }
        public Profile(String id, String name) { this.id = id; this.name = name; }
        public void add(String key, String value) {
            if (key == null || value == null) return;
            key = key.trim(); value = value.trim();
            if (key.isEmpty() || value.isEmpty()) return;
            List<String> l = fields.get(key);
            if (l == null) { l = new ArrayList<>(); fields.put(key, l); }
            if (!l.contains(value)) l.add(value);
        }
        // Editing a field in a form edits the profile: replace the old
        // value in place, otherwise make the new value the primary (first).
        public void update(String key, String oldValue, String newValue) {
            if (key == null || newValue == null) return;
            key = key.trim(); newValue = newValue.trim();
            if (key.isEmpty() || newValue.isEmpty()) return;
            List<String> l = fields.get(key);
            if (l == null) { l = new ArrayList<>(); fields.put(key, l); }
            if (oldValue != null && !oldValue.trim().isEmpty()
                    && !oldValue.trim().equals(newValue) && l.contains(oldValue.trim())) {
                l.set(l.indexOf(oldValue.trim()), newValue);
                // drop duplicate if newValue also existed elsewhere
                for (int i = l.size() - 1; i >= 0; i--)
                    if (l.get(i).equals(newValue) && i != l.indexOf(newValue)) l.remove(i);
            } else {
                l.remove(newValue);
                l.add(0, newValue);
            }
        }
        public JSONObject toJson() throws Exception {
            JSONObject o = new JSONObject();
            o.put("id", id); o.put("name", name);
            o.put("photo", photoPath); o.put("signature", signaturePath);
            JSONObject f = new JSONObject();
            for (Map.Entry<String, List<String>> e : fields.entrySet())
                f.put(e.getKey(), new JSONArray(e.getValue()));
            o.put("fields", f);
            JSONArray lg = new JSONArray();
            for (String[] e : logins) if (e != null && e.length >= 3) lg.put(new JSONObject()
                .put("domain", e[0]).put("username", e[1]).put("password", e[2]));
            o.put("logins", lg);
            JSONArray ir = new JSONArray();
            for (String[] e : siteImageRules) if (e != null && e.length >= 6) ir.put(new JSONObject()
                .put("domain", e[0]).put("kind", e[1])
                .put("w", e[2]).put("h", e[3])
                .put("maxKB", e[4]).put("format", e[5]));
            o.put("siteImageRules", ir);
            JSONArray iv = new JSONArray();
            for (String[] e : imageVariants) if (e != null && e.length >= 6) iv.put(new JSONObject()
                .put("kind", e[0]).put("w", e[1]).put("h", e[2])
                .put("maxKB", e[3]).put("format", e[4]).put("path", e[5]));
            o.put("imageVariants", iv);
            JSONArray hs = new JSONArray();
            for (String[] e : history) if (e != null && e.length >= 5) hs.put(new JSONObject()
                .put("ts", e[0]).put("field", e[1]).put("old", e[2])
                .put("new", e[3]).put("source", e[4]));
            o.put("history", hs);
            return o;
        }
        public static Profile fromJson(JSONObject o) throws Exception {
            Profile p = new Profile(o.optString("id"), o.optString("name"));
            p.photoPath = o.optString("photo"); p.signaturePath = o.optString("signature");
            JSONObject f = o.optJSONObject("fields");
            if (f != null) {
                Iterator<String> it = f.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    List<String> l = new ArrayList<>();
                    JSONArray a = f.optJSONArray(k);
                    if (a != null) {
                        for (int i = 0; i < a.length(); i++) {
                            String v = a.optString(i, "").trim();
                            if (!v.isEmpty()) l.add(v);
                        }
                    } else {
                        String v = f.optString(k, "").trim();
                        if (!v.isEmpty()) l.add(v);
                    }
                    if (!l.isEmpty()) p.fields.put(k, l);
                }
            }
            // Flat backup shape: field keys at the top level.
            if (p.fields.isEmpty()) {
                Iterator<String> it = o.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.equals("id") || k.equals("name") || k.equals("photo")
                            || k.equals("signature") || k.equals("logins")
                            || k.equals("history") || k.equals("fields")
                            || k.endsWith("_b64") || k.equals("imageVariants")
                            || k.equals("siteImageRules")) continue;
                    String v = o.optString(k, "").trim();
                    if (!v.isEmpty()) {
                        List<String> l = new ArrayList<>(); l.add(v);
                        p.fields.put(k, l);
                    }
                }
            }
            JSONArray lg = o.optJSONArray("logins");
            if (lg != null) for (int i = 0; i < lg.length(); i++) {
                JSONObject e = lg.optJSONObject(i);
                if (e != null) p.logins.add(new String[]{
                    e.optString("domain"), e.optString("username"), e.optString("password")});
            }
            JSONArray ir = o.optJSONArray("siteImageRules");
            if (ir != null) for (int i = 0; i < ir.length(); i++) {
                JSONObject e = ir.optJSONObject(i);
                if (e != null) p.siteImageRules.add(new String[]{
                    e.optString("domain"), e.optString("kind"),
                    e.optString("w"), e.optString("h"),
                    e.optString("maxKB"), e.optString("format", "jpg")});
            }
            JSONArray iv = o.optJSONArray("imageVariants");
            if (iv != null) for (int i = 0; i < iv.length(); i++) {
                JSONObject e = iv.optJSONObject(i);
                if (e != null) p.imageVariants.add(new String[]{
                    e.optString("kind"), e.optString("w"), e.optString("h"),
                    e.optString("maxKB"), e.optString("format", "jpg"), e.optString("path")});
            }
            JSONArray hs = o.optJSONArray("history");
            if (hs != null) for (int i = 0; i < hs.length(); i++) {
                JSONObject e = hs.optJSONObject(i);
                if (e != null) p.history.add(new String[]{
                    e.optString("ts"), e.optString("field"), e.optString("old"),
                    e.optString("new"), e.optString("source")});
            }
            while (p.history.size() > 200) p.history.remove(0);
            return p;
        }
    }

    // canonical key -> label shown in editor
    public static final String[][] FIELD_DEFS = {
        {"name_en","Name (English)"},{"name_bn","নাম (বাংলা)"},
        {"father_en","Father's Name (EN)"},{"father_bn","পিতার নাম (বাংলা)"},
        {"mother_en","Mother's Name (EN)"},{"mother_bn","মাতার নাম (বাংলা)"},
        {"dob","Date of Birth (DD-MM-YYYY)"},{"nid","National ID (NID)"},
        {"birth_reg","Birth Registration No"},{"mobile","Mobile Number"},
        {"email","Email"},{"gender","Gender"},{"religion","Religion"},
        {"marital","Marital Status"},{"nationality","Nationality"},
        {"care_of","Care Of"},{"village","Village / Road / House"},
        {"post_office","Post Office"},{"post_code","Post Code"},
        {"upazila","Upazila / Thana"},{"district","District"},
        {"ssc_exam","SSC/Dakhil Exam"},{"ssc_board","SSC Board"},
        {"ssc_roll","SSC Roll"},{"ssc_result","SSC Result/GPA"},
        {"ssc_group","SSC Group"},{"ssc_year","SSC Passing Year"},
        {"diploma_exam","Diploma Exam"},{"diploma_board","Diploma Board"},
        {"diploma_roll","Diploma Roll"},{"diploma_result","Diploma Result/CGPA"},
        {"diploma_subject","Diploma Subject"},{"diploma_year","Diploma Passing Year"},
        {"org","Organization (Experience)"},{"designation","Designation"},
        {"exp_from","Experience From (DD/MM/YYYY)"},{"exp_to","Experience To (DD/MM/YYYY)"},
        {"exp_desc","Job Description"},
        {"quota","Quota"},{"division","Division"},
        {"pres_division","Present Division"},{"pres_district","Present District"},
        {"pres_upazila","Present Upazila/Thana"},{"pres_post_office","Present Post Office"},
        {"pres_post_code","Present Post Code"},{"pres_village","Present Village/Road/House"},
        {"perm_division","Permanent Division"},{"perm_district","Permanent District"},
        {"perm_upazila","Permanent Upazila/Thana"},{"perm_post_office","Permanent Post Office"},
        {"perm_post_code","Permanent Post Code"},{"perm_village","Permanent Village/Road/House"},
        {"hsc_exam","HSC/Alim Exam"},{"hsc_board","HSC Board"},{"hsc_roll","HSC Roll"},
        {"hsc_reg","HSC Registration"},{"hsc_result","HSC Result/GPA"},
        {"hsc_group","HSC Group"},{"hsc_year","HSC Passing Year"},
        {"ssc_reg","SSC Registration"},{"diploma_reg","Diploma Registration"},
        {"degree_exam","Degree/Honours Exam"},{"degree_board","University"},
        {"degree_subject","Degree Subject"},{"degree_year","Degree Passing Year"},
        {"degree_result","Degree Result/CGPA"},{"degree_roll","Degree Roll"},
        {"training","Training"},{"language","Language Skill"},
        {"computer","Computer Skill"},{"height","Height"},{"weight","Weight"},
        {"blood","Blood Group"},{"duration","Course Duration"}
    };

    private final Context ctx;
    public List<Profile> profiles = new ArrayList<>();
    public String activeId = "";

    public ProfileStore(Context ctx) { this.ctx = ctx.getApplicationContext(); load(); }

    private File file() { return new File(ctx.getFilesDir(), "profiles.json"); }

    public void load() {
        profiles.clear();
        boolean fileExisted = file().exists();
        try {
            File f = file();
            if (f.exists()) {
                String s = new String(readAll(new FileInputStream(f)), StandardCharsets.UTF_8);
                JSONObject o = new JSONObject(s);
                activeId = o.optString("active");
                JSONArray a = o.optJSONArray("profiles");
                if (a != null) for (int i = 0; i < a.length(); i++)
                    profiles.add(Profile.fromJson(a.getJSONObject(i)));
            }
        } catch (Exception ignored) {}
        // No bundled/default profile: fresh installs start with NO
        // profile. The first website form fill-up auto-creates one,
        // or the user restores from a backup file. Existing profile
        // data from earlier versions is loaded unchanged (not wiped).
        if (active() == null && !profiles.isEmpty()) activeId = profiles.get(0).id;
        if (mergeDuplicates()) save();
    }

    // Identity key for duplicate detection: NID, else mobile+name,
    // else normalized name (profile title / name fields). Empty
    // unnamed profiles are never auto-merged.
    private static String identityKey(Profile p) {
        String nid = digits(first(p, "nid"));
        if (nid.length() >= 6) return "nid:" + nid;
        String mob = digits(first(p, "mobile"));
        String name = norm(!first(p, "name_en").isEmpty() ? first(p, "name_en")
            : !first(p, "name_bn").isEmpty() ? first(p, "name_bn") : p.name);
        if (mob.length() >= 6 && !name.isEmpty() && !"my profile".equals(name))
            return "mob:" + mob + "|" + name;
        if (!name.isEmpty() && !"my profile".equals(name) && !"profile".equals(name))
            return "name:" + name;
        return "";
    }
    private static int fieldCount(Profile p) {
        int n = 0;
        for (List<String> l : p.fields.values()) if (l != null) n += l.size();
        return n + p.logins.size() * 2 + p.imageVariants.size() * 2;
    }
    // Merge duplicate profiles (same identity/name) into one: keep
    // the richest (active wins ties), union fields/logins/variants/
    // rules/history, delete the duplicates. Returns true if changed.
    public boolean mergeDuplicates() {
        boolean changed = false;
        boolean again = true;
        while (again) {
            again = false;
            outer:
            for (int i = 0; i < profiles.size(); i++) {
                String ki = identityKey(profiles.get(i));
                if (ki.isEmpty()) continue;
                for (int j = i + 1; j < profiles.size(); j++) {
                    if (!ki.equals(identityKey(profiles.get(j)))) continue;
                    Profile a = profiles.get(i), b = profiles.get(j);
                    Profile keep, drop;
                    if (b.id.equals(activeId) && !a.id.equals(activeId)) { keep = b; drop = a; }
                    else if (fieldCount(b) > fieldCount(a) && !a.id.equals(activeId)) { keep = b; drop = a; }
                    else { keep = a; drop = b; }
                    mergeInto(keep, drop);
                    if (drop.id.equals(activeId)) activeId = keep.id;
                    profiles.remove(drop);
                    changed = true; again = true;
                    break outer;
                }
            }
        }
        return changed;
    }
    public void mergeInto(Profile keep, Profile drop) {
        for (Map.Entry<String, List<String>> e : drop.fields.entrySet())
            if (e.getValue() != null) for (String v : e.getValue()) keep.add(e.getKey(), v);
        for (String[] e : drop.logins) {
            if (e == null || e.length < 3) continue;
            boolean found = false;
            for (String[] k : keep.logins)
                if (k != null && k.length >= 3 && k[0] != null && k[1] != null
                        && k[0].equalsIgnoreCase(e[0]) && k[1].equals(e[1])) { found = true; break; }
            if (!found) keep.logins.add(e);
        }
        for (String[] v : drop.imageVariants)
            if (v != null && v.length >= 6 && keep.variantFor(v[0],
                    parseInt(v[1]), parseInt(v[2]), 0, v[4]) == null)
                keep.saveVariant(v[0], parseInt(v[1]), parseInt(v[2]),
                    parseInt(v[3]), v[4], v[5]);
        for (String[] r : drop.siteImageRules)
            if (r != null && r.length >= 6 && keep.imageRuleFor(r[0], r[1]) == null)
                keep.saveImageRule(r[0], r[1], parseInt(r[2]), parseInt(r[3]),
                    parseInt(r[4]), r[5]);
        if ((keep.photoPath == null || keep.photoPath.isEmpty())
                && drop.photoPath != null && !drop.photoPath.isEmpty())
            keep.photoPath = drop.photoPath;
        if ((keep.signaturePath == null || keep.signaturePath.isEmpty())
                && drop.signaturePath != null && !drop.signaturePath.isEmpty())
            keep.signaturePath = drop.signaturePath;
        keep.history.addAll(drop.history);
        keep.history.sort((x, y) -> Long.compare(parseLong(x[0]), parseLong(y[0])));
        while (keep.history.size() > 200) keep.history.remove(0);
        keep.recordHistory("profile", drop.name, keep.name, "duplicate-merge");
    }
    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
    private static long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0; }
    }

    public void save() {
        try {
            JSONObject o = new JSONObject();
            o.put("active", activeId);
            JSONArray a = new JSONArray();
            for (Profile p : profiles) a.put(p.toJson());
            o.put("profiles", a);
            FileOutputStream out = new FileOutputStream(file());
            out.write(o.toString().getBytes(StandardCharsets.UTF_8)); out.close();
        } catch (Exception ignored) {}
    }

    public Profile active() {
        for (Profile p : profiles) if (p != null && p.id != null && p.id.equals(activeId)) return p;
        return profiles.isEmpty() ? null : profiles.get(0);
    }

    // Auto-create a profile on first form submit if none exists.
    public Profile ensureActive() {
        Profile p = active();
        if (p == null) {
            p = new Profile("p" + System.currentTimeMillis(), "My Profile");
            profiles.add(p);
            activeId = p.id;
            p.recordHistory("profile", "", p.name, "auto-create");
            save();
        }
        return p;
    }

    // ---- Fully automatic profile detection from website form data ----
    // No manual profile entry is ever required: filling a form creates
    // the profile (when none exists) and keeps it updated; data that
    // clearly belongs to a different person creates a separate profile
    // instead of overwriting the existing one.
    public static class ResolveResult {
        public Profile profile; public boolean created;
        ResolveResult(Profile p, boolean c) { profile = p; created = c; }
    }
    private static String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
    private static String digits(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }
    private static String first(Profile p, String key) {
        List<String> l = p.fields.get(key);
        return (l == null || l.isEmpty()) ? "" : l.get(0);
    }
    private static boolean sameName(String a, String b) {
        a = norm(a); b = norm(b);
        return !a.isEmpty() && !b.isEmpty() && (a.equals(b) || a.contains(b) || b.contains(a));
    }
    // Identity score of form data vs a profile: >0 same person,
    // <0 clearly different person, 0 not enough identity info.
    private static int identityScore(Profile p, Map<String, String> d) {
        String nidD = digits(d.get("nid")), nidP = digits(first(p, "nid"));
        if (!nidD.isEmpty() && !nidP.isEmpty())
            return nidD.equals(nidP) ? 10 : -10;
        int score = 0;
        String mobD = digits(d.get("mobile")), mobP = digits(first(p, "mobile"));
        boolean mobBoth = mobD.length() >= 6 && mobP.length() >= 6;
        if (mobBoth) score += mobD.equals(mobP) ? 4 : -4;
        String emD = norm(d.get("email")), emP = norm(first(p, "email"));
        if (!emD.isEmpty() && !emP.isEmpty()) score += emD.equals(emP) ? 3 : -3;
        String nameD = d.containsKey("name_en") ? d.get("name_en") : d.get("name_bn");
        String nameP = !first(p, "name_en").isEmpty() ? first(p, "name_en") : first(p, "name_bn");
        if (!norm(nameD).isEmpty() && !norm(nameP).isEmpty())
            score += sameName(nameD, nameP) ? 3 : -3;
        String dobD = digits(d.get("dob")), dobP = digits(first(p, "dob"));
        if (dobD.length() == 8 && dobP.length() == 8)
            score += dobD.equals(dobP) ? 1 : -1;
        return score;
    }
    private static boolean hasIdentity(Profile p) {
        return !first(p, "name_en").isEmpty() || !first(p, "name_bn").isEmpty()
            || !first(p, "nid").isEmpty() || !first(p, "mobile").isEmpty();
    }
    private String displayNameFor(Map<String, String> d) {
        String n = d.get("name_en");
        if (n == null || n.trim().isEmpty()) n = d.get("name_bn");
        return (n == null || n.trim().isEmpty()) ? "My Profile" : n.trim();
    }
    // Form data ALWAYS edits the one active profile in place.
    // A new profile is created only when none exists yet, or when
    // the user manually taps "New profile" / imports one. Different
    // values in a form are edits/corrections of the same profile,
    // never a reason to spawn another profile (that was the
    // duplicate-profile bug: identity-mismatch auto-creation).
    public ResolveResult resolveForData(Map<String, String> d) {
        if (profiles.isEmpty()) {
            Profile p = new Profile("p" + System.currentTimeMillis(), displayNameFor(d));
            profiles.add(p); activeId = p.id;
            p.recordHistory("profile", "", p.name, "auto-create");
            save();
            return new ResolveResult(p, true);
        }
        Profile act = active();
        if (act == null) act = ensureActive();
        return new ResolveResult(act, false);
    }
    // Apply detected form data; keep the profile title in sync with
    // the name field automatically.
    public void applyData(Profile p, Map<String, String> d,
                          String changedKey, String oldValue) {
        applyData(p, d, changedKey, oldValue, "auto");
    }
    public void applyData(Profile p, Map<String, String> d,
                          String changedKey, String oldValue, String source) {
        for (Map.Entry<String, String> e : d.entrySet()) {
            String before = first(p, e.getKey());
            if (e.getKey().equals(changedKey)) p.update(e.getKey(), oldValue, e.getValue());
            else p.update(e.getKey(), "", e.getValue());
            String after = first(p, e.getKey());
            if (!before.equals(after))
                p.recordHistory(e.getKey(), before, after, source);
        }
        String n = displayNameFor(d);
        if (!"My Profile".equals(n) && (p.name == null || p.name.trim().isEmpty()
                || "My Profile".equals(p.name) || sameName(p.name, n)
                || d.containsKey("name_en") || d.containsKey("name_bn")))
            { String oldName = p.name; p.name = n;
              p.recordHistory("profile_name", oldName, n, source); }
        save();
    }

    // Save/update a login for a site domain in the active profile
    // (auto-creating the profile if none). Local storage only.
    public void saveLogin(String domain, String username, String password) {
        if (domain == null || domain.isEmpty() || password == null || password.isEmpty()) return;
        Profile p = ensureActive();
        for (String[] e : p.logins) {
            if (e != null && e.length >= 3 && e[0] != null && e[1] != null && e[0].equalsIgnoreCase(domain)
                    && e[1].equals(username == null ? "" : username)) {
                if (!password.equals(e[2]))
                    p.recordHistory("login:" + domain, e[2], password, "auto");
                e[2] = password; save(); return;
            }
        }
        p.logins.add(new String[]{domain, username == null ? "" : username, password});
        p.recordHistory("login:" + domain, "", password, "auto");
        save();
    }
    public String[] loginFor(String domain) {
        Profile p = active();
        if (p == null || domain == null) return null;
        String[] found = null;
        for (String[] e : p.logins)
            if (e != null && e.length >= 3 && e[0] != null && e[0].equalsIgnoreCase(domain)) found = e;
        return found;
    }

    public static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192]; int n;
        while ((n = in.read(b)) > 0) o.write(b, 0, n);
        in.close(); return o.toByteArray();
    }
}
