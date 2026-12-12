package com.liquid.notch;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Every vibration of the island, in one place, behind one switch (Settings › Haptics; on by default, off = never).
 * Uses the vibrator itself (not the view's touch feedback), so it is felt even when the phone's own "touch vibration" is off
 * and from the island window, where view feedback often does nothing. Strength: light, medium or strong.
 */
final class Haptic {
    static final int TICK = 0, TAP = 1, LONG = 2, SWIPE = 3, ALERT = 4, OK = 5, NO = 6;
    private Haptic() { }

    static void buzz(Context c, int kind) {
        if (c == null || !P.b("haptic")) return;
        if (kind == ALERT && !P.b("hapticAlerts")) return;
        if ((kind == TICK || kind == TAP) && !P.b("hapticTaps")) return;
        try {
            Vibrator v = Build.VERSION.SDK_INT >= 31 ? ((android.os.VibratorManager) c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)).getDefaultVibrator() : (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            int s = P.i("hapticStrength");   // 0 light, 1 medium, 2 strong
            float k = s == 0 ? 0.45f : s == 2 ? 1f : 0.7f;
            VibrationEffect e;
            if (Build.VERSION.SDK_INT >= 29 && s < 2 && (kind == TICK || kind == TAP || kind == SWIPE)) e = VibrationEffect.createPredefined(kind == TICK || (kind == SWIPE && s == 0) ? VibrationEffect.EFFECT_TICK : VibrationEffect.EFFECT_CLICK);
            else switch (kind) {
                case LONG: e = VibrationEffect.createOneShot(28, amp(v, k)); break;
                case ALERT: e = VibrationEffect.createWaveform(new long[]{0, 18, 70, 26}, new int[]{0, amp(v, k * 0.8f), 0, amp(v, k)}, -1); break;
                case OK: e = VibrationEffect.createWaveform(new long[]{0, 14, 60, 22}, new int[]{0, amp(v, k * 0.7f), 0, amp(v, k)}, -1); break;
                case NO: e = VibrationEffect.createWaveform(new long[]{0, 30, 50, 30}, new int[]{0, amp(v, k), 0, amp(v, k)}, -1); break;
                case SWIPE: e = VibrationEffect.createOneShot(10, amp(v, k * 0.8f)); break;
                default: e = VibrationEffect.createOneShot(kind == TICK ? 8 : 14, amp(v, k));
            }
            v.vibrate(e);
        } catch (Throwable ignored) { }
    }
    private static int amp(Vibrator v, float k) { return Build.VERSION.SDK_INT >= 26 && v.hasAmplitudeControl() ? Math.max(1, Math.min(255, (int) (255 * k))) : VibrationEffect.DEFAULT_AMPLITUDE; }
}
