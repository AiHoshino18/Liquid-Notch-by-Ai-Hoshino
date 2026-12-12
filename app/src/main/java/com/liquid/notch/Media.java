package com.liquid.notch;

import android.content.ComponentName;
import android.content.Context;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.view.KeyEvent;

import java.util.List;

/**
 * Music buttons that work with every player: play / pause, previous / next, -10 s / +10 s and the progress line.
 * Each press goes to the very player the island shows (not to "whatever the notification listener holds right now",
 * which was empty or another app after Android briefly unbound the listener: then nothing happened and the line jumped back).
 * When a player does not offer a control directly, the same press is sent the other ways players understand
 * (a media button, fast forward / rewind), so no button is ever dead.
 */
final class Media {
    private Media() { }

    /** the player behind this music item: the one it came with, or (if that one is gone) the live session of the same app */
    static MediaController controller(Context c, Live l) {
        if (l != null && l.payload instanceof MediaController) {
            MediaController m = (MediaController) l.payload;
            try { if (m.getPlaybackState() != null) return m; } catch (Throwable ignored) { }
        }
        try {
            MediaSessionManager msm = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            List<MediaController> list = msm.getActiveSessions(new ComponentName(c, NotifService.class));   // works while notification access is on, even if the listener is not bound this second
            MediaController any = null;
            for (MediaController m : list) {
                if (l != null && m.getPackageName().equals(l.pkg)) return m;
                PlaybackState st = m.getPlaybackState(); if (any == null || (st != null && st.getState() == PlaybackState.STATE_PLAYING)) any = m;
            }
            return l == null || l.pkg.isEmpty() ? any : null;
        } catch (Throwable e) { return MusicWatch.current(); }
    }

    /** where the song is now (ms), counting the time since the player last said */
    static long position(MediaController m) {
        PlaybackState st = m.getPlaybackState(); if (st == null) return 0;
        long p = st.getPosition();
        if (st.getState() == PlaybackState.STATE_PLAYING && st.getLastPositionUpdateTime() > 0) p += (long) ((SystemClock.elapsedRealtime() - st.getLastPositionUpdateTime()) * Math.max(0.1f, st.getPlaybackSpeed()));
        return Math.max(0, p);
    }
    private static boolean can(MediaController m, long action) {
        PlaybackState st = m.getPlaybackState(); if (st == null) return true;
        long a = st.getActions(); return a == 0 || (a & action) != 0;   // some players report no actions at all: then simply try
    }
    private static void key(Context c, MediaController m, int code) {
        KeyEvent down = new KeyEvent(KeyEvent.ACTION_DOWN, code), up = new KeyEvent(KeyEvent.ACTION_UP, code);
        boolean ok = false;
        if (m != null) try { ok = m.dispatchMediaButtonEvent(down); m.dispatchMediaButtonEvent(up); } catch (Throwable ignored) { }
        if (!ok) try { AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); am.dispatchMediaKeyEvent(down); am.dispatchMediaKeyEvent(up); } catch (Throwable ignored) { }
    }

    /**
     * Do one music control. @return the new position in ms for "seek", "rew" and "ffw" (so the progress line moves at once),
     * otherwise -1.
     */
    static long control(Context c, Live l, String what, Object arg) {
        MediaController m = controller(c, l);
        if (m == null) {   // no session to talk to: the media keys still reach the player that has the sound
            switch (what) {
                case "play": key(c, null, KeyEvent.KEYCODE_MEDIA_PLAY); break; case "pause": key(c, null, KeyEvent.KEYCODE_MEDIA_PAUSE); break;
                case "next": key(c, null, KeyEvent.KEYCODE_MEDIA_NEXT); break; case "prev": key(c, null, KeyEvent.KEYCODE_MEDIA_PREVIOUS); break;
                case "ffw": key(c, null, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD); break; case "rew": key(c, null, KeyEvent.KEYCODE_MEDIA_REWIND); break;
            }
            return -1;
        }
        MediaController.TransportControls t = m.getTransportControls();
        try {
            switch (what) {
                case "play": if (can(m, PlaybackState.ACTION_PLAY)) t.play(); else key(c, m, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE); return -1;
                case "pause": if (can(m, PlaybackState.ACTION_PAUSE)) t.pause(); else key(c, m, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE); return -1;
                case "toggle": { PlaybackState st = m.getPlaybackState(); boolean on = st != null && (st.getState() == PlaybackState.STATE_PLAYING || st.getState() == PlaybackState.STATE_BUFFERING); return control(c, l, on ? "pause" : "play", null); }
                case "next": if (can(m, PlaybackState.ACTION_SKIP_TO_NEXT)) t.skipToNext(); else key(c, m, KeyEvent.KEYCODE_MEDIA_NEXT); return -1;
                case "prev": if (can(m, PlaybackState.ACTION_SKIP_TO_PREVIOUS)) t.skipToPrevious(); else key(c, m, KeyEvent.KEYCODE_MEDIA_PREVIOUS); return -1;
                case "seek": { long to = Math.max(0, arg instanceof Number ? ((Number) arg).longValue() : 0); t.seekTo(to); return to; }
                case "rew": case "ffw": {
                    long dur = m.getMetadata() != null ? m.getMetadata().getLong(android.media.MediaMetadata.METADATA_KEY_DURATION) : 0;
                    long to = position(m) + ("ffw".equals(what) ? 10000 : -10000); to = Math.max(0, dur > 0 ? Math.min(to, dur - 500) : to);
                    if (can(m, PlaybackState.ACTION_SEEK_TO)) { t.seekTo(to); return to; }
                    if ("ffw".equals(what)) { if (can(m, PlaybackState.ACTION_FAST_FORWARD)) t.fastForward(); else key(c, m, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD); }
                    else { if (can(m, PlaybackState.ACTION_REWIND)) t.rewind(); else key(c, m, KeyEvent.KEYCODE_MEDIA_REWIND); }
                    return -1; }
            }
        } catch (Throwable e) { android.util.Log.w("LiquidNotch", "music " + what + ": " + e); }
        return -1;
    }

    /** open the player (its own "now playing" page when it has one) */
    static void open(Context c, Live l) {
        MediaController m = controller(c, l);
        try { if (m != null && m.getSessionActivity() != null && IslandService.sendPI(m.getSessionActivity(), null)) return; } catch (Throwable ignored) { }
        IslandService.launch(m != null ? m.getPackageName() : l != null ? l.pkg : null);
    }
}
