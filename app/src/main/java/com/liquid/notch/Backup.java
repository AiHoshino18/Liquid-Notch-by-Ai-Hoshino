package com.liquid.notch;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * No double pop-ups keeps every app's old pop-up setting, so it can be put back. Like Dynamic Notch, it also saves them in a file you keep:
 * Download / Liquid Notch / notif_setting_liquid_notch.json (the same layout as Dynamic Notch's notif_setting_dynamic_island.json, so either
 * file can be restored: Setup › No double pop-ups › Restore from a file). Rewritten a few seconds after each change.
 */
final class Backup {
    static final String NAME = "notif_setting_liquid_notch.json", DIR = "Download/Liquid Notch/";

    /** {"pkg_appValue": "{\"channelsId\":[…],\"channelsName\":[…],\"importance\":[…],\"packageName\":\"pkg\"}"} with the old (before) settings */
    static String json() {
        Map<String, org.json.JSONObject> apps = new LinkedHashMap<>();
        try {
            for (Map.Entry<String, ?> e : P.sp.getAll().entrySet()) {
                String k = e.getKey(); if (!k.startsWith("hc:") || !(e.getValue() instanceof Integer)) continue;
                String rest = k.substring(3); int i = rest.indexOf(':'); if (i <= 0) continue;
                String pkg = rest.substring(0, i), id = rest.substring(i + 1);
                org.json.JSONObject a = apps.get(pkg);
                if (a == null) { a = new org.json.JSONObject(); a.put("channelsId", new org.json.JSONArray()); a.put("channelsName", new org.json.JSONArray()); a.put("importance", new org.json.JSONArray()); a.put("packageName", pkg); apps.put(pkg, a); }
                a.getJSONArray("channelsId").put(id); a.getJSONArray("channelsName").put(P.sp.getString("hn:" + pkg + ":" + id, "")); a.getJSONArray("importance").put((Integer) e.getValue());
            }
            org.json.JSONObject out = new org.json.JSONObject();
            for (Map.Entry<String, org.json.JSONObject> e : apps.entrySet()) out.put(e.getKey() + "_appValue", e.getValue().toString());
            return out.toString();
        } catch (Throwable t) { return "{}"; }
    }

    static void write(Context c) {
        if (Build.VERSION.SDK_INT < 29) return;
        byte[] b = json().getBytes(StandardCharsets.UTF_8);
        ContentResolver cr = c.getContentResolver();
        Uri coll = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
        try (Cursor q = cr.query(coll, new String[]{MediaStore.MediaColumns._ID}, MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=?", new String[]{NAME, DIR}, null)) {
            if (q != null) while (q.moveToNext()) cr.delete(android.content.ContentUris.withAppendedId(coll, q.getLong(0)), null, null);
        } catch (Throwable ignored) { }
        ContentValues v = new ContentValues();
        v.put(MediaStore.MediaColumns.DISPLAY_NAME, NAME); v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json"); v.put(MediaStore.MediaColumns.RELATIVE_PATH, DIR);
        Uri u = cr.insert(coll, v); if (u == null) return;
        try (OutputStream os = cr.openOutputStream(u)) { if (os != null) os.write(b); } catch (Throwable ignored) { }
    }
}
