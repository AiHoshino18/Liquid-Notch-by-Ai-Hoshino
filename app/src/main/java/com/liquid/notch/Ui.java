package com.liquid.notch;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/** Liquid glass look (Liquid Dark style, many colours instead of all red) built in code: cards, coloured icon tiles, switches, sliders. */
final class Ui {
    private Ui() {}
    static final int BG = 0xFF000000, TEXT = 0xFFFFFFFF, SUB = 0x99EBEBF5, LINE = 0x1FFFFFFF;
    // the colours of the icon tiles (Apple-like system colours)
    static final int RED = 0xFFFF453A, ORANGE = 0xFFFF9F0A, YELLOW = 0xFFFFD60A, GREEN = 0xFF30D158, MINT = 0xFF63E6E2, TEAL = 0xFF40C8E0,
            CYAN = 0xFF64D2FF, BLUE = 0xFF0A84FF, INDIGO = 0xFF5E5CE6, PURPLE = 0xFFBF5AF2, PINK = 0xFFFF375F, BROWN = 0xFFAC8E68, GRAY = 0xFF8E8E93;
    static final int[] PALETTE = {0xFF000000, 0xFF1C1C2E, RED, ORANGE, YELLOW, GREEN, MINT, TEAL, CYAN, BLUE, INDIGO, PURPLE, PINK, BROWN, GRAY, 0xFFFFFFFF};

    static float density = 3f;
    static int dp(float v) { return Math.round(v * density); }
    static int you;   // the wallpaper colour (Android 12+), set by the island service
    static int accent() { return P.b("accentYou") && you != 0 ? you : P.i("accent"); }

    static Typeface font(int style, boolean bold) {
        String fam;
        switch (style) { case 1: fam = "sans-serif-condensed"; break; case 2: fam = "serif"; break; case 3: fam = "monospace"; break; case 4: fam = "casual"; break; default: fam = bold ? "sans-serif-medium" : "sans-serif"; }
        return Typeface.create(fam, bold && style != 0 ? Typeface.BOLD : Typeface.NORMAL);
    }

    static GradientDrawable round(int color, float radiusDp) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(radiusDp)); return g; }

    /** a liquid glass card: soft white glass, a thin bright edge */
    static Drawable glass(float radiusDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x1CFFFFFF, 0x0DFFFFFF});
        g.setCornerRadius(dp(radiusDp)); g.setStroke(Math.max(1, dp(0.8f)), 0x24FFFFFF);
        return g;
    }
    static Drawable pressable(Drawable base, float radiusDp) { return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), base, round(0xFFFFFFFF, radiusDp)); }

    static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c); t.setText(s); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); t.setTextColor(color);
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL)); t.setIncludeFontPadding(false);
        return t;
    }
    static TextView one(TextView t) { t.setSingleLine(true); t.setEllipsize(TextUtils.TruncateAt.END); return t; }

    /** coloured rounded icon tile with a white symbol */
    static TextView tile(Context c, String glyph, int color, int sizeDp) {
        TextView t = new TextView(c); t.setText(glyph); t.setGravity(Gravity.CENTER); t.setTextColor(0xFFFFFFFF);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeDp * 0.48f); t.setIncludeFontPadding(false);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{lighten(color, 0.18f), color});
        g.setCornerRadius(dp(sizeDp * 0.28f)); t.setBackground(g);
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return t;
    }

    static int lighten(int c, float f) { return Color.rgb(Math.min(255, (int) (Color.red(c) + (255 - Color.red(c)) * f)), Math.min(255, (int) (Color.green(c) + (255 - Color.green(c)) * f)), Math.min(255, (int) (Color.blue(c) + (255 - Color.blue(c)) * f))); }
    static int mix(int a, int b, float f) { return Color.argb((int) (Color.alpha(a) + (Color.alpha(b) - Color.alpha(a)) * f), (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * f), (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * f), (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f)); }
    /** multiplies a colour's own opacity (0..1) */
    static int fade(int c, float a) { return (c & 0x00FFFFFF) | (Math.round((c >>> 24) * Math.max(0, Math.min(1, a))) << 24); }
    static boolean clear() { return P.i("bg") == 4 || P.i("bgAlpha") < 55; }
    static int alpha(int c, float a) { return (c & 0x00FFFFFF) | (Math.round(255 * a) << 24); }
    static String hex(int c) { return String.format("#%06X", c & 0xFFFFFF); }

    static LinearLayout col(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); return l; }
    static LinearLayout row(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    static LinearLayout.LayoutParams lpw(float weight) { return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight); }
    static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) { p.setMargins(dp(l), dp(t), dp(r), dp(b)); return p; }
    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    static Switch toggle(Context c, boolean on) {
        Switch s = new Switch(c); s.setChecked(on);
        int[][] st = {{android.R.attr.state_checked}, {}};
        s.setThumbTintList(new ColorStateList(st, new int[]{0xFFFFFFFF, 0xFFE5E5EA}));
        s.setTrackTintList(new ColorStateList(st, new int[]{GREEN, 0x55787880}));
        return s;
    }

    static void tintSeek(SeekBar sb) {
        sb.setProgressTintList(ColorStateList.valueOf(accent()));
        sb.setThumbTintList(ColorStateList.valueOf(0xFFFFFFFF));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(0x55787880));
    }

    /** a round button with a symbol (island and settings) */
    static TextView circle(Context c, String glyph, int bg, int fg, int sizeDp) {
        TextView t = new TextView(c); t.setText(glyph); t.setGravity(Gravity.CENTER); t.setTextColor(fg); t.setIncludeFontPadding(false);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeDp * 0.42f);
        GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(bg);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), g, null));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return t;
    }

    /** a pill button with a word */
    static TextView pill(Context c, String label, int bg, int fg) {
        TextView t = text(c, label, 14, fg, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(14), dp(9), dp(14), dp(9));
        t.setBackground(pressable(round(bg, 20), 20)); return t;
    }

    static View gap(Context c, int dpH) { View v = new View(c); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(dpH))); return v; }
    static View hline(Context c) { View v = new View(c); v.setBackgroundColor(LINE); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, Math.max(1, dp(0.6f))); p.setMargins(dp(60), 0, 0, 0); v.setLayoutParams(p); return v; }
    static FrameLayout.LayoutParams flp(int w, int h, int gravity) { return new FrameLayout.LayoutParams(w, h, gravity); }

    // symbols used for icons (text style, white on coloured tiles)
    static final String G_DISPLAY = "▭", G_HIDE = "⊘", G_WARN = "!", G_QUICK = "◫", G_NOTIF = "✉", G_CALL = "☎", G_WEATHER = "☁", G_BT = "ᛒ", G_MUSIC = "♫",
            G_BORDER = "▢", G_TRACK = "➤", G_ALERT = "◎", G_GESTURE = "☝", G_HIDEAPP = "◌", G_HELP = "?", G_UPDATE = "↻", G_NEW = "✦", G_SETTINGS = "⚙",
            G_CHARGE = "ϟ", G_UNLOCK = "⊙", G_TIMER = "◴", G_THEME = "◐", G_BATTERY = "▮", G_BACKUP = "⇅", G_ABOUT = "i", G_PERM = "✓", G_VOL = "♪",
            G_PLAY = "▶", G_PAUSE = "❚❚", G_NEXT = "⏭", G_PREV = "⏮", G_CHECK = "✓", G_CLOSE = "✕", G_LOCK = "⚿", G_HEART = "♥", G_STAR = "★";
}
