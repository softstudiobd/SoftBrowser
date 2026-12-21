// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (c) 2026 Razibul Islam
package com.softstudio.softbrowser;

import android.content.Context;
import android.os.Build;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class CrashLog {
    private CrashLog() {}
    private static File logFile(Context c) { return new File(c.getFilesDir(), "crash_log.txt"); }
    private static File pendingFile(Context c) { return new File(c.getFilesDir(), "crash_pending"); }

    public static void install(final Context ctx) {
        final Context app = ctx.getApplicationContext();
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try { write(app, thread, error); } catch (Throwable ignored) {}
            if (prev != null) prev.uncaughtException(thread, error);
            else { android.os.Process.killProcess(android.os.Process.myPid()); System.exit(10); }
        });
    }

    private static void write(Context c, Thread thread, Throwable error) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("Soft Browser crash log\n");
        sb.append("Time: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())).append("\n");
        String ver = "2.0.2";
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            ver = pi.versionName + " (" + (Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode) + ")";
        } catch (Throwable ignored) {}
        sb.append("App: Soft Browser ").append(ver).append("\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Device: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
          .append(" / ").append(Build.DEVICE).append("\n");
        sb.append("Thread: ").append(thread == null ? "?" : thread.getName()).append("\n\n");
        StringWriter sw = new StringWriter();
        if (error != null) error.printStackTrace(new PrintWriter(sw));
        sb.append(sw.toString());
        FileOutputStream out = new FileOutputStream(logFile(c));
        out.write(sb.toString().getBytes(StandardCharsets.UTF_8)); out.close();
        FileOutputStream p = new FileOutputStream(pendingFile(c));
        p.write(1); p.close();
    }

    public static boolean hasPending(Context c) { return pendingFile(c).exists() && logFile(c).exists(); }
    public static void clearPending(Context c) { try { pendingFile(c).delete(); } catch (Throwable ignored) {} }
    public static void clearAll(Context c) {
        try { pendingFile(c).delete(); } catch (Throwable ignored) {}
        try { logFile(c).delete(); } catch (Throwable ignored) {}
    }
    public static String read(Context c) {
        try {
            File f = logFile(c);
            if (!f.exists()) return "";
            byte[] b = ProfileStore.readAll(new FileInputStream(f));
            String s = new String(b, StandardCharsets.UTF_8);
            return s.length() > 60000 ? s.substring(0, 60000) + "\n...(truncated)" : s;
        } catch (Throwable e) { return ""; }
    }
}
