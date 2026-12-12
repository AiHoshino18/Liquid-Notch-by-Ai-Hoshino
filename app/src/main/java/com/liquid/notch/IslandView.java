package com.liquid.notch;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.view.Choreographer;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.Interpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.SeekBar;

/** The island window's content: a pill that morphs like Apple's Dynamic Island.
 *  - every size change is a real spring (Apple's model: a duration and a bounce), stepped on every screen frame (60 / 90 / 120 Hz)
 *  - content cross-fades through a blur, the new content pops in with a small spring, its parts one after another
 *  - pressing squeezes it a little bigger, a new item gives it a jelly bump, a refusal shakes it
 *  - the second island splits off as a liquid drop: a gooey bridge stretches between the two and snaps
 *  The window is only as big as the island (plus a small margin), so the rest of the screen stays touchable. */
final class IslandView extends FrameLayout implements Choreographer.FrameCallback {
    interface Host { void tap(); void doubleTap(); void longPress(); void swipe(int dir); void outside(); void windowSize(int w, int h); void volumeDrag(int steps); boolean volumeDragAllowed(); boolean doubleTapOn(); void bubbleTap(); void fastFrames(boolean on); }
    static final int LEFT = 0, RIGHT = 1, UP = 2, DOWN = 3;

    /** A damped spring set the way Apple describes it: duration (s) and bounce (0 = none, 0.3 = lively). */
    static final class Spring {
        float x, v, target, k = 300, c = 30;
        void to(float t, float duration, float bounce) {
            target = t; float d = Math.max(0.08f, duration * 100f / Math.max(30, P.i("speed"))); if (!P.b("bounce")) bounce = Math.min(bounce, 0.04f);
            k = (float) Math.pow(2 * Math.PI / d, 2); c = (float) (4 * Math.PI * (1 - bounce) / d);
        }
        void snap(float t) { x = target = t; v = 0; }
        void step(float dt) { float a = -k * (x - target) - c * v; v += a * dt; x += v * dt; }
        boolean done(float eps) { return Math.abs(x - target) < eps && Math.abs(v) < eps * 12; }
    }
    /** a spring curve as an interpolator (for content pop-ins) */
    static final class SpringCurve implements Interpolator {
        private final float z, w, wd;
        SpringCurve(float bounce) { z = Math.max(0.05f, 1 - bounce); w = 9.5f; wd = (float) (w * Math.sqrt(Math.max(0.0001, 1 - z * z))); }
        @Override public float getInterpolation(float t) {
            if (t >= 1) return 1;
            if (z >= 1) return (float) (1 - Math.exp(-w * t) * (1 + w * t));
            return (float) (1 - Math.exp(-z * w * t) * (Math.cos(wd * t) + z * w / wd * Math.sin(wd * t)));
        }
    }

    final Pill pill; final FrameLayout bubble; final Host host; final int pad;
    private final Spring sw = new Spring(), sh = new Spring(), sr = new Spring(), press = new Spring(), shake = new Spring(), split = new Spring();
    private long lastFrame; private boolean animating, bubbleOn; private int bubbleColor;
    Cards.Card card;
    private final GestureDetector gd; private boolean blockGesture, dragging, downInPill; private float dragX; private int dragSteps;
    private final Paint goo = new Paint(Paint.ANTI_ALIAS_FLAG); private final Path bridge = new Path();

    IslandView(Context c, Host host) {
        super(c); this.host = host; pad = Ui.dp(6);
        pill = new Pill(c); addView(pill, new LayoutParams(0, 0));
        bubble = new FrameLayout(c); bubble.setClipToOutline(true);
        bubble.setOutlineProvider(new ViewOutlineProvider() { @Override public void getOutline(View v, Outline o) { o.setOval(0, 0, v.getWidth(), v.getHeight()); } });
        bubble.setOnClickListener(v -> host.bubbleTap()); bubble.setVisibility(GONE);
        addView(bubble, new LayoutParams(0, 0));
        press.snap(1); shake.snap(0); split.snap(0);
        setClipChildren(false); setClipToPadding(false); setWillNotDraw(false);
        gd = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }
            @Override public boolean onSingleTapUp(MotionEvent e) { if (!blockGesture && !host.doubleTapOn()) host.tap(); return true; }
            @Override public boolean onSingleTapConfirmed(MotionEvent e) { if (!blockGesture && host.doubleTapOn()) host.tap(); return true; }
            @Override public boolean onDoubleTap(MotionEvent e) { if (!blockGesture && host.doubleTapOn()) host.doubleTap(); return true; }
            @Override public void onLongPress(MotionEvent e) {
                if (blockGesture) return;
                if (host.volumeDragAllowed()) { dragging = true; dragX = e.getX(); dragSteps = 0; Haptic.buzz(getContext(), Haptic.LONG); }
                else { pressed(false); host.longPress(); }
            }
            @Override public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (blockGesture || dragging || a == null) return false;
                float dx = b.getX() - a.getX(), dy = b.getY() - a.getY();
                if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > Ui.dp(30)) host.swipe(dx > 0 ? RIGHT : LEFT);
                else if (Math.abs(dy) > Ui.dp(24)) host.swipe(dy > 0 ? DOWN : UP);
                return true;
            }
        });
        gd.setIsLongpressEnabled(true);
    }

    // ---------------- motion ----------------
    /** Snap without animation (first show, settings changes) */
    void snap(float nw, float nh, float nr) { sw.snap(nw); sh.snap(nh); sr.snap(nr); layoutAll(); resizeWindow(); }

    /** Move to a new size. Opening is lively, closing is calmer, sideways changes in between (like the Dynamic Island). */
    void morph(float nw, float nh, float nr) {
        if (nw == sw.target && nh == sh.target && nr == sr.target) return;
        boolean opening = nh > sh.target + 1, closing = nh < sh.target - 1;
        float dur = opening ? 0.52f : closing ? 0.42f : 0.46f, bounce = opening ? 0.30f : closing ? 0.12f : 0.24f;
        sw.to(nw, dur, bounce); sh.to(nh, dur * (opening ? 1.06f : 0.95f), bounce * 0.85f); sr.to(nr, dur, bounce * 0.5f);
        go();
    }
    /** a new thing arrived on a compact island: a small jelly bump */
    void bump() { sw.v += Ui.dp(420); sh.v += Ui.dp(150); go(); }
    /** "no": a short sideways shake */
    void shake() { shake.to(0, 0.32f, 0.62f); shake.v = Ui.dp(1100); go(); }
    private void pressed(boolean on) { press.to(on ? 1.055f : 1f, on ? 0.26f : 0.42f, on ? 0.1f : 0.4f); go(); }

    /** The second island: content (null = none) on a drop of the island's colour that splits off with a gooey bridge */
    void setBubble(View content, int color) {
        bubbleColor = color;
        if (content != null) {
            bubble.removeAllViews(); bubble.addView(content, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, android.view.Gravity.CENTER));
            if (!bubbleOn) { bubbleOn = true; bubble.setVisibility(VISIBLE); split.to(1, 0.62f, 0.32f); resizeWindow(); go(); }
        } else if (bubbleOn) { bubbleOn = false; split.to(0, 0.42f, 0.1f); go(); }
        invalidate();
    }
    boolean hasBubble() { return bubbleOn; }

    private void go() { if (!animating) { animating = true; lastFrame = 0; host.fastFrames(true); Choreographer.getInstance().postFrameCallback(this); } }

    @Override public void doFrame(long nanos) {
        float dt = lastFrame == 0 ? 1 / 120f : Math.min(0.05f, (nanos - lastFrame) / 1e9f); lastFrame = nanos;
        int steps = Math.max(1, (int) Math.ceil(dt / (1 / 480f))); float st = dt / steps;
        for (int i = 0; i < steps; i++) { sw.step(st); sh.step(st); sr.step(st); press.step(st); shake.step(st); split.step(st); }
        boolean done = sw.done(0.5f) && sh.done(0.5f) && sr.done(0.5f) && press.done(0.002f) && shake.done(0.5f) && split.done(0.003f);
        if (done) { sw.snap(sw.target); sh.snap(sh.target); sr.snap(sr.target); press.snap(press.target); shake.snap(0); split.snap(split.target); }
        if (split.x <= 0.01f && !bubbleOn && bubble.getVisibility() == VISIBLE) { bubble.setVisibility(GONE); bubble.removeAllViews(); }
        layoutAll(); resizeWindow();
        if (done) { animating = false; host.fastFrames(false); }
        else Choreographer.getInstance().postFrameCallback(this);
    }

    private int bubbleSize() { return Math.round(sh.target > 0 ? Math.min(sh.target, Ui.dp(P.i("h"))) : Ui.dp(P.i("h"))); }
    private int extra() { return bubbleOn || bubble.getVisibility() == VISIBLE ? Ui.dp(8) + bubbleSize() : 0; }
    private void resizeWindow() {
        float w = Math.max(sw.x, sw.target) * Math.max(1, press.x), h = Math.max(sh.x, sh.target) * Math.max(1, press.x);
        host.windowSize((int) Math.ceil(w) + 2 * (pad + extra()), (int) Math.ceil(h) + 2 * pad);
    }
    private void layoutAll() {
        int W = getWidth(); if (W <= 0) W = (int) Math.max(sw.x, sw.target) + 2 * (pad + extra());
        int pw = Math.max(1, Math.round(sw.x)), ph = Math.max(1, Math.round(sh.x)), l = (W - pw) / 2 + Math.round(shake.x);
        pill.radius = Math.min(sr.x, ph / 2f);
        pill.layout(l, pad, l + pw, pad + ph); pill.setPivotX(pw / 2f); pill.setPivotY(ph / 2f); pill.setScaleX(press.x); pill.setScaleY(press.x);
        pill.invalidateOutline(); pill.invalidate();
        if (bubble.getVisibility() == VISIBLE) {
            int bs = bubbleSize(); float sp = Math.max(0, split.x);
            float cx = l + pw - bs / 2f + (bs + Ui.dp(8)) * sp;   // starts inside the pill's right end, moves out
            int bl = Math.round(cx - bs / 2f), bt = pad + (Math.min(ph, Ui.dp(P.i("h"))) - bs) / 2;
            bubble.measure(MeasureSpec.makeMeasureSpec(bs, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(bs, MeasureSpec.EXACTLY));
            bubble.layout(bl, bt, bl + bs, bt + bs); bubble.invalidateOutline();
            float a = Math.min(1, sp * 1.6f); bubble.setAlpha(a); bubble.setScaleX(0.55f + 0.45f * Math.min(1.1f, sp)); bubble.setScaleY(bubble.getScaleX());
        }
        invalidate();
    }

    /** the drop and the liquid bridge between it and the pill (drawn under both) */
    @Override protected void dispatchDraw(Canvas c) {
        if (bubble.getVisibility() == VISIBLE && (bubbleColor >>> 24) > 0x30) {
            goo.setColor(bubbleColor);
            float bs = bubble.getWidth() * bubble.getScaleX(), r2 = bs / 2f, cx2 = bubble.getLeft() + bubble.getWidth() / 2f, cy2 = bubble.getTop() + bubble.getHeight() / 2f;
            float ph = Math.min(pill.getHeight(), Ui.dp(P.i("h"))), r1 = ph / 2f * pill.getScaleY(), cx1 = pill.getLeft() + pill.getWidth() / 2f + (pill.getWidth() / 2f - ph / 2f) * pill.getScaleX(), cy1 = pill.getTop() + ph / 2f;
            goo.setAlpha(Math.round(Math.min(1f, Math.max(0, split.x) * 1.6f) * (bubbleColor >>> 24)));
            c.drawCircle(cx2, cy2, r2, goo);
            if (metaball(bridge, cx1, cy1, r1, cx2, cy2, r2, Ui.dp(8) * 0.85f)) c.drawPath(bridge, goo);
        }
        super.dispatchDraw(c);
    }
    /** a metaball bridge between two circles; false when they are too far apart (the bridge has snapped) */
    static boolean metaball(Path p, float x1, float y1, float r1, float x2, float y2, float r2, float maxGap) {
        float d = (float) Math.hypot(x2 - x1, y2 - y1);
        if (r1 <= 0 || r2 <= 0 || d > r1 + r2 + maxGap || d <= Math.abs(r1 - r2)) return false;
        double v = 0.5, handle = 2.4, u1 = 0, u2 = 0;
        if (d < r1 + r2) { u1 = Math.acos((r1 * r1 + d * d - r2 * r2) / (2 * r1 * d)); u2 = Math.acos((r2 * r2 + d * d - r1 * r1) / (2 * r2 * d)); }
        double ab = Math.atan2(y2 - y1, x2 - x1), spread = Math.acos((r1 - r2) / d);
        double a1 = ab + u1 + (spread - u1) * v, a2 = ab - u1 - (spread - u1) * v, a3 = ab + Math.PI - u2 - (Math.PI - u2 - spread) * v, a4 = ab - Math.PI + u2 + (Math.PI - u2 - spread) * v;
        float p1x = x1 + (float) (r1 * Math.cos(a1)), p1y = y1 + (float) (r1 * Math.sin(a1)), p2x = x1 + (float) (r1 * Math.cos(a2)), p2y = y1 + (float) (r1 * Math.sin(a2));
        float p3x = x2 + (float) (r2 * Math.cos(a3)), p3y = y2 + (float) (r2 * Math.sin(a3)), p4x = x2 + (float) (r2 * Math.cos(a4)), p4y = y2 + (float) (r2 * Math.sin(a4));
        double tot = r1 + r2, d2 = Math.min(v * handle, Math.hypot(p3x - p1x, p3y - p1y) / tot) * Math.min(1, d * 2 / tot);
        double h1 = r1 * d2, h2 = r2 * d2, q = Math.PI / 2;
        p.reset(); p.moveTo(p1x, p1y);
        p.cubicTo((float) (p1x + h1 * Math.cos(a1 - q)), (float) (p1y + h1 * Math.sin(a1 - q)), (float) (p3x + h2 * Math.cos(a3 + q)), (float) (p3y + h2 * Math.sin(a3 + q)), p3x, p3y);
        p.lineTo(p4x, p4y);
        p.cubicTo((float) (p4x + h2 * Math.cos(a4 - q)), (float) (p4y + h2 * Math.sin(a4 - q)), (float) (p2x + h1 * Math.cos(a2 + q)), (float) (p2y + h1 * Math.sin(a2 + q)), p2x, p2y);
        p.close(); return true;
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) { layoutAll(); }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); Choreographer.getInstance().removeFrameCallback(this); if (animating) { animating = false; host.fastFrames(false); } }

    // ---------------- content: blur morph ----------------
    /** set before a swipe: 1 = the next one comes in from the right, -1 = from the left (0 = no slide) */
    int slide;
    void setCard(Cards.Card nc) {
        final Cards.Card old = card; card = nc; final float sx = slide * Ui.dp(38); slide = 0;
        if (old != null) {
            ValueAnimator out = ValueAnimator.ofFloat(0, 1); out.setDuration(170);
            out.addUpdateListener(a -> { float f = (float) a.getAnimatedValue(); old.setAlpha(1 - f); old.setScaleX(1 - 0.07f * f); old.setScaleY(1 - 0.07f * f); old.setTranslationX(-sx * f); blur(old, f * 14); });
            out.addListener(new android.animation.AnimatorListenerAdapter() { @Override public void onAnimationEnd(android.animation.Animator a) { pill.removeView(old); } });
            out.start();
        }
        nc.setAlpha(0); pill.addView(nc, new LayoutParams(nc.prefW, ViewGroup.LayoutParams.WRAP_CONTENT));
        final Interpolator pop = new SpringCurve(0.22f);
        ValueAnimator in = ValueAnimator.ofFloat(0, 1); in.setDuration(420); in.setStartDelay(old == null ? 0 : 70);
        nc.setTranslationX(sx);
        in.addUpdateListener(a -> { float t = a.getAnimatedFraction(), f = pop.getInterpolation(t); nc.setAlpha(Math.min(1, t * 2.2f)); nc.setScaleX(0.93f + 0.07f * f); nc.setScaleY(0.93f + 0.07f * f); nc.setTranslationX(sx * (1 - f)); blur(nc, Math.max(0, 1 - t * 1.8f) * 14); });
        in.start();
        Cards.intro(nc, old == null ? 0 : 70);
    }
    private static void blur(View v, float r) {
        if (Build.VERSION.SDK_INT < 31) return;
        try { v.setRenderEffect(r < 0.5f ? null : android.graphics.RenderEffect.createBlurEffect(Ui.dp(r / 3f) + 0.1f, Ui.dp(r / 3f) + 0.1f, Shader.TileMode.DECAL)); } catch (Throwable ignored) { }
    }

    // ---------------- touch ----------------
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_OUTSIDE) { host.outside(); return true; }
        if (act == MotionEvent.ACTION_DOWN) {
            downInPill = e.getX() >= pill.getLeft() && e.getX() <= pill.getRight() && e.getY() >= pill.getTop() && e.getY() <= pill.getBottom();
            blockGesture = !downInPill || interactiveAt(pill, e.getX() - pill.getLeft(), e.getY() - pill.getTop()); dragging = false;
            if (downInPill && !blockGesture) pressed(true);
        }
        if (downInPill) gd.onTouchEvent(e);
        if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) pressed(false);
        if (dragging) {
            if (act == MotionEvent.ACTION_MOVE) { int s = (int) ((e.getX() - dragX) / Ui.dp(18)); if (s != dragSteps) { host.volumeDrag(s - dragSteps); dragSteps = s; } }
            if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) dragging = false;
            return true;
        }
        super.dispatchTouchEvent(e);
        return true;
    }

    /** true when the finger is on a button, slider or text box (those handle the touch, the island gestures do not) */
    private static boolean interactiveAt(View v, float x, float y) {
        if (x < 0 || y < 0 || x > v.getWidth() || y > v.getHeight() || v.getVisibility() != VISIBLE) return false;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) { View ch = g.getChildAt(i); if (interactiveAt(ch, x - ch.getLeft() + g.getScrollX(), y - ch.getTop() + g.getScrollY())) return true; }
            return false;
        }
        return v instanceof SeekBar || v instanceof EditText || v.isClickable();
    }

    // ---------------- the pill itself ----------------
    static final class Pill extends FrameLayout {
        float radius; int top = 0xFF000000, bottom = 0xFF000000, artAlpha = 100; Bitmap art; boolean edge = true, notch; int glow;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG), e = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF rf = new RectF(); private final Matrix m = new Matrix();
        // shaders are made once per size / colour / picture, not on every animation frame
        private BitmapShader artSh; private Bitmap artShFor; private Shader dimSh, bgSh, rimSh; private float shH = -1, rimH = -1; private int bgT, bgB, rimGlow;
        Pill(Context c) {
            super(c); setWillNotDraw(false); setClipToOutline(true);
            setOutlineProvider(new ViewOutlineProvider() { @Override public void getOutline(View v, Outline o) { if (notch) o.setRoundRect(0, -Math.round(radius), v.getWidth(), v.getHeight(), radius); else o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius); } });
            e.setStyle(Paint.Style.STROKE);
        }
        void colors(int t, int b, Bitmap a) { top = t; bottom = b; art = a; invalidate(); }
        /** dots at the bottom edge when there is more than one live activity to swipe between */
        int page, pages; private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        void pages(int at, int n) { if (at != page || n != pages) { page = at; pages = n; invalidate(); } }
        @Override protected void dispatchDraw(Canvas c) {
            super.dispatchDraw(c);
            if (pages < 2 || !P.b("pageDots")) return;
            int n = Math.min(pages, 7), first = Math.max(0, Math.min(page - n / 2, pages - n));
            float r = Ui.dp(2.1f), gap = Ui.dp(7), wOn = Ui.dp(9), tot = (n - 1) * gap + (wOn - 2 * r), x = getWidth() / 2f - tot / 2f, y = getHeight() - Ui.dp(4.5f);
            for (int i = 0; i < n; i++) {
                boolean on = first + i == page; dot.setColor(on ? 0xE6FFFFFF : 0x59FFFFFF);
                if (on) { c.drawRoundRect(x - r, y - r, x - r + wOn, y + r, r, r, dot); x += wOn - 2 * r + gap; } else { c.drawCircle(x, y, r, dot); x += gap; }
            }
        }
        @Override protected void onDraw(Canvas c) {
            float W = getWidth(), H = getHeight(); rf.set(0, 0, W, H);
            if (art != null && !art.isRecycled() && art.getWidth() > 0 && art.getHeight() > 0) {
                if (artSh == null || artShFor != art) { artSh = new BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP); artShFor = art; }
                float sc = Math.max(W / art.getWidth(), H / art.getHeight()); m.setScale(sc, sc); m.postTranslate((W - art.getWidth() * sc) / 2, (H - art.getHeight() * sc) / 2);
                artSh.setLocalMatrix(m); p.setShader(artSh); p.setAlpha(Math.round(2.55f * artAlpha)); c.drawRect(rf, p); p.setAlpha(255);
                if (dimSh == null || shH != H) { dimSh = new LinearGradient(0, 0, 0, H, 0x66000000, 0xB3000000, Shader.TileMode.CLAMP); shH = H; bgSh = null; }
                p.setShader(dimSh); c.drawRect(rf, p);
            } else {
                artSh = null; artShFor = null;
                if (top != 0 || bottom != 0) {
                    if (top != bottom && (bgSh == null || shH != H || bgT != top || bgB != bottom)) { bgSh = new LinearGradient(0, 0, 0, H, top, bottom, Shader.TileMode.CLAMP); shH = H; bgT = top; bgB = bottom; dimSh = null; }
                    p.setShader(top == bottom ? null : bgSh); p.setColor(top); c.drawRect(rf, p);
                }
            }
            p.setShader(null);
            if (edge && H > Ui.dp(10)) {   // liquid glass rim: bright at the top, fading down
                e.setStrokeWidth(Math.max(1, Ui.dp(0.8f)));
                if (rimSh == null || rimH != H || rimGlow != glow) { rimSh = new LinearGradient(0, 0, 0, H, glow != 0 ? Ui.alpha(glow, 0.75f) : 0x40FFFFFF, 0x08FFFFFF, Shader.TileMode.CLAMP); rimH = H; rimGlow = glow; }
                e.setShader(rimSh);
                rf.inset(e.getStrokeWidth() / 2, e.getStrokeWidth() / 2); c.drawRoundRect(rf, radius, radius, e);
                // Liquid Dark's glass colour fringe: a hint of red on the left edge, cyan on the right
                e.setShader(null); e.setStrokeWidth(Math.max(1, Ui.dp(1.2f)));
                c.save(); c.clipRect(0, 0, W / 2, H); e.setColor(0x29FF2846); c.drawRoundRect(rf, radius, radius, e); c.restore();
                c.save(); c.clipRect(W / 2, 0, W, H); e.setColor(0x2928BEFF); c.drawRoundRect(rf, radius, radius, e); c.restore();
            }
        }
        @Override protected void onLayout(boolean ch, int l, int t, int r, int b) {
            int W = r - l, H = b - t;
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i); int cw = v.getMeasuredWidth(), chh = v.getMeasuredHeight();
                int x = (W - cw) / 2, y = chh <= H ? (H - chh) / 2 : 0;
                v.layout(x, y, x + cw, y + chh);
            }
        }
        @Override protected void onMeasure(int ws, int hs) {
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i); int cw = v instanceof Cards.Card ? ((Cards.Card) v).prefW : v.getLayoutParams().width;
                v.measure(MeasureSpec.makeMeasureSpec(Math.max(1, cw), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            }
            setMeasuredDimension(MeasureSpec.getSize(ws), MeasureSpec.getSize(hs));
        }
    }
}
