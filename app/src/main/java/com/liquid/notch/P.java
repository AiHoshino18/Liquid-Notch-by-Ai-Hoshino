package com.liquid.notch;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** All settings, with their defaults in ONE table (the settings pages and the island read the same values). Everything is free. */
final class P {
    private P() {}
    static SharedPreferences sp;
    private static final Map<String, Object> DEF = new HashMap<>();
    private static void d(Object... kv) { for (int i = 0; i < kv.length; i += 2) DEF.put((String) kv[i], kv[i + 1]); }
    static {
        // island
        d("enabled", true, "style", 0, "w", 112, "h", 32, "x", 0, "y", 0, "radius", 100, "bigRadius", 34, "autoExpand", true, "expandAmt", 40,
          "dual", true, "bounce", true, "speed", 100, "haptic", true, "hapticStrength", 1, "hapticTaps", true, "hapticAlerts", true, "animSwap", "", "learned", "[]", "teachAnim", "", "teachUntil", 0L, "idleShow", true, "idleInfo", 0, "hideLock", false, "lockPrivacy", true,
          "autoHide", false, "autoHideSec", 10, "mini", false, "miniSize", 14, "keepNotif", false, "hideFg", false, "hideFull", false, "hideLand", false,
          "hideApps", "", "showLand", true, "aWidth", 120, "gDouble", 0, "ringMode", 0, "ringWidth", 3, "ringGap", 4, "ringColor", 0);
        // look
        d("font", 0, "textColor", 0xFFFFFFFF, "textSize", 100, "bg", 1, "bgAlpha", 100, "bgColor", 0xFF000000, "bgColor2", 0xFF1C1C2E, "accent", 0xFF0A84FF,
          "autoColor", true, "glassEdge", true, "accentYou", false, "plain", false);
        // notifications
        d("notif", true, "notifSec", 5, "animSec", 9, "notifExpand", false, "notifBlock", "", "notifOngoing", true, "notifSilent", true, "notifDedupe", true, "notifDnd", true);
        // music
        d("music", true, "musicVolPress", false, "musicArtBg", true, "musicOnlyAudio", false, "musicBlock", "", "wave", 0, "waveColor", 0, "musicWave", true, "musicSkip10", true, "musicPausedMin", 5);
        // calls
        d("call", true, "callAfter", true, "callReminder", true, "callBlock", "", "callBlockHidden", false, "smsReplies",
          "Can't talk now. I'll call you back soon.\nI'm on my way.\nPlease text me.\nIn a meeting, call you later.");
        // charging & battery
        d("charge", true, "chargeStyle", 0, "chargeFull", false, "chargeSec", 4, "chargeStay", true, "chargeColor", 0xFF30D158, "lowBattery", true, "lowLevel", 15, "fullAlert", true);
        // bluetooth
        d("bt", true, "btSec", 5, "btLook", 0, "btBig", true, "btRing", true);
        d("demoX", 0, "demoY", 0, "demoSb", true);   // the preview island in the app: moved by you, and the clock / battery fade under a wide one
        // weather
        d("weather", false, "weatherSrc", 0, "clock24", 0, "islCx", 500, "igCatch", true, "swipeBlank", true, "weatherPop", true, "weatherAppPkg", "", "weatherCity", "", "weatherLat", "", "weatherLon", "", "weatherPlace", "", "weatherF", false, "weatherTheme", true, "weatherIdle", true, "weatherGps", false, "rainAlert", true);
        // sports
        d("soccer", false, "cricket", false, "nba", false, "mlb", false, "nhl", false, "soccerLeagues", "eng.1,uefa.champions",
          "favTeams", "", "sportSmall", true, "sportRotate", 6);
        // border
        d("border", true, "borderWidth", 5, "borderSpeed", 60, "borderColors", 0, "borderSec", 3, "borderRadius", 40);
        // tracking
        d("track", true, "nav", true, "downloads", true);
        // live alerts
        d("alerts", true, "aRinger", true, "aHeadset", true, "aMic", true, "aCam", true, "aTorch", true, "aAirplane", true, "aDnd", true, "aRecord", true, "aNet", true, "aRotate", true, "aSec", 3);
        // unlock
        d("unlock", false, "unlockStyle", 0, "unlockColor", 0xFF30D158);
        // timers
        d("timers", true);
        // quick controls + gestures
        d("quick", true, "volPanel", false, "quickApps", "", "quickTiles", "torch,wifi,bt,dnd,ringer,timer,focus,rotate,shot,lock,search",
          "gTap", 1, "gLong", 3, "gSwipeDown", 2, "gSwipeSide", 1, "gSwipeUp", 1);
        // v2: our own island features (all free)
        d("fTransfer", true, "fSpeed", 1, "speedMin", 300, "fNet", true, "fBtState", true, "fLocation", true, "fSaver", true, "fDark", true, "fUsb", true,
          "fChargeSpeed", true, "fUnplug", true, "fHot", true, "hotTemp", 42, "fStorage", true, "hideAll", false, "liveAnims", true, "hidePkgs", "", "fOtp", true, "fOtpExpand", true, "fOtpAuto", false, "otpTapCopy", true, "otpSec", 60, "smartChips", true, "fPay", true, "fShot", true, "fApps", true,
          "fCalendar", false, "calLead", 15, "fGoal", true, "stepGoal", 0, "waterMin", 0, "fAlarmNote", true, "focusMin", 25, "breakMin", 5,
          "timerEnd", 0L, "timerLabel", "", "timerTotal", 0L);
        // app
        d("setupDone", false, "seenPopup", 0L, "seenSplash", 0L, "lastUpdateCheck", 0L);
        // the island's own notes to itself (what it already told you)
        d("notifiedUpdate", 0L, "islandPopup", 0L, "storageDay", "", "alarmSaid", "", "stepDay", "", "stepBase", 0, "goalDay", "", "rainSaid", "");
    }

    static void init(Context c) { if (sp == null) sp = c.getApplicationContext().getSharedPreferences("liquid_notch", Context.MODE_PRIVATE); }

    // Never crash on a setting saved with another type by an older version (that used to make the app close right after an update):
    // the stored value is converted, or the default is used.
    static boolean b(String k) { Object d = DEF.get(k), v = raw(k); return v instanceof Boolean ? (Boolean) v : v instanceof String ? "true".equals(v) : v instanceof Number ? ((Number) v).intValue() != 0 : d instanceof Boolean && (Boolean) d; }
    static int i(String k) { Object d = DEF.get(k), v = raw(k); if (v instanceof Number) return ((Number) v).intValue(); if (v instanceof String) try { return Integer.parseInt(((String) v).trim()); } catch (Exception ignored) { } return d instanceof Integer ? (Integer) d : d instanceof Long ? (int) (long) (Long) d : 0; }
    static long l(String k) { Object d = DEF.get(k), v = raw(k); if (v instanceof Number) return ((Number) v).longValue(); if (v instanceof String) try { return Long.parseLong(((String) v).trim()); } catch (Exception ignored) { } return d instanceof Long ? (Long) d : d instanceof Integer ? (Integer) d : 0L; }
    /** tests only: there are no saved settings off the phone, so set a default */
    static void testSet(String k, Object v) { DEF.put(k, v); }
    static String s(String k) { Object d = DEF.get(k), v = raw(k); return v instanceof String ? (String) v : v != null && !(v instanceof java.util.Set) ? String.valueOf(v) : d instanceof String ? (String) d : ""; }
    private static Object raw(String k) { try { return sp.getAll().get(k); } catch (Throwable e) { return null; } }
    static Object def(String k) { return DEF.get(k); }

    static void put(String k, Object v) {
        SharedPreferences.Editor e = sp.edit();
        if (v instanceof Boolean) e.putBoolean(k, (Boolean) v);
        else if (v instanceof Integer) e.putInt(k, (Integer) v);
        else if (v instanceof Long) e.putLong(k, (Long) v);
        else e.putString(k, v == null ? "" : String.valueOf(v));
        e.apply();
    }
    static void reset(String... keys) { SharedPreferences.Editor e = sp.edit(); for (String k : keys) e.remove(k); e.apply(); }

    // lists kept as comma (or new line) separated text
    static Set<String> set(String k) { Set<String> r = new LinkedHashSet<>(); for (String s : s(k).split(",")) if (!s.trim().isEmpty()) r.add(s.trim()); return r; }
    static boolean inSet(String k, String v) { return v != null && set(k).contains(v); }
    static void toggleSet(String k, String v, boolean on) { Set<String> r = set(k); if (on) r.add(v); else r.remove(v); put(k, join(r)); }
    static String join(Iterable<String> it) { StringBuilder b = new StringBuilder(); for (String s : it) { if (b.length() > 0) b.append(','); b.append(s); } return b.toString(); }

    // per-app island colours ("ac:<package>")
    static int appColor(String pkg) { Object v = raw("ac:" + pkg); return v instanceof Number ? ((Number) v).intValue() : 0; }

    /** Every setting (defaults included) for the settings page, as JSON */
    static String allJson() {
        StringBuilder b = new StringBuilder("{");
        for (Map.Entry<String, Object> e : DEF.entrySet()) {
            String k = e.getKey(); Object d = e.getValue(); if (b.length() > 1) b.append(',');
            b.append(Json.quote(k)).append(':');
            if (d instanceof Boolean) b.append(b(k)); else if (d instanceof Integer) b.append(i(k)); else if (d instanceof Long) b.append(l(k)); else b.append(Json.quote(s(k)));
        }
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) if (e.getKey().startsWith("ac:") && e.getValue() instanceof Integer) b.append(',').append(Json.quote(e.getKey())).append(':').append(e.getValue());
        return b.append('}').toString();
    }
    /** One value from the settings page (JSON text), saved with the setting's own type */
    static void putJson(String k, String json) {
        if (k == null || k.isEmpty()) return;
        Object v = Json.parse(json), d = DEF.get(k);
        if (k.startsWith("ac:")) { int c = v instanceof Double ? (int) (long) (double) (Double) v : 0; if (c == 0) reset(k); else put(k, c); return; }
        if (d == null) return;
        if (d instanceof Boolean && v instanceof Boolean) put(k, v);
        else if (d instanceof Integer && v instanceof Double) put(k, (int) (long) (double) (Double) v);
        else if (d instanceof Long && v instanceof Double) put(k, (long) (double) (Double) v);
        else if (d instanceof String && v instanceof String) put(k, v);
    }

    /** Settings backup: every key we know, as JSON text */
    static String export() {
        StringBuilder b = new StringBuilder("{");
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            Object v = e.getValue(); if (v instanceof Set || !(DEF.containsKey(e.getKey()) || e.getKey().startsWith("ac:"))) continue;
            if (b.length() > 1) b.append(',');
            b.append(Json.quote(e.getKey())).append(':');
            if (v instanceof String) b.append(Json.quote((String) v)); else if (v instanceof Long) b.append('"').append("L").append(v).append('"'); else b.append(v);
        }
        return b.append('}').toString();
    }
    /** @return number of values restored */
    static int restore(String json) {
        Object o = Json.parse(json); if (!(o instanceof Map)) return 0;
        int n = 0; SharedPreferences.Editor e = sp.edit();
        for (Map.Entry<?, ?> en : ((Map<?, ?>) o).entrySet()) {
            String k = String.valueOf(en.getKey()); Object v = en.getValue();
            if (k.equals("setupDone") || k.startsWith("seen") || k.startsWith("timer") || k.equals("lastUpdateCheck")) continue;
            Object d = DEF.get(k);
            // only known settings, and only with their own type: a wrong type would crash the app when it is read
            if (k.startsWith("ac:") && v instanceof Double) e.putInt(k, (int) (long) (double) (Double) v);
            else if (d instanceof Boolean && v instanceof Boolean) e.putBoolean(k, (Boolean) v);
            else if (d instanceof Integer && v instanceof Double) e.putInt(k, (int) (long) (double) (Double) v);
            else if (d instanceof Long && v instanceof String && ((String) v).startsWith("L")) { try { e.putLong(k, Long.parseLong(((String) v).substring(1))); } catch (Exception x) { continue; } }
            else if (d instanceof String && v instanceof String) e.putString(k, (String) v);
            else continue;
            n++;
        }
        e.apply(); return n;
    }
}
