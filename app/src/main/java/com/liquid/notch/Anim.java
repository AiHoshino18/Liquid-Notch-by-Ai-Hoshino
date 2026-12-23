package com.liquid.notch;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Matrix;
import android.os.SystemClock;
import android.view.View;

/** Animated drawings: music wave, charging styles, progress ring, edge-lighting border. They only animate while on screen. */
final class Anim {
    private Anim() {}
    // every animation redraws on the screen's own frame clock: 60, 90 or 120 frames a second, whatever the phone does

    /** Music wave: 0 bars, 1 line, 2 dots. Moves while playing, rests when paused. */
    static final class Wave extends View {
        int style, color; boolean playing; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final Path path = new Path();
        Wave(Context c, int style, int color) { super(c); this.style = style; this.color = color; p.setStrokeCap(Paint.Cap.ROUND); }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), t = SystemClock.uptimeMillis() / 1000f; int n = 5;
            p.setColor(color);
            // 0 Bars, 1 Line, 2 Dots, 3 Mirror, 4 Spectrum, 5 Pulse, 6 Double line, 7 Heartbeat, 8 Blocks
            if (style == 3 || style == 4) {   // Mirror: bars that grow up and down from the middle / Spectrum: 9 thin bars, a moving peak
                p.setStyle(Paint.Style.FILL); int m = style == 4 ? 9 : 6; float bw = w / (m * (style == 4 ? 1.6f : 1.9f)), gap = (w - m * bw) / (m - 1);
                for (int i = 0; i < m; i++) {
                    float k = !playing ? 0.14f : style == 4 ? 0.2f + 0.8f * (0.5f + 0.5f * (float) Math.sin(t * 5.2 - i * 0.7)) * (0.55f + 0.45f * Math.abs((float) Math.sin(t * (2.3 + i * 0.41))))
                                                 : 0.22f + 0.78f * Math.abs((float) Math.sin(t * (2.6 + i * 0.57) + i * 1.3));
                    float bh = Math.max(bw, h * 0.92f * k), x = i * (bw + gap);
                    if (style == 4) c.drawRoundRect(x, h - bh, x + bw, h, bw / 2, bw / 2, p);
                    else c.drawRoundRect(x, (h - bh) / 2, x + bw, (h + bh) / 2, bw / 2, bw / 2, p);
                }
            } else if (style == 5) {   // Pulse: rings that open out from a dot
                p.setStyle(Paint.Style.STROKE); float cx = w / 2, cy = h / 2, r0 = Math.min(w, h) / 2; p.setStrokeWidth(Math.max(1.5f, r0 * 0.12f));
                for (int i = 0; i < 3; i++) { float ph = playing ? ((t * 0.9f + i / 3f) % 1f) : 0.3f + i * 0.2f; p.setAlpha((int) (255 * (1 - ph) * (playing ? 1 : 0.5f))); c.drawCircle(cx, cy, r0 * (0.25f + 0.75f * ph), p); }
                p.setAlpha(255); p.setStyle(Paint.Style.FILL); c.drawCircle(cx, cy, r0 * 0.22f, p);
            } else if (style == 6 || style == 7) {   // Double line: two waves crossing / Heartbeat: a line with a beat that travels along
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(2, h * 0.08f));
                for (int k = 0; k < (style == 6 ? 2 : 1); k++) {
                    path.reset(); if (k == 1) p.setAlpha(140);
                    for (int x = 0; x <= w; x += 2) {
                        float y;
                        if (style == 7) { float pos = ((x / w) - (playing ? (t * 0.6f) % 1f : 0.5f)); pos -= Math.round(pos); float beat = Math.abs(pos) < 0.12f ? (float) Math.sin(pos / 0.12f * Math.PI * 2) : 0; y = h / 2 - beat * h * (playing ? 0.4f : 0.12f); }
                        else { float amp = playing ? h * 0.3f : h * 0.04f; y = h / 2 + amp * (float) Math.sin(x / w * Math.PI * 2.5 + t * (k == 0 ? 6 : -4.5f) + k * 1.4); }
                        if (x == 0) path.moveTo(x, y); else path.lineTo(x, y);
                    }
                    c.drawPath(path, p); p.setAlpha(255);
                }
            } else if (style == 8) {   // Blocks: a level meter of small squares
                p.setStyle(Paint.Style.FILL); int cols = 4, rows = 4; float cw = w / (cols * 1.5f), gx = (w - cols * cw) / (cols - 1), ch = h / (rows * 1.45f), gy = (h - rows * ch) / (rows - 1);
                for (int i = 0; i < cols; i++) {
                    int lit = playing ? 1 + (int) ((rows - 0.01f) * Math.abs((float) Math.sin(t * (3 + i * 0.8) + i))) : 1;
                    for (int j = 0; j < rows; j++) { p.setAlpha(j < lit ? 255 : 50); float y = h - (j + 1) * ch - j * gy; c.drawRoundRect(i * (cw + gx), y, i * (cw + gx) + cw, y + ch, ch * 0.3f, ch * 0.3f, p); }
                }
                p.setAlpha(255);
            } else if (style == 1) {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(2, h * 0.09f)); path.reset();
                for (int x = 0; x <= w; x += 2) { float amp = playing ? h * 0.32f * (0.6f + 0.4f * (float) Math.sin(t * 2.1 + x * 0.05)) : h * 0.04f;
                    float y = h / 2 + amp * (float) Math.sin(x / w * Math.PI * 3 + t * 7); if (x == 0) path.moveTo(x, y); else path.lineTo(x, y); }
                c.drawPath(path, p);
            } else {
                p.setStyle(Paint.Style.FILL); float bw = w / (n * 1.8f), gap = (w - n * bw) / (n - 1);
                for (int i = 0; i < n; i++) {
                    float k = playing ? 0.25f + 0.75f * Math.abs((float) Math.sin(t * (3.1 + i * 0.73) + i * 1.7)) : 0.18f;
                    float bh = Math.max(bw, h * 0.9f * k), x = i * (bw + gap);
                    if (style == 2) c.drawCircle(x + bw / 2, h / 2 - (bh - bw) / 2 * (i % 2 == 0 ? 1 : -1) * 0.5f, bw / 2 * (0.7f + 0.6f * k), p);
                    else c.drawRoundRect(x, (h - bh) / 2, x + bw, (h + bh) / 2, bw / 2, bw / 2, p);
                }
            }
            if (playing && isAttachedToWindow()) postInvalidateOnAnimation();
        }
        void set(boolean play, int col) { playing = play; color = col; invalidate(); }
    }

    /** Charging: 0 ring, 1 battery, 2 liquid, 3 pulse. small = in the island, big = expanded / full screen */
    static final class Charge extends View {
        int style, level, color; boolean charging = true; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF(); private final Path path = new Path();
        Charge(Context c, int style, int level, int color) { super(c); this.style = style; this.level = level; this.color = color; }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), s = Math.min(w, h), cx = w / 2, cy = h / 2, t = SystemClock.uptimeMillis() / 1000f, f = level / 100f;
            switch (style) {
                case 1: { // battery shape
                    float bw = Math.min(w, s * 1.7f), bh = bw * 0.5f, l = cx - bw / 2, tp = cy - bh / 2;
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(2, bh * 0.08f)); p.setColor(0x99FFFFFF);
                    r.set(l, tp, l + bw * 0.92f, tp + bh); c.drawRoundRect(r, bh * 0.22f, bh * 0.22f, p);
                    p.setStyle(Paint.Style.FILL); c.drawRoundRect(l + bw * 0.93f, cy - bh * 0.18f, l + bw, cy + bh * 0.18f, bh * 0.08f, bh * 0.08f, p);
                    float in = bh * 0.12f, pulse = charging ? 0.85f + 0.15f * (float) Math.sin(t * 4) : 1f; p.setColor(color); p.setAlpha((int) (255 * pulse));
                    c.drawRoundRect(l + in, tp + in, l + in + (bw * 0.92f - 2 * in) * Math.max(0.04f, f), tp + bh - in, bh * 0.14f, bh * 0.14f, p); p.setAlpha(255);
                    break; }
                case 2: { // liquid fill in a circle
                    float rad = s / 2 * 0.92f; c.save(); path.reset(); path.addCircle(cx, cy, rad, Path.Direction.CW); c.clipPath(path);
                    p.setStyle(Paint.Style.FILL); p.setColor(0x22FFFFFF); c.drawCircle(cx, cy, rad, p);
                    float top = cy + rad - 2 * rad * f; path.reset(); path.moveTo(cx - rad, cy + rad);
                    for (float x = -rad; x <= rad; x += Math.max(1, rad / 20)) path.lineTo(cx + x, top + rad * 0.07f * (float) Math.sin(x / rad * 6 + t * 5));
                    path.lineTo(cx + rad, cy + rad); path.close();
                    p.setShader(new LinearGradient(0, top, 0, cy + rad, Ui.lighten(color, 0.3f), color, Shader.TileMode.CLAMP)); c.drawPath(path, p); p.setShader(null);
                    c.restore(); break; }
                case 3: { // pulsing glow + bolt
                    float k = 0.5f + 0.5f * (float) Math.sin(t * 3.2);
                    p.setStyle(Paint.Style.FILL); p.setColor(color);
                    for (int i = 3; i >= 1; i--) { p.setAlpha((int) (40 * k / i + 20)); c.drawCircle(cx, cy, s / 2 * (0.55f + 0.15f * i * (0.6f + 0.4f * k)) * 0.9f, p); }
                    p.setAlpha(255); c.drawCircle(cx, cy, s * 0.3f, p); break; }
                default: { // the default: a liquid ring (waves inside that rise with the level, bubbles, a glowing arc with a travelling light)
                    float st = Math.max(3, s * 0.09f), rad = s / 2 - st, in = rad - st * 0.9f;
                    float breathe = charging ? 0.5f + 0.5f * (float) Math.sin(t * 2.2) : 0.3f;
                    // soft glow behind
                    p.setStyle(Paint.Style.FILL); p.setColor(color); p.setAlpha((int) (26 + 30 * breathe)); c.drawCircle(cx, cy, rad + st * 0.6f, p); p.setAlpha(255);
                    // liquid inside: two waves (a lighter one behind, slower), rising with the level
                    c.save(); path.reset(); path.addCircle(cx, cy, in, Path.Direction.CW); c.clipPath(path);
                    p.setColor(0x14FFFFFF); c.drawCircle(cx, cy, in, p);
                    float lvl = Math.max(0.06f, f), top = cy + in - 2 * in * lvl, amp = in * (charging ? 0.085f : 0.04f), step = Math.max(1, in / 18);
                    for (int layer = 0; layer < 2; layer++) {
                        float sp = layer == 0 ? 1.6f : 2.7f, ph = layer == 0 ? 1.3f : 0f, a2 = layer == 0 ? 0.45f : 1f, off = layer == 0 ? -amp * 0.6f : 0;
                        path.reset(); path.moveTo(cx - in, cy + in);
                        for (float x = -in; x <= in + step; x += step) path.lineTo(cx + x, top + off + amp * (float) Math.sin(x / in * (layer == 0 ? 4.2f : 5.6f) + t * sp + ph));
                        path.lineTo(cx + in, cy + in); path.close();
                        p.setShader(new LinearGradient(0, top - amp, 0, cy + in, Ui.lighten(color, 0.35f), color, Shader.TileMode.CLAMP)); p.setAlpha((int) (255 * a2)); c.drawPath(path, p); p.setShader(null); p.setAlpha(255);
                    }
                    if (charging) for (int k = 0; k < 5; k++) {   // bubbles rising through the liquid
                        float life = (t * (0.35f + 0.09f * k) + k * 0.37f) % 1f, bx = cx + in * 0.62f * (float) Math.sin(k * 2.1f + life * 3f), by = cy + in - (cy + in - top) * life;
                        if (by < top + amp) continue;
                        p.setColor(0xFFFFFFFF); p.setAlpha((int) (150 * (1 - life))); c.drawCircle(bx, by, Math.max(1f, in * (0.045f + 0.02f * (k % 3))), p);
                    }
                    p.setAlpha(255); c.restore();
                    // the ring: track, then the level arc in a sweep of the colour, with a light running along it
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(st); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(0x2EFFFFFF); c.drawCircle(cx, cy, rad, p);
                    r.set(cx - rad, cy - rad, cx + rad, cy + rad); float sweep = 360 * Math.max(0.03f, f);
                    p.setShader(new android.graphics.SweepGradient(cx, cy, new int[]{Ui.lighten(color, 0.45f), color, Ui.lighten(color, 0.45f)}, null));
                    c.save(); c.rotate(-90, cx, cy); c.drawArc(r, 0, sweep, false, p); c.restore(); p.setShader(null);
                    if (charging) { float ang = (float) Math.toRadians(-90 + sweep * ((t * 0.45f) % 1f)); p.setStyle(Paint.Style.FILL); p.setColor(0xFFFFFFFF); p.setAlpha((int) (140 + 110 * breathe)); c.drawCircle(cx + rad * (float) Math.cos(ang), cy + rad * (float) Math.sin(ang), st * 0.42f, p); p.setAlpha(255); }
                }
            }
            if (charging && isAttachedToWindow()) postInvalidateOnAnimation();
        }
        void set(int lvl, boolean ch) { level = lvl; charging = ch; invalidate(); }
    }

    /** Progress ring with an optional centre text (downloads, deliveries, Bluetooth battery) */
    static final class Ring extends View {
        int value = -1, color; String label = ""; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF();
        Ring(Context c, int color) { super(c); this.color = color; }
        @Override protected void onDraw(Canvas c) {
            float s = Math.min(getWidth(), getHeight()), st = Math.max(2.5f, s * 0.12f), rad = s / 2 - st, cx = getWidth() / 2f, cy = getHeight() / 2f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(st); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(0x33FFFFFF); c.drawCircle(cx, cy, rad, p);
            r.set(cx - rad, cy - rad, cx + rad, cy + rad); p.setColor(color);
            if (value < 0) { float a = (SystemClock.uptimeMillis() / 3f) % 360; c.drawArc(r, a, 90, false, p); if (isAttachedToWindow()) postInvalidateOnAnimation(); }
            else c.drawArc(r, -90, 3.6f * Math.min(100, value), false, p);
            if (!label.isEmpty()) { p.setStyle(Paint.Style.FILL); p.setColor(0xFFFFFFFF); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(s * 0.32f); c.drawText(label, cx, cy + s * 0.11f, p); }
        }
        void set(int v, String l) { value = v; label = l == null ? "" : l; invalidate(); }
    }

    /** Edge lighting ("flashy border"): a glowing line around the screen edge. colors: 0 rainbow, 1 app colour, 2 accent */
    static final class Border extends View {
        int width, speed, radius; int[] colors; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF(); private final Matrix m = new Matrix();
        private final long start = SystemClock.uptimeMillis(); long until; private SweepGradient sg; private float lastW, lastH;
        Border(Context c, int width, int speed, int radius, int[] colors, long until) { super(c); this.width = width; this.speed = speed; this.radius = radius; this.colors = colors; this.until = until; p.setStyle(Paint.Style.STROKE); }
        /** another notification while it glows: new colours, glow longer (no second window) */
        void renew(int[] cols, long newUntil) { colors = cols; until = Math.max(until, newUntil); sg = null; invalidate(); }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(); long now = SystemClock.uptimeMillis();
            if (sg == null || w != lastW || h != lastH) { int[] cs = new int[colors.length + 1]; System.arraycopy(colors, 0, cs, 0, colors.length); cs[colors.length] = colors[0]; sg = new SweepGradient(w / 2, h / 2, cs, null); lastW = w; lastH = h; }
            m.setRotate(((now - start) / 1000f) * speed * 3.6f, w / 2, h / 2); sg.setLocalMatrix(m); p.setShader(sg);
            float fade = Math.min(1f, Math.min((now - start) / 250f, (until - now) / 400f)); p.setAlpha((int) (255 * Math.max(0, fade)));
            float sw = Ui.dp(width); p.setStrokeWidth(sw); r.set(sw / 2, sw / 2, w - sw / 2, h - sw / 2);
            c.drawRoundRect(r, Ui.dp(radius), Ui.dp(radius), p);
            if (now < until && isAttachedToWindow()) postInvalidateOnAnimation();
        }
    }

    /** Camera ring: a battery ring and / or a pulsing notification light around the camera hole (shown while the island is hidden). */
    static final class CamRing extends View {
        int level = 50, light; boolean charging, battery, notify; float hole, width, gap;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF();
        CamRing(Context c) { super(c); p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); }
        @Override protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, t = SystemClock.uptimeMillis() / 1000f, rad = hole / 2 + gap + width / 2;
            p.setStrokeWidth(width); r.set(cx - rad, cy - rad, cx + rad, cy + rad);
            if (battery) {
                p.setColor(0x33FFFFFF); c.drawCircle(cx, cy, rad, p);
                p.setColor(level <= 20 ? 0xFFFF453A : charging ? 0xFF30D158 : 0xFFFFFFFF);
                c.save(); c.rotate(charging ? (t * 60) % 360 : 0, cx, cy); c.drawArc(r, -90, 3.6f * Math.max(2, level), false, p); c.restore();
            }
            if (notify) {
                float k = 0.5f + 0.5f * (float) Math.sin(t * 3); float nr = battery ? rad + width + gap / 2 : rad;
                p.setColor(light); p.setAlpha((int) (90 + 165 * k)); p.setStrokeWidth(width * (battery ? 0.8f : 1f)); c.drawCircle(cx, cy, nr, p); p.setAlpha(255);
            }
            if ((charging && battery || notify) && isAttachedToWindow()) postInvalidateOnAnimation();
        }
    }

    static final int[] RAINBOW = {0xFFFF375F, 0xFFFF9F0A, 0xFFFFD60A, 0xFF30D158, 0xFF64D2FF, 0xFF5E5CE6, 0xFFBF5AF2};
}
