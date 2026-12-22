package com.liquid.notch;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/** GENERATED from tools/lively.src by tools/lively_gen.py: edit the .src, then run the script.
 *  Animated drawings (weather, ring / vibrate / silent, Wi-Fi, earbuds, recording, location, done, calls, battery, charging).
 *  Drawn from the clock on every screen frame (60 / 90 / 120 Hz). */
final class Lively extends View {
    static final int WEATHER = 0, SCENE = 1, RINGER = 2, WIFI = 3, BUDS = 4, REC = 5, PIN = 6, TICK = 7, CALL = 8, LOWBAT = 9, CHARGE = 10, ICON = 11;
    /** the live-activity animations by name ("delivery_food", "flight" …); the index is the kind of an ICON */
    static final String[] NAMES = {"airplane_on", "airplane_off", "dnd_on", "dnd_off", "torch_on", "torch_off", "hotspot", "bt_on", "bt_off", "location_on", "location_off", "nfc", "saver", "dark_mode", "light_mode", "rotation", "usb", "headset", "mic_on", "cam_on", "screenshot", "storage_full", "hot", "cool", "full_charge", "wireless", "fast_charge", "unplug", "critical_bat", "vpn", "wifi_connect", "mobile_data", "cast", "timezone", "time_changed", "app_installed", "app_updated", "app_removed", "system_update", "sync", "message", "email", "missed_call", "voicemail", "video_call", "group_call", "meeting", "like", "follow", "comment", "mention", "live", "story", "share", "reaction", "typing", "sms", "bell_badge", "contact", "dating", "delivery_food", "ride", "package", "out_for_delivery", "delivered", "order_placed", "shopping_bag", "coupon", "sale", "coin_in", "coin_out", "bank", "card_payment", "stocks_up", "stocks_down", "crypto", "bill_due", "refund", "wallet", "gift", "flight", "boarding", "train", "bus", "bike", "walking", "running", "turn_left", "turn_right", "straight", "u_turn", "roundabout", "parking", "fuel", "ev_station", "hotel", "compass", "map", "heart_rate", "workout", "steps", "sleep", "meditation", "water", "medicine", "food", "coffee", "calories", "birthday", "party", "fireworks", "music_note", "podcast", "audiobook", "news", "game", "trophy", "school", "alarm_clock", "stopwatch", "hourglass", "calendar", "reminder", "todo", "file", "photo", "video", "film", "tv", "smart_home", "doorbell", "security", "warning", "key", "lock", "emergency", "umbrella", "rocket", "globe", "ai", "translate", "printer", "nearby_share", "qr", "watch", "ig_story", "ig_close_friends", "ig_story_reply", "ig_reel", "ig_post", "ig_carousel", "ig_like_double_tap", "ig_comment_like", "ig_live", "ig_dm", "ig_vanish", "ig_note", "ig_broadcast", "ig_collab", "ig_tag", "ig_mention_story", "ig_follow_request", "ig_remix", "ig_highlight", "ig_message_request", "ig_reel_audio", "ig_screenshot", "sc_snap_photo", "sc_snap_video", "sc_chat", "sc_opened", "sc_screenshot", "sc_replay", "sc_streak", "sc_streak_ending", "sc_snap_map", "sc_spotlight", "sc_story", "sc_group_story", "sc_my_ai", "sc_call", "sc_memories", "sc_snapscore", "sc_lens", "sc_bitmoji", "sc_added", "dc_server", "dc_dm", "dc_mention", "dc_everyone", "dc_voice_join", "dc_voice_leave", "dc_stage", "dc_stream_live", "dc_event", "dc_friend_request", "dc_reaction", "dc_thread", "dc_forum", "dc_boost", "dc_nitro_gift", "dc_activity", "dc_soundboard", "dc_highlights", "dc_online", "dc_role", "dc_call", "tg_message", "tg_secret_chat", "tg_self_destruct", "tg_channel_post", "tg_voice_chat", "tg_video_message", "tg_voice_message", "tg_poll", "tg_quiz", "tg_stars", "tg_gift", "tg_story", "tg_live_story", "tg_scheduled", "tg_reminder", "tg_bot", "tg_mini_app", "tg_boost", "tg_premium", "tg_saved", "tg_topic", "tg_sticker", "tg_reaction", "tg_location_live", "tg_joined", "ms_message", "ms_vanish", "ms_reaction", "ms_poll", "ms_plan", "ms_location_live", "ms_room", "ms_watch_together", "ms_nickname", "ms_theme", "ms_e2ee", "ms_screenshot", "ms_note", "ms_game", "ms_payment", "ms_voice", "ms_seen", "wa_message", "wa_group", "wa_voice", "wa_photo", "wa_video", "wa_video_note", "wa_document", "wa_sticker", "wa_location", "wa_live_location", "wa_contact", "wa_poll", "wa_reaction", "wa_reply", "wa_mention", "wa_status", "wa_call", "wa_video_call", "wa_missed_call", "wa_channel", "wa_community", "wa_view_once", "wa_disappearing", "wa_event", "wa_payment", "wa_pinned", "wa_edited", "wa_deleted", "wa_e2ee", "song_found", "download", "upload", "gd_upload", "gd_download", "gd_share", "gd_comment", "gd_access", "gp_backup", "gp_backup_done", "gp_memories", "gp_free_space", "gf_clean", "gf_transfer", "gm_mail", "gmeet_call", "gcal_event", "gtasks_done", "gkeep_reminder", "gmaps_location_share", "gmaps_offline", "gmaps_leave", "gplay_update", "gplay_installed", "gplay_protect", "gemini_reply", "gpay_received", "gyt_upload", "gyt_download", "gphone_screen", "emochi_reply", "emochi_image", "janitor_reply", "janitor_story", "wifi_switch", "incognito_tabs", "private_tabs", "waifu_reply", "waifu_image", "waifu_group", "moe_reply", "moe_image", "moe_video", "moe_voice", "moe_group", "yt_video", "yt_short", "yt_live", "yt_premiere", "yt_reply", "yt_heart", "yt_post", "yt_milestone", "rd_upvote", "rd_trending", "li_profile_view", "li_job", "ai_research", "ai_image", "ai_video", "ai_task", "ai_code", "bt_earbuds", "bt_overear", "bt_speaker", "bt_car"};
    static int id(String name) { for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return i; return -1; }
    final int what; int kind, color = 0xFFFFFFFF; boolean night; float level, progress = -9f; boolean up, stalled; private final long start = SystemClock.uptimeMillis(); private final Pen pen = new Pen();
    /** after a while small island icons slow to 20 frames a second (they keep moving) so an idle island stays light on the battery */
    long calmAfter;
    Lively(Context c, int what, int kind) { super(c); this.what = what; this.kind = kind; }
    void restart() { calmFrom = SystemClock.uptimeMillis(); invalidate(); }
    private long calmFrom = SystemClock.uptimeMillis();

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), s = Math.min(w, h), x = w / 2f, y = h / 2f, t = (SystemClock.uptimeMillis() - start) / 1000f;
        pen.c = c; pen.tint(-1);
        switch (what) {
            case WEATHER: weather(pen, kind, night, x, y, s, t); break;
            case SCENE: scene(pen, kind, night, w, h, t); break;
            case RINGER: ringer(pen, kind, x, y, s, t); break;
            case WIFI: wifi(pen, kind, x, y, s, t); break;
            case BUDS: buds(pen, x, y, s, t); break;
            case REC: rec(pen, x, y, s, t); break;
            case PIN: pin(pen, x, y, s, t); break;
            case TICK: tick(pen, x, y, s, t, color & 0xFFFFFF); break;
            case CALL: callWaves(pen, x, y, s, t, color & 0xFFFFFF); break;
            case LOWBAT: lowBattery(pen, x, y, s, t); break;
            case CHARGE: charge(pen, kind, level, color & 0xFFFFFF, w, h, t); break;
            case ICON:
                pen.prog = -1f;
                if (stalled) { if (greyP.getColorFilter() == null) { ColorMatrix gm = new ColorMatrix(); gm.setSaturation(0f); greyP.setColorFilter(new ColorMatrixColorFilter(gm)); greyP.setAlpha(150); } c.saveLayer(0, 0, w, h, greyP); icon(pen, kind, x, y, s, t); c.restore(); break; }   // paused / no internet: all grey
                if (progress > -5f && progress < 1f && (kind == DL || kind == UL)) { pen.prog = Math.max(0f, progress); icon(pen, kind, x, y, s, t); break; }   // moving: in full colour, its own bar shows how far
                if (progress > -5f) progressIcon(c, w, h, x, y, s, t);   // uploading / downloading: the animation itself fills with its colours
                else icon(pen, kind, x, y, s, t);
                break;
            default:
        }
        // full frame rate at first; after calmAfter it keeps moving at 20 fps (never a frozen picture, and light on the battery)
        if (isAttachedToWindow()) { if (calmAfter <= 0 || SystemClock.uptimeMillis() - calmFrom < calmAfter) postInvalidateOnAnimation(); else postInvalidateDelayed(50); }
    }

    // ---------------- progress drawn with the animation itself ----------------
    /** how an animation shows progress: 0 its colours rise from the bottom (falls from the top when downloading), 1 they go round (rings: the story ring fills),
     *  2 they run left to right (sound waves, chat lines, video) */
    static final java.util.Set<String> SWEEP = new java.util.HashSet<>(java.util.Arrays.asList("rotation", "app_updated", "refund", "timezone", "time_changed", "compass", "alarm_clock", "stopwatch", "globe", "mention", "watch", "ig_reel_audio", "dc_online", "dc_call", "tg_voice_chat", "tg_self_destruct", "sc_replay", "ms_location_live", "hourglass", "saver", "cool", "hot", "ig_story", "ig_close_friends", "ig_story_reply", "ig_mention_story", "ig_highlight", "ig_live", "story", "live", "sc_story", "sc_group_story", "sc_spotlight", "tg_story", "tg_live_story", "tg_video_message", "sync", "dc_voice_join", "dc_stream_live", "ig_note", "ms_note", "wa_status", "wa_video_note", "wa_live_location", "wa_disappearing", "wa_view_once")), WIPE = new java.util.HashSet<>(java.util.Arrays.asList("stocks_up", "stocks_down", "heart_rate", "typing", "comment", "tg_poll", "ms_poll", "todo", "news", "dc_forum", "dc_thread", "tg_topic", "train", "bus", "ride", "delivery_food", "out_for_delivery", "ms_seen", "sms", "email", "flight", "bike", "walking", "running", "steps", "tg_voice_message", "ms_voice", "voicemail", "podcast", "audiobook", "music_note", "ig_reel_audio", "video", "film", "tv", "sc_snap_video", "dc_soundboard", "message", "sms", "ms_message", "tg_message", "ig_dm", "sc_chat", "dc_dm", "wa_message", "wa_voice", "wa_video", "wa_group", "wa_reply", "wa_edited"));
    static int progressMode(int kind) { String n = kind >= 0 && kind < NAMES.length ? NAMES[kind] : ""; return SWEEP.contains(n) ? 1 : WIPE.contains(n) ? 2 : 0; }
    private final Paint greyP = new Paint(); static final int DL = id("download"), UL = id("upload");
    private final Paint dimP = new Paint(); private final Path clip = new Path(); private final RectF cr = new RectF(); private long doneFrom;
    /** the whole animation keeps moving at full size: a faded grey copy underneath, its real colours over the part that is done */
    private void progressIcon(Canvas c, float w, float h, float x, float y, float s, float t) {
        long now = SystemClock.uptimeMillis();
        if (progress >= 1f) {   // finished: all its colours, with one little pop
            if (doneFrom == 0) doneFrom = now; float a = (now - doneFrom) / 1000f, pop = 1f + 0.12f * (float) Math.exp(-a * 5f) * (float) Math.sin(a * 18f);
            pen.zoom(x, y, pop); icon(pen, kind, x, y, s, t); pen.back(); return;
        }
        doneFrom = 0;
        if (dimP.getColorFilter() == null) { ColorMatrix m = new ColorMatrix(); m.setSaturation(0f); dimP.setColorFilter(new ColorMatrixColorFilter(m)); dimP.setAlpha(82); }
        c.saveLayer(0, 0, w, h, dimP); icon(pen, kind, x, y, s, t); c.restore();
        int mode = progressMode(kind); float half = s * 0.56f, r = s;
        c.save(); clip.reset();
        if (mode == 1) {
            float start = progress < 0f ? t * 260f : -90f, sweep = progress < 0f ? 120f : 360f * progress;
            cr.set(x - r, y - r, x + r, y + r); clip.moveTo(x, y); clip.arcTo(cr, start, Math.max(0.5f, sweep), false); clip.close(); clip.addCircle(x, y, s * 0.31f, Path.Direction.CW); c.clipPath(clip);   // only the ring fills; the picture in the middle stays whole
        } else if (mode == 2) {
            if (progress < 0f) { float bx = x - half - s * 0.3f + (t * 0.8f - (float) Math.floor(t * 0.8f)) * (2f * half + s * 0.6f); c.clipRect(bx - s * 0.3f, 0, bx + s * 0.3f, h); }
            else {   // a liquid edge that ripples as it moves across
                float lv = x - half + 2f * half * progress, amp = s * 0.03f;
                clip.moveTo(0, 0); for (int i = 0; i <= 20; i++) { float yy = h * i / 20f; clip.lineTo(lv + (float) Math.sin(t * 6f + i * 0.63f) * amp, yy); } clip.lineTo(0, h); clip.close(); c.clipPath(clip);
            }
        } else {
            if (progress < 0f) { float u = t * 0.8f - (float) Math.floor(t * 0.8f), by = up ? y + half + s * 0.3f - u * (2f * half + s * 0.6f) : y - half - s * 0.3f + u * (2f * half + s * 0.6f); c.clipRect(0, by - s * 0.3f, w, by + s * 0.3f); }
            else {   // a liquid edge that ripples as it rises (falls when downloading)
                float lv = up ? y + half - 2f * half * progress : y - half + 2f * half * progress, amp = s * 0.03f, edge = up ? h : 0f;
                clip.moveTo(0, edge); for (int i = 0; i <= 20; i++) { float xx = w * i / 20f; clip.lineTo(xx, lv + (float) Math.sin(t * 6f + i * 0.63f) * amp); } clip.lineTo(w, edge); clip.close(); c.clipPath(clip);
            }
        }
        icon(pen, kind, x, y, s, t); c.restore();
    }

    // ---------------- the pen ----------------
    static final class Pen {
        float prog = -1f;   // download / upload: how far (their own bar), -1 when it is not known
        Canvas c; private final Paint f = new Paint(Paint.ANTI_ALIAS_FLAG), st = new Paint(Paint.ANTI_ALIAS_FLAG); private final Path path = new Path(); private final RectF r = new RectF();
        Pen() { st.setStyle(Paint.Style.STROKE); st.setStrokeCap(Paint.Cap.ROUND); st.setStrokeJoin(Paint.Join.ROUND); }
        private static int col(int rgb, float a) { return (Math.round(Math.max(0, Math.min(1, a)) * 255) << 24) | (rgb & 0xFFFFFF); }
        // ---- every animation's own colours: its grey parts take its colour pair (deep for dark cards, bright for objects, pastel for light parts); white details stay white
        private static final int[][] PALS = {{0x5E5CE6, 0xBF5AF2}, {0x0A84FF, 0x64D2FF}, {0xFF375F, 0xFF9F0A}, {0x30D158, 0x64D2FF}, {0xBF5AF2, 0xFF375F}, {0xFF9F0A, 0xFFD60A}, {0x5AC8FA, 0x5E5CE6}, {0x34C759, 0xFFD60A}};
        static int[] palFor(int id) {
            if (id < 0) return null;
            String n = id < NAMES.length ? NAMES[id] : "";
            if (n.equals("incognito_tabs")) return null;   // incognito stays dark grey
            if (n.endsWith("_off") || n.equals("app_removed") || n.equals("unplug")) return new int[]{0x5B6B8C, 0x9BB0D6};   // switched off: calm blue-slate
            if (id >= 249) return new int[]{0x25D366, 0x128C7E}; if (id >= 232) return new int[]{0xA033FF, 0x0099FF}; if (id >= 207) return new int[]{0x2AABEE, 0x7B61FF}; if (id >= 186) return new int[]{0x5865F2, 0xEB459E};
            if (id >= 167) return new int[]{0xA05DCD, 0x0EADFF}; if (id >= 145) return new int[]{0xD62976, 0xFA7E1E};
            if (id >= 129) return id % 2 == 0 ? PALS[0] : new int[]{0xFF453A, 0xFF9F0A}; if (id >= 118) return id % 2 == 0 ? PALS[5] : PALS[4]; if (id >= 98) return id % 2 == 0 ? new int[]{0xFF375F, 0xFF6B6B} : PALS[7];
            if (id >= 80) return id % 2 == 0 ? PALS[6] : PALS[1]; if (id >= 60) return id % 2 == 0 ? PALS[2] : PALS[7]; if (id >= 40) return id % 2 == 0 ? PALS[1] : PALS[4];
            return PALS[(id * 3) % PALS.length];
        }
        private int tintId = -1; private int[] pal; private static final java.util.HashMap<Long, Integer> TC = new java.util.HashMap<>(); private final float[] q = new float[3], qa = new float[3], qb = new float[3];
        private boolean whites;
        void tint(int id) { tintId = id; pal = palFor(id); whites = false; }
        /** a colour pair for the drawings that are not one of the named animations (weather, sound mode, Wi-Fi …); whites: white parts take a soft tint too */
        void tintPal(int a, int b, boolean w) { tintId = -2 - ((a & 0xFFFF) ^ (b << 4)) - (w ? 1 << 22 : 0); pal = new int[]{a, b}; whites = w; }
        private int tc(int col) {
            if (pal == null) return col;
            int rgb = col & 0xFFFFFF; long key = ((long) tintId << 24) | rgb; Integer m = TC.get(key); if (m != null) return m;
            android.graphics.Color.colorToHSV(rgb | 0xFF000000, q); int out = rgb;
            if (whites && q[1] < 0.25f && q[2] >= 0.9f) { android.graphics.Color.colorToHSV(pal[1] | 0xFF000000, qb); out = android.graphics.Color.HSVToColor(new float[]{qb[0], 0.34f, 1f}) & 0xFFFFFF; }
            else if (q[1] < 0.25f && q[2] > 0.08f && q[2] < 0.97f) {
                android.graphics.Color.colorToHSV(pal[0] | 0xFF000000, qa); android.graphics.Color.colorToHSV(pal[1] | 0xFF000000, qb);
                if (q[2] < 0.35f) out = android.graphics.Color.HSVToColor(new float[]{qa[0], 0.72f, 0.2f + q[2] * 0.7f});
                else if (q[2] > 0.75f) out = android.graphics.Color.HSVToColor(new float[]{qb[0], 0.42f, 1f});
                else out = android.graphics.Color.HSVToColor(new float[]{qa[0], 0.78f, 0.95f});
                out &= 0xFFFFFF;
            }
            TC.put(key, out); return out;
        }
        /** outlines: like tc(), and a white outline becomes a light tint of the animation's colour (filled white details stay white) */
        private int tcS(int col) {
            if (pal != null && (col & 0xFFFFFF) == 0xFFFFFF) { android.graphics.Color.colorToHSV(pal[1] | 0xFF000000, qb); return android.graphics.Color.HSVToColor(new float[]{qb[0], 0.3f, 1f}) & 0xFFFFFF; }
            return tc(col);
        }
        private final java.util.HashMap<Integer, LinearGradient> grads = new java.util.HashMap<>(); private final android.graphics.Matrix gm = new android.graphics.Matrix(); private final float[] hsv = new float[3];
        /** coloured shapes are filled with a smooth blend of their colour (lighter and warmer at the top left, deeper at the bottom right), like the apps' own gradients */
        private void blend(Paint p, int col, float a, float x0, float y0, float x1, float y1) {
            p.setShader(null); p.setColor(col(col, a));
            if (Math.max(x1 - x0, y1 - y0) < 9f) return;
            Integer k = col & 0xFFFFFF;
            if (!grads.containsKey(k)) {
                android.graphics.Color.colorToHSV(col | 0xFF000000, hsv); LinearGradient g = null;
                if (hsv[1] >= 0.3f && hsv[2] >= 0.25f) {
                    float h = hsv[0], sa = hsv[1], v = hsv[2];
                    int light = android.graphics.Color.HSVToColor(new float[]{(h + 346f) % 360f, sa * 0.85f, Math.min(1f, v * 1.12f + 0.1f)}), deep = android.graphics.Color.HSVToColor(new float[]{(h + 16f) % 360f, Math.min(1f, sa * 1.15f), v * 0.8f});
                    g = new LinearGradient(0, 0, 1, 1, new int[]{light, col | 0xFF000000, deep}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
                }
                grads.put(k, g);
            }
            LinearGradient g = grads.get(k); if (g == null) return;
            gm.setScale(x1 - x0, y1 - y0); gm.postTranslate(x0, y0); g.setLocalMatrix(gm); p.setShader(g); p.setColor(col(0xFFFFFF, a));
        }
        void circ(float x, float y, float rad, int col, float a) { if (rad <= 0 || a <= 0) return; col = tc(col); blend(f, col, a, x - rad, y - rad, x + rad, y + rad); c.drawCircle(x, y, rad, f); f.setShader(null); }
        /** an arc painted with colours that flow smoothly into each other all the way round (a story ring); rot turns the colours */
        void arcG(float x, float y, float rad, float start, float sweep, float w, int[] cols, float rot, float a) {
            if (a <= 0 || rad <= 0 || cols.length == 0) return;
            int[] cs = new int[cols.length + 1]; for (int i = 0; i < cols.length; i++) cs[i] = col(cols[i], 1f); cs[cols.length] = cs[0];
            android.graphics.SweepGradient sg = new android.graphics.SweepGradient(x, y, cs, null); gm.setRotate(rot, x, y); sg.setLocalMatrix(gm);
            r.set(x - rad, y - rad, x + rad, y + rad); st.setShader(sg); st.setStrokeWidth(w); st.setColor(col(0xFFFFFF, a)); c.drawArc(r, start, sweep, false, st); st.setShader(null);
        }
        void ring(float x, float y, float rad, float w, int col, float a) { if (rad <= 0 || a <= 0) return; col = tcS(col); st.setStrokeWidth(w); st.setColor(col(col, a)); c.drawCircle(x, y, rad, st); }
        void line(float x1, float y1, float x2, float y2, float w, int col, float a) { if (a <= 0) return; col = tcS(col); st.setStrokeWidth(w); st.setColor(col(col, a)); c.drawLine(x1, y1, x2, y2, st); }
        void arc(float x, float y, float rad, float start, float sweep, float w, int col, float a) { if (a <= 0 || rad <= 0) return; col = tcS(col); r.set(x - rad, y - rad, x + rad, y + rad); st.setStrokeWidth(w); st.setColor(col(col, a)); c.drawArc(r, start, sweep, false, st); }
        void rrect(float x, float y, float w, float h, float rad, int col, float a) { if (a <= 0 || w <= 0 || h <= 0) return; col = tc(col); blend(f, col, a, x, y, x + w, y + h); r.set(x, y, x + w, y + h); c.drawRoundRect(r, rad, rad, f); f.setShader(null); }
        void rrectS(float x, float y, float w, float h, float rad, float lw, int col, float a) { if (a <= 0) return; col = tcS(col); st.setStrokeWidth(lw); st.setColor(col(col, a)); r.set(x, y, x + w, y + h); c.drawRoundRect(r, rad, rad, st); }
        void poly(float[] p, int col, float a) { if (a <= 0) return; col = tc(col); path.reset(); path.moveTo(p[0], p[1]); float x0 = p[0], x1 = p[0], y0 = p[1], y1 = p[1]; for (int i = 2; i + 1 < p.length; i += 2) { path.lineTo(p[i], p[i + 1]); x0 = Math.min(x0, p[i]); x1 = Math.max(x1, p[i]); y0 = Math.min(y0, p[i + 1]); y1 = Math.max(y1, p[i + 1]); } path.close(); blend(f, col, a, x0, y0, x1, y1); c.drawPath(path, f); f.setShader(null); }
        void polyline(float[] p, float w, int col, float a) { if (a <= 0) return; col = tcS(col); path.reset(); path.moveTo(p[0], p[1]); for (int i = 2; i + 1 < p.length; i += 2) path.lineTo(p[i], p[i + 1]); st.setStrokeWidth(w); st.setColor(col(col, a)); c.drawPath(path, st); }
        void glow(float x, float y, float rad, int col, float a) { if (a <= 0 || rad <= 0) return; col = tc(col); f.setShader(new RadialGradient(x, y, rad, col(col, a), col(col, 0), Shader.TileMode.CLAMP)); c.drawCircle(x, y, rad, f); f.setShader(null); }
        void vgrad(float x, float y, float w, float h, int c1, int c2, float a) { f.setShader(new LinearGradient(0, y, 0, y + h, col(c1, a), col(c2, a), Shader.TileMode.CLAMP)); c.drawRect(x, y, x + w, y + h, f); f.setShader(null); }
        void crescent(float x, float y, float rad, float ox, float oy, float orad, int col, float a) { c.save(); path.reset(); path.addCircle(ox, oy, orad, Path.Direction.CW); c.clipOutPath(path); circ(x, y, rad, col, a); c.restore(); }
        void clipC(float x, float y, float rad) { c.save(); path.reset(); path.addCircle(x, y, rad, Path.Direction.CW); c.clipPath(path); }
        void rot(float x, float y, float deg) { c.save(); c.rotate(deg, x, y); }
        void zoom(float x, float y, float k) { c.save(); c.scale(k, k, x, y); }
        void back() { c.restore(); }
    }
    // ---------------- maths ----------------
    static final float PI = (float) Math.PI;
    static float sin(float v) { return (float) Math.sin(v); }
    static float cos(float v) { return (float) Math.cos(v); }
    static float min(float a, float b) { return Math.min(a, b); }
    static float max(float a, float b) { return Math.max(a, b); }
    static float fl(float v) { return (float) Math.floor(v); }
    static float frac(float v) { return v - (float) Math.floor(v); }
    static float clamp(float v, float a, float b) { return Math.max(a, Math.min(b, v)); }
    static float abs(float v) { return Math.abs(v); }
    static int ix(float v) { return (int) Math.floor(v); }
    static float hash(float n) { float v = sin(n * 12.9898f + 4.1414f) * 43758.547f; return v - (float) Math.floor(v); }

    // ======================= drawings (from lively.src) =======================
    // Liquid Notch animated drawings: written once, turned into Lively.java (phone) and lively.js (previews) by tools/lively_gen.py.
    // Everything is drawn from the time t (seconds), so it runs at whatever the screen does: 60, 90 or 120 frames a second.

    // ---------- weather kinds ----------
    static int kindOf(int code, float wind) {
        if (code >= 95) return 9;
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return 8;
        if (code == 66 || code == 67) return 7;
        if (code == 65 || code == 81 || code == 82) return 6;
        if (code >= 51 && code <= 64 || code == 80) return 5;
        if (code == 45 || code == 48) return 4;
        if (wind >= 32) return 10;
        if (code == 3) return 3;
        if (code == 2) return 2;
        if (code == 1) return 1;
        return 0;
    }

    // ---------- pieces ----------
    static void sun(Pen p, float x, float y, float r, float t) {
        p.glow(x, y, r * 2.3f, 0xFFB340, 0.38f + 0.12f * sin(t * 2.1f));
        float rot = t * 0.55f;
        for (int i = 0; i < 8; i++) {
            float a = rot + i * PI / 4f, l1 = r * 1.32f, l2 = r * (1.62f + 0.1f * sin(t * 3.2f + i));
            p.line(x + cos(a) * l1, y + sin(a) * l1, x + cos(a) * l2, y + sin(a) * l2, r * 0.17f, 0xFFD60A, 0.95f);
        }
        p.circ(x, y, r, 0xFFC21A, 1f);
        p.circ(x - r * 0.28f, y - r * 0.28f, r * 0.42f, 0xFFE9A6, 0.55f);
    }
    static void star4(Pen p, float x, float y, float r, int col, float a) {
        p.poly(new float[]{x, y - r, x + r * 0.28f, y - r * 0.28f, x + r, y, x + r * 0.28f, y + r * 0.28f, x, y + r, x - r * 0.28f, y + r * 0.28f, x - r, y, x - r * 0.28f, y - r * 0.28f}, col, a);
    }
    static void moon(Pen p, float x, float y, float r, float t) {
        p.glow(x, y, r * 2.1f, 0xBFD4FF, 0.2f + 0.06f * sin(t * 1.3f));
        p.crescent(x, y, r, x + r * 0.52f, y - r * 0.34f, r * 0.84f, 0xF5F3E7, 1f);
        for (int i = 0; i < 3; i++) {
            float tw = 0.5f + 0.5f * sin(t * (2.2f + i * 0.7f) + i * 2f);
            star4(p, x + r * (1.05f + i * 0.32f), y - r * (0.95f - i * 0.75f), r * (0.2f - i * 0.04f) * (0.6f + 0.4f * tw), 0xFFFFFF, 0.35f + 0.65f * tw);
        }
    }
    static void cloud(Pen p, float x, float y, float w, int col, float a) {
        float h = w * 0.36f;
        p.rrect(x - w * 0.46f, y - h * 0.1f, w * 0.92f, h * 0.62f, h * 0.31f, col, a);
        p.circ(x - w * 0.22f, y - h * 0.05f, w * 0.2f, col, a);
        p.circ(x + w * 0.06f, y - h * 0.32f, w * 0.27f, col, a);
        p.circ(x + w * 0.3f, y + h * 0.02f, w * 0.17f, col, a);
    }
    static void drops(Pen p, float x0, float y0, float w, float h, int n, float speed, float len, float slant, float lw, int col, float a, float t, float seed) {
        for (int i = 0; i < n; i++) {
            float px = x0 + (i + 0.5f) / n * w + (hash(i + seed) - 0.5f) * w / n * 0.8f, pr = frac(t * speed * (0.85f + 0.3f * hash(i * 3f + seed)) + hash(i * 7f + seed));
            float yy = y0 + pr * h, fa = sin(pr * PI);
            p.line(px + slant * len * pr, yy, px + slant * len * pr - slant * len, yy - len, lw, col, a * fa);
        }
    }
    static void flakes(Pen p, float x0, float y0, float w, float h, int n, float speed, float r, int col, float a, float t, float seed) {
        for (int i = 0; i < n; i++) {
            float pr = frac(t * speed * (0.7f + 0.5f * hash(i * 5f + seed)) + hash(i * 11f + seed)), px = x0 + (i + 0.5f) / n * w + sin(t * 1.6f + i * 2.1f) * w * 0.06f;
            float rr = r * (0.7f + 0.5f * hash(i * 13f + seed));
            star4(p, px, y0 + pr * h, rr, col, a * sin(pr * PI));
            p.circ(px, y0 + pr * h, rr * 0.45f, col, a * sin(pr * PI));
        }
    }
    static void bolt(Pen p, float x, float y, float h, int col, float a) {
        p.poly(new float[]{x + h * 0.12f, y - h * 0.5f, x - h * 0.24f, y + h * 0.06f, x - h * 0.01f, y + h * 0.06f, x - h * 0.14f, y + h * 0.5f, x + h * 0.26f, y - h * 0.08f, x + h * 0.02f, y - h * 0.08f, x + h * 0.18f, y - h * 0.5f}, col, a);
    }
    static float flash(float t) { float f = frac(t / 2.7f); return f < 0.05f ? 1f : f < 0.09f ? 0.15f : f < 0.13f ? 0.85f : 0f; }
    static void wind(Pen p, float x, float y, float s, float t, int col, float a) {
        for (int i = 0; i < 3; i++) {
            float pr = frac(t * 0.55f + i * 0.33f), yy = y + (i - 1) * s * 0.22f, xs = x - s * 0.55f + pr * s * 0.5f, len = s * (0.42f + 0.12f * i), fa = sin(pr * PI);
            p.line(xs, yy, xs + len, yy, s * 0.07f, col, a * fa);
            p.arc(xs + len, yy - s * 0.08f, s * 0.08f, 90f, -250f, s * 0.07f, col, a * fa);
        }
    }

    // ---------- a small weather icon in a box of size s ----------
    static void weather(Pen p, int kind, boolean night, float x, float y, float s, float t) {
        p.tintPal(0x64D2FF, 0xA28BFF, true);
        float drift = sin(t * 0.8f) * s * 0.045f;
        if (kind == 0) { if (night) moon(p, x, y, s * 0.3f, t); else sun(p, x, y, s * 0.24f, t); return; }
        if (kind == 1 || kind == 2) {
            if (night) moon(p, x - s * 0.12f, y - s * 0.1f, s * (kind == 1 ? 0.24f : 0.2f), t); else sun(p, x - s * 0.12f, y - s * 0.12f, s * (kind == 1 ? 0.19f : 0.16f), t);
            cloud(p, x + s * 0.12f + drift, y + s * 0.16f, s * (kind == 1 ? 0.52f : 0.74f), 0xF2F2F7, 1f); return;
        }
        if (kind == 3) { cloud(p, x + s * 0.14f - drift, y - s * 0.12f, s * 0.56f, 0xAEB4BF, 1f); cloud(p, x - s * 0.04f + drift, y + s * 0.08f, s * 0.8f, 0xF2F2F7, 1f); return; }
        if (kind == 4) {
            cloud(p, x + drift, y - s * 0.16f, s * 0.66f, 0xD8DCE3, 1f);
            for (int i = 0; i < 3; i++) { float off = sin(t * 1.1f + i * 1.9f) * s * 0.1f, yy = y + s * (0.12f + i * 0.14f); p.line(x - s * 0.36f + off, yy, x + s * 0.3f + off * 0.4f, yy, s * 0.07f, 0xD1D5DB, 0.9f - i * 0.2f); }
            return;
        }
        if (kind == 10) { wind(p, x, y, s, t, 0xE5F1FF, 1f); return; }
        boolean dark = kind == 6 || kind == 9;
        float cy = y - s * 0.14f;
        if (kind == 9) { float fz = flash(t); p.glow(x, cy, s * 0.7f, 0xFFF6C2, fz * 0.55f); }
        if (kind == 5 || kind == 6 || kind == 7 || kind == 9) drops(p, x - s * 0.3f, cy + s * 0.12f, s * 0.6f, s * 0.44f, kind == 6 ? 5 : 3, kind == 6 ? 1.8f : 1.1f, s * 0.14f, 0.35f, s * 0.055f, 0x64D2FF, 1f, t, kind);
        if (kind == 7 || kind == 8) flakes(p, x - s * 0.32f, cy + s * 0.12f, s * 0.64f, s * 0.46f, kind == 8 ? 4 : 2, 0.55f, s * 0.07f, 0xFFFFFF, 1f, t, kind + 3);
        cloud(p, x + drift, cy, s * 0.82f, dark ? 0x8E95A3 : 0xF2F2F7, 1f);
        if (kind == 9) { float fz = flash(t); bolt(p, x + s * 0.02f, y + s * 0.2f, s * 0.42f, 0xFFD60A, 0.55f + 0.45f * fz); }
    }

    // ---------- a big sky behind the open weather card ----------
    static void scene(Pen p, int kind, boolean night, float w, float h, float t) {
        p.tint(-1);
        int top = night ? 0x0B1636 : kind == 0 || kind == 1 ? 0x2F8BFF : kind == 9 ? 0x2B1F4A : kind == 6 ? 0x2C3E55 : kind == 8 || kind == 7 ? 0x7FA6C9 : kind == 4 ? 0x7D8794 : 0x4F6E9A;
        int bot = night ? 0x24346B : kind == 0 || kind == 1 ? 0x8CC8FF : kind == 9 ? 0x473A66 : kind == 6 ? 0x5A6F8A : kind == 8 || kind == 7 ? 0xC7D9EA : kind == 4 ? 0xB5BDC7 : 0x8FAAC7;
        p.vgrad(0, 0, w, h, top, bot, 1f);
        if (night) for (int i = 0; i < 22; i++) { float tw = 0.5f + 0.5f * sin(t * (1.2f + hash(i) * 2f) + i); p.circ(hash(i * 3f) * w, hash(i * 5f + 1f) * h * 0.7f, 0.6f + hash(i * 7f) * 1.4f, 0xFFFFFF, 0.25f + 0.6f * tw); }
        if (kind <= 2) { if (night) moon(p, w * 0.83f, h * 0.24f, h * 0.13f, t); else sun(p, w * 0.83f, h * 0.22f, h * 0.12f, t); }
        int nc = kind == 0 ? 0 : kind == 1 ? 2 : kind == 2 ? 3 : 5;
        for (int i = 0; i < nc; i++) {
            float cw = h * (0.5f + hash(i * 9f) * 0.5f), sp = 0.012f + hash(i * 4f) * 0.02f, cx = frac(t * sp + hash(i * 6f)) * (w + cw * 2f) - cw, cy = h * (0.1f + hash(i * 8f) * 0.45f);
            cloud(p, cx, cy, cw, kind == 9 || kind == 6 ? 0x3A3F52 : 0xFFFFFF, kind == 9 || kind == 6 ? 0.55f : 0.32f);
        }
        if (kind == 4) for (int i = 0; i < 4; i++) { float off = sin(t * 0.35f + i * 1.7f) * w * 0.12f; p.rrect(-w * 0.2f + off, h * (0.25f + i * 0.18f), w * 1.4f, h * 0.1f, h * 0.05f, 0xFFFFFF, 0.13f); }
        if (kind == 5 || kind == 6 || kind == 7 || kind == 9) drops(p, -w * 0.1f, -h * 0.1f, w * 1.2f, h * 1.2f, kind == 6 || kind == 9 ? 46 : 22, kind == 6 ? 1.6f : 1.1f, h * 0.12f, 0.3f, 1.6f, 0xCFE8FF, 0.55f, t, 2f);
        if (kind == 7 || kind == 8) flakes(p, 0, -h * 0.1f, w, h * 1.15f, kind == 8 ? 30 : 14, 0.22f, h * 0.022f, 0xFFFFFF, 0.9f, t, 4f);
        if (kind == 10) for (int i = 0; i < 6; i++) { float pr = frac(t * 0.4f + hash(i * 3f)), yy = h * (0.15f + hash(i * 7f) * 0.7f), xs = -w * 0.3f + pr * w * 1.4f; p.line(xs, yy, xs + w * 0.25f, yy, 1.6f, 0xFFFFFF, 0.4f * sin(pr * PI)); }
        if (kind == 9) { float fz = flash(t); p.rrect(0, 0, w, h, 0, 0xFFFFFF, fz * 0.28f); if (fz > 0.5f) bolt(p, w * (0.25f + hash(fl(t / 2.7f)) * 0.5f), h * 0.4f, h * 0.55f, 0xFFF3B0, fz); }
    }

    // ---------- ring / vibrate / silent ----------
    static void bell(Pen p, float x, float y, float s, int col, float a) {
        p.circ(x, y - s * 0.32f, s * 0.05f, col, a);
        p.circ(x, y - s * 0.04f, s * 0.24f, col, a);
        p.rrect(x - s * 0.24f, y - s * 0.04f, s * 0.48f, s * 0.24f, s * 0.02f, col, a);
        p.rrect(x - s * 0.32f, y + s * 0.16f, s * 0.64f, s * 0.07f, s * 0.035f, col, a);
        p.circ(x, y + s * 0.28f, s * 0.07f, col, a);
    }
    static void ringer(Pen p, int mode, float x, float y, float s, float t) {
        p.tintPal(0xFF9F0A, 0xFF375F, true);
        float env = clamp(1f - frac(t / 1.5f) * 2.3f, 0f, 1f);
        if (mode == 0) {
            p.rot(x, y - s * 0.32f, 22f * sin(t * 15f) * env + 4f * sin(t * 2.4f)); bell(p, x, y, s, 0xFFFFFF, 1f); p.back();
            for (int i = 0; i < 2; i++) { float a = env * (0.9f - i * 0.35f); p.arc(x, y, s * (0.4f + i * 0.13f), -40f, 80f, s * 0.05f, 0x30D158, a); p.arc(x, y, s * (0.4f + i * 0.13f), 140f, 80f, s * 0.05f, 0x30D158, a); }
        } else if (mode == 1) {
            float dx = sin(t * 48f) * s * 0.035f * env + sin(t * 2.4f) * s * 0.012f;
            p.rrectS(x - s * 0.15f + dx, y - s * 0.3f, s * 0.3f, s * 0.6f, s * 0.07f, s * 0.06f, 0xFFFFFF, 1f);
            for (int k = -1; k <= 1; k += 2) {
                float bx = x + k * s * 0.32f;
                p.polyline(new float[]{bx, y - s * 0.2f, bx + k * s * 0.07f, y - s * 0.1f, bx, y, bx + k * s * 0.07f, y + s * 0.1f, bx, y + s * 0.2f}, s * 0.05f, 0xFF9F0A, 0.3f + 0.7f * env);
            }
        } else {
            float lt = frac(t / 2.6f) * 2.6f, q = clamp(lt * 2.6f, 0f, 1f), sh = sin(lt * 40f) * s * 0.03f * clamp(1f - lt * 1.5f, 0f, 1f);
            bell(p, x + sh, y + sin(t * 2.2f) * s * 0.015f, s, 0xFFFFFF, 0.85f);
            p.line(x - s * 0.34f, y - s * 0.34f, x - s * 0.34f + s * 0.68f * q, y - s * 0.34f + s * 0.68f * q, s * 0.12f, 0x000000, 0.9f);
            p.line(x - s * 0.34f, y - s * 0.34f, x - s * 0.34f + s * 0.68f * q, y - s * 0.34f + s * 0.68f * q, s * 0.065f, 0xFF453A, 1f);
        }
    }

    // ---------- Wi-Fi lost / back ----------
    static void wifi(Pen p, int state, float x, float y, float s, float t) {
        p.tintPal(0x0A84FF, 0x64D2FF, true);
        float by = y + s * 0.26f;
        for (int i = 0; i < 3; i++) {
            float a = state == 1 ? 0.25f + 0.75f * clamp(frac(t * 0.8f) * 4f - i, 0f, 1f) : 0.3f;
            p.arc(x, by, s * (0.18f + i * 0.15f), 225f, 90f, s * 0.075f, state == 1 ? 0x64D2FF : 0xFFFFFF, a);
        }
        p.circ(x, by, s * 0.06f, state == 1 ? 0x64D2FF : 0xFFFFFF, state == 1 ? 1f : 0.4f);
        if (state == 0) {
            float lt = frac(t / 2.4f) * 2.4f, q = clamp(lt * 3f, 0f, 1f) * (1f + 0.08f * sin(t * 5f)), r = s * 0.14f * q, cx = x + s * 0.27f, cy = y - s * 0.18f;
            for (int i = 0; i < 3; i++) { float sc = frac(t * 0.6f - i * 0.33f); p.arc(x, by, s * (0.18f + i * 0.15f), 225f, 90f, s * 0.075f, 0xFF453A, 0.25f * (1f - abs(sc - 0.5f) * 2f)); }   // the bars look for a signal
            p.circ(cx, cy, s * 0.17f * q, 0xFF453A, 1f);
            p.line(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, s * 0.05f, 0xFFFFFF, 1f);
            p.line(cx + r * 0.55f, cy - r * 0.55f, cx - r * 0.55f, cy + r * 0.55f, s * 0.05f, 0xFFFFFF, 1f);
        }
    }

    // ---------- earbuds, recording, location, done, call, low battery ----------
    static void buds(Pen p, float x, float y, float s, float t) {
        p.tintPal(0x5E5CE6, 0x64D2FF, true);
        for (int k = -1; k <= 1; k += 2) {
            float fy = sin(t * 2.4f + k) * s * 0.035f, pop = clamp(t * 3f - (k + 1) * 0.3f, 0f, 1f), bx = x + k * s * 0.17f, by = y - s * 0.12f + fy;
            p.rrect(bx - s * 0.045f + k * s * 0.03f, by, s * 0.09f, s * 0.36f * pop, s * 0.045f, 0xE5E5EA, 1f);
            p.circ(bx, by, s * 0.13f * pop, 0xFFFFFF, 1f);
            p.circ(bx - k * s * 0.05f, by + s * 0.01f, s * 0.04f * pop, 0x8E8E93, 1f);
        }
    }
    static void rec(Pen p, float x, float y, float s, float t) {
        p.tint(-1);
        float pr = frac(t * 0.9f);
        p.ring(x, y, s * (0.18f + pr * 0.24f), s * 0.05f, 0xFF453A, (1f - pr) * 0.8f);
        p.circ(x, y, s * (0.17f + 0.02f * sin(t * 6f)), 0xFF453A, 1f);
    }
    static void pin(Pen p, float x, float y, float s, float t) {
        float u = frac(t / 2.4f), dy = u < 0.3f ? -(1f - u / 0.3f) * (1f - u / 0.3f) * s * 0.42f : u < 0.42f ? -sin((u - 0.3f) / 0.12f * PI) * s * 0.06f : 0f;
        if (u > 0.3f) { float rp = clamp((u - 0.3f) / 0.5f, 0f, 1f); p.ring(x, y + s * 0.34f, s * (0.08f + rp * 0.3f), s * 0.04f, 0x30D158, (1f - rp) * 0.8f); }
        float py = y - s * 0.08f + dy;
        p.poly(new float[]{x - s * 0.17f, py + s * 0.05f, x, py + s * 0.4f, x + s * 0.17f, py + s * 0.05f}, 0xFF453A, 1f);
        p.circ(x, py, s * 0.21f, 0xFF453A, 1f);
        p.circ(x, py, s * 0.08f, 0xFFFFFF, 1f);
    }
    static void tick(Pen p, float x, float y, float s, float t, int col) {
        float t0 = t; t = frac(t / 3f) * 3f;
        p.ring(x, y, s * (0.4f + frac(t0 * 0.5f) * 0.12f), s * 0.03f, col, 0.35f * (1f - frac(t0 * 0.5f)));
        float q = clamp(t * 2.4f, 0f, 1f), c1 = clamp((t - 0.25f) * 5f, 0f, 1f), c2 = clamp((t - 0.45f) * 4f, 0f, 1f);
        p.arc(x, y, s * 0.4f, -90f, 360f * q, s * 0.08f, col, 1f);
        float ax = x - s * 0.18f, ay = y + s * 0.01f, bx = x - s * 0.05f, by = y + s * 0.14f, cx = x + s * 0.2f, cy = y - s * 0.13f;
        if (c1 > 0f) p.line(ax, ay, ax + (bx - ax) * c1, ay + (by - ay) * c1, s * 0.09f, col, 1f);
        if (c2 > 0f) p.line(bx, by, bx + (cx - bx) * c2, by + (cy - by) * c2, s * 0.09f, col, 1f);
    }
    static void callWaves(Pen p, float x, float y, float s, float t, int col) {
        p.tint(-1);
        for (int i = 0; i < 3; i++) { float pr = frac(t * 0.75f + i / 3f); p.ring(x, y, s * (0.2f + pr * 0.3f), s * 0.04f, col, (1f - pr) * 0.7f); }
    }
    static void lowBattery(Pen p, float x, float y, float s, float t) {
        p.tintPal(0xFF453A, 0xFF9F0A, true);
        p.rrectS(x - s * 0.34f, y - s * 0.17f, s * 0.62f, s * 0.34f, s * 0.08f, s * 0.05f, 0xFFFFFF, 0.9f);
        p.rrect(x + s * 0.3f, y - s * 0.07f, s * 0.06f, s * 0.14f, s * 0.03f, 0xFFFFFF, 0.9f);
        p.rrect(x - s * 0.28f, y - s * 0.11f, s * 0.12f, s * 0.22f, s * 0.04f, 0xFF453A, 0.35f + 0.65f * (0.5f + 0.5f * sin(t * 7f)));
    }

    // ---------- charging styles 4..10 (style, level 0..1) ----------
    static void charge(Pen p, int style, float level, int col, float w, float h, float t) {
        p.tint(-1);
        float x = w / 2f, y = h / 2f, s = min(w, h), r = s * 0.42f, lw = s * 0.07f;
        if (style == 4) {   // liquid: a glass filling up with a moving wave
            p.ring(x, y, r, lw * 0.6f, 0xFFFFFF, 0.3f);
            p.clipC(x, y, r - lw * 0.5f);
            float lvl = y + r - 2f * r * level;
            float[] pts = new float[52];
            for (int i = 0; i < 24; i++) { float px = x - r + 2f * r * i / 23f; pts[i * 2] = px; pts[i * 2 + 1] = lvl + sin(px / r * 3.2f + t * 3.4f) * r * 0.08f; }
            pts[48] = x + r; pts[49] = y + r + 2f; pts[50] = x - r; pts[51] = y + r + 2f;
            p.poly(pts, col, 0.9f);
            for (int i = 0; i < 4; i++) { float pr = frac(t * 0.5f + hash(i * 3f)); p.circ(x - r * 0.5f + hash(i * 5f) * r, y + r - pr * (y + r - lvl), s * 0.025f, 0xFFFFFF, 0.6f * (1f - pr)); }
            p.back(); return;
        }
        p.ring(x, y, r, lw, 0xFFFFFF, 0.16f);
        p.arc(x, y, r, -90f, 360f * level, lw, col, 1f);
        if (style == 5) { p.clipC(x, y, r - lw); for (int i = 0; i < 7; i++) { float pr = frac(t * (0.35f + hash(i) * 0.3f) + hash(i * 7f)); p.ring(x - r * 0.6f + hash(i * 3f) * r * 1.2f + sin(t * 2f + i) * s * 0.03f, y + r - pr * r * 2f, s * (0.03f + hash(i * 9f) * 0.035f), s * 0.015f, col, 0.9f * sin(pr * PI)); } p.back(); }
        if (style == 6) for (int i = 0; i < 3; i++) { float a = t * (1.6f + i * 0.7f) + i * 2.1f; for (int k = 0; k < 6; k++) { float aa = a - k * 0.12f; p.circ(x + cos(aa) * r, y + sin(aa) * r, s * (0.045f - k * 0.006f), i == 1 ? 0xFFFFFF : col, 1f - k * 0.16f); } }
        if (style == 7) for (int i = 0; i < 10; i++) { float pr = frac(t * 0.5f + hash(i * 3f)), px = x - r + hash(i * 5f) * 2f * r; star4(p, px, y - r + pr * 2f * r, s * 0.04f * sin(pr * PI), i % 2 == 0 ? 0xFFFFFF : col, sin(pr * PI)); }
        if (style == 8) for (int i = 0; i < 6; i++) { float pr = frac(t * 0.3f + hash(i * 4f)), px = x - r + hash(i * 6f) * 2f * r + sin(t * 1.3f + i) * s * 0.08f, py = y - r * 1.1f + pr * r * 2.2f; p.rot(px, py, t * 90f + i * 60f); p.poly(new float[]{px, py - s * 0.05f, px + s * 0.03f, py, px, py + s * 0.05f, px - s * 0.03f, py}, i % 2 == 0 ? 0xFF9EC7 : 0xFFD6E5, 0.9f * sin(pr * PI)); p.back(); }
        if (style == 9) { float[] pts = new float[48]; for (int i = 0; i < 24; i++) { float u = i / 23f, ph = frac(u - t * 0.6f), v = ph < 0.08f ? sin(ph / 0.08f * PI) * -0.9f : ph < 0.12f ? sin((ph - 0.08f) / 0.04f * PI) * 0.4f : 0f; pts[i * 2] = x - r * 0.75f + u * r * 1.5f; pts[i * 2 + 1] = y + v * r * 0.55f; } p.polyline(pts, s * 0.045f, col, 1f); }
        if (style == 10) { float pu = 0.75f + 0.25f * sin(t * 5f); p.glow(x, y, r * 0.9f, 0x64D2FF, 0.35f * pu); bolt(p, x, y, r * 1.1f, 0x9BE7FF, pu); for (int i = 0; i < 5; i++) { float a = t * 0.8f + i * PI * 0.4f; star4(p, x + cos(a) * r * 0.7f, y + sin(a) * r * 0.7f, s * 0.035f * (0.5f + 0.5f * sin(t * 4f + i)), 0xFFFFFF, 0.9f); } }
        if (style != 10) bolt(p, x, y, r * 0.75f, 0xFFFFFF, 0.95f);
    }

    // ======================= LIVE ACTIVITY ICONS =======================
    // ICONS: airplane_on airplane_off dnd_on dnd_off torch_on torch_off hotspot bt_on bt_off location_on location_off nfc saver dark_mode light_mode rotation usb headset mic_on cam_on screenshot storage_full hot cool full_charge wireless fast_charge unplug critical_bat vpn wifi_connect mobile_data cast timezone time_changed app_installed app_updated app_removed system_update sync message email missed_call voicemail video_call group_call meeting like follow comment mention live story share reaction typing sms bell_badge contact dating delivery_food ride package out_for_delivery delivered order_placed shopping_bag coupon sale coin_in coin_out bank card_payment stocks_up stocks_down crypto bill_due refund wallet gift flight boarding train bus bike walking running turn_left turn_right straight u_turn roundabout parking fuel ev_station hotel compass map heart_rate workout steps sleep meditation water medicine food coffee calories birthday party fireworks music_note podcast audiobook news game trophy school alarm_clock stopwatch hourglass calendar reminder todo file photo video film tv smart_home doorbell security warning key lock emergency umbrella rocket globe ai translate printer nearby_share qr watch
    static void heart(Pen p, float x, float y, float s, int col, float a) {
        p.circ(x - s * 0.24f, y - s * 0.1f, s * 0.26f, col, a); p.circ(x + s * 0.24f, y - s * 0.1f, s * 0.26f, col, a);
        p.poly(new float[]{x - s * 0.49f, y - s * 0.02f, x, y + s * 0.48f, x + s * 0.49f, y - s * 0.02f}, col, a);
    }
    static void map4(Pen p, float x, float y, float s, int col) { p.rrect(x - s * 0.38f, y - s * 0.32f, s * 0.76f, s * 0.64f, s * 0.08f, col, 1f); p.line(x - s * 0.38f, y + s * 0.06f, x + s * 0.38f, y - s * 0.12f, s * 0.05f, 0xFBBC04, 0.9f); p.line(x - s * 0.06f, y - s * 0.32f, x + s * 0.1f, y + s * 0.32f, s * 0.04f, 0x8E8E93, 0.8f); }
    static void bubble(Pen p, float x, float y, float w, float h, int col, float a) {
        p.rrect(x - w / 2f, y - h / 2f, w, h, h * 0.45f, col, a);
        p.poly(new float[]{x - w * 0.28f, y + h * 0.3f, x - w * 0.4f, y + h * 0.75f, x - w * 0.06f, y + h * 0.38f}, col, a);
    }
    static void person(Pen p, float x, float y, float s, int col, float a) { p.circ(x, y - s * 0.18f, s * 0.17f, col, a); p.rrect(x - s * 0.3f, y + s * 0.04f, s * 0.6f, s * 0.34f, s * 0.17f, col, a); }
    static void wheel(Pen p, float x, float y, float r, float t, int col) {
        p.ring(x, y, r * 0.8f, r * 0.38f, col, 1f);
        for (int i = 0; i < 3; i++) { float an = t * 9f + i * 2.094f; p.line(x, y, x + cos(an) * r * 0.62f, y + sin(an) * r * 0.62f, r * 0.16f, 0x8E8E93, 1f); }
    }
    static void gear(Pen p, float x, float y, float r, float rot, int col, float a) {
        for (int i = 0; i < 8; i++) { float an = rot + i * PI / 4f; p.line(x + cos(an) * r * 0.7f, y + sin(an) * r * 0.7f, x + cos(an) * r * 1.1f, y + sin(an) * r * 1.1f, r * 0.34f, col, a); }
        p.circ(x, y, r * 0.8f, col, a); p.circ(x, y, r * 0.32f, 0x1C1C1E, a);
    }
    static void arrowHead(Pen p, float x, float y, float ang, float s, int col, float a) {
        p.poly(new float[]{x + cos(ang) * s, y + sin(ang) * s, x + cos(ang + 2.4f) * s, y + sin(ang + 2.4f) * s, x + cos(ang - 2.4f) * s, y + sin(ang - 2.4f) * s}, col, a);
    }
    static void coin(Pen p, float x, float y, float r, float flip, int col, float a) {
        float k = max(0.14f, abs(cos(flip)));
        p.rrect(x - r * k, y - r, 2f * r * k, 2f * r, r * k, col, a); p.rrect(x - r * k * 0.55f, y - r * 0.55f, 1.1f * r * k, 1.1f * r, r * k * 0.55f, 0xFFFFFF, a * 0.3f);
    }
    static void clockF(Pen p, float x, float y, float r, float h, float m, int col) {
        p.ring(x, y, r, r * 0.16f, col, 1f);
        p.line(x, y, x + cos(h) * r * 0.48f, y + sin(h) * r * 0.48f, r * 0.17f, col, 1f); p.line(x, y, x + cos(m) * r * 0.76f, y + sin(m) * r * 0.76f, r * 0.12f, col, 1f);
    }
    static void zz(Pen p, float x, float y, float s, int col, float a) { p.polyline(new float[]{x - s, y - s, x + s, y - s, x - s, y + s, x + s, y + s}, s * 0.4f, col, a); }
    static void box(Pen p, float x, float y, float s, int col, float a) {
        p.rrect(x - s * 0.32f, y - s * 0.24f, s * 0.64f, s * 0.5f, s * 0.06f, col, a);
        p.line(x - s * 0.32f, y - s * 0.07f, x + s * 0.32f, y - s * 0.07f, s * 0.035f, 0x000000, a * 0.3f);
        p.rrect(x - s * 0.05f, y - s * 0.24f, s * 0.1f, s * 0.2f, s * 0.01f, 0xFFFFFF, a * 0.55f);
    }
    static void phoneR(Pen p, float x, float y, float s, int col, float a) { p.rrectS(x - s * 0.15f, y - s * 0.28f, s * 0.3f, s * 0.56f, s * 0.07f, s * 0.05f, col, a); }
    static void house(Pen p, float x, float y, float s, int col, float a) {
        p.poly(new float[]{x - s * 0.38f, y - s * 0.02f, x, y - s * 0.36f, x + s * 0.38f, y - s * 0.02f}, col, a);
        p.rrect(x - s * 0.28f, y - s * 0.05f, s * 0.56f, s * 0.38f, s * 0.04f, col, a);
    }
    static void plane(Pen p, float x, float y, float s, float ang, int col, float a) {
        p.rot(x, y, ang);
        p.rrect(x - s * 0.42f, y - s * 0.06f, s * 0.84f, s * 0.12f, s * 0.06f, col, a);
        p.poly(new float[]{x - s * 0.04f, y, x - s * 0.2f, y - s * 0.4f, x + s * 0.04f, y - s * 0.4f, x + s * 0.16f, y}, col, a);
        p.poly(new float[]{x - s * 0.04f, y, x - s * 0.2f, y + s * 0.4f, x + s * 0.04f, y + s * 0.4f, x + s * 0.16f, y}, col, a);
        p.poly(new float[]{x - s * 0.42f, y, x - s * 0.48f, y - s * 0.18f, x - s * 0.36f, y - s * 0.18f, x - s * 0.3f, y}, col, a);
        p.back();
    }
    static void road(Pen p, float x, float y, float s, float t, float speed) {
        for (int i = 0; i < 3; i++) { float u = frac(t * speed + i / 3f), xx = x + s * 0.5f - u * s * 1.1f; p.line(xx, y + s * 0.38f, xx + s * 0.16f, y + s * 0.38f, s * 0.045f, 0xFFFFFF, 0.5f * sin(u * PI)); }
    }
    static void mini(Pen p, float x, float y, float s, float t, int col, int body) {   // a vehicle seen from the side: 0 car, 1 bus, 2 truck, 3 train, 4 scooter
        float b = sin(t * 18f) * s * 0.012f;
        if (body == 0) { p.rrect(x - s * 0.38f, y - s * 0.02f + b, s * 0.76f, s * 0.2f, s * 0.08f, col, 1f); p.rrect(x - s * 0.22f, y - s * 0.16f + b, s * 0.42f, s * 0.2f, s * 0.08f, col, 1f); p.rrect(x - s * 0.16f, y - s * 0.12f + b, s * 0.13f, s * 0.1f, s * 0.03f, 0xBFE6FF, 0.9f); p.rrect(x + s * 0.01f, y - s * 0.12f + b, s * 0.13f, s * 0.1f, s * 0.03f, 0xBFE6FF, 0.9f); }
        if (body == 1 || body == 3) { p.rrect(x - s * 0.42f, y - s * 0.2f + b, s * 0.84f, s * 0.36f, s * (body == 3 ? 0.14f : 0.06f), col, 1f); for (int i = 0; i < 4; i++) p.rrect(x - s * 0.34f + i * s * 0.18f, y - s * 0.14f + b, s * 0.12f, s * 0.11f, s * 0.025f, 0xBFE6FF, 0.95f); }
        if (body == 2) { p.rrect(x - s * 0.42f, y - s * 0.24f + b, s * 0.52f, s * 0.4f, s * 0.04f, col, 1f); p.rrect(x + s * 0.12f, y - s * 0.08f + b, s * 0.28f, s * 0.24f, s * 0.06f, 0xFFFFFF, 1f); p.rrect(x + s * 0.2f, y - s * 0.04f + b, s * 0.12f, s * 0.08f, s * 0.02f, 0xBFE6FF, 1f); }
        if (body == 4) { p.rrect(x - s * 0.22f, y - s * 0.02f + b, s * 0.4f, s * 0.14f, s * 0.07f, col, 1f); p.line(x + s * 0.16f, y + b, x + s * 0.24f, y - s * 0.26f + b, s * 0.06f, col, 1f); p.rrect(x - s * 0.3f, y - s * 0.26f + b, s * 0.24f, s * 0.2f, s * 0.05f, 0xFF9F0A, 1f); }
        float wr = s * (body == 4 ? 0.1f : 0.1f), wy = y + s * (body == 1 || body == 3 ? 0.18f : 0.2f);
        if (body == 3) { wheel(p, x - s * 0.26f, wy, wr * 0.8f, t, 0x3A3A3C); wheel(p, x + s * 0.26f, wy, wr * 0.8f, t, 0x3A3A3C); }
        else { wheel(p, x - s * 0.24f, wy, wr, t, 0x3A3A3C); wheel(p, x + s * 0.24f, wy, wr, t, 0x3A3A3C); }
    }
    static void walker(Pen p, float x, float y, float s, float t, float speed, int col) {
        float ph = t * speed, lg = sin(ph) * 0.5f, ar = sin(ph + PI) * 0.6f, bob = abs(sin(ph)) * s * 0.03f;
        float hx = x, hy = y - s * 0.3f - bob, hip = y + s * 0.06f - bob;
        p.circ(hx + s * 0.03f, hy, s * 0.09f, col, 1f); p.line(hx, hy + s * 0.1f, hx, hip, s * 0.08f, col, 1f);
        p.line(hx, hy + s * 0.16f, hx + sin(ar) * s * 0.2f, hy + s * 0.16f + cos(ar) * s * 0.18f, s * 0.065f, col, 1f); p.line(hx, hy + s * 0.16f, hx - sin(ar) * s * 0.2f, hy + s * 0.16f + cos(ar) * s * 0.18f, s * 0.065f, col, 0.6f);
        p.line(hx, hip, hx + sin(lg) * s * 0.26f, hip + cos(lg) * s * 0.28f, s * 0.075f, col, 1f); p.line(hx, hip, hx - sin(lg) * s * 0.26f, hip + cos(lg) * s * 0.28f, s * 0.075f, col, 0.6f);
    }
    static void turn(Pen p, float x, float y, float s, float t, int dir) {   // -1 left, 1 right, 0 straight, 2 u-turn
        float u = frac(t * 0.7f), k = clamp(u * 1.6f, 0f, 1f), col = 0;
        int c = 0x0A84FF;
        p.rrect(x - s * 0.42f, y - s * 0.42f, s * 0.84f, s * 0.84f, s * 0.22f, c, 0.25f);
        if (dir == 0) { float yy = y + s * 0.3f - k * s * 0.5f; p.line(x, y + s * 0.3f, x, yy, s * 0.13f, 0xFFFFFF, 1f); arrowHead(p, x, yy - s * 0.06f, -PI / 2f, s * 0.17f, 0xFFFFFF, 1f); return; }
        if (dir == 2) { p.line(x + s * 0.12f, y + s * 0.3f, x + s * 0.12f, y - s * 0.05f, s * 0.12f, 0xFFFFFF, 1f); p.arc(x - s * 0.02f, y - s * 0.05f, s * 0.14f, 0f, -180f * k, s * 0.12f, 0xFFFFFF, 1f); if (k > 0.95f) arrowHead(p, x - s * 0.16f, y + s * 0.08f, PI / 2f, s * 0.15f, 0xFFFFFF, 1f); return; }
        float ex = x + dir * s * 0.3f * k;
        p.line(x, y + s * 0.32f, x, y - s * 0.02f, s * 0.12f, 0xFFFFFF, 1f); p.arc(x + dir * s * 0.16f, y - s * 0.02f, s * 0.16f, dir > 0 ? 180f : 0f, dir > 0 ? 90f : -90f, s * 0.12f, 0xFFFFFF, 1f);
        p.line(x + dir * s * 0.16f, y - s * 0.18f, ex + dir * s * 0.02f, y - s * 0.18f, s * 0.12f, 0xFFFFFF, 1f); arrowHead(p, ex + dir * s * 0.1f, y - s * 0.18f, dir > 0 ? 0f : PI, s * 0.16f, 0xFFFFFF, 1f);
    }
    static void sparkle(Pen p, float x, float y, float s, float t, int n, int col) {
        for (int i = 0; i < n; i++) { float u = frac(t * 0.8f + hash(i * 3f)), a = hash(i * 7f) * 2f * PI; star4(p, x + cos(a) * s * (0.25f + u * 0.25f), y + sin(a) * s * (0.25f + u * 0.25f), s * 0.07f * sin(u * PI), col, sin(u * PI)); }
    }

    /** every animation stays alive: a soft breath all the time, and the ones that play once (switch off, slide in) play again every few seconds */
    static void icon(Pen p, int id, float x, float y, float s, float t) {
        boolean once = id == 3 || id == 5 || id == 8 || id == 10 || id == 13 || id == 27 || id == 30;
        float tt = once ? frac(t / 2.8f) * 2.8f : t;
        p.tint(id);   // its own colours for its grey parts
        p.zoom(x, y, 1f + 0.035f * sin(t * 2.6f));
        iconBody(p, id, x, y, s, tt);
        p.back();
        p.tint(-1);
    }
    static void iconBody(Pen p, int id, float x, float y, float s, float t) {
        float u = frac(t), w2 = s * 0.5f;
        switch (id) {
            case 0: { float k = frac(t * 0.45f); p.line(x - s * 0.5f + k * s * 0.6f, y + s * 0.25f - k * s * 0.3f, x - s * 0.5f, y + s * 0.25f, s * 0.04f, 0xFFFFFF, 0.35f); plane(p, x - s * 0.2f + k * s * 0.55f, y + s * 0.18f - k * s * 0.4f, s * 0.55f, -28f, 0xFF9F0A, sin(k * PI) * 1.4f); break; }
            case 1: { float k = clamp(frac(t * 0.4f) * 1.4f, 0f, 1f); p.line(x - s * 0.45f, y + s * 0.34f, x + s * 0.45f, y + s * 0.34f, s * 0.05f, 0x8E8E93, 1f); plane(p, x - s * 0.3f + k * s * 0.35f, y - s * 0.25f + k * s * 0.5f, s * 0.55f, 18f - k * 18f, 0x8E8E93, 1f); break; }
            case 2: { p.crescent(x - s * 0.05f, y + s * 0.05f, s * 0.3f, x + s * 0.1f, y - s * 0.07f, s * 0.26f, 0x5E5CE6, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 0.5f + i / 3f); zz(p, x + s * 0.18f + k * s * 0.18f, y - s * 0.05f - k * s * 0.4f, s * (0.04f + i * 0.015f), 0xBF5AF2, sin(k * PI)); } break; }
            case 3: { float k = clamp(t * 0.7f, 0f, 1f); p.line(x - s * 0.42f, y + s * 0.2f, x + s * 0.42f, y + s * 0.2f, s * 0.05f, 0xFFFFFF, 0.6f); p.clipC(x, y - s * 0.1f, s * 0.42f); sun(p, x, y + s * 0.2f - k * s * 0.25f, s * 0.18f, t); p.back(); break; }
            case 4: { float fl2 = 0.8f + 0.2f * sin(t * 30f) * sin(t * 7f); p.poly(new float[]{x + s * 0.02f, y - s * 0.06f, x + s * 0.5f, y - s * 0.32f, x + s * 0.5f, y + s * 0.32f, x + s * 0.02f, y + s * 0.06f}, 0xFFF3B0, 0.45f * fl2); p.rrect(x - s * 0.42f, y - s * 0.08f, s * 0.36f, s * 0.16f, s * 0.04f, 0xC7C7CC, 1f); p.rrect(x - s * 0.08f, y - s * 0.12f, s * 0.12f, s * 0.24f, s * 0.04f, 0xFFD60A, 1f); break; }
            case 5: { float k = clamp(1f - t * 1.2f, 0f, 1f); p.poly(new float[]{x + s * 0.02f, y - s * 0.06f, x + s * 0.02f + s * 0.48f * k, y - s * 0.32f * k, x + s * 0.02f + s * 0.48f * k, y + s * 0.32f * k, x + s * 0.02f, y + s * 0.06f}, 0xFFF3B0, 0.4f * k); p.rrect(x - s * 0.42f, y - s * 0.08f, s * 0.36f, s * 0.16f, s * 0.04f, 0x8E8E93, 1f); p.rrect(x - s * 0.08f, y - s * 0.12f, s * 0.12f, s * 0.24f, s * 0.04f, 0x636366, 1f); break; }
            case 6: { p.circ(x, y, s * 0.08f, 0x30D158, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 0.8f + i / 3f), r = s * (0.12f + k * 0.34f); p.arc(x, y, r, -50f, 100f, s * 0.05f, 0x30D158, 1f - k); p.arc(x, y, r, 130f, 100f, s * 0.05f, 0x30D158, 1f - k); } break; }
            case 7: { float k = frac(t * 0.8f); p.ring(x, y, s * (0.2f + k * 0.25f), s * 0.035f, 0x0A84FF, 1f - k); p.polyline(new float[]{x - s * 0.14f, y - s * 0.12f, x + s * 0.13f, y + s * 0.12f, x, y + s * 0.26f, x, y - s * 0.26f, x + s * 0.13f, y - s * 0.12f, x - s * 0.14f, y + s * 0.12f}, s * 0.06f, 0x0A84FF, 1f); break; }
            case 8: { float k = clamp(t * 2.5f, 0f, 1f); p.polyline(new float[]{x - s * 0.14f, y - s * 0.12f, x + s * 0.13f, y + s * 0.12f, x, y + s * 0.26f, x, y - s * 0.26f, x + s * 0.13f, y - s * 0.12f, x - s * 0.14f, y + s * 0.12f}, s * 0.06f, 0x8E8E93, 1f); p.line(x - s * 0.3f, y - s * 0.3f, x - s * 0.3f + s * 0.6f * k, y - s * 0.3f + s * 0.6f * k, s * 0.06f, 0xFF453A, 1f); break; }
            case 9: { p.ring(x, y, s * 0.38f, s * 0.03f, 0x30D158, 0.5f); p.ring(x, y, s * 0.22f, s * 0.03f, 0x30D158, 0.35f); float an = t * 3f; for (int i = 0; i < 8; i++) p.line(x, y, x + cos(an - i * 0.08f) * s * 0.38f, y + sin(an - i * 0.08f) * s * 0.38f, s * 0.05f, 0x30D158, 0.8f - i * 0.1f); p.circ(x + s * 0.2f * cos(1.3f), y - s * 0.12f, s * 0.05f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 5f)); break; }
            case 10: { float k = clamp(t * 1.6f - 0.3f, 0f, 1f); pin(p, x, y, s * 0.9f, 0.9f + t * 0.4f); p.line(x - s * 0.3f, y - s * 0.32f, x - s * 0.3f + s * 0.6f * k, y - s * 0.32f + s * 0.64f * k, s * 0.07f, 0x8E8E93, 1f); break; }
            case 11: { p.rrect(x - s * 0.32f, y - s * 0.2f, s * 0.36f, s * 0.42f, s * 0.05f, 0x0A84FF, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 1f + i / 3f); p.arc(x + s * 0.05f, y, s * (0.12f + i * 0.1f), -45f, 90f, s * 0.05f, 0x64D2FF, 0.3f + 0.7f * (1f - abs(k - 0.5f) * 2f)); } break; }
            case 12: { float sw = sin(t * 2.2f) * 12f; p.rot(x, y + s * 0.3f, sw); p.poly(new float[]{x, y + s * 0.32f, x - s * 0.26f, y, x - s * 0.1f, y - s * 0.3f, x + s * 0.14f, y - s * 0.32f, x + s * 0.22f, y - s * 0.02f}, 0x30D158, 1f); p.line(x, y + s * 0.32f, x + s * 0.06f, y - s * 0.16f, s * 0.04f, 0x0A6E2F, 1f); p.back(); break; }
            case 13: { float k = clamp(t * 0.8f, 0f, 1f); p.circ(x, y, s * 0.28f, k < 0.5f ? 0xFFD60A : 0xF5F3E7, 1f); p.circ(x + s * 0.5f - k * s * 0.36f, y - s * 0.12f * k, s * 0.24f, 0x1C1C1E, 1f); break; }
            case 14: { float k = clamp(t * 0.8f, 0f, 1f); sun(p, x, y, s * 0.16f + k * s * 0.06f, t); p.circ(x + s * 0.14f + k * s * 0.4f, y - s * 0.08f, s * 0.22f * (1f - k), 0x1C1C1E, 1f); break; }
            case 15: { float an = t * 2.5f; p.arc(x, y, s * 0.3f, an * 57.3f, 140f, s * 0.07f, 0x64D2FF, 1f); p.arc(x, y, s * 0.3f, an * 57.3f + 180f, 140f, s * 0.07f, 0x64D2FF, 1f); arrowHead(p, x + cos(an + 2.44f) * s * 0.3f, y + sin(an + 2.44f) * s * 0.3f, an + 2.44f + PI / 2f, s * 0.12f, 0x64D2FF, 1f); arrowHead(p, x + cos(an + 5.58f) * s * 0.3f, y + sin(an + 5.58f) * s * 0.3f, an + 5.58f + PI / 2f, s * 0.12f, 0x64D2FF, 1f); break; }
            case 16: { float k = 0.5f + 0.5f * sin(t * 3f); p.rrect(x + s * 0.12f, y - s * 0.2f, s * 0.24f, s * 0.4f, s * 0.05f, 0x8E8E93, 1f); float px = x - s * 0.38f + k * s * 0.18f; p.rrect(px, y - s * 0.12f, s * 0.26f, s * 0.24f, s * 0.05f, 0x64D2FF, 1f); p.rrect(px + s * 0.26f, y - s * 0.07f, s * 0.12f, s * 0.14f, s * 0.02f, 0xC7C7CC, 1f); p.line(x - s * 0.5f, y, px, y, s * 0.07f, 0x64D2FF, 1f); break; }
            case 17: { p.arc(x, y + s * 0.04f, s * 0.3f, 180f, 180f, s * 0.07f, 0xFFFFFF, 1f); p.rrect(x - s * 0.38f, y, s * 0.14f, s * 0.26f, s * 0.06f, 0xFFFFFF, 1f); p.rrect(x + s * 0.24f, y, s * 0.14f, s * 0.26f, s * 0.06f, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) { float hh = s * (0.06f + 0.1f * abs(sin(t * 6f + i * 1.3f))); p.line(x - s * 0.08f + i * s * 0.08f, y + s * 0.14f - hh, x - s * 0.08f + i * s * 0.08f, y + s * 0.14f + hh, s * 0.05f, 0x64D2FF, 1f); } break; }
            case 18: { p.rrect(x - s * 0.09f, y - s * 0.32f, s * 0.18f, s * 0.38f, s * 0.09f, 0xFF9F0A, 1f); p.arc(x, y - s * 0.04f, s * 0.17f, 0f, 180f, s * 0.05f, 0xFF9F0A, 1f); p.line(x, y + s * 0.13f, x, y + s * 0.26f, s * 0.05f, 0xFF9F0A, 1f); for (int i = 0; i < 2; i++) { float k = frac(t * 1.2f + i * 0.5f); p.arc(x, y - s * 0.12f, s * (0.26f + k * 0.16f), -40f, 80f, s * 0.04f, 0xFF9F0A, 1f - k); p.arc(x, y - s * 0.12f, s * (0.26f + k * 0.16f), 140f, 80f, s * 0.04f, 0xFF9F0A, 1f - k); } break; }
            case 19: { p.rrect(x - s * 0.36f, y - s * 0.2f, s * 0.72f, s * 0.46f, s * 0.08f, 0xC7C7CC, 1f); p.rrect(x - s * 0.14f, y - s * 0.28f, s * 0.28f, s * 0.1f, s * 0.03f, 0xC7C7CC, 1f); float ir = s * (0.1f + 0.04f * sin(t * 4f)); p.circ(x, y + s * 0.03f, s * 0.16f, 0x1C1C1E, 1f); p.circ(x, y + s * 0.03f, ir, 0x0A84FF, 1f); p.circ(x + s * 0.26f, y - s * 0.12f, s * 0.04f, 0x30D158, 0.5f + 0.5f * sin(t * 6f)); break; }
            case 20: { float k = frac(t * 0.6f), fl3 = k < 0.12f ? 1f - k / 0.12f : 0f; for (int i = 0; i < 4; i++) { float sx = i % 2 == 0 ? -1f : 1f, sy = i < 2 ? -1f : 1f, cx = x + sx * s * 0.34f, cy = y + sy * s * 0.3f; p.line(cx, cy, cx - sx * s * 0.16f, cy, s * 0.06f, 0xFFFFFF, 1f); p.line(cx, cy, cx, cy - sy * s * 0.14f, s * 0.06f, 0xFFFFFF, 1f); } p.rrect(x - s * 0.3f, y - s * 0.26f, s * 0.6f, s * 0.52f, s * 0.04f, 0xFFFFFF, fl3 * 0.9f); break; }
            case 21: { float k = clamp(frac(t * 0.35f) * 1.5f, 0f, 1f); p.rrectS(x - s * 0.36f, y - s * 0.16f, s * 0.72f, s * 0.32f, s * 0.08f, s * 0.05f, 0xFFFFFF, 0.8f); p.rrect(x - s * 0.31f, y - s * 0.11f, s * 0.62f * (0.5f + 0.5f * k), s * 0.22f, s * 0.05f, k > 0.8f ? 0xFF453A : 0xFF9F0A, 1f); break; }
            case 22: { float k = 0.55f + 0.35f * sin(t * 2f); p.rrect(x - s * 0.07f, y - s * 0.36f, s * 0.14f, s * 0.56f, s * 0.07f, 0xFFFFFF, 0.9f); p.circ(x, y + s * 0.24f, s * 0.14f, 0xFF453A, 1f); p.rrect(x - s * 0.035f, y - s * 0.3f + s * 0.5f * (1f - k), s * 0.07f, s * 0.5f * k, s * 0.035f, 0xFF453A, 1f); for (int i = 0; i < 2; i++) { float yy = y - s * 0.1f + sin(t * 4f + i) * s * 0.04f; p.arc(x + s * (0.22f + i * 0.08f), yy, s * 0.06f, 90f, 180f, s * 0.035f, 0xFF9F0A, 0.7f); } break; }
            case 23: { p.rrect(x - s * 0.07f, y - s * 0.36f, s * 0.14f, s * 0.56f, s * 0.07f, 0xFFFFFF, 0.9f); p.circ(x, y + s * 0.24f, s * 0.14f, 0x64D2FF, 1f); p.rrect(x - s * 0.035f, y + s * 0.05f, s * 0.07f, s * 0.15f, s * 0.035f, 0x64D2FF, 1f); p.rot(x + s * 0.28f, y - s * 0.14f, t * 40f); star4(p, x + s * 0.28f, y - s * 0.14f, s * 0.12f, 0xBFE6FF, 1f); p.back(); break; }
            case 24: { p.rrectS(x - s * 0.36f, y - s * 0.18f, s * 0.64f, s * 0.36f, s * 0.09f, s * 0.05f, 0xFFFFFF, 0.9f); p.rrect(x + s * 0.3f, y - s * 0.07f, s * 0.06f, s * 0.14f, s * 0.03f, 0xFFFFFF, 0.9f); p.rrect(x - s * 0.31f, y - s * 0.13f, s * 0.54f, s * 0.26f, s * 0.06f, 0x30D158, 1f); sparkle(p, x, y, s * 1.2f, t, 5, 0xFFFFFF); break; }
            case 25: { p.rrect(x - s * 0.36f, y + s * 0.2f, s * 0.72f, s * 0.1f, s * 0.05f, 0x8E8E93, 1f); phoneR(p, x, y - s * 0.12f, s * 0.6f, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 1.1f + i / 3f); p.arc(x, y + s * 0.2f, s * (0.1f + k * 0.3f), 200f, 140f, s * 0.035f, 0x30D158, 1f - k); } break; }
            case 26: { float a1 = frac(t * 2f) < 0.5f ? 1f : 0.35f; bolt(p, x - s * 0.13f, y, s * 0.55f, 0xFFD60A, a1); bolt(p, x + s * 0.13f, y, s * 0.55f, 0x30D158, 1.35f - a1); break; }
            case 27: { float k = clamp(t * 1.4f, 0f, 1f), px = x - s * 0.06f - k * s * 0.22f; p.rrect(x + s * 0.12f, y - s * 0.2f, s * 0.24f, s * 0.4f, s * 0.05f, 0x8E8E93, 1f); p.rrect(px - s * 0.2f, y - s * 0.12f, s * 0.26f, s * 0.24f, s * 0.05f, 0xC7C7CC, 1f); p.rrect(px + s * 0.06f, y - s * 0.07f, s * 0.1f, s * 0.14f, s * 0.02f, 0xC7C7CC, 1f); if (k > 0.2f && k < 0.7f) star4(p, x + s * 0.06f, y, s * 0.12f, 0xFFD60A, 1f); break; }
            case 28: { float dx = sin(t * 40f) * s * 0.03f; p.rrectS(x - s * 0.36f + dx, y - s * 0.18f, s * 0.64f, s * 0.36f, s * 0.09f, s * 0.05f, 0xFF453A, 1f); p.rrect(x + s * 0.3f + dx, y - s * 0.07f, s * 0.06f, s * 0.14f, s * 0.03f, 0xFF453A, 1f); p.rrect(x - s * 0.31f + dx, y - s * 0.13f, s * 0.08f, s * 0.26f, s * 0.03f, 0xFF453A, 0.4f + 0.6f * abs(sin(t * 6f))); break; }
            case 29: { float k = 0.85f + 0.15f * sin(t * 3f); p.poly(new float[]{x, y - s * 0.38f * k, x + s * 0.32f * k, y - s * 0.24f * k, x + s * 0.28f * k, y + s * 0.12f * k, x, y + s * 0.38f * k, x - s * 0.28f * k, y + s * 0.12f * k, x - s * 0.32f * k, y - s * 0.24f * k}, 0x30D158, 1f); p.rrect(x - s * 0.1f, y - s * 0.02f, s * 0.2f, s * 0.15f, s * 0.03f, 0xFFFFFF, 1f); p.arc(x, y - s * 0.03f, s * 0.07f, 180f, 180f, s * 0.04f, 0xFFFFFF, 1f); break; }
            case 30: { for (int i = 0; i < 3; i++) { float k = clamp(t * 2f - i * 0.35f, 0f, 1f); p.arc(x, y + s * 0.24f, s * (0.16f + i * 0.14f) * (0.6f + 0.4f * k), 225f, 90f, s * 0.07f, 0x30D158, k); } p.circ(x, y + s * 0.24f, s * 0.06f, 0x30D158, 1f); break; }
            case 31: { for (int i = 0; i < 4; i++) { float k = clamp(frac(t * 0.6f) * 5f - i, 0f, 1f); p.rrect(x - s * 0.3f + i * s * 0.12f, y + s * 0.2f - s * (0.1f + i * 0.1f), s * 0.08f, s * (0.1f + i * 0.1f), s * 0.02f, 0x30D158, 0.25f + 0.75f * k); } arrowHead(p, x + s * 0.3f, y - s * 0.18f + sin(t * 4f) * s * 0.03f, -PI / 2f, s * 0.08f, 0x64D2FF, 1f); arrowHead(p, x + s * 0.3f, y + s * 0.0f - sin(t * 4f) * s * 0.03f, PI / 2f, s * 0.08f, 0xFF9F0A, 1f); break; }
            case 32: { p.rrectS(x - s * 0.34f, y - s * 0.24f, s * 0.68f, s * 0.42f, s * 0.05f, s * 0.05f, 0xFFFFFF, 0.9f); for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.8f) * 4f - i, 0f, 1f); p.arc(x - s * 0.34f, y + s * 0.3f, s * (0.08f + i * 0.08f), 270f, 90f, s * 0.04f, 0x64D2FF, 0.3f + 0.7f * k); } break; }
            case 33: { p.circ(x, y, s * 0.34f, 0x0A84FF, 1f); for (int i = 0; i < 3; i++) { float ph = frac(t * 0.25f + i / 3f), k = cos(ph * 2f * PI); p.rrectS(x - s * 0.34f * abs(k), y - s * 0.34f, s * 0.68f * abs(k), s * 0.68f, s * 0.34f * abs(k), s * 0.03f, 0xFFFFFF, 0.5f); } p.line(x - s * 0.34f, y, x + s * 0.34f, y, s * 0.03f, 0xFFFFFF, 0.5f); break; }
            case 34: { clockF(p, x, y, s * 0.36f, t * 2f, t * 9f, 0xFFFFFF); break; }
            case 35: { float k = frac(t * 0.6f), dy = clamp(k * 2f, 0f, 1f); box(p, x, y + s * 0.12f, s * 0.8f, 0xFF9F0A, 1f); arrowHead(p, x, y - s * 0.4f + dy * s * 0.3f, PI / 2f, s * 0.12f, 0x30D158, 1f - clamp((k - 0.5f) * 3f, 0f, 1f)); break; }
            case 36: { float an = t * 3f; p.arc(x, y, s * 0.3f, an * 57.3f, 150f, s * 0.08f, 0x30D158, 1f); p.arc(x, y, s * 0.3f, an * 57.3f + 180f, 150f, s * 0.08f, 0x30D158, 1f); arrowHead(p, x + cos(an + 2.62f) * s * 0.3f, y + sin(an + 2.62f) * s * 0.3f, an + 2.62f + PI / 2f, s * 0.13f, 0x30D158, 1f); arrowHead(p, x + cos(an + 5.76f) * s * 0.3f, y + sin(an + 5.76f) * s * 0.3f, an + 5.76f + PI / 2f, s * 0.13f, 0x30D158, 1f); break; }
            case 37: { float lid = clamp(sin(t * 3f), 0f, 1f) * -30f; p.rrect(x - s * 0.24f, y - s * 0.16f, s * 0.48f, s * 0.48f, s * 0.06f, 0xFF453A, 1f); for (int i = 0; i < 3; i++) p.line(x - s * 0.12f + i * s * 0.12f, y - s * 0.06f, x - s * 0.12f + i * s * 0.12f, y + s * 0.22f, s * 0.04f, 0xFFFFFF, 0.6f); p.rot(x - s * 0.3f, y - s * 0.22f, lid); p.rrect(x - s * 0.3f, y - s * 0.26f, s * 0.6f, s * 0.08f, s * 0.04f, 0xFF453A, 1f); p.rrect(x - s * 0.08f, y - s * 0.34f, s * 0.16f, s * 0.08f, s * 0.03f, 0xFF453A, 1f); p.back(); break; }
            case 38: { gear(p, x, y - s * 0.06f, s * 0.24f, t * 1.5f, 0x8E8E93, 1f); float k = frac(t * 0.8f); arrowHead(p, x, y + s * 0.26f + k * s * 0.1f, PI / 2f, s * 0.12f, 0x30D158, 1f - k); break; }
            case 39: { cloud(p, x, y + s * 0.04f, s * 0.8f, 0x0A84FF, 1f); float an = t * 3f; p.arc(x, y + s * 0.06f, s * 0.12f, an * 57.3f, 250f, s * 0.05f, 0xFFFFFF, 1f); arrowHead(p, x + cos(an + 4.36f) * s * 0.12f, y + s * 0.06f + sin(an + 4.36f) * s * 0.12f, an + 4.36f + PI / 2f, s * 0.07f, 0xFFFFFF, 1f); break; }
            case 40: { bubble(p, x, y - s * 0.04f, s * 0.78f, s * 0.5f, 0x30D158, 1f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.18f + i * s * 0.18f, y - s * 0.04f - abs(sin(t * 6f - i * 0.6f)) * s * 0.07f, s * 0.055f, 0xFFFFFF, 1f); break; }
            case 41: { float k = clamp(frac(t * 0.5f) * 2f, 0f, 1f); p.rrect(x - s * 0.2f, y - s * 0.1f - k * s * 0.2f, s * 0.4f, s * 0.3f, s * 0.03f, 0xFFFFFF, 1f); p.rrect(x - s * 0.36f, y - s * 0.12f, s * 0.72f, s * 0.44f, s * 0.06f, 0x0A84FF, 1f); p.poly(new float[]{x - s * 0.36f, y - s * 0.1f, x, y + s * 0.12f, x + s * 0.36f, y - s * 0.1f}, 0x64D2FF, 1f); break; }
            case 42: { float sh = sin(t * 22f) * 4f * clamp(1f - frac(t * 0.7f) * 3f, 0f, 1f); p.rot(x, y, sh); p.arc(x - s * 0.04f, y + s * 0.02f, s * 0.24f, 200f, 140f, s * 0.13f, 0xFF453A, 1f); p.circ(x - s * 0.04f + cos(3.49f) * s * 0.24f, y + s * 0.02f + sin(3.49f) * s * 0.24f, s * 0.1f, 0xFF453A, 1f); p.circ(x - s * 0.04f + cos(5.93f) * s * 0.24f, y + s * 0.02f + sin(5.93f) * s * 0.24f, s * 0.1f, 0xFF453A, 1f); p.back(); float k = frac(t * 0.8f); p.line(x + s * 0.08f, y - s * 0.4f, x + s * 0.08f + s * 0.22f * k, y - s * 0.4f + s * 0.22f * k, s * 0.055f, 0xFF453A, 1f); arrowHead(p, x + s * 0.12f + s * 0.22f * k, y - s * 0.36f + s * 0.22f * k, PI / 4f, s * 0.08f, 0xFF453A, 1f); break; }
            case 43: { for (int k2 = -1; k2 <= 1; k2 += 2) { p.ring(x + k2 * s * 0.2f, y, s * 0.13f, s * 0.06f, 0xBF5AF2, 1f); float an = t * 4f; p.line(x + k2 * s * 0.2f, y, x + k2 * s * 0.2f + cos(an) * s * 0.1f, y + sin(an) * s * 0.1f, s * 0.04f, 0xBF5AF2, 1f); } p.line(x - s * 0.2f, y + s * 0.13f, x + s * 0.2f, y + s * 0.13f, s * 0.06f, 0xBF5AF2, 1f); break; }
            case 44: { p.rrect(x - s * 0.36f, y - s * 0.18f, s * 0.48f, s * 0.36f, s * 0.08f, 0x30D158, 1f); p.poly(new float[]{x + s * 0.14f, y - s * 0.04f, x + s * 0.36f, y - s * 0.18f, x + s * 0.36f, y + s * 0.18f, x + s * 0.14f, y + s * 0.04f}, 0x30D158, 1f); p.circ(x - s * 0.24f, y - s * 0.08f, s * 0.04f, 0xFF453A, 0.5f + 0.5f * sin(t * 6f)); break; }
            case 45: { for (int i = 0; i < 3; i++) { float b = abs(sin(t * 4f + i * 1.2f)) * s * 0.05f; person(p, x - s * 0.26f + i * s * 0.26f, y + s * 0.06f - b, s * 0.5f, i == 1 ? 0x30D158 : 0x64D2FF, 1f); } break; }
            case 46: { for (int i = 0; i < 4; i++) { float lit = frac(t * 0.6f) * 4f; boolean on = fl(lit) == i; p.rrect(x - s * 0.36f + (i % 2) * s * 0.38f, y - s * 0.3f + fl(i / 2f) * s * 0.32f, s * 0.34f, s * 0.28f, s * 0.05f, on ? 0x30D158 : 0x3A3A3C, 1f); person(p, x - s * 0.19f + (i % 2) * s * 0.38f, y - s * 0.14f + fl(i / 2f) * s * 0.32f, s * 0.24f, 0xFFFFFF, 0.9f); } break; }
            case 47: { float k = frac(t * 0.8f), sc = k < 0.25f ? 0.6f + k * 2f : 1.1f - (k - 0.25f) * 0.13f; heart(p, x, y, s * 0.6f * sc, 0xFF375F, 1f); for (int i = 0; i < 4; i++) { float an = i * PI / 2f + 0.6f; heart(p, x + cos(an) * s * (0.25f + k * 0.2f), y + sin(an) * s * (0.25f + k * 0.2f), s * 0.12f, 0xFF375F, 1f - k); } break; }
            case 48: { person(p, x - s * 0.08f, y, s * 0.75f, 0x0A84FF, 1f); float k = clamp(frac(t * 0.7f) * 3f, 0f, 1f); p.line(x + s * 0.3f - s * 0.1f * k, y - s * 0.12f, x + s * 0.3f + s * 0.1f * k, y - s * 0.12f, s * 0.06f, 0x30D158, 1f); p.line(x + s * 0.3f, y - s * 0.22f * k - s * 0.12f * (1f - k), x + s * 0.3f, y - s * 0.02f * k - s * 0.12f * (1f - k), s * 0.06f, 0x30D158, 1f); break; }
            case 49: { bubble(p, x, y - s * 0.04f, s * 0.8f, s * 0.54f, 0x0A84FF, 1f); float k = frac(t * 0.6f); p.line(x - s * 0.24f, y - s * 0.12f, x - s * 0.24f + s * 0.48f * clamp(k * 2f, 0f, 1f), y - s * 0.12f, s * 0.05f, 0xFFFFFF, 1f); p.line(x - s * 0.24f, y + s * 0.02f, x - s * 0.24f + s * 0.32f * clamp(k * 2f - 1f, 0f, 1f), y + s * 0.02f, s * 0.05f, 0xFFFFFF, 1f); break; }
            case 50: { float an = t * 2f; p.ring(x, y, s * 0.11f, s * 0.07f, 0x0A84FF, 1f); p.arc(x, y, s * 0.3f, an * 57.3f, 300f, s * 0.07f, 0x0A84FF, 1f); break; }
            case 51: { p.circ(x, y, s * 0.1f, 0xFF453A, 1f); for (int i = 0; i < 2; i++) { float k = frac(t * 1f + i * 0.5f); p.arc(x, y, s * (0.16f + k * 0.22f), -45f, 90f, s * 0.05f, 0xFF453A, 1f - k); p.arc(x, y, s * (0.16f + k * 0.22f), 135f, 90f, s * 0.05f, 0xFF453A, 1f - k); } break; }
            case 52: { float an = t * 2f; for (int i = 0; i < 8; i++) p.arc(x, y, s * 0.36f, an * 57.3f + i * 45f, 34f, s * 0.07f, i % 2 == 0 ? 0xFF375F : 0xFF9F0A, 1f); p.circ(x, y, s * 0.26f, 0xBF5AF2, 1f); person(p, x, y + s * 0.02f, s * 0.38f, 0xFFFFFF, 0.9f); break; }
            case 53: { box(p, x, y + s * 0.12f, s * 0.7f, 0x0A84FF, 1f); float k = frac(t * 0.8f); p.line(x, y + s * 0.05f, x, y - s * 0.2f - k * s * 0.12f, s * 0.07f, 0xFFFFFF, 1f - k * 0.5f); arrowHead(p, x, y - s * 0.24f - k * s * 0.12f, -PI / 2f, s * 0.12f, 0xFFFFFF, 1f - k * 0.5f); break; }
            case 54: { p.circ(x, y, s * 0.36f, 0xFFD60A, 1f); float wink = frac(t * 0.6f) < 0.15f ? 0.2f : 1f; p.rrect(x - s * 0.16f, y - s * 0.12f, s * 0.07f, s * 0.12f * wink, s * 0.035f, 0x1C1C1E, 1f); p.rrect(x + s * 0.09f, y - s * 0.12f, s * 0.07f, s * 0.12f, s * 0.035f, 0x1C1C1E, 1f); p.arc(x, y + s * 0.02f, s * 0.18f, 20f, 140f, s * 0.05f, 0x1C1C1E, 1f); break; }
            case 55: { p.rrect(x - s * 0.38f, y - s * 0.16f, s * 0.76f, s * 0.32f, s * 0.16f, 0x3A3A3C, 1f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.18f + i * s * 0.18f, y, s * 0.06f, 0xFFFFFF, 0.35f + 0.65f * abs(sin(t * 4f - i * 0.7f))); break; }
            case 56: { phoneR(p, x, y, s, 0xFFFFFF, 0.9f); float k = frac(t * 0.6f); bubble(p, x, y - s * 0.06f + (1f - clamp(k * 3f, 0f, 1f)) * s * 0.1f, s * 0.2f, s * 0.12f, 0x30D158, clamp(k * 3f, 0f, 1f)); break; }
            case 57: { bell(p, x, y, s * 0.9f, 0xFFFFFF, 1f); float k = frac(t * 0.8f), sc = k < 0.2f ? k * 6f : 1.2f - min(0.2f, (k - 0.2f)); p.circ(x + s * 0.24f, y - s * 0.24f, s * 0.11f * sc, 0xFF453A, 1f); break; }
            case 58: { p.rrect(x - s * 0.38f, y - s * 0.26f, s * 0.76f, s * 0.52f, s * 0.08f, 0x8E8E93, 0.35f); person(p, x - s * 0.17f, y - s * 0.02f, s * 0.42f, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) p.line(x + s * 0.06f, y - s * 0.1f + i * s * 0.1f, x + s * (0.06f + 0.22f * (0.5f + 0.5f * sin(t * 2f + i))), y - s * 0.1f + i * s * 0.1f, s * 0.04f, 0xFFFFFF, 0.8f); break; }
            case 59: { for (int i = 0; i < 2; i++) { float an = t * 2f + i * PI; heart(p, x + cos(an) * s * 0.17f, y + sin(an) * s * 0.08f, s * (0.3f + 0.05f * sin(an)), i == 0 ? 0xFF375F : 0xFF9EC7, 1f); } break; }
            case 60: { road(p, x, y, s, t, 1.6f); mini(p, x, y + s * 0.02f, s, t, 0xFF453A, 4); break; }
            case 61: { road(p, x, y, s, t, 1.8f); mini(p, x, y + s * 0.04f, s, t, 0xFFD60A, 0); break; }
            case 62: { float b = abs(sin(t * 3f)) * s * 0.08f; box(p, x, y - b + s * 0.04f, s * 0.9f, 0xC69C6D, 1f); break; }
            case 63: { road(p, x, y, s, t, 1.4f); mini(p, x, y, s, t, 0x0A84FF, 2); break; }
            case 64: { box(p, x - s * 0.06f, y + s * 0.06f, s * 0.8f, 0xC69C6D, 1f); tick(p, x + s * 0.24f, y - s * 0.2f, s * 0.42f, frac(t * 0.6f) * 1.8f, 0x30D158); break; }
            case 65: { float dx = sin(t * 2f) * s * 0.06f; p.polyline(new float[]{x - s * 0.42f + dx, y - s * 0.26f, x - s * 0.3f + dx, y - s * 0.26f, x - s * 0.2f + dx, y + s * 0.1f, x + s * 0.28f + dx, y + s * 0.1f, x + s * 0.36f + dx, y - s * 0.14f, x - s * 0.26f + dx, y - s * 0.14f}, s * 0.06f, 0x30D158, 1f); p.circ(x - s * 0.14f + dx, y + s * 0.24f, s * 0.06f, 0x30D158, 1f); p.circ(x + s * 0.22f + dx, y + s * 0.24f, s * 0.06f, 0x30D158, 1f); break; }
            case 66: { p.rot(x, y - s * 0.3f, sin(t * 3f) * 10f); p.rrect(x - s * 0.28f, y - s * 0.12f, s * 0.56f, s * 0.46f, s * 0.07f, 0xBF5AF2, 1f); p.arc(x, y - s * 0.12f, s * 0.14f, 180f, 180f, s * 0.05f, 0xBF5AF2, 1f); p.back(); break; }
            case 67: { p.rot(x, y, -20f + sin(t * 2f) * 5f); p.poly(new float[]{x - s * 0.36f, y - s * 0.16f, x + s * 0.2f, y - s * 0.16f, x + s * 0.38f, y, x + s * 0.2f, y + s * 0.16f, x - s * 0.36f, y + s * 0.16f}, 0xFF9F0A, 1f); p.circ(x + s * 0.18f, y, s * 0.05f, 0x1C1C1E, 1f); p.back(); sparkle(p, x, y, s, t, 3, 0xFFD60A); break; }
            case 68: { p.rot(x, y, t * 60f); p.circ(x, y, s * 0.36f, 0xFF375F, 1f); p.back(); p.circ(x - s * 0.1f, y - s * 0.1f, s * 0.06f, 0xFFFFFF, 1f); p.circ(x + s * 0.1f, y + s * 0.1f, s * 0.06f, 0xFFFFFF, 1f); p.line(x + s * 0.14f, y - s * 0.16f, x - s * 0.14f, y + s * 0.16f, s * 0.05f, 0xFFFFFF, 1f); break; }
            case 69: { float k = frac(t * 0.7f), cy = y - s * 0.4f + clamp(k * 1.6f, 0f, 1f) * s * 0.42f; p.rrect(x - s * 0.34f, y + s * 0.04f, s * 0.68f, s * 0.3f, s * 0.08f, 0x8E5A2B, 1f); coin(p, x, cy, s * 0.15f, t * 6f, 0xFFD60A, k < 0.62f ? 1f : 0f); p.rrect(x - s * 0.34f, y + s * 0.04f, s * 0.68f, s * 0.08f, s * 0.04f, 0xA8743F, 1f); break; }
            case 70: { float k = frac(t * 0.7f); p.rrect(x - s * 0.34f, y + s * 0.04f, s * 0.68f, s * 0.3f, s * 0.08f, 0x8E5A2B, 1f); coin(p, x + k * s * 0.3f, y + s * 0.02f - k * s * 0.42f, s * 0.15f, t * 6f, 0xFFD60A, 1f - k); break; }
            case 71: { p.poly(new float[]{x - s * 0.38f, y - s * 0.16f, x, y - s * 0.38f, x + s * 0.38f, y - s * 0.16f}, 0x8E8E93, 1f); for (int i = 0; i < 4; i++) p.rrect(x - s * 0.3f + i * s * 0.18f, y - s * 0.12f, s * 0.08f, s * 0.36f, s * 0.02f, 0xC7C7CC, 1f); p.rrect(x - s * 0.4f, y + s * 0.26f, s * 0.8f, s * 0.08f, s * 0.02f, 0x8E8E93, 1f); coin(p, x, y - s * 0.25f, s * 0.07f, t * 4f, 0xFFD60A, 1f); break; }
            case 72: { float k = frac(t * 0.6f), cx = x - s * 0.5f + k * s; p.rrect(x - s * 0.36f, y - s * 0.02f, s * 0.72f, s * 0.3f, s * 0.05f, 0x3A3A3C, 1f); p.rrect(cx - s * 0.24f, y - s * 0.32f + k * s * 0.08f, s * 0.48f, s * 0.3f, s * 0.05f, 0x0A84FF, 1f); p.rrect(cx - s * 0.18f, y - s * 0.24f + k * s * 0.08f, s * 0.1f, s * 0.07f, s * 0.02f, 0xFFD60A, 1f); break; }
            case 73: case 74: { boolean up = id == 73; int c = up ? 0x30D158 : 0xFF453A; float k = clamp(frac(t * 0.5f) * 1.5f, 0f, 1f); float[] pts = new float[12]; for (int i = 0; i < 6; i++) { float vv = up ? i / 5f : 1f - i / 5f; vv += (i % 2 == 0 ? 0.08f : -0.08f); pts[i * 2] = x - s * 0.38f + s * 0.76f * i / 5f * k; pts[i * 2 + 1] = y + s * 0.3f - vv * s * 0.56f * k - (up ? 0f : s * 0.56f * (1f - k)); } p.polyline(pts, s * 0.07f, c, 1f); arrowHead(p, pts[10], pts[11], up ? -0.7f : 0.7f, s * 0.12f, c, 1f); break; }
            case 75: { p.rot(x, y, 0f); coin(p, x, y, s * 0.34f, t * 2.5f, 0xFF9F0A, 1f); p.back(); if (abs(cos(t * 2.5f)) > 0.5f) { p.line(x - s * 0.04f, y - s * 0.18f, x - s * 0.04f, y + s * 0.18f, s * 0.05f, 0xFFFFFF, 1f); p.arc(x, y - s * 0.07f, s * 0.11f, -90f, 180f, s * 0.05f, 0xFFFFFF, 1f); p.arc(x, y + s * 0.07f, s * 0.12f, -90f, 180f, s * 0.05f, 0xFFFFFF, 1f); } break; }
            case 76: { p.rrect(x - s * 0.26f, y - s * 0.34f, s * 0.46f, s * 0.64f, s * 0.04f, 0xFFFFFF, 0.95f); for (int i = 0; i < 3; i++) p.line(x - s * 0.16f, y - s * 0.2f + i * s * 0.12f, x + s * 0.1f, y - s * 0.2f + i * s * 0.12f, s * 0.04f, 0x8E8E93, 1f); p.circ(x + s * 0.2f, y + s * 0.2f, s * 0.17f, 0xFF9F0A, 1f); clockF(p, x + s * 0.2f, y + s * 0.2f, s * 0.12f, t, t * 6f, 0xFFFFFF); break; }
            case 77: { float an = -t * 3f; p.arc(x, y, s * 0.32f, an * 57.3f, 290f, s * 0.07f, 0x30D158, 1f); arrowHead(p, x + cos(an) * s * 0.32f, y + sin(an) * s * 0.32f, an - PI / 2f, s * 0.12f, 0x30D158, 1f); coin(p, x, y, s * 0.14f, t * 5f, 0xFFD60A, 1f); break; }
            case 78: { float k = 0.5f + 0.5f * sin(t * 2f); p.rrect(x - s * 0.24f, y - s * 0.3f - k * s * 0.08f, s * 0.44f, s * 0.28f, s * 0.04f, 0x0A84FF, 1f); p.rrect(x - s * 0.38f, y - s * 0.16f, s * 0.76f, s * 0.5f, s * 0.1f, 0x8E5A2B, 1f); p.rrect(x + s * 0.14f, y - s * 0.02f, s * 0.24f, s * 0.18f, s * 0.06f, 0xA8743F, 1f); p.circ(x + s * 0.24f, y + s * 0.07f, s * 0.035f, 0xFFD60A, 1f); break; }
            case 79: { float k = frac(t * 0.6f), lid = k < 0.3f ? 0f : min(1f, (k - 0.3f) * 4f); p.rrect(x - s * 0.3f, y - s * 0.04f, s * 0.6f, s * 0.38f, s * 0.04f, 0xFF375F, 1f); p.rrect(x - s * 0.05f, y - s * 0.04f, s * 0.1f, s * 0.38f, s * 0.01f, 0xFFD60A, 1f); p.rot(x + s * 0.34f, y - s * 0.06f, lid * 25f); p.rrect(x - s * 0.34f, y - s * 0.16f - lid * s * 0.08f, s * 0.68f, s * 0.13f, s * 0.04f, 0xFF375F, 1f); p.back(); if (lid > 0.3f) sparkle(p, x, y - s * 0.2f, s, t, 4, 0xFFD60A); break; }
            case 80: { float k = frac(t * 0.5f); p.line(x - s * 0.45f, y + s * 0.34f, x + s * 0.45f, y + s * 0.34f, s * 0.04f, 0xFFFFFF, 0.5f); plane(p, x - s * 0.3f + k * s * 0.7f, y + s * 0.22f - k * k * s * 0.6f, s * 0.5f, -10f - k * 20f, 0x64D2FF, sin(k * PI) * 1.5f); break; }
            case 81: { float k = sin(t * 2f) * s * 0.03f; p.rrect(x - s * 0.4f + k, y - s * 0.2f, s * 0.8f, s * 0.4f, s * 0.07f, 0x0A84FF, 1f); for (int i = 0; i < 5; i++) p.circ(x + s * 0.16f + k, y - s * 0.16f + i * s * 0.08f, s * 0.018f, 0x1C1C1E, 1f); plane(p, x - s * 0.14f + k, y - s * 0.02f, s * 0.3f, -20f, 0xFFFFFF, 1f); p.line(x - s * 0.32f + k, y + s * 0.12f, x + s * 0.04f + k, y + s * 0.12f, s * 0.035f, 0xFFFFFF, 0.6f); break; }
            case 82: { road(p, x, y, s, t, 2f); mini(p, x, y, s, t, 0xFF9F0A, 3); break; }
            case 83: { road(p, x, y, s, t, 1.3f); mini(p, x, y, s, t, 0xFF453A, 1); break; }
            case 84: { road(p, x, y, s, t, 1.5f); wheel(p, x - s * 0.22f, y + s * 0.14f, s * 0.16f, t, 0xFFFFFF); wheel(p, x + s * 0.22f, y + s * 0.14f, s * 0.16f, t, 0xFFFFFF); p.polyline(new float[]{x - s * 0.22f, y + s * 0.14f, x - s * 0.06f, y - s * 0.1f, x + s * 0.14f, y - s * 0.1f, x + s * 0.22f, y + s * 0.14f}, s * 0.05f, 0x30D158, 1f); p.line(x - s * 0.06f, y - s * 0.1f, x, y + s * 0.14f, s * 0.05f, 0x30D158, 1f); break; }
            case 85: { walker(p, x, y, s, t, 5f, 0x30D158); break; }
            case 86: { walker(p, x, y, s, t, 10f, 0xFF9F0A); for (int i = 0; i < 3; i++) { float k = frac(t * 2f + i / 3f); p.line(x - s * 0.2f - k * s * 0.2f, y - s * 0.1f + i * s * 0.1f, x - s * 0.3f - k * s * 0.2f, y - s * 0.1f + i * s * 0.1f, s * 0.03f, 0xFFFFFF, 1f - k); } break; }
            case 87: { turn(p, x, y, s, t, -1); break; }
            case 88: { turn(p, x, y, s, t, 1); break; }
            case 89: { turn(p, x, y, s, t, 0); break; }
            case 90: { turn(p, x, y, s, t, 2); break; }
            case 91: { p.ring(x, y - s * 0.04f, s * 0.18f, s * 0.08f, 0xFFFFFF, 1f); p.line(x, y + s * 0.14f, x, y + s * 0.38f, s * 0.08f, 0xFFFFFF, 1f); float an = t * 2.5f; arrowHead(p, x + cos(an) * s * 0.18f, y - s * 0.04f + sin(an) * s * 0.18f, an + PI / 2f, s * 0.12f, 0x0A84FF, 1f); break; }
            case 92: { float k = 0.9f + 0.1f * sin(t * 3f); p.rrect(x - s * 0.34f * k, y - s * 0.34f * k, s * 0.68f * k, s * 0.68f * k, s * 0.14f, 0x0A84FF, 1f); p.line(x - s * 0.1f, y + s * 0.2f, x - s * 0.1f, y - s * 0.2f, s * 0.08f, 0xFFFFFF, 1f); p.arc(x - s * 0.02f, y - s * 0.09f, s * 0.11f, -90f, 180f, s * 0.08f, 0xFFFFFF, 1f); break; }
            case 93: { p.rrect(x - s * 0.3f, y - s * 0.3f, s * 0.36f, s * 0.62f, s * 0.05f, 0xFF453A, 1f); p.rrect(x - s * 0.24f, y - s * 0.24f, s * 0.24f, s * 0.14f, s * 0.03f, 0xFFFFFF, 0.8f); p.polyline(new float[]{x + s * 0.06f, y - s * 0.1f, x + s * 0.2f, y - s * 0.1f, x + s * 0.2f, y + s * 0.14f, x + s * 0.3f, y + s * 0.14f, x + s * 0.3f, y - s * 0.2f}, s * 0.04f, 0xFF453A, 1f); float k = frac(t * 0.9f); p.circ(x + s * 0.3f, y - s * 0.12f + k * s * 0.3f, s * 0.04f * (1f - k), 0xFFD60A, 1f); break; }
            case 94: { p.rrect(x - s * 0.26f, y - s * 0.32f, s * 0.36f, s * 0.64f, s * 0.06f, 0x30D158, 1f); bolt(p, x - s * 0.08f, y - s * 0.04f, s * 0.36f, 0xFFFFFF, 0.6f + 0.4f * sin(t * 5f)); p.polyline(new float[]{x + s * 0.1f, y - s * 0.1f, x + s * 0.28f, y - s * 0.1f, x + s * 0.28f, y + s * 0.2f}, s * 0.05f, 0x30D158, 1f); break; }
            case 95: { p.rrect(x - s * 0.38f, y, s * 0.76f, s * 0.18f, s * 0.04f, 0x64D2FF, 1f); p.rrect(x - s * 0.38f, y - s * 0.12f, s * 0.22f, s * 0.14f, s * 0.05f, 0xFFFFFF, 1f); p.line(x - s * 0.38f, y + s * 0.18f, x - s * 0.38f, y + s * 0.3f, s * 0.05f, 0x64D2FF, 1f); p.line(x + s * 0.38f, y + s * 0.18f, x + s * 0.38f, y + s * 0.3f, s * 0.05f, 0x64D2FF, 1f); for (int i = 0; i < 2; i++) { float k = frac(t * 0.5f + i * 0.5f); zz(p, x + s * 0.18f + k * s * 0.1f, y - s * 0.16f - k * s * 0.24f, s * 0.04f, 0xFFFFFF, sin(k * PI)); } break; }
            case 96: { p.ring(x, y, s * 0.36f, s * 0.05f, 0xFFFFFF, 0.8f); float an = sin(t * 2.2f) * 0.5f + sin(t * 5.3f) * 0.15f - PI / 4f; p.poly(new float[]{x + cos(an) * s * 0.3f, y + sin(an) * s * 0.3f, x + cos(an + PI / 2f) * s * 0.07f, y + sin(an + PI / 2f) * s * 0.07f, x - cos(an) * s * 0.3f, y - sin(an) * s * 0.3f, x - cos(an + PI / 2f) * s * 0.07f, y - sin(an + PI / 2f) * s * 0.07f}, 0xFF453A, 1f); p.circ(x, y, s * 0.04f, 0xFFFFFF, 1f); break; }
            case 97: { p.poly(new float[]{x - s * 0.4f, y - s * 0.22f, x - s * 0.13f, y - s * 0.3f, x + s * 0.13f, y - s * 0.22f, x + s * 0.4f, y - s * 0.3f, x + s * 0.4f, y + s * 0.28f, x + s * 0.13f, y + s * 0.36f, x - s * 0.13f, y + s * 0.28f, x - s * 0.4f, y + s * 0.36f}, 0x30D158, 0.85f); pin(p, x, y - s * 0.05f, s * 0.55f, t); break; }
            case 98: { float k = frac(t * 1.1f), bt = k < 0.15f ? 1f + sin(k / 0.15f * PI) * 0.18f : 1f; heart(p, x, y - s * 0.08f, s * 0.5f * bt, 0xFF375F, 1f); float[] pts = new float[20]; for (int i = 0; i < 10; i++) { float uu = i / 9f, ph = frac(uu - t * 0.8f); pts[i * 2] = x - s * 0.42f + uu * s * 0.84f; pts[i * 2 + 1] = y + s * 0.3f + (ph < 0.1f ? -s * 0.12f * sin(ph / 0.1f * PI) : 0f); } p.polyline(pts, s * 0.04f, 0xFFFFFF, 0.9f); break; }
            case 99: { float lift = abs(sin(t * 2.5f)) * s * 0.2f; p.line(x - s * 0.36f, y - lift, x + s * 0.36f, y - lift, s * 0.06f, 0xC7C7CC, 1f); p.rrect(x - s * 0.42f, y - lift - s * 0.14f, s * 0.1f, s * 0.28f, s * 0.03f, 0xFF9F0A, 1f); p.rrect(x + s * 0.32f, y - lift - s * 0.14f, s * 0.1f, s * 0.28f, s * 0.03f, 0xFF9F0A, 1f); person(p, x, y + s * 0.12f, s * 0.36f, 0xFFFFFF, 0.8f); break; }
            case 100: { for (int i = 0; i < 4; i++) { float k = clamp(frac(t * 0.6f) * 5f - i, 0f, 1f), sx = i % 2 == 0 ? -1f : 1f; p.rrect(x + sx * s * 0.1f - s * 0.06f, y + s * 0.3f - i * s * 0.2f, s * 0.12f, s * 0.16f, s * 0.06f, 0x30D158, k); } break; }
            case 101: { p.rot(x, y, sin(t * 1.5f) * 10f); p.crescent(x, y, s * 0.3f, x + s * 0.14f, y - s * 0.1f, s * 0.26f, 0xF5F3E7, 1f); p.back(); for (int i = 0; i < 3; i++) star4(p, x + s * (0.2f + i * 0.08f), y - s * (0.3f - i * 0.16f), s * 0.06f, 0xFFFFFF, 0.4f + 0.6f * abs(sin(t * 2f + i))); break; }
            case 102: { float k = 0.5f + 0.5f * sin(t * 1.2f); for (int i = 0; i < 6; i++) { float an = i * PI / 3f; p.circ(x + cos(an) * s * 0.14f * k, y + sin(an) * s * 0.14f * k, s * (0.14f + 0.08f * k), 0x64D2FF, 0.35f); } break; }
            case 103: { p.clipC(x, y, s * 2f); p.poly(new float[]{x - s * 0.24f, y - s * 0.34f, x + s * 0.24f, y - s * 0.34f, x + s * 0.18f, y + s * 0.34f, x - s * 0.18f, y + s * 0.34f}, 0xFFFFFF, 0.25f); float lv2 = y + s * 0.3f - clamp(frac(t * 0.3f) * 1.3f, 0f, 1f) * s * 0.56f; float[] pts = new float[20]; for (int i = 0; i < 8; i++) { float px = x - s * 0.22f + s * 0.44f * i / 7f; pts[i * 2] = px; pts[i * 2 + 1] = lv2 + sin(px / s * 18f + t * 5f) * s * 0.02f; } pts[16] = x + s * 0.18f; pts[17] = y + s * 0.34f; pts[18] = x - s * 0.18f; pts[19] = y + s * 0.34f; p.poly(pts, 0x64D2FF, 0.9f); p.back(); break; }
            case 104: { p.rot(x, y, t * 90f); p.rrect(x - s * 0.36f, y - s * 0.13f, s * 0.36f, s * 0.26f, s * 0.13f, 0xFF453A, 1f); p.rrect(x, y - s * 0.13f, s * 0.36f, s * 0.26f, s * 0.13f, 0xFFFFFF, 1f); p.back(); break; }
            case 105: { p.arc(x, y - s * 0.02f, s * 0.34f, 0f, 180f, s * 0.08f, 0xFF9F0A, 1f); p.rrect(x - s * 0.34f, y - s * 0.06f, s * 0.68f, s * 0.08f, s * 0.04f, 0xFF9F0A, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 0.7f + i / 3f), sx = x - s * 0.14f + i * s * 0.14f + sin(k * 6f + i) * s * 0.03f; p.line(sx, y - s * 0.14f - k * s * 0.2f, sx, y - s * 0.22f - k * s * 0.2f, s * 0.04f, 0xFFFFFF, sin(k * PI) * 0.8f); } break; }
            case 106: { p.rrect(x - s * 0.26f, y - s * 0.08f, s * 0.4f, s * 0.36f, s * 0.08f, 0xA8743F, 1f); p.ring(x + s * 0.18f, y + s * 0.08f, s * 0.08f, s * 0.04f, 0xA8743F, 1f); for (int i = 0; i < 2; i++) { float k = frac(t * 0.6f + i * 0.5f), sx = x - s * 0.1f + i * s * 0.1f + sin(k * 7f) * s * 0.04f; p.line(sx, y - s * 0.12f - k * s * 0.22f, sx, y - s * 0.2f - k * s * 0.22f, s * 0.04f, 0xFFFFFF, sin(k * PI) * 0.8f); } break; }
            case 107: { float f = 1f + 0.1f * sin(t * 12f) + 0.06f * sin(t * 23f); p.poly(new float[]{x, y - s * 0.38f * f, x + s * 0.24f, y, x + s * 0.18f, y + s * 0.3f, x - s * 0.18f, y + s * 0.3f, x - s * 0.24f, y}, 0xFF9F0A, 1f); p.poly(new float[]{x, y - s * 0.1f * f, x + s * 0.12f, y + s * 0.12f, x, y + s * 0.3f, x - s * 0.12f, y + s * 0.12f}, 0xFFD60A, 1f); break; }
            case 108: { p.rrect(x - s * 0.34f, y, s * 0.68f, s * 0.3f, s * 0.05f, 0xFF9EC7, 1f); p.rrect(x - s * 0.34f, y - s * 0.02f, s * 0.68f, s * 0.08f, s * 0.04f, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) { float cx = x - s * 0.18f + i * s * 0.18f; p.line(cx, y - s * 0.02f, cx, y - s * 0.16f, s * 0.04f, 0x64D2FF, 1f); float fl4 = 1f + 0.25f * sin(t * 14f + i * 2f); p.poly(new float[]{cx, y - s * 0.3f * fl4 + s * 0.06f, cx + s * 0.04f, y - s * 0.18f, cx - s * 0.04f, y - s * 0.18f}, 0xFFD60A, 1f); } break; }
            case 109: { for (int i = 0; i < 14; i++) { float k = frac(t * 0.5f + hash(i * 3f)), px = x - s * 0.45f + hash(i * 5f) * s * 0.9f + sin(t * 3f + i) * s * 0.04f; p.rot(px, y - s * 0.45f + k * s * 0.9f, t * 200f + i * 40f); p.rrect(px - s * 0.035f, y - s * 0.45f + k * s * 0.9f - s * 0.015f, s * 0.07f, s * 0.03f, s * 0.01f, i % 4 == 0 ? 0xFF375F : i % 4 == 1 ? 0xFFD60A : i % 4 == 2 ? 0x30D158 : 0x0A84FF, sin(k * PI)); p.back(); } break; }
            case 110: { for (int b = 0; b < 2; b++) { float k = frac(t * 0.55f + b * 0.5f), cx = x + (b == 0 ? -s * 0.16f : s * 0.18f), cy = y - s * (b == 0 ? 0.1f : 0.02f); if (k < 0.3f) { p.line(cx, y + s * 0.45f - k / 0.3f * (y + s * 0.45f - cy), cx, y + s * 0.5f - k / 0.3f * (y + s * 0.45f - cy), s * 0.03f, 0xFFD60A, 1f); } else { float e = (k - 0.3f) / 0.7f; for (int i = 0; i < 10; i++) { float an = i * PI / 5f; p.circ(cx + cos(an) * s * 0.28f * e, cy + sin(an) * s * 0.28f * e + e * e * s * 0.08f, s * 0.03f, b == 0 ? 0xFF375F : 0x64D2FF, 1f - e); } } } break; }
            case 111: { for (int i = 0; i < 3; i++) { float k = frac(t * 0.45f + i / 3f), nx = x - s * 0.2f + i * s * 0.2f + sin(k * 6f + i) * s * 0.06f, ny = y + s * 0.3f - k * s * 0.6f; p.circ(nx, ny + s * 0.08f, s * 0.07f, 0xFF375F, sin(k * PI)); p.line(nx + s * 0.06f, ny + s * 0.08f, nx + s * 0.06f, ny - s * 0.12f, s * 0.035f, 0xFF375F, sin(k * PI)); p.line(nx + s * 0.06f, ny - s * 0.12f, nx + s * 0.14f, ny - s * 0.06f, s * 0.035f, 0xFF375F, sin(k * PI)); } break; }
            case 112: { p.rrect(x - s * 0.24f, y - s * 0.36f, s * 0.2f, s * 0.38f, s * 0.1f, 0xBF5AF2, 1f); p.arc(x - s * 0.14f, y - s * 0.08f, s * 0.17f, 0f, 180f, s * 0.04f, 0xBF5AF2, 1f); p.line(x - s * 0.14f, y + s * 0.09f, x - s * 0.14f, y + s * 0.2f, s * 0.04f, 0xBF5AF2, 1f); for (int i = 0; i < 4; i++) { float hh = s * (0.05f + 0.12f * abs(sin(t * 5f + i * 1.1f))); p.line(x + s * 0.12f + i * s * 0.08f, y - hh, x + s * 0.12f + i * s * 0.08f, y + hh, s * 0.05f, 0xBF5AF2, 1f); } break; }
            case 113: { p.rrect(x - s * 0.38f, y - s * 0.24f, s * 0.76f, s * 0.5f, s * 0.04f, 0xFF9F0A, 1f); float k = frac(t * 0.5f), fw = cos(k * PI); p.rrect(x, y - s * 0.22f, s * 0.36f * fw, s * 0.46f, s * 0.02f, 0xFFFFFF, 1f); p.rrect(x - s * 0.34f, y - s * 0.22f, s * 0.34f, s * 0.46f, s * 0.02f, 0xFFFFFF, 1f); break; }
            case 114: { float k = sin(t * 1.5f) * s * 0.03f; p.rrect(x - s * 0.34f + k, y - s * 0.3f, s * 0.68f, s * 0.6f, s * 0.05f, 0xFFFFFF, 0.95f); p.rrect(x - s * 0.26f + k, y - s * 0.22f, s * 0.24f, s * 0.2f, s * 0.02f, 0x8E8E93, 1f); for (int i = 0; i < 4; i++) p.line(x + s * 0.04f + k, y - s * 0.18f + i * s * 0.1f, x + s * 0.26f + k, y - s * 0.18f + i * s * 0.1f, s * 0.035f, 0x8E8E93, 1f); p.line(x - s * 0.26f + k, y + s * 0.18f, x + s * 0.26f + k, y + s * 0.18f, s * 0.035f, 0x8E8E93, 1f); break; }
            case 115: { p.rrect(x - s * 0.4f, y - s * 0.18f, s * 0.8f, s * 0.36f, s * 0.18f, 0x5E5CE6, 1f); p.line(x - s * 0.26f, y, x - s * 0.12f, y, s * 0.05f, 0xFFFFFF, 1f); p.line(x - s * 0.19f, y - s * 0.07f, x - s * 0.19f, y + s * 0.07f, s * 0.05f, 0xFFFFFF, 1f); for (int i = 0; i < 4; i++) { float bx = x + s * 0.18f + (i == 1 ? s * 0.07f : i == 3 ? -s * 0.07f : 0f), by = y + (i == 0 ? -s * 0.07f : i == 2 ? s * 0.07f : 0f); p.circ(bx, by, s * 0.035f, i == fl(frac(t * 1.2f) * 4f) ? 0xFFD60A : 0xFFFFFF, 1f); } break; }
            case 116: { p.arc(x, y - s * 0.12f, s * 0.22f, 0f, 180f, s * 0.24f, 0xFFD60A, 1f); p.rrect(x - s * 0.24f, y - s * 0.34f, s * 0.48f, s * 0.24f, s * 0.03f, 0xFFD60A, 1f); p.rrect(x - s * 0.04f, y + s * 0.08f, s * 0.08f, s * 0.16f, s * 0.02f, 0xFFD60A, 1f); p.rrect(x - s * 0.18f, y + s * 0.24f, s * 0.36f, s * 0.08f, s * 0.03f, 0xFFD60A, 1f); float k = frac(t * 0.5f); p.clipC(x, y - s * 0.12f, s * 0.26f); p.line(x - s * 0.3f + k * s * 0.8f, y - s * 0.4f, x - s * 0.4f + k * s * 0.8f, y + s * 0.1f, s * 0.08f, 0xFFFFFF, 0.7f); p.back(); break; }
            case 117: { float k = frac(t * 0.6f), up = sin(k * PI) * s * 0.25f; p.rot(x, y - up, sin(k * PI * 2f) * 25f); p.poly(new float[]{x, y - s * 0.22f - up, x + s * 0.4f, y - s * 0.06f - up, x, y + s * 0.1f - up, x - s * 0.4f, y - s * 0.06f - up}, 0x0A84FF, 1f); p.rrect(x - s * 0.18f, y - up, s * 0.36f, s * 0.16f, s * 0.04f, 0x0A84FF, 1f); p.line(x + s * 0.3f, y - s * 0.08f - up, x + s * 0.3f, y + s * 0.14f - up, s * 0.03f, 0xFFD60A, 1f); p.back(); break; }
            case 118: { float sh = sin(t * 30f) * s * 0.025f * clamp(1f - frac(t * 0.6f) * 2f, 0f, 1f); clockF(p, x + sh, y + s * 0.04f, s * 0.3f, -1.2f, 2.2f, 0xFFFFFF); p.circ(x - s * 0.24f + sh, y - s * 0.28f, s * 0.09f, 0xFF9F0A, 1f); p.circ(x + s * 0.24f + sh, y - s * 0.28f, s * 0.09f, 0xFF9F0A, 1f); break; }
            case 119: { p.ring(x, y + s * 0.04f, s * 0.32f, s * 0.06f, 0xFFFFFF, 1f); p.rrect(x - s * 0.06f, y - s * 0.38f, s * 0.12f, s * 0.08f, s * 0.02f, 0xFFFFFF, 1f); p.arc(x, y + s * 0.04f, s * 0.22f, -90f, frac(t * 0.5f) * 360f, s * 0.1f, 0xFF9F0A, 0.5f); float an = t * PI - PI / 2f; p.line(x, y + s * 0.04f, x + cos(an) * s * 0.24f, y + s * 0.04f + sin(an) * s * 0.24f, s * 0.04f, 0xFF9F0A, 1f); break; }
            case 120: { float k = frac(t * 0.35f), flip = k > 0.9f ? (k - 0.9f) * 10f * 180f : 0f; p.rot(x, y, flip); p.polyline(new float[]{x - s * 0.22f, y - s * 0.36f, x + s * 0.22f, y - s * 0.36f, x, y, x + s * 0.22f, y + s * 0.36f, x - s * 0.22f, y + s * 0.36f, x, y, x - s * 0.22f, y - s * 0.36f}, s * 0.04f, 0xFFFFFF, 0.9f); float sa = min(1f, k / 0.9f); p.poly(new float[]{x - s * 0.17f * (1f - sa), y - s * 0.32f + s * 0.3f * sa, x + s * 0.17f * (1f - sa), y - s * 0.32f + s * 0.3f * sa, x, y - s * 0.02f}, 0xFFD60A, 1f); p.poly(new float[]{x, y + s * 0.32f - s * 0.28f * sa, x + s * 0.18f, y + s * 0.32f, x - s * 0.18f, y + s * 0.32f}, 0xFFD60A, 1f); p.line(x, y, x, y + s * 0.32f, s * 0.02f, 0xFFD60A, 0.8f); p.back(); break; }
            case 121: { p.rrect(x - s * 0.34f, y - s * 0.3f, s * 0.68f, s * 0.62f, s * 0.08f, 0xFFFFFF, 1f); p.rrect(x - s * 0.34f, y - s * 0.3f, s * 0.68f, s * 0.18f, s * 0.08f, 0xFF453A, 1f); float k = frac(t * 0.5f), fh = cos(min(1f, k * 3f) * PI); p.rrect(x - s * 0.3f, y - s * 0.08f, s * 0.6f, s * 0.36f * abs(fh), s * 0.04f, fh > 0f ? 0xF2F2F7 : 0xD1D1D6, 1f); break; }
            case 122: { p.rrect(x - s * 0.3f, y - s * 0.26f, s * 0.6f, s * 0.56f, s * 0.04f, 0xFFD60A, 1f); for (int i = 0; i < 3; i++) p.line(x - s * 0.18f, y - s * 0.08f + i * s * 0.12f, x + s * 0.18f, y - s * 0.08f + i * s * 0.12f, s * 0.035f, 0x8E6E00, 1f); float b = abs(sin(t * 3f)) * s * 0.06f; p.circ(x, y - s * 0.3f - b, s * 0.07f, 0xFF453A, 1f); p.line(x, y - s * 0.24f - b, x, y - s * 0.18f, s * 0.03f, 0x8E8E93, 1f); break; }
            case 123: { for (int i = 0; i < 3; i++) { float yy = y - s * 0.24f + i * s * 0.24f, k = clamp(frac(t * 0.4f) * 4f - i, 0f, 1f); p.rrectS(x - s * 0.36f, yy - s * 0.07f, s * 0.14f, s * 0.14f, s * 0.03f, s * 0.03f, 0xFFFFFF, 0.9f); if (k > 0f) p.polyline(new float[]{x - s * 0.33f, yy, x - s * 0.29f, yy + s * 0.04f * k, x - s * 0.29f + s * 0.08f * k, yy - s * 0.05f * k}, s * 0.035f, 0x30D158, 1f); p.line(x - s * 0.14f, yy, x + s * 0.36f, yy, s * 0.04f, 0xFFFFFF, k > 0.99f ? 0.35f : 0.9f); } break; }
            case 124: { float k = 0.5f + 0.5f * sin(t * 2f); p.rrect(x - s * 0.38f, y - s * 0.26f, s * 0.3f, s * 0.12f, s * 0.04f, 0x0A84FF, 1f); p.rrect(x - s * 0.38f, y - s * 0.18f, s * 0.76f, s * 0.48f, s * 0.06f, 0x0A84FF, 1f); p.rrect(x - s * 0.28f, y - s * 0.24f - k * s * 0.08f, s * 0.56f, s * 0.2f, s * 0.03f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.38f, y - s * 0.06f + k * s * 0.04f, x + s * 0.38f, y - s * 0.06f + k * s * 0.04f, x + s * 0.34f, y + s * 0.3f, x - s * 0.34f, y + s * 0.3f}, 0x64D2FF, 1f); break; }
            case 125: { p.rrect(x - s * 0.38f, y - s * 0.3f, s * 0.76f, s * 0.6f, s * 0.08f, 0x64D2FF, 1f); sun(p, x + s * 0.16f, y - s * 0.12f, s * 0.06f, t); p.poly(new float[]{x - s * 0.36f, y + s * 0.28f, x - s * 0.1f, y - s * 0.04f + sin(t * 1.5f) * s * 0.02f, x + s * 0.1f, y + s * 0.14f, x + s * 0.2f, y + s * 0.04f, x + s * 0.36f, y + s * 0.28f}, 0x30D158, 1f); break; }
            case 126: { float k = 1f + 0.08f * sin(t * 4f); p.rrect(x - s * 0.38f * k, y - s * 0.28f * k, s * 0.76f * k, s * 0.56f * k, s * 0.16f, 0xFF453A, 1f); p.poly(new float[]{x - s * 0.08f, y - s * 0.14f, x + s * 0.16f, y, x - s * 0.08f, y + s * 0.14f}, 0xFFFFFF, 1f); break; }
            case 127: { p.rrect(x - s * 0.42f, y - s * 0.22f, s * 0.84f, s * 0.44f, s * 0.04f, 0x3A3A3C, 1f); float off = frac(t * 0.8f) * s * 0.2f; for (int i = -3; i < 4; i++) { float hx = x + i * s * 0.2f - off; if (hx > x - s * 0.4f && hx < x + s * 0.36f) { p.rrect(hx, y - s * 0.2f, s * 0.06f, s * 0.06f, s * 0.01f, 0xFFFFFF, 0.9f); p.rrect(hx, y + s * 0.14f, s * 0.06f, s * 0.06f, s * 0.01f, 0xFFFFFF, 0.9f); p.rrect(hx - s * 0.05f, y - s * 0.1f, s * 0.16f, s * 0.2f, s * 0.02f, 0x64D2FF, 0.6f); } } break; }
            case 128: { p.rrect(x - s * 0.4f, y - s * 0.28f, s * 0.8f, s * 0.48f, s * 0.06f, 0x3A3A3C, 1f); int[] cs = new int[]{0xFFFFFF, 0xFFD60A, 0x64D2FF, 0x30D158, 0xBF5AF2, 0xFF453A}; float k = frac(t * 0.4f); for (int i = 0; i < 6; i++) p.rrect(x - s * 0.36f + i * s * 0.12f, y - s * 0.24f, s * 0.12f, s * 0.4f, 0f, cs[ix(i + fl(k * 6f)) % 6], 0.9f); p.line(x - s * 0.12f, y + s * 0.34f, x + s * 0.12f, y + s * 0.34f, s * 0.05f, 0x8E8E93, 1f); break; }
            case 129: { house(p, x, y, s, 0x8E8E93, 1f); float on = frac(t * 0.6f) < 0.5f ? 1f : 0.2f; p.glow(x, y + s * 0.1f, s * 0.3f, 0xFFD60A, 0.5f * on); p.rrect(x - s * 0.08f, y + s * 0.04f, s * 0.16f, s * 0.14f, s * 0.02f, 0xFFD60A, on); break; }
            case 130: { house(p, x - s * 0.1f, y + s * 0.06f, s * 0.8f, 0x8E8E93, 1f); p.rot(x + s * 0.28f, y - s * 0.32f, 20f * sin(t * 14f) * clamp(1f - frac(t * 0.7f) * 2.5f, 0f, 1f)); bell(p, x + s * 0.28f, y - s * 0.12f, s * 0.45f, 0xFFD60A, 1f); p.back(); break; }
            case 131: { float k = clamp(frac(t * 0.6f) * 2f, 0f, 1f); p.poly(new float[]{x, y - s * 0.38f, x + s * 0.32f, y - s * 0.24f, x + s * 0.28f, y + s * 0.12f, x, y + s * 0.38f, x - s * 0.28f, y + s * 0.12f, x - s * 0.32f, y - s * 0.24f}, 0x0A84FF, 1f); tick(p, x, y, s * 0.6f, k * 1.2f, 0xFFFFFF); break; }
            case 132: { float k = 0.6f + 0.4f * abs(sin(t * 4f)); p.glow(x, y, s * 0.5f, 0xFF9F0A, 0.4f * k); p.poly(new float[]{x, y - s * 0.36f, x + s * 0.38f, y + s * 0.3f, x - s * 0.38f, y + s * 0.3f}, 0xFF9F0A, 1f); p.line(x, y - s * 0.12f, x, y + s * 0.08f, s * 0.07f, 0x1C1C1E, 1f); p.circ(x, y + s * 0.19f, s * 0.04f, 0x1C1C1E, 1f); break; }
            case 133: { p.rot(x - s * 0.18f, y, sin(t * 3f) * 30f); p.ring(x - s * 0.18f, y, s * 0.15f, s * 0.08f, 0xFFD60A, 1f); p.line(x - s * 0.03f, y, x + s * 0.38f, y, s * 0.08f, 0xFFD60A, 1f); p.line(x + s * 0.26f, y, x + s * 0.26f, y + s * 0.12f, s * 0.07f, 0xFFD60A, 1f); p.line(x + s * 0.36f, y, x + s * 0.36f, y + s * 0.09f, s * 0.07f, 0xFFD60A, 1f); p.back(); break; }
            case 134: { float k = clamp(frac(t * 0.6f) * 3f, 0f, 1f); p.arc(x, y - s * 0.1f - (1f - k) * s * 0.1f, s * 0.17f, 180f, 180f, s * 0.07f, 0xC7C7CC, 1f); p.line(x - s * 0.17f, y - s * 0.1f - (1f - k) * s * 0.1f, x - s * 0.17f, y, s * 0.07f, 0xC7C7CC, 1f); p.line(x + s * 0.17f, y - s * 0.1f - (1f - k) * s * 0.1f, x + s * 0.17f, y, s * 0.07f, 0xC7C7CC, 1f); p.rrect(x - s * 0.28f, y - s * 0.04f, s * 0.56f, s * 0.38f, s * 0.07f, 0xFFD60A, 1f); p.circ(x, y + s * 0.13f, s * 0.05f, 0x1C1C1E, 1f); break; }
            case 135: { float an = t * 6f; p.rrect(x - s * 0.24f, y - s * 0.08f, s * 0.48f, s * 0.3f, s * 0.12f, 0xFF453A, 1f); p.rrect(x - s * 0.32f, y + s * 0.2f, s * 0.64f, s * 0.1f, s * 0.03f, 0x8E8E93, 1f); p.glow(x + cos(an) * s * 0.3f, y - s * 0.1f, s * 0.3f, 0xFF453A, 0.6f); p.glow(x - cos(an) * s * 0.3f, y - s * 0.1f, s * 0.3f, 0x0A84FF, 0.6f); break; }
            case 136: { drops(p, x - s * 0.36f, y - s * 0.4f, s * 0.72f, s * 0.8f, 6, 1.4f, s * 0.08f, 0.2f, s * 0.035f, 0x64D2FF, 0.7f, t, 6f); p.arc(x, y + s * 0.02f, s * 0.32f, 180f, 180f, s * 0.04f, 0xFF453A, 1f); p.poly(new float[]{x - s * 0.34f, y + s * 0.02f, x, y - s * 0.32f, x + s * 0.34f, y + s * 0.02f}, 0xFF453A, 1f); p.line(x, y, x, y + s * 0.28f, s * 0.04f, 0xFFFFFF, 1f); p.arc(x - s * 0.06f, y + s * 0.28f, s * 0.06f, 0f, 180f, s * 0.04f, 0xFFFFFF, 1f); break; }
            case 137: { float k = frac(t * 0.45f), ry = y + s * 0.1f - k * k * s * 0.8f, sh = sin(t * 40f) * s * 0.01f; for (int i = 0; i < 4; i++) { float fk = frac(t * 4f + i * 0.25f); p.circ(x + sh + sin(i * 2f) * s * 0.04f, ry + s * 0.26f + fk * s * 0.2f, s * 0.08f * (1f - fk), i % 2 == 0 ? 0xFF9F0A : 0xFFD60A, 1f - fk); } p.rrect(x - s * 0.09f + sh, ry - s * 0.22f, s * 0.18f, s * 0.44f, s * 0.09f, 0xF2F2F7, 1f); p.circ(x + sh, ry - s * 0.06f, s * 0.05f, 0x0A84FF, 1f); p.poly(new float[]{x - s * 0.09f + sh, ry + s * 0.1f, x - s * 0.18f + sh, ry + s * 0.24f, x - s * 0.09f + sh, ry + s * 0.2f}, 0xFF453A, 1f); p.poly(new float[]{x + s * 0.09f + sh, ry + s * 0.1f, x + s * 0.18f + sh, ry + s * 0.24f, x + s * 0.09f + sh, ry + s * 0.2f}, 0xFF453A, 1f); break; }
            case 138: { p.circ(x, y, s * 0.34f, 0x0A84FF, 1f); for (int i = 0; i < 3; i++) { float ph = frac(t * 0.3f + i / 3f), k = cos(ph * 2f * PI); p.rrectS(x - s * 0.34f * abs(k), y - s * 0.34f, s * 0.68f * abs(k), s * 0.68f, s * 0.34f * abs(k), s * 0.03f, 0xFFFFFF, 0.55f); } p.line(x - s * 0.3f, y - s * 0.12f, x + s * 0.3f, y - s * 0.12f, s * 0.03f, 0xFFFFFF, 0.55f); p.line(x - s * 0.3f, y + s * 0.12f, x + s * 0.3f, y + s * 0.12f, s * 0.03f, 0xFFFFFF, 0.55f); break; }
            case 139: { for (int i = 0; i < 3; i++) { float tw = 0.6f + 0.4f * sin(t * 3f + i * 2.1f); p.rot(x, y, t * 20f); star4(p, x + (i == 0 ? -s * 0.08f : i == 1 ? s * 0.22f : s * 0.12f), y + (i == 0 ? s * 0.02f : i == 1 ? -s * 0.22f : s * 0.24f), s * (i == 0 ? 0.3f : 0.12f) * tw, i == 0 ? 0xBF5AF2 : 0x64D2FF, 1f); p.back(); } break; }
            case 140: { float k = 0.5f + 0.5f * sin(t * 2f); bubble(p, x - s * 0.12f - k * s * 0.04f, y - s * 0.12f, s * 0.48f, s * 0.34f, 0x0A84FF, 1f); bubble(p, x + s * 0.14f + k * s * 0.04f, y + s * 0.12f, s * 0.48f, s * 0.34f, 0x30D158, 0.95f); break; }
            case 141: { float k = frac(t * 0.5f); p.rrect(x - s * 0.2f, y - s * 0.3f, s * 0.4f, s * 0.18f, s * 0.02f, 0xFFFFFF, 0.9f); p.rrect(x - s * 0.38f, y - s * 0.14f, s * 0.76f, s * 0.3f, s * 0.06f, 0x8E8E93, 1f); p.rrect(x - s * 0.2f, y + s * 0.06f, s * 0.4f, s * 0.08f + k * s * 0.24f, s * 0.02f, 0xFFFFFF, 1f); p.circ(x + s * 0.28f, y - s * 0.06f, s * 0.03f, 0x30D158, 0.5f + 0.5f * sin(t * 6f)); break; }
            case 142: { phoneR(p, x - s * 0.24f, y, s * 0.75f, 0xFFFFFF, 0.9f); phoneR(p, x + s * 0.24f, y, s * 0.75f, 0xFFFFFF, 0.9f); for (int i = 0; i < 3; i++) { float k = frac(t * 1.2f + i / 3f); p.circ(x - s * 0.12f + k * s * 0.24f, y + sin(k * PI) * -s * 0.08f, s * 0.035f, 0x0A84FF, sin(k * PI)); } break; }
            case 143: { for (int i = 0; i < 3; i++) { float cx = i == 1 ? x + s * 0.2f : x - s * 0.2f, cy = i == 2 ? y + s * 0.2f : y - s * 0.2f; p.rrectS(cx - s * 0.1f, cy - s * 0.1f, s * 0.2f, s * 0.2f, s * 0.03f, s * 0.05f, 0xFFFFFF, 1f); } p.rrect(x + s * 0.12f, y + s * 0.12f, s * 0.08f, s * 0.08f, s * 0.01f, 0xFFFFFF, 1f); float sy = y - s * 0.36f + frac(t * 0.8f) * s * 0.72f; p.line(x - s * 0.4f, sy, x + s * 0.4f, sy, s * 0.04f, 0xFF453A, 0.9f); break; }
            case 144: { p.rrect(x - s * 0.1f, y - s * 0.44f, s * 0.2f, s * 0.88f, s * 0.06f, 0x3A3A3C, 1f); p.rrect(x - s * 0.24f, y - s * 0.26f, s * 0.48f, s * 0.52f, s * 0.14f, 0x1C1C1E, 1f); p.arc(x, y, s * 0.17f, -90f, 360f * (0.4f + 0.5f * clamp(frac(t * 0.3f) * 1.4f, 0f, 1f)), s * 0.06f, 0x30D158, 1f); break; }
            default: { icon2(p, id, x, y, s, t); }
        }
    }


    // ======================= APP FEATURES: Instagram, Snapchat, Discord, Telegram, Messenger =======================
    // Each one shows the feature itself (a story ring, a streak flame, a voice ring, a secret-chat timer…), never an app logo.
    // ICONS2: ig_story ig_close_friends ig_story_reply ig_reel ig_post ig_carousel ig_like_double_tap ig_comment_like ig_live ig_dm ig_vanish ig_note ig_broadcast ig_collab ig_tag ig_mention_story ig_follow_request ig_remix ig_highlight ig_message_request ig_reel_audio ig_screenshot sc_snap_photo sc_snap_video sc_chat sc_opened sc_screenshot sc_replay sc_streak sc_streak_ending sc_snap_map sc_spotlight sc_story sc_group_story sc_my_ai sc_call sc_memories sc_snapscore sc_lens sc_bitmoji sc_added dc_server dc_dm dc_mention dc_everyone dc_voice_join dc_voice_leave dc_stage dc_stream_live dc_event dc_friend_request dc_reaction dc_thread dc_forum dc_boost dc_nitro_gift dc_activity dc_soundboard dc_highlights dc_online dc_role dc_call tg_message tg_secret_chat tg_self_destruct tg_channel_post tg_voice_chat tg_video_message tg_voice_message tg_poll tg_quiz tg_stars tg_gift tg_story tg_live_story tg_scheduled tg_reminder tg_bot tg_mini_app tg_boost tg_premium tg_saved tg_topic tg_sticker tg_reaction tg_location_live tg_joined ms_message ms_vanish ms_reaction ms_poll ms_plan ms_location_live ms_room ms_watch_together ms_nickname ms_theme ms_e2ee ms_screenshot ms_note ms_game ms_payment ms_voice ms_seen
    // ICONS3: wa_message wa_group wa_voice wa_photo wa_video wa_video_note wa_document wa_sticker wa_location wa_live_location wa_contact wa_poll wa_reaction wa_reply wa_mention wa_status wa_call wa_video_call wa_missed_call wa_channel wa_community wa_view_once wa_disappearing wa_event wa_payment wa_pinned wa_edited wa_deleted wa_e2ee song_found
    // ICONS4: download upload gd_upload gd_download gd_share gd_comment gd_access gp_backup gp_backup_done gp_memories gp_free_space gf_clean gf_transfer gm_mail gmeet_call gcal_event gtasks_done gkeep_reminder gmaps_location_share gmaps_offline gmaps_leave gplay_update gplay_installed gplay_protect gemini_reply gpay_received gyt_upload gyt_download gphone_screen emochi_reply emochi_image janitor_reply janitor_story wifi_switch incognito_tabs private_tabs waifu_reply waifu_image waifu_group moe_reply moe_image moe_video moe_voice moe_group yt_video yt_short yt_live yt_premiere yt_reply yt_heart yt_post yt_milestone rd_upvote rd_trending li_profile_view li_job ai_research ai_image ai_video ai_task ai_code bt_earbuds bt_overear bt_speaker bt_car
    static void avatar(Pen p, float x, float y, float r, int col) {
        p.circ(x, y, r, col, 1f); p.circ(x, y - r * 0.22f, r * 0.34f, 0xFFFFFF, 0.92f); p.clipC(x, y, r); p.circ(x, y + r * 0.78f, r * 0.62f, 0xFFFFFF, 0.92f); p.back();
    }
    /** a story ring: its colours flow smoothly into each other (no bands) and keep turning, with a soft shine running round it */
    static void gradRing(Pen p, float x, float y, float r, float w, float t, int[] cols) {
        float rot = t * 90f, sh = (t * 140f) * PI / 180f;
        p.arcG(x, y, r, 0f, 360f, w, cols, rot, 1f);
        p.glow(x + cos(sh) * r, y + sin(sh) * r, w * 1.7f, 0xFFFFFF, 0.38f);
    }
    static void paperPlane(Pen p, float x, float y, float s, float ang, int col, float a) {
        p.rot(x, y, ang);
        p.poly(new float[]{x + s * 0.42f, y, x - s * 0.36f, y - s * 0.3f, x - s * 0.18f, y, x - s * 0.36f, y + s * 0.3f}, col, a);
        p.poly(new float[]{x + s * 0.42f, y, x - s * 0.18f, y, x - s * 0.24f, y + s * 0.14f}, 0x000000, a * 0.25f);
        p.back();
    }
    static void megaphone(Pen p, float x, float y, float s, float t, int col) {
        p.poly(new float[]{x - s * 0.3f, y - s * 0.1f, x + s * 0.14f, y - s * 0.3f, x + s * 0.14f, y + s * 0.3f, x - s * 0.3f, y + s * 0.1f}, col, 1f);
        p.rrect(x - s * 0.4f, y - s * 0.1f, s * 0.12f, s * 0.2f, s * 0.03f, col, 1f); p.rrect(x - s * 0.26f, y + s * 0.08f, s * 0.08f, s * 0.2f, s * 0.03f, col, 0.8f);
        for (int i = 0; i < 2; i++) { float k = frac(t * 1.1f + i * 0.5f); p.arc(x + s * 0.16f, y, s * (0.12f + k * 0.22f), -40f, 80f, s * 0.05f, col, 1f - k); }
    }
    static void waveBars(Pen p, float x, float y, float w, float h, int n, float t, float speed, int col) {
        for (int i = 0; i < n; i++) { float hh = h * (0.2f + 0.8f * abs(sin(t * speed + i * 0.9f + sin(i * 2.3f)))); float bx = x - w / 2f + w * (i + 0.5f) / n; p.line(bx, y - hh / 2f, bx, y + hh / 2f, w / n * 0.55f, col, 1f); }
    }
    static void flame(Pen p, float x, float y, float s, float t, int c1, int c2, float a) {
        float f = 1f + 0.08f * sin(t * 13f) + 0.05f * sin(t * 29f), sw = sin(t * 7f) * s * 0.04f;
        p.poly(new float[]{x + sw, y - s * 0.46f * f, x + s * 0.26f, y - s * 0.02f, x + s * 0.22f, y + s * 0.26f, x, y + s * 0.36f, x - s * 0.22f, y + s * 0.26f, x - s * 0.26f, y - s * 0.02f, x - s * 0.08f, y - s * 0.16f}, c1, a);
        p.poly(new float[]{x + sw * 0.5f, y - s * 0.12f * f, x + s * 0.13f, y + s * 0.12f, x, y + s * 0.3f, x - s * 0.13f, y + s * 0.12f}, c2, a);
    }
    static void snapSquare(Pen p, float x, float y, float s, boolean filled, int col, float a) {
        if (filled) p.rrect(x - s * 0.22f, y - s * 0.22f, s * 0.44f, s * 0.44f, s * 0.06f, col, a); else p.rrectS(x - s * 0.2f, y - s * 0.2f, s * 0.4f, s * 0.4f, s * 0.05f, s * 0.07f, col, a);
    }
    static void snapArrow(Pen p, float x, float y, float s, int col, float a) {
        p.polyline(new float[]{x - s * 0.24f, y - s * 0.24f, x + s * 0.26f, y, x - s * 0.24f, y + s * 0.24f, x - s * 0.12f, y, x - s * 0.24f, y - s * 0.24f}, s * 0.07f, col, a);
    }
    static void squircle(Pen p, float x, float y, float s, float round, int col, float a) { p.rrect(x - s / 2f, y - s / 2f, s, s, s * (0.22f + 0.28f * round), col, a); }
    static void tgStar(Pen p, float x, float y, float r, float rot, int col, float a) {
        float[] pts = new float[20];
        for (int i = 0; i < 10; i++) { float an = rot - PI / 2f + i * PI / 5f, rr = i % 2 == 0 ? r : r * 0.45f; pts[i * 2] = x + cos(an) * rr; pts[i * 2 + 1] = y + sin(an) * rr; }
        p.poly(pts, col, a);
    }

    /** WhatsApp's read ticks (two checks) and its phone handset */
    static void waTicks(Pen p, float x, float y, float s, int col, float a) {
        p.polyline(new float[]{x - s * 0.22f, y, x - s * 0.12f, y + s * 0.1f, x + s * 0.06f, y - s * 0.1f}, s * 0.07f, col, a);
        p.polyline(new float[]{x - s * 0.02f, y + s * 0.06f, x + s * 0.02f, y + s * 0.1f, x + s * 0.2f, y - s * 0.1f}, s * 0.07f, col, a);
    }
    static void waPhone(Pen p, float x, float y, float s, int col, float a) {
        p.arc(x, y, s * 0.24f, 200f, 140f, s * 0.13f, col, a); p.circ(x + cos(3.49f) * s * 0.24f, y + sin(3.49f) * s * 0.24f, s * 0.1f, col, a); p.circ(x + cos(5.93f) * s * 0.24f, y + sin(5.93f) * s * 0.24f, s * 0.1f, col, a);
    }

    static void icon2(Pen p, int id, float x, float y, float s, float t) {
        int[] IGRING = new int[]{0xFEDA75, 0xFA7E1E, 0xD62976, 0x962FBF, 0x4F5BD5};
        int IGP = 0xE1306C, IGO = 0xF77737, IGV = 0x833AB4, IGY = 0xFCAF45, SCY = 0xFFFC00, SCR = 0xF23C57, SCV = 0xA05DCD, SCB = 0x0EADFF, DCB = 0x5865F2, DCG = 0x23A55A, DCR = 0xF23F43, DCP = 0xEB459E, TGB = 0x2AABEE, TGS = 0xFFC83D, MSV = 0xA033FF, MSB = 0x0099FF;
        int WAG = 0x25D366, WAD = 0x128C7E, WAT = 0x075E54, WAL = 0xDCF8C6, WAB = 0x53BDEB, WAR = 0xFF453A;
        switch (id) {
            // ---------- Instagram ----------
            case 145: { gradRing(p, x, y, s * 0.38f, s * 0.075f, t, IGRING); avatar(p, x, y, s * 0.29f, 0x8E8E93); break; }
            case 146: { gradRing(p, x, y, s * 0.38f, s * 0.075f, t, new int[]{0x7BE495, 0x1EBE5D, 0x0F9D58, 0x34C759}); avatar(p, x, y, s * 0.29f, 0x8E8E93); float k = 0.8f + 0.2f * sin(t * 4f); p.circ(x + s * 0.28f, y + s * 0.28f, s * 0.13f, 0x1EBE5D, 1f); tgStar(p, x + s * 0.28f, y + s * 0.28f, s * 0.09f * k, t, 0xFFFFFF, 1f); break; }
            case 147: { p.rrect(x - s * 0.22f, y - s * 0.38f, s * 0.44f, s * 0.7f, s * 0.08f, IGV, 1f); p.rrect(x - s * 0.22f, y - s * 0.38f, s * 0.44f * frac(t * 0.3f), s * 0.035f, s * 0.02f, 0xFFFFFF, 0.9f); float k = frac(t * 0.7f); heart(p, x + s * 0.08f + sin(k * 5f) * s * 0.04f, y + s * 0.24f - k * s * 0.4f, s * 0.2f * (0.6f + k * 0.6f), IGP, 1f - k * 0.8f); break; }
            case 148: { float sw = frac(t * 0.5f), dy = sw < 0.2f ? -sw / 0.2f * s * 0.7f : 0f; p.clipC(x, y, s * 0.42f); for (int i = 0; i < 2; i++) { float yy = y + dy + i * s * 0.7f; p.rrect(x - s * 0.24f, yy - s * 0.34f, s * 0.48f, s * 0.68f, s * 0.08f, i == 0 ? IGP : IGV, 1f); p.poly(new float[]{x - s * 0.07f, yy - s * 0.1f, x + s * 0.12f, yy, x - s * 0.07f, yy + s * 0.1f}, 0xFFFFFF, 1f); } p.back(); break; }
            case 149: { for (int i = 0; i < 9; i++) { float k = clamp(frac(t * 0.4f) * 3f - i * 0.12f, 0f, 1f), cx = x - s * 0.26f + (i % 3) * s * 0.26f, cy = y - s * 0.26f + fl(i / 3f) * s * 0.26f, sz = s * 0.22f * (k < 1f ? k : 1f); p.rrect(cx - sz / 2f, cy - sz / 2f, sz, sz, s * 0.03f, i % 3 == 0 ? IGP : i % 3 == 1 ? IGO : IGV, 1f); } break; }
            case 150: { float k = frac(t * 0.4f), off = (k < 0.3f ? k / 0.3f : 1f) * s * 0.5f; p.clipC(x, y - s * 0.06f, s * 0.36f); for (int i = 0; i < 3; i++) p.rrect(x - s * 0.24f + i * s * 0.5f - off, y - s * 0.34f, s * 0.48f, s * 0.48f, s * 0.05f, i == 0 ? IGO : i == 1 ? IGP : IGV, 1f); p.back(); for (int i = 0; i < 3; i++) p.circ(x - s * 0.08f + i * s * 0.08f, y + s * 0.32f, s * 0.03f, 0x0095F6, (i == 0 && k < 0.3f) || (i == 1 && k >= 0.3f) ? 1f : 0.35f); break; }
            case 151: { p.rrect(x - s * 0.36f, y - s * 0.36f, s * 0.72f, s * 0.72f, s * 0.06f, 0x3A3A3C, 1f); float k = frac(t * 0.8f), sc = k < 0.15f ? k / 0.15f * 1.25f : k < 0.3f ? 1.25f - (k - 0.15f) * 1.6f : 1f; heart(p, x, y, s * 0.44f * sc, 0xFFFFFF, k < 0.75f ? 1f : (1f - k) * 4f); break; }
            case 152: { bubble(p, x - s * 0.04f, y - s * 0.06f, s * 0.7f, s * 0.42f, 0x3A3A3C, 1f); p.line(x - s * 0.26f, y - s * 0.1f, x + s * 0.12f, y - s * 0.1f, s * 0.04f, 0xFFFFFF, 0.7f); p.line(x - s * 0.26f, y + s * 0.02f, x + s * 0.02f, y + s * 0.02f, s * 0.04f, 0xFFFFFF, 0.7f); float k = frac(t * 0.8f), sc = k < 0.2f ? k * 5f : 1f; heart(p, x + s * 0.28f, y + s * 0.2f, s * 0.22f * sc, IGP, 1f); break; }
            case 153: { float k = 0.85f + 0.15f * abs(sin(t * 3f)); gradRing(p, x, y - s * 0.06f, s * 0.32f, s * 0.065f, t, IGRING); avatar(p, x, y - s * 0.06f, s * 0.24f, 0x8E8E93); p.rrect(x - s * 0.17f * k, y + s * 0.2f, s * 0.34f * k, s * 0.15f, s * 0.04f, IGP, 1f); p.line(x - s * 0.09f, y + s * 0.275f, x + s * 0.09f, y + s * 0.275f, s * 0.04f, 0xFFFFFF, 0.9f); break; }
            case 154: { float k = frac(t * 0.6f); paperPlane(p, x - s * 0.2f + k * s * 0.4f, y + s * 0.15f - k * s * 0.3f, s * 0.6f, -25f, 0xFFFFFF, sin(k * PI) * 1.3f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.3f + k * s * 0.4f - i * s * 0.08f, y + s * 0.22f - k * s * 0.3f + i * s * 0.05f, s * 0.02f, 0xFFFFFF, sin(k * PI) * (0.6f - i * 0.18f)); break; }
            case 155: { float k = frac(t * 0.5f); bubble(p, x, y - s * 0.04f, s * 0.7f, s * 0.42f, 0x3A3A3C, 1f - k); for (int i = 0; i < 12; i++) { float an = hash(i) * 6.28f, d = k * s * 0.4f; p.circ(x + cos(an) * (s * 0.2f * hash(i * 3f) + d), y - s * 0.04f + sin(an) * s * 0.1f - k * s * 0.25f, s * 0.025f, 0xFFFFFF, k * (1f - k) * 3f); } p.arc(x, y + s * 0.34f, s * 0.07f, 200f, 140f, s * 0.04f, 0xFFFFFF, 0.6f); break; }
            case 156: { avatar(p, x, y + s * 0.14f, s * 0.24f, 0x8E8E93); float b = sin(t * 2.2f) * s * 0.03f; p.rrect(x - s * 0.34f, y - s * 0.4f + b, s * 0.68f, s * 0.24f, s * 0.12f, 0x3A3A3C, 1f); p.circ(x - s * 0.04f, y - s * 0.12f + b, s * 0.04f, 0x3A3A3C, 1f); p.circ(x - s * 0.08f, y - s * 0.06f + b, s * 0.025f, 0x3A3A3C, 1f); p.line(x - s * 0.22f, y - s * 0.28f + b, x + s * 0.22f * (0.4f + 0.6f * clamp(frac(t * 0.5f) * 2f, 0f, 1f)), y - s * 0.28f + b, s * 0.04f, 0xFFFFFF, 0.9f); break; }
            case 157: { megaphone(p, x, y, s, t, IGV); break; }
            case 158: { float k = 0.5f + 0.5f * sin(t * 2f); avatar(p, x - s * 0.08f - k * s * 0.08f, y, s * 0.2f, IGP); avatar(p, x + s * 0.08f + k * s * 0.08f, y, s * 0.2f, IGO); p.circ(x, y + s * 0.3f, s * 0.06f, 0xFFFFFF, 1f - k); p.line(x - s * 0.04f, y + s * 0.3f, x + s * 0.04f, y + s * 0.3f, s * 0.025f, IGV, 1f - k); p.line(x, y + s * 0.26f, x, y + s * 0.34f, s * 0.025f, IGV, 1f - k); break; }
            case 159: { p.rrect(x - s * 0.36f, y - s * 0.36f, s * 0.72f, s * 0.72f, s * 0.06f, 0x3A3A3C, 1f); float k = clamp(frac(t * 0.6f) * 3f, 0f, 1f); p.poly(new float[]{x - s * 0.04f, y - s * 0.02f, x + s * 0.04f, y - s * 0.12f, x + s * 0.12f, y - s * 0.02f}, 0x000000, k * 0.8f); p.rrect(x - s * 0.22f, y - s * 0.02f, s * 0.44f * k, s * 0.14f, s * 0.04f, 0x000000, k * 0.8f); avatar(p, x - s * 0.18f, y + s * 0.2f, s * 0.08f, 0xFFFFFF); break; }
            case 160: { p.rrect(x - s * 0.22f, y - s * 0.38f, s * 0.44f, s * 0.7f, s * 0.08f, IGO, 1f); p.rot(x, y, sin(t * 3f) * 12f); p.rrect(x - s * 0.24f, y - s * 0.08f, s * 0.48f, s * 0.2f, s * 0.05f, 0xFFFFFF, 1f); p.ring(x - s * 0.13f, y + s * 0.02f, s * 0.04f, s * 0.025f, IGV, 1f); p.line(x - s * 0.04f, y + s * 0.02f, x + s * 0.16f, y + s * 0.02f, s * 0.04f, IGV, 1f); p.back(); break; }
            case 161: { avatar(p, x - s * 0.06f, y, s * 0.26f, 0x8E8E93); p.circ(x + s * 0.24f, y + s * 0.2f, s * 0.14f, 0x1C1C1E, 1f); clockF(p, x + s * 0.24f, y + s * 0.2f, s * 0.11f, t * 0.6f, t * 4f, 0xFFFFFF); break; }
            case 162: { float k = frac(t * 0.5f), sw = k < 0.5f ? 0f : 1f, m = clamp(abs(k - 0.5f) * 8f, 0f, 1f); p.rrect(x - s * 0.36f, y - s * 0.3f, s * 0.34f * m + s * 0.02f, s * 0.6f, s * 0.06f, sw == 0f ? IGP : IGV, 1f); p.rrect(x + s * 0.02f, y - s * 0.3f, s * 0.34f * m + s * 0.02f, s * 0.6f, s * 0.06f, sw == 0f ? IGV : IGP, 1f); arrowHead(p, x, y, 0f, s * 0.1f * (1f - m), 0xFFFFFF, 1f); break; }
            case 163: { gradRing(p, x, y, s * 0.34f, s * 0.055f, t, new int[]{0xFEDA75, 0xD62976, 0x962FBF, 0xFA7E1E}); p.circ(x, y, s * 0.28f, 0x3A3A3C, 1f); p.rot(x, y, t * 45f); tgStar(p, x, y, s * 0.16f, 0f, IGY, 1f); p.back(); sparkle(p, x, y, s * 1.1f, t, 3, 0xFFFFFF); break; }
            case 164: { float k = sin(t * 2f) * 0.5f + 0.5f; p.rrect(x - s * 0.34f, y - s * 0.18f, s * 0.68f, s * 0.44f, s * 0.06f, 0x3A3A3C, 1f); p.poly(new float[]{x - s * 0.34f, y - s * 0.16f, x, y + s * 0.06f, x + s * 0.34f, y - s * 0.16f}, 0x8E8E93, 1f); p.circ(x + s * 0.28f, y - s * 0.22f - k * s * 0.05f, s * 0.13f, 0x0095F6, 1f); p.line(x + s * 0.28f, y - s * 0.28f - k * s * 0.05f, x + s * 0.28f, y - s * 0.2f - k * s * 0.05f, s * 0.035f, 0xFFFFFF, 1f); p.circ(x + s * 0.28f, y - s * 0.15f - k * s * 0.05f, s * 0.02f, 0xFFFFFF, 1f); break; }
            case 165: { p.rot(x, y, t * 120f); p.ring(x, y, s * 0.32f, s * 0.07f, 0xFFFFFF, 0.25f); p.arc(x, y, s * 0.32f, 0f, 90f, s * 0.07f, IGP, 1f); p.back(); p.circ(x - s * 0.05f, y + s * 0.07f, s * 0.07f, 0xFFFFFF, 1f); p.line(x + s * 0.01f, y + s * 0.07f, x + s * 0.01f, y - s * 0.14f, s * 0.035f, 0xFFFFFF, 1f); p.line(x + s * 0.01f, y - s * 0.14f, x + s * 0.1f, y - s * 0.09f, s * 0.035f, 0xFFFFFF, 1f); break; }
            case 166: { float k = frac(t * 0.7f), fl1 = k < 0.1f ? 1f - k * 10f : 0f; p.rrect(x - s * 0.22f, y - s * 0.38f, s * 0.44f, s * 0.7f, s * 0.08f, IGV, 0.6f); for (int i = 0; i < 4; i++) { float sx = i % 2 == 0 ? -1f : 1f, sy = i < 2 ? -1f : 1f, cx = x + sx * s * 0.2f, cy = y - s * 0.03f + sy * s * 0.33f; p.line(cx, cy, cx - sx * s * 0.1f, cy, s * 0.05f, 0xFFFFFF, 1f); p.line(cx, cy, cx, cy - sy * s * 0.1f, s * 0.05f, 0xFFFFFF, 1f); } p.rrect(x - s * 0.22f, y - s * 0.38f, s * 0.44f, s * 0.7f, s * 0.08f, 0xFFFFFF, fl1); break; }
            // ---------- Snapchat ----------
            case 167: { float k = frac(t * 0.9f), sc = k < 0.2f ? 0.5f + k * 3f : 1.1f - min(0.1f, (k - 0.2f)); snapSquare(p, x, y, s * sc, true, SCR, 1f); break; }
            case 168: { float k = frac(t * 0.9f), sc = k < 0.2f ? 0.5f + k * 3f : 1.1f - min(0.1f, (k - 0.2f)); snapSquare(p, x, y, s * sc, true, SCV, 1f); waveBars(p, x, y, s * 0.24f, s * 0.2f, 3, t, 7f, 0xFFFFFF); break; }
            case 169: { snapSquare(p, x, y, s, true, SCB, 1f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.1f + i * s * 0.1f, y - abs(sin(t * 6f - i * 0.6f)) * s * 0.04f, s * 0.03f, 0xFFFFFF, 1f); break; }
            case 170: { float k = clamp(frac(t * 0.6f) * 2.5f, 0f, 1f); snapArrow(p, x + (1f - k) * -s * 0.15f, y, s, SCR, 0.3f + 0.7f * k); break; }
            case 171: { float k = frac(t * 0.8f); snapArrow(p, x - s * 0.1f, y, s * 0.8f, SCR, 1f); snapArrow(p, x + s * 0.1f + k * s * 0.05f, y, s * 0.8f, SCR, 0.4f + 0.6f * (1f - k)); break; }
            case 172: { float an = t * 4f; p.arc(x, y, s * 0.26f, an * 57.3f, 280f, s * 0.07f, SCV, 1f); arrowHead(p, x + cos(an) * s * 0.26f, y + sin(an) * s * 0.26f, an - PI / 2f, s * 0.1f, SCV, 1f); break; }
            case 173: { flame(p, x - s * 0.08f, y, s * 0.8f, t, 0xFF6A00, 0xFFD60A, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 1.3f + i / 3f); p.circ(x - s * 0.08f + sin(i * 3f + t) * s * 0.1f, y - s * 0.3f - k * s * 0.15f, s * 0.02f, 0xFFD60A, 1f - k); } p.rrect(x + s * 0.14f, y + s * 0.06f, s * 0.24f, s * 0.22f, s * 0.06f, 0x3A3A3C, 1f); p.line(x + s * 0.2f, y + s * 0.17f, x + s * 0.32f, y + s * 0.17f, s * 0.04f, 0xFFFFFF, 1f); p.line(x + s * 0.26f, y + s * 0.11f, x + s * 0.26f, y + s * 0.23f, s * 0.04f, 0xFFFFFF, 1f); break; }
            case 174: { float dim = 0.45f + 0.35f * abs(sin(t * 1.5f)); flame(p, x - s * 0.14f, y + s * 0.02f, s * 0.7f, t, 0xFF6A00, 0xFFD60A, dim); float k = frac(t * 0.4f), fl2 = k > 0.88f ? (k - 0.88f) / 0.12f * 180f : 0f; p.rot(x + s * 0.22f, y, fl2); p.polyline(new float[]{x + s * 0.1f, y - s * 0.22f, x + s * 0.34f, y - s * 0.22f, x + s * 0.22f, y, x + s * 0.34f, y + s * 0.22f, x + s * 0.1f, y + s * 0.22f, x + s * 0.22f, y, x + s * 0.1f, y - s * 0.22f}, s * 0.03f, 0xFFFFFF, 0.9f); p.poly(new float[]{x + s * 0.13f + s * 0.09f * min(1f, k / 0.88f), y - s * 0.19f + s * 0.17f * min(1f, k / 0.88f), x + s * 0.31f - s * 0.09f * min(1f, k / 0.88f), y - s * 0.19f + s * 0.17f * min(1f, k / 0.88f), x + s * 0.22f, y - s * 0.01f}, 0xFFD60A, 1f); p.back(); break; }
            case 175: { p.rrect(x - s * 0.4f, y - s * 0.32f, s * 0.8f, s * 0.64f, s * 0.08f, 0x86C5DA, 1f); p.line(x - s * 0.4f, y + s * 0.05f, x + s * 0.4f, y - s * 0.12f, s * 0.05f, 0xFFFFFF, 0.6f); p.line(x - s * 0.05f, y - s * 0.32f, x + s * 0.12f, y + s * 0.32f, s * 0.05f, 0xFFFFFF, 0.6f); for (int i = 0; i < 3; i++) { float cx = x - s * 0.2f + i * s * 0.2f, cy = y - s * 0.12f + (i % 2) * s * 0.22f, k = frac(t * 0.8f + i / 3f); p.ring(cx, cy, s * (0.04f + k * 0.12f), s * 0.025f, SCY, 1f - k); p.circ(cx, cy, s * 0.07f, SCY, 1f); p.circ(cx, cy - s * 0.01f, s * 0.035f, 0x1C1C1E, 0.8f); } break; }
            case 176: { float an = sin(t * 1.6f) * 0.5f; p.poly(new float[]{x + sin(an) * s * 0.05f, y - s * 0.44f, x - s * 0.34f + sin(an) * s * 0.5f, y + s * 0.34f, x + s * 0.34f + sin(an) * s * 0.5f, y + s * 0.34f}, 0xFFFFFF, 0.25f); p.circ(x, y - s * 0.4f, s * 0.08f, SCY, 1f); p.rrect(x - s * 0.36f + sin(an) * s * 0.5f, y + s * 0.3f, s * 0.72f, s * 0.08f, s * 0.04f, SCY, 0.6f); break; }
            case 177: { gradRing(p, x, y, s * 0.36f, s * 0.075f, t, new int[]{0xD66BFF, 0xA05DCD, 0x7B4BFF, 0x0EADFF}); avatar(p, x, y, s * 0.27f, SCY); break; }
            case 178: { for (int i = 0; i < 3; i++) { float b = sin(t * 3f + i) * s * 0.02f; p.ring(x - s * 0.24f + i * s * 0.24f, y + b, s * 0.16f, s * 0.04f, SCV, 1f); avatar(p, x - s * 0.24f + i * s * 0.24f, y + b, s * 0.12f, i == 1 ? SCY : 0x8E8E93); } break; }
            case 179: { float k = 0.5f + 0.5f * sin(t * 3f); p.rrect(x - s * 0.28f, y - s * 0.24f, s * 0.56f, s * 0.46f, s * 0.18f, 0x0FADFF, 1f); p.circ(x - s * 0.11f, y - s * 0.02f, s * 0.06f, 0xFFFFFF, 1f); p.circ(x + s * 0.11f, y - s * 0.02f, s * 0.06f, 0xFFFFFF, 1f); p.rrect(x - s * 0.11f, y + s * 0.08f, s * 0.22f, s * 0.04f * (0.5f + k), s * 0.02f, 0xFFFFFF, 1f); p.line(x, y - s * 0.24f, x, y - s * 0.34f, s * 0.035f, 0x0FADFF, 1f); star4(p, x, y - s * 0.38f, s * 0.07f * (0.7f + 0.3f * k), SCY, 1f); break; }
            case 180: { float sh = sin(t * 30f) * s * 0.02f * clamp(1f - frac(t * 0.7f) * 3f, 0f, 1f); p.rrect(x - s * 0.3f + sh, y - s * 0.2f, s * 0.44f, s * 0.4f, s * 0.08f, SCY, 1f); p.poly(new float[]{x + s * 0.12f + sh, y - s * 0.06f, x + s * 0.32f + sh, y - s * 0.18f, x + s * 0.32f + sh, y + s * 0.18f, x + s * 0.12f + sh, y + s * 0.06f}, SCY, 1f); p.circ(x - s * 0.08f + sh, y, s * 0.09f, 0x1C1C1E, 1f); for (int i = 0; i < 2; i++) { float k = frac(t * 1.2f + i * 0.5f); p.ring(x - s * 0.08f, y, s * (0.3f + k * 0.15f), s * 0.025f, SCY, (1f - k) * 0.6f); } break; }
            case 181: { for (int i = 2; i >= 0; i--) { float k = frac(t * 0.35f), off = i == 0 ? -k * s * 0.6f : 0f; p.rot(x, y, (i - 1) * 8f); p.rrect(x - s * 0.24f + i * s * 0.05f + off, y - s * 0.3f, s * 0.48f, s * 0.6f, s * 0.06f, i == 0 ? 0xFF453A : i == 1 ? 0xFF9F0A : 0xFFD60A, i == 0 ? 1f - k : 1f); p.back(); } break; }
            case 182: { float v = fl(1200f + t * 37f); p.rrect(x - s * 0.38f, y - s * 0.16f, s * 0.76f, s * 0.32f, s * 0.16f, SCY, 1f); for (int i = 0; i < 4; i++) { float dg = fl(v / (i == 0 ? 1000f : i == 1 ? 100f : i == 2 ? 10f : 1f)) % 10f, roll = frac(t * (i == 3 ? 37f : 3.7f)); p.rrect(x - s * 0.26f + i * s * 0.14f, y - s * 0.08f, s * 0.1f, s * 0.16f, s * 0.02f, 0x1C1C1E, 1f); p.rrect(x - s * 0.24f + i * s * 0.14f, y - s * 0.06f + (i == 3 ? roll * s * 0.04f : 0f), s * 0.06f, s * 0.1f * (0.3f + 0.07f * dg), s * 0.01f, 0xFFFFFF, 0.85f); } break; }
            case 183: { p.circ(x, y + s * 0.04f, s * 0.24f, 0xFFD5B4, 1f); p.circ(x - s * 0.08f, y, s * 0.03f, 0x1C1C1E, 1f); p.circ(x + s * 0.08f, y, s * 0.03f, 0x1C1C1E, 1f); float k = 0.5f + 0.5f * sin(t * 3f); p.poly(new float[]{x - s * 0.24f, y - s * 0.1f, x - s * 0.34f, y - s * 0.4f - k * s * 0.04f, x - s * 0.1f, y - s * 0.2f}, 0x8B5E3C, 1f); p.poly(new float[]{x + s * 0.24f, y - s * 0.1f, x + s * 0.34f, y - s * 0.4f - k * s * 0.04f, x + s * 0.1f, y - s * 0.2f}, 0x8B5E3C, 1f); p.circ(x, y + s * 0.1f, s * 0.05f, 0x1C1C1E, 1f); sparkle(p, x, y, s * 1.2f, t, 4, SCY); break; }
            case 184: { p.circ(x, y - s * 0.02f, s * 0.26f, 0xFFD5B4, 1f); p.arc(x, y - s * 0.02f, s * 0.26f, 180f, 180f, s * 0.1f, 0x5A3A22, 1f); float bl = frac(t * 0.5f) < 0.08f ? 0.2f : 1f; p.rrect(x - s * 0.11f, y - s * 0.04f, s * 0.05f, s * 0.07f * bl, s * 0.02f, 0x1C1C1E, 1f); p.rrect(x + s * 0.06f, y - s * 0.04f, s * 0.05f, s * 0.07f * bl, s * 0.02f, 0x1C1C1E, 1f); p.arc(x, y + s * 0.06f, s * 0.08f, 20f, 140f, s * 0.035f, 0x1C1C1E, 1f); p.rrect(x - s * 0.16f, y + s * 0.26f, s * 0.32f, s * 0.14f, s * 0.07f, SCB, 1f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.07f + i * s * 0.07f, y + s * 0.33f, s * 0.018f, 0xFFFFFF, 0.4f + 0.6f * abs(sin(t * 5f - i))); break; }
            case 185: { avatar(p, x - s * 0.08f, y, s * 0.26f, SCY); float k = clamp(frac(t * 0.7f) * 3f, 0f, 1f); p.circ(x + s * 0.24f, y + s * 0.2f, s * 0.13f * k, SCY, 1f); p.line(x + s * 0.18f, y + s * 0.2f, x + s * 0.3f, y + s * 0.2f, s * 0.04f, 0x1C1C1E, k); p.line(x + s * 0.24f, y + s * 0.14f, x + s * 0.24f, y + s * 0.26f, s * 0.04f, 0x1C1C1E, k); break; }
            // ---------- Discord ----------
            case 186: { float k = 0.5f + 0.5f * sin(t * 2.2f); for (int i = 0; i < 3; i++) squircle(p, x, y - s * 0.28f + i * s * 0.28f, s * 0.22f, i == 1 ? k : 1f, i == 1 ? DCB : 0x4E5058, 1f); p.rrect(x - s * 0.4f, y - s * 0.06f, s * 0.05f, s * 0.12f + k * s * 0.08f, s * 0.025f, 0xFFFFFF, 1f); p.circ(x + s * 0.1f, y + s * 0.2f, s * 0.05f, DCR, 1f); break; }
            case 187: { avatar(p, x - s * 0.04f, y, s * 0.28f, DCB); p.circ(x + s * 0.2f, y + s * 0.2f, s * 0.11f, 0x1E1F22, 1f); p.circ(x + s * 0.2f, y + s * 0.2f, s * 0.07f, DCG, 1f); float k = frac(t * 0.8f), sc = k < 0.2f ? k * 5f : 1f; p.circ(x + s * 0.22f, y - s * 0.22f, s * 0.1f * sc, DCR, 1f); break; }
            case 188: { float k = frac(t * 0.8f), sc = k < 0.2f ? 0.6f + k * 3f : 1.2f - min(0.2f, (k - 0.2f)); p.rrect(x - s * 0.36f, y - s * 0.18f, s * 0.72f, s * 0.36f, s * 0.08f, 0xFAA61A, 0.2f); p.rrect(x - s * 0.38f, y - s * 0.18f, s * 0.05f, s * 0.36f, s * 0.02f, 0xFAA61A, 1f); p.ring(x - s * 0.06f, y, s * 0.08f, s * 0.04f, 0xFFFFFF, 1f); p.arc(x - s * 0.06f, y, s * 0.17f, 0f, 300f, s * 0.045f, 0xFFFFFF, 1f); p.circ(x + s * 0.24f, y - s * 0.14f, s * 0.1f * sc, DCR, 1f); break; }
            case 189: { megaphone(p, x - s * 0.06f, y, s * 0.9f, t, DCB); for (int i = 0; i < 4; i++) { float k = frac(t * 0.9f + i / 4f), an = -0.8f + i * 0.5f; p.circ(x + cos(an) * s * (0.2f + k * 0.3f), y + sin(an) * s * (0.2f + k * 0.3f), s * 0.035f, DCR, 1f - k); } break; }
            case 190: { float sp = abs(sin(t * 5f)) * abs(sin(t * 1.3f)); p.ring(x, y, s * 0.36f, s * 0.06f, DCG, 0.4f + 0.6f * sp); avatar(p, x, y, s * 0.29f, DCB); p.circ(x + s * 0.24f, y + s * 0.24f, s * 0.1f, 0x1E1F22, 1f); p.poly(new float[]{x + s * 0.18f, y + s * 0.21f, x + s * 0.22f, y + s * 0.21f, x + s * 0.27f, y + s * 0.17f, x + s * 0.27f, y + s * 0.31f, x + s * 0.22f, y + s * 0.27f, x + s * 0.18f, y + s * 0.27f}, 0xFFFFFF, 1f); break; }
            case 191: { float k = clamp(frac(t * 0.6f) * 1.6f, 0f, 1f); p.ring(x, y, s * 0.36f * (1f - k * 0.3f), s * 0.05f, 0x4E5058, 1f - k); avatar(p, x + k * s * 0.08f, y, s * 0.28f * (1f - k * 0.3f), 0x4E5058); p.line(x + s * 0.12f, y + s * 0.3f, x + s * 0.12f + k * s * 0.24f, y + s * 0.3f, s * 0.05f, DCR, 1f); arrowHead(p, x + s * 0.16f + k * s * 0.24f, y + s * 0.3f, 0f, s * 0.07f, DCR, k); break; }
            case 192: { p.rrect(x - s * 0.4f, y + s * 0.1f, s * 0.8f, s * 0.12f, s * 0.03f, DCB, 1f); p.rrect(x - s * 0.05f, y - s * 0.32f, s * 0.1f, s * 0.2f, s * 0.05f, 0xFFFFFF, 1f); p.line(x, y - s * 0.12f, x, y + s * 0.1f, s * 0.03f, 0xFFFFFF, 1f); float sp = abs(sin(t * 4f)); p.arc(x, y - s * 0.24f, s * 0.14f, -40f, 80f, s * 0.03f, DCG, sp); p.arc(x, y - s * 0.24f, s * 0.14f, 140f, 80f, s * 0.03f, DCG, sp); for (int i = 0; i < 6; i++) p.circ(x - s * 0.32f + i * s * 0.13f, y + s * 0.32f + (i % 2) * s * 0.04f - abs(sin(t * 3f + i)) * s * 0.02f, s * 0.04f, 0x80848E, 1f); break; }
            case 193: { p.rrect(x - s * 0.38f, y - s * 0.28f, s * 0.76f, s * 0.48f, s * 0.05f, 0x2B2D31, 1f); p.rrect(x - s * 0.34f, y - s * 0.24f, s * 0.68f, s * 0.4f, s * 0.03f, DCB, 0.5f + 0.2f * sin(t * 2f)); p.rrect(x - s * 0.3f, y - s * 0.2f, s * 0.24f, s * 0.1f, s * 0.04f, DCR, 1f); p.circ(x - s * 0.25f, y - s * 0.15f, s * 0.02f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 6f)); p.rrect(x - s * 0.1f, y + s * 0.26f, s * 0.2f, s * 0.06f, s * 0.02f, 0x2B2D31, 1f); break; }
            case 194: { p.rrect(x - s * 0.34f, y - s * 0.28f, s * 0.68f, s * 0.62f, s * 0.08f, 0x2B2D31, 1f); p.rrect(x - s * 0.34f, y - s * 0.28f, s * 0.68f, s * 0.18f, s * 0.08f, DCB, 1f); float k = 0.8f + 0.2f * sin(t * 3f); tgStar(p, x, y + s * 0.1f, s * 0.15f * k, t * 0.5f, 0xFEE75C, 1f); break; }
            case 195: { float k = frac(t * 0.6f); avatar(p, x - s * 0.1f, y, s * 0.26f, DCB); p.rot(x + s * 0.24f, y + s * 0.06f, sin(k * PI * 4f) * 25f * (1f - k)); p.circ(x + s * 0.24f, y - s * 0.04f, s * 0.07f, 0xFEE75C, 1f); p.rrect(x + s * 0.2f, y - s * 0.04f, s * 0.08f, s * 0.14f, s * 0.04f, 0xFEE75C, 1f); p.back(); break; }
            case 196: { float k = frac(t * 0.8f), sc = k < 0.25f ? 0.4f + k * 3f : 1.15f - min(0.15f, (k - 0.25f) * 0.6f); p.rrect(x - s * 0.36f, y - s * 0.16f, s * 0.72f, s * 0.32f, s * 0.12f, DCB, 0.35f); p.rrectS(x - s * 0.36f, y - s * 0.16f, s * 0.72f, s * 0.32f, s * 0.12f, s * 0.03f, DCB, 1f); p.circ(x - s * 0.12f, y, s * 0.1f * sc, 0xFEE75C, 1f); p.circ(x - s * 0.15f, y - s * 0.02f, s * 0.015f * sc, 0x1C1C1E, 1f); p.circ(x - s * 0.09f, y - s * 0.02f, s * 0.015f * sc, 0x1C1C1E, 1f); p.line(x + s * 0.06f, y, x + s * 0.12f, y, s * 0.035f, 0xFFFFFF, 1f); p.line(x + s * 0.09f, y - s * 0.03f, x + s * 0.09f, y + s * 0.03f, s * 0.035f, 0xFFFFFF, k > 0.25f ? 1f : 0f); p.rrect(x + s * 0.16f, y - s * 0.06f, s * 0.08f, s * 0.12f, s * 0.02f, 0xFFFFFF, 1f); break; }
            case 197: { p.rrect(x - s * 0.36f, y - s * 0.32f, s * 0.6f, s * 0.14f, s * 0.04f, 0x4E5058, 1f); float k = clamp(frac(t * 0.5f) * 2f, 0f, 1f); p.polyline(new float[]{x - s * 0.28f, y - s * 0.18f, x - s * 0.28f, y + s * 0.18f * k, x - s * 0.16f, y + s * 0.18f * k}, s * 0.04f, 0x80848E, 1f); p.rrect(x - s * 0.12f, y + s * 0.12f * k, s * 0.48f * k, s * 0.14f, s * 0.04f, DCB, k); p.line(x - s * 0.28f, y - s * 0.04f, x - s * 0.16f, y - s * 0.04f, s * 0.04f, 0x80848E, k); break; }
            case 198: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.5f) * 3f - i * 0.5f, 0f, 1f), yy = y - s * 0.3f + i * s * 0.22f + (1f - k) * s * 0.06f; p.rrect(x - s * 0.36f, yy, s * 0.72f, s * 0.18f, s * 0.04f, 0x2B2D31, k); p.rrect(x - s * 0.32f, yy + s * 0.04f, s * 0.1f, s * 0.1f, s * 0.02f, i == 0 ? DCB : i == 1 ? DCG : DCP, k); p.line(x - s * 0.16f, yy + s * 0.09f, x + s * 0.28f, yy + s * 0.09f, s * 0.035f, 0xFFFFFF, k * 0.7f); } break; }
            case 199: { p.rot(x, y, sin(t * 2f) * 10f); p.poly(new float[]{x, y - s * 0.38f, x + s * 0.26f, y - s * 0.12f, x, y + s * 0.38f, x - s * 0.26f, y - s * 0.12f}, DCP, 1f); p.poly(new float[]{x, y - s * 0.38f, x + s * 0.08f, y - s * 0.12f, x, y + s * 0.38f, x - s * 0.08f, y - s * 0.12f}, 0xFF73C6, 1f); p.line(x - s * 0.26f, y - s * 0.12f, x + s * 0.26f, y - s * 0.12f, s * 0.025f, 0xFFFFFF, 0.6f); p.back(); sparkle(p, x, y, s * 1.2f, t, 4, 0xFFFFFF); break; }
            case 200: { float k = frac(t * 0.6f), lid = k < 0.3f ? 0f : min(1f, (k - 0.3f) * 4f); p.rrect(x - s * 0.3f, y - s * 0.04f, s * 0.6f, s * 0.38f, s * 0.05f, DCB, 1f); p.rrect(x - s * 0.05f, y - s * 0.04f, s * 0.1f, s * 0.38f, s * 0.01f, DCP, 1f); p.rot(x - s * 0.34f, y - s * 0.06f, -lid * 25f); p.rrect(x - s * 0.34f, y - s * 0.16f, s * 0.68f, s * 0.13f, s * 0.04f, DCB, 1f); p.back(); if (lid > 0.4f) { p.rot(x, y - s * 0.3f, t * 80f); p.poly(new float[]{x, y - s * 0.42f, x + s * 0.08f, y - s * 0.3f, x, y - s * 0.18f, x - s * 0.08f, y - s * 0.3f}, DCP, 1f); p.back(); } break; }
            case 201: { avatar(p, x - s * 0.14f, y - s * 0.04f, s * 0.2f, DCB); p.ring(x - s * 0.14f, y - s * 0.04f, s * 0.25f, s * 0.04f, DCG, 0.5f + 0.5f * abs(sin(t * 4f))); p.rrect(x + s * 0.04f, y + s * 0.06f, s * 0.36f, s * 0.22f, s * 0.11f, DCG, 1f); p.circ(x + s * 0.13f, y + s * 0.17f, s * 0.035f, 0xFFFFFF, 1f); p.circ(x + s * 0.3f, y + s * 0.13f, s * 0.025f, 0xFFFFFF, frac(t * 2f) < 0.5f ? 1f : 0.4f); p.circ(x + s * 0.3f, y + s * 0.21f, s * 0.025f, 0xFFFFFF, frac(t * 2f) < 0.5f ? 0.4f : 1f); break; }
            case 202: { p.rrect(x - s * 0.36f, y - s * 0.12f, s * 0.24f, s * 0.24f, s * 0.04f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.12f, y - s * 0.12f, x + s * 0.06f, y - s * 0.28f, x + s * 0.06f, y + s * 0.28f, x - s * 0.12f, y + s * 0.12f}, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) { float k = frac(t * 1.2f + i / 3f), an = -0.6f + i * 0.6f; star4(p, x + s * 0.12f + cos(an) * k * s * 0.3f, y + sin(an) * k * s * 0.3f, s * 0.06f * (1f - k), i == 1 ? 0xFEE75C : DCP, 1f - k); } break; }
            case 203: { float k = frac(t * 0.7f); for (int i = 0; i < 8; i++) { float an = i * PI / 4f + t * 0.5f; p.line(x + cos(an) * s * 0.18f, y + sin(an) * s * 0.18f, x + cos(an) * s * (0.24f + k * 0.14f), y + sin(an) * s * (0.24f + k * 0.14f), s * 0.035f, 0xFEE75C, 1f - k); } tgStar(p, x, y, s * 0.2f * (0.9f + 0.1f * sin(t * 4f)), 0f, 0xFEE75C, 1f); break; }
            case 204: { avatar(p, x - s * 0.04f, y, s * 0.28f, DCB); float k = clamp(frac(t * 0.7f) * 3f, 0f, 1f); p.circ(x + s * 0.2f, y + s * 0.2f, s * 0.12f, 0x1E1F22, 1f); p.circ(x + s * 0.2f, y + s * 0.2f, s * 0.08f * k, DCG, 1f); p.ring(x + s * 0.2f, y + s * 0.2f, s * (0.08f + frac(t) * 0.12f), s * 0.02f, DCG, 1f - frac(t)); break; }
            case 205: { p.rot(x, y, -15f + sin(t * 2f) * 5f); p.rrect(x - s * 0.32f, y - s * 0.14f, s * 0.64f, s * 0.28f, s * 0.14f, 0xE67E22, 1f); p.circ(x - s * 0.18f, y, s * 0.06f, 0xFFFFFF, 1f); p.line(x - s * 0.06f, y, x + s * 0.2f, y, s * 0.05f, 0xFFFFFF, 0.9f); p.back(); sparkle(p, x, y, s, t, 3, 0xE67E22); break; }
            case 206: { float sh = sin(t * 18f) * 6f * clamp(1f - frac(t * 0.7f) * 2.5f, 0f, 1f); avatar(p, x, y, s * 0.24f, DCB); for (int i = 0; i < 2; i++) { float k = frac(t * 1.1f + i * 0.5f); p.ring(x, y, s * (0.26f + k * 0.16f), s * 0.035f, DCG, 1f - k); } p.rot(x + s * 0.26f, y - s * 0.26f, sh); p.circ(x + s * 0.26f, y - s * 0.26f, s * 0.11f, DCG, 1f); p.rrect(x + s * 0.2f, y - s * 0.28f, s * 0.12f, s * 0.05f, s * 0.025f, 0xFFFFFF, 1f); p.back(); break; }
            // ---------- Telegram ----------
            case 207: { cloud(p, x - s * 0.04f, y - s * 0.02f, s * 0.86f, TGB, 1f); float k = frac(t * 0.6f); p.line(x - s * 0.24f, y, x - s * 0.24f + s * 0.4f * clamp(k * 2f, 0f, 1f), y, s * 0.05f, 0xFFFFFF, 1f); p.polyline(new float[]{x + s * 0.14f, y + s * 0.18f, x + s * 0.2f, y + s * 0.24f, x + s * 0.3f, y + s * 0.12f}, s * 0.04f, 0xFFFFFF, k > 0.5f ? 1f : 0.3f); break; }
            case 208: { p.rrect(x - s * 0.24f, y - s * 0.04f, s * 0.48f, s * 0.38f, s * 0.07f, 0x30D158, 1f); p.arc(x, y - s * 0.06f, s * 0.15f, 180f, 180f, s * 0.07f, 0x30D158, 1f); p.line(x - s * 0.15f, y - s * 0.06f, x - s * 0.15f, y, s * 0.07f, 0x30D158, 1f); p.line(x + s * 0.15f, y - s * 0.06f, x + s * 0.15f, y, s * 0.07f, 0x30D158, 1f); clockF(p, x, y + s * 0.15f, s * 0.1f, t, t * 6f, 0xFFFFFF); break; }
            case 209: { float k = frac(t * 0.25f); p.circ(x, y + s * 0.06f, s * 0.28f, 0x3A3A3C, 1f); p.arc(x, y + s * 0.06f, s * 0.14f, -90f, 360f * (1f - k), s * 0.28f, TGB, 0.95f); p.ring(x, y + s * 0.06f, s * 0.28f, s * 0.035f, 0xFFFFFF, 0.8f); flame(p, x, y - s * 0.3f, s * 0.26f, t, 0xFF6A00, 0xFFD60A, 1f); break; }
            case 210: { megaphone(p, x - s * 0.1f, y - s * 0.06f, s * 0.75f, t, TGB); p.rrect(x - s * 0.04f, y + s * 0.2f, s * 0.42f, s * 0.16f, s * 0.08f, 0x3A3A3C, 1f); p.ring(x + s * 0.06f, y + s * 0.28f, s * 0.04f, s * 0.025f, 0xFFFFFF, 1f); p.circ(x + s * 0.06f, y + s * 0.28f, s * 0.015f, 0xFFFFFF, 1f); float v = fl(t * 7f) % 10f; p.line(x + s * 0.16f, y + s * 0.28f, x + s * 0.2f + s * 0.012f * v, y + s * 0.28f, s * 0.04f, 0xFFFFFF, 0.8f); break; }
            case 211: { p.circ(x, y, s * 0.38f, TGB, 0.25f); for (int i = 0; i < 2; i++) { float k = frac(t * 0.8f + i * 0.5f); p.ring(x, y, s * (0.38f + k * 0.08f), s * 0.03f, TGB, 1f - k); } waveBars(p, x, y, s * 0.46f, s * 0.42f, 5, t, 6f, 0xFFFFFF); break; }
            case 212: { p.circ(x, y, s * 0.34f, 0x6D8EA6, 1f); avatar(p, x, y, s * 0.28f, 0x6D8EA6); p.arcG(x, y, s * 0.38f, -90f, 360f * frac(t * 0.3f), s * 0.055f, new int[]{0x2AABEE, 0x5AC8FA, 0x7B61FF}, t * 90f, 1f); p.circ(x + cos(-PI / 2f + frac(t * 0.3f) * 2f * PI) * s * 0.38f, y + sin(-PI / 2f + frac(t * 0.3f) * 2f * PI) * s * 0.38f, s * 0.04f, 0xFFFFFF, 1f); break; }
            case 213: { p.rrect(x - s * 0.4f, y - s * 0.16f, s * 0.8f, s * 0.32f, s * 0.16f, TGB, 1f); p.circ(x - s * 0.26f, y, s * 0.1f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.29f, y - s * 0.05f, x - s * 0.21f, y, x - s * 0.29f, y + s * 0.05f}, TGB, 1f); float pl = frac(t * 0.35f); for (int i = 0; i < 9; i++) { float bx = x - s * 0.1f + i * s * 0.055f, hh = s * (0.03f + 0.09f * abs(sin(i * 1.7f + 0.5f))); p.line(bx, y - hh, bx, y + hh, s * 0.03f, 0xFFFFFF, i / 9f < pl ? 1f : 0.45f); } break; }
            case 214: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.4f) * 2f, 0f, 1f), w = s * (i == 0 ? 0.6f : i == 1 ? 0.35f : 0.2f) * k, yy = y - s * 0.24f + i * s * 0.22f; p.rrect(x - s * 0.36f, yy, s * 0.72f, s * 0.14f, s * 0.07f, 0x3A3A3C, 1f); p.rrect(x - s * 0.36f, yy, max(s * 0.14f, w), s * 0.14f, s * 0.07f, i == 0 ? TGB : 0x6D8EA6, 1f); } break; }
            case 215: { float k = frac(t * 0.5f); p.rrect(x - s * 0.36f, y - s * 0.3f, s * 0.72f, s * 0.24f, s * 0.12f, k > 0.4f ? 0x30D158 : 0x3A3A3C, 1f); p.rrect(x - s * 0.36f, y + s * 0.04f, s * 0.72f, s * 0.24f, s * 0.12f, k > 0.4f ? 0xFF453A : 0x3A3A3C, k > 0.4f ? 0.6f : 1f); if (k > 0.4f) { p.polyline(new float[]{x - s * 0.24f, y - s * 0.18f, x - s * 0.18f, y - s * 0.12f, x - s * 0.08f, y - s * 0.24f}, s * 0.04f, 0xFFFFFF, 1f); if (k > 0.55f) sparkle(p, x + s * 0.2f, y - s * 0.18f, s * 0.6f, t, 3, 0xFFD60A); } break; }
            case 216: { p.glow(x, y, s * 0.45f, TGS, 0.35f + 0.15f * sin(t * 3f)); tgStar(p, x, y, s * 0.32f, sin(t * 1.5f) * 0.3f, TGS, 1f); tgStar(p, x - s * 0.06f, y - s * 0.06f, s * 0.12f, 0f, 0xFFF1C1, 0.6f); sparkle(p, x, y, s * 1.2f, t, 4, 0xFFF1C1); break; }
            case 217: { float k = frac(t * 0.5f), lid = k < 0.3f ? 0f : min(1f, (k - 0.3f) * 4f); p.rrect(x - s * 0.3f, y - s * 0.02f, s * 0.6f, s * 0.36f, s * 0.05f, TGB, 1f); p.rrect(x - s * 0.05f, y - s * 0.02f, s * 0.1f, s * 0.36f, s * 0.01f, TGS, 1f); p.rrect(x - s * 0.34f, y - s * 0.14f - lid * s * 0.1f, s * 0.68f, s * 0.13f, s * 0.04f, TGB, 1f); if (lid > 0.2f) { tgStar(p, x, y - s * 0.3f - lid * s * 0.08f, s * 0.12f * lid, t * 2f, TGS, 1f); sparkle(p, x, y - s * 0.25f, s * 0.9f, t, 4, TGS); } break; }
            case 218: { gradRing(p, x, y, s * 0.36f, s * 0.065f, t, new int[]{0x2AABEE, 0x4CD964, 0x5AC8FA}); avatar(p, x, y, s * 0.27f, 0x6D8EA6); break; }
            case 219: { gradRing(p, x, y, s * 0.36f, s * 0.065f, t, new int[]{0xFF453A, 0xFF9F0A, 0xFF375F, 0xFFD60A}); avatar(p, x, y, s * 0.27f, 0x6D8EA6); float k = 0.85f + 0.15f * abs(sin(t * 3f)); p.rrect(x - s * 0.16f * k, y + s * 0.26f, s * 0.32f * k, s * 0.13f, s * 0.04f, 0xFF453A, 1f); p.circ(x - s * 0.08f, y + s * 0.325f, s * 0.025f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 6f)); break; }
            case 220: { float k = frac(t * 0.6f); paperPlane(p, x - s * 0.06f, y, s * 0.6f, -20f + sin(t * 2f) * 4f, TGB, 1f); p.circ(x + s * 0.22f, y + s * 0.2f, s * 0.14f, 0x1C1C1E, 1f); clockF(p, x + s * 0.22f, y + s * 0.2f, s * 0.11f, t * 0.5f, t * 4f, 0xFFFFFF); p.ring(x + s * 0.22f, y + s * 0.2f, s * (0.14f + k * 0.08f), s * 0.02f, TGB, 1f - k); break; }
            case 221: { float sh = sin(t * 18f) * 8f * clamp(1f - frac(t * 0.6f) * 2.5f, 0f, 1f); p.rot(x, y - s * 0.3f, sh); bell(p, x, y, s * 0.8f, TGB, 1f); p.back(); p.circ(x + s * 0.24f, y - s * 0.22f, s * 0.11f, 0xFFFFFF, 1f); clockF(p, x + s * 0.24f, y - s * 0.22f, s * 0.08f, 1f, t * 3f, TGB); break; }
            case 222: { p.rrect(x - s * 0.28f, y - s * 0.2f, s * 0.56f, s * 0.44f, s * 0.12f, TGB, 1f); p.line(x, y - s * 0.2f, x, y - s * 0.32f, s * 0.04f, TGB, 1f); p.circ(x, y - s * 0.34f, s * 0.05f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 5f)); float bl = frac(t * 0.4f) < 0.08f ? 0.15f : 1f; p.rrect(x - s * 0.15f, y - s * 0.06f, s * 0.08f, s * 0.12f * bl, s * 0.04f, 0xFFFFFF, 1f); p.rrect(x + s * 0.07f, y - s * 0.06f, s * 0.08f, s * 0.12f * bl, s * 0.04f, 0xFFFFFF, 1f); p.rrect(x - s * 0.36f, y - s * 0.04f, s * 0.08f, s * 0.12f, s * 0.03f, TGB, 1f); p.rrect(x + s * 0.28f, y - s * 0.04f, s * 0.08f, s * 0.12f, s * 0.03f, TGB, 1f); break; }
            case 223: { p.rrect(x - s * 0.3f, y - s * 0.38f, s * 0.6f, s * 0.76f, s * 0.08f, 0x2C2C2E, 1f); for (int i = 0; i < 4; i++) { float k = clamp(frac(t * 0.5f) * 3f - i * 0.25f, 0f, 1f), cx = x - s * 0.12f + (i % 2) * s * 0.24f, cy = y - s * 0.14f + fl(i / 2f) * s * 0.26f; squircle(p, cx, cy, s * 0.18f * k, 0.3f, i == 0 ? TGB : i == 1 ? 0x30D158 : i == 2 ? 0xFF9F0A : 0xBF5AF2, 1f); } break; }
            case 224: { float k = frac(t * 0.7f); bolt(p, x, y, s * 0.6f, TGB, 1f); for (int i = 0; i < 3; i++) { float yy = y + s * 0.3f - frac(k + i / 3f) * s * 0.6f; p.line(x - s * 0.3f, yy, x - s * 0.3f, yy + s * 0.1f, s * 0.04f, TGB, sin(frac(k + i / 3f) * PI)); p.line(x + s * 0.3f, yy, x + s * 0.3f, yy + s * 0.1f, s * 0.04f, TGB, sin(frac(k + i / 3f) * PI)); } break; }
            case 225: { p.glow(x, y, s * 0.45f, 0xAF52DE, 0.4f); p.rot(x, y, t * 30f); tgStar(p, x, y, s * 0.34f, 0f, 0x8E44F5, 1f); p.back(); tgStar(p, x, y, s * 0.16f, -t * 0.5f, 0xFFFFFF, 0.9f); break; }
            case 226: { float k = 0.5f + 0.5f * sin(t * 2.5f); p.poly(new float[]{x - s * 0.22f, y - s * 0.34f, x + s * 0.22f, y - s * 0.34f, x + s * 0.22f, y + s * 0.34f, x, y + s * 0.18f + k * s * 0.04f, x - s * 0.22f, y + s * 0.34f}, TGB, 1f); tgStar(p, x, y - s * 0.08f, s * 0.1f, t, 0xFFFFFF, 0.8f); break; }
            case 227: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.45f) * 3f - i * 0.4f, 0f, 1f), yy = y - s * 0.26f + i * s * 0.26f; p.circ(x - s * 0.28f, yy, s * 0.08f, i == 0 ? TGB : i == 1 ? 0x30D158 : 0xFF9F0A, 1f); p.line(x - s * 0.31f, yy, x - s * 0.25f, yy, s * 0.02f, 0xFFFFFF, 1f); p.line(x - s * 0.14f, yy, x - s * 0.14f + s * 0.48f * k, yy, s * 0.06f, 0xFFFFFF, 0.85f); } break; }
            case 228: { float k = frac(t * 0.5f), peel = k < 0.5f ? k * 2f : 1f; p.rot(x, y, sin(t * 2f) * 6f); p.circ(x, y, s * 0.32f, 0xFFD60A, 1f); p.circ(x - s * 0.1f, y - s * 0.06f, s * 0.04f, 0x1C1C1E, 1f); p.circ(x + s * 0.1f, y - s * 0.06f, s * 0.04f, 0x1C1C1E, 1f); p.arc(x, y + s * 0.02f, s * 0.14f, 20f, 140f, s * 0.04f, 0x1C1C1E, 1f); p.poly(new float[]{x + s * 0.32f, y + s * 0.02f, x + s * 0.12f + s * 0.06f * peel, y + s * 0.26f - s * 0.06f * peel, x + s * 0.32f - s * 0.12f * peel, y + s * 0.22f - s * 0.18f * peel}, 0xFFFFFF, 0.95f); p.back(); break; }
            case 229: { float k = frac(t * 0.7f); bubble(p, x - s * 0.06f, y + s * 0.06f, s * 0.66f, s * 0.38f, TGB, 1f); for (int i = 0; i < 6; i++) { float an = -PI / 2f + (i - 2.5f) * 0.4f; heart(p, x + s * 0.2f + cos(an) * k * s * 0.3f, y - s * 0.14f + sin(an) * k * s * 0.3f, s * 0.08f * (1f - k), i % 2 == 0 ? 0xFF375F : 0xFF9F0A, 1f - k); } heart(p, x + s * 0.2f, y - s * 0.14f, s * 0.16f, 0xFF375F, 1f); break; }
            case 230: { float k = frac(t * 0.6f); p.ring(x, y + s * 0.08f, s * (0.1f + k * 0.28f), s * 0.03f, TGB, 1f - k); p.circ(x, y + s * 0.08f, s * 0.13f, TGB, 1f); float an = t * 1.5f; p.poly(new float[]{x + cos(an) * s * 0.08f, y + s * 0.08f + sin(an) * s * 0.08f, x + cos(an + 2.5f) * s * 0.06f, y + s * 0.08f + sin(an + 2.5f) * s * 0.06f, x + cos(an + 3.78f) * s * 0.06f, y + s * 0.08f + sin(an + 3.78f) * s * 0.06f}, 0xFFFFFF, 1f); p.rrect(x - s * 0.14f, y - s * 0.36f, s * 0.28f, s * 0.12f, s * 0.06f, 0xFF453A, 1f); p.circ(x - s * 0.08f, y - s * 0.3f, s * 0.025f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 6f)); break; }
            case 231: { float k = frac(t * 0.45f), yy = y + s * 0.2f - k * s * 0.5f; p.line(x - s * 0.4f, y + s * 0.32f, x + s * 0.4f, y + s * 0.32f, s * 0.03f, 0xFFFFFF, 0.4f); paperPlane(p, x - s * 0.2f + k * s * 0.4f, yy, s * 0.55f, -30f, TGB, sin(k * PI) * 1.4f); sparkle(p, x, y, s, t, 3, 0xFFFFFF); break; }
            // ---------- Messenger ----------
            case 232: { float k = frac(t * 0.6f); bubble(p, x - s * 0.04f, y - s * 0.04f, s * 0.74f, s * 0.48f, k < 0.5f ? MSV : MSB, 1f); p.line(x - s * 0.24f, y - s * 0.1f, x - s * 0.24f + s * 0.4f * clamp(k * 2.2f, 0f, 1f), y - s * 0.1f, s * 0.05f, 0xFFFFFF, 1f); p.line(x - s * 0.24f, y + s * 0.03f, x - s * 0.24f + s * 0.26f * clamp(k * 2.2f - 0.8f, 0f, 1f), y + s * 0.03f, s * 0.05f, 0xFFFFFF, 1f); p.polyline(new float[]{x + s * 0.18f, y + s * 0.26f, x + s * 0.23f, y + s * 0.31f, x + s * 0.33f, y + s * 0.2f}, s * 0.04f, 0xFFFFFF, k > 0.6f ? 1f : 0.3f); break; }
            case 233: { float k = frac(t * 0.6f); for (int i = 0; i < 3; i++) { float kk = frac(k + i / 3f); p.rrect(x - s * 0.2f, y + s * 0.2f - kk * s * 0.5f, s * 0.4f, s * 0.12f, s * 0.06f, MSV, (1f - kk) * 0.9f); } arrowHead(p, x, y + s * 0.38f - abs(sin(t * 3f)) * s * 0.05f, -PI / 2f, s * 0.1f, 0xFFFFFF, 0.8f); break; }
            case 234: { bubble(p, x - s * 0.06f, y + s * 0.04f, s * 0.66f, s * 0.38f, MSB, 1f); float k = frac(t * 0.7f), hop = k < 0.4f ? sin(k / 0.4f * PI) * s * 0.18f : 0f; p.circ(x + s * 0.24f, y - s * 0.2f - hop, s * 0.11f, 0xFFD60A, 1f); p.circ(x + s * 0.21f, y - s * 0.22f - hop, s * 0.015f, 0x1C1C1E, 1f); p.circ(x + s * 0.27f, y - s * 0.22f - hop, s * 0.015f, 0x1C1C1E, 1f); p.arc(x + s * 0.24f, y - s * 0.19f - hop, s * 0.05f, 20f, 140f, s * 0.02f, 0x1C1C1E, 1f); break; }
            case 235: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.4f) * 2f, 0f, 1f), w = s * (i == 0 ? 0.5f : i == 1 ? 0.3f : 0.15f) * k + s * 0.06f, yy = y - s * 0.26f + i * s * 0.22f; p.rrect(x - s * 0.3f, yy, w, s * 0.14f, s * 0.07f, i == 0 ? MSV : MSB, 1f); p.circ(x - s * 0.38f, yy + s * 0.07f, s * 0.04f, 0xFFFFFF, i == 0 ? 1f : 0.4f); } break; }
            case 236: { p.rrect(x - s * 0.32f, y - s * 0.26f, s * 0.64f, s * 0.56f, s * 0.08f, 0xFFFFFF, 1f); p.rrect(x - s * 0.32f, y - s * 0.26f, s * 0.64f, s * 0.16f, s * 0.08f, MSV, 1f); pin(p, x, y + s * 0.08f, s * 0.4f, t); break; }
            case 237: { float an = t * 1.2f; p.circ(x, y, s * 0.36f, 0x86C5DA, 0.4f); for (int i = 0; i < 2; i++) { float k = frac(t * 0.8f + i * 0.5f); p.ring(x, y, s * (0.1f + k * 0.3f), s * 0.03f, MSB, 1f - k); } p.rot(x, y, an * 57.3f); p.poly(new float[]{x, y - s * 0.16f, x + s * 0.11f, y + s * 0.12f, x, y + s * 0.05f, x - s * 0.11f, y + s * 0.12f}, MSB, 1f); p.back(); break; }
            case 238: { for (int i = 0; i < 4; i++) { float lit = abs(sin(t * 2f + i * 1.3f)); p.rrect(x - s * 0.38f + (i % 2) * s * 0.4f, y - s * 0.3f + fl(i / 2f) * s * 0.32f, s * 0.36f, s * 0.28f, s * 0.05f, i % 2 == 0 ? MSV : MSB, 0.5f + 0.5f * lit); avatar(p, x - s * 0.2f + (i % 2) * s * 0.4f, y - s * 0.16f + fl(i / 2f) * s * 0.32f, s * 0.08f, 0xFFFFFF); } break; }
            case 239: { p.rrect(x - s * 0.4f, y - s * 0.32f, s * 0.8f, s * 0.44f, s * 0.05f, 0x2C2C2E, 1f); p.poly(new float[]{x - s * 0.06f, y - s * 0.18f, x + s * 0.1f, y - s * 0.1f, x - s * 0.06f, y - s * 0.02f}, 0xFFFFFF, 1f); for (int i = 0; i < 2; i++) { float b = abs(sin(t * 3f + i * 1.5f)) * s * 0.04f; avatar(p, x - s * 0.14f + i * s * 0.28f, y + s * 0.26f - b, s * 0.1f, i == 0 ? MSV : MSB); } float k = frac(t * 0.8f); heart(p, x + s * 0.2f, y + s * 0.06f - k * s * 0.2f, s * 0.08f, 0xFF375F, 1f - k); break; }
            case 240: { p.rrect(x - s * 0.38f, y - s * 0.14f, s * 0.6f, s * 0.28f, s * 0.06f, MSB, 1f); float k = clamp(frac(t * 0.5f) * 2f, 0f, 1f); p.line(x - s * 0.3f, y, x - s * 0.3f + s * 0.4f * k, y, s * 0.05f, 0xFFFFFF, 1f); p.rot(x + s * 0.28f, y, -40f + sin(t * 6f) * 8f * (1f - k)); p.rrect(x + s * 0.26f, y - s * 0.3f, s * 0.06f, s * 0.3f, s * 0.02f, 0xFFD60A, 1f); p.poly(new float[]{x + s * 0.26f, y, x + s * 0.32f, y, x + s * 0.29f, y + s * 0.06f}, 0xFFD5B4, 1f); p.back(); break; }
            case 241: { float an = t * 1.2f; for (int i = 0; i < 6; i++) { float a2 = an + i * PI / 3f; p.circ(x + cos(a2) * s * 0.2f, y + sin(a2) * s * 0.2f, s * 0.12f, i % 3 == 0 ? MSV : i % 3 == 1 ? MSB : 0xFF375F, 0.9f); } p.circ(x, y, s * 0.12f, 0xFFFFFF, 1f); break; }
            case 242: { bubble(p, x - s * 0.06f, y - s * 0.04f, s * 0.7f, s * 0.46f, MSV, 1f); float k = 0.9f + 0.1f * sin(t * 3f); p.poly(new float[]{x + s * 0.2f, y - s * 0.02f, x + s * 0.38f * k, y + s * 0.04f, x + s * 0.36f * k, y + s * 0.24f, x + s * 0.28f, y + s * 0.34f, x + s * 0.2f, y + s * 0.24f, x + s * 0.18f, y + s * 0.04f}, 0x30D158, 1f); p.rrect(x + s * 0.22f, y + s * 0.12f, s * 0.12f, s * 0.1f, s * 0.02f, 0xFFFFFF, 1f); p.arc(x + s * 0.28f, y + s * 0.12f, s * 0.04f, 180f, 180f, s * 0.02f, 0xFFFFFF, 1f); break; }
            case 243: { float k = frac(t * 0.6f), fl3 = k < 0.1f ? 1f - k * 10f : 0f; bubble(p, x, y, s * 0.72f, s * 0.48f, MSV, 0.6f); for (int i = 0; i < 4; i++) { float sx = i % 2 == 0 ? -1f : 1f, sy = i < 2 ? -1f : 1f, cx = x + sx * s * 0.38f, cy = y + sy * s * 0.3f; p.line(cx, cy, cx - sx * s * 0.12f, cy, s * 0.05f, 0xFFFFFF, 1f); p.line(cx, cy, cx, cy - sy * s * 0.1f, s * 0.05f, 0xFFFFFF, 1f); } p.rrect(x - s * 0.36f, y - s * 0.24f, s * 0.72f, s * 0.48f, s * 0.1f, 0xFFFFFF, fl3); break; }
            case 244: { avatar(p, x, y + s * 0.16f, s * 0.22f, 0x8E8E93); float b = sin(t * 2.2f) * s * 0.03f; p.rrect(x - s * 0.32f, y - s * 0.38f + b, s * 0.64f, s * 0.22f, s * 0.11f, MSB, 1f); p.circ(x - s * 0.02f, y - s * 0.12f + b, s * 0.035f, MSB, 1f); p.line(x - s * 0.2f, y - s * 0.27f + b, x + s * 0.18f * (0.4f + 0.6f * clamp(frac(t * 0.5f) * 2f, 0f, 1f)), y - s * 0.27f + b, s * 0.04f, 0xFFFFFF, 0.9f); break; }
            case 245: { bubble(p, x, y - s * 0.02f, s * 0.78f, s * 0.5f, MSV, 1f); p.rrect(x - s * 0.2f, y - s * 0.11f, s * 0.4f, s * 0.18f, s * 0.09f, 0xFFFFFF, 1f); p.line(x - s * 0.14f, y - s * 0.02f, x - s * 0.06f, y - s * 0.02f, s * 0.03f, MSV, 1f); p.line(x - s * 0.1f, y - s * 0.06f, x - s * 0.1f, y + s * 0.02f, s * 0.03f, MSV, 1f); p.circ(x + s * 0.1f, y - s * 0.04f, s * 0.025f, frac(t * 1.5f) < 0.5f ? 0xFF453A : MSB, 1f); p.circ(x + s * 0.14f, y, s * 0.025f, frac(t * 1.5f) < 0.5f ? MSB : 0xFF453A, 1f); break; }
            case 246: { bubble(p, x, y - s * 0.02f, s * 0.76f, s * 0.48f, MSB, 1f); float k = frac(t * 0.8f); coin(p, x, y - s * 0.04f - (k < 0.4f ? sin(k / 0.4f * PI) * s * 0.12f : 0f), s * 0.14f, t * 5f, 0xFFD60A, 1f); break; }
            case 247: { p.rrect(x - s * 0.4f, y - s * 0.16f, s * 0.8f, s * 0.32f, s * 0.16f, MSV, 1f); p.circ(x - s * 0.26f, y, s * 0.09f, 0xFFFFFF, 1f); p.rrect(x - s * 0.29f, y - s * 0.04f, s * 0.025f, s * 0.08f, s * 0.01f, MSV, 1f); p.rrect(x - s * 0.24f, y - s * 0.04f, s * 0.025f, s * 0.08f, s * 0.01f, MSV, 1f); waveBars(p, x + s * 0.1f, y, s * 0.46f, s * 0.2f, 7, t, 6f, 0xFFFFFF); break; }
            case 248: { bubble(p, x - s * 0.06f, y - s * 0.08f, s * 0.66f, s * 0.38f, MSB, 1f); for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.5f) * 3f - i * 0.4f, 0f, 1f); avatar(p, x + s * 0.06f + i * s * 0.12f, y + s * 0.3f - (1f - k) * s * 0.1f, s * 0.06f * k, i == 0 ? MSV : i == 1 ? 0xFF9F0A : 0x30D158); } break; }
            // ---------- WhatsApp (the features themselves, no logo) ----------
            case 249: { float k = frac(t * 0.6f); bubble(p, x - s * 0.04f, y - s * 0.04f, s * 0.74f, s * 0.48f, WAG, 1f); p.line(x - s * 0.24f, y - s * 0.1f, x - s * 0.24f + s * 0.4f * clamp(k * 2.2f, 0f, 1f), y - s * 0.1f, s * 0.05f, 0xFFFFFF, 1f); p.line(x - s * 0.24f, y + s * 0.03f, x - s * 0.24f + s * 0.24f * clamp(k * 2.2f - 0.8f, 0f, 1f), y + s * 0.03f, s * 0.05f, 0xFFFFFF, 1f); waTicks(p, x + s * 0.22f, y + s * 0.3f, s * 0.5f, k > 0.6f ? WAB : 0xFFFFFF, k > 0.45f ? 1f : 0.3f); break; }
            case 250: { bubble(p, x, y - s * 0.12f, s * 0.6f, s * 0.34f, WAG, 1f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.14f + i * s * 0.14f, y - s * 0.12f - abs(sin(t * 6f - i * 0.6f)) * s * 0.05f, s * 0.045f, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) { float b = sin(t * 2.4f + i * 1.3f) * s * 0.02f; avatar(p, x - s * 0.24f + i * s * 0.24f, y + s * 0.28f + b, s * 0.11f, i == 1 ? WAD : 0x8E8E93); } break; }
            case 251: { p.rrect(x - s * 0.42f, y - s * 0.16f, s * 0.84f, s * 0.32f, s * 0.16f, WAD, 1f); p.poly(new float[]{x - s * 0.33f, y - s * 0.08f, x - s * 0.2f, y, x - s * 0.33f, y + s * 0.08f}, 0xFFFFFF, 1f); waveBars(p, x + s * 0.04f, y, s * 0.36f, s * 0.2f, 7, t, 6f, 0xFFFFFF); float k = 0.5f + 0.5f * sin(t * 4f); p.circ(x + s * 0.32f, y, s * 0.06f, WAB, 0.6f + 0.4f * k); break; }
            case 252: { float k = clamp(frac(t * 0.5f) * 3f, 0f, 1f); p.rrect(x - s * 0.36f, y - s * 0.3f, s * 0.72f, s * 0.6f, s * 0.08f, WAD, 1f); p.circ(x + s * 0.16f, y - s * 0.12f, s * 0.08f, 0xFFD60A, k); p.poly(new float[]{x - s * 0.36f, y + s * 0.3f, x - s * 0.1f, y - s * 0.02f * k, x + s * 0.08f, y + s * 0.16f, x + s * 0.2f, y + s * 0.06f, x + s * 0.36f, y + s * 0.3f}, WAG, 1f); waTicks(p, x + s * 0.26f, y + s * 0.4f, s * 0.36f, WAB, k); break; }
            case 253: { p.rrect(x - s * 0.38f, y - s * 0.26f, s * 0.76f, s * 0.52f, s * 0.08f, WAT, 1f); float k = 0.9f + 0.1f * sin(t * 4f); p.circ(x, y, s * 0.15f * k, 0xFFFFFF, 0.9f); p.poly(new float[]{x - s * 0.04f, y - s * 0.07f, x + s * 0.07f, y, x - s * 0.04f, y + s * 0.07f}, WAT, 1f); p.rrect(x - s * 0.3f, y + s * 0.18f, s * 0.6f * frac(t * 0.3f) + s * 0.01f, s * 0.03f, s * 0.015f, WAG, 1f); break; }
            case 254: { p.circ(x, y, s * 0.3f, WAT, 1f); avatar(p, x, y, s * 0.22f, 0x8E8E93); p.arc(x, y, s * 0.36f, -90f, 360f * frac(t * 0.35f), s * 0.05f, WAG, 1f); break; }
            case 255: { float b = sin(t * 2f) * s * 0.02f; p.poly(new float[]{x - s * 0.24f, y - s * 0.36f + b, x + s * 0.1f, y - s * 0.36f + b, x + s * 0.26f, y - s * 0.2f + b, x + s * 0.26f, y + s * 0.36f + b, x - s * 0.24f, y + s * 0.36f + b}, 0xFFFFFF, 1f); p.poly(new float[]{x + s * 0.1f, y - s * 0.36f + b, x + s * 0.1f, y - s * 0.2f + b, x + s * 0.26f, y - s * 0.2f + b}, 0xC7C7CC, 1f); for (int i = 0; i < 3; i++) p.line(x - s * 0.14f, y - s * 0.08f + i * s * 0.11f + b, x + s * 0.16f - (i == 2 ? s * 0.12f : 0f), y - s * 0.08f + i * s * 0.11f + b, s * 0.035f, 0x8E8E93, 1f); p.rrect(x - s * 0.3f, y + s * 0.2f + b, s * 0.3f, s * 0.12f, s * 0.03f, WAR, 1f); break; }
            case 256: { float k = 0.5f + 0.5f * sin(t * 2.5f), r = s * 0.3f, m = 0.25f + 0.3f * k; p.rot(x, y, sin(t * 1.6f) * 6f); p.rrect(x - r, y - r, r * 2f, r * 2f, r * 0.5f, 0xFFFFFF, 1f); p.circ(x - s * 0.1f, y - s * 0.06f, s * 0.035f, 0x1C1C1E, 1f); p.circ(x + s * 0.1f, y - s * 0.06f, s * 0.035f, 0x1C1C1E, 1f); p.arc(x, y + s * 0.02f, s * 0.12f, 20f, 140f, s * 0.035f, 0x1C1C1E, 1f); p.poly(new float[]{x + r, y + r * m, x + r * m, y + r, x + r * m, y + r * m}, WAL, 1f); p.back(); break; }
            case 257: { p.rrect(x - s * 0.4f, y - s * 0.3f, s * 0.8f, s * 0.6f, s * 0.08f, 0xDCE8D2, 1f); p.line(x - s * 0.4f, y + s * 0.1f, x + s * 0.4f, y - s * 0.08f, s * 0.05f, 0xFFFFFF, 0.9f); p.line(x - s * 0.1f, y - s * 0.3f, x + s * 0.06f, y + s * 0.3f, s * 0.05f, 0xFFFFFF, 0.9f); pin(p, x, y, s * 0.8f, t); break; }
            case 258: { for (int i = 0; i < 3; i++) { float k = frac(t * 0.7f + i / 3f); p.ring(x, y, s * (0.12f + k * 0.3f), s * 0.03f, WAG, 1f - k); } p.circ(x, y, s * 0.15f, WAG, 1f); avatar(p, x, y, s * 0.12f, WAD); break; }
            case 259: { float k = clamp(frac(t * 0.5f) * 2.5f, 0f, 1f); p.rrect(x - s * 0.38f, y - s * 0.24f, s * 0.76f, s * 0.48f, s * 0.08f, WAD, 1f); avatar(p, x - s * 0.18f, y - s * 0.02f, s * 0.13f, 0x8E8E93); p.line(x, y - s * 0.07f, x + s * 0.02f + s * 0.24f * k, y - s * 0.07f, s * 0.045f, 0xFFFFFF, 1f); p.line(x, y + s * 0.06f, x + s * 0.02f + s * 0.16f * k, y + s * 0.06f, s * 0.035f, 0xFFFFFF, 0.7f); break; }
            case 260: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.4f) * 2.5f - i * 0.3f, 0f, 1f), yy = y - s * 0.22f + i * s * 0.22f, w = s * (i == 0 ? 0.5f : i == 1 ? 0.3f : 0.18f) * k; p.ring(x - s * 0.32f, yy, s * 0.06f, s * 0.025f, WAG, 1f); if (i == 0) p.circ(x - s * 0.32f, yy, s * 0.035f, WAG, k); p.rrect(x - s * 0.2f, yy - s * 0.04f, s * 0.54f, s * 0.08f, s * 0.04f, 0x3A3A3C, 1f); p.rrect(x - s * 0.2f, yy - s * 0.04f, w + s * 0.02f, s * 0.08f, s * 0.04f, WAG, 1f); } break; }
            case 261: { bubble(p, x - s * 0.06f, y - s * 0.04f, s * 0.66f, s * 0.4f, WAD, 1f); p.line(x - s * 0.26f, y - s * 0.08f, x + s * 0.1f, y - s * 0.08f, s * 0.045f, 0xFFFFFF, 0.8f); p.line(x - s * 0.26f, y + s * 0.04f, x - s * 0.02f, y + s * 0.04f, s * 0.045f, 0xFFFFFF, 0.8f); float k = frac(t * 0.8f), sc = k < 0.2f ? k * 6f : 1.2f - min(0.2f, k - 0.2f); p.circ(x + s * 0.26f, y + s * 0.22f, s * 0.13f, 0xFFFFFF, 1f); heart(p, x + s * 0.26f, y + s * 0.23f, s * 0.16f * sc, 0xFF375F, 1f); break; }
            case 262: { bubble(p, x, y, s * 0.76f, s * 0.54f, WAD, 1f); p.rrect(x - s * 0.3f, y - s * 0.2f, s * 0.6f, s * 0.18f, s * 0.04f, 0x000000, 0.25f); p.rrect(x - s * 0.3f, y - s * 0.2f, s * 0.04f, s * 0.18f, s * 0.02f, WAG, 1f); p.line(x - s * 0.22f, y - s * 0.11f, x + s * 0.12f, y - s * 0.11f, s * 0.035f, 0xFFFFFF, 0.6f); float k = clamp(frac(t * 0.6f) * 2.5f, 0f, 1f); p.line(x - s * 0.28f, y + s * 0.09f, x - s * 0.28f + s * 0.4f * k + s * 0.01f, y + s * 0.09f, s * 0.045f, 0xFFFFFF, 1f); break; }
            case 263: { float k = 0.9f + 0.1f * sin(t * 3f); p.circ(x, y, s * 0.34f, WAG, 1f); p.ring(x, y, s * 0.08f * k, s * 0.045f, 0xFFFFFF, 1f); p.arc(x, y, s * 0.2f, 20f, 300f, s * 0.045f, 0xFFFFFF, 1f); p.line(x + s * 0.08f, y - s * 0.08f, x + s * 0.08f, y + s * 0.06f, s * 0.045f, 0xFFFFFF, 1f); p.arc(x + s * 0.14f, y + s * 0.06f, s * 0.06f, 0f, 180f, s * 0.045f, 0xFFFFFF, 1f); break; }
            case 264: { for (int i = 0; i < 4; i++) { float k = clamp(frac(t * 0.3f) * 4f - i, 0f, 1f); p.arc(x, y, s * 0.36f, -90f + i * 90f + 6f + t * 20f, 78f, s * 0.06f, k > 0f ? WAG : 0x8E8E93, 1f); } avatar(p, x, y, s * 0.27f, 0x8E8E93); break; }
            case 265: { float sh = sin(t * 18f) * 5f * clamp(1f - frac(t * 0.8f) * 2.5f, 0f, 1f); for (int i = 0; i < 2; i++) { float k = frac(t * 0.9f + i * 0.5f); p.ring(x, y, s * (0.36f + k * 0.12f), s * 0.025f, WAG, 1f - k); } p.circ(x, y, s * 0.36f, WAG, 1f); p.rot(x, y, sh); waPhone(p, x, y + s * 0.06f, s * 0.8f, 0xFFFFFF, 1f); p.back(); break; }
            case 266: { float k = frac(t * 0.8f); p.ring(x, y, s * (0.36f + k * 0.12f), s * 0.025f, WAG, 1f - k); p.circ(x, y, s * 0.36f, WAG, 1f); p.rrect(x - s * 0.22f, y - s * 0.12f, s * 0.28f, s * 0.24f, s * 0.05f, 0xFFFFFF, 1f); p.poly(new float[]{x + s * 0.08f, y - s * 0.03f, x + s * 0.22f, y - s * 0.12f, x + s * 0.22f, y + s * 0.12f, x + s * 0.08f, y + s * 0.03f}, 0xFFFFFF, 1f); break; }
            case 267: { float sh = sin(t * 22f) * 4f * clamp(1f - frac(t * 0.7f) * 3f, 0f, 1f); p.rot(x, y, sh); waPhone(p, x - s * 0.04f, y + s * 0.08f, s, WAR, 1f); p.back(); float k = frac(t * 0.8f); p.line(x + s * 0.3f, y - s * 0.38f, x + s * 0.3f - s * 0.2f * k, y - s * 0.38f + s * 0.2f * k, s * 0.055f, WAR, 1f); arrowHead(p, x + s * 0.3f - s * 0.2f * k, y - s * 0.38f + s * 0.2f * k, PI * 0.75f, s * 0.12f, WAR, 1f); break; }
            case 268: { megaphone(p, x - s * 0.04f, y, s * 0.9f, t, WAG); break; }
            case 269: { float k = 0.5f + 0.5f * sin(t * 2f); p.rrect(x - s * 0.36f, y - s * 0.32f, s * 0.72f, s * 0.64f, s * 0.2f, WAD, 1f); avatar(p, x - s * 0.15f, y + s * 0.06f, s * 0.12f, 0x8E8E93); avatar(p, x + s * 0.15f, y + s * 0.06f, s * 0.12f, 0x8E8E93); avatar(p, x, y - s * 0.06f - k * s * 0.03f, s * 0.14f, WAG); break; }
            case 270: { float k = frac(t * 0.5f); for (int i = 0; i < 10; i++) p.arc(x, y, s * 0.32f, i * 36f + t * 30f, 20f, s * 0.05f, WAG, 1f); p.line(x + s * 0.02f, y - s * 0.16f, x + s * 0.02f, y + s * 0.16f, s * 0.07f, 0xFFFFFF, 1f); p.line(x + s * 0.02f, y - s * 0.16f, x - s * 0.08f, y - s * 0.08f, s * 0.06f, 0xFFFFFF, 1f); p.ring(x, y, s * (0.36f + k * 0.12f), s * 0.025f, WAG, 1f - k); break; }
            case 271: { float k = frac(t * 0.25f); p.arc(x, y, s * 0.34f, -90f, 360f * (1f - k) + 1f, s * 0.06f, WAG, 1f); p.circ(x, y, s * 0.24f, WAT, 1f); clockF(p, x, y, s * 0.2f, t * 0.4f, t * 3f, 0xFFFFFF); break; }
            case 272: { p.rrect(x - s * 0.32f, y - s * 0.3f, s * 0.64f, s * 0.6f, s * 0.08f, 0xFFFFFF, 1f); p.rrect(x - s * 0.32f, y - s * 0.3f, s * 0.64f, s * 0.17f, s * 0.08f, WAG, 1f); p.line(x - s * 0.16f, y - s * 0.38f, x - s * 0.16f, y - s * 0.24f, s * 0.05f, WAD, 1f); p.line(x + s * 0.16f, y - s * 0.38f, x + s * 0.16f, y - s * 0.24f, s * 0.05f, WAD, 1f); float k = clamp(frac(t * 0.6f) * 2.5f, 0f, 1f); p.polyline(new float[]{x - s * 0.14f, y + s * 0.06f, x - s * 0.04f, y + s * 0.16f, x - s * 0.04f + s * 0.2f * k, y + s * 0.16f - s * 0.2f * k}, s * 0.06f, WAG, 1f); break; }
            case 273: { bubble(p, x, y - s * 0.02f, s * 0.76f, s * 0.48f, WAD, 1f); float k = frac(t * 0.8f); coin(p, x, y - s * 0.04f - (k < 0.4f ? sin(k / 0.4f * PI) * s * 0.12f : 0f), s * 0.14f, t * 5f, 0xFFD60A, 1f); sparkle(p, x, y - s * 0.04f, s * 0.8f, t, 3, 0xFFFFFF); break; }
            case 274: { bubble(p, x - s * 0.04f, y + s * 0.08f, s * 0.7f, s * 0.4f, WAD, 1f); float k = frac(t * 0.7f), dy = k < 0.25f ? -(1f - k * 4f) * s * 0.15f : 0f; p.rot(x + s * 0.18f, y - s * 0.2f + dy, 40f); p.rrect(x + s * 0.1f, y - s * 0.36f + dy, s * 0.16f, s * 0.1f, s * 0.03f, WAG, 1f); p.rrect(x + s * 0.12f, y - s * 0.28f + dy, s * 0.12f, s * 0.12f, s * 0.02f, WAG, 1f); p.rrect(x + s * 0.06f, y - s * 0.17f + dy, s * 0.24f, s * 0.05f, s * 0.025f, WAG, 1f); p.line(x + s * 0.18f, y - s * 0.12f + dy, x + s * 0.18f, y + s * 0.02f + dy, s * 0.03f, 0xFFFFFF, 1f); p.back(); break; }
            case 275: { bubble(p, x - s * 0.04f, y, s * 0.74f, s * 0.46f, WAD, 1f); float k = frac(t * 0.6f), px = x - s * 0.24f + s * 0.38f * k; p.line(x - s * 0.24f, y, px + s * 0.01f, y, s * 0.045f, 0xFFFFFF, 1f); p.rot(px, y, -40f); p.rrect(px - s * 0.03f, y - s * 0.3f, s * 0.06f, s * 0.26f, s * 0.02f, 0xFFD60A, 1f); p.poly(new float[]{px - s * 0.03f, y - s * 0.04f, px + s * 0.03f, y - s * 0.04f, px, y + s * 0.02f}, 0xFFE0B2, 1f); p.back(); break; }
            case 276: { float k = 0.5f + 0.5f * sin(t * 2f); bubble(p, x, y, s * 0.76f, s * 0.48f, 0x3A3A3C, 0.6f + 0.4f * k); p.ring(x - s * 0.18f, y - s * 0.02f, s * 0.08f, s * 0.03f, 0xFFFFFF, 0.8f); p.line(x - s * 0.235f, y - s * 0.075f, x - s * 0.125f, y + s * 0.035f, s * 0.03f, 0xFFFFFF, 0.8f); p.line(x - s * 0.04f, y - s * 0.02f, x + s * 0.24f, y - s * 0.02f, s * 0.04f, 0xFFFFFF, 0.5f); break; }
            case 277: { float k = 0.9f + 0.1f * sin(t * 3f); p.poly(new float[]{x, y - s * 0.4f * k, x + s * 0.32f * k, y - s * 0.26f * k, x + s * 0.28f * k, y + s * 0.12f * k, x, y + s * 0.4f * k, x - s * 0.28f * k, y + s * 0.12f * k, x - s * 0.32f * k, y - s * 0.26f * k}, WAG, 1f); p.rrect(x - s * 0.12f, y - s * 0.04f, s * 0.24f, s * 0.2f, s * 0.04f, 0xFFFFFF, 1f); p.arc(x, y - s * 0.06f, s * 0.08f, 180f, 180f, s * 0.04f, 0xFFFFFF, 1f); p.circ(x, y + s * 0.06f, s * 0.025f, WAG, 1f); break; }
            // ---- 279-311: downloads / uploads, Google apps (features only, no logos), Emochi and Janitor ----
            case 279: { float k = frac(t * 0.9f), pr = p.prog >= 0f ? p.prog : frac(t * 0.25f), w = s * 0.72f * Math.max(0.1f, pr);
                p.circ(x, y - s * 0.08f, s * (0.3f + 0.06f * k), 0x64D2FF, 0.4f * (1f - k)); p.circ(x, y - s * 0.08f, s * 0.3f, 0x0A84FF, 1f); float ay = y - s * 0.2f + k * s * 0.14f; p.line(x, ay - s * 0.1f, x, ay + s * 0.08f, s * 0.075f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.13f, ay + s * 0.04f, x + s * 0.13f, ay + s * 0.04f, x, ay + s * 0.2f}, 0xFFFFFF, 1f);
                p.rrect(x - s * 0.36f, y + s * 0.3f, s * 0.72f, s * 0.12f, s * 0.06f, 0x12364F, 1f); p.rrect(x - s * 0.36f, y + s * 0.3f, w, s * 0.12f, s * 0.06f, 0x30D158, 1f); p.circ(x - s * 0.36f + w - s * 0.04f, y + s * 0.36f, s * 0.035f, 0xFFFFFF, 0.6f + 0.4f * sin(t * 8f)); break; }
            case 280: { float k = frac(t * 0.9f), pr = p.prog >= 0f ? p.prog : frac(t * 0.25f), w = s * 0.72f * Math.max(0.1f, pr);
                p.circ(x, y - s * 0.08f, s * (0.3f + 0.06f * k), 0xFF6EC7, 0.4f * (1f - k)); p.circ(x, y - s * 0.08f, s * 0.3f, 0xBF5AF2, 1f); float ay = y + s * 0.02f - k * s * 0.14f; p.line(x, ay - s * 0.06f, x, ay + s * 0.12f, s * 0.075f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.13f, ay - s * 0.02f, x + s * 0.13f, ay - s * 0.02f, x, ay - s * 0.18f}, 0xFFFFFF, 1f);
                p.rrect(x - s * 0.36f, y + s * 0.3f, s * 0.72f, s * 0.12f, s * 0.06f, 0x4A2A12, 1f); p.rrect(x - s * 0.36f, y + s * 0.3f, w, s * 0.12f, s * 0.06f, 0xFF9F0A, 1f); p.circ(x - s * 0.36f + w - s * 0.04f, y + s * 0.36f, s * 0.035f, 0xFFFFFF, 0.6f + 0.4f * sin(t * 8f)); break; }
            case 281: { float k = frac(t * 0.6f); cloud(p, x, y + s * 0.02f, s * 0.9f, 0x1A73E8, 1f); float ay = y + s * 0.12f - k * s * 0.18f; p.line(x, ay, x, ay + s * 0.14f, s * 0.06f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.1f, ay + s * 0.02f, x + s * 0.1f, ay + s * 0.02f, x, ay - s * 0.1f}, 0xFFFFFF, 1f); p.arc(x, y + s * 0.02f, s * 0.42f, -90f, 360f * frac(t * 0.3f), s * 0.03f, 0x34A853, 0.9f); break; }
            case 282: { float k = frac(t * 0.6f); cloud(p, x, y - s * 0.06f, s * 0.9f, 0x1A73E8, 1f); float ay = y - s * 0.12f + k * s * 0.22f; p.line(x, ay - s * 0.12f, x, ay + s * 0.02f, s * 0.06f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.1f, ay, x + s * 0.1f, ay, x, ay + s * 0.12f}, 0xFFFFFF, 1f); p.rrect(x - s * 0.3f, y + s * 0.3f, s * 0.6f * frac(t * 0.3f), s * 0.05f, s * 0.025f, 0x34A853, 1f); break; }
            case 283: { p.rrect(x - s * 0.3f, y - s * 0.34f, s * 0.48f, s * 0.6f, s * 0.06f, 0x1A73E8, 1f); avatar(p, x + s * 0.16f, y + s * 0.14f, s * 0.16f, 0x34A853); float k = 0.5f + 0.5f * sin(t * 3f); p.ring(x + s * 0.16f, y + s * 0.14f, s * (0.2f + 0.06f * k), s * 0.025f, 0x34A853, 1f - k); for (int i = 0; i < 3; i++) p.line(x - s * 0.22f, y - s * 0.22f + i * s * 0.1f, x + s * 0.06f, y - s * 0.22f + i * s * 0.1f, s * 0.035f, 0xFFFFFF, 0.8f); break; }
            case 284: { p.rrect(x - s * 0.32f, y - s * 0.34f, s * 0.5f, s * 0.62f, s * 0.06f, 0xFFFFFF, 0.95f); for (int i = 0; i < 4; i++) p.line(x - s * 0.24f, y - s * 0.24f + i * s * 0.1f, x + s * 0.08f, y - s * 0.24f + i * s * 0.1f, s * 0.03f, 0x8E8E93, 0.9f); float b = sin(t * 3f) * s * 0.02f; bubble(p, x + s * 0.16f, y + s * 0.1f + b, s * 0.38f, s * 0.24f, 0xFBBC04, 1f); for (int i = 0; i < 3; i++) p.circ(x + s * 0.06f + i * s * 0.1f, y + s * 0.1f + b, s * 0.025f, 0x3A3A3C, abs(sin(t * 5f - i)) * 0.8f + 0.2f); break; }
            case 285: { p.rrect(x - s * 0.3f, y - s * 0.34f, s * 0.48f, s * 0.62f, s * 0.06f, 0x1A73E8, 1f); p.circ(x + s * 0.18f, y + s * 0.12f, s * 0.17f, 0xFF9F0A, 1f); p.ring(x + s * 0.14f, y + s * 0.08f, s * 0.06f, s * 0.03f, 0xFFFFFF, 1f); p.line(x + s * 0.18f, y + s * 0.12f, x + s * 0.26f, y + s * 0.2f, s * 0.035f, 0xFFFFFF, 1f); float k = frac(t * 0.8f); p.circ(x + s * 0.18f, y + s * 0.12f, s * (0.17f + 0.12f * k), 0xFF9F0A, 0.4f * (1f - k)); break; }
            case 286: { cloud(p, x, y - s * 0.04f, s * 0.9f, 0x5E5CE6, 1f); p.rot(x, y - s * 0.02f, t * 160f); p.arc(x, y - s * 0.02f, s * 0.12f, 20f, 140f, s * 0.04f, 0xFFFFFF, 1f); p.arc(x, y - s * 0.02f, s * 0.12f, 200f, 140f, s * 0.04f, 0xFFFFFF, 1f); p.back(); p.rrect(x - s * 0.3f, y + s * 0.3f, s * 0.6f * frac(t * 0.3f), s * 0.05f, s * 0.025f, 0x64D2FF, 1f); break; }
            case 287: { float k = clamp(frac(t * 0.4f) * 2.5f, 0f, 1f); cloud(p, x, y, s * 0.95f, 0x1A73E8, 1f); p.polyline(new float[]{x - s * 0.12f, y + s * 0.02f, x - s * 0.03f, y + s * 0.1f * k + s * 0.02f * (1f - k), x + s * 0.14f * k, y - s * 0.08f * k}, s * 0.06f, 0xFFFFFF, 1f); p.glow(x, y, s * 0.5f, 0x34A853, 0.25f * k); break; }
            case 288: { float k = frac(t * 0.35f); for (int i = 2; i >= 0; i--) { float o = i * s * 0.07f; p.rot(x, y, (i - 1) * 8f + sin(t + i) * 3f); p.rrect(x - s * 0.26f + o, y - s * 0.3f + o * 0.4f, s * 0.5f, s * 0.56f, s * 0.06f, new int[]{0x64D2FF, 0xFBBC04, 0xEA4335}[i], 1f); p.back(); } sun(p, x + s * 0.04f, y - s * 0.06f, s * 0.07f, t); p.poly(new float[]{x - s * 0.18f, y + s * 0.22f, x - s * 0.02f, y + s * 0.02f, x + s * 0.12f, y + s * 0.22f}, 0x34A853, 1f); p.glow(x, y, s * 0.4f, 0xFFFFFF, 0.2f * (0.5f + 0.5f * sin(k * 6.28f))); break; }
            case 289: { p.rrect(x - s * 0.2f, y - s * 0.38f, s * 0.4f, s * 0.76f, s * 0.08f, 0x3A3A3C, 1f); float k = 0.25f + 0.6f * (0.5f - 0.5f * cos(t * 1.4f)); p.rrect(x - s * 0.15f, y + s * 0.32f - s * 0.62f * k, s * 0.3f, s * 0.62f * k, s * 0.05f, k > 0.6f ? 0xFF9F0A : 0x34A853, 1f); p.line(x - s * 0.08f, y - s * 0.42f, x + s * 0.08f, y - s * 0.42f, s * 0.04f, 0x8E8E93, 1f); break; }
            case 290: { float k = frac(t * 0.5f); p.rrect(x - s * 0.28f, y - s * 0.1f, s * 0.56f, s * 0.36f, s * 0.05f, 0x8E8E93, 1f); p.rot(x, y - s * 0.1f, -25f + 15f * sin(t * 3f)); p.rrect(x - s * 0.06f, y - s * 0.4f, s * 0.12f, s * 0.3f, s * 0.03f, 0xFF9F0A, 1f); p.back(); for (int i = 0; i < 5; i++) { float q = frac(k + i * 0.2f); p.circ(x - s * 0.2f + i * s * 0.1f, y + s * 0.3f + q * s * 0.1f, s * 0.025f, 0xA2845E, 1f - q); } p.glow(x + s * 0.2f, y - s * 0.2f, s * 0.12f, 0xFFFFFF, 0.6f * abs(sin(t * 4f))); break; }
            case 291: { float k = frac(t * 0.6f); p.rrect(x - s * 0.38f, y - s * 0.16f, s * 0.26f, s * 0.36f, s * 0.05f, 0x1A73E8, 1f); p.rrect(x + s * 0.12f, y - s * 0.16f, s * 0.26f, s * 0.36f, s * 0.05f, 0x34A853, 1f); p.rrect(x - s * 0.16f + k * s * 0.24f, y - s * 0.04f, s * 0.08f, s * 0.12f, s * 0.02f, 0xFFFFFF, 1f - abs(k - 0.5f)); for (int i = 0; i < 2; i++) p.arc(x, y - s * 0.12f, s * (0.12f + i * 0.08f), 200f, 140f, s * 0.025f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 4f - i)); break; }
            case 292: { float k = clamp(frac(t * 0.45f) * 2.2f, 0f, 1f); p.rrect(x - s * 0.36f, y - s * 0.24f, s * 0.72f, s * 0.48f, s * 0.08f, 0xE5E5EA, 1f); p.polyline(new float[]{x - s * 0.32f, y - s * 0.18f, x, y + s * 0.04f * k, x + s * 0.32f, y - s * 0.18f}, s * 0.045f, 0x8E8E93, 1f); p.circ(x + s * 0.32f, y - s * 0.24f, s * 0.09f * k, 0xFF453A, 1f); break; }
            case 293: { p.rrect(x - s * 0.36f, y - s * 0.26f, s * 0.72f, s * 0.52f, s * 0.12f, 0x2C2C2E, 1f); avatar(p, x - s * 0.06f, y, s * 0.14f, 0x30D158); float k = frac(t * 0.8f); p.ring(x - s * 0.06f, y, s * (0.16f + 0.12f * k), s * 0.02f, 0x30D158, 1f - k); p.circ(x + s * 0.24f, y - s * 0.16f, s * 0.04f, 0xFF453A, 0.5f + 0.5f * sin(t * 5f)); break; }
            case 294: { p.rrect(x - s * 0.32f, y - s * 0.3f, s * 0.64f, s * 0.62f, s * 0.08f, 0xFFFFFF, 1f); p.rrect(x - s * 0.32f, y - s * 0.3f, s * 0.64f, s * 0.16f, s * 0.08f, 0x1A73E8, 1f); for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) p.circ(x - s * 0.18f + i * s * 0.18f, y - s * 0.02f + j * s * 0.1f, s * 0.025f, 0x8E8E93, 0.8f); float k = 0.5f + 0.5f * sin(t * 3f); p.ring(x + s * 0.18f, y + s * 0.16f, s * (0.06f + 0.03f * k), s * 0.025f, 0xEA4335, 1f); break; }
            case 295: { float k = clamp(frac(t * 0.5f) * 2.5f, 0f, 1f); p.circ(x, y, s * 0.3f, 0x1A73E8, 1f); p.polyline(new float[]{x - s * 0.13f, y, x - s * 0.04f * k - s * 0.13f * (1f - k), y + s * 0.09f * k, x + s * 0.14f * k - s * 0.13f * (1f - k), y - s * 0.1f * k}, s * 0.06f, 0xFFFFFF, k); p.glow(x, y, s * 0.45f, 0x1A73E8, 0.3f * k); break; }
            case 296: { float k = 0.5f + 0.5f * sin(t * 2.5f); p.glow(x, y - s * 0.08f, s * 0.36f, 0xFBBC04, 0.3f + 0.3f * k); p.circ(x, y - s * 0.1f, s * 0.2f, 0xFBBC04, 1f); p.rrect(x - s * 0.09f, y + s * 0.08f, s * 0.18f, s * 0.14f, s * 0.03f, 0x8E8E93, 1f); p.line(x - s * 0.08f, y + s * 0.26f, x + s * 0.08f, y + s * 0.26f, s * 0.04f, 0x8E8E93, 1f); for (int i = 0; i < 5; i++) { p.rot(x, y - s * 0.1f, i * 72f + t * 20f); p.line(x, y - s * 0.38f, x, y - s * 0.33f, s * 0.03f, 0xFBBC04, k); p.back(); } break; }
            case 297: { map4(p, x, y, s, 0x2C2C2E); float k = frac(t * 0.7f); p.circ(x, y, s * (0.06f + 0.26f * k), 0x1A73E8, 0.35f * (1f - k)); avatar(p, x, y - s * 0.02f, s * 0.1f, 0x1A73E8); p.ring(x, y - s * 0.02f, s * 0.12f, s * 0.025f, 0xFFFFFF, 1f); break; }
            case 298: { map4(p, x, y, s, 0x2C2C2E); float k = frac(t * 0.5f); p.rrect(x - s * 0.3f, y + s * 0.28f, s * 0.6f, s * 0.06f, s * 0.03f, 0x48484A, 1f); p.rrect(x - s * 0.3f, y + s * 0.28f, s * 0.6f * k, s * 0.06f, s * 0.03f, 0x1A73E8, 1f); float ay = y - s * 0.24f + frac(t * 0.9f) * s * 0.16f; p.line(x, ay, x, ay + s * 0.12f, s * 0.05f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.08f, ay + s * 0.08f, x + s * 0.08f, ay + s * 0.08f, x, ay + s * 0.18f}, 0xFFFFFF, 1f); break; }
            case 299: { p.circ(x + s * 0.16f, y - s * 0.12f, s * 0.18f, 0xFFFFFF, 1f); p.line(x + s * 0.16f, y - s * 0.12f, x + s * 0.16f, y - s * 0.22f, s * 0.03f, 0x1C1C1E, 1f); p.rot(x + s * 0.16f, y - s * 0.12f, t * 180f); p.line(x + s * 0.16f, y - s * 0.12f, x + s * 0.24f, y - s * 0.12f, s * 0.025f, 0xEA4335, 1f); p.back(); float dx = sin(t * 2f) * s * 0.04f; p.rrect(x - s * 0.36f + dx, y + s * 0.06f, s * 0.42f, s * 0.16f, s * 0.06f, 0x1A73E8, 1f); p.circ(x - s * 0.26f + dx, y + s * 0.24f, s * 0.05f, 0x3A3A3C, 1f); p.circ(x - s * 0.04f + dx, y + s * 0.24f, s * 0.05f, 0x3A3A3C, 1f); break; }
            case 300: { p.poly(new float[]{x - s * 0.3f, y - s * 0.12f, x + s * 0.3f, y - s * 0.12f, x + s * 0.26f, y + s * 0.34f, x - s * 0.26f, y + s * 0.34f}, 0x34A853, 1f); p.arc(x, y - s * 0.12f, s * 0.14f, 180f, 180f, s * 0.05f, 0x34A853, 1f); p.rot(x, y + s * 0.11f, t * 200f); p.arc(x, y + s * 0.11f, s * 0.1f, 0f, 270f, s * 0.035f, 0xFFFFFF, 1f); p.back(); break; }
            case 301: { float k = clamp(frac(t * 0.45f) * 2.5f, 0f, 1f); p.poly(new float[]{x - s * 0.3f, y - s * 0.12f, x + s * 0.3f, y - s * 0.12f, x + s * 0.26f, y + s * 0.34f, x - s * 0.26f, y + s * 0.34f}, 0x34A853, 1f); p.arc(x, y - s * 0.12f, s * 0.14f, 180f, 180f, s * 0.05f, 0x34A853, 1f); p.polyline(new float[]{x - s * 0.1f, y + s * 0.1f, x - s * 0.02f, y + s * 0.1f + s * 0.08f * k, x + s * 0.12f * k, y + s * 0.18f - s * 0.16f * k}, s * 0.05f, 0xFFFFFF, k); break; }
            case 302: { p.poly(new float[]{x, y - s * 0.36f, x + s * 0.3f, y - s * 0.24f, x + s * 0.28f, y + s * 0.08f, x, y + s * 0.36f, x - s * 0.28f, y + s * 0.08f, x - s * 0.3f, y - s * 0.24f}, 0x34A853, 1f); float sy = y - s * 0.3f + frac(t * 0.6f) * s * 0.6f; p.line(x - s * 0.24f, sy, x + s * 0.24f, sy, s * 0.03f, 0xFFFFFF, 0.8f); p.polyline(new float[]{x - s * 0.1f, y, x - s * 0.02f, y + s * 0.08f, x + s * 0.12f, y - s * 0.08f}, s * 0.05f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 3f)); break; }
            case 303: { float b = sin(t * 2.5f) * s * 0.02f; bubble(p, x, y + b, s * 0.74f, s * 0.48f, 0x3A3A6E, 1f); for (int i = 0; i < 3; i++) star4(p, x - s * 0.18f + i * s * 0.18f, y - s * 0.02f + b, s * 0.06f * (0.5f + 0.5f * abs(sin(t * 3f + i))), new int[]{0x64D2FF, 0xBF5AF2, 0xFF6FB5}[i], 1f); break; }
            case 304: { for (int i = 0; i < 3; i++) { float q = frac(t * 0.7f + i / 3f); p.arc(x - s * 0.08f, y, s * (0.12f + q * 0.24f), -45f, 90f, s * 0.04f, 0x34A853, 1f - q); } p.rrect(x - s * 0.36f, y - s * 0.22f, s * 0.3f, s * 0.44f, s * 0.05f, 0x3A3A3C, 1f); p.circ(x + s * 0.24f, y + s * 0.18f, s * 0.13f, 0x34A853, 1f); p.line(x + s * 0.24f, y + s * 0.12f, x + s * 0.24f, y + s * 0.24f, s * 0.04f, 0xFFFFFF, 1f); p.line(x + s * 0.18f, y + s * 0.18f, x + s * 0.3f, y + s * 0.18f, s * 0.04f, 0xFFFFFF, 1f); break; }
            case 305: { float k = frac(t * 0.6f); p.rrect(x - s * 0.36f, y - s * 0.26f, s * 0.72f, s * 0.46f, s * 0.06f, 0x2C2C2E, 1f); float ay = y + s * 0.08f - k * s * 0.14f; p.line(x, ay, x, ay + s * 0.12f, s * 0.05f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.09f, ay + s * 0.02f, x + s * 0.09f, ay + s * 0.02f, x, ay - s * 0.08f}, 0xFFFFFF, 1f); p.rrect(x - s * 0.3f, y + s * 0.3f, s * 0.6f * frac(t * 0.3f), s * 0.05f, s * 0.025f, 0xFF453A, 1f); break; }
            case 306: { float k = frac(t * 0.6f); p.rrect(x - s * 0.36f, y - s * 0.3f, s * 0.72f, s * 0.46f, s * 0.06f, 0x2C2C2E, 1f); float ay = y - s * 0.14f + k * s * 0.12f; p.line(x, ay - s * 0.1f, x, ay + s * 0.04f, s * 0.05f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.09f, ay, x + s * 0.09f, ay, x, ay + s * 0.1f}, 0xFFFFFF, 1f); p.ring(x, y + s * 0.3f, s * 0.06f, s * 0.025f, 0xFFFFFF, 0.5f); p.arc(x, y + s * 0.3f, s * 0.06f, -90f, 360f * frac(t * 0.3f), s * 0.025f, 0x30D158, 1f); break; }
            case 307: { p.rrect(x - s * 0.2f, y - s * 0.36f, s * 0.4f, s * 0.72f, s * 0.08f, 0x3A3A3C, 1f); float k = 0.5f + 0.5f * sin(t * 3f); p.poly(new float[]{x, y - s * 0.2f, x + s * 0.16f, y - s * 0.12f, x + s * 0.14f, y + s * 0.06f, x, y + s * 0.16f, x - s * 0.14f, y + s * 0.06f, x - s * 0.16f, y - s * 0.12f}, 0x1A73E8, 1f); p.line(x - s * 0.06f, y - s * 0.02f, x + s * 0.06f, y - s * 0.02f, s * 0.04f, 0xFFFFFF, 1f); for (int i = 0; i < 3; i++) p.circ(x - s * 0.08f + i * s * 0.08f, y + s * 0.26f, s * 0.025f, 0xFFFFFF, abs(sin(t * 4f - i)) * k + 0.2f); break; }
            case 308: { float b = sin(t * 2.5f) * s * 0.02f; bubble(p, x, y - s * 0.04f + b, s * 0.76f, s * 0.52f, 0xFF6FB5, 1f); p.arc(x - s * 0.12f, y - s * 0.06f + b, s * 0.06f, 200f, 140f, s * 0.035f, 0xFFFFFF, 1f); p.arc(x + s * 0.12f, y - s * 0.06f + b, s * 0.06f, 200f, 140f, s * 0.035f, 0xFFFFFF, 1f); p.arc(x, y + s * 0.04f + b, s * 0.06f, 20f, 140f, s * 0.03f, 0xFFFFFF, 1f); float k = frac(t * 0.7f); heart(p, x + s * 0.28f, y - s * 0.26f - k * s * 0.14f, s * 0.12f, 0xFF375F, 1f - k); star4(p, x - s * 0.3f, y - s * 0.26f, s * 0.05f * (0.6f + 0.4f * sin(t * 6f)), 0xFFD60A, 1f); break; }
            case 309: { p.rrect(x - s * 0.34f, y - s * 0.3f, s * 0.68f, s * 0.6f, s * 0.08f, 0xBF5AF2, 1f); float k = clamp(frac(t * 0.4f) * 1.6f, 0f, 1f); p.rrect(x - s * 0.28f, y - s * 0.24f, s * 0.56f, s * 0.48f * k, s * 0.05f, 0xFF6FB5, 0.9f); sun(p, x + s * 0.12f, y - s * 0.1f, s * 0.06f, t); for (int i = 0; i < 3; i++) star4(p, x - s * 0.18f + i * s * 0.16f, y + s * 0.14f, s * 0.05f * abs(sin(t * 3f + i)), 0xFFFFFF, 1f); break; }
            case 310: { p.rrect(x - s * 0.36f, y - s * 0.28f, s * 0.36f, s * 0.56f, s * 0.04f, 0xF2E6D0, 1f); p.rrect(x, y - s * 0.28f, s * 0.36f, s * 0.56f, s * 0.04f, 0xF2E6D0, 1f); p.line(x, y - s * 0.28f, x, y + s * 0.28f, s * 0.02f, 0xA2845E, 1f); float k = clamp(frac(t * 0.5f) * 2f, 0f, 1f); for (int i = 0; i < 4; i++) p.line(x + s * 0.06f, y - s * 0.18f + i * s * 0.1f, x + s * 0.06f + s * 0.24f * clamp(k * 4f - i, 0f, 1f), y - s * 0.18f + i * s * 0.1f, s * 0.03f, 0x5E5CE6, 1f); for (int i = 0; i < 4; i++) p.line(x - s * 0.3f, y - s * 0.18f + i * s * 0.1f, x - s * 0.06f, y - s * 0.18f + i * s * 0.1f, s * 0.03f, 0x8E8E93, 0.7f); break; }
            case 311: { float a = sin(t * 2f) * 30f; p.rrect(x - s * 0.36f, y - s * 0.28f, s * 0.36f, s * 0.56f, s * 0.04f, 0x5E5CE6, 1f); p.rot(x, y, a); p.rrect(x, y - s * 0.28f, s * 0.36f, s * 0.56f, s * 0.04f, 0x7D7AFF, 1f); p.back(); star4(p, x + s * 0.2f, y - s * 0.34f, s * 0.07f * (0.6f + 0.4f * sin(t * 5f)), 0xFFD60A, 1f); avatar(p, x - s * 0.18f, y, s * 0.1f, 0xFFFFFF); break; }
            case 312: { float k = frac(t * 0.45f), a = clamp(1f - k * 2.2f, 0f, 1f), m = clamp(k * 1.7f, 0f, 1f); float lx = x - s * 0.27f, rx = x + s * 0.27f, by = y + s * 0.26f;
                for (int i = 0; i < 3; i++) { p.arc(lx, by, s * (0.1f + i * 0.1f), 225f, 90f, s * 0.065f, 0x64D2FF, 0.25f + 0.75f * a); p.arc(rx, by, s * (0.1f + i * 0.1f), 225f, 90f, s * 0.065f, 0x30D158, 0.25f + 0.75f * clamp(k * 3.2f - 1.2f - i * 0.45f, 0f, 1f)); }
                p.circ(lx, by, s * 0.05f, 0x64D2FF, 0.3f + 0.7f * a); p.circ(rx, by, s * 0.05f, 0x30D158, 0.3f + 0.7f * clamp(k * 2f - 0.6f, 0f, 1f));
                p.arc(x, y - s * 0.02f, s * 0.27f, 200f, 140f, s * 0.04f, 0xFFFFFF, 0.35f); float ang = (200f + 140f * m) * PI / 180f; p.circ(x + cos(ang) * s * 0.27f, y - s * 0.02f + sin(ang) * s * 0.27f, s * 0.06f, 0xFFFFFF, 1f); break; }
            case 313: { float bob = sin(t * 2.2f) * s * 0.02f, blink = clamp(abs(sin(t * 1.3f)) * 6f, 0.15f, 1f), pu = 1f + 0.12f * sin(t * 5f);
                p.rrect(x - s * 0.36f, y - s * 0.3f, s * 0.3f, s * 0.12f, s * 0.04f, 0x636366, 1f); p.rrect(x - s * 0.36f, y - s * 0.22f, s * 0.72f, s * 0.52f, s * 0.07f, 0x3A3A3C, 1f);
                p.rrect(x - s * 0.26f, y - s * 0.04f + bob, s * 0.52f, s * 0.2f, s * 0.1f, 0xE5E5EA, 1f);
                p.rrect(x - s * 0.19f, y + s * 0.06f + bob - s * 0.045f * blink, s * 0.12f, s * 0.09f * blink, s * 0.045f * blink, 0x1C1C1E, 1f); p.rrect(x + s * 0.07f, y + s * 0.06f + bob - s * 0.045f * blink, s * 0.12f, s * 0.09f * blink, s * 0.045f * blink, 0x1C1C1E, 1f);
                p.circ(x + s * 0.34f, y - s * 0.24f, s * 0.11f * pu, 0xFF453A, 1f); p.line(x + s * 0.3f, y - s * 0.28f, x + s * 0.38f, y - s * 0.2f, s * 0.035f, 0xFFFFFF, 1f); p.line(x + s * 0.38f, y - s * 0.28f, x + s * 0.3f, y - s * 0.2f, s * 0.035f, 0xFFFFFF, 1f); break; }
            case 314: { float k = frac(t * 0.4f), sl = clamp(k * 3f - 0.6f, 0f, 1f), fold = clamp(k * 2.5f, 0f, 1f);
                for (int i = 0; i < 3; i++) { float tx = x - s * 0.34f + i * s * 0.17f * (1f - fold * 0.8f); p.rrect(tx, y - s * 0.32f, s * 0.15f, s * 0.1f, s * 0.035f, i == 0 ? 0xBF5AF2 : 0x8E5CF7, 1f - fold * 0.5f * i / 2f); }
                p.rrect(x - s * 0.36f, y - s * 0.24f, s * 0.72f, s * 0.54f, s * 0.07f, 0x5E2CA5, 1f);
                p.arc(x, y + s * 0.2f, s * 0.22f, 220f, 100f, s * 0.045f, 0xFFFFFF, 1f); p.arc(x, y - s * 0.06f, s * 0.22f, 40f, 100f, s * 0.045f, 0xFFFFFF, 1f); p.circ(x, y + s * 0.07f, s * 0.06f, 0xFFFFFF, 1f - sl * 0.6f);
                p.line(x - s * 0.2f, y - s * 0.08f, x - s * 0.2f + s * 0.4f * sl, y - s * 0.08f + s * 0.3f * sl, s * 0.05f, 0xFF375F, sl > 0f ? 1f : 0f);
                p.circ(x + s * 0.34f, y - s * 0.26f, s * 0.1f, 0xFF453A, fold); p.line(x + s * 0.3f, y - s * 0.3f, x + s * 0.38f, y - s * 0.22f, s * 0.03f, 0xFFFFFF, fold); p.line(x + s * 0.38f, y - s * 0.3f, x + s * 0.3f, y - s * 0.22f, s * 0.03f, 0xFFFFFF, fold); break; }
            case 315: { float b = sin(t * 2.2f) * s * 0.02f;
                p.poly(new float[]{x - s * 0.3f, y - s * 0.16f + b, x - s * 0.22f, y - s * 0.38f + b, x - s * 0.1f, y - s * 0.2f + b}, 0x5E5CE6, 1f); p.poly(new float[]{x + s * 0.3f, y - s * 0.16f + b, x + s * 0.22f, y - s * 0.38f + b, x + s * 0.1f, y - s * 0.2f + b}, 0x5E5CE6, 1f);
                bubble(p, x, y + s * 0.02f + b, s * 0.8f, s * 0.5f, 0x40C8E0, 1f);
                for (int i = 0; i < 3; i++) { float u = frac(t * 1.2f - i * 0.18f); p.circ(x - s * 0.16f + i * s * 0.16f, y + s * 0.02f + b - sin(u * PI) * s * 0.06f, s * 0.05f, 0xFFFFFF, 0.6f + 0.4f * sin(u * PI)); }
                star4(p, x + s * 0.34f, y - s * 0.3f, s * 0.06f * (0.6f + 0.4f * sin(t * 5f)), 0xFFD60A, 1f); break; }
            case 316: { float k = clamp(frac(t * 0.45f) * 1.7f, 0f, 1f);
                p.rrect(x - s * 0.36f, y - s * 0.3f, s * 0.72f, s * 0.6f, s * 0.08f, 0x5E5CE6, 1f);
                p.rrect(x - s * 0.3f, y - s * 0.24f, s * 0.6f, s * 0.48f, s * 0.05f, 0x40C8E0, 0.35f + 0.65f * k);
                p.poly(new float[]{x - s * 0.3f, y + s * 0.24f, x - s * 0.08f, y + s * 0.24f - s * 0.26f * k, x + s * 0.06f, y + s * 0.24f}, 0x1C1C3A, 0.9f);
                p.poly(new float[]{x - s * 0.04f, y + s * 0.24f, x + s * 0.14f, y + s * 0.24f - s * 0.18f * k, x + s * 0.3f, y + s * 0.24f}, 0x2A2A55, 0.9f);
                p.circ(x + s * 0.16f, y - s * 0.1f, s * 0.06f, 0xFFD60A, k); float h = frac(t * 0.6f); heart(p, x + s * 0.3f, y - s * 0.3f - h * s * 0.12f, s * 0.11f, 0xFF375F, 1f - h); break; }
            case 317: { for (int i = 0; i < 3; i++) { float u = clamp(frac(t * 0.4f) * 3f - i * 0.6f, 0f, 1f), bx = x + (i - 1) * s * 0.24f, by = y + (i == 1 ? -s * 0.12f : s * 0.08f);
                    bubble(p, bx, by, s * 0.34f * (0.4f + 0.6f * u), s * 0.26f * (0.4f + 0.6f * u), i == 0 ? 0x40C8E0 : i == 1 ? 0x5E5CE6 : 0xFF6FB5, u); }
                star4(p, x, y - s * 0.36f, s * 0.05f * abs(sin(t * 4f)), 0xFFFFFF, 1f); break; }
            case 318: { float b = sin(t * 2.4f) * s * 0.02f;   // moe_reply: a coral bubble, typing dots, a wink of sparkle
                bubble(p, x, y + b, s * 0.8f, s * 0.5f, 0xFF7A59, 1f);
                for (int i = 0; i < 3; i++) { float u = frac(t * 1.3f - i * 0.18f); p.circ(x - s * 0.16f + i * s * 0.16f, y + b - sin(u * PI) * s * 0.06f, s * 0.05f, 0xFFFFFF, 0.6f + 0.4f * sin(u * PI)); }
                star4(p, x + s * 0.36f, y - s * 0.28f, s * 0.07f * (0.5f + 0.5f * abs(sin(t * 3.5f))), 0xFFD60A, 1f); break; }
            case 319: { for (int i = 0; i < 2; i++) {   // moe_image: two generated pictures fill in side by side
                    float k = clamp(frac(t * 0.4f) * 2.2f - i * 0.5f, 0f, 1f), bx = x + (i == 0 ? -s * 0.2f : s * 0.2f);
                    p.rrect(bx - s * 0.17f, y - s * 0.2f, s * 0.34f, s * 0.4f, s * 0.05f, 0x3A2A2A, 1f);
                    p.rrect(bx - s * 0.14f, y - s * 0.17f, s * 0.28f, s * 0.34f * k, s * 0.04f, i == 0 ? 0xFF7A59 : 0xFF9F0A, 0.9f);
                    p.circ(bx, y - s * 0.05f, s * 0.06f, 0xFFFFFF, k * 0.9f); }
                star4(p, x, y - s * 0.32f, s * 0.06f * abs(sin(t * 4f)), 0xFFFFFF, 1f); break; }
            case 320: { float k = frac(t * 0.35f);   // moe_video: a film frame, play button pulsing, progress filling
                p.rrect(x - s * 0.36f, y - s * 0.24f, s * 0.72f, s * 0.48f, s * 0.07f, 0xFF7A59, 1f);
                for (int i = 0; i < 4; i++) { p.rrect(x - s * 0.3f + i * s * 0.17f, y - s * 0.21f, s * 0.08f, s * 0.04f, s * 0.01f, 0xFFFFFF, 0.6f); p.rrect(x - s * 0.3f + i * s * 0.17f, y + s * 0.17f, s * 0.08f, s * 0.04f, s * 0.01f, 0xFFFFFF, 0.6f); }
                float g = 1f + 0.1f * sin(t * 4f);
                p.poly(new float[]{x - s * 0.07f * g, y - s * 0.1f * g, x - s * 0.07f * g, y + s * 0.1f * g, x + s * 0.11f * g, y}, 0xFFFFFF, 1f);
                p.rrect(x - s * 0.36f, y + s * 0.3f, s * 0.72f, s * 0.04f, s * 0.02f, 0x444444, 1f); p.rrect(x - s * 0.36f, y + s * 0.3f, s * 0.72f * k, s * 0.04f, s * 0.02f, 0xFF9F0A, 1f); break; }
            case 321: { float b = sin(t * 2f) * s * 0.015f;   // moe_voice: a reply read aloud: play button and sound bars dancing
                p.rrect(x - s * 0.4f, y - s * 0.18f + b, s * 0.8f, s * 0.36f, s * 0.18f, 0xFF7A59, 1f);
                p.circ(x - s * 0.26f, y + b, s * 0.11f, 0xFFFFFF, 1f);
                p.poly(new float[]{x - s * 0.29f, y - s * 0.05f + b, x - s * 0.29f, y + s * 0.05f + b, x - s * 0.21f, y + b}, 0xFF7A59, 1f);
                for (int i = 0; i < 6; i++) { float h = s * (0.05f + 0.09f * abs(sin(t * 5f + i * 1.1f))); p.rrect(x - s * 0.1f + i * s * 0.08f, y - h + b, s * 0.045f, h * 2f, s * 0.02f, 0xFFFFFF, 0.9f); }
                break; }
            case 322: { for (int i = 0; i < 3; i++) {   // moe_group: several characters in one scene: three coral/orange bubbles taking turns
                    float u = clamp(frac(t * 0.4f) * 3f - i * 0.6f, 0f, 1f), bx = x + (i - 1) * s * 0.25f, by = y + (i == 1 ? -s * 0.1f : s * 0.1f), w = 0.4f + 0.6f * u;
                    bubble(p, bx, by, s * 0.34f * w, s * 0.26f * w, i == 0 ? 0xFF7A59 : i == 1 ? 0xFF9F0A : 0xFF5E7E, u);
                    p.circ(bx, by, s * 0.035f * u, 0xFFFFFF, u); }
                star4(p, x + s * 0.36f, y - s * 0.32f, s * 0.06f * abs(sin(t * 3.5f)), 0xFFD60A, 1f); break; }
            case 323: { float k = frac(t * 0.3f);   // yt_video: a new video: a thumbnail with a sliding progress bar, a bell rings above
                p.rrect(x - s * 0.36f, y - s * 0.2f, s * 0.72f, s * 0.42f, s * 0.06f, 0x2C2C2E, 1f);
                p.rrect(x - s * 0.32f, y - s * 0.16f, s * 0.64f, s * 0.3f, s * 0.04f, 0x5E5CE6, 0.85f);
                p.poly(new float[]{x - s * 0.32f, y + s * 0.14f, x - s * 0.12f, y - s * 0.04f, x + s * 0.02f, y + s * 0.14f}, 0x30D158, 0.9f); p.circ(x + s * 0.16f, y - s * 0.06f, s * 0.05f, 0xFFD60A, 1f);
                p.rrect(x - s * 0.32f, y + s * 0.17f, s * 0.64f, s * 0.025f, s * 0.012f, 0x555555, 1f); p.rrect(x - s * 0.32f, y + s * 0.17f, s * 0.64f * k, s * 0.025f, s * 0.012f, 0xFF453A, 1f);
                float w = sin(t * 9f) * 0.25f * Math.max(0f, sin(t * 1.5f)); float bx = x + s * 0.34f, by = y - s * 0.3f;
                p.poly(new float[]{bx - s * 0.07f + w * s * 0.1f, by + s * 0.05f, bx + w * s * 0.05f, by - s * 0.07f, bx + s * 0.07f + w * s * 0.1f, by + s * 0.05f}, 0xFFFFFF, 1f); p.circ(bx + w * s * 0.1f, by + s * 0.07f, s * 0.02f, 0xFFFFFF, 1f); break; }
            case 324: { float k = frac(t * 0.6f), e = k < 0.7f ? 0f : (k - 0.7f) / 0.3f;   // yt_short: a tall short clip swipes up to the next one
                p.rrect(x - s * 0.16f, y - s * 0.38f, s * 0.32f, s * 0.76f, s * 0.07f, 0x2C2C2E, 1f);
                p.rrect(x - s * 0.13f, y - s * 0.34f - e * s * 0.68f, s * 0.26f, s * 0.68f, s * 0.05f, 0xFF375F, 1f - e);
                p.rrect(x - s * 0.13f, y - s * 0.34f + (1f - e) * s * 0.68f, s * 0.26f, s * 0.68f * e, s * 0.05f, 0xBF5AF2, e);
                p.line(x + s * 0.28f, y + s * 0.1f, x + s * 0.28f, y - s * 0.14f, s * 0.035f, 0xFFFFFF, 0.8f); p.poly(new float[]{x + s * 0.22f, y - s * 0.1f, x + s * 0.28f, y - s * 0.2f, x + s * 0.34f, y - s * 0.1f}, 0xFFFFFF, 0.8f); break; }
            case 325: { for (int i = 0; i < 2; i++) { float k = frac(t * 0.7f + i * 0.5f); p.arc(x, y - s * 0.06f, s * (0.12f + 0.2f * k), 200f, 140f, s * 0.035f, 0xFF453A, 1f - k); p.arc(x, y - s * 0.06f, s * (0.12f + 0.2f * k), 20f, 140f, s * 0.035f, 0xFF453A, 1f - k); }   // yt_live: a broadcast pulsing out, a LIVE pill under it
                p.circ(x, y - s * 0.06f, s * 0.08f * (0.85f + 0.15f * sin(t * 6f)), 0xFF453A, 1f);
                p.rrect(x - s * 0.17f, y + s * 0.2f, s * 0.34f, s * 0.13f, s * 0.065f, 0xFF453A, 1f); for (int i = 0; i < 3; i++) p.rrect(x - s * 0.1f + i * s * 0.075f, y + s * 0.25f, s * 0.05f, s * 0.03f, s * 0.01f, 0xFFFFFF, 0.9f); break; }
            case 326: { float k = frac(t * 0.25f);   // yt_premiere: a countdown ring running out, the clip starts
                p.ring(x, y, s * 0.3f, s * 0.05f, 0x3A3A3C, 1f); p.arc(x, y, s * 0.3f, -90f, 360f * (1f - k), s * 0.05f, 0xFF9F0A, 1f);
                p.poly(new float[]{x - s * 0.08f, y - s * 0.12f, x - s * 0.08f, y + s * 0.12f, x + s * 0.13f, y}, 0xFFFFFF, 0.5f + 0.5f * k); break; }
            case 327: { float u = 0.35f + 0.65f * clamp(frac(t * 0.45f) * 2f - 0.5f, 0f, 1f);   // yt_reply: your comment gets an answer: a second bubble slides in under it
                bubble(p, x - s * 0.12f, y - s * 0.14f, s * 0.5f, s * 0.28f, 0x8E8E93, 1f);
                for (int i = 0; i < 2; i++) p.rrect(x - s * 0.3f, y - s * 0.2f + i * s * 0.09f, s * (i == 0 ? 0.34f : 0.22f), s * 0.035f, s * 0.017f, 0xFFFFFF, 0.8f);
                bubble(p, x + s * 0.14f, y + s * 0.16f, s * 0.5f * (0.5f + 0.5f * u), s * 0.26f * (0.5f + 0.5f * u), 0x0A84FF, u);
                p.arc(x - s * 0.28f, y + s * 0.12f, s * 0.08f, 90f, 90f, s * 0.03f, 0xFFFFFF, 0.8f); break; }
            case 328: { float h = clamp(frac(t * 0.5f) * 2.2f, 0f, 1f), b = h < 1f ? 1f + 0.3f * sin(h * PI) : 1f;   // yt_heart: a heart lands on your comment
                bubble(p, x, y + s * 0.04f, s * 0.66f, s * 0.36f, 0x8E8E93, 1f);
                for (int i = 0; i < 2; i++) p.rrect(x - s * 0.24f, y - s * 0.02f + i * s * 0.1f, s * (i == 0 ? 0.48f : 0.3f), s * 0.04f, s * 0.02f, 0xFFFFFF, 0.8f);
                heart(p, x + s * 0.28f, y - s * 0.2f, s * 0.16f * b, 0xFF453A, h); break; }
            case 329: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.35f) * 2f - i * 0.2f, 0f, 1f), w = s * (i == 0 ? 0.5f : i == 1 ? 0.32f : 0.2f) * k;   // yt_post: a channel's post: a poll filling in
                    p.rrect(x - s * 0.3f, y - s * 0.22f + i * s * 0.16f, s * 0.6f, s * 0.11f, s * 0.05f, 0x3A3A3C, 1f); p.rrect(x - s * 0.3f, y - s * 0.22f + i * s * 0.16f, w, s * 0.11f, s * 0.05f, i == 0 ? 0x0A84FF : 0x636366, 1f); }
                p.circ(x + s * 0.36f, y - s * 0.32f, s * 0.05f, 0xFFD60A, 0.6f + 0.4f * sin(t * 4f)); break; }
            case 330: { float k = clamp(frac(t * 0.3f) * 1.6f, 0f, 1f);   // yt_milestone: a counter climbs and confetti pops
                for (int i = 0; i < 4; i++) { float hh = s * (0.1f + 0.1f * i) * (0.3f + 0.7f * k); p.rrect(x - s * 0.28f + i * s * 0.15f, y + s * 0.26f - hh, s * 0.1f, hh, s * 0.03f, i == 3 ? 0x30D158 : 0x0A84FF, 1f); }
                for (int i = 0; i < 6; i++) { float a = i * 1.05f, r = s * (0.1f + 0.25f * k); if (k >= 1f) p.circ(x + s * 0.2f + cos(a) * r * 0.6f, y - s * 0.22f + sin(a) * r * 0.5f, s * 0.025f, i % 2 == 0 ? 0xFFD60A : 0xFF375F, 1f - frac(t * 0.3f)); }
                star4(p, x + s * 0.2f, y - s * 0.22f, s * 0.08f * k, 0xFFD60A, 1f); break; }
            case 331: { float k = frac(t * 0.6f), j = k < 0.3f ? sin(k / 0.3f * PI) : 0f;   // rd_upvote: an up arrow bounces, the count goes up
                p.glow(x, y - s * 0.04f, s * 0.3f, 0xFF6A00, 0.35f + 0.3f * j);
                p.poly(new float[]{x, y - s * 0.3f - j * s * 0.08f, x + s * 0.22f, y - s * 0.04f - j * s * 0.08f, x + s * 0.09f, y - s * 0.04f - j * s * 0.08f, x + s * 0.09f, y + s * 0.18f - j * s * 0.08f, x - s * 0.09f, y + s * 0.18f - j * s * 0.08f, x - s * 0.09f, y - s * 0.04f - j * s * 0.08f, x - s * 0.22f, y - s * 0.04f - j * s * 0.08f}, 0xFF6A00, 1f);
                for (int i = 0; i < 3; i++) p.rrect(x - s * 0.14f + i * s * 0.1f, y + s * 0.28f, s * 0.07f, s * 0.05f, s * 0.02f, 0xFFFFFF, 0.5f + 0.5f * (i == 2 ? j : 1f)); break; }
            case 332: { float k = clamp(frac(t * 0.35f) * 1.5f, 0f, 1f);   // rd_trending: a line rising steeply, a flame at its tip
                float[] pts = new float[]{x - s * 0.34f, y + s * 0.22f, x - s * 0.14f, y + s * 0.1f, x, y + s * 0.16f, x + s * 0.24f, y - s * 0.2f};
                float nn = 1f + k * 3f; for (int i = 0; i < 3; i++) if (i < nn) p.line(pts[i * 2], pts[i * 2 + 1], pts[i * 2 + 2], pts[i * 2 + 3], s * 0.05f, 0xFF6A00, 1f);
                if (k >= 1f) { float f2 = 1f + 0.15f * sin(t * 8f); p.circ(x + s * 0.24f, y - s * 0.2f, s * 0.08f * f2, 0xFF9F0A, 1f); p.poly(new float[]{x + s * 0.17f, y - s * 0.2f, x + s * 0.24f, y - s * 0.38f * f2, x + s * 0.31f, y - s * 0.2f}, 0xFF9F0A, 1f); p.circ(x + s * 0.24f, y - s * 0.19f, s * 0.04f, 0xFFD60A, 1f); } break; }
            case 333: { float lx = sin(t * 1.6f) * s * 0.05f;   // li_profile_view: someone looked at your profile: an eye over a profile card
                p.rrect(x - s * 0.3f, y - s * 0.12f, s * 0.6f, s * 0.42f, s * 0.06f, 0x2C2C2E, 1f); p.circ(x - s * 0.15f, y + s * 0.04f, s * 0.07f, 0x0A84FF, 1f);
                p.rrect(x - s * 0.02f, y, s * 0.24f, s * 0.04f, s * 0.02f, 0xFFFFFF, 0.8f); p.rrect(x - s * 0.02f, y + s * 0.08f, s * 0.16f, s * 0.04f, s * 0.02f, 0xFFFFFF, 0.5f);
                float bl = abs(sin(t * 0.9f)) > 0.97f ? 0.2f : 1f;
                p.poly(new float[]{x - s * 0.2f, y - s * 0.26f, x, y - s * (0.26f + 0.1f * bl), x + s * 0.2f, y - s * 0.26f, x, y - s * (0.26f - 0.1f * bl)}, 0xFFFFFF, 1f);
                p.circ(x + lx, y - s * 0.26f, s * 0.055f * bl, 0x0A84FF, 1f); break; }
            case 334: { float b = abs(sin(t * 2.5f)) * s * 0.03f;   // li_job: a job for you: a briefcase with a sparkle
                p.rrect(x - s * 0.1f, y - s * 0.24f - b, s * 0.2f, s * 0.1f, s * 0.04f, 0x8E5A2B, 1f); p.rrect(x - s * 0.06f, y - s * 0.21f - b, s * 0.12f, s * 0.05f, s * 0.02f, 0x1C1C1E, 1f);
                p.rrect(x - s * 0.32f, y - s * 0.16f - b, s * 0.64f, s * 0.4f, s * 0.07f, 0xB07A3E, 1f); p.rrect(x - s * 0.32f, y - s * 0.02f - b, s * 0.64f, s * 0.04f, s * 0.01f, 0x8E5A2B, 1f);
                p.rrect(x - s * 0.05f, y - s * 0.04f - b, s * 0.1f, s * 0.08f, s * 0.02f, 0xFFD60A, 1f);
                star4(p, x + s * 0.34f, y - s * 0.28f, s * 0.07f * abs(sin(t * 3f)), 0x0A84FF, 1f); break; }
            case 335: { float a = t * 1.6f, mx = x + cos(a) * s * 0.1f, my = y + sin(a) * s * 0.06f;   // ai_research: a report done: pages stacked, a lens sweeping over them, a tick
                for (int i = 2; i >= 0; i--) p.rrect(x - s * 0.26f + i * s * 0.05f, y - s * 0.3f + i * s * 0.04f, s * 0.4f, s * 0.52f, s * 0.05f, i == 0 ? 0xF2F2F7 : 0x8E8E93, i == 0 ? 1f : 0.5f);
                for (int i = 0; i < 4; i++) p.rrect(x - s * 0.21f, y - s * 0.2f + i * s * 0.09f, s * (i % 2 == 0 ? 0.3f : 0.22f), s * 0.03f, s * 0.015f, 0x8E8E93, 1f);
                p.ring(mx + s * 0.08f, my, s * 0.1f, s * 0.035f, 0xBF5AF2, 1f); p.line(mx + s * 0.15f, my + s * 0.07f, mx + s * 0.24f, my + s * 0.16f, s * 0.045f, 0xBF5AF2, 1f);
                star4(p, x + s * 0.3f, y - s * 0.32f, s * 0.07f * (0.5f + 0.5f * abs(sin(t * 3f))), 0x64D2FF, 1f); break; }
            case 336: { float k = clamp(frac(t * 0.4f) * 1.5f, 0f, 1f);   // ai_image: a picture appearing out of a sparkle
                p.rrect(x - s * 0.3f, y - s * 0.26f, s * 0.6f, s * 0.52f, s * 0.07f, 0x2C2C2E, 1f);
                p.rrect(x - s * 0.26f, y - s * 0.22f, s * 0.52f, s * 0.44f, s * 0.05f, 0x5E5CE6, 0.2f + 0.8f * k);
                p.poly(new float[]{x - s * 0.26f, y + s * 0.22f, x - s * 0.06f, y + s * 0.22f - s * 0.24f * k, x + s * 0.1f, y + s * 0.22f}, 0x30D158, k);
                p.circ(x + s * 0.12f, y - s * 0.08f, s * 0.06f, 0xFFD60A, k);
                star4(p, x + s * 0.3f - k * s * 0.1f, y - s * 0.28f + k * s * 0.1f, s * 0.1f * (1f - 0.6f * k), 0xFFFFFF, 1f); break; }
            case 337: { float k = frac(t * 0.4f);   // ai_video: a clip made from a prompt: frames sliding past, a sparkle on the play button
                for (int i = 0; i < 3; i++) { float fx = x - s * 0.4f + ((i * 0.33f + k) % 1f) * s * 0.8f; p.rrect(fx - s * 0.12f, y - s * 0.16f, s * 0.24f, s * 0.32f, s * 0.04f, i == 0 ? 0x5E5CE6 : i == 1 ? 0xBF5AF2 : 0x64D2FF, 0.35f); }
                p.circ(x, y, s * 0.15f, 0xFFFFFF, 1f); p.poly(new float[]{x - s * 0.05f, y - s * 0.07f, x - s * 0.05f, y + s * 0.07f, x + s * 0.08f, y}, 0x5E5CE6, 1f);
                star4(p, x + s * 0.16f, y - s * 0.16f, s * 0.07f * abs(sin(t * 3.5f)), 0xFFD60A, 1f); break; }
            case 338: { for (int i = 0; i < 3; i++) { float k = clamp(frac(t * 0.35f) * 3f - i * 0.7f, 0f, 1f), ry = y - s * 0.2f + i * s * 0.17f;   // ai_task: a task the assistant ran by itself: items ticked one by one
                    p.ring(x - s * 0.24f, ry, s * 0.06f, s * 0.025f, 0x8E8E93, 1f - k); p.circ(x - s * 0.24f, ry, s * 0.07f, 0x30D158, k);
                    if (k > 0.5f) p.polyline(new float[]{x - s * 0.27f, ry, x - s * 0.245f, ry + s * 0.025f, x - s * 0.2f, ry - s * 0.03f}, s * 0.022f, 0xFFFFFF, 1f);
                    p.rrect(x - s * 0.12f, ry - s * 0.02f, s * (i == 1 ? 0.3f : 0.4f), s * 0.04f, s * 0.02f, 0xFFFFFF, 0.5f + 0.4f * k); }
                star4(p, x + s * 0.34f, y - s * 0.32f, s * 0.06f * abs(sin(t * 3f)), 0xBF5AF2, 1f); break; }
            case 339: { float k = frac(t * 0.5f);   // ai_code: code written and checks passing: a terminal, lines typing, a green tick
                p.rrect(x - s * 0.36f, y - s * 0.26f, s * 0.72f, s * 0.52f, s * 0.06f, 0x1C1C1E, 1f); p.rrect(x - s * 0.36f, y - s * 0.26f, s * 0.72f, s * 0.08f, s * 0.04f, 0x3A3A3C, 1f);
                for (int i = 0; i < 3; i++) p.circ(x - s * 0.31f + i * s * 0.05f, y - s * 0.22f, s * 0.015f, i == 0 ? 0xFF453A : i == 1 ? 0xFFD60A : 0x30D158, 1f);
                p.line(x - s * 0.3f, y - s * 0.1f, x - s * 0.24f, y - s * 0.06f, s * 0.025f, 0x30D158, 1f); p.line(x - s * 0.24f, y - s * 0.06f, x - s * 0.3f, y - s * 0.02f, s * 0.025f, 0x30D158, 1f);
                for (int i = 0; i < 3; i++) { float w = clamp(k * 3f - i, 0f, 1f); p.rrect(x - s * 0.18f, y - s * 0.08f + i * s * 0.08f, s * (i == 1 ? 0.3f : 0.42f) * w, s * 0.035f, s * 0.017f, i == 1 ? 0x64D2FF : 0xBF5AF2, 0.9f); }
                if (k > 0.8f) { p.circ(x + s * 0.28f, y + s * 0.2f, s * 0.09f, 0x30D158, 1f); p.polyline(new float[]{x + s * 0.24f, y + s * 0.2f, x + s * 0.27f, y + s * 0.24f, x + s * 0.32f, y + s * 0.16f}, s * 0.025f, 0xFFFFFF, 1f); } break; }
            case 340: { float k = clamp(frac(t * 0.33f) * 2.4f, 0f, 1f), e = k * k * (3f - 2f * k);   // bt_earbuds: Apple-style connect: the case lid swings up, both buds rise out and lean apart, a ring pulses
                for (int i = 0; i < 2; i++) { float r2 = frac(t * 0.6f + i * 0.5f); p.ring(x, y, s * (0.32f + 0.14f * r2), s * 0.018f, 0x0A84FF, (1f - r2) * 0.55f * e); }
                p.rrect(x - s * 0.2f, y + s * 0.14f - e * s * 0.3f, s * 0.4f, s * 0.3f * e + s * 0.02f, s * 0.08f, 0x636366, 0.55f);   // the lid, swung up behind
                for (int i = 0; i < 2; i++) { float d = i == 0 ? -1f : 1f, hx = x + d * s * (0.05f + 0.12f * e), hy = y + s * 0.1f - e * s * 0.3f;
                    p.line(hx, hy + s * 0.04f, hx - d * s * 0.03f, hy + s * 0.24f, s * 0.055f, 0xFFFFFF, 1f);   // stem
                    p.circ(hx + d * s * 0.012f, hy, s * 0.08f, 0xFFFFFF, 1f); }   // ear tip
                p.rrect(x - s * 0.24f, y + s * 0.14f, s * 0.48f, s * 0.2f, s * 0.09f, 0xE5E5EA, 1f);   // the case, in front of the stems
                p.circ(x, y + s * 0.23f, s * 0.02f, 0x30D158, 0.6f + 0.4f * sin(t * 4f)); break; }   // the status light
            case 341: { float b = sin(t * 2.2f) * s * 0.015f, k = frac(t * 0.5f);   // bt_overear: headphones settle on, sound waves on both sides
                p.arc(x, y + s * 0.04f + b, s * 0.26f, 200f, 140f, s * 0.06f, 0xE5E5EA, 1f);
                for (int i = 0; i < 2; i++) { float d = i == 0 ? -1f : 1f; p.rrect(x + d * s * 0.26f - s * 0.08f, y - s * 0.02f + b, s * 0.16f, s * 0.26f, s * 0.07f, 0xF2F2F7, 1f); p.rrect(x + d * s * 0.26f - s * 0.04f, y + s * 0.02f + b, s * 0.08f, s * 0.18f, s * 0.04f, 0x8E8E93, 1f);
                    p.arc(x + d * s * 0.3f, y + s * 0.11f + b, s * (0.14f + 0.08f * k), d > 0 ? -40f : 140f, 80f, s * 0.025f, 0x0A84FF, 1f - k); }
                break; }
            case 342: { float pu = abs(sin(t * 5f));   // bt_speaker: a speaker cone thumping, waves going out
                p.rrect(x - s * 0.18f, y - s * 0.3f, s * 0.36f, s * 0.6f, s * 0.08f, 0x3A3A3C, 1f);
                p.circ(x, y + s * 0.08f, s * (0.12f + 0.015f * pu), 0x1C1C1E, 1f); p.ring(x, y + s * 0.08f, s * (0.12f + 0.015f * pu), s * 0.02f, 0x8E8E93, 1f); p.circ(x, y + s * 0.08f, s * 0.04f, 0x636366, 1f);
                p.circ(x, y - s * 0.17f, s * 0.05f, 0x1C1C1E, 1f);
                for (int i = 0; i < 2; i++) { float k = frac(t * 0.7f + i * 0.5f); p.arc(x, y + s * 0.08f, s * (0.24f + 0.12f * k), -40f, 80f, s * 0.025f, 0x0A84FF, 1f - k); p.arc(x, y + s * 0.08f, s * (0.24f + 0.12f * k), 140f, 80f, s * 0.025f, 0x0A84FF, 1f - k); }
                break; }
            case 343: { float k = frac(t * 0.6f), b = sin(t * 6f) * s * 0.006f;   // bt_car: the car connects: a car with a link pulsing above it
                p.rrect(x - s * 0.34f, y + b, s * 0.68f, s * 0.18f, s * 0.07f, 0x0A84FF, 1f);
                p.poly(new float[]{x - s * 0.22f, y + b, x - s * 0.13f, y - s * 0.13f + b, x + s * 0.13f, y - s * 0.13f + b, x + s * 0.22f, y + b}, 0x0A84FF, 1f);
                p.poly(new float[]{x - s * 0.17f, y - s * 0.01f + b, x - s * 0.11f, y - s * 0.1f + b, x - s * 0.01f, y - s * 0.1f + b, x - s * 0.01f, y - s * 0.01f + b}, 0xCDE6FF, 0.9f);
                p.poly(new float[]{x + s * 0.02f, y - s * 0.01f + b, x + s * 0.02f, y - s * 0.1f + b, x + s * 0.11f, y - s * 0.1f + b, x + s * 0.17f, y - s * 0.01f + b}, 0xCDE6FF, 0.9f);
                for (int i = 0; i < 2; i++) { float wx = x + (i == 0 ? -s * 0.2f : s * 0.2f); p.circ(wx, y + s * 0.19f, s * 0.07f, 0x1C1C1E, 1f); p.circ(wx, y + s * 0.19f, s * 0.03f, 0x8E8E93, 1f); }
                p.arc(x, y - s * 0.2f, s * (0.08f + 0.12f * k), 220f, 100f, s * 0.025f, 0xFFFFFF, 1f - k); p.circ(x, y - s * 0.2f, s * 0.025f, 0xFFFFFF, 1f); break; }
            case 278: {   // song_found: a song was recognised (Shazam, SoundHound, Pixel's Now Playing): rings of sound go out, the note answers
                for (int i = 0; i < 3; i++) { float k = frac(t * 0.55f + i / 3f); p.ring(x, y, s * (0.2f + 0.3f * k), s * (0.018f + 0.028f * (1f - k)), i == 1 ? 0xBF5AF2 : 0x64D2FF, 0.95f * (1f - k) * Math.min(1f, k * 6f)); }
                float b = 1f + 0.08f * sin(t * 4.2f), nx = x - s * 0.015f, ny = y + s * 0.01f;
                p.glow(nx, ny, s * 0.3f, 0x5E5CE6, 0.55f + 0.15f * sin(t * 4.2f));
                float h = s * 0.058f * b;
                p.circ(nx - s * 0.085f, ny + s * 0.085f, h, 0xFFFFFF, 1f); p.circ(nx + s * 0.075f, ny + s * 0.055f, h, 0xFFFFFF, 1f);
                p.line(nx - s * 0.035f, ny + s * 0.085f, nx - s * 0.035f, ny - s * 0.11f, s * 0.034f, 0xFFFFFF, 1f);
                p.line(nx + s * 0.125f, ny + s * 0.055f, nx + s * 0.125f, ny - s * 0.14f, s * 0.034f, 0xFFFFFF, 1f);
                p.line(nx - s * 0.035f, ny - s * 0.11f, nx + s * 0.125f, ny - s * 0.14f, s * 0.055f, 0xFFFFFF, 1f);
                break; }
            default: { p.circ(x, y, s * 0.2f, 0xFFFFFF, 0.5f + 0.5f * sin(t * 3f)); }
        }
    }

}
