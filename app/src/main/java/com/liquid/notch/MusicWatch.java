package com.liquid.notch;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.List;

/**
 * Watches the music players (their media sessions) for the island. It is started by the island service the moment it starts,
 * and by the notification listener: Android allows this whenever notification access is on, even while the listener itself is not
 * connected. So after "clear all" (Android restarts Liquid Notch) the music is back on the island at once, instead of only when
 * Android reconnects the notification listener, which can take a minute. One watcher for the whole app.
 */
final class MusicWatch {
    private static MusicWatch W;
    private final Context c; private final Handler h = new Handler(Looper.getMainLooper());
    private MediaSessionManager msm; MediaController mc; private MediaController.Callback mcb;
    private Bitmap lastArt; private Object lastBlur; private int lastArtColor;
    private final MediaSessionManager.OnActiveSessionsChangedListener onChange = this::sessions;

    private MusicWatch(Context c) { this.c = c.getApplicationContext(); }

    /** start watching (again); safe to call any number of times */
    static synchronized void start(Context ctx) {
        if (W == null) W = new MusicWatch(ctx);
        W.h.post(W::attach);
    }
    /** settings changed (music on / off, blocked players …): show again with the new settings */
    static void refresh() { if (W != null) W.h.post(W::push); }
    /** the player the island shows now (null = none) */
    static MediaController current() { return W == null ? null : W.mc; }

    private boolean attached;
    private void attach() {
        try {
            if (msm == null) msm = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            ComponentName me = new ComponentName(c, NotifService.class);
            if (!attached) { msm.addOnActiveSessionsChangedListener(onChange, me, h); attached = true; }
            sessions(msm.getActiveSessions(me));
        } catch (Throwable e) { attached = false; }   // notification access is off: nothing to watch yet
    }

    private void sessions(List<MediaController> list) {
        if (list == null) return;
        MediaController pick = null;
        for (MediaController c : list) { if (P.inSet("musicBlock", c.getPackageName())) continue; PlaybackState st = c.getPlaybackState(); if (st != null && st.getState() == PlaybackState.STATE_PLAYING) { pick = c; break; } if (pick == null) pick = c; }
        if (pick != null && mc != null && pick.getSessionToken().equals(mc.getSessionToken())) { push(); return; }
        try { if (mc != null && mcb != null) mc.unregisterCallback(mcb); } catch (Throwable ignored) { }
        mc = pick;
        if (mc == null) { IslandService.removeKey("music"); return; }
        mcb = new MediaController.Callback() {
            @Override public void onPlaybackStateChanged(PlaybackState state) { push(); }
            @Override public void onMetadataChanged(MediaMetadata metadata) { push(); }
            @Override public void onSessionDestroyed() { IslandService.removeKey("music"); mc = null; if (msm != null) try { sessions(msm.getActiveSessions(new ComponentName(c, NotifService.class))); } catch (Throwable ignored) { } }
        };
        mc.registerCallback(mcb, h);
        push();
    }

    void push() {
        if (mc == null || !P.b("music") || P.inSet("musicBlock", mc.getPackageName())) { IslandService.removeKey("music"); return; }
        MediaMetadata md = mc.getMetadata(); PlaybackState st = mc.getPlaybackState();
        if (md == null || st == null) { IslandService.removeKey("music"); return; }
        int s = st.getState();
        if (s == PlaybackState.STATE_STOPPED || s == PlaybackState.STATE_NONE || s == PlaybackState.STATE_ERROR) { IslandService.removeKey("music"); return; }
        String title = NotifService.cs(md.getText(MediaMetadata.METADATA_KEY_TITLE)), artist = NotifService.cs(md.getText(MediaMetadata.METADATA_KEY_ARTIST));
        if (artist.isEmpty()) artist = NotifService.cs(md.getText(MediaMetadata.METADATA_KEY_ALBUM_ARTIST));
        if (P.b("musicOnlyAudio") && artist.isEmpty() && NotifService.cs(md.getText(MediaMetadata.METADATA_KEY_ALBUM)).isEmpty()) { IslandService.removeKey("music"); return; }
        Live l = new Live("music", Live.MUSIC); l.pkg = mc.getPackageName(); l.title = title.isEmpty() ? label(l.pkg) : title; l.text = artist; l.sub = label(l.pkg);
        l.album = NotifService.cs(md.getText(MediaMetadata.METADATA_KEY_ALBUM));
        l.icon = appIcon(l.pkg); l.payload = mc; l.posted = System.currentTimeMillis();
        Bitmap art = md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART); if (art == null) art = md.getBitmap(MediaMetadata.METADATA_KEY_ART); if (art == null) art = md.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        if (art != null) {
            if (art != lastArt) { lastArt = art; Bitmap small = Bitmap.createScaledBitmap(art, 24, 24, true); lastArtColor = NotifService.dominant(small); lastBlur = Bitmap.createScaledBitmap(art, 10, 10, true); }
            l.art = art; l.bg = lastBlur; l.color = lastArtColor;
        }
        l.max = (int) Math.max(0, md.getLong(MediaMetadata.METADATA_KEY_DURATION));
        l.playing = s == PlaybackState.STATE_PLAYING || s == PlaybackState.STATE_BUFFERING;
        long pos = st.getPosition();
        if (l.playing && st.getLastPositionUpdateTime() > 0) pos += (long) ((SystemClock.elapsedRealtime() - st.getLastPositionUpdateTime()) * st.getPlaybackSpeed());
        l.progress = (int) Math.max(0, pos); l.chronoBase = SystemClock.elapsedRealtime();
        if (!l.playing) l.until = System.currentTimeMillis() + 60000L * Math.max(1, P.i("musicPausedMin"));
        IslandService.postLive(l);
    }

    private String label(String pkg) { try { PackageManager pm = c.getPackageManager(); ApplicationInfo ai = pm.getApplicationInfo(pkg, 0); return pm.getApplicationLabel(ai).toString(); } catch (Throwable e) { return ""; } }
    private Drawable appIcon(String pkg) { try { return c.getPackageManager().getApplicationIcon(pkg); } catch (Throwable e) { return null; } }
}
