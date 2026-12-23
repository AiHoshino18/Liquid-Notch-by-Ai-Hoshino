package com.liquid.notch;

import android.app.Notification;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.text.InputType;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.EditorInfo;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.List;

/** What is drawn inside the island for every kind of item, small (compact) and opened (expanded). */
final class Cards {
    private Cards() {}

    interface Act { void act(Live l, String what, Object arg); boolean state(String k); int level(String k); }
    interface Bind { void bind(Live l); }

    /** A card knows its own width and how to refresh itself in place (no flashing when only the numbers change). */
    static final class Card extends LinearLayout {
        int prefW; boolean expanded; String key = ""; int type; Bind bind; Live tag;
        /** an animated picture drawn under the content and filling the whole island (the weather sky) */
        Lively backdrop; private android.graphics.Paint shade;
        Card(Context c) { super(c); }
        @Override protected void dispatchDraw(android.graphics.Canvas cv) {
            if (backdrop != null && getParent() instanceof View) {
                View par = (View) getParent(); int w = par.getWidth(), h = par.getHeight();
                if (backdrop.getWidth() != w || backdrop.getHeight() != h) backdrop.layout(0, 0, w, h);
                cv.save(); cv.translate(-getLeft(), -getTop()); backdrop.draw(cv);
                if (shade == null) { shade = new android.graphics.Paint(); shade.setShader(new android.graphics.LinearGradient(0, h * 0.35f, 0, h, 0x00000000, 0x73000000, android.graphics.Shader.TileMode.CLAMP)); }
                cv.drawRect(0, 0, w, h, shade); cv.restore();
                if (isAttachedToWindow()) postInvalidateOnAnimation();
            }
            super.dispatchDraw(cv);
        }
    }

    // ---------------- helpers ----------------
    static int fg() { return P.i("textColor"); }
    static float ts(float sp) { return sp * P.i("textSize") / 100f; }
    static TextView t(Context c, CharSequence s, float sp, boolean bold, float alpha) {
        TextView v = Ui.text(c, s, ts(sp), Ui.alpha(fg(), alpha), bold); v.setTypeface(Ui.font(P.i("font"), bold));
        if (Ui.clear()) v.setShadowLayer(Ui.dp(3), 0, Ui.dp(1), 0xB3000000);
        return v;
    }
    static ImageView img(Context c, Object src, int sizeDp, final boolean round) {
        ImageView v = new ImageView(c); v.setScaleType(ImageView.ScaleType.CENTER_CROP); setImg(v, src);
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp), Ui.dp(sizeDp)));
        v.setOutlineProvider(new ViewOutlineProvider() { @Override public void getOutline(View x, Outline o) { if (round) o.setOval(0, 0, x.getWidth(), x.getHeight()); else o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), x.getWidth() * 0.24f); } });
        v.setClipToOutline(true); return v;
    }
    static void setImg(ImageView v, Object src) {
        if (src instanceof Bitmap) v.setImageBitmap((Bitmap) src); else if (src instanceof Drawable) v.setImageDrawable((Drawable) src); else v.setImageDrawable(null);
    }
    /** an animated symbol (drawn every frame) for alerts that ask for one: "lv:ring", "lv:silent", "lv:wifi0", "done" … */
    /** the old one-character symbols, each drawn as a moving animation instead */
    /** Your choice of animation (Features › Animations: tap one, pick another or Off): "message" can play "hearts" instead.
     *  The swap list is "from=to,from=to" with animation names; "off" = no animation. @return the name to play, or null for none */
    static String swap(String g) {
        if (g == null || g.isEmpty()) return g;
        String list = P.s("animSwap"); if (list.isEmpty()) return g;
        String bare = g.startsWith("lv:") ? g.substring(3) : g;
        for (String pair : list.split(",")) { int e = pair.indexOf('='); if (e <= 0) continue;
            if (pair.substring(0, e).equals(bare)) { String to = pair.substring(e + 1); return "off".equals(to) ? null : to.isEmpty() ? g : (g.startsWith("lv:") ? "lv:" + to : to); } }
        return g;
    }
    static String moving(String g, Live l) {
        switch (g == null ? "" : g) {
            case "⏰": return "lv:alarm_clock"; case "◴": return "lv:hourglass"; case "✦": return "lv:bell_badge"; case "↻": return "lv:app_updated"; case "✉": return "lv:sms";
            case "☎": return l != null && l.color == Ui.RED ? "lv:missed_call" : "lv:call"; case "▦": return "lv:calendar"; case "ᛒ": case "⌨": return "lv:bt_on"; case "♫": return "lv:headset"; case "◷": return "lv:watch";
            case "otp": return "lv:key"; case "pay": return l != null && l.extra.startsWith("+") ? "lv:coin_in" : "lv:coin_out"; case "shot": return "lv:screenshot"; case "chat": return "lv:message";
            case "mail": return "lv:email"; case "system": return "lv:system_update"; default: return g == null ? "" : g;
        }
    }
    static Lively lively(Context c, String glyph, int sizeDp, int color) {
        int what, kind = 0;
        if (glyph != null && glyph.startsWith("wx:")) {   // Playground: a weather sky ("wx:kind:night")
            try { String[] p = glyph.split(":"); Lively v = new Lively(c, Lively.WEATHER, Integer.parseInt(p[1])); v.night = p.length > 2 && "1".equals(p[2]); v.calmAfter = 9000;
                v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp * 1.15f), Ui.dp(sizeDp * 1.15f))); return v; } catch (Throwable e) { return null; }
        }
        glyph = swap(moving(glyph, null));
        if (glyph == null) return null;   // you turned this animation off: the plain icon shows
        switch (glyph) {
            case "lv:ring": what = Lively.RINGER; break; case "lv:vibrate": what = Lively.RINGER; kind = 1; break; case "lv:silent": what = Lively.RINGER; kind = 2; break;
            case "lv:wifi0": what = Lively.WIFI; break; case "lv:wifi1": what = Lively.WIFI; kind = 1; break;
            case "lv:lowbat": what = Lively.LOWBAT; break; case "lv:rec": what = Lively.REC; break; case "lv:pin": what = Lively.PIN; break; case "lv:buds": what = Lively.BUDS; break;
            case "done": what = Lively.TICK; break; case "lv:call": what = Lively.CALL; break;
            default: { int id = Lively.id(glyph.startsWith("lv:") ? glyph.substring(3) : glyph); if (id < 0) return null; what = Lively.ICON; kind = id; }
        }
        Lively v = new Lively(c, what, kind); v.color = color != 0 ? color : Ui.GREEN; v.calmAfter = what == Lively.REC || what == Lively.CALL ? 0 : 9000;
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp * 1.15f), Ui.dp(sizeDp * 1.15f))); return v;
    }
    static Lively weatherIcon(Context c, Feeds.Weather w, int code, boolean day, int sizeDp, long calm) {
        Lively v = new Lively(c, Lively.WEATHER, Lively.kindOf(code, w == null ? 0 : (float) w.wind)); v.night = !day; v.calmAfter = calm;
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp), Ui.dp(sizeDp))); return v;
    }

    static View glyphOrIcon(Context c, Live l, int sizeDp, int color) {
        if (l.glyph.startsWith("lv:") || ("done".equals(l.glyph) && l.icon == null)) { Lively lv = lively(c, l.glyph, sizeDp, l.color != 0 ? l.color : color); if (lv != null) return lv; }
        if (l.icon != null && "chat".equals(l.glyph) && l.badge != null) {   // a chat: the person's picture with the app's small badge (like iOS)
            android.widget.FrameLayout f = new android.widget.FrameLayout(c);
            f.addView(img(c, l.icon, sizeDp, true), new android.widget.FrameLayout.LayoutParams(Ui.dp(sizeDp), Ui.dp(sizeDp)));
            int b = Math.max(9, Math.round(sizeDp * 0.46f)); ImageView badge = img(c, l.badge, b, true);
            badge.setBackground(Ui.round(0xFF000000, b)); int bp = Ui.dp(1.2f); badge.setPadding(bp, bp, bp, bp);
            f.addView(badge, new android.widget.FrameLayout.LayoutParams(Ui.dp(b), Ui.dp(b), Gravity.END | Gravity.BOTTOM));
            f.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp + 2), Ui.dp(sizeDp + 2))); return f;
        }
        if (l.icon != null) return img(c, l.icon, sizeDp, "chat".equals(l.glyph) || (l.type != Live.NOTIF && l.type != Live.PROGRESS && l.type != Live.NAV));
        { Lively mv = l.glyph.isEmpty() ? null : lively(c, moving(l.glyph, l), sizeDp, l.color != 0 ? l.color : color); if (mv != null) return mv; }
        String gl = "otp".equals(l.glyph) ? "🔑" : "pay".equals(l.glyph) ? "₹" : "shot".equals(l.glyph) ? "▣" : "done".equals(l.glyph) ? "✓" : "chat".equals(l.glyph) ? "✉" : "mail".equals(l.glyph) ? "✉" : "system".equals(l.glyph) ? "⚙" : l.glyph;
        TextView g = Ui.text(c, gl.isEmpty() ? "•" : gl, sizeDp * 0.62f, color, true); g.setGravity(Gravity.CENTER);
        g.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp), Ui.dp(sizeDp))); return g;
    }
    /** a drawn symbol that keeps moving while it is on screen: 0 ringing wiggle, 1 breath, 2 bob down, 3 bob up */
    static <V extends View> V loop(final V v, final int kind) {
        final ValueAnimator va = ValueAnimator.ofFloat(0, 1); va.setDuration(kind == 0 ? 1100 : 1500); va.setRepeatCount(ValueAnimator.INFINITE); va.setInterpolator(new android.view.animation.LinearInterpolator());
        va.addUpdateListener(x -> { float t = (float) x.getAnimatedValue();
            switch (kind) {
                case 0: v.setRotation(t < 0.45f ? (float) (14 * Math.sin(t / 0.45f * Math.PI * 6)) : 0); break;
                case 1: { float k = 1 + 0.08f * (float) Math.sin(t * 2 * Math.PI); v.setScaleX(k); v.setScaleY(k); break; }
                case 2: v.setTranslationY(Ui.dp(2.2f) * (float) Math.sin(t * 2 * Math.PI)); v.setAlpha(0.7f + 0.3f * (float) Math.cos(t * 2 * Math.PI)); break;
                default: v.setTranslationY(-Ui.dp(2.2f) * (float) Math.sin(t * 2 * Math.PI)); v.setAlpha(0.7f + 0.3f * (float) Math.cos(t * 2 * Math.PI));
            } });
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View x) { va.start(); }
            @Override public void onViewDetachedFromWindow(View x) { va.cancel(); } });
        return v;
    }
    /** the animation for an upload / download / route: the item's own animation, else arrows or a file; its colours fill in with the progress (no separate ring) */
    static Lively progressAnim(Context c, Live l, int sizeDp) {
        if (!P.b("liveAnims")) return null;
        String name = !l.anim.isEmpty() ? l.anim : "up".equals(l.extra) ? "sync" : "down".equals(l.extra) ? "file" : l.type == Live.PROGRESS ? "file" : "";
        if (name.isEmpty()) return null;
        Lively v = lively(c, name, sizeDp, l.color); if (v == null) return null;
        v.calmAfter = 20000; if (l.type == Live.PROGRESS) { v.progress = prog(l); v.up = !"down".equals(l.extra); v.stalled = l.stalled || IslandService.offline(); }
        return v;
    }
    static float prog(Live l) { return l.max > 0 && l.progress >= 0 ? Math.min(1f, l.progress / (float) l.max) : -1f; }
    static Glyph glyph(Context c, int kind, int color, int sizeDp) { Glyph g = new Glyph(c, kind, color); if (Ui.clear()) g.shadow(); g.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp), Ui.dp(sizeDp))); return g; }
    static View btn(Context c, int kind, int bg, int fg, int sizeDp, View.OnClickListener ck) {
        LinearLayout f = new LinearLayout(c); f.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(); g.setShape(android.graphics.drawable.GradientDrawable.OVAL); g.setColor(bg);
        f.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x44FFFFFF), g, null));
        f.addView(glyph(c, kind, fg, (int) (sizeDp * 0.62f)));
        f.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(sizeDp), Ui.dp(sizeDp))); f.setClickable(true); f.setOnClickListener(ck); return f;
    }
    static TextView chip(Context c, String label, int bg, View.OnClickListener ck) {
        TextView v = Ui.pill(c, label, bg, 0xFFFFFFFF); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, ts(13)); v.setOnClickListener(ck);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP); p.setMargins(0, 0, Ui.dp(8), 0); v.setLayoutParams(p); return v;
    }
    static String mmss(long ms) { if (ms < 0) ms = 0; long s = ms / 1000; return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60); }
    static Chronometer chrono(Context c, Live l, float sp) {
        Chronometer ch = new Chronometer(c); ch.setTextSize(TypedValue.COMPLEX_UNIT_SP, ts(sp)); ch.setTextColor(fg()); ch.setTypeface(Ui.font(P.i("font"), true)); if (Ui.clear()) ch.setShadowLayer(Ui.dp(3), 0, Ui.dp(1), 0xB3000000);
        ch.setBase(l.chronoBase); if (android.os.Build.VERSION.SDK_INT >= 24) ch.setCountDown(l.countDown); ch.start(); return ch;
    }
    static long musicPos(Live l) { long p = Math.max(0, l.progress); if (l.playing) p += (long) ((SystemClock.elapsedRealtime() - l.chronoBase) * l.speed); return l.max > 0 ? Math.min(p, l.max) : p; }

    // ======================= ENTRANCES =======================
    /** New content arrives in parts, one after another, each on a small spring: the icon pops, the words slide in, the end item settles.
     *  Then the icon does a flourish that fits the kind of thing: a message wiggles, silent mode shakes, charging flashes, a call rings. */
    static void intro(final Card card, long delay) {
        final IslandView.SpringCurve pop = new IslandView.SpringCurve(0.38f), soft = new IslandView.SpringCurve(0.18f);
        int n = card.getChildCount(), k = 0;
        for (int i = 0; i < n; i++) {
            View v = card.getChildAt(i); if (v.getVisibility() != View.VISIBLE || (v.getClass() == View.class)) continue;
            v.setAlpha(0);
            if (card.expanded) v.setTranslationY(Ui.dp(12));
            else if (k == 0) { v.setScaleX(0.3f); v.setScaleY(0.3f); }
            else v.setTranslationX(Ui.dp(i == n - 1 ? 10 : -10));
            v.animate().alpha(1).scaleX(1).scaleY(1).translationX(0).translationY(0).setStartDelay(delay + 30 + k * 45L).setDuration(card.expanded ? 560 : 500)
                    .setInterpolator(k == 0 && !card.expanded ? pop : soft).start();
            k++;
        }
        if (card.expanded || n == 0) return;
        final View first = card.getChildAt(0); final Live l = card.tag; if (l == null) return;
        first.postDelayed(() -> flourish(first, l), delay + 330);
    }
    private static void flourish(final View v, Live l) {
        if (!v.isAttachedToWindow()) return;
        final int kind;
        if (l.type == Live.ALERT && ("◎".equals(l.glyph) || "⊘".equals(l.glyph))) kind = 1;               // silent / blocked: shake
        else if (l.type == Live.NOTIF || l.type == Live.ALERT && ("♪".equals(l.glyph) || "⏰".equals(l.glyph))) kind = 2;   // message, sound on, alarm: wiggle
        else if (l.type == Live.CHARGE) kind = 3;                                                            // charging: flash
        else if (l.type == Live.BT || l.type == Live.UNLOCK) kind = 4;                                     // connected: a little hop
        else kind = 5;                                                                                      // anything else: a soft pulse
        ValueAnimator a = ValueAnimator.ofFloat(0, 1); a.setDuration(kind == 3 ? 700 : 560);
        a.addUpdateListener(x -> {
            float t = (float) x.getAnimatedValue(), e = (float) Math.exp(-4.5 * t);
            switch (kind) {
                case 1: v.setTranslationX((float) (Ui.dp(4.5f) * Math.sin(t * Math.PI * 7) * e)); break;
                case 2: v.setRotation((float) (16 * Math.sin(t * Math.PI * 5) * e)); break;
                case 3: v.setAlpha(0.45f + 0.55f * (float) Math.abs(Math.cos(t * Math.PI * 2.5))); break;
                case 4: v.setTranslationY((float) (-Ui.dp(5) * Math.abs(Math.sin(t * Math.PI * 2)) * e)); break;
                default: float s2 = 1 + 0.16f * (float) Math.sin(t * Math.PI) * e; v.setScaleX(s2); v.setScaleY(s2);
            }
        });
        a.addListener(new android.animation.AnimatorListenerAdapter() { @Override public void onAnimationEnd(android.animation.Animator an) { v.setTranslationX(0); v.setTranslationY(0); v.setRotation(0); v.setAlpha(1); v.setScaleX(1); v.setScaleY(1); } });
        a.start();
    }

    // ======================= COMPACT =======================
    /** the small island is one line high: every text in it stays on one line and ends with "…" when it is too long */
    static void fitSmall(View v) {
        if (v instanceof TextView) { TextView t = (TextView) v; t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END); t.setIncludeFontPadding(false); if (t.getLayoutParams() instanceof LinearLayout.LayoutParams && ((LinearLayout.LayoutParams) t.getLayoutParams()).weight == 0 && t.getLayoutParams().width == android.view.ViewGroup.LayoutParams.WRAP_CONTENT) t.setMaxWidth(Ui.dp(170)); }
        else if (v instanceof android.view.ViewGroup) { android.view.ViewGroup g = (android.view.ViewGroup) v; for (int i = 0; i < g.getChildCount(); i++) fitSmall(g.getChildAt(i)); }
    }
    static Card compact(final Context c, final Live l, final Act a, int screenW) {
        final Card card = new Card(c); card.key = l.key; card.type = l.type; card.tag = l; card.setOrientation(LinearLayout.HORIZONTAL); card.setGravity(Gravity.CENTER_VERTICAL);
        int H = Ui.dp(P.i("h")), base = Ui.dp(P.i("w")), wide = Ui.dp(P.i("w") + (P.b("autoExpand") ? P.i("expandAmt") : 0)), maxW = screenW - Ui.dp(24);
        int icon = Math.max(14, P.i("h") - 10), padH = Math.max(Ui.dp(6), H / 4);
        card.setPadding(padH, 0, padH, 0); card.setMinimumHeight(H);
        int accent = l.color != 0 ? l.color : Ui.accent();
        switch (l.type) {
            case Live.IDLE: {
                card.prefW = base;
                if (!l.title.isEmpty()) { TextView left = t(c, l.title, 12, true, 1); card.addView(left, Ui.lpw(1)); TextView right = t(c, l.text, 12, true, 0.8f); card.addView(right); }
                break; }
            case Live.MUSIC: {
                card.prefW = Math.min(maxW, wide);
                // the cover is kept as a view and changed by bind: when a song ends and the next one starts by itself, the small island shows the NEW cover
                // (it used to keep the old song's picture until you tapped the island or pressed next, because only the wave bars were updated)
                final ImageView cov = img(c, l.art != null ? l.art : l.icon, icon, false);
                card.addView(cov); card.addView(new View(c), Ui.lpw(1));
                final Object[] shownArt = {l.art != null ? l.art : l.icon};
                final Anim.Wave w = P.b("musicWave") ? new Anim.Wave(c, P.i("wave"), P.i("waveColor") != 0 ? P.i("waveColor") : (l.color != 0 ? l.color : Ui.CYAN)) : null;   // the music wave bars (Features › Music › Wave bars: on / off)
                if (w != null) { w.set(l.playing, w.color); card.addView(w, new LinearLayout.LayoutParams(Ui.dp(icon * 1.1f), Ui.dp(icon * 0.8f))); }
                card.bind = n -> {
                    Object na = n.art != null ? n.art : n.icon;
                    if (na != shownArt[0]) { shownArt[0] = na; setImg(cov, na); }
                    if (w != null) w.set(n.playing, P.i("waveColor") != 0 ? P.i("waveColor") : (n.color != 0 ? n.color : Ui.CYAN));
                };
                break; }
            case Live.CALL: {
                card.prefW = Math.min(maxW, base + Ui.dp(130));
                android.widget.FrameLayout ph = new android.widget.FrameLayout(c);
                Lively waves = new Lively(c, Lively.CALL, 0); waves.color = Ui.GREEN; ph.addView(waves, new android.widget.FrameLayout.LayoutParams(Ui.dp(icon + 8), Ui.dp(icon + 8), Gravity.CENTER));
                Glyph g = loop(glyph(c, Glyph.PHONE, Ui.GREEN, icon), l.ringing ? 0 : 1); ph.addView(g, new android.widget.FrameLayout.LayoutParams(Ui.dp(icon), Ui.dp(icon), Gravity.CENTER));
                if (!l.ringing) waves.setAlpha(0.45f);
                card.addView(ph, new LinearLayout.LayoutParams(Ui.dp(icon + 8), Ui.dp(icon + 8)));
                TextView n = Ui.one(t(c, l.title, 13, true, 1)); n.setPadding(Ui.dp(8), 0, Ui.dp(6), 0); card.addView(n, Ui.lpw(1));
                if (!l.ringing && l.chronoBase > 0) { Chronometer ch = chrono(c, l, 13); ch.setTextColor(Ui.GREEN); card.addView(ch); }
                else card.addView(t(c, "···", 14, true, 0.8f));
                break; }
            case Live.CHARGE: {
                card.prefW = Math.min(maxW, wide);
                if ((l.style >= 0 ? l.style : P.i("chargeStyle")) >= 4) { Lively lc = new Lively(c, Lively.CHARGE, (l.style >= 0 ? l.style : P.i("chargeStyle"))); lc.level = l.progress / 100f; lc.color = l.color != 0 ? l.color : Ui.GREEN; lc.calmAfter = 20000; card.addView(lc, new LinearLayout.LayoutParams(Ui.dp(icon + 2), Ui.dp(icon + 2))); }
                else if (!l.anim.isEmpty() && P.b("liveAnims") && lively(c, l.anim, 8, 0) != null) { Lively ca = lively(c, l.anim, icon, l.color); ca.calmAfter = 20000; card.addView(ca); }   // wireless pad / fast charger
                else card.addView(loop(glyph(c, Glyph.BOLT, l.color != 0 ? l.color : Ui.GREEN, icon), 1));
                card.addView(new View(c), Ui.lpw(1));
                final TextView pc = t(c, l.progress + "%", 13, true, 1); pc.setTextColor(l.color != 0 ? l.color : Ui.GREEN); card.addView(pc);
                card.bind = n -> pc.setText(n.progress + "%");
                break; }
            case Live.TIMER: case Live.ALARM: {
                card.prefW = Math.min(maxW, wide + Ui.dp(10));
                boolean rec = "lv:rec".equals(l.glyph); int tc = rec ? Ui.RED : Ui.ORANGE;
                String tg = rec ? "lv:rec" : l.type == Live.ALARM ? "lv:alarm_clock" : "▦".equals(l.glyph) ? "lv:calendar" : l.countDown ? "lv:hourglass" : "lv:stopwatch";
                Lively tl = lively(c, tg, icon, rec ? Ui.RED : Ui.ORANGE); if (tl != null) { tl.calmAfter = 20000; card.addView(tl); } else card.addView(glyph(c, l.type == Live.ALARM ? Glyph.BELL : Glyph.CLOCK, Ui.ORANGE, icon));
                card.addView(new View(c), Ui.lpw(1));
                if (l.chrono) { Chronometer ch = chrono(c, l, 13); ch.setTextColor(tc); card.addView(ch); } else card.addView(Ui.one(t(c, l.title, 13, true, 1)));
                break; }
            case Live.SPORT: {
                card.prefW = Math.min(maxW, base + Ui.dp(150));
                final TextView line = Ui.one(t(c, l.title, 13, true, 1)); line.setGravity(Gravity.CENTER); card.addView(line, Ui.lpw(1));
                final TextView d = Ui.one(t(c, l.sub, 11, true, 0.7f)); d.setTextColor(Ui.RED); card.addView(d);
                card.bind = n -> { line.setText(n.title); d.setText(n.sub); };
                break; }
            case Live.WEATHER: {
                card.prefW = Math.min(maxW, wide);
                Feeds.Weather fw = l.payload instanceof Feeds.Weather ? (Feeds.Weather) l.payload : null;
                if (fw != null) card.addView(weatherIcon(c, fw, fw.code, fw.day, icon + 4, 15000)); else card.addView(t(c, l.glyph, 15, true, 1));
                card.addView(new View(c), Ui.lpw(1));
                final TextView tt = t(c, l.title, 13, true, 1); card.addView(tt); card.bind = n -> tt.setText(n.title);
                break; }
            case Live.NET: {
                card.prefW = Math.min(maxW, base + Ui.dp(120));
                card.addView(loop(glyph(c, Glyph.DOWN, Ui.CYAN, icon - 2), 2));
                final TextView dn = t(c, l.title, 12, true, 1); dn.setPadding(Ui.dp(4), 0, 0, 0); card.addView(dn, Ui.lpw(1));
                card.addView(loop(glyph(c, Glyph.UP, Ui.ORANGE, icon - 2), 3));
                final TextView up = t(c, l.text, 12, true, 0.85f); up.setPadding(Ui.dp(4), 0, 0, 0); card.addView(up);
                card.bind = n2 -> { dn.setText(n2.title); up.setText(n2.text); };
                break; }
            case Live.VOLUME: {
                card.prefW = Math.min(maxW, base + Ui.dp(110));
                card.addView(glyph(c, l.progress == 0 ? Glyph.MUTE : Glyph.SPEAKER, 0xFFFFFFFF, icon));
                final ProgressBar pb = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(l.max); pb.setProgress(l.progress);
                pb.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.accent())); pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x44FFFFFF));
                LinearLayout.LayoutParams lp = Ui.lpw(1); lp.setMargins(Ui.dp(8), 0, Ui.dp(4), 0); card.addView(pb, lp);
                card.bind = n -> { pb.setMax(n.max); pb.setProgress(n.progress); };
                break; }
            case Live.UNLOCK: {
                card.prefW = Math.min(maxW, wide);
                card.setGravity(Gravity.CENTER);
                final Glyph g = glyph(c, Glyph.LOCK, P.i("unlockColor"), icon + 2); card.addView(g);
                int st = P.i("unlockStyle");
                android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(0, 1); va.setDuration(520); va.setStartDelay(120);
                va.addUpdateListener(x -> { float f = (float) x.getAnimatedValue(); if (st == 1) { g.setScaleX(1 + 0.25f * (float) Math.sin(f * Math.PI)); g.setScaleY(g.getScaleX()); if (f > 0.5f) g.set(Glyph.CHECK); } else if (st == 2) { g.setRotation(360 * f); if (f > 0.6f) g.set(Glyph.UNLOCK); } else { g.open = f; g.invalidate(); } });
                va.start();
                break; }
            case Live.BT: {
                card.prefW = Math.min(maxW, base + Ui.dp(110));
                if (l.art != null) card.addView(img(c, l.art, icon, true)); else { Lively bl = lively(c, l.glyph.startsWith("lv:") ? l.glyph : "lv:buds", icon, Ui.BLUE); card.addView(bl != null ? bl : lively(c, "lv:buds", icon, Ui.BLUE)); }
                TextView n = Ui.one(t(c, l.title, 12, true, 1)); n.setPadding(Ui.dp(8), 0, Ui.dp(6), 0); card.addView(n, Ui.lpw(1));
                final Anim.Ring rg = new Anim.Ring(c, l.progress >= 0 && l.progress <= 20 ? Ui.RED : Ui.GREEN); rg.set(l.progress < 0 ? 0 : l.progress, "");
                if (l.progress >= 0 && P.b("btRing")) { card.addView(t(c, l.progress + "%", 11, true, 0.85f)); card.addView(rg, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(icon * 0.8f), Ui.dp(icon * 0.8f)), 5, 0, 0, 0)); }
                break; }
            case Live.ALERT: {
                card.prefW = Math.min(maxW, base + Ui.dp(P.i("aWidth")));
                Lively al = l.glyph.isEmpty() ? null : lively(c, moving(l.glyph, l), icon, l.color != 0 ? l.color : Ui.ORANGE);
                if (al != null) card.addView(al); else { TextView g = t(c, l.glyph, 14, true, 1); g.setTextColor(l.color != 0 ? l.color : Ui.ORANGE); card.addView(g); }
                TextView n = Ui.one(t(c, l.title, 12, true, 1)); n.setGravity(Gravity.CENTER); card.addView(n, Ui.lpw(1));
                break; }
            case Live.NAV: case Live.PROGRESS: {
                card.prefW = Math.min(maxW, base + Ui.dp(130));
                final Lively pa = progressAnim(c, l, icon + 2);
                if (pa != null) card.addView(pa);
                else if (l.extra.equals("up") || l.extra.equals("down")) card.addView(loop(glyph(c, l.extra.equals("up") ? Glyph.UP : Glyph.DOWN, l.extra.equals("up") ? Ui.ORANGE : Ui.CYAN, icon), l.extra.equals("up") ? 3 : 2));
                else card.addView(glyphOrIcon(c, l, icon, accent));
                final TextView n = Ui.one(t(c, l.title, 12, true, 1)); n.setPadding(Ui.dp(8), 0, Ui.dp(6), 0); card.addView(n, Ui.lpw(1));
                final Anim.Ring rg = new Anim.Ring(c, accent); rg.set(l.max > 0 && l.progress >= 0 ? (int) (100L * l.progress / l.max) : -1, "");
                final TextView pc = t(c, l.max > 0 && l.progress >= 0 ? (100L * l.progress / l.max) + "%" : "", 11, true, 0.85f); pc.setPadding(0, 0, Ui.dp(5), 0);
                if (l.type == Live.PROGRESS) { card.addView(pc); if (pa == null) card.addView(rg, new LinearLayout.LayoutParams(Ui.dp(icon * 0.85f), Ui.dp(icon * 0.85f))); }
                card.bind = n2 -> { n.setText(n2.title); if (pa != null && n2.type == Live.PROGRESS) { pa.progress = prog(n2); pa.stalled = n2.stalled || IslandService.offline(); } rg.set(n2.max > 0 && n2.progress >= 0 ? (int) (100L * n2.progress / n2.max) : -1, ""); pc.setText(n2.max > 0 && n2.progress >= 0 ? (100L * n2.progress / n2.max) + "%" : ""); };
                break; }
            default: { // NOTIF and anything else
                card.prefW = Math.min(maxW, base + Ui.dp(170));
                card.addView(glyphOrIcon(c, l, icon, accent));
                LinearLayout col = Ui.col(c); col.setPadding(Ui.dp(8), 0, Ui.dp(4), 0);
                col.addView(Ui.one(t(c, l.title, 12, true, 1))); if (!l.text.isEmpty()) col.addView(Ui.one(t(c, l.text, 11, false, 0.75f)));
                card.addView(col, Ui.lpw(1));
                if (!l.extra.isEmpty()) {
                    TextView ex = t(c, l.extra, 15, true, 1); ex.setTextColor("pay".equals(l.glyph) ? l.color : Ui.CYAN); ex.setLetterSpacing("otp".equals(l.glyph) ? 0.12f : 0); card.addView(ex); card.prefW = Math.min(maxW, card.prefW + Ui.dp(40));
                    if (l.isCode() && P.b("otpTapCopy")) {   // "tap to copy" hint: a small copy mark next to the code
                        TextView cp = t(c, "⧉", 13, true, 0.8f); cp.setTextColor(Ui.CYAN); cp.setPadding(Ui.dp(5), 0, 0, 0); card.addView(cp); card.prefW = Math.min(maxW, card.prefW + Ui.dp(16));
                    }
                }
                else if ("done".equals(l.glyph) && !l.anim.isEmpty() && P.b("liveAnims") && lively(c, l.anim, 8, 0) != null) { Lively dn = lively(c, l.anim, icon, accent); dn.progress = 1f; card.addView(dn); card.prefW = Math.min(maxW, card.prefW + Ui.dp(icon + 4)); }
                else if ("done".equals(l.glyph)) card.addView(lively(c, "done", 16, Ui.GREEN));
                else if (!l.anim.isEmpty() && P.b("liveAnims")) { Lively an = lively(c, l.anim, icon - 2, accent); if (an != null) { card.addView(an); card.prefW = Math.min(maxW, card.prefW + Ui.dp(icon + 4)); } }
                else if (l.color != 0) { View dot = new View(c); dot.setBackground(Ui.round(l.color, 4)); card.addView(dot, new LinearLayout.LayoutParams(Ui.dp(7), Ui.dp(7))); }
            }
        }
        fitSmall(card); card.prefW = Math.min(card.prefW, maxW);   // nothing in the small island ever wraps or spills out
        return card;
    }

    // ======================= EXPANDED =======================
    static Card expanded(final Context c, final Live l, final Act a, int screenW, int screenH) {
        final Card card = new Card(c); card.key = l.key; card.type = l.type; card.tag = l; card.expanded = true; card.setOrientation(LinearLayout.VERTICAL);
        card.prefW = Math.min(screenW - Ui.dp(20), Ui.dp(430));
        int p = Ui.dp(16); card.setPadding(p, Ui.dp(14), p, Ui.dp(14));
        int accent = l.color != 0 ? l.color : Ui.accent();
        switch (l.type) {
            case Live.MUSIC: music(c, card, l, a); break;
            case Live.CALL: call(c, card, l, a); break;
            case Live.CHARGE: {
                LinearLayout r = Ui.row(c);
                FrameLayoutBox box = new FrameLayoutBox(c);
                final Anim.Charge ch = (l.style >= 0 ? l.style : P.i("chargeStyle")) < 4 ? new Anim.Charge(c, (l.style >= 0 ? l.style : P.i("chargeStyle")), l.progress, l.color != 0 ? l.color : Ui.GREEN) : null;
                final Lively lch = ch == null ? new Lively(c, Lively.CHARGE, (l.style >= 0 ? l.style : P.i("chargeStyle"))) : null;
                if (ch != null) { ch.set(l.progress, l.playing); box.addView(ch, Ui.flp(Ui.dp(64), Ui.dp(64), Gravity.CENTER)); if ((l.style >= 0 ? l.style : P.i("chargeStyle")) == 3 || (l.style >= 0 ? l.style : P.i("chargeStyle")) == 0) box.addView(glyph(c, Glyph.BOLT, 0xFFFFFFFF, 22), Ui.flp(Ui.dp(22), Ui.dp(22), Gravity.CENTER)); }
                else { lch.level = l.progress / 100f; lch.color = l.color != 0 ? l.color : Ui.GREEN; box.addView(lch, Ui.flp(Ui.dp(64), Ui.dp(64), Gravity.CENTER)); }
                r.addView(box, new LinearLayout.LayoutParams(Ui.dp(64), Ui.dp(64)));
                LinearLayout col = Ui.col(c); col.setPadding(Ui.dp(14), 0, 0, 0);
                TextView big = t(c, l.progress + "%", 30, true, 1); big.setTextColor(l.color != 0 ? l.color : Ui.GREEN); col.addView(big);
                col.addView(t(c, l.title, 14, true, 1)); if (!l.text.isEmpty()) col.addView(t(c, l.text, 12, false, 0.7f));
                r.addView(col, Ui.lpw(1)); card.addView(r);
                final TextView[] info = batteryInfo(c, card, l);
                card.bind = n -> { if (ch != null) ch.set(n.progress, n.playing); else lch.level = n.progress / 100f; big.setText(n.progress + "%"); fillInfo(info, n); };
                break; }
            case Live.SPORT: sports(c, card, l, a, screenH); break;
            case Live.WEATHER: weather(c, card, l, a); break;
            case Live.QUICK: quick(c, card, l, a); break;
            case Live.NET: {
                card.addView(t(c, "Internet speed", 14, true, 0.7f));
                LinearLayout r = Ui.row(c); r.setPadding(0, Ui.dp(10), 0, 0);
                LinearLayout d = Ui.col(c); d.addView(t(c, "Download", 12, false, 0.6f)); final TextView dv = t(c, l.title, 24, true, 1); dv.setTextColor(Ui.CYAN); d.addView(dv); r.addView(d, Ui.lpw(1));
                LinearLayout u = Ui.col(c); u.addView(t(c, "Upload", 12, false, 0.6f)); final TextView uv = t(c, l.text, 24, true, 1); uv.setTextColor(Ui.ORANGE); u.addView(uv); r.addView(u, Ui.lpw(1));
                card.addView(r); if (!l.sub.isEmpty()) { TextView s = t(c, l.sub, 12, false, 0.6f); s.setPadding(0, Ui.dp(8), 0, 0); card.addView(s); }
                card.bind = n2 -> { dv.setText(n2.title); uv.setText(n2.text); };
                break; }
            case Live.BT: {
                LinearLayout r = Ui.row(c);
                if (l.art != null) r.addView(img(c, l.art, 52, true));
                else { Lively bl = l.glyph.startsWith("lv:") ? lively(c, l.glyph, 50, Ui.BLUE) : null; if (bl != null) r.addView(bl); else { TextView g = Ui.tile(c, l.glyph, Ui.BLUE, 52); r.addView(g); } }   // the connect animation, big
                LinearLayout col = Ui.col(c); col.setPadding(Ui.dp(14), 0, Ui.dp(8), 0); col.addView(Ui.one(t(c, l.title, 16, true, 1))); col.addView(t(c, l.text, 12, false, 0.7f));
                r.addView(col, Ui.lpw(1));
                Anim.Ring rg = new Anim.Ring(c, l.progress >= 0 && l.progress <= 20 ? Ui.RED : Ui.GREEN); rg.set(l.progress < 0 ? 0 : l.progress, l.progress < 0 ? "—" : l.progress + "%");
                if (P.b("btRing")) r.addView(rg, new LinearLayout.LayoutParams(Ui.dp(52), Ui.dp(52))); card.addView(r);
                break; }
            default: notif(c, card, l, a, accent, screenH);
        }
        return card;
    }

    /** a FrameLayout usable inside the cards (kept here so Cards has no other dependencies) */
    static final class FrameLayoutBox extends android.widget.FrameLayout { FrameLayoutBox(Context c) { super(c); } }

    private static void header(Context c, LinearLayout card, Live l, final Act a) {
        LinearLayout h = Ui.row(c);
        if (l.icon != null && l.type != Live.MUSIC) h.addView(img(c, l.icon, 18, l.type == Live.CALL));
        TextView app = Ui.one(t(c, l.sub.isEmpty() ? " " : l.sub, 12, true, 0.65f)); app.setPadding(Ui.dp(l.icon != null ? 7 : 0), 0, 0, 0); h.addView(app, Ui.lpw(1));
        if (!l.anim.isEmpty() && P.b("liveAnims") && l.type != Live.PROGRESS && l.type != Live.NAV) { Lively an = lively(c, l.anim, 22, 0); if (an != null) { an.calmAfter = 0; an.setOnClickListener(v -> a.act(l, "changeAnim", null)); h.addView(an, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(26), Ui.dp(26)), 0, 0, 6, 0)); } }
        if (l.posted > 0 && l.type == Live.NOTIF) h.addView(t(c, DateUtils.getRelativeTimeSpanString(l.posted, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE), 11, false, 0.5f));
        View open = btn(c, Glyph.OPEN, 0x22FFFFFF, fg(), 28, v -> a.act(l, "open", null)); h.addView(open, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(28), Ui.dp(28)), 8, 0, 0, 0));
        card.addView(h); card.addView(Ui.gap(c, 10));
    }

    private static void notif(final Context c, final Card card, final Live l, final Act a, int accent, int screenH) {
        header(c, card, l, a);
        final ProgressBar[] pbRef = {null};
        LinearLayout body = Ui.row(c); body.setGravity(Gravity.TOP);
        if (l.art instanceof Bitmap && l.type == Live.NOTIF) { /* big picture shown below */ }
        else if (l.type == Live.NAV || l.type == Live.PROGRESS) { Lively pa = progressAnim(c, l, 40); if (pa != null) { pa.setOnClickListener(v -> a.act(l, "changeAnim", null)); pa.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(46), Ui.dp(46))); body.addView(pa); } else if (l.icon != null) body.addView(img(c, l.icon, 40, false)); }
        LinearLayout col = Ui.col(c); col.setPadding(body.getChildCount() > 0 ? Ui.dp(12) : 0, 0, 0, 0);
        final TextView ttl = t(c, l.title, 16, true, 1); col.addView(ttl);
        final boolean live = l.type == Live.PROGRESS || l.type == Live.NAV;
        TextView tx0 = null;
        if (!l.text.isEmpty() || live) {
            TextView tx = t(c, l.text, 14, false, 0.85f); tx0 = tx; if (l.text.isEmpty()) tx.setVisibility(View.GONE); tx.setLineSpacing(0, 1.15f); tx.setPadding(0, Ui.dp(4), 0, 0);
            ScrollView sv = new ScrollView(c) { @Override protected void onMeasure(int ws, int hs) { super.onMeasure(ws, MeasureSpec.makeMeasureSpec(Math.min((int) (screenH * 0.3f), Ui.dp(260)), MeasureSpec.AT_MOST)); } };
            sv.setVerticalScrollBarEnabled(false); sv.addView(tx); col.addView(sv);
        }
        if (l.type == Live.PROGRESS || l.type == Live.NAV || l.type == Live.TIMER || l.type == Live.ALARM) {
            if (l.chrono) { Chronometer ch = chrono(c, l, 26); ch.setTextColor(Ui.ORANGE); col.addView(ch); }
            if (l.max > 0 && l.progress >= 0 || l.type == Live.PROGRESS) {
                ProgressBar pb = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(Math.max(1, l.max)); pb.setProgress(Math.max(0, l.progress)); pb.setIndeterminate(l.max <= 0 || l.progress < 0); pbRef[0] = pb;
                pb.setProgressTintList(android.content.res.ColorStateList.valueOf(accent)); pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x33FFFFFF));
                col.addView(pb, Ui.margins(new LinearLayout.LayoutParams(Ui.MATCH, Ui.dp(6)), 0, 10, 0, 0));
            }
        }
        body.addView(col, Ui.lpw(1)); card.addView(body);
        if (!l.extra.isEmpty() && ("otp".equals(l.glyph) || "pay".equals(l.glyph))) {
            LinearLayout big = Ui.row(c); big.setPadding(0, Ui.dp(12), 0, 0);
            TextView v = t(c, l.extra, 30, true, 1); v.setTextColor("pay".equals(l.glyph) ? l.color : Ui.CYAN); v.setLetterSpacing("otp".equals(l.glyph) ? 0.18f : 0); big.addView(v, Ui.lpw(1));
            if ("otp".equals(l.glyph)) big.addView(chip(c, "Copy", Ui.alpha(Ui.CYAN, 0.9f), x -> a.act(l, "copyCode", l.extra)));
            card.addView(big);
        }
        TextView sub0 = null;
        if (l.type == Live.PROGRESS) { TextView e = t(c, l.sub, 12, true, 0.6f); e.setPadding(0, Ui.dp(6), 0, 0); if (l.sub.isEmpty()) e.setVisibility(View.GONE); card.addView(e); sub0 = e; }
        if (live) {   // a download / upload / route updates many times a second: change the words and the bar in place, never rebuild (no blinking, even when open)
            final TextView txF = tx0, subF = sub0;
            card.bind = n2 -> {
                ttl.setText(n2.title);
                if (txF != null) { txF.setText(n2.text); txF.setVisibility(n2.text.isEmpty() ? View.GONE : View.VISIBLE); }
                ProgressBar pb = pbRef[0]; if (pb != null) { boolean ind = n2.max <= 0 || n2.progress < 0; if (pb.isIndeterminate() != ind) pb.setIndeterminate(ind); if (!ind) { pb.setMax(n2.max); pb.setProgress(n2.progress); } }
                if (subF != null) { subF.setText(n2.sub); subF.setVisibility(n2.sub.isEmpty() ? View.GONE : View.VISIBLE); }
            };
        }
        if (l.art instanceof Bitmap && l.type == Live.NOTIF) { ImageView pic = img(c, l.art, 10, false); pic.setAdjustViewBounds(true); pic.setScaleType(ImageView.ScaleType.FIT_CENTER); card.addView(pic, Ui.margins(new LinearLayout.LayoutParams(Ui.MATCH, Ui.dp(150)), 0, 10, 0, 0)); }

        // the app's own buttons (Reply, Mark as read, Snooze ...)
        Notification n = l.payload instanceof StatusBarNotification ? ((StatusBarNotification) l.payload).getNotification() : null;
        final LinearLayout acts = Ui.row(c);
        final LinearLayout replyRow = Ui.row(c); replyRow.setVisibility(View.GONE);
        if (n != null && n.actions != null) {
            for (int i = 0; i < n.actions.length && i < 3; i++) {
                final Notification.Action ac = n.actions[i]; final int idx = i; if (ac == null || ac.title == null) continue;
                final boolean input = ac.getRemoteInputs() != null && ac.getRemoteInputs().length > 0;
                acts.addView(chip(c, ac.title.toString(), input ? Ui.alpha(accent, 0.9f) : 0x26FFFFFF, v -> {
                    if (input) { replyRow.setVisibility(View.VISIBLE); acts.setVisibility(View.GONE); a.act(l, "replyOpen", replyRow.getChildAt(0)); }
                    else a.act(l, "action", idx);
                }));
            }
        }
        if (l.payload instanceof String[]) for (final String ch : (String[]) l.payload) if (!ch.trim().isEmpty()) acts.addView(chip(c, ch.trim(), 0x26FFFFFF, v -> a.act(l, "choice", ch.trim())));
        if (l.type == Live.NOTIF && !l.isCode() && P.b("smartChips")) {
            final String ph = Feeds.phone(l.text), url = Feeds.url(l.text);
            if (!ph.isEmpty()) acts.addView(chip(c, "Call", Ui.alpha(Ui.GREEN, 0.85f), v -> a.act(l, "dial", ph)));
            if (!url.isEmpty()) acts.addView(chip(c, "Open link", Ui.alpha(Ui.BLUE, 0.85f), v -> a.act(l, "openUrl", url)));
            if (!l.text.isEmpty()) acts.addView(chip(c, "Copy text", 0x26FFFFFF, v -> a.act(l, "copyText", null)));
        }
        if (l.isCode() && (l.payload != null || !l.pkg.isEmpty())) acts.addView(chip(c, "Open", 0x26FFFFFF, v -> a.act(l, "open", null)));
        if (l.type == Live.NOTIF) acts.addView(chip(c, "Dismiss", 0x26FFFFFF, v -> a.act(l, "dismiss", null)));
        if (acts.getChildCount() > 0) {
            HorizontalScrollView hs = new HorizontalScrollView(c); hs.setHorizontalScrollBarEnabled(false); hs.addView(acts);
            card.addView(hs, Ui.margins(new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP), 0, 12, 0, 0));
        }
        // reply box (shown after tapping Reply)
        final EditText et = new EditText(c); et.setHint("Reply"); et.setHintTextColor(0x88FFFFFF); et.setTextColor(0xFFFFFFFF); et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setBackground(Ui.round(0x26FFFFFF, 18)); et.setPadding(Ui.dp(14), Ui.dp(8), Ui.dp(14), Ui.dp(8)); et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        et.setMaxLines(3); et.setImeOptions(EditorInfo.IME_ACTION_SEND);
        replyRow.addView(et, Ui.lpw(1));
        final Runnable send = () -> { String s = et.getText().toString().trim(); if (!s.isEmpty()) a.act(l, "reply", s); };
        et.setOnEditorActionListener((v, id, ev) -> { send.run(); return true; });
        replyRow.addView(btn(c, Glyph.PLAY, accent, 0xFFFFFFFF, 36, v -> send.run()), Ui.margins(new LinearLayout.LayoutParams(Ui.dp(36), Ui.dp(36)), 8, 0, 0, 0));
        card.addView(replyRow, Ui.margins(new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP), 0, 12, 0, 0));
    }

    private static void music(final Context c, final Card card, final Live l, final Act a) {
        LinearLayout top = Ui.row(c);
        final ImageView art = img(c, l.art != null ? l.art : l.icon, 76, false); top.addView(art);
        LinearLayout col = Ui.col(c); col.setPadding(Ui.dp(14), 0, Ui.dp(8), 0);
        final TextView title = Ui.one(t(c, l.title, 19, true, 1)), artist = Ui.one(t(c, l.text, 14, false, 0.8f)), album = Ui.one(t(c, l.album, 12.5f, false, 0.55f));
        artist.setPadding(0, Ui.dp(3), 0, 0); album.setPadding(0, Ui.dp(2), 0, 0); if (l.album.isEmpty()) album.setVisibility(View.GONE);
        col.addView(title); col.addView(artist); col.addView(album); top.addView(col, Ui.lpw(1));
        final Anim.Wave w = P.b("musicWave") ? new Anim.Wave(c, P.i("wave"), P.i("waveColor") != 0 ? P.i("waveColor") : (l.color != 0 ? l.color : Ui.CYAN)) : null;
        if (w != null) { w.set(l.playing, w.color); top.addView(w, new LinearLayout.LayoutParams(Ui.dp(30), Ui.dp(22))); }
        top.setOnClickListener(v -> a.act(l, "open", null));
        card.addView(top);

        LinearLayout sr = Ui.row(c); sr.setPadding(0, Ui.dp(10), 0, 0);
        final TextView t0 = t(c, "0:00", 11, false, 0.6f), t1 = t(c, mmss(l.max), 11, false, 0.6f);
        final SeekBar sb = new SeekBar(c); Ui.tintSeek(sb); sb.setMax(Math.max(1, l.max)); sb.setProgress((int) musicPos(l)); sb.setPadding(Ui.dp(12), 0, Ui.dp(12), 0);
        sb.setThumb(null); sb.setTag("show"); sb.setOnTouchListener((v, e) -> true);   // the playing line only shows where the song is: it can not be moved
        sr.setGravity(Gravity.CENTER_VERTICAL); sr.addView(t0); sr.addView(sb, new LinearLayout.LayoutParams(0, Ui.dp(24), 1)); sr.addView(t1); card.addView(sr); if (l.max <= 0) t1.setText("–:––");   // a tall touch area: a tap anywhere on or near the line moves the song there
        final boolean[] drag = {false};

        LinearLayout ctl = Ui.row(c); ctl.setGravity(Gravity.CENTER); ctl.setPadding(0, Ui.dp(8), 0, 0);
        int f = fg();
        // 10 s back / forward (Features › Music › 10 s skip buttons), shown only when the playing app can jump inside a song
        final View rew = btn(c, Glyph.REW, 0, f, 40, v -> a.act(card.tag, "rew", null)), ffw = btn(c, Glyph.FFW, 0, f, 40, v -> a.act(card.tag, "ffw", null));
        final boolean skip10 = P.b("musicSkip10");
        rew.setVisibility(skip10 && l.canSkip ? View.VISIBLE : View.GONE); ffw.setVisibility(skip10 && l.canSkip ? View.VISIBLE : View.GONE);
        ctl.addView(rew, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(40), Ui.dp(40)), 0, 0, 10, 0));
        ctl.addView(btn(c, Glyph.PREV, 0, f, 46, v -> a.act(card.tag, "prev", null)));
        final View[] pp = new View[1];
        pp[0] = btn(c, l.playing ? Glyph.PAUSE : Glyph.PLAY, 0x26FFFFFF, f, 56, v -> a.act(card.tag, card.tag.playing ? "pause" : "play", null));
        ctl.addView(pp[0], Ui.margins(new LinearLayout.LayoutParams(Ui.dp(56), Ui.dp(56)), 14, 0, 14, 0));
        ctl.addView(btn(c, Glyph.NEXT, 0, f, 46, v -> a.act(card.tag, "next", null)));
        ctl.addView(ffw, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(40), Ui.dp(40)), 10, 0, 0, 0));
        card.addView(ctl);

        card.tag = l;
        final Runnable tick = new Runnable() { public void run() {
            if (!card.isAttachedToWindow()) return;
            if (!drag[0]) { long pos = musicPos(card.tag); sb.setProgress((int) pos); t0.setText(mmss(pos)); }
            card.postDelayed(this, 500);
        } };
        card.post(tick);
        card.bind = n -> {
            card.tag = n; title.setText(n.title); artist.setText(n.text); album.setText(n.album); album.setVisibility(n.album.isEmpty() ? View.GONE : View.VISIBLE); setImg(art, n.art != null ? n.art : n.icon);
            sb.setMax(Math.max(1, n.max)); t1.setText(n.max > 0 ? mmss(n.max) : "–:––");   /* a player that has not said how long the song is yet: the line waits for it */ if (w != null) w.set(n.playing, P.i("waveColor") != 0 ? P.i("waveColor") : (n.color != 0 ? n.color : Ui.CYAN));
            View g = ((LinearLayout) pp[0]).getChildAt(0); if (g instanceof Glyph) ((Glyph) g).set(n.playing ? Glyph.PAUSE : Glyph.PLAY);
            int sv = skip10 && n.canSkip ? View.VISIBLE : View.GONE; rew.setVisibility(sv); ffw.setVisibility(sv);
        };
    }

    private static void call(final Context c, final Card card, final Live l, final Act a) {
        LinearLayout top = Ui.row(c);
        if (l.art != null) top.addView(img(c, l.art, 48, true)); else { TextView av = Ui.tile(c, l.title.isEmpty() ? "?" : l.title.substring(0, 1).toUpperCase(), Ui.GRAY, 48); av.setBackground(Ui.round(0xFF3A3A3C, 24)); top.addView(av); }
        LinearLayout col = Ui.col(c); col.setPadding(Ui.dp(12), 0, Ui.dp(8), 0);
        col.addView(Ui.one(t(c, l.title, 17, true, 1)));
        if (l.ringing || l.chronoBase <= 0) col.addView(Ui.one(t(c, l.text.isEmpty() ? "Incoming call" : l.text, 13, false, 0.7f)));
        else { Chronometer ch = chrono(c, l, 13); ch.setTextColor(Ui.GREEN); col.addView(ch); }
        top.addView(col, Ui.lpw(1)); card.addView(top);
        LinearLayout r = Ui.row(c); r.setGravity(Gravity.CENTER); r.setPadding(0, Ui.dp(14), 0, 0);
        if (l.ringing) {
            r.addView(btn(c, Glyph.HANGUP, Ui.RED, 0xFFFFFFFF, 56, v -> a.act(l, "decline", null)));
            if (!l.sub.isEmpty()) r.addView(btn(c, Glyph.MSG, 0x33FFFFFF, 0xFFFFFFFF, 46, v -> a.act(l, "smsMenu", null)), Ui.margins(new LinearLayout.LayoutParams(Ui.dp(46), Ui.dp(46)), 28, 0, 28, 0));
            else r.addView(new View(c), new LinearLayout.LayoutParams(Ui.dp(72), 1));
            r.addView(btn(c, Glyph.PHONE, Ui.GREEN, 0xFFFFFFFF, 56, v -> a.act(l, "answer", null)));
        } else {
            final View sp = btn(c, Glyph.SPEAKER, a.state("speaker") ? 0xFFFFFFFF : 0x33FFFFFF, a.state("speaker") ? 0xFF000000 : 0xFFFFFFFF, 50, null);
            sp.setOnClickListener(v -> a.act(l, "speaker", null));
            final View mu = btn(c, Glyph.MUTE, a.state("mute") ? 0xFFFFFFFF : 0x33FFFFFF, a.state("mute") ? 0xFF000000 : 0xFFFFFFFF, 50, null);
            mu.setOnClickListener(v -> a.act(l, "mute", null));
            r.addView(sp); r.addView(mu, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(50), Ui.dp(50)), 22, 0, 22, 0));
            r.addView(btn(c, Glyph.HANGUP, Ui.RED, 0xFFFFFFFF, 50, v -> a.act(l, "end", null)));
        }
        card.addView(r);
    }

    private static void sports(final Context c, final Card card, final Live l, final Act a, int screenH) {
        LinearLayout h = Ui.row(c); h.addView(t(c, "Live scores", 15, true, 1), Ui.lpw(1));
        h.addView(btn(c, Glyph.CLOCK, 0x22FFFFFF, fg(), 28, v -> a.act(l, "refresh", null))); card.addView(h); card.addView(Ui.gap(c, 6));
        LinearLayout list = Ui.col(c);
        @SuppressWarnings("unchecked") List<Feeds.Match> ms = l.payload instanceof List ? (List<Feeds.Match>) l.payload : new java.util.ArrayList<Feeds.Match>();
        for (final Feeds.Match m : ms) {
            LinearLayout r = Ui.row(c); r.setPadding(Ui.dp(10), Ui.dp(8), Ui.dp(10), Ui.dp(8)); r.setBackground(Ui.pressable(Ui.round(0x14FFFFFF, 14), 14));
            LinearLayout teams = Ui.col(c);
            LinearLayout r1 = Ui.row(c); r1.addView(Ui.one(t(c, m.aName.isEmpty() ? m.a : m.aName, 13, true, 1)), Ui.lpw(1)); r1.addView(t(c, m.aScore, 14, true, 1));
            LinearLayout r2 = Ui.row(c); r2.addView(Ui.one(t(c, m.bName.isEmpty() ? m.b : m.bName, 13, true, 1)), Ui.lpw(1)); r2.addView(t(c, m.bScore, 14, true, 1));
            teams.addView(r1); teams.addView(r2); r.addView(teams, Ui.lpw(1));
            TextView d = t(c, m.detail, 11, true, 0.8f); d.setGravity(Gravity.END); d.setTextColor(m.live() ? Ui.RED : Ui.alpha(fg(), 0.6f)); d.setPadding(Ui.dp(10), 0, 0, 0); d.setMaxWidth(Ui.dp(110));
            r.addView(d);
            if (!m.link.isEmpty()) r.setOnClickListener(v -> a.act(l, "link", m.link));
            list.addView(r, Ui.margins(new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP), 0, 0, 0, 6));
        }
        if (ms.isEmpty()) list.addView(t(c, "No matches right now.", 13, false, 0.6f));
        ScrollView sv = new ScrollView(c) { @Override protected void onMeasure(int ws, int hs) { super.onMeasure(ws, MeasureSpec.makeMeasureSpec((int) (screenH * 0.45f), MeasureSpec.AT_MOST)); } };
        sv.addView(list); card.addView(sv);
        card.addView(Ui.gap(c, 4)); card.addView(t(c, "Scores from ESPN. They can be late or missing.", 10, false, 0.4f));
    }

    /** four tiles under the charging card: temperature, voltage, health, current / charge (each with a small pulse) */
    private static TextView[] batteryInfo(Context c, Card card, Live l) {
        if (!(l.payload instanceof int[])) return null;
        LinearLayout row = Ui.row(c); row.setPadding(0, Ui.dp(12), 0, 0);
        String[] names = {"Temp", "Voltage", "Health", "Current"}; int[] cols = {Ui.ORANGE, Ui.YELLOW, Ui.GREEN, Ui.CYAN};
        TextView[] vals = new TextView[4];
        for (int i = 0; i < 4; i++) {
            LinearLayout tile = Ui.col(c); tile.setGravity(Gravity.CENTER_HORIZONTAL); tile.setPadding(Ui.dp(4), Ui.dp(8), Ui.dp(4), Ui.dp(8)); tile.setBackground(Ui.round(0x1AFFFFFF, 14));
            vals[i] = t(c, "", 14, true, 1); vals[i].setTextColor(cols[i]); tile.addView(vals[i]); tile.addView(t(c, names[i], 10, false, 0.6f));
            row.addView(tile, Ui.margins(Ui.lpw(1), i == 0 ? 0 : 4, 0, i == 3 ? 0 : 4, 0));
        }
        card.addView(row); fillInfo(vals, l); return vals;
    }
    private static void fillInfo(TextView[] v, Live l) {
        if (v == null || !(l.payload instanceof int[])) return; int[] b = (int[]) l.payload;
        v[0].setText(String.format(java.util.Locale.US, "%.1f°", b[0] / 10f)); v[1].setText(b[1] > 0 ? String.format(java.util.Locale.US, "%.2f V", b[1] / 1000f) : "—"); if (b[0] == 0) v[0].setText("—");
        v[2].setText(b[2] == 2 ? "Good" : b[2] == 3 ? "Hot" : b[2] == 4 ? "Dead" : b[2] == 5 ? "Over V" : b[2] == 7 ? "Cold" : "OK");
        v[3].setText(b[3] != 0 ? Math.abs(b[3]) + " mA" : b[4] > 0 ? b[4] + " mAh" : "—");
    }

    private static void weather(final Context c, final Card card, final Live l, final Act a) {
        Feeds.Weather w = l.payload instanceof Feeds.Weather ? (Feeds.Weather) l.payload : null;
        LinearLayout h = Ui.row(c); h.addView(Ui.one(t(c, w == null || w.place.isEmpty() ? "Weather" : w.place, 14, true, 0.85f)), Ui.lpw(1));
        h.addView(btn(c, Glyph.CLOCK, 0x22FFFFFF, fg(), 28, v -> a.act(l, "refresh", null))); card.addView(h);
        if (w == null) { card.addView(t(c, "Loading…", 13, false, 0.6f)); return; }
        Lively sky = new Lively(c, Lively.SCENE, Lively.kindOf(w.code, (float) w.wind)); sky.night = !w.day; card.backdrop = sky;
        String u = P.b("weatherF") ? "°F" : "°C";
        LinearLayout r = Ui.row(c); r.setPadding(0, Ui.dp(6), 0, 0);
        r.addView(weatherIcon(c, w, w.code, w.day, 56, 0));
        LinearLayout col = Ui.col(c); col.setPadding(Ui.dp(12), 0, 0, 0);
        col.addView(t(c, Math.round(w.temp) + u, 32, true, 1)); col.addView(t(c, Feeds.sky(w.code), 13, true, 0.8f)); r.addView(col, Ui.lpw(1));
        LinearLayout col2 = Ui.col(c); col2.setGravity(Gravity.END);
        col2.addView(t(c, "H " + Math.round(w.hi) + "°  L " + Math.round(w.lo) + "°", 12, true, 0.85f));
        col2.addView(t(c, "Feels " + Math.round(w.feels) + "°", 12, false, 0.7f));
        col2.addView(t(c, w.humidity + "% · " + Math.round(w.wind) + (P.b("weatherF") ? " mph" : " km/h"), 12, false, 0.7f));
        r.addView(col2); card.addView(r);
        LinearLayout hours = Ui.row(c); hours.setPadding(0, Ui.dp(12), 0, 0);
        for (int i = 0; i < w.hours.size(); i++) {
            LinearLayout hc = Ui.col(c); hc.setGravity(Gravity.CENTER_HORIZONTAL);
            hc.addView(t(c, Feeds.hourLabel(w.hours.get(i)), 11, false, 0.6f)); hc.addView(weatherIcon(c, w, w.hourCode.get(i), w.day, 24, 0)); hc.addView(t(c, Math.round(w.hourTemp.get(i)) + "°", 12, true, 1));
            hours.addView(hc, Ui.lpw(1));
        }
        card.addView(hours);
        card.addView(Ui.gap(c, 6)); card.addView(t(c, w.fromApp ? "From your weather app" : "Weather data by Open-Meteo.com (CC BY 4.0)", 10, false, 0.4f));
    }

    static final String[][] TILES = {{"torch", "Torch", "✦"}, {"wifi", "Wi-Fi", "≋"}, {"bt", "Bluetooth", "ᛒ"}, {"dnd", "Do not disturb", "☾"}, {"ringer", "Sound", "♪"},
            {"rotate", "Rotate", "⟳"}, {"shot", "Screenshot", "⧉"}, {"lock", "Lock", "⚿"}, {"power", "Power menu", "⏻"}, {"shade", "Notifications", "☰"}, {"data", "Mobile data", "⇅"}, {"location", "Location", "◉"}, {"search", "Search", "⌕"}, {"timer", "Timer", "◴"}, {"focus", "Focus", "◎"}};

    private static void quick(final Context c, final Card card, final Live l, final Act a) {
        LinearLayout grid = Ui.col(c); LinearLayout row = null; int n = 0;
        for (String k : P.s("quickTiles").split(",")) {
            String[] def = null; for (String[] d : TILES) if (d[0].equals(k.trim())) def = d; if (def == null) continue;
            if (n % 4 == 0) { row = Ui.row(c); grid.addView(row, Ui.margins(new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP), 0, 0, 0, 10)); }
            final String key = def[0]; boolean on = a.state(key);
            LinearLayout cell = Ui.col(c); cell.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView ic = Ui.circle(c, def[2], on ? Ui.accent() : 0x2EFFFFFF, 0xFFFFFFFF, 50); ic.setOnClickListener(v -> a.act(l, "quick", key));
            cell.addView(ic); TextView lb = Ui.one(t(c, def[1], 10, false, 0.75f)); lb.setGravity(Gravity.CENTER); lb.setPadding(0, Ui.dp(4), 0, 0); cell.addView(lb, new LinearLayout.LayoutParams(Ui.dp(70), Ui.WRAP));
            row.addView(cell, Ui.lpw(1)); n++;
        }
        while (row != null && n % 4 != 0) { row.addView(new View(c), Ui.lpw(1)); n++; }
        card.addView(grid);
        card.addView(slider(c, "☀", a.level("brightness"), 255, v -> a.act(l, "brightness", v)));
        card.addView(slider(c, "♪", a.level("volume"), Math.max(1, a.level("volumeMax")), v -> a.act(l, "volume", v)));
        String apps = P.s("quickApps");
        if (!apps.isEmpty()) {
            LinearLayout ar = Ui.row(c); ar.setPadding(0, Ui.dp(10), 0, 0);
            for (String pkg : apps.split(",")) {
                if (pkg.trim().isEmpty()) continue;
                Drawable d = null; try { d = c.getPackageManager().getApplicationIcon(pkg.trim()); } catch (Exception ignored) { }
                if (d == null) continue;
                ImageView iv = img(c, d, 40, false); final String pk = pkg.trim(); iv.setOnClickListener(v -> a.act(l, "app", pk)); iv.setClickable(true);
                ar.addView(iv, Ui.margins(new LinearLayout.LayoutParams(Ui.dp(40), Ui.dp(40)), 0, 0, 12, 0));
            }
            HorizontalScrollView hs = new HorizontalScrollView(c); hs.setHorizontalScrollBarEnabled(false); hs.addView(ar); card.addView(hs);
        }
    }
    interface IntCb { void on(int v); }
    static View slider(Context c, String glyph, int value, int max, final IntCb cb) {
        LinearLayout r = Ui.row(c); r.setPadding(0, Ui.dp(6), 0, 0);
        r.addView(t(c, glyph, 16, true, 0.9f), new LinearLayout.LayoutParams(Ui.dp(24), Ui.WRAP));
        SeekBar sb = new SeekBar(c); Ui.tintSeek(sb); sb.setMax(max); sb.setProgress(Math.max(0, value));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean u) { if (u) cb.on(v); }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        r.addView(sb, Ui.lpw(1)); return r;
    }
}
