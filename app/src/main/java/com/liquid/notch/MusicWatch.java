package com.liquid.notch;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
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
    private MediaSessionManager msm; MediaController mc;
    private Bitmap lastArt; private Object lastBlur; private int lastArtColor;
    private final MediaSessionManager.OnActiveSessionsChangedListener onChange = this::sessions;

    private MusicWatch(Context c) { this.c = c.getApplicationContext(); }

    /** start watching (again); safe to call any number of times */
    static synchronized void start(Context ctx) {
        if (W == null) W = new MusicWatch(ctx);
        W.h.post(W::attach);
    }
    /** settings changed (music on / off, blocked players …): show again with the new settings */
    static void refresh() { if (W != null) W.h.post(() -> { if (!W.choose()) W.push(); }); }
    /** the player the island shows now (null = none) */
    static MediaController current() { return W == null ? null : W.mc; }
    /** every player Android has open now (for the buttons, when the one the island showed has just gone) */
    static List<MediaController> players() { return W == null ? new java.util.ArrayList<>() : new java.util.ArrayList<>(W.all.values()); }

    private boolean attached;
    private void attach() {
        try {
            if (msm == null) msm = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            ComponentName me = new ComponentName(c, NotifService.class);
            if (!attached) { msm.addOnActiveSessionsChangedListener(onChange, me, h); attached = true; }
            sessions(msm.getActiveSessions(me));
        } catch (Throwable e) { attached = false; }   // notification access is off: nothing to watch yet
    }

    /*
     * Every player has its own watcher, not only the one the island shows. Android tells "the list of players changed" only when a
     * player opens or closes, NOT when you press play in another one: with Liquid Dark and Spotify (or Bitchord, Apple Music …) both
     * open, the island used to stay on whichever it saw first, and its buttons and progress line went to that player. Now the island
     * follows the player that started playing last, the moment it starts.
     */
    private final java.util.Map<MediaSession.Token, MediaController> all = new java.util.HashMap<>();
    private final java.util.Map<MediaSession.Token, MediaController.Callback> cbs = new java.util.HashMap<>();
    private final java.util.Map<MediaSession.Token, Long> startedAt = new java.util.HashMap<>();
    private static boolean on(PlaybackState st) { return st != null && (st.getState() == PlaybackState.STATE_PLAYING || st.getState() == PlaybackState.STATE_BUFFERING || st.getState() == PlaybackState.STATE_CONNECTING); }

    private void sessions(List<MediaController> list) {
        if (list == null) return;
        java.util.Set<MediaSession.Token> now = new java.util.HashSet<>();
        for (final MediaController m : list) {
            final MediaSession.Token tk = m.getSessionToken(); now.add(tk);
            if (all.containsKey(tk)) continue;
            all.put(tk, m); if (on(m.getPlaybackState())) startedAt.put(tk, SystemClock.elapsedRealtime());
            MediaController.Callback cb = new MediaController.Callback() {
                @Override public void onPlaybackStateChanged(PlaybackState state) {
                    boolean was = isOn.contains(tk);
                    if (on(state)) { if (!was) startedAt.put(tk, SystemClock.elapsedRealtime()); isOn.add(tk); } else isOn.remove(tk);
                    if (mc != null && tk.equals(mc.getSessionToken())) { if (!choose()) push(); } else if (on(state) && !was) choose();
                }
                @Override public void onMetadataChanged(MediaMetadata metadata) { if (mc != null && tk.equals(mc.getSessionToken())) push(); }
                @Override public void onSessionDestroyed() { drop(tk); choose(); }
            };
            cbs.put(tk, cb); if (on(m.getPlaybackState())) isOn.add(tk);
            try { m.registerCallback(cb, h); } catch (Throwable ignored) { }
        }
        for (MediaSession.Token tk : new java.util.ArrayList<>(all.keySet())) if (!now.contains(tk)) drop(tk);
        if (!choose()) push();
    }
    private final java.util.Set<MediaSession.Token> isOn = new java.util.HashSet<>();
    private void drop(MediaSession.Token tk) {
        MediaController m = all.remove(tk); MediaController.Callback cb = cbs.remove(tk); startedAt.remove(tk); isOn.remove(tk);
        if (m != null && cb != null) try { m.unregisterCallback(cb); } catch (Throwable ignored) { }
        if (mc != null && tk.equals(mc.getSessionToken())) mc = null;
    }
    /** pick the player to show: the one playing that started last; nothing playing = the one that played last (it stays, paused). @return true when it changed (and was shown) */
    private boolean choose() {
        MediaController best = null; long bestT = -1; boolean bestOn = false;
        for (java.util.Map.Entry<MediaSession.Token, MediaController> e : all.entrySet()) {
            MediaController m = e.getValue(); if (P.inSet("musicBlock", m.getPackageName())) continue;
            boolean o = isOn.contains(e.getKey()); Long t = startedAt.get(e.getKey()); long tt = t == null ? 0 : t;
            if (best == null || (o && !bestOn) || (o == bestOn && tt > bestT)) { best = m; bestT = tt; bestOn = o; }
        }
        if (best != null && !bestOn && mc != null && all.containsKey(mc.getSessionToken()) && !P.inSet("musicBlock", mc.getPackageName())) best = mc;   // nothing plays: keep the one you see
        boolean changed = best == null ? mc != null : mc == null || !best.getSessionToken().equals(mc.getSessionToken());
        mc = best;
        if (mc == null) { IslandService.removeKey("music"); return true; }
        if (changed) push();
        return changed;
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
        if (art != null) {   // the wave colour comes from Tint.cover: a white cover = a white wave (it was blue)
            if (art != lastArt) { lastArt = art; Bitmap small = Bitmap.createScaledBitmap(art, 24, 24, true); int[] px = new int[24 * 24]; small.getPixels(px, 0, 24, 0, 0, 24, 24); lastArtColor = Tint.cover(px); lastBlur = Bitmap.createScaledBitmap(art, 10, 10, true); }
            l.art = art; l.bg = lastBlur; l.color = lastArtColor;
        }
        long dur = md.getLong(MediaMetadata.METADATA_KEY_DURATION);
        l.playing = s == PlaybackState.STATE_PLAYING || s == PlaybackState.STATE_BUFFERING;
        long acts = st.getActions(); l.canSkip = (acts & (PlaybackState.ACTION_SEEK_TO | PlaybackState.ACTION_FAST_FORWARD | PlaybackState.ACTION_REWIND)) != 0;   // 10 s back / forward only when the player can jump
        // videos in Chrome / Brave (anime and other sites): the time moves at the video's own speed (1.25×, 2×…), stands still while it loads,
        // and a length the site got wrong (an ad's, a stream's, 0) shows no end time instead of a wrong one
        float sp = st.getPlaybackSpeed(); if (!(sp > 0.05f && sp < 8f)) sp = 1f;
        boolean moving = s == PlaybackState.STATE_PLAYING; l.speed = moving ? sp : 0f;
        long pos = st.getPosition();
        if (moving && st.getLastPositionUpdateTime() > 0) pos += (long) ((SystemClock.elapsedRealtime() - st.getLastPositionUpdateTime()) * sp);
        if (dur <= 0 || dur > 24 * 3600000L || pos > dur + 3000) dur = 0;
        if (dur > 0 && pos > dur) pos = dur;
        l.max = (int) dur;
        l.progress = (int) Math.max(0, pos); l.chronoBase = SystemClock.elapsedRealtime();
        IslandService.H.removeCallbacks(resync); if (moving) IslandService.H.postDelayed(resync, 10000);   // ask the player again now and then: browsers say where they are only when something changes
        if (!l.playing) l.until = System.currentTimeMillis() + 60000L * Math.max(1, P.i("musicPausedMin"));
        IslandService.postLive(l);
    }

    private final Runnable resync = this::push;
    private String label(String pkg) { try { PackageManager pm = c.getPackageManager(); ApplicationInfo ai = pm.getApplicationInfo(pkg, 0); return pm.getApplicationLabel(ai).toString(); } catch (Throwable e) { return ""; } }
    private Drawable appIcon(String pkg) { try { return c.getPackageManager().getApplicationIcon(pkg); } catch (Throwable e) { return null; } }
}
