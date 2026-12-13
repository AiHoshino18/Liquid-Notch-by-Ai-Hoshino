#!/usr/bin/env python3
"""Turns tools/lively.src (a small Java-like drawing language) into the phone code (Lively.java)
and the preview code (lively.js), so the app and its previews draw exactly the same animations."""
import re, sys, os
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
src = open(os.path.join(root, 'tools', 'lively.src'), encoding='utf-8').read()
NAMES = [n for line in re.findall(r'// ICONS\d*: (.*)', src) for n in line.split()]

JAVA_HEAD = '''package com.liquid.notch;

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
    static final String[] NAMES = {@NAMES@};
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

'''
JS_HEAD = '''/* GENERATED from tools/lively.src by tools/lively_gen.py: the same animations as the phone (Lively.java), for previews. */
window.Lively = (function () {
const PI = Math.PI, sin = Math.sin, cos = Math.cos, min = Math.min, max = Math.max, fl = Math.floor;
const abs = Math.abs, ix = Math.floor, frac = v => v - Math.floor(v), clamp = (v, a, b) => Math.max(a, Math.min(b, v));
const hash = n => { const v = Math.fround(Math.sin(n * 12.9898 + 4.1414) * 43758.547); return v - Math.floor(v); };
const rgba = (c, a) => `rgba(${c >> 16 & 255},${c >> 8 & 255},${c & 255},${Math.max(0, Math.min(1, a))})`;
const MIX = {};
function hsv2(h, s, v) { h = ((h % 360) + 360) % 360; const c = v * s, x = c * (1 - Math.abs((h / 60) % 2 - 1)), m = v - c; const [r, g, b] = h < 60 ? [c, x, 0] : h < 120 ? [x, c, 0] : h < 180 ? [0, c, x] : h < 240 ? [0, x, c] : h < 300 ? [x, 0, c] : [c, 0, x]; return (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255); }
function mix(col) {
  if (col in MIX) return MIX[col];
  const r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255, mx = Math.max(r, g, b), mn = Math.min(r, g, b), v = mx / 255, s = mx ? (mx - mn) / mx : 0; let h = 0;
  if (mx !== mn) { const d = mx - mn; h = mx === r ? ((g - b) / d) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4; h *= 60; if (h < 0) h += 360; }
  return MIX[col] = s < 0.3 || v < 0.25 ? null : [hsv2(h - 14, s * 0.85, Math.min(1, v * 1.12 + 0.1)), col, hsv2(h + 16, Math.min(1, s * 1.15), v * 0.8)];
}
function fillOf(c, col, a, x0, y0, x1, y1) { const m = Math.max(x1 - x0, y1 - y0) >= 9 ? mix(col & 0xFFFFFF) : null; if (!m) return rgba(col, a); const g = c.createLinearGradient(x0, y0, x1, y1); g.addColorStop(0, rgba(m[0], a)); g.addColorStop(0.45, rgba(m[1], a)); g.addColorStop(1, rgba(m[2], a)); return g; }
const PALS = [[0x5E5CE6, 0xBF5AF2], [0x0A84FF, 0x64D2FF], [0xFF375F, 0xFF9F0A], [0x30D158, 0x64D2FF], [0xBF5AF2, 0xFF375F], [0xFF9F0A, 0xFFD60A], [0x5AC8FA, 0x5E5CE6], [0x34C759, 0xFFD60A]];
function palFor(id) {
  if (id < 0 || id === undefined) return null; const n = NAMES_[id] || '';
  if (n === 'incognito_tabs') return null;
  if (n.endsWith('_off') || n === 'app_removed' || n === 'unplug') return [0x5B6B8C, 0x9BB0D6];
  if (id >= 249) return [0x25D366, 0x128C7E]; if (id >= 232) return [0xA033FF, 0x0099FF]; if (id >= 207) return [0x2AABEE, 0x7B61FF]; if (id >= 186) return [0x5865F2, 0xEB459E];
  if (id >= 167) return [0xA05DCD, 0x0EADFF]; if (id >= 145) return [0xD62976, 0xFA7E1E];
  if (id >= 129) return id % 2 == 0 ? PALS[0] : [0xFF453A, 0xFF9F0A]; if (id >= 118) return id % 2 == 0 ? PALS[5] : PALS[4]; if (id >= 98) return id % 2 == 0 ? [0xFF375F, 0xFF6B6B] : PALS[7];
  if (id >= 80) return id % 2 == 0 ? PALS[6] : PALS[1]; if (id >= 60) return id % 2 == 0 ? PALS[2] : PALS[7]; if (id >= 40) return id % 2 == 0 ? PALS[1] : PALS[4];
  return PALS[(id * 3) % PALS.length];
}
function hsvOf(col) { const r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255, mx = Math.max(r, g, b), mn = Math.min(r, g, b); let h = 0; if (mx !== mn) { const d = mx - mn; h = mx === r ? ((g - b) / d) % 6 : mx === g ? (b - r) / d + 2 : (r - g) / d + 4; h *= 60; if (h < 0) h += 360; } return [h, mx ? (mx - mn) / mx : 0, mx / 255]; }
const TC = new Map();
function tcOf(id, pal, col) {
  if (!pal) return col; const rgb = col & 0xFFFFFF, key = id * 16777216 + rgb; if (TC.has(key)) return TC.get(key);
  const q = hsvOf(rgb); let out = rgb;
  if (q[1] < 0.25 && q[2] > 0.08 && q[2] < 0.97) { const qa = hsvOf(pal[0]), qb = hsvOf(pal[1]); out = q[2] < 0.35 ? hsv2(qa[0], 0.72, 0.2 + q[2] * 0.7) : q[2] > 0.75 ? hsv2(qb[0], 0.42, 1) : hsv2(qa[0], 0.78, 0.95); }
  TC.set(key, out); return out;
}
function Pen(ctx) { this.c = ctx; this.prog = -1; }
Pen.prototype = {
  tint(id) { this.tid = id; this.pal = palFor(id); this.wh = false; },
  tintPal(a, b, w) { this.tid = -2 - ((a & 0xFFFF) ^ (b << 4)) - (w ? 1 << 22 : 0); this.pal = [a, b]; this.wh = w; },
  tc(col) { if (this.wh && this.pal) { const q = hsvOf(col & 0xFFFFFF); if (q[1] < 0.25 && q[2] >= 0.9) return hsv2(hsvOf(this.pal[1])[0], 0.34, 1); } return tcOf(this.tid, this.pal, col); },
  tcS(col) { if (this.pal && (col & 0xFFFFFF) === 0xFFFFFF) return hsv2(hsvOf(this.pal[1])[0], 0.3, 1); return this.tc(col); },
  circ(x, y, r, col, a) { col = this.tc(col); if (r <= 0 || a <= 0) return; const c = this.c; c.fillStyle = fillOf(c, col, a, x - r, y - r, x + r, y + r); c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.fill(); },
  ring(x, y, r, w, col, a) { col = this.tcS(col); if (r <= 0 || a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.stroke(); },
  line(x1, y1, x2, y2, w, col, a) { col = this.tcS(col); if (a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); c.moveTo(x1, y1); c.lineTo(x2, y2); c.stroke(); },
  arc(x, y, r, start, sweep, w, col, a) { col = this.tcS(col); if (a <= 0 || r <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); const s0 = start * PI / 180, s1 = (start + sweep) * PI / 180; c.arc(x, y, r, s0, s1, sweep < 0); c.stroke(); },
  rrect(x, y, w, h, r, col, a) { col = this.tc(col); if (a <= 0 || w <= 0 || h <= 0) return; const c = this.c; c.fillStyle = fillOf(c, col, a, x, y, x + w, y + h); c.beginPath(); c.roundRect(x, y, w, h, Math.min(r, w / 2, h / 2)); c.fill(); },
  rrectS(x, y, w, h, r, lw, col, a) { col = this.tcS(col); if (a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = lw; c.beginPath(); c.roundRect(x, y, w, h, r); c.stroke(); },
  poly(p, col, a) { col = this.tc(col); if (a <= 0) return; const c = this.c; let x0 = p[0], x1 = p[0], y0 = p[1], y1 = p[1]; for (let i = 2; i + 1 < p.length; i += 2) { x0 = Math.min(x0, p[i]); x1 = Math.max(x1, p[i]); y0 = Math.min(y0, p[i + 1]); y1 = Math.max(y1, p[i + 1]); } c.fillStyle = fillOf(c, col, a, x0, y0, x1, y1); c.beginPath(); c.moveTo(p[0], p[1]); for (let i = 2; i + 1 < p.length; i += 2) c.lineTo(p[i], p[i + 1]); c.closePath(); c.fill(); },
  polyline(p, w, col, a) { col = this.tcS(col); if (a <= 0) return; const c = this.c; c.strokeStyle = rgba(col, a); c.lineWidth = w; c.lineCap = 'round'; c.lineJoin = 'round'; c.beginPath(); c.moveTo(p[0], p[1]); for (let i = 2; i + 1 < p.length; i += 2) c.lineTo(p[i], p[i + 1]); c.stroke(); },
  glow(x, y, r, col, a) { col = this.tc(col); if (a <= 0 || r <= 0) return; const c = this.c, g = c.createRadialGradient(x, y, 0, x, y, r); g.addColorStop(0, rgba(col, a)); g.addColorStop(1, rgba(col, 0)); c.fillStyle = g; c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.fill(); },
  vgrad(x, y, w, h, c1, c2, a) { const c = this.c, g = c.createLinearGradient(0, y, 0, y + h); g.addColorStop(0, rgba(c1, a)); g.addColorStop(1, rgba(c2, a)); c.fillStyle = g; c.fillRect(x, y, w, h); },
  crescent(x, y, r, ox, oy, orr, col, a) { const c = this.c; c.save(); c.beginPath(); c.rect(x - r * 3, y - r * 3, r * 6, r * 6); c.arc(ox, oy, orr, 0, 2 * PI, true); c.clip('evenodd'); this.circ(x, y, r, col, a); c.restore(); },
  clipC(x, y, r) { const c = this.c; c.save(); c.beginPath(); c.arc(x, y, r, 0, 2 * PI); c.clip(); },
  rot(x, y, deg) { const c = this.c; c.save(); c.translate(x, y); c.rotate(deg * PI / 180); c.translate(-x, -y); },
  arcG(x, y, r, start, sweep, w, cols, rot, a) { if (a <= 0 || r <= 0) return; const c = this.c, g = c.createConicGradient(rot * PI / 180, x, y); cols.forEach((k, i) => g.addColorStop(i / cols.length, rgba(k, 1))); g.addColorStop(1, rgba(cols[0], 1)); c.save(); c.globalAlpha *= Math.max(0, Math.min(1, a)); c.strokeStyle = g; c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); c.arc(x, y, r, start * PI / 180, (start + sweep) * PI / 180); c.stroke(); c.restore(); },
  zoom(x, y, k) { const c = this.c; c.save(); c.translate(x, y); c.scale(k, k); c.translate(-x, -y); },
  back() { this.c.restore(); },
};
'''
JS_TAIL = '''
const SWEEP = new Set(["rotation", "app_updated", "refund", "timezone", "time_changed", "compass", "alarm_clock", "stopwatch", "globe", "mention", "watch", "ig_reel_audio", "dc_online", "dc_call", "tg_voice_chat", "tg_self_destruct", "sc_replay", "ms_location_live", "hourglass", "saver", "cool", "hot", "ig_story", "ig_close_friends", "ig_story_reply", "ig_mention_story", "ig_highlight", "ig_live", "story", "live", "sc_story", "sc_group_story", "sc_spotlight", "tg_story", "tg_live_story", "tg_video_message", "sync", "dc_voice_join", "dc_stream_live", "ig_note", "ms_note", "wa_status", "wa_video_note", "wa_live_location", "wa_disappearing", "wa_view_once"]), WIPE = new Set(["stocks_up", "stocks_down", "heart_rate", "typing", "comment", "tg_poll", "ms_poll", "todo", "news", "dc_forum", "dc_thread", "tg_topic", "train", "bus", "ride", "delivery_food", "out_for_delivery", "ms_seen", "sms", "email", "flight", "bike", "walking", "running", "steps", "tg_voice_message", "ms_voice", "voicemail", "podcast", "audiobook", "music_note", "ig_reel_audio", "video", "film", "tv", "sc_snap_video", "dc_soundboard", "message", "sms", "ms_message", "tg_message", "ig_dm", "sc_chat", "dc_dm", "wa_message", "wa_voice", "wa_video", "wa_group", "wa_reply", "wa_edited"]);
/** the same as the phone: a faded grey copy, its real colours over the part that is done (prog below 0: a band of colour runs over it) */
function progressIcon(ctx, id, x, y, s, t, prog, up, doneAge) {
  const n = NAMES_[id] || '', mode = SWEEP.has(n) ? 1 : WIPE.has(n) ? 2 : 0, p = new Pen(ctx), half = s * 0.56, r = s, W = 1e5;
  if (prog >= 1) { const a = doneAge || 0, pop = 1 + 0.12 * Math.exp(-a * 5) * Math.sin(a * 18); p.zoom(x, y, pop); icon(p, id, x, y, s, t); p.back(); return; }
  ctx.save(); ctx.filter = 'grayscale(1)'; ctx.globalAlpha = 0.32; icon(p, id, x, y, s, t); ctx.restore();
  ctx.save(); ctx.beginPath();
  if (mode == 1) { const st = prog < 0 ? t * 260 : -90, sw = prog < 0 ? 120 : 360 * prog; ctx.moveTo(x, y); ctx.arc(x, y, r, st * PI / 180, (st + Math.max(0.5, sw)) * PI / 180); ctx.closePath(); ctx.moveTo(x + s * 0.31, y); ctx.arc(x, y, s * 0.31, 0, 2 * PI); }
  else if (mode == 2) { if (prog < 0) { const bx = x - half - s * 0.3 + frac(t * 0.8) * (2 * half + s * 0.6); ctx.rect(bx - s * 0.3, -W, s * 0.6, 2 * W); } else { const lv = x - half + 2 * half * prog, amp = s * 0.03; ctx.moveTo(x - W, y - s); for (let i = 0; i <= 20; i++) ctx.lineTo(lv + Math.sin(t * 6 + i * 0.63) * amp, y - s + 2 * s * i / 20); ctx.lineTo(x - W, y + s); ctx.closePath(); } }
  else { if (prog < 0) { const u = frac(t * 0.8), by = up ? y + half + s * 0.3 - u * (2 * half + s * 0.6) : y - half - s * 0.3 + u * (2 * half + s * 0.6); ctx.rect(-W, by - s * 0.3, 2 * W, s * 0.6); }
         else { const lv = up ? y + half - 2 * half * prog : y - half + 2 * half * prog, amp = s * 0.03, edge = up ? y + W : y - W; ctx.moveTo(x - s, edge); for (let i = 0; i <= 20; i++) ctx.lineTo(x - s + 2 * s * i / 20, lv + Math.sin(t * 6 + i * 0.63) * amp); ctx.lineTo(x + s, edge); ctx.closePath(); } }
  ctx.clip(); icon(p, id, x, y, s, t); ctx.restore();
}
const NAMES_ = @JSNAMES@;
return { Pen, kindOf, weather, scene, ringer, wifi, buds, rec, pin, tick, callWaves, lowBattery, charge, icon, progressIcon, NAMES: @JSNAMES@ };
})();
'''
def to_js(code):
    c = code
    c = re.sub(r'static (?:void|int|float|boolean) (\w+)\(([^)]*)\)', lambda m: 'function %s(%s)' % (m.group(1), ', '.join(a.strip().split()[-1] for a in m.group(2).split(',') if a.strip())), c)
    for kw in ('new float[]{', 'new int[]{'):
        while kw in c:   # array literal: match its closing brace
            i = c.index(kw); j = i + len(kw); depth = 1
            while depth: depth += {'{': 1, '}': -1}.get(c[j], 0); j += 1
            c = c[:i] + '[' + c[i + len(kw):j - 1] + ']' + c[j:]
    c = re.sub(r'new float\[(\w+)\]', r'new Array(\1).fill(0)', c)
    c = re.sub(r'(float|int)\[\] ', 'let ', c)
    c = re.sub(r'\b(float|int|boolean) (?=\w+ =|\w+ <|\w+;)', 'let ', c)
    c = re.sub(r'(\d)f\b', r'\1', c)
    return c
JAVA_HEAD = JAVA_HEAD.replace('@NAMES@', ', '.join('"%s"' % n for n in NAMES))
JS_TAIL = JS_TAIL.replace('@JSNAMES@', '[' + ', '.join("'%s'" % n for n in NAMES) + ']')
java = JAVA_HEAD + '    // ======================= drawings (from lively.src) =======================\n' + '\n'.join('    ' + l if l.strip() else '' for l in src.split('\n')) + '\n}\n'
js = JS_HEAD + to_js(src) + JS_TAIL
open(os.path.join(root, 'app/src/main/java/com/liquid/notch/Lively.java'), 'w', encoding='utf-8').write(java)
open(os.path.join(root, 'app/src/main/assets/ui/lively.js'), 'w', encoding='utf-8').write(js)
print('Lively.java and lively.js written')
