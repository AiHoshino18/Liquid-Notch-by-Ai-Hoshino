package com.liquid.notch;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Small vector icons drawn in code (no image files): play, pause, next, previous, ±10 s, phone, end call, speaker, mute, bolt, lock, check, close, message. */
final class Glyph extends View {
    static final int PLAY = 0, PAUSE = 1, NEXT = 2, PREV = 3, REW = 4, FFW = 5, PHONE = 6, HANGUP = 7, SPEAKER = 8, MUTE = 9, BOLT = 10,
            LOCK = 11, UNLOCK = 12, CHECK = 13, CLOSE = 14, MSG = 15, CLOCK = 16, OPEN = 17, BELL = 18, UP = 19, DOWN = 20;
    private int kind; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final Path path = new Path(); private final RectF r = new RectF();
    float open;   // 0..1, used by the unlock animation (the shackle lifts)

    Glyph(Context c, int kind, int color) { super(c); this.kind = kind; p.setColor(color); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); }
    void set(int k) { if (k != kind) { kind = k; invalidate(); } }
    void color(int c) { p.setColor(c); invalidate(); }
    /** a soft shadow so the icon reads on a clear (transparent) island */
    void shadow() { setLayerType(LAYER_TYPE_SOFTWARE, null); p.setShadowLayer(Ui.dp(2.5f), 0, Ui.dp(1), 0xB3000000); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), s = Math.min(w, h), cx = w / 2, cy = h / 2, u = s / 24f;
        p.setStyle(Paint.Style.FILL); p.setStrokeWidth(2.2f * u); path.reset();
        switch (kind) {
            case PLAY: path.moveTo(cx - 5 * u, cy - 7 * u); path.lineTo(cx + 7 * u, cy); path.lineTo(cx - 5 * u, cy + 7 * u); path.close(); c.drawPath(path, p); break;
            case PAUSE: c.drawRoundRect(cx - 6 * u, cy - 7 * u, cx - 2 * u, cy + 7 * u, u, u, p); c.drawRoundRect(cx + 2 * u, cy - 7 * u, cx + 6 * u, cy + 7 * u, u, u, p); break;
            case NEXT: case PREV: {
                c.save(); if (kind == PREV) c.scale(-1, 1, cx, cy);
                path.moveTo(cx - 8 * u, cy - 6 * u); path.lineTo(cx, cy); path.lineTo(cx - 8 * u, cy + 6 * u); path.close();
                path.moveTo(cx, cy - 6 * u); path.lineTo(cx + 8 * u, cy); path.lineTo(cx, cy + 6 * u); path.close(); c.drawPath(path, p);
                c.restore(); break; }
            case REW: case FFW: {
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.8f * u); r.set(cx - 8 * u, cy - 8 * u, cx + 8 * u, cy + 8 * u);
                c.save(); if (kind == REW) c.scale(-1, 1, cx, cy);
                c.drawArc(r, -60, 300, false, p);
                p.setStyle(Paint.Style.FILL); path.moveTo(cx + 3 * u, cy - 11 * u); path.lineTo(cx + 8 * u, cy - 7.5f * u); path.lineTo(cx + 2.5f * u, cy - 5 * u); path.close(); c.drawPath(path, p);
                c.restore();
                p.setTextSize(7.5f * u); p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true); c.drawText("10", cx, cy + 2.7f * u, p); p.setFakeBoldText(false); break; }
            case PHONE: case HANGUP: {
                c.save(); c.rotate(kind == HANGUP ? 135 : 0, cx, cy);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4.2f * u); r.set(cx - 7 * u, cy - 7 * u, cx + 7 * u, cy + 7 * u);
                c.drawArc(r, 100, 160, false, p);
                p.setStyle(Paint.Style.FILL);
                c.rotate(-80, cx, cy); c.drawRoundRect(cx - 3.2f * u, cy - 10 * u, cx + 3.2f * u, cy - 5 * u, 1.5f * u, 1.5f * u, p);
                c.rotate(-160, cx, cy); c.drawRoundRect(cx - 3.2f * u, cy - 10 * u, cx + 3.2f * u, cy - 5 * u, 1.5f * u, 1.5f * u, p);
                c.restore(); break; }
            case SPEAKER: {
                path.moveTo(cx - 9 * u, cy - 3 * u); path.lineTo(cx - 5 * u, cy - 3 * u); path.lineTo(cx, cy - 8 * u); path.lineTo(cx, cy + 8 * u); path.lineTo(cx - 5 * u, cy + 3 * u); path.lineTo(cx - 9 * u, cy + 3 * u); path.close(); c.drawPath(path, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.8f * u);
                r.set(cx - 2 * u, cy - 5 * u, cx + 6 * u, cy + 5 * u); c.drawArc(r, -60, 120, false, p);
                r.set(cx - 3 * u, cy - 9 * u, cx + 10 * u, cy + 9 * u); c.drawArc(r, -60, 120, false, p); break; }
            case MUTE: {
                c.drawRoundRect(cx - 3.5f * u, cy - 9 * u, cx + 3.5f * u, cy + 2 * u, 3.5f * u, 3.5f * u, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.8f * u); r.set(cx - 7 * u, cy - 6 * u, cx + 7 * u, cy + 5 * u); c.drawArc(r, 0, 180, false, p);
                c.drawLine(cx, cy + 5 * u, cx, cy + 9 * u, p); c.drawLine(cx - 9 * u, cy - 9 * u, cx + 9 * u, cy + 9 * u, p); break; }
            case BOLT: path.moveTo(cx + 2 * u, cy - 11 * u); path.lineTo(cx - 7 * u, cy + 2 * u); path.lineTo(cx - 0.5f * u, cy + 2 * u); path.lineTo(cx - 2 * u, cy + 11 * u); path.lineTo(cx + 7 * u, cy - 2 * u); path.lineTo(cx + 0.5f * u, cy - 2 * u); path.close(); c.drawPath(path, p); break;
            case LOCK: case UNLOCK: {
                c.drawRoundRect(cx - 7 * u, cy - 1 * u, cx + 7 * u, cy + 10 * u, 2.5f * u, 2.5f * u, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f * u);
                float lift = (kind == UNLOCK ? 1f : open) * 4 * u, shift = (kind == UNLOCK ? 1f : open) * 7 * u;
                r.set(cx - 4.5f * u + shift, cy - 9 * u - lift, cx + 4.5f * u + shift, cy + 1 * u - lift);
                c.drawArc(r, 180, 180, false, p);
                c.drawLine(cx + 4.5f * u + shift, cy - 4 * u - lift, cx + 4.5f * u + shift, cy - 1 * u, p);
                if (shift < 0.5f * u) c.drawLine(cx - 4.5f * u, cy - 4 * u - lift, cx - 4.5f * u, cy - 1 * u, p);
                break; }
            case CHECK: p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.6f * u); path.moveTo(cx - 7 * u, cy); path.lineTo(cx - 2 * u, cy + 5 * u); path.lineTo(cx + 8 * u, cy - 6 * u); c.drawPath(path, p); break;
            case CLOSE: p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f * u); c.drawLine(cx - 6 * u, cy - 6 * u, cx + 6 * u, cy + 6 * u, p); c.drawLine(cx + 6 * u, cy - 6 * u, cx - 6 * u, cy + 6 * u, p); break;
            case MSG: c.drawRoundRect(cx - 9 * u, cy - 8 * u, cx + 9 * u, cy + 5 * u, 4 * u, 4 * u, p); path.moveTo(cx - 5 * u, cy + 4 * u); path.lineTo(cx - 6 * u, cy + 10 * u); path.lineTo(cx + 1 * u, cy + 4 * u); path.close(); c.drawPath(path, p); break;
            case CLOCK: p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2 * u); c.drawCircle(cx, cy, 9 * u, p); c.drawLine(cx, cy, cx, cy - 6 * u, p); c.drawLine(cx, cy, cx + 4 * u, cy + 2 * u, p); break;
            case OPEN: p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.2f * u); c.drawLine(cx - 6 * u, cy + 6 * u, cx + 7 * u, cy - 7 * u, p); c.drawLine(cx - 1 * u, cy - 7 * u, cx + 7 * u, cy - 7 * u, p); c.drawLine(cx + 7 * u, cy - 7 * u, cx + 7 * u, cy + 1 * u, p); break;
            case UP: case DOWN: {   // a transfer arrow over a tray; it bobs while the transfer runs
                float bob = (float) Math.sin(android.os.SystemClock.uptimeMillis() / 160.0) * 1.6f * u * (kind == UP ? -1 : 1);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f * u);
                c.save(); c.translate(0, bob); if (kind == UP) c.rotate(180, cx, cy - 2 * u);
                c.drawLine(cx, cy - 8 * u, cx, cy + 3 * u, p); path.moveTo(cx - 5 * u, cy - 2 * u); path.lineTo(cx, cy + 3 * u); path.lineTo(cx + 5 * u, cy - 2 * u); c.drawPath(path, p);
                c.restore();
                c.drawLine(cx - 8 * u, cy + 8.5f * u, cx + 8 * u, cy + 8.5f * u, p);
                if (isAttachedToWindow()) postInvalidateOnAnimation();
                break; }
            case BELL: path.moveTo(cx - 8 * u, cy + 5 * u); path.cubicTo(cx - 6 * u, cy + 2 * u, cx - 7 * u, cy - 9 * u, cx, cy - 9 * u); path.cubicTo(cx + 7 * u, cy - 9 * u, cx + 6 * u, cy + 2 * u, cx + 8 * u, cy + 5 * u); path.close(); c.drawPath(path, p); c.drawCircle(cx, cy + 8 * u, 2.2f * u, p); break;
        }
    }
}
