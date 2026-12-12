package com.liquid.notch;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** Pictures and GIFs you upload to the repo folders (shown to every user), and app updates from the GitHub release. */
final class Remote {
    private Remote() {}
    static final String POPUP = "notification-popup-gif-pic", UPDATE = "update-popup-gif-pic", SPLASH = "splash-pic", BGALLOW = "background-allow-gif-pic",
            CREDIT = "credit-gif-pic", LOGO = "app-logo-pic",
            A11Y = "accessibility-gif-pic", NACCESS = "notification-access-gif-pic", FULL = "full-control-gif-pic", BGACT = "background-activity-gif-pic";   // shown before each setup step
    static final String[] ALL = {SPLASH, POPUP, UPDATE, BGALLOW, CREDIT, LOGO, A11Y, NACCESS, FULL, BGACT};

    static String base() {
        String r = BuildConfig.REPO; if (r == null || r.isEmpty() || !r.contains("/")) return null;
        return "https://raw.githubusercontent.com/" + r + "/" + BuildConfig.BRANCH + "/";
    }

    /** The newest picture of a folder, downloaded once and kept. Blocking: call from a background thread. */
    static File fetch(Context c, String folder) {
        P.init(c); String b = base(); if (b == null) return cached(c, folder);
        Feeds.Pic p = Feeds.pic(Net.get(b + folder + "/latest.json?t=" + System.currentTimeMillis()));
        if (p == null) return cached(c, folder);
        return store(c, b, folder, p);
    }
    private static File store(Context c, String b, String folder, Feeds.Pic p) {
        File dir = new File(c.getFilesDir(), "remote"); dir.mkdirs();
        String ext = p.file.contains(".") ? p.file.substring(p.file.lastIndexOf('.')).toLowerCase() : ".gif";
        File f = new File(dir, folder + "-" + p.stamp + ext);
        if (!f.exists()) {
            String url = b + folder + "/" + android.net.Uri.encode(p.file);
            if (!Net.download(url, f, null)) return cached(c, folder);
            File[] old = dir.listFiles(); if (old != null) for (File o : old) if (o.getName().startsWith(folder + "-") && !o.equals(f)) o.delete();
        }
        P.put("pic:" + folder, f.getName()); P.put("picStamp:" + folder, p.stamp); P.put("picMsg:" + folder, p.message);
        return f;
    }
    private static final java.util.concurrent.atomic.AtomicBoolean SYNCING = new java.util.concurrent.atomic.AtomicBoolean();
    /** Every second while the app is open: one small file (pics.json) lists every folder's newest picture. A folder whose picture
     *  changed downloads it now; an emptied folder stops showing. Returns the folders that changed (empty when nothing did). */
    static java.util.List<String> sync(Context c) {
        java.util.List<String> changed = new java.util.ArrayList<>();
        if (!SYNCING.compareAndSet(false, true)) return changed;   // the last check is still running
        try {
            P.init(c); String b = base(); if (b == null) return changed;
            String js = Net.get(b + "pics.json?v=" + System.currentTimeMillis()); if (js == null) return changed;   // offline, or the workflow has not made it yet
            Object o = Json.parse(js); if (!(o instanceof java.util.Map)) return changed;
            Object fo = ((java.util.Map<?, ?>) o).get("folders"); java.util.Map<?, ?> folders = fo instanceof java.util.Map ? (java.util.Map<?, ?>) fo : new java.util.HashMap<>();
            for (String folder : ALL) {
                Feeds.Pic p = Feeds.picOf(folders.get(folder));
                if (p == null) {   // nothing in the folder any more
                    if (!P.sp.getString("pic:" + folder, "").isEmpty()) { File f = cached(c, folder); if (f != null) f.delete(); P.sp.edit().remove("pic:" + folder).remove("picStamp:" + folder).remove("picMsg:" + folder).apply(); changed.add(folder); }
                    continue;
                }
                if (p.stamp == stamp(folder) && cached(c, folder) != null) continue;
                if (store(c, b, folder, p) != null && p.stamp == stamp(folder)) changed.add(folder);
            }
        } catch (Throwable ignored) { } finally { SYNCING.set(false); }
        return changed;
    }
    static File cached(Context c, String folder) {
        P.init(c); String n = P.sp.getString("pic:" + folder, ""); if (n.isEmpty()) return null;
        File f = new File(new File(c.getFilesDir(), "remote"), n); return f.exists() ? f : null;
    }
    static long stamp(String folder) { return P.sp.getLong("picStamp:" + folder, 0); }
    static String message(String folder) { return P.sp.getString("picMsg:" + folder, ""); }

    /** A GIF plays (Android 9+), other pictures show still */
    static Drawable drawable(Context c, File f) {
        if (f == null) return null;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                Drawable d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(f));
                if (d instanceof AnimatedImageDrawable) { ((AnimatedImageDrawable) d).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE); ((AnimatedImageDrawable) d).start(); }
                return d;
            }
            return new BitmapDrawable(c.getResources(), BitmapFactory.decodeFile(f.getPath()));
        } catch (Throwable e) { return null; }
    }

    // ---------------- updates ----------------
    static Feeds.Update checkUpdate() {
        String b = base(); if (b == null) return null;
        Feeds.Update u = Feeds.update(Net.get(b + "update/latest.json?t=" + System.currentTimeMillis()));   // always the newest file, never a cached copy
        return u != null && u.code > BuildConfig.VERSION_CODE ? u : null;
    }

    /** downloads and checks the APK; null when it failed */
    static File downloadApk(Context c, Feeds.Update u, Net.Progress p) {
        File dir = new File(c.getFilesDir(), "update"); dir.mkdirs();
        File f = new File(dir, "liquid-notch-" + u.code + ".apk");
        if (f.exists() && u.sha256.equals(Net.sha256(f))) return f;
        File[] old = dir.listFiles(); if (old != null) for (File o : old) o.delete();
        if (!Net.download(u.apk, f, p)) return null;
        if (!u.sha256.equals(Net.sha256(f))) { f.delete(); return null; }
        return f;
    }

    static void install(Context c, File apk) throws Exception {
        PackageInstaller pi = c.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        sp.setAppPackageName(c.getPackageName());
        if (Build.VERSION.SDK_INT >= 31) sp.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        int id = pi.createSession(sp);
        try (PackageInstaller.Session s = pi.openSession(id)) {
            try (InputStream in = new FileInputStream(apk); OutputStream out = s.openWrite("base.apk", 0, apk.length())) {
                byte[] b = new byte[65536]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n); s.fsync(out);
            }
            Intent i = new Intent(c, Receivers.Install.class);
            PendingIntent pend = PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0));
            s.commit(pend.getIntentSender());
        }
    }
}
