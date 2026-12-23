package com.liquid.notch;

import android.Manifest;
import android.accessibilityservice.AccessibilityService;
import android.app.ActivityOptions;
import android.app.AlarmManager;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.location.Location;
import android.location.LocationManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioRecordingConfiguration;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.telecom.TelecomManager;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.File;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The island. An accessibility service draws it (it stays above apps and the status bar without the "draw over apps" permission),
 *  listens to the phone (calls, battery, Bluetooth, sound mode, camera and mic use) and runs the gestures. */
public class IslandService extends AccessibilityService implements IslandView.Host, Cards.Act {
    static IslandService I;
    static final Handler H = new Handler(Looper.getMainLooper());
    private final ExecutorService net = Executors.newSingleThreadExecutor();
    private final Engine engine = new Engine();

    private WindowManager wm; private IslandView island; private WindowManager.LayoutParams lp; private boolean shown;
    private View mini; private WindowManager.LayoutParams mlp; private boolean miniShown;
    private View probe;
    private boolean expanded, expPassing, focusable, forceRebuild, autoHidden, fullscreen, locked, screenOn = true, landscape;
    private String expKey = "", fgPkg = "", lastSig = "", lastBuzz = "", lastBumped = "";
    private int screenW, screenH; private float cutCx, cutCy = -1, cutW;
    private AudioManager am; private KeyguardManager km; private TelephonyManager tm; private CameraManager cm; private NotificationManager nm;

    @Override protected void onServiceConnected() {
        Feeds.log("accessibility service CONNECTED (taps can be noticed now)");
        I = this; P.init(this); Ui.density = getResources().getDisplayMetrics().density;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE); am = (AudioManager) getSystemService(AUDIO_SERVICE);
        km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE); nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        cm = (CameraManager) getSystemService(CAMERA_SERVICE);
        locked = km.isKeyguardLocked();
        wasNight = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES; nightKnown = true;
        if (Build.VERSION.SDK_INT >= 31) try { Ui.you = getColor(android.R.color.system_accent1_400); } catch (Throwable ignored) { }
        metrics();
        registerAll();
        listenCalls();
        startProbe();
        feedsIfChanged(); H.postDelayed(this::remoteRun, 2000);
        startExtras();
        MusicWatch.start(this);   // music right away, without waiting for Android to reconnect the notification listener
        render();
    }

    @Override public boolean onUnbind(Intent intent) { cleanup(); return super.onUnbind(intent); }
    @Override public void onDestroy() { cleanup(); super.onDestroy(); }
    private void cleanup() {
        if (I == this) I = null;
        H.removeCallbacksAndMessages(null);
        try { unregisterReceiver(rx); } catch (Throwable ignored) { }
        try { if (tm != null && Build.VERSION.SDK_INT >= 31 && tcb != null) tm.unregisterTelephonyCallback((TelephonyCallback) tcb); } catch (Throwable ignored) { }
        try { if (tm != null && psl != null) tm.listen(psl, PhoneStateListener.LISTEN_NONE); } catch (Throwable ignored) { }
        try { if (cm != null) { cm.unregisterTorchCallback(torchCb); cm.unregisterAvailabilityCallback(camCb); } } catch (Throwable ignored) { }
        try { if (am != null && recCb != null) am.unregisterAudioRecordingCallback(recCb); } catch (Throwable ignored) { }
        try { if (Build.VERSION.SDK_INT >= 35 && recCons != null) ((WindowManager) getSystemService(WINDOW_SERVICE)).removeScreenRecordingCallback(recCons); } catch (Throwable ignored) { }
        try { if (stepL != null) ((SensorManager) getSystemService(SENSOR_SERVICE)).unregisterListener(stepL); } catch (Throwable ignored) { }
        try { if (netCb != null) ((android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE)).unregisterNetworkCallback(netCb); } catch (Throwable ignored) { }
        for (View v : new View[]{island, mini, probe, ring}) try { if (v != null && v.isAttachedToWindow()) wm.removeView(v); } catch (Throwable ignored) { }
        cfGuardOff();
        island = null; mini = null; probe = null; shown = miniShown = false;
        stopExtras();
        net.shutdownNow();
    }

    @Override public void onInterrupt() { }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e == null || e.getPackageName() == null) return;
        String p = e.getPackageName().toString();
        if (p.equals("com.instagram.android")) try { igEvent(e); } catch (Throwable t) { Feeds.log("ig event FAILED: " + t); }
        if (Feeds.WATCH_TAPS.matcher(p).find() && (e.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)) { snapPkg = p; H.removeCallbacks(snapRun); H.postDelayed(snapRun, 400); }
        if (e.getEventType() == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) { try { a11yNotification(e, p); } catch (Throwable ignored) { } return; }
        if (e.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            if (Feeds.WATCH_TAPS.matcher(p).find()) Feeds.log("tap event from " + p + ": class=" + e.getClassName() + " text=" + e.getText() + " desc=" + e.getContentDescription() + " source=" + (e.getSource() != null));
            if (Feeds.WATCH_TAPS.matcher(p).find() || !p.equals(getPackageName()) && (!Feeds.teaching().isEmpty() || Feeds.tapRules(p))) try { tapped(e, p); } catch (Throwable t) { Feeds.log("tap FAILED: " + android.util.Log.getStackTraceString(t)); } return; }
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (p.equals(getPackageName()) || p.equals("com.android.systemui") || isKeyboard(p)) return;
        if (!p.equals(fgPkg)) { fgPkg = p; render(); }
        if (Feeds.WEATHER_APP.matcher(p).find() && P.b("weather") && P.i("weatherSrc") != 2) { H.removeCallbacks(readWeatherApp); H.postDelayed(readWeatherApp, 1200); H.postDelayed(readWeatherApp, 3000); }
        screenApps(p);
    }
    /** your weather app is open: its own screen says the weather (temperature, sky, today's high / low, the next hours). Only that app, only while it is open. */
    private final Runnable readWeatherApp = () -> {
        try {
            if (fgPkg == null || !Feeds.WEATHER_APP.matcher(fgPkg).find()) return;
            StringBuilder sb = new StringBuilder(); collectText(getRootInActiveWindow(), sb, new int[]{0});
            Feeds.Weather w = Feeds.weatherFromScreen(sb.toString()); if (w != null) phoneWeather(w, fgPkg);
        } catch (Throwable ignored) { }
    };
    /** the button you tapped (its words only) and, for a last "Share", the screen's headings: so your upload shows as what it is (close friends, story, reel) */
    /** Instagram does not say "clicked" for its Close Friends / Your story buttons: every other signal it sends about them (focus, selection, a change on the button) counts as the tap */
    private void igEvent(AccessibilityEvent e) {
        int ty = e.getEventType();
        if (ty == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || ty == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) { H.removeCallbacks(igComposer); H.postDelayed(igComposer, 150); }
        if (ty == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || ty == AccessibilityEvent.TYPE_VIEW_SCROLLED || ty == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            android.view.accessibility.AccessibilityNodeInfo s = e.getSource(); String id = s == null ? null : s.getViewIdResourceName();
            if (id == null || !id.matches("(?i).*(friend|story|share|post|upload).*")) return;   // the rest of the screen changing is noise
        }
        android.view.accessibility.AccessibilityNodeInfo s = e.getSource();
        String id = s == null || s.getViewIdResourceName() == null ? "" : s.getViewIdResourceName();
        String words = (e.getText() + " " + e.getContentDescription() + " " + (s == null ? "" : s.getText() + " " + s.getContentDescription()) + " " + id).toLowerCase(java.util.Locale.US);
        Feeds.log("ig event " + AccessibilityEvent.eventTypeToString(ty) + " class=" + e.getClassName() + " id=" + id + " words=" + words.replaceAll("\\s+", " ").trim());
        boolean pressLike = ty == AccessibilityEvent.TYPE_VIEW_CLICKED || ty == AccessibilityEvent.TYPE_VIEW_LONG_CLICKED || ty == AccessibilityEvent.TYPE_VIEW_FOCUSED || ty == AccessibilityEvent.TYPE_VIEW_SELECTED
            || ty == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED || ty == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && id.contains("shortcut_button");
        if (!pressLike) return;
        String h = words.contains("close_friends") || words.contains("close friends") ? "close friends" : words.contains("your_story") || words.contains("your story") ? "your story" : "";
        if (!h.isEmpty()) { String a = Feeds.clicked("com.instagram.android", h, ""); Feeds.log("ig " + h + " noticed from " + AccessibilityEvent.eventTypeToString(ty) + " -> " + a); H.post(() -> retroHint("com.instagram.android")); }
    }
    private void tapped(AccessibilityEvent e, String p) {
        StringBuilder lb = new StringBuilder(); for (CharSequence cs : e.getText()) if (cs != null) lb.append(cs).append(' ');
        if (e.getContentDescription() != null) lb.append(e.getContentDescription()).append(' ');
        android.view.accessibility.AccessibilityNodeInfo src = e.getSource();
        if (src != null) {
            if (src.getText() != null) lb.append(src.getText()).append(' '); if (src.getContentDescription() != null) lb.append(src.getContentDescription()).append(' ');
            collectText(src, lb, new int[]{360});   // the words inside the button (Instagram keeps them in a child view)
            collectIds(src, lb, new int[]{0});      // its view id ("…close_friends_button"): the same in every language
            if (Feeds.TAP_WORDS.matcher(lb).find() == false) {   // a button with no words of its own: the labels drawn inside its area on the screen
                android.graphics.Rect r = new android.graphics.Rect(); src.getBoundsInScreen(r);
                if (r.width() > 0 && r.height() > 0 && r.width() < 2000) textsInside(getRootInActiveWindow(), r, lb, new int[]{0});
            }
        }
        String label = lb.toString().trim(), screen = "";
        if (Feeds.needsScreen(p, label) || label.isEmpty()) { StringBuilder sb = new StringBuilder(); android.view.accessibility.AccessibilityNodeInfo root = getRootInActiveWindow(); collectText(root, sb, new int[]{0}); collectTicked(root, sb, new int[]{0}); screen = sb.toString(); }
        String hint = Feeds.clicked(p, label, screen);
        Feeds.log("tap in " + p + " label=\"" + label + "\" -> " + (hint.isEmpty() ? "(no meaning)" : hint));
        if (!hint.isEmpty()) H.post(() -> retroHint(p));
    }
    /** view ids of a button and what is in it ("com.instagram.android:id/close_friends_button" → "id close friends button") */
    private static void collectIds(android.view.accessibility.AccessibilityNodeInfo n, StringBuilder sb, int[] count) {
        if (n == null || count[0]++ > 30) return;
        String id = n.getViewIdResourceName(); if (id != null) { int k = id.indexOf(":id/"); sb.append(" id ").append((k >= 0 ? id.substring(k + 4) : id).replace('_', ' ')).append(' '); }
        for (int i = 0; i < n.getChildCount(); i++) collectIds(n.getChild(i), sb, count);
    }
    /** words drawn inside an area of the screen (a tapped picture-button whose label sits on top of it) */
    private static void textsInside(android.view.accessibility.AccessibilityNodeInfo n, android.graphics.Rect area, StringBuilder sb, int[] count) {
        if (n == null || count[0]++ > 500) return;
        CharSequence t = n.getText() != null ? n.getText() : n.getContentDescription();
        if (t != null && t.length() < 60) { android.graphics.Rect b = new android.graphics.Rect(); n.getBoundsInScreen(b); if (area.contains(b.centerX(), b.centerY())) sb.append(t).append(' '); }
        for (int i = 0; i < n.getChildCount(); i++) textsInside(n.getChild(i), area, sb, count);
    }
    /** the tap was noticed a moment after its animation already showed: the upload / "shared" pop-up on the island now gets the right one (the green ring…) */
    // ---------- Instagram's Close Friends button sends no tap signal at all (seen on a real phone), so Liquid Notch catches that tap itself ----------
    // While the share screen is showing, an invisible catcher sits exactly over the Close Friends button (nothing else). Tapping it notes
    // "Close Friends", takes the catcher away and taps Instagram's own button at the same spot, so sharing works exactly as before.
    // Both share buttons get a catcher (Your story sends no signal either), so the island always knows which one you chose.
    private static final String CF_ID = "com.instagram.android:id/close_friends_story_share_shortcut_button", YS_ID = "com.instagram.android:id/your_story_share_shortcut_button";
    private static final String[][] IG_BUTTONS = {{CF_ID, "close friends", "Close Friends"}, {YS_ID, "your story", "Your story"}};
    private final java.util.Map<String, View> igGuards = new java.util.HashMap<>(); private final java.util.Map<String, android.graphics.Rect> igRects = new java.util.HashMap<>();
    private long igPauseUntil; private boolean igShareScreen;
    private final Runnable igComposer = () -> {
        try {
            if (!P.b("igCatch") || System.currentTimeMillis() < igPauseUntil) { if (!P.b("igCatch")) cfGuardOff(); return; }
            android.view.accessibility.AccessibilityNodeInfo root = getRootInActiveWindow();
            boolean ig = root != null && "com.instagram.android".contentEquals(root.getPackageName() == null ? "" : root.getPackageName());
            boolean any = false;
            for (String[] b : IG_BUTTONS) {
                android.graphics.Rect r = null;
                if (ig) {
                    java.util.List<android.view.accessibility.AccessibilityNodeInfo> l = root.findAccessibilityNodeInfosByViewId(b[0]);
                    if (l != null) for (android.view.accessibility.AccessibilityNodeInfo n : l) if (n.isVisibleToUser()) { r = new android.graphics.Rect(); n.getBoundsInScreen(r); if (r.width() < 40 || r.height() < 40 || r.width() > 900) r = null; else break; }
                }
                if (r == null) { guardOff(b[0]); continue; }
                any = true;
                if (igGuards.containsKey(b[0]) && r.equals(igRects.get(b[0]))) continue;
                guardOff(b[0]); placeGuard(b, r);
            }
            if (any && !igShareScreen) { Feeds.hintUsed("com.instagram.android"); Feeds.log("ig share screen opened: a new share, the last choice is forgotten"); }   // a new share starts: nothing left over from the last one
            igShareScreen = any;
        } catch (Throwable t) { Feeds.log("ig catcher FAILED: " + t); cfGuardOff(); }
    };
    private void placeGuard(final String[] b, android.graphics.Rect r) {
        View g = new View(this);
        g.setOnTouchListener((v, ev) -> {
            if (ev.getActionMasked() != android.view.MotionEvent.ACTION_UP) return true;
            final float x = ev.getRawX(), y = ev.getRawY();
            String a = Feeds.clicked("com.instagram.android", b[1], ""); Feeds.log("ig " + b[2] + " tap CAUGHT at " + (int) x + "," + (int) y + " -> " + a);
            igPauseUntil = System.currentTimeMillis() + 2500; cfGuardOff();   // out of the way while the tap goes on to Instagram (and not caught a second time)
            H.postDelayed(() -> tapAt(x, y, b[0]), 120); H.post(() -> retroHint("com.instagram.android"));
            return true;
        });
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(r.width(), r.height(), WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT; p.x = r.left; p.y = r.top;
        if (Build.VERSION.SDK_INT >= 28) p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        try { wm.addView(g, p); igGuards.put(b[0], g); igRects.put(b[0], r); Feeds.log("ig " + b[2] + " catcher placed at " + r.toShortString()); } catch (Throwable t) { Feeds.log("ig catcher not placed: " + t); }
        H.removeCallbacks(this.cfGuardTimeout); H.postDelayed(this.cfGuardTimeout, 120000);
    }
    private final Runnable cfGuardTimeout = this::cfGuardOff;
    private void guardOff(String id) { View g = igGuards.remove(id); igRects.remove(id); if (g != null) try { wm.removeView(g); } catch (Throwable ignored) { } }
    private void cfGuardOff() { for (String[] b : IG_BUTTONS) guardOff(b[0]); }
    /** a real tap at a spot on the screen (Instagram's own button gets it, as if the catcher was never there) */
    private void tapAt(float x, float y, final String id) {
        try {
            android.graphics.Path path = new android.graphics.Path(); path.moveTo(x, y);
            android.accessibilityservice.GestureDescription g = new android.accessibilityservice.GestureDescription.Builder().addStroke(new android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 50)).build();
            boolean ok = dispatchGesture(g, new GestureResultCallback() {
                @Override public void onCancelled(android.accessibilityservice.GestureDescription d) { Feeds.log("ig tap pass-on cancelled: clicking the button instead"); clickButton(id); }
            }, null);
            if (!ok) clickButton(id);
        } catch (Throwable t) { clickButton(id); }
    }
    private void clickButton(String id) {
        try { android.view.accessibility.AccessibilityNodeInfo root = getRootInActiveWindow(); if (root == null) return;
            for (android.view.accessibility.AccessibilityNodeInfo n : root.findAccessibilityNodeInfosByViewId(id)) { n.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK); Feeds.log("ig button clicked for you: " + id); return; }
        } catch (Throwable ignored) { }
    }
    private final Runnable blankAgain = () -> { forceRebuild = true; render(); };
    /** the last screen of an app that shares / uploads (what is ticked, its title), kept 90 s: when the app says nothing about your tap, this does */
    private String snapPkg = "";
    private final Runnable snapRun = () -> {
        try {
            android.view.accessibility.AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null || root.getPackageName() == null || !snapPkg.contentEquals(root.getPackageName())) return;
            StringBuilder sb = new StringBuilder(); collectText(root, sb, new int[]{0}); collectTicked(root, sb, new int[]{0});
            Feeds.snapshot(snapPkg, sb.toString());
        } catch (Throwable ignored) { }
    };
    private void retroHint(String p) {
        long now = System.currentTimeMillis(); boolean ch = false;
        for (Live o : new ArrayList<>(engine.ordered())) {
            if (!p.equals(o.pkg) || now - o.posted > 120000L || o.anim.isEmpty()) continue;
            String a = o.type == Live.PROGRESS ? Feeds.progressAnim(p, o.chan, o.title, o.text) : o.type == Live.NOTIF ? Feeds.ownShare(p, o.title, o.text, o.anim) : o.anim;
            if (!a.equals(o.anim)) { Live c = o.copy(); c.anim = a; put(c, false); ch = true; }
        }
        if (ch) { forceRebuild = true; render(); }
    }
    private static void collectText(android.view.accessibility.AccessibilityNodeInfo n, StringBuilder sb, int[] count) {
        if (n == null || count[0]++ > 400 || sb.length() > 4000) return;
        if (n.getText() != null) sb.append(n.getText()).append(' '); else if (n.getContentDescription() != null) sb.append(n.getContentDescription()).append(' ');
        for (int i = 0; i < n.getChildCount(); i++) collectText(n.getChild(i), sb, count);
    }
    /** rows that are ticked / selected on the screen ("✓ Close Friends"): which audience a Share goes to */
    private static void collectTicked(android.view.accessibility.AccessibilityNodeInfo n, StringBuilder sb, int[] count) {
        if (n == null || count[0]++ > 400 || sb.length() > 6000) return;
        if (n.isCheckable() && n.isChecked() || n.isSelected()) {
            StringBuilder row = new StringBuilder(); android.view.accessibility.AccessibilityNodeInfo par = n.getParent();
            collectText(n, row, new int[]{350});
            if (par != null) for (int i = 0; i < par.getChildCount() && i < 8; i++) { android.view.accessibility.AccessibilityNodeInfo ch = par.getChild(i); if (ch != null && ch.getText() != null) row.append(ch.getText()).append(' '); else if (ch != null && ch.getContentDescription() != null) row.append(ch.getContentDescription()).append(' '); }
            sb.append(" ✓").append(row);
        }
        for (int i = 0; i < n.getChildCount(); i++) collectTicked(n.getChild(i), sb, count);
    }
    private boolean isKeyboard(String p) { String ime = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD); return ime != null && ime.startsWith(p + "/"); }

    @Override public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c); metrics(); forceRebuild = true;
        boolean night = (c.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (nightKnown && night != wasNight && P.b("fDark")) alert("dark", night ? "Dark mode on" : "Light mode on", night ? "lv:dark_mode" : "lv:light_mode", night ? Ui.INDIGO : Ui.YELLOW);
        wasNight = night; nightKnown = true; render();
    }
    private boolean wasNight, nightKnown;

    // ======================= static entry points (any thread) =======================
    static void postLive(final Live l) { H.post(() -> { if (I != null) I.put(l, false); }); }
    static void notify(final Live l) { H.post(() -> { if (I != null) I.put(l, true); }); }
    static void removeKey(final String k) { H.post(() -> { if (I != null && I.engine.remove(k)) I.render(); }); }
    /** settings changed: redraw now; weather / scores are fetched again only when their own settings changed */
    static void refresh() { H.removeCallbacks(REFRESH); H.postDelayed(REFRESH, 60); }   // sliders send many changes: redraw once they pause
    private static final Runnable REFRESH = () -> { if (I != null) { I.metrics(); I.forceRebuild = true; I.autoHidden = false; I.render(); I.feedsIfChanged(); I.settingsChanged(); } };
    /** features that start or stop by a setting take effect right away (not only after reopening the app) */
    private String featSig = "";
    private static String featSignature() { return P.b("fCalendar") + "|" + P.i("calLead") + "|" + P.i("waterMin") + "|" + P.i("fSpeed") + "|" + P.i("idleInfo"); }
    private void settingsChanged() {
        startSteps(); startShotWatch(); MusicWatch.refresh();
        String f = featSignature(); if (f.equals(featSig)) return; featSig = f;
        calendarRun.run(); H.removeCallbacks(waterRun); if (P.i("waterMin") > 0) H.postDelayed(waterRun, 60000L * P.i("waterMin")); speedTick.run();
    }
    /** "Refresh now" buttons */
    static void refetch() { H.post(() -> { if (I != null) { I.weatherRun(); I.sportsRun(); } }); }
    private String wSig = "", sSig = "";
    private void feedsIfChanged() {
        String w = P.b("weather") + P.s("weatherLat") + P.s("weatherLon") + P.b("weatherGps") + P.b("weatherF") + P.b("weatherIdle");
        String sp = "" + P.b("soccer") + P.b("cricket") + P.b("nba") + P.b("mlb") + P.b("nhl") + P.s("soccerLeagues") + P.s("favTeams") + P.b("sportSmall");
        if (!w.equals(wSig)) { wSig = w; H.removeCallbacks(weatherTask); H.postDelayed(weatherTask, 800); }
        if (!sp.equals(sSig)) { sSig = sp; H.removeCallbacks(sportsTask); H.postDelayed(sportsTask, 1500); }
    }
    static boolean running() { return I != null; }
    /** setup help: while you are in Android's Settings, the island shows what to tap ("Switch on Allow notification access"); null takes it away */
    static void guide(final String text) {
        H.post(() -> {
            if (I == null) return;
            if (text == null) { if (I.engine.remove("al:guide")) I.render(); return; }
            Live a = new Live("al:guide", Live.ALERT); a.title = text; a.glyph = "lv:bell_badge"; a.color = Ui.CYAN; a.posted = System.currentTimeMillis(); a.until = a.posted + 45000;
            I.engine.remove("al:guide"); I.put(a, false);
        });
    }
    /** from the call screening service: the caller's number (Android 10+ does not give it to other apps) */
    static void incoming(final String num) { H.post(() -> { if (I != null && num != null && !num.isEmpty()) { I.callNum = num; if (I.engine.get("call") != null) I.showCall(I.callState == TelephonyManager.CALL_STATE_RINGING); } }); }
    /** navigation: you reached the place (a pin drops with a ripple) */
    private long arrivedAt;
    static void arrived(final String title) { H.post(() -> { if (I != null && System.currentTimeMillis() - I.arrivedAt > 60000) { I.arrivedAt = System.currentTimeMillis(); I.alert("arrived", title, "lv:pin", Ui.GREEN); } }); }
    static void blocked(final String who) { H.post(() -> { if (I != null) { I.alert("blocked", "Blocked call from " + who, "lv:security", Ui.RED); if (I.island != null) I.H_shake(); } }); }
    private void H_shake() { H.postDelayed(() -> { if (island != null) island.shake(); }, 260); }

    /** Opens what a notification points to (allowed from the background for an accessibility service) */
    /** @return false when the app's link is dead (the app replaced or cancelled it): then the caller opens the app another way */
    static boolean sendPI(PendingIntent pi, Intent fill) {
        Context c = I != null ? I : NotifService.I; if (pi == null || c == null) return false;
        try {
            Bundle o = null;
            if (Build.VERSION.SDK_INT >= 34) o = ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED).toBundle();
            pi.send(c, 0, fill, null, null, null, o);
            return true;
        } catch (Throwable e) { android.util.Log.w("LiquidNotch", "link failed: " + e); return false; }
    }
    /** The notification as it is NOW. Apps replace a notification's links every time they update it (an Instagram story uploading,
     *  a download, a chat): the link the island got first can be dead, so a tap did nothing or opened only the app's start page.
     *  Every tap, button and reply uses the newest one, which goes to the exact place (the story, the chat, the order …). */
    static StatusBarNotification fresh(StatusBarNotification s) {
        if (s == null || NotifService.I == null) return s;
        try { StatusBarNotification[] a = NotifService.I.getActiveNotifications(new String[]{s.getKey()}); if (a != null && a.length > 0 && a[0] != null) return a[0]; } catch (Throwable ignored) { }
        return s;
    }
    /** the same button in the newest notification (found by its label: apps can reorder buttons when they update) */
    private static Notification.Action sameAction(Notification fresh, Notification old, int i) {
        Notification.Action[] fa = fresh == null ? null : fresh.actions, oa = old == null ? null : old.actions;
        String want = oa != null && i >= 0 && i < oa.length && oa[i].title != null ? oa[i].title.toString() : null;
        if (fa != null && want != null) for (Notification.Action a : fa) if (a.title != null && want.contentEquals(a.title)) return a;
        if (fa != null && i >= 0 && i < fa.length) return fa[i];
        return oa != null && i >= 0 && i < oa.length ? oa[i] : null;
    }
    static void launch(String pkg) {
        Context c = I != null ? I : NotifService.I; if (c == null || pkg == null) return;
        Intent i = c.getPackageManager().getLaunchIntentForPackage(pkg); if (i == null) return;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); try { c.startActivity(i); } catch (Throwable ignored) { }
    }
    private boolean startAct(Intent i) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); try { startActivity(i); return true; } catch (Throwable e) { return false; } }
    /** Where a tap on something the island made itself goes (it has no app or link of its own): the setting or app it is about. */
    private Intent target(Live l) {
        String k = l.key.startsWith("al:") ? l.key.substring(3) : l.key;
        switch (k) {
            case "air": return new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS);
            case "alarm": case "timerdone": return new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS);
            case "btoff": case "btstate": return new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
            case "cam": case "mic": return new Intent(Settings.ACTION_PRIVACY_SETTINGS);
            case "cool": case "hot": case "crit": case "low": case "full": case "unplug": case "charge": case "usb": return new Intent(Intent.ACTION_POWER_USAGE_SUMMARY);
            case "saver": return new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS);
            case "dark": case "rotate": return new Intent(Settings.ACTION_DISPLAY_SETTINGS);
            case "dnd": return new Intent("android.settings.ZEN_MODE_SETTINGS");
            case "headset": case "ringer": return new Intent(Settings.ACTION_SOUND_SETTINGS);
            case "hotspot": return new Intent(Settings.ACTION_WIRELESS_SETTINGS);
            case "loc": return new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            case "net": return new Intent(Build.VERSION.SDK_INT >= 29 ? Settings.Panel.ACTION_INTERNET_CONNECTIVITY : Settings.ACTION_WIFI_SETTINGS);
            case "nfc": return new Intent(Settings.ACTION_NFC_SETTINGS);
            case "storage": return new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
            case "time": case "tz": return new Intent(Settings.ACTION_DATE_SETTINGS);
            case "vpn": return new Intent(Settings.ACTION_VPN_SETTINGS);
            case "torch": return null;   // a tap just closes it
            case "weather": case "rain": return new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=weather"));
            case "blocked": case "remind": case "guide": return new Intent(this, MainActivity.class);
            default: return null;
        }
    }

    /** settings preview: a sample of each kind */
    static void demo(final String what) {
        H.post(() -> {
            if (I == null) return; long now = System.currentTimeMillis(); Live l;
            if (what.startsWith("chg:")) {   // Playground: a charging style, on the charging island
                String[] p = what.substring(4).split("\\|", 2); l = I.chargeLive().copy("demo"); try { l.style = Integer.parseInt(p[0]); } catch (Throwable e) { l.style = 0; } l.playing = true;
                l.posted = now; l.until = now + 1000L * Math.max(8, P.i("animSec")); I.engine.remove("demo"); I.put(l, true); return;
            }
            if (what.startsWith("anim:")) {   // Playground: the animation you tapped, in the island
                String[] p = what.substring(5).split("\\|", 2); String a = p[0], name = p.length > 1 ? p[1] : a;
                if (a.startsWith("lv:")) { l = new Live("demo", Live.ALERT); l.glyph = a; l.title = name; }
                else { l = new Live("demo", Live.NOTIF); l.anim = a; l.title = name; l.text = "Playground"; l.sub = "Liquid Notch"; l.pkg = I.getPackageName(); l.color = Ui.accent(); }
                l.posted = now; l.until = now + 1000L * Math.max(8, P.i("animSec")); I.engine.remove("demo"); I.put(l, true); return;
            }
            switch (what) {
                case "notif": l = new Live("demo", Live.NOTIF); l.title = "Liquid Notch"; l.text = "This is how your notifications look. Tap to open, swipe to dismiss."; l.sub = "Liquid Notch"; l.icon = I.getApplicationInfo().loadIcon(I.getPackageManager()); l.color = Ui.PURPLE; break;
                case "music": l = new Live("demo", Live.MUSIC); l.title = "Music Title"; l.text = "Artist"; l.playing = true; l.max = 200000; l.progress = 60000; l.chronoBase = SystemClock.elapsedRealtime(); l.color = Ui.CYAN; l.icon = I.getApplicationInfo().loadIcon(I.getPackageManager()); break;
                case "charge": l = I.chargeLive(); l.playing = true; break;
                case "call": l = new Live("demo", Live.CALL); l.title = "Ai Hoshino"; l.text = "Incoming call"; l.ringing = true; break;
                case "unlock": l = new Live("demo", Live.UNLOCK); break;
                case "border": I.border(Ui.accent()); return;
                case "fullcharge": I.fullCharge(); return;
                case "focus": I.startTimer(P.i("focusMin"), "Focus"); return;
                case "timer1": I.startTimer(1, "Timer"); return;
                case "download": case "upload": l = new Live("demo", Live.PROGRESS); l.title = what.equals("upload") ? "Uploading 3 files" : "photo-backup.zip"; l.extra = what.equals("upload") ? "up" : "down"; l.max = 100; l.progress = 62; l.sub = "1 min left"; l.pkg = I.getPackageName(); break;
                case "otp": { l = new Live("demo", Live.NOTIF); l.title = "Bank"; l.text = "482913 is your OTP for login. Do not share it."; l.extra = "482913"; l.glyph = "otp"; l.sub = "Messages"; l.color = Ui.BLUE; l.posted = now;
                    I.codesShown.remove("482913"); I.code(l); return; }
                case "speed": l = new Live("demo", Live.NET); l.title = "8.4 MB/s"; l.text = "320 KB/s"; l.sub = "Wi-Fi"; break;
                default: l = new Live("demo", Live.ALERT); l.title = "Silent mode"; l.glyph = "lv:silent";
            }
            l.posted = now; l.until = now + 5000; I.engine.remove("demo"); I.put(l, true);
        });
    }

    /** torrents move on by themselves (their notification does not): every 2 s their % and time left are worked out again */
    private static final Runnable torrentRun = new Runnable() { public void run() {
        if (I == null) return; boolean any = false;
        for (Live o : new ArrayList<>(I.engine.ordered())) if (o.torrent && o.type == Live.PROGRESS) { Live c = o.copy(); Feeds.torrentFill(c, o.title); I.put(c, false); any = true; }
        if (any) H.postDelayed(this, 2000);
    } };
    static void torrentTick() { H.removeCallbacks(torrentRun); H.postDelayed(torrentRun, 2000); }
    /** a torrent app is open: read its % and time left from the screen, every 3 s while it stays open */
    private String screenPkg = "";
    private final Runnable readScreenApp = new Runnable() { public void run() {
        try {
            if (fgPkg == null || !fgPkg.equals(screenPkg)) return;
            StringBuilder sb = new StringBuilder(); collectText(getRootInActiveWindow(), sb, new int[]{0});
            Feeds.Torrent t = Feeds.torrentFromScreen(sb.toString()); if (t != null) { Feeds.torrentSeen(fgPkg, t); torrentRun.run(); }
            H.postDelayed(this, 3000);
        } catch (Throwable ignored) { }
    } };
    private void screenApps(String p) {
        if (p.equals(screenPkg)) return;
        screenPkg = Feeds.TORRENT.matcher(p).find() && P.b("downloads") ? p : ""; H.removeCallbacks(readScreenApp);
        if (!screenPkg.isEmpty()) H.postDelayed(readScreenApp, 1200);
    }
    /** a pop-up that shows a moving animation (a notification's, an alert's, an upload's): it gets the full animSec */
    static boolean animated(Live l) {
        if (!P.b("liveAnims")) return false;
        if (l.type == Live.ALERT) return true;
        if (l.type != Live.NOTIF && l.type != Live.PROGRESS) return false;
        String a = !l.anim.isEmpty() ? l.anim : l.glyph;
        return a != null && !a.isEmpty() && !"off".equals(a) && (a.startsWith("lv:") || a.startsWith("wx:") || Lively.id(a) >= 0);
    }

    // ======================= the island =======================
    private void put(Live l, boolean alert) {
        if (l.type == Live.NOTIF && P.b("hideFg") && l.pkg.equals(fgPkg)) return;
        if (l.type == Live.NOTIF && locked && P.b("lockPrivacy")) {
            Live real = l.copy(); l = l.copy(); l.full = real;
            l.title = l.sub.isEmpty() ? "New notification" : l.sub; l.text = l.isCode() ? "Code received · unlock to see" : "Unlock to see"; l.art = null; l.extra = "";
        }
        if (expanded && l.key.equals(expKey) && l.until > 0) { l.until = 0; expPassing = true; }   // you are reading / replying: an update does not close it
        if (l.until > 0 && animated(l)) {   // every animation plays out: at least animSec (8–10 s by default) from when it popped up
            Live old = engine.get(l.key); long want = alert || old == null || old.until <= 0 ? System.currentTimeMillis() + 1000L * Math.max(8, P.i("animSec")) : old.until;
            l.until = Math.max(l.until, want);
        }
        boolean changed = engine.put(l);
        if (engine.blank() && engine.justNew(l)) H.postDelayed(blankAgain, 1000L * Math.max(8, P.i("animSec")) + 700);   // shown on the blank page for its time, then blank again
        if (!changed) return;
        if (l.until > 0 || l.type == Live.CALL || l.type == Live.ALARM || (l.type == Live.MUSIC && l.playing) || l.type == Live.TIMER || l.type == Live.PROGRESS) { autoHidden = false; }
        if (alert) {
            if (P.b("border") && (l.type == Live.NOTIF)) border(l.color != 0 ? l.color : Ui.accent());
            if (l.isCode()) {
                if (P.b("fOtpAuto")) { copy(l.extra, true); }
                if (P.b("fOtpExpand") && !expanded) { expand(l.key); return; }
            }
            if (P.b("notifExpand") && l.type == Live.NOTIF && !expanded) { expand(l.key); return; }
            if (l.type == Live.BT && P.b("btBig") && !expanded && !locked) { expand(l.key); return; }   // like Apple: earbuds connect, the island opens wide for a moment
        }
        if ((l.type == Live.CALL && l.ringing) || (l.type == Live.ALARM && l.ringing)) { expand(l.key); return; }
        render(); sweepLater();
        Live now = current();
        if (island != null && shown && !expanded && now == l && l.until > 0 && l.type != Live.VOLUME && l.type != Live.NET && !(l.key + l.posted).equals(lastBumped)) { lastBumped = l.key + l.posted; island.bump(); }
    }

    private final Runnable sweep = () -> { if (engine.sweep(System.currentTimeMillis())) render(); sweepLater(); };
    private void sweepLater() { H.removeCallbacks(sweep); long t = engine.nextExpiry(); if (t > 0) H.postDelayed(sweep, Math.max(50, t - System.currentTimeMillis() + 30)); }

    private List<Live> visible() {
        List<Live> out = new ArrayList<>();
        boolean fgHide = P.b("hideFg");
        boolean blank = engine.blank();
        for (Live l : engine.ordered()) {
            if (blank && l.type > Live.QUICK && !Engine.popup(l) && !engine.justNew(l)) continue;   // the blank page: calls, open panels, pop-ups and anything that just arrived (a new notification always shows)
            if (fgHide && (l.type == Live.NOTIF || l.type == Live.MUSIC) && l.pkg.equals(fgPkg)) continue;
            out.add(l);
        }
        return out;
    }

    private Live idleLive() {
        if (!P.b("idleShow")) return null;
        Live l = new Live("idle", Live.IDLE);
        int info = P.i("idleInfo");
        if (info == 1) { l.title = DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date()); l.text = battLevel + "%"; }
        else if (info == 3) { l.title = "↓ " + Feeds.speed(rxRate); l.text = "↑ " + Feeds.speed(txRate); }
        else if (info == 4) { long t = nextAlarm(); if (t > 0) { l.title = "⏰ " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(t)); l.text = inText(t - System.currentTimeMillis()); } }
        else if (info == 5) { l.title = "Unread"; l.text = String.valueOf(unread); }
        else if (info == 2 && steps >= 0) { l.title = "Steps"; l.text = String.valueOf(steps); }
        return l;
    }

    private boolean hiddenNow(Live top) {
        if (!screenOn) return true;
        boolean urgent = top != null && (top.type == Live.CALL || top.type == Live.ALARM);
        if (urgent) return false;
        if (P.b("hideLock") && locked) return true;
        if (P.b("hideLand") && landscape) return true;
        if (P.b("hideFull") && fullscreen) return true;
        if (P.inSet("hideApps", fgPkg)) return true;
        return false;
    }

    void render() {
        if (wm == null) return;
        renderIsland();
        updateRing();
    }
    private void renderIsland() {
        if (!P.b("enabled")) { hideIsland(); hideBubble(); hideMini(); return; }
        List<Live> list = visible();
        Live top = list.isEmpty() ? null : list.get(0);
        if (expanded) {
            Live e = engine.get(expKey);
            if (e == null) { expanded = false; expPassing = false; setFocus(false); }
            else if (top != null && top.type <= Live.ALARM && !top.key.equals(e.key) && top.type < e.type) { expKey = top.key; }
            else top = e;
        }
        boolean idle = inactive(top);   // nothing happening: idle, weather, or music on pause
        if (idle && autoHidden) { hideIsland(); hideBubble(); if (P.b("mini")) showMini(); else hideMini(); return; }
        hideMini();
        if (top == null) top = engine.blank() ? new Live("idle", Live.IDLE) : idleLive();
        if (top == null || hiddenNow(top)) { hideIsland(); hideBubble(); return; }
        ensureIsland();

        boolean ex = expanded && top.key.equals(expKey);
        String sig = top.type + "|" + top.key + "|" + ex + "|" + top.title + "|" + top.text + "|" + top.sub + "|" + top.glyph + "|" + top.extra + "|" + top.album + "|" + top.color + "|" + top.ringing + "|" + top.chronoBase + "|" + (top.payload == null ? 0 : System.identityHashCode(top.payload)) + "|" + (top.icon != null) + "|" + System.identityHashCode(top.art);
        Cards.Card c = island.card;
        boolean same = c != null && c.key.equals(top.key) && c.type == top.type && c.expanded == ex;
        if (!same && c != null && island.touching()) { waitTouch = true; return; }   // a finger is on the island: swap the card when it lifts (a press is never lost)
        if (same && !forceRebuild && (sig.equals(lastSig) || c.bind != null)) { if (c.bind != null) c.bind.bind(top); }
        else { c = ex ? Cards.expanded(this, top, this, screenW, screenH) : Cards.compact(this, top, this, screenW); island.setCard(c); }
        forceRebuild = false; lastSig = sig;

        int H0 = Ui.dp(P.i("h"));
        c.measure(View.MeasureSpec.makeMeasureSpec(c.prefW, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        float w = c.prefW, h = ex ? Math.max(H0, Math.min(c.getMeasuredHeight(), (int) (screenH * 0.8f))) : H0;
        float r = ex ? Ui.dp(P.i("bigRadius")) : H0 / 2f * P.i("radius") / 100f;
        colors(top, ex);
        island.pill.notch = P.i("style") == 1;
        position(H0);
        if (!shown) { showIsland(); island.snap(Math.min(w, Ui.dp(P.i("w"))), H0, H0 / 2f); }
        island.morph(w, h, r);
        String buzz = top.key + "@" + top.posted;
        if (top.until > 0 && top.posted > System.currentTimeMillis() - 400 && !buzz.equals(lastBuzz)) { lastBuzz = buzz; Haptic.buzz(this, Haptic.ALERT); }

        // the second island (two things at once: music + a timer ...)
        Live second = null;
        if (P.b("dual") && !ex) for (Live x : list) if (x != top && x.type != top.type && x.type != Live.VOLUME) { second = x; break; }
        if (second != null) showBubble(second, w); else hideBubble();
        autoHideLater(top);
    }

    private void colors(Live l, boolean ex) {
        int bg = P.i("bg"), t, b, glow = 0; final boolean plain = P.b("plain");   // Plain island: no colours around or in it, only black (or clear)
        switch (bg) { case 4: t = b = 0; break; case 1: t = 0xFA1E1E26; b = 0xFA050507; break; case 2: t = b = P.i("bgColor"); break; case 3: t = P.i("bgColor"); b = P.i("bgColor2"); break; default: t = b = 0xFF000000; }
        android.graphics.Bitmap art = null;
        if (plain && bg != 4) t = b = 0xFF000000;
        if (!plain && l.type == Live.MUSIC && ex && P.b("musicArtBg") && bg != 4 && l.bg instanceof android.graphics.Bitmap) art = (android.graphics.Bitmap) l.bg;
        if (!plain && l.type == Live.WEATHER && P.b("weatherTheme") && l.payload instanceof Feeds.Weather) { Feeds.Weather w = (Feeds.Weather) l.payload; int[] sc = Feeds.skyColors(w.code, w.day); t = sc[0]; b = sc[1]; }
        if (!plain && l.color != 0 && (l.type == Live.NOTIF || l.type == Live.MUSIC || l.type == Live.PROGRESS)) { glow = l.color; if (P.appColor(l.pkg) != 0) { t = Ui.mix(0xFF000000, l.color, 0.85f); b = Ui.mix(0xFF000000, l.color, 0.55f); } else if (bg == 0 && ex) t = Ui.mix(0xFF000000, l.color, 0.22f); }
        if (!plain && l.type == Live.CHARGE) glow = l.color != 0 ? l.color : Ui.GREEN;
        if (!plain && l.type == Live.CALL) glow = Ui.GREEN;
        if (bg == 4) { t = b = 0; }   // Clear: no background at all, only the content (with a soft shadow) and the glass rim if it is on
        else { float k = P.i("bgAlpha") / 100f; t = Ui.fade(t, k); b = Ui.fade(b, k); }
        island.pill.glow = glow; island.pill.edge = !plain && P.b("glassEdge"); island.pill.artAlpha = bg == 4 ? 0 : P.i("bgAlpha"); island.pill.colors(t, b, art);
    }

    private void ensureIsland() {
        if (island != null) return;
        island = new IslandView(this, this);
        lp = overlay(Ui.dp(140), Ui.dp(60), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
    }
    private WindowManager.LayoutParams overlay(int w, int h, int extraFlags) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | extraFlags, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        if (Build.VERSION.SDK_INT >= 30) p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        else if (Build.VERSION.SDK_INT >= 28) p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        return p;
    }
    private void showIsland() { if (shown) return; try { wm.addView(island, lp); shown = true; } catch (Throwable e) { shown = false; } }
    private void hideIsland() { if (!shown || island == null) return; try { wm.removeView(island); } catch (Throwable ignored) { } shown = false; island.card = null; island.pill.removeAllViews(); lastSig = ""; if (expanded) endExpand(); }
    /** leave the big view without redrawing: a passing item gets its time back, panels close */
    private void endExpand() {
        Live l = engine.get(expKey);
        if ("quick".equals(expKey) || "callsms".equals(expKey) || "timerpick".equals(expKey)) engine.remove(expKey);
        else if (l != null && expPassing) l.until = System.currentTimeMillis() + 1500;
        expanded = false; expPassing = false; setFocus(false); sweepLater();
    }

    /** where the pill sits: on the camera hole (found by Android), moved by your Horizontal / Vertical settings */
    private void position(int H0) {
        boolean notch = P.i("style") == 1;
        int top = notch ? 0 : (cutCy > 0 ? Math.round(cutCy - H0 / 2f) : Ui.dp(8));
        int max = Math.max(0, (screenW - lp.width) / 2);
        lp.x = Math.max(-max, Math.min(max, Math.round(cutCx) + Ui.dp(P.i("x")))); lp.y = Math.max(-island.pad, top + Ui.dp(P.i("y")) - island.pad);
        if (screenW > 0) { int cx = Math.round(1000f * (0.5f + (Math.round(cutCx) + Ui.dp(P.i("x"))) / (float) screenW)); cx = Math.max(0, Math.min(1000, cx)); if (Math.abs(cx - P.i("islCx")) > 3) P.put("islCx", cx); }   // where the island really sits, for the app's preview
        if (shown) try { wm.updateViewLayout(island, lp); } catch (Throwable ignored) { }
    }
    @Override public void windowSize(int w, int h) {
        if (lp == null || (lp.width == w && lp.height == h)) return;
        lp.width = w; lp.height = h;
        int base = Math.round(cutCx) + Ui.dp(P.i("x")), max = Math.max(0, (screenW - w) / 2); lp.x = Math.max(-max, Math.min(max, base));   // a wide island stays on the screen
        if (shown) try { wm.updateViewLayout(island, lp); } catch (Throwable ignored) { }
    }

    private void metrics() {
        if (wm == null) return;
        landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        cutCx = 0; cutCy = -1; cutW = 0;
        try {
            DisplayCutout dc = null;
            if (Build.VERSION.SDK_INT >= 30) { Rect b = wm.getCurrentWindowMetrics().getBounds(); screenW = b.width(); screenH = b.height(); dc = wm.getCurrentWindowMetrics().getWindowInsets().getDisplayCutout(); }
            else { Point pt = new Point(); wm.getDefaultDisplay().getRealSize(pt); screenW = pt.x; screenH = pt.y; if (Build.VERSION.SDK_INT >= 29) dc = wm.getDefaultDisplay().getCutout(); }
            if (dc != null) for (Rect r : dc.getBoundingRects()) if (r.top <= 0 && r.width() < screenW * 0.6f) { cutCx = r.centerX() - screenW / 2f; cutCy = r.centerY(); cutW = Math.min(r.width(), r.height() * 1.4f); break; }
        } catch (Throwable ignored) { }
        if (screenW <= 0) { screenW = getResources().getDisplayMetrics().widthPixels; screenH = getResources().getDisplayMetrics().heightPixels; }
        if (landscape) { cutCx = 0; cutCy = -1; }
    }

    // ---------------- second island + mini notch ----------------
    private String bubbleKey, bubbleSig = "";
    /** the second island: a liquid drop that splits off the pill (drawn by the island view, same window) */
    private void showBubble(final Live l, float pillW) {
        if (island == null) return;
        String sig = l.key + "|" + l.type + "|" + l.glyph + "|" + (l.type == Live.CHARGE ? battLevel : 0) + "|" + System.identityHashCode(l.art) + "|" + (l.icon != null) + "|" + l.color;   // the cover itself, not only "has a cover": the next song's picture replaces the last one
        if (sig.equals(bubbleSig) && island.hasBubble()) return; bubbleSig = sig; bubbleKey = l.key;
        View content;
        if (l.type == Live.MUSIC && l.art != null) content = Cards.img(this, l.art, (int) (P.i("h") * 0.72f), true);
        else if (l.icon != null) content = Cards.img(this, l.icon, (int) (P.i("h") * 0.62f), true);
        else { TextView t = Ui.text(this, l.type == Live.CHARGE ? battLevel + "" : (l.glyph.isEmpty() ? "•" : l.glyph), 12, l.color != 0 ? l.color : 0xFFFFFFFF, true); t.setGravity(Gravity.CENTER); content = t; }
        int col = P.i("bg") == 4 ? 0 : (island.pill.top | 0xFF000000);
        island.setBubble(content, col);
    }
    private void hideBubble() { bubbleSig = ""; if (island != null && island.hasBubble()) island.setBubble(null, 0); }
    @Override public void bubbleTap() { if (bubbleKey != null) { engine.pin(bubbleKey); forceRebuild = true; Haptic.buzz(this, Haptic.TAP); render(); } }

    /** while the island moves the screen runs at its fastest refresh rate (90 / 120 Hz phones), then lets go to save battery */
    private float maxHz; private boolean fast;
    @Override public void fastFrames(boolean on) {
        if (lp == null || fast == on) return; fast = on;
        if (maxHz == 0) try { for (android.view.Display.Mode m : wm.getDefaultDisplay().getSupportedModes()) maxHz = Math.max(maxHz, m.getRefreshRate()); } catch (Throwable ignored) { maxHz = -1; }
        if (maxHz <= 60.5f) return;
        lp.preferredRefreshRate = on ? maxHz : 0;
        if (shown) try { wm.updateViewLayout(island, lp); } catch (Throwable ignored) { }
    }

    private void showMini() {
        if (miniShown) return;
        int s = Ui.dp(P.i("miniSize"));
        mini = new View(this); mini.setBackground(Ui.round(0xFF000000, P.i("miniSize") / 2f));
        mini.setOnClickListener(v -> { autoHidden = false; render(); });
        mlp = overlay(s, s, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        mlp.x = Math.round(cutCx) + Ui.dp(P.i("x")); mlp.y = (cutCy > 0 ? Math.round(cutCy - s / 2f) : Ui.dp(10)) + Ui.dp(P.i("y"));
        try { wm.addView(mini, mlp); miniShown = true; } catch (Throwable ignored) { }
    }
    private void hideMini() { if (miniShown) { try { wm.removeView(mini); } catch (Throwable ignored) { } miniShown = false; } }

    private final Runnable autoHideRun = () -> { autoHidden = true; render(); };
    /** "no action at all": the idle island, the weather, or music that is paused (auto hide hides these after your time; anything new brings the island back) */
    private static boolean inactive(Live l) { return l == null || l.type == Live.IDLE || l.type == Live.WEATHER || (l.type == Live.MUSIC && !l.playing); }
    private void autoHideLater(Live top) {
        H.removeCallbacks(autoHideRun);
        if (!P.b("autoHide") || expanded || !inactive(top)) return;
        if (P.b("keepNotif") && NotifService.I != null) { try { for (StatusBarNotification s : NotifService.I.getActiveNotifications()) if (s.isClearable() && !s.getPackageName().equals(getPackageName())) return; } catch (Throwable ignored) { } }
        H.postDelayed(autoHideRun, 1000L * Math.max(2, P.i("autoHideSec")));
    }

    // ---------------- expand / collapse / gestures ----------------
    private boolean expandable(Live l) { return l != null && l.type != Live.IDLE && l.type != Live.VOLUME && l.type != Live.UNLOCK; }
    void expand(String key) {
        Live l = engine.get(key); if (!expandable(l)) { render(); return; }
        if (l.until > 0) { expPassing = true; l.until = 0; } else expPassing = expPassing && key.equals(expKey);
        expanded = true; expKey = key; render();
    }
    void collapse() {
        if (!expanded) return;
        endExpand(); render();
    }
    private Live current() { if (expanded) return engine.get(expKey); List<Live> v = visible(); return v.isEmpty() ? null : v.get(0); }

    @Override public void tap() {
        Live l = current(); Haptic.buzz(this, Haptic.TAP);
        if (l == null) { if (P.b("quick")) openQuick(); return; }
        if (l.isCode() && !expanded && P.b("otpTapCopy")) { copyCode(l); return; }
        switch (P.i("gTap")) { case 1: if (expandable(l)) expand(l.key); else if (P.b("quick")) openQuick(); break; case 2: act(l, "open", null); break; default: }
    }
    @Override public void doubleTap() {
        Live l = current();
        switch (P.i("gDouble")) {
            case 1: if (l != null && expandable(l)) expand(l.key); break;
            case 2: if (P.b("quick")) openQuick(); break;
            case 3: if (l != null) act(l, "open", null); break;
            case 4: { Live m = engine.get("music"); if (m != null) act(m, m.playing ? "pause" : "play", null); else Media.control(this, null, "toggle", null); } break;
            default: tap();
        }
    }
    @Override public void longPress() {
        Live l = current(); if (P.i("gLong") != 0) Haptic.buzz(this, Haptic.LONG);   // felt the moment the long press counts
        switch (P.i("gLong")) { case 1: if (l != null) expand(l.key); break; case 2: if (P.b("quick")) openQuick(); break;
            case 3: if (hasApp(l)) act(l, "open", null); else if (P.b("quick")) openQuick(); break; default: }
    }
    @Override public void swipe(int dir) {
        Live l = current();
        if ((dir == IslandView.LEFT || dir == IslandView.RIGHT) && P.i("gSwipeSide") == 1) {   // left / right: the next live activity (it stays until you swipe again)
            boolean wasBlank = engine.blank();
            Live nx = engine.cycle(dir == IslandView.LEFT ? 1 : -1);
            if (nx == null || (l == null && !wasBlank) || (l != null && !wasBlank && nx.key.equals(l.key))) { if (island != null) island.shake(); Haptic.buzz(this, Haptic.NO); return; }
            Haptic.buzz(this, Haptic.SWIPE); if (island != null) island.slide = dir == IslandView.LEFT ? 1 : -1;
            if (expanded) { if (nx != Engine.BLANK_LIVE && expandable(nx)) { expKey = nx.key; expPassing = nx.until > 0; } else collapse(); }
            forceRebuild = true; render(); return;
        }
        if (dir == IslandView.UP && P.i("gSwipeUp") == 1) { if (expanded) collapse(); else if (l != null && l.until > 0) { engine.remove(l.key); render(); } return; }
        if (dir == IslandView.DOWN) { if (P.i("gSwipeDown") == 1 && l != null) expand(l.key); else if (P.i("gSwipeDown") == 2 && P.b("quick")) openQuick(); }
    }
    @Override public void outside() { collapse(); }
    private boolean waitTouch;
    @Override public void touchEnd() { if (waitTouch) { waitTouch = false; render(); } }
    @Override public boolean doubleTapOn() { return P.i("gDouble") != 0; }
    @Override public boolean volumeDragAllowed() { Live l = current(); return !expanded && l != null && l.type == Live.MUSIC && P.b("musicVolPress"); }
    @Override public void volumeDrag(int steps) {
        for (int i = 0; i < Math.abs(steps); i++) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, steps > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
        showVolume(AudioManager.STREAM_MUSIC);
    }
    /** something with an app behind it (a notification, music, a call, a download …) */
    private static boolean hasApp(Live l) { return l != null && (l.payload instanceof StatusBarNotification || l.payload instanceof Intent || l.type == Live.CALL || (!l.pkg.isEmpty() && l.type != Live.IDLE)); }
    private void openQuick() { Live q = new Live("quick", Live.QUICK); q.posted = System.currentTimeMillis(); engine.put(q); expand("quick"); }

    private void setFocus(boolean on) {
        if (lp == null || focusable == on) return; focusable = on;
        if (on) lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE; else lp.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        if (shown) try { wm.updateViewLayout(island, lp); } catch (Throwable ignored) { }
    }

    // ---------------- volume keys (optional: the island replaces the system volume panel) ----------------
    @Override protected boolean onKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        if ((k != KeyEvent.KEYCODE_VOLUME_UP && k != KeyEvent.KEYCODE_VOLUME_DOWN) || !P.b("volPanel") || !P.b("enabled") || inCall() || !screenOn) return false;
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            int stream = am.isMusicActive() ? AudioManager.STREAM_MUSIC : AudioManager.STREAM_RING;
            am.adjustStreamVolume(stream, k == KeyEvent.KEYCODE_VOLUME_UP ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
            showVolume(stream);
        }
        return true;
    }
    private void showVolume(int stream) {
        Live v = new Live("volume", Live.VOLUME); v.max = am.getStreamMaxVolume(stream); v.progress = am.getStreamVolume(stream);
        v.posted = System.currentTimeMillis(); v.until = v.posted + 1600; put(v, false);
    }

    // ======================= actions from the cards =======================
    @Override public void act(Live l, String what, Object arg) {
        if (l == null) return;
        StatusBarNotification sbn0 = l.payload instanceof StatusBarNotification ? (StatusBarNotification) l.payload : null;
        Notification n0 = sbn0 == null ? null : sbn0.getNotification();
        boolean usesLink = "open".equals(what) || "action".equals(what) || "reply".equals(what) || "dismiss".equals(what);
        StatusBarNotification sbn = usesLink ? fresh(sbn0) : sbn0;   // the notification as it is now (its links are alive)
        Notification n = sbn == null ? null : sbn.getNotification();
        switch (what) {
            case "changeAnim": {   // you tapped the animation on an open card: choose another one (everywhere, or only for this app and kind of notification)
                try {
                    org.json.JSONObject o = new org.json.JSONObject(); o.put("anim", l.anim).put("name", l.sub).put("pkg", l.pkg).put("chan", l.chan).put("title", l.title).put("text", l.text).put("tap", Feeds.lastTap(l.pkg));
                    Intent it = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("page", "anim").putExtra("anim", o.toString());
                    collapse(); startActivity(it);
                } catch (Throwable ignored) { }
                break; }
            case "open":
                if (l.type == Live.MUSIC) Media.open(this, l);
                else if (l.type == Live.CALL) { try { ((TelecomManager) getSystemService(TELECOM_SERVICE)).showInCallScreen(false); } catch (Throwable e) { if (n != null) sendPI(n.contentIntent, null); } }
                else if (l.payload instanceof Intent) startAct((Intent) l.payload);
                else if (l.payload instanceof PendingIntent) sendPI((PendingIntent) l.payload, null);
                else if (n != null) {
                    if (n.contentIntent == null || !sendPI(n.contentIntent, null)) { if (n0 == null || n0 == n || n0.contentIntent == null || !sendPI(n0.contentIntent, null)) launch(l.pkg); }
                    if ((n.flags & Notification.FLAG_AUTO_CANCEL) != 0 && NotifService.I != null) try { NotifService.I.cancelNotification(sbn.getKey()); } catch (Throwable ignored) { }
                } else if (!l.pkg.isEmpty()) launch(l.pkg);
                else { Intent t = target(l); if (t != null && !startAct(t)) startAct(new Intent(Settings.ACTION_SETTINGS)); }   // the island's own alerts open the setting they are about
                if (l.type == Live.NOTIF || l.type == Live.ALERT || l.type == Live.QUICK) engine.remove(l.key);   // music, calls, downloads, timers keep showing
                collapse(); render(); break;
            case "dismiss":
                if (sbn != null && NotifService.I != null) try { NotifService.I.cancelNotification(sbn.getKey()); } catch (Throwable ignored) { }
                engine.remove(l.key); collapse(); render(); break;
            case "action":
                { Notification.Action ac = sameAction(n, n0, (Integer) arg); boolean ok = ac != null && sendPI(ac.actionIntent, null);
                  if (!ok && n != null) { if (n.contentIntent == null || !sendPI(n.contentIntent, null)) launch(l.pkg); }   // the button was gone: open the place it belongs to instead
                  Haptic.buzz(this, ok ? Haptic.OK : Haptic.TAP); }
                engine.remove(l.key); collapse(); render(); break;
            case "replyOpen":
                setFocus(true);
                if (arg instanceof EditText) { final EditText et = (EditText) arg; et.requestFocus(); H.postDelayed(() -> ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(et, 0), 120); }
                H.post(this::render); break;
            case "reply":
                if (n != null && n.actions != null) for (Notification.Action a : n.actions) {
                    if (a.getRemoteInputs() == null || a.getRemoteInputs().length == 0) continue;
                    Intent fill = new Intent(); Bundle res = new Bundle();
                    for (android.app.RemoteInput ri : a.getRemoteInputs()) res.putCharSequence(ri.getResultKey(), (String) arg);
                    android.app.RemoteInput.addResultsToIntent(a.getRemoteInputs(), fill, res);
                    if (!sendPI(a.actionIntent, fill) && n0 != null && n0 != n && n0.actions != null) for (Notification.Action b : n0.actions) if (b.getRemoteInputs() != null && b.getRemoteInputs().length > 0) { Intent f2 = new Intent(); android.app.RemoteInput.addResultsToIntent(b.getRemoteInputs(), f2, res); sendPI(b.actionIntent, f2); break; }
                    break;
                }
                engine.remove(l.key); collapse(); alert("sent", "Reply sent", "done", Ui.GREEN); break;
            case "play": case "pause": case "next": case "prev": case "seek": case "rew": case "ffw": {
                // straight to the player this island shows; the card moves at once (the player confirms a moment later)
                long cur = Cards.musicPos(l), to = Media.control(this, l, what, arg);
                Haptic.buzz(this, Haptic.TICK);
                if (to >= 0) { l.progress = (int) to; l.chronoBase = SystemClock.elapsedRealtime(); }
                else if ("play".equals(what) || "pause".equals(what)) { l.progress = (int) cur; l.chronoBase = SystemClock.elapsedRealtime(); l.playing = "play".equals(what); if (l.playing && l.speed <= 0) l.speed = 1f; }
                if (island != null && island.card != null && island.card.bind != null && island.card.key.equals(l.key)) island.card.bind.bind(l);
                break; }
            case "answer": callAnswer(); break;
            case "decline": case "end": callEnd(); break;
            case "speaker": speaker(); forceRebuild = true; render(); break;
            case "mute": am.setMicrophoneMute(!am.isMicrophoneMute()); forceRebuild = true; render(); break;
            case "smsMenu": callEnd(); smsMenu(); break;
            case "choice": choice(l, (String) arg); break;
            case "copyCode": copyCode(l); break;
            case "copyText": copy(l.title.isEmpty() ? l.text : l.text.isEmpty() ? l.title : l.title + "\n" + l.text, false); engine.remove(l.key); collapse(); alert("copied", "Text copied", "done", Ui.GREEN); break;
            case "dial": engine.remove(l.key); collapse(); startAct(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + arg))); break;
            case "openUrl": engine.remove(l.key); collapse(); startAct(new Intent(Intent.ACTION_VIEW, Uri.parse((String) arg))); break;
            case "quick": quick((String) arg); break;
            case "brightness": brightness((Integer) arg); break;
            case "volume": am.setStreamVolume(AudioManager.STREAM_MUSIC, (Integer) arg, 0); break;
            case "app": launch((String) arg); collapse(); break;
            case "link": startAct(new Intent(Intent.ACTION_VIEW, Uri.parse((String) arg))); collapse(); break;
            case "refresh": if (l.type == Live.WEATHER) weatherRun(); else sportsRun(); break;
        }
    }

    @Override public boolean state(String k) {
        try {
            switch (k) {
                case "speaker": if (Build.VERSION.SDK_INT >= 31) { AudioDeviceInfo d = am.getCommunicationDevice(); return d != null && d.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER; } return am.isSpeakerphoneOn();
                case "mute": return am.isMicrophoneMute();
                case "torch": return torchOn;
                case "wifi": return ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).isWifiEnabled();
                case "bt": { BluetoothAdapter a = BluetoothAdapter.getDefaultAdapter(); return a != null && a.isEnabled(); }
                case "dnd": return nm.getCurrentInterruptionFilter() > NotificationManager.INTERRUPTION_FILTER_ALL;
                case "ringer": return am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL;
                case "rotate": return Settings.System.getInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0) == 1;
                case "location": return Build.VERSION.SDK_INT >= 28 && ((LocationManager) getSystemService(LOCATION_SERVICE)).isLocationEnabled();
            }
        } catch (Throwable ignored) { }
        return false;
    }
    @Override public int level(String k) {
        try {
            switch (k) {
                case "brightness": return Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128);
                case "volume": return am.getStreamVolume(AudioManager.STREAM_MUSIC);
                case "volumeMax": return am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            }
        } catch (Throwable ignored) { }
        return 0;
    }

    private void quick(String k) {
        boolean keepOpen = true;
        try {
            switch (k) {
                case "torch": if (torchId != null) cm.setTorchMode(torchId, !torchOn); break;
                case "wifi": keepOpen = false; startAct(new Intent(Build.VERSION.SDK_INT >= 29 ? Settings.Panel.ACTION_WIFI : Settings.ACTION_WIFI_SETTINGS)); break;
                case "data": keepOpen = false; startAct(new Intent(Build.VERSION.SDK_INT >= 29 ? Settings.Panel.ACTION_INTERNET_CONNECTIVITY : Settings.ACTION_WIRELESS_SETTINGS)); break;
                case "bt": keepOpen = false; startAct(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)); break;
                case "location": keepOpen = false; startAct(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)); break;
                case "dnd":
                    if (nm.isNotificationPolicyAccessGranted()) nm.setInterruptionFilter(state("dnd") ? NotificationManager.INTERRUPTION_FILTER_ALL : NotificationManager.INTERRUPTION_FILTER_PRIORITY);
                    else { keepOpen = false; startAct(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)); } break;
                case "ringer": {
                    int m = am.getRingerMode();
                    if (m == AudioManager.RINGER_MODE_NORMAL) am.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
                    else if (m == AudioManager.RINGER_MODE_VIBRATE && nm.isNotificationPolicyAccessGranted()) am.setRingerMode(AudioManager.RINGER_MODE_SILENT);
                    else am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                    break; }
                case "rotate":
                    if (Settings.System.canWrite(this)) Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, state("rotate") ? 0 : 1);
                    else { keepOpen = false; startAct(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName()))); } break;
                case "shot":
                    keepOpen = false; collapse(); hideIsland(); hideBubble();
                    H.postDelayed(() -> { if (Build.VERSION.SDK_INT >= 28) performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT); }, 450);
                    H.postDelayed(this::render, 1800); return;
                case "timer": { keepOpen = false; Live t = new Live("timerpick", Live.ALERT); t.title = "Start a timer"; t.glyph = "◴"; t.color = Ui.ORANGE; t.posted = System.currentTimeMillis();
                    t.until = t.posted + 20000; t.payload = new String[]{"1 min", "3 min", "5 min", "10 min", "15 min", "30 min", "60 min", "Focus " + P.i("focusMin") + " min"}; engine.remove("quick"); engine.put(t); expanded = false; expand("timerpick"); return; }
                case "focus": keepOpen = false; collapse(); startTimer(P.i("focusMin"), "Focus"); break;
                case "lock": keepOpen = false; collapse(); if (Build.VERSION.SDK_INT >= 28) performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN); break;
                case "power": keepOpen = false; collapse(); performGlobalAction(GLOBAL_ACTION_POWER_DIALOG); break;
                case "shade": keepOpen = false; collapse(); performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS); break;
                case "search": keepOpen = false; collapse(); try { startActivity(new Intent(Intent.ACTION_WEB_SEARCH).putExtra(android.app.SearchManager.QUERY, "").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable e) { startAct(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/"))); } break;
            }
        } catch (Throwable ignored) { }
        if (keepOpen) H.postDelayed(() -> { forceRebuild = true; render(); }, 150); else collapse();
    }
    private void brightness(int v) {
        if (!Settings.System.canWrite(this)) { startAct(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName()))); collapse(); return; }
        Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
        Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.max(1, Math.min(255, v)));
    }

    void alert(String key, String title, String glyph, int color) {
        if (!P.b("enabled")) return;
        Live a = new Live("al:" + key, Live.ALERT); a.title = title; a.glyph = glyph; a.color = color; a.posted = System.currentTimeMillis(); a.until = a.posted + 1000L * Math.max(1, P.i("aSec")); put(a, false);
    }

    // ======================= edge lighting + full-screen charging =======================
    void border(int color) {
        if (!screenOn) return;
        long until = SystemClock.uptimeMillis() + 1000L * Math.max(1, P.i("borderSec"));
        int[] cols = P.i("borderColors") == 0 ? Anim.RAINBOW : P.i("borderColors") == 1 ? new int[]{color, Ui.lighten(color, 0.5f), color, Ui.mix(color, 0xFF000000, 0.3f)} : new int[]{Ui.accent(), Ui.lighten(Ui.accent(), 0.5f), Ui.accent()};
        if (curBorder != null && curBorder.isAttachedToWindow()) { curBorder.renew(cols, until); final Anim.Border cb = curBorder; H.removeCallbacks(borderOff); borderOff = () -> { try { wm.removeView(cb); } catch (Throwable ignored) { } curBorder = null; }; H.postDelayed(borderOff, until - SystemClock.uptimeMillis() + 300); return; }
        final Anim.Border b = new Anim.Border(this, P.i("borderWidth"), P.i("borderSpeed"), P.i("borderRadius"), cols, until); curBorder = b;
        WindowManager.LayoutParams p = overlay(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        try { wm.addView(b, p); } catch (Throwable e) { return; }
        borderOff = () -> { try { wm.removeView(b); } catch (Throwable ignored) { } curBorder = null; };
        H.postDelayed(borderOff, until - SystemClock.uptimeMillis() + 300);
    }
    private Anim.Border curBorder; private Runnable borderOff;

    void fullCharge() {
        FrameLayout f = new FrameLayout(this); f.setBackgroundColor(0xCC000000);
        Anim.Charge ch = new Anim.Charge(this, P.i("chargeStyle"), battLevel, P.i("chargeColor")); ch.set(battLevel, true);
        f.addView(ch, new FrameLayout.LayoutParams(Ui.dp(200), Ui.dp(200), Gravity.CENTER));
        TextView t = Ui.text(this, battLevel + "%", 34, 0xFFFFFFFF, true); FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER); tp.topMargin = Ui.dp(150); f.addView(t, tp);
        WindowManager.LayoutParams p = overlay(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        try { wm.addView(f, p); } catch (Throwable e) { return; }
        f.setAlpha(0); f.animate().alpha(1).setDuration(250).start();
        H.postDelayed(() -> f.animate().alpha(0).setDuration(300).withEndAction(() -> { try { wm.removeView(f); } catch (Throwable ignored) { } }).start(), 3000);
    }

    // ======================= phone, battery, Bluetooth, sound and privacy =======================
    private int battLevel = 50, battPlug = 0; private boolean lowDone, fullDone;
    private boolean torchOn; private String torchId; private long camQuietUntil, torchQuietUntil;
    private AudioManager.AudioRecordingCallback recCb; private boolean micBusy; private java.util.function.Consumer<Integer> recCons;

    // ======================= screen recording: a red dot (with the time) that STAYS in the island while the screen is recorded, like the iPhone =======================
    // Two ways to know: Android 15+ tells us directly (the island is in the recording), and on every Android the screen recorder's own notification.
    private static boolean recByWindow, recByNote; private static long recSince;
    static void screenRec(final boolean byNote, final boolean on) {
        H.post(() -> {
            if (byNote) recByNote = on; else recByWindow = on;
            boolean any = recByWindow || recByNote;
            if (any && P.b("alerts") && P.b("aRecord")) {
                if (recSince == 0) recSince = SystemClock.elapsedRealtime();
                Live l = new Live("screenrec", Live.TIMER); l.title = "Screen recording"; l.text = ""; l.glyph = "lv:rec"; l.chrono = true; l.chronoBase = recSince;
                l.color = Ui.RED; l.ongoing = true; l.posted = System.currentTimeMillis();
                postLive(l);
            } else if (!any) { recSince = 0; removeKey("screenrec"); }
            else removeKey("screenrec");
        });
    }

    private final BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            String a = i.getAction(); if (a == null) return;
            try { onBroadcast(a, i, isInitialStickyBroadcast()); } catch (Throwable ignored) { }
        }
    };

    private void registerAll() {
        IntentFilter f = new IntentFilter();
        for (String a : new String[]{Intent.ACTION_BATTERY_CHANGED, Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED, Intent.ACTION_SCREEN_ON, Intent.ACTION_SCREEN_OFF,
                Intent.ACTION_USER_PRESENT, AudioManager.RINGER_MODE_CHANGED_ACTION, AudioManager.ACTION_HEADSET_PLUG, Intent.ACTION_AIRPLANE_MODE_CHANGED,
                NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED, BluetoothDevice.ACTION_ACL_CONNECTED, BluetoothDevice.ACTION_ACL_DISCONNECTED, BT_BATTERY,
                BluetoothAdapter.ACTION_STATE_CHANGED, LocationManager.MODE_CHANGED_ACTION, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_TIME_CHANGED, NFC_STATE, android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED, HOTSPOT, USB_STATE})
            f.addAction(a);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(rx, f, Context.RECEIVER_EXPORTED); else registerReceiver(rx, f);
        try {
            for (String id : cm.getCameraIdList()) { Boolean fl = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE); if (fl != null && fl) { torchId = id; break; } }
            torchQuietUntil = camQuietUntil = SystemClock.uptimeMillis() + 1500;
            cm.registerTorchCallback(torchCb, H); cm.registerAvailabilityCallback(camCb, H);
        } catch (Throwable ignored) { }
        try { micBusy = recording(am.getActiveRecordingConfigurations()); } catch (Throwable ignored) { }
        recCb = new AudioManager.AudioRecordingCallback() {
            @Override public void onRecordingConfigChanged(List<AudioRecordingConfiguration> configs) {
                boolean busy = recording(configs);
                if (busy && !micBusy && P.b("alerts") && P.b("aMic") && !inCall()) alert("mic", "Microphone in use", "lv:mic_on", Ui.ORANGE);
                micBusy = busy;
            }
        };
        try { am.registerAudioRecordingCallback(recCb, H); } catch (Throwable ignored) { }
        if (Build.VERSION.SDK_INT >= 35) try {   // Android 15+: Android itself says when the screen (with the island on it) is being recorded
            recCons = st -> screenRec(false, st == WindowManager.SCREEN_RECORDING_STATE_VISIBLE);
            int st0 = ((WindowManager) getSystemService(WINDOW_SERVICE)).addScreenRecordingCallback(getMainExecutor(), recCons);
            screenRec(false, st0 == WindowManager.SCREEN_RECORDING_STATE_VISIBLE);
        } catch (Throwable e) { android.util.Log.w("LiquidNotch", "screen recording callback: " + e); }
        startSteps();
        try {   // internet lost / back
            android.net.ConnectivityManager cmg = (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            netCb = new android.net.ConnectivityManager.NetworkCallback() {
                @Override public void onAvailable(android.net.Network n) { H.post(() -> { H.removeCallbacks(netLost); H.removeCallbacks(noInternet); if (netDown) { netDown = false; forceRebuild = true; backOnline(); } }); }
                @Override public void onLost(android.net.Network n) { H.post(() -> { H.removeCallbacks(netLost); H.removeCallbacks(noInternet); H.postDelayed(netLost, 4000); }); }
                @Override public void onCapabilitiesChanged(android.net.Network n, android.net.NetworkCapabilities nc) { H.post(() -> { netChanged(nc); if (nc != null && nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)) wifiSeen(n); }); }
            };
            cmg.registerDefaultNetworkCallback(netCb, H);
        } catch (Throwable ignored) { }
    }
    /** someone is really recording: Android silences apps that try from the background, and the "Hey Google" listener is not a recording */
    private static boolean recording(List<AudioRecordingConfiguration> cs) {
        if (cs == null) return false;
        for (AudioRecordingConfiguration c : cs) {
            try { if (Build.VERSION.SDK_INT >= 29 && c.isClientSilenced()) continue; if (c.getClientAudioSource() == 1999) continue; } catch (Throwable ignored) { }   // 1999 = MediaRecorder.AudioSource.HOTWORD
            return true;
        }
        return false;
    }
    /** no internet now: downloads and uploads show grey (not moving) */
    static boolean offline() { return I != null && I.netDown; }
    private android.net.ConnectivityManager.NetworkCallback netCb; private boolean netDown, netDownShown; private long airAt, backAt;
    private final Runnable netLost = () -> {
        try { android.net.ConnectivityManager cmg = (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE); if (cmg.getActiveNetwork() != null) return; } catch (Throwable ignored) { }
        netDown = true; forceRebuild = true; lostNow("No internet");
    };
    /** connected, but the network has had no working internet for 10 seconds (Android checks it) */
    private final Runnable noInternet = () -> { if (!netDown) { netDown = true; forceRebuild = true; lostNow(this.lastTransport.equals("wifi") ? "Wi-Fi has no internet" : "No internet"); } };
    private void lostNow(String what) {
        netDownShown = false;
        if (!screenOn || SystemClock.uptimeMillis() - airAt < 15000 || airplane()) return;   // nobody looking, or airplane mode already said it
        if (P.b("alerts") && P.b("aNet")) { netDownShown = true; alert("net", what, "lv:wifi0", Ui.RED); }
    }
    private void backOnline() {
        if (!netDownShown) return; netDownShown = false;   // "Back online" only after you were told it was gone
        if (P.b("alerts") && P.b("aNet")) { backAt = SystemClock.uptimeMillis(); String n = netName(); alert("net", n.isEmpty() ? "Back online" : "Back online · " + n, "lv:wifi1", Ui.GREEN); }
    }
    private boolean airplane() { try { return Settings.Global.getInt(getContentResolver(), Settings.Global.AIRPLANE_MODE_ON, 0) == 1; } catch (Throwable e) { return false; } }
    static final String NFC_STATE = "android.nfc.action.ADAPTER_STATE_CHANGED";
    static final String HOTSPOT = "android.net.wifi.WIFI_AP_STATE_CHANGED", USB_STATE = "android.hardware.usb.action.USB_STATE";
    static final String BT_BATTERY = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED", BT_LEVEL = "android.bluetooth.device.extra.BATTERY_LEVEL";

    private final CameraManager.TorchCallback torchCb = new CameraManager.TorchCallback() {
        @Override public void onTorchModeChanged(String id, boolean on) {
            if (!id.equals(torchId)) return; boolean was = torchOn; torchOn = on;
            if (SystemClock.uptimeMillis() > torchQuietUntil && was != on && P.b("alerts") && P.b("aTorch")) alert("torch", on ? "Torch on" : "Torch off", on ? "lv:torch_on" : "lv:torch_off", on ? Ui.YELLOW : Ui.GRAY);
        }
    };
    private final java.util.Set<String> camsBusy = new java.util.HashSet<>(); private long screenOnAt; private boolean camLocked;
    private final CameraManager.AvailabilityCallback camCb = new CameraManager.AvailabilityCallback() {
        @Override public void onCameraAvailable(String id) { camsBusy.remove(id); }
        @Override public void onCameraUnavailable(String id) {
            camsBusy.add(id); camLocked = km.isKeyguardLocked();
            long now = SystemClock.uptimeMillis(); if (now < camQuietUntil) return;
            H.removeCallbacks(camCheck); H.postDelayed(camCheck, 1200);   // still open a moment later, and not the torch or face unlock
        }
    };
    private final Runnable camCheck = () -> {
        long now = SystemClock.uptimeMillis();
        if (camsBusy.isEmpty() || torchOn || now < camQuietUntil) return;
        if ((camLocked || km.isKeyguardLocked()) && now - screenOnAt < 8000) return;   // face unlock looks at you right after the screen wakes
        camQuietUntil = now + 8000;
        if (P.b("alerts") && P.b("aCam")) alert("cam", "Camera in use", "lv:cam_on", Ui.GREEN);
    };

    private void onBroadcast(String a, Intent i, boolean sticky) {
        switch (a) {
            case Intent.ACTION_BATTERY_CHANGED: {
                int lv = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 50), sc = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                battLevel = sc > 0 ? lv * 100 / sc : lv; battPlug = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
                battTemp10 = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, battTemp10); battHealth = i.getIntExtra(BatteryManager.EXTRA_HEALTH, battHealth);   // before the charging card is made, so it never shows 0
                { int v = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0); if (v > 100000) v /= 1000; else if (v > 0 && v < 10) v *= 1000; if (v > 0) battVolt = v; }   // mV (some phones say µV or V)
                Live c = engine.get("charge"); if (c != null) { if (battPlug == 0) { if (!unplugPending) { unplugPending = true; H.postDelayed(unplugged, 1500); } } else { Live n2 = chargeLive(); n2.until = c.until; n2.posted = c.posted; put(n2, false); } }   // the level and speed keep updating while it charges
                else if (sticky && battPlug != 0 && P.b("charge") && P.b("chargeStay")) { Live n2 = chargeLive(); n2.posted = System.currentTimeMillis() - 60000; engine.put(n2); }   // already charging when Liquid Notch starts (after a restart): it is there at once, quietly
                boolean full = battPlug != 0 && (battLevel >= 100 || i.getIntExtra(BatteryManager.EXTRA_STATUS, 0) == BatteryManager.BATTERY_STATUS_FULL);
                int prev = lastLevel; lastLevel = battLevel;
                if (sticky || prev < 0) { fullDone = full; lowDone = battLevel <= P.i("lowLevel"); critDone = battLevel <= 5; }   // starting up: only changes from now on are news
                else {
                    if (full && !fullDone) { fullDone = true; if (P.b("fullAlert")) alert("full", "Fully charged", "lv:full_charge", Ui.GREEN); }
                    // low / critical: the moment it drops to the level while on battery (not when you unplug an already-low phone)
                    if (battPlug == 0 && battLevel <= 5 && prev > 5 && !critDone && P.b("lowBattery")) { critDone = true; lowDone = true; alert("crit", "Battery critical · " + battLevel + "%", "lv:critical_bat", Ui.RED); }
                    if (battPlug == 0 && battLevel <= P.i("lowLevel") && prev > P.i("lowLevel") && !lowDone) { lowDone = true; if (P.b("lowBattery")) alert("low", "Battery low · " + battLevel + "%", "lv:lowbat", Ui.RED); }
                }
                if (battLevel > 6) critDone = false; if (battLevel > P.i("lowLevel")) lowDone = false; if (!full && battLevel < 98) fullDone = false;

                int temp = battTemp10 / 10;
                boolean wasHot = hot; hot = temp >= P.i("hotTemp"); if (temp < P.i("hotTemp") - 2) hot = false; else if (wasHot) hot = true;
                if (P.b("fHot") && wasHot && !hot && hotTold && !sticky) { hotTold = false; alert("cool", "Phone cooled down · " + temp + "°C", "lv:cool", Ui.CYAN); }   // only after you were told it was hot
                if (P.b("fHot") && hot && !wasHot && System.currentTimeMillis() - hotSaid > 3600000L && !sticky) { hotTold = true; hotSaid = System.currentTimeMillis(); alert("hot", "Phone is hot · " + temp + "°C", "lv:hot", Ui.RED); }
                updateRing();
                break; }
            case Intent.ACTION_POWER_CONNECTED:
                if (unplugPending) { unplugPending = false; H.removeCallbacks(unplugged); break; }   // a loose cable blinked: still the same charge
                plugAt = System.currentTimeMillis(); plugLevel = battLevel;
                if (P.b("charge")) { Live c = chargeLive(); c.until = P.b("chargeStay") ? 0 : System.currentTimeMillis() + 1000L * Math.max(2, P.i("chargeSec")); put(c, false); H.postDelayed(this::render, 8300); if (P.b("chargeFull") && screenOn) fullCharge(); }   // stays until you unplug (swipe sideways to see other things)
                break;
            case Intent.ACTION_POWER_DISCONNECTED:
                H.removeCallbacks(unplugged); unplugPending = true; H.postDelayed(unplugged, 1500); break;
            case Intent.ACTION_SCREEN_ON: screenOn = true; screenOnAt = SystemClock.uptimeMillis(); locked = km.isKeyguardLocked(); render(); break;
            case Intent.ACTION_SCREEN_OFF: screenOn = false; locked = true; collapse(); render(); break;
            case Intent.ACTION_USER_PRESENT:
                locked = false;
                for (Live o : new ArrayList<>(engine.ordered())) if (o.full != null) { Live r = o.full; r.until = Math.max(r.until, System.currentTimeMillis() + 6000); engine.put(r); }
                if (P.b("unlock")) { Live u = new Live("unlock", Live.UNLOCK); u.posted = System.currentTimeMillis(); u.until = u.posted + 1300; put(u, false); } else render();
                alarmNote();
                break;
            case AudioManager.RINGER_MODE_CHANGED_ACTION: {
                int m = am.getRingerMode(), was = ringer; ringer = m;
                if (sticky || was < 0 || m == was || !P.b("alerts") || !P.b("aRinger")) break;
                H.removeCallbacks(ringerSay); H.postDelayed(ringerSay, 700); break; }   // a moment later: if Do Not Disturb switched the sound, its own alert says so
            case AudioManager.ACTION_HEADSET_PLUG: {
                int hs = i.getIntExtra("state", 0), was = headset; headset = hs;
                if (sticky || was < 0 || hs == was || !P.b("alerts") || !P.b("aHeadset")) break;
                alert("headset", hs == 1 ? "Headphones connected" : "Headphones removed", "lv:headset", Ui.TEAL); break; }
            case Intent.ACTION_AIRPLANE_MODE_CHANGED:
                { boolean on = i.getBooleanExtra("state", false); if (on == airOn) break; airOn = on; airAt = SystemClock.uptimeMillis(); }
                if (sticky || !P.b("alerts") || !P.b("aAirplane")) break;
                alert("air", i.getBooleanExtra("state", false) ? "Airplane mode on" : "Airplane mode off", i.getBooleanExtra("state", false) ? "lv:airplane_on" : "lv:airplane_off", Ui.ORANGE); break;
            case NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED:
                boolean dnd = nm.getCurrentInterruptionFilter() > NotificationManager.INTERRUPTION_FILTER_ALL;
                if (dnd == dndOn) break; dndOn = dnd; dndAt = SystemClock.uptimeMillis(); H.removeCallbacks(ringerSay);   // "priority only" → "alarms only" is still on
                if (sticky || !P.b("alerts") || !P.b("aDnd")) break;
                alert("dnd", dnd ? "Do not disturb on" : "Do not disturb off", dnd ? "lv:dnd_on" : "lv:dnd_off", Ui.INDIGO); break;
            case BluetoothDevice.ACTION_ACL_CONNECTED: case BT_BATTERY: case BluetoothDevice.ACTION_ACL_DISCONNECTED: bt(a, i); break;
            case Intent.ACTION_TIMEZONE_CHANGED: { String id = TimeZone.getDefault().getID(); if (id.equals(tzId)) break; tzId = id; clockOffset = System.currentTimeMillis() - SystemClock.elapsedRealtime(); }
                if (!sticky && P.b("alerts")) alert("tz", "Time zone · " + java.util.TimeZone.getDefault().getDisplayName(false, java.util.TimeZone.SHORT), "lv:timezone", Ui.BLUE); break;
            case Intent.ACTION_TIME_CHANGED: {   // the network nudges the clock by milliseconds all the time: only a real change (over a minute) is news
                long off = System.currentTimeMillis() - SystemClock.elapsedRealtime(), jump = Math.abs(off - clockOffset); clockOffset = off;
                if (jump < 60000) break; }
                if (!sticky && P.b("alerts")) alert("time", "Time changed · " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date()), "lv:time_changed", Ui.BLUE); break;
            case NFC_STATE: { int ns = i.getIntExtra("android.nfc.extra.ADAPTER_STATE", 0); if (ns != 3 && ns != 1 || ns == nfcState) break; nfcState = ns; if (!sticky && P.b("alerts")) alert("nfc", ns == 3 ? "NFC on" : "NFC off", "lv:nfc", ns == 3 ? Ui.BLUE : Ui.GRAY); break; }
            case BluetoothAdapter.ACTION_STATE_CHANGED: {
                int s = i.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1);
                if (s != BluetoothAdapter.STATE_ON && s != BluetoothAdapter.STATE_OFF || s == btState) break; btState = s;
                if (!sticky && P.b("fBtState")) alert("btstate", s == BluetoothAdapter.STATE_ON ? "Bluetooth on" : "Bluetooth off", s == BluetoothAdapter.STATE_ON ? "lv:bt_on" : "lv:bt_off", s == BluetoothAdapter.STATE_ON ? Ui.BLUE : Ui.GRAY);
                break; }
            case LocationManager.MODE_CHANGED_ACTION:
                if (!sticky && P.b("fLocation")) { boolean on = state("location"); if (on != locOn) { locOn = on; alert("loc", on ? "Location on" : "Location off", on ? "lv:location_on" : "lv:location_off", on ? Ui.CYAN : Ui.GRAY); } }
                break;
            case android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED:
                { boolean on = ((android.os.PowerManager) getSystemService(POWER_SERVICE)).isPowerSaveMode(); if (on == saverOn) break; saverOn = on; }
                if (!sticky && P.b("fSaver")) { boolean on = saverOn; alert("saver", on ? "Battery saver on" : "Battery saver off", "lv:saver", on ? Ui.YELLOW : Ui.GRAY); }
                break;
            case HOTSPOT: {
                int s = i.getIntExtra("wifi_state", 0);
                if (s != 13 && s != 11 || s == apState) break; apState = s;
                if (!sticky && P.b("fNet")) alert("hotspot", s == 13 ? "Hotspot on" : "Hotspot off", "lv:hotspot", s == 13 ? Ui.GREEN : Ui.GRAY);
                break; }
            case USB_STATE: {
                boolean on = i.getBooleanExtra("connected", false);
                if (!sticky && P.b("fUsb") && on != usbOn) alert("usb", on ? "USB connected" : "USB disconnected", "lv:usb", on ? Ui.TEAL : Ui.GRAY);
                usbOn = on; break; }
        }
    }

    private final Runnable ringerSay = () -> {
        if (SystemClock.uptimeMillis() - this.dndAt < 2500) return; int m = am.getRingerMode(); if (m != this.ringer) return;
        alert("ringer", m == AudioManager.RINGER_MODE_SILENT ? "Silent mode" : m == AudioManager.RINGER_MODE_VIBRATE ? "Vibrate mode" : "Sound on", m == AudioManager.RINGER_MODE_NORMAL ? "lv:ring" : m == AudioManager.RINGER_MODE_VIBRATE ? "lv:vibrate" : "lv:silent", m == AudioManager.RINGER_MODE_NORMAL ? Ui.BLUE : Ui.ORANGE);
    };
    private int battTemp10, battVolt, battHealth, lastLevel = -1; private boolean critDone, hot, hotTold;
    /** the cable is really out (it did not come back within a moment) */
    private boolean unplugPending;
    private final Runnable unplugged = () -> {
        unplugPending = false; engine.remove("charge");
        if (P.b("fUnplug")) { long min = this.plugAt > 0 ? (System.currentTimeMillis() - this.plugAt) / 60000 : 0; int gain = battLevel - this.plugLevel;
            alert("unplug", this.plugAt > 0 && min >= 1 && gain > 0 ? "Unplugged · +" + gain + "% in " + inText(min * 60000).replace("in ", "") : "Unplugged · " + battLevel + "%", "lv:unplug", Ui.GRAY); }
        plugAt = 0; render();
    };
    Live chargeLive() {
        Live c = new Live("charge", Live.CHARGE); c.progress = battLevel; c.playing = true; c.color = P.i("chargeColor"); c.posted = System.currentTimeMillis();
        try {   // battery info for the open charging card
            BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
            int ua = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW), ma = Math.abs(ua) > 20000 ? ua / 1000 : ua, cc = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
            c.payload = new int[]{battTemp10, battVolt, battHealth, Math.abs(ma) < 20000 ? ma : 0, cc > 0 ? cc / 1000 : 0};
        } catch (Throwable ignored) { c.payload = new int[]{battTemp10, battVolt, battHealth, 0, 0}; }
        if (battPlug == BatteryManager.BATTERY_PLUGGED_WIRELESS) c.anim = "wireless";
        c.title = battPlug == BatteryManager.BATTERY_PLUGGED_WIRELESS ? "Charging wirelessly" : battPlug == BatteryManager.BATTERY_PLUGGED_AC ? "Charging" : battPlug == BatteryManager.BATTERY_PLUGGED_USB ? "Charging (USB)" : "Charging";
        if (Build.VERSION.SDK_INT >= 28) { long ms = ((BatteryManager) getSystemService(BATTERY_SERVICE)).computeChargeTimeRemaining(); if (ms > 0) c.text = "Full in " + (ms / 3600000 > 0 ? (ms / 3600000) + " h " : "") + (ms / 60000 % 60) + " min"; }
        if (P.b("fChargeSpeed")) try {
            int ua = Math.abs(((BatteryManager) getSystemService(BATTERY_SERVICE)).getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)), ma = ua > 20000 ? ua / 1000 : ua;
            if (ma > 50 && ma < 20000) { if (ma >= 1500 && battPlug != BatteryManager.BATTERY_PLUGGED_WIRELESS) { c.title = "Fast charging"; c.anim = "fast_charge"; } c.text = ma + " mA" + (c.text.isEmpty() ? "" : " · " + c.text); }
        } catch (Throwable ignored) { }
        return c;
    }

    static final String[] BT_LOOKS = { "lv:bt_earbuds", "lv:bt_overear", "lv:bt_speaker", "lv:bt_car" };   // the four connect animations, in the order of the setting
    private final java.util.Set<String> btUp = new java.util.HashSet<>(); private final java.util.Map<String, Runnable> btGone = new java.util.HashMap<>();
    private void bt(String a, Intent i) {
        if (!P.b("bt")) return;
        BluetoothDevice d = Build.VERSION.SDK_INT >= 33 ? i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class) : i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
        if (d == null) return;
        String name = "Bluetooth device"; try { String nn = d.getName(); if (nn != null && !nn.isEmpty()) name = nn; } catch (SecurityException ignored) { }
        String key = "bt:" + d.getAddress(), addr = d.getAddress();
        try { if (d.getBondState() != BluetoothDevice.BOND_BONDED) return; } catch (Throwable ignored) { }   // a watch or tag checking in over Bluetooth LE for a second is not "connected"
        if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(a)) {
            btUp.remove(addr);
            final String nm2 = name; Runnable say = () -> { btGone.remove(addr); engine.remove(key); render(); alert("btoff", nm2 + " disconnected", "lv:bt_off", Ui.GRAY); };
            btGone.put(addr, say); H.postDelayed(say, 3000); return;   // it may come right back
        }
        if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(a)) {
            Runnable pending = btGone.remove(addr);
            if (pending != null) { H.removeCallbacks(pending); btUp.add(addr); return; }   // a drop-out of a second: nothing happened
            if (!btUp.add(addr) && engine.get(key) == null) return;   // already connected (some phones send it twice)
        }
        int level = i.getIntExtra(BT_LEVEL, -1);
        if (level < 0) try { Object r = BluetoothDevice.class.getMethod("getBatteryLevel").invoke(d); if (r instanceof Integer) level = (Integer) r; } catch (Throwable ignored) { }
        if (BT_BATTERY.equals(a) && engine.get(key) == null) return;   // battery news only while the device's island is showing
        Live l = new Live(key, Live.BT); l.title = name; l.text = level >= 0 ? "Connected · " + level + "% battery" : "Connected"; l.progress = level; l.posted = System.currentTimeMillis();
        l.glyph = "ᛒ"; int maj = 0, minor = 0;
        try { BluetoothClass bc = d.getBluetoothClass(); maj = bc == null ? 0 : bc.getMajorDeviceClass(); minor = bc == null ? 0 : bc.getDeviceClass();
            l.glyph = maj == BluetoothClass.Device.Major.AUDIO_VIDEO ? "♫" : maj == BluetoothClass.Device.Major.WEARABLE ? "◷" : maj == BluetoothClass.Device.Major.PHONE ? "☎" : maj == BluetoothClass.Device.Major.COMPUTER ? "⌨" : "ᛒ"; } catch (Throwable ignored) { }
        // Apple-style connect animation (Settings › Bluetooth Connection › Animation): 0 = pick by the device, 1-4 = always that one, 5 = the classic icon
        int look = P.i("btLook"); String lv = look >= 1 && look <= BT_LOOKS.length ? BT_LOOKS[look - 1] : look == 0 ? Feeds.btLook(name, maj, minor) : null;
        if (lv != null) l.glyph = lv.startsWith("lv:") ? lv : "lv:" + lv;
        File img = new File(getFilesDir(), "bt.png"); if (img.exists()) l.art = BitmapFactory.decodeFile(img.getPath());
        Live old = engine.get(key); l.until = old != null && old.until > 0 ? Math.max(old.until, l.posted + 2500) : l.posted + 1000L * Math.max(2, P.i("btSec"));
        boolean fresh = BluetoothDevice.ACTION_ACL_CONNECTED.equals(a);
        put(l, fresh);   // a new connection: opens the big card if you want it (Bluetooth › Open big when it connects); battery news only updates it
    }

    // ---------------- camera ring (battery / notification light around the camera hole) ----------------
    private Anim.CamRing ring; private WindowManager.LayoutParams rlp; private boolean ringShown; private int unread, lastNotifColor;
    static void unreadChanged(final int count, final int color) { H.post(() -> { if (I != null) { I.unread = count; if (color != 0) I.lastNotifColor = color; I.updateRing(); } }); }
    private void updateRing() {
        int mode = P.i("ringMode");
        boolean bat = mode == 1 || mode == 3, lt = (mode == 2 || mode == 3) && unread > 0;
        boolean want = P.b("enabled") && screenOn && !shown && (bat || lt) && !landscape;
        if (!want) { if (ringShown) { try { wm.removeView(ring); } catch (Throwable ignored) { } ringShown = false; } return; }
        float hole = cutW > 0 ? cutW : Ui.dp(28); int size = Math.round(hole + 2 * (Ui.dp(P.i("ringGap")) + Ui.dp(P.i("ringWidth")) * 2.2f) + Ui.dp(6));
        if (ring == null) ring = new Anim.CamRing(this);
        ring.hole = hole; ring.width = Ui.dp(P.i("ringWidth")); ring.gap = Ui.dp(P.i("ringGap")); ring.battery = bat; ring.notify = lt; ring.level = battLevel; ring.charging = battPlug != 0;
        ring.light = P.i("ringColor") != 0 ? P.i("ringColor") : lastNotifColor != 0 ? lastNotifColor : Ui.GREEN;
        if (rlp == null) rlp = overlay(size, size, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        rlp.width = rlp.height = size; rlp.x = Math.round(cutCx); rlp.y = Math.round((cutCy > 0 ? cutCy : Ui.dp(22)) - size / 2f);
        try { if (!ringShown) { wm.addView(ring, rlp); ringShown = true; } else wm.updateViewLayout(ring, rlp); } catch (Throwable e) { ringShown = false; }
        ring.invalidate();
    }

    // ======================= our own island features =======================
    private int ringer = -1, headset = -1, nfcState = -1, btState = -1, apState = -1; private boolean airOn, dndOn, saverOn; private long dndAt, clockOffset; private String tzId = "";
    private long plugAt, hotSaid, lastAppEvent; private int plugLevel, appBatch; private boolean locOn, usbOn;
    private double rxRate, txRate; private long lastRx = -1, lastTx = -1, lastNetT; private int busy;
    private BroadcastReceiver rxPkg; private android.database.ContentObserver shotObs; private final java.util.Map<String, Feeds.Match> lastScores = new java.util.HashMap<>();

    private void startExtras() {
        try { locOn = state("location"); } catch (Throwable ignored) { }
        try { ringer = am.getRingerMode(); } catch (Throwable ignored) { }
        try { airOn = airplane(); dndOn = state("dnd"); saverOn = ((android.os.PowerManager) getSystemService(POWER_SERVICE)).isPowerSaveMode(); } catch (Throwable ignored) { }
        try { BluetoothAdapter ba = BluetoothAdapter.getDefaultAdapter(); if (ba != null) btState = ba.getState(); } catch (Throwable ignored) { }
        tzId = TimeZone.getDefault().getID(); clockOffset = System.currentTimeMillis() - SystemClock.elapsedRealtime();
        rotOn = state("rotate");
        rotObs = new android.database.ContentObserver(H) { @Override public void onChange(boolean self) {
            boolean on = state("rotate"); if (on == rotOn) return; rotOn = on;   // the setting really changed
            if (P.b("alerts") && P.b("aRotate")) alert("rotate", on ? "Auto-rotate on" : "Auto-rotate off", "lv:rotation", on ? Ui.BLUE : Ui.GRAY); } };
        try { getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, rotObs); } catch (Throwable ignored) { }
        // apps installed / updated / removed
        rxPkg = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) { try { pkgEvent(i); } catch (Throwable ignored) { } } };
        IntentFilter pf = new IntentFilter(); pf.addAction(Intent.ACTION_PACKAGE_ADDED); pf.addAction(Intent.ACTION_PACKAGE_REPLACED); pf.addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED); pf.addDataScheme("package");
        try { if (Build.VERSION.SDK_INT >= 33) registerReceiver(rxPkg, pf, Context.RECEIVER_EXPORTED); else registerReceiver(rxPkg, pf); } catch (Throwable ignored) { }
        // screenshots (needs the photos permission)
        startShotWatch();
        H.post(listenerWatch);   // at once, then after 1 s, 3 s, 8 s, then every 30 s
        H.post(speedTick); H.postDelayed(storageCheck, 60000); H.postDelayed(calendarRun, 5000); H.postDelayed(waterRun, 60000L * Math.max(1, P.i("waterMin")));
        if (P.l("timerEnd") > System.currentTimeMillis()) showTimer();
        featSig = featSignature();
    }
    private boolean rotOn; private android.database.ContentObserver rotObs;
    /** notification reading must stay connected for notifications to show: if Android dropped it, ask it to connect again */
    private int listenerTries;
    private final Runnable listenerWatch = new Runnable() { public void run() {
        MusicWatch.start(IslandService.this);
        try {
            String on = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
            if (NotifService.I == null && on != null && on.contains(getPackageName()) && Build.VERSION.SDK_INT >= 24)
                android.service.notification.NotificationListenerService.requestRebind(new android.content.ComponentName(IslandService.this, NotifService.class));
        } catch (Throwable ignored) { }
        int t = listenerTries++; H.postDelayed(this, t == 0 ? 1000 : t == 1 ? 3000 : t == 2 ? 8000 : 30000);
    } };
    private void stopExtras() {
        try { if (rotObs != null) getContentResolver().unregisterContentObserver(rotObs); } catch (Throwable ignored) { }
        try { if (rxPkg != null) unregisterReceiver(rxPkg); } catch (Throwable ignored) { }
        try { if (shotObs != null) getContentResolver().unregisterContentObserver(shotObs); } catch (Throwable ignored) { }
    }

    /** "Instagram updated" with its icon */
    private void pkgEvent(Intent i) {
        if (!P.b("fApps") || i.getData() == null) return;
        String pkg = i.getData().getSchemeSpecificPart(), a = i.getAction(); if (pkg == null || pkg.equals(getPackageName())) return;
        boolean replacing = i.getBooleanExtra(Intent.EXTRA_REPLACING, false);
        if (Intent.ACTION_PACKAGE_ADDED.equals(a) && replacing) return;   // the REPLACED broadcast tells it
        if (!screenOn) return;   // night-time auto updates: nobody is looking
        Live l = new Live("app:" + pkg, Live.NOTIF); l.posted = System.currentTimeMillis(); l.until = l.posted + 3500;
        if (Intent.ACTION_PACKAGE_REPLACED.equals(a)) {
            if (l.posted - lastAppEvent < 10000) appBatch++; else appBatch = 1; lastAppEvent = l.posted;
            if (appBatch > 1) {
                for (Live o : new ArrayList<>(engine.ordered())) if (o.key.startsWith("app:")) engine.remove(o.key);
                l = new Live("app:batch", Live.NOTIF); l.posted = lastAppEvent; l.until = l.posted + 3500; l.title = appBatch + " apps updated"; l.glyph = "done"; l.color = Ui.GREEN;
                try { l.icon = getPackageManager().getApplicationIcon(pkg); l.text = "Latest: " + getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)); } catch (Throwable ignored) { }
                put(l, false); return;
            }
        }
        if (Intent.ACTION_PACKAGE_FULLY_REMOVED.equals(a)) { l.title = "App removed"; l.text = pkg; l.glyph = "lv:app_removed"; }
        else {
            try { android.content.pm.ApplicationInfo ai = getPackageManager().getApplicationInfo(pkg, 0); l.title = getPackageManager().getApplicationLabel(ai).toString(); l.icon = getPackageManager().getApplicationIcon(pkg); } catch (Throwable e) { l.title = pkg; }
            l.text = Intent.ACTION_PACKAGE_REPLACED.equals(a) ? "Updated" : "Installed"; l.pkg = pkg; l.anim = Intent.ACTION_PACKAGE_REPLACED.equals(a) ? "app_updated" : "app_installed";
            Intent open = getPackageManager().getLaunchIntentForPackage(pkg); if (open != null) l.payload = open;
        }
        put(l, false);
    }

    /** internet speed: shown while something downloads / uploads fast, or always in the idle island */
    private final Runnable speedTick = new Runnable() { public void run() {
        H.removeCallbacks(this);
        boolean want = screenOn && (P.i("fSpeed") == 1 || P.i("idleInfo") == 3);
        if (want) {
            long rx = android.net.TrafficStats.getTotalRxBytes(), tx = android.net.TrafficStats.getTotalTxBytes(), now = SystemClock.elapsedRealtime();
            if (lastRx >= 0 && rx >= lastRx && now > lastNetT) { double dt = (now - lastNetT) / 1000.0; rxRate = (rx - lastRx) / dt; txRate = Math.max(0, (tx - lastTx) / dt); }
            lastRx = rx; lastTx = tx; lastNetT = now;
            boolean fast = (rxRate + txRate) / 1024 >= Math.max(50, P.i("speedMin"));
            busy = fast ? busy + 1 : 0;
            if (P.i("fSpeed") == 1 && (busy >= 2 || engine.get("net") != null && fast)) {
                Live old = engine.get("net"); long nowMs = System.currentTimeMillis();
                Live l = new Live("net", Live.NET); l.title = Feeds.speed(rxRate); l.text = Feeds.speed(txRate); l.sub = old != null ? old.sub : netName(); l.posted = old != null ? old.posted : nowMs; l.until = nowMs + 3500; put(l, false);
            }
            if (P.i("idleInfo") == 3 && current() == null) render();
        } else { lastRx = -1; }
        H.postDelayed(this, want ? 1000 : 5000);
    } };
    private String netName() {
        try {
            android.net.ConnectivityManager cmg = (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            android.net.NetworkCapabilities nc = cmg.getNetworkCapabilities(cmg.getActiveNetwork()); if (nc == null) return "";
            if (nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)) { String n = wifiName(); return n.isEmpty() ? "Wi-Fi" : "Wi-Fi · " + n; }
            if (nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)) return "Mobile data";
        } catch (Throwable ignored) { }
        return "";
    }
    @SuppressWarnings("deprecation") private String wifiName() {
        if (!granted(Manifest.permission.ACCESS_COARSE_LOCATION) && !granted("android.permission.ACCESS_FINE_LOCATION")) return "";
        try { String s = ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).getConnectionInfo().getSSID(); if (s == null || s.contains("unknown")) return ""; return s.replace("\"", ""); } catch (Throwable e) { return ""; }
    }
    /** which Wi-Fi you are on: its name (when Android lets us see it) and its band. A different one = you switched (another network, or 2.4 ↔ 5 GHz). */
    private String wifiKey = "", wifiSaidKey = ""; private android.net.Network wifiNet;
    @SuppressWarnings("deprecation") private void wifiSeen(android.net.Network n) {
        String band = ""; try { int f = ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).getConnectionInfo().getFrequency(); band = f >= 5925 ? "6 GHz" : f >= 4900 ? "5 GHz" : f >= 2400 ? "2.4 GHz" : ""; } catch (Throwable ignored) { }
        String name = wifiName(), key = (name.isEmpty() ? "net" + (n == null ? "" : n.toString()) : name) + "|" + band;
        boolean other = wifiNet != null && n != null && !n.equals(wifiNet); wifiNet = n;
        if (key.equals(wifiKey) && !other) return;
        String before = wifiKey; wifiKey = key;
        if (before.isEmpty() || !"wifi".equals(saidTransport)) { wifiSaidKey = key; return; }   // the first Wi-Fi, or coming from mobile data: "Now on Wi-Fi" says it
        H.removeCallbacks(wifiSwitched); H.postDelayed(wifiSwitched, 2500);   // let it settle (a roam between two access points of one network can flap)
    }
    private final Runnable wifiSwitched = () -> {
        if (wifiKey.equals(wifiSaidKey) || !P.b("fNet") || !"wifi".equals(this.lastTransport)) return;
        String[] was = wifiSaidKey.split("\\|", -1), now = wifiKey.split("\\|", -1); wifiSaidKey = wifiKey;
        String name = now[0].startsWith("net") ? "" : now[0], band = now.length > 1 ? now[1] : "", oldBand = was.length > 1 ? was[1] : "";
        boolean sameName = !name.isEmpty() && name.equals(was[0]);
        String title = sameName && !band.equals(oldBand) ? "Wi-Fi · " + oldBand + " → " + band + (name.isEmpty() ? "" : " · " + name)
                : "Switched Wi-Fi" + (name.isEmpty() ? "" : " · " + name) + (band.isEmpty() ? "" : " · " + band);
        alert("wifiswitch", title, "wifi_switch", Ui.BLUE);
    };
    /** Wi-Fi ↔ mobile data, VPN on / off */
    private String lastTransport = "", saidTransport = ""; private boolean lastVpn, saidVpn, transportKnown, validated = true;
    void netChanged(android.net.NetworkCapabilities nc) {
        if (nc == null) return;
        boolean vpn = nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN);
        String t = nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ? "wifi" : nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ? "cell" : nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET) ? "eth" : lastTransport;
        boolean ok = nc.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        boolean first = !transportKnown;
        if (first) { saidTransport = t; saidVpn = vpn; validated = ok; }
        lastTransport = t; lastVpn = vpn; transportKnown = true;
        H.removeCallbacks(netSettled); H.postDelayed(netSettled, 2500);   // Wi-Fi ↔ mobile data can flap for a second while you walk out of range
        // connected but no internet (Android's own check fails) for 10 s; back when it passes
        if (first) { if (!ok) H.postDelayed(noInternet, 10000); return; }
        if (ok && !validated) { H.removeCallbacks(noInternet); if (netDown) { netDown = false; forceRebuild = true; backOnline(); } }
        else if (!ok && validated) { H.removeCallbacks(noInternet); H.postDelayed(noInternet, 10000); }
        validated = ok;
    }
    private final Runnable netSettled = () -> {
        if (!P.b("fNet")) { saidTransport = lastTransport; saidVpn = lastVpn; return; }
        String t = lastTransport;
        if (!t.equals(saidTransport) && !t.isEmpty()) {
            saidTransport = t;
            if (SystemClock.uptimeMillis() - backAt > 5000) { String n = wifiName(); alert("transport", t.equals("wifi") ? (n.isEmpty() ? "Now on Wi-Fi" : "Wi-Fi · " + n) : t.equals("cell") ? "Now on mobile data" : "Now on Ethernet", t.equals("wifi") ? "lv:wifi_connect" : "lv:mobile_data", t.equals("wifi") ? Ui.BLUE : Ui.GREEN); }
        }
        if (lastVpn != saidVpn) { saidVpn = lastVpn; alert("vpn", lastVpn ? "VPN connected" : "VPN disconnected", "lv:vpn", lastVpn ? Ui.GREEN : Ui.GRAY); }
    };

    /** storage almost full: once a day */
    private final Runnable storageCheck = new Runnable() { public void run() {
        try {
            android.os.StatFs fs = new android.os.StatFs(android.os.Environment.getDataDirectory().getPath());
            double free = fs.getAvailableBytes(), total = fs.getTotalBytes(); String day = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new Date());
            if (P.b("fStorage") && total > 0 && free / total < 0.08 && !day.equals(P.s("storageDay"))) { P.put("storageDay", day); alert("storage", String.format(java.util.Locale.US, "Storage almost full · %.1f GB free", free / 1e9), "lv:storage_full", Ui.ORANGE); }
        } catch (Throwable ignored) { }
        H.postDelayed(this, 3 * 3600000L);
    } };

    /** the next calendar event: a countdown in the island before it starts */
    private final Runnable calendarRun = new Runnable() { public void run() {
        H.removeCallbacks(this);
        if (!P.b("fCalendar") || !granted(Manifest.permission.READ_CALENDAR)) { engine.remove("cal"); H.postDelayed(this, 15 * 60000L); return; }
        long now = System.currentTimeMillis(), lead = 60000L * Math.max(1, P.i("calLead")), next = 5 * 60000L;
        String[] proj = {android.provider.CalendarContract.Instances.TITLE, android.provider.CalendarContract.Instances.BEGIN, android.provider.CalendarContract.Instances.END, android.provider.CalendarContract.Instances.EVENT_LOCATION, android.provider.CalendarContract.Instances.ALL_DAY,
                android.provider.CalendarContract.Instances.SELF_ATTENDEE_STATUS, android.provider.CalendarContract.Instances.STATUS, android.provider.CalendarContract.Instances.VISIBLE, android.provider.CalendarContract.Instances.EVENT_ID};
        Live found = null; long foundBegin = Long.MAX_VALUE;
        try (Cursor c = android.provider.CalendarContract.Instances.query(getContentResolver(), proj, now - 3600000L, now + lead)) {
            while (c != null && c.moveToNext()) {
                if (c.getInt(4) == 1) continue; long b = c.getLong(1), e = c.getLong(2); if (e <= now || now - b > 10 * 60000L) continue;
                if (c.getInt(5) == android.provider.CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED || c.getInt(6) == android.provider.CalendarContract.Events.STATUS_CANCELED || c.getInt(7) == 0) continue;   // you said no, it was cancelled, or its calendar is hidden
                if (b >= foundBegin) continue; foundBegin = b;
                Live l = new Live("cal", Live.TIMER); l.title = c.getString(0) == null ? "Event" : c.getString(0); l.text = c.getString(3) == null ? "" : c.getString(3); l.glyph = "▦"; l.chrono = true; l.posted = now;
                if (b > now) { l.countDown = true; l.chronoBase = SystemClock.elapsedRealtime() + (b - now); l.sub = "Starts soon"; l.until = b + 60000; next = Math.min(next, b - now + 1000); }
                else { l.chronoBase = SystemClock.elapsedRealtime() - (now - b); l.sub = "Now"; l.until = Math.min(e, b + 10 * 60000L); }
                l.color = Ui.RED; found = l;
                try { int ei = c.getColumnIndex(android.provider.CalendarContract.Instances.EVENT_ID); if (ei >= 0) l.payload = new Intent(Intent.ACTION_VIEW, android.content.ContentUris.withAppendedId(android.provider.CalendarContract.Events.CONTENT_URI, c.getLong(ei))).putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, b).putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, e); } catch (Throwable ignored) { }   // tap: that very event
            }
        } catch (Throwable ignored) { }
        if (found != null) put(found, false); else { engine.remove("cal"); render(); }
        H.postDelayed(this, Math.max(30000L, next));
    } };

    /** our own timer and focus timer (Quick Controls › Timer / Focus) */
    void startTimer(int minutes, String label) {
        if (minutes <= 0) return;
        P.put("timerEnd", System.currentTimeMillis() + minutes * 60000L); P.put("timerTotal", minutes * 60000L); P.put("timerLabel", label); showTimer();
    }
    private final Runnable timerDone = () -> {
        long end = P.l("timerEnd"); if (end <= 0 || end > System.currentTimeMillis() + 500) return;
        String label = P.s("timerLabel"); P.put("timerEnd", 0L); engine.remove("own");
        alert("timerdone", ("Focus".equals(label) ? "Focus done · take a break" : "Break".equals(label) ? "Break over" : "Timer done"), "lv:hourglass", Ui.ORANGE);
        if (P.b("border")) border(Ui.ORANGE);
        try { android.os.Vibrator v = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE); if (v != null) v.vibrate(android.os.VibrationEffect.createWaveform(new long[]{0, 300, 150, 300, 150, 500}, -1)); } catch (Throwable ignored) { }
        if ("Focus".equals(label) && P.i("breakMin") > 0) startTimer(P.i("breakMin"), "Break");
    };
    void showTimer() {
        long end = P.l("timerEnd"), now = System.currentTimeMillis();
        H.removeCallbacks(timerDone);
        if (end <= now) { engine.remove("own"); render(); return; }
        Live t = new Live("own", Live.TIMER); t.title = P.s("timerLabel").isEmpty() ? "Timer" : P.s("timerLabel"); t.chrono = true; t.countDown = true;
        t.chronoBase = SystemClock.elapsedRealtime() + (end - now); t.posted = now; t.color = Ui.ORANGE; t.payload = new String[]{"+1 min", "Stop"};
        long total = P.l("timerTotal"); if (total > 0) { t.max = 1000; t.progress = (int) (1000 * (total - (end - now)) / total); }
        engine.remove("own"); put(t, false); H.postDelayed(timerDone, end - now);
    }
    void stopTimer() { P.put("timerEnd", 0L); H.removeCallbacks(timerDone); engine.remove("own"); collapse(); render(); }

    /** goals and wickets in the matches you follow */
    private void scoreNews(List<Feeds.Match> now) {
        for (Feeds.Match m : now) {
            String news = Feeds.scoreNews(lastScores.get(m.sport + m.id), m);
            if (!news.isEmpty() && P.b("fGoal")) { alert("goal" + m.id, news, news.startsWith("GOAL") ? "lv:fireworks" : "lv:trophy", Ui.RED); if (P.b("border")) border(Ui.RED); }
            lastScores.put(m.sport + m.id, m);
        }
    }

    /** "drink some water" every N minutes (8:00–22:00, screen on) */
    private final Runnable waterRun = new Runnable() { public void run() {
        H.removeCallbacks(this); int m = P.i("waterMin");
        int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (m > 0 && screenOn && hr >= 8 && hr < 22) alert("water", "Time for some water", "lv:water", Ui.CYAN);
        H.postDelayed(this, 60000L * Math.max(15, m <= 0 ? 60 : m));
    } };

    long nextAlarm() { try { AlarmManager.AlarmClockInfo i = ((AlarmManager) getSystemService(ALARM_SERVICE)).getNextAlarmClock(); return i == null ? 0 : i.getTriggerTime(); } catch (Throwable e) { return 0; } }
    static String inText(long ms) { long m = Math.max(0, ms / 60000); return m < 60 ? "in " + m + " min" : "in " + (m / 60) + " h " + (m % 60) + " m"; }
    /** after unlocking in the evening: when tomorrow's alarm rings */
    private void alarmNote() {
        if (!P.b("fAlarmNote")) return;
        int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY); if (hr < 20 && hr >= 4) return;
        long t = nextAlarm(), now = System.currentTimeMillis(); if (t <= now || t - now > 16 * 3600000L) return;
        String day = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new Date(t)); if (day.equals(P.s("alarmSaid"))) return; P.put("alarmSaid", day);
        H.postDelayed(() -> alert("alarm", "Alarm " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(t)) + " · " + inText(t - now), "lv:alarm_clock", Ui.ORANGE), 1500);
    }

    /** a screenshot was just saved: its picture in the island */
    private void startShotWatch() {
        String perm = Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_IMAGES" : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (shotObs != null || !granted(perm)) return;
        shotObs = new android.database.ContentObserver(H) { @Override public void onChange(boolean self, Uri uri) { if (P.b("fShot")) H.postDelayed(IslandService.this::latestShot, 1500); } };
        try { getContentResolver().registerContentObserver(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, shotObs); } catch (Throwable e) { shotObs = null; }
    }
    private long lastShot; static volatile long shotSeen;
    private void latestShot() {
        String[] proj = {android.provider.MediaStore.Images.Media._ID, android.provider.MediaStore.Images.Media.DISPLAY_NAME, android.provider.MediaStore.Images.Media.DATE_ADDED};
        try (Cursor c = getContentResolver().query(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null, android.provider.MediaStore.Images.Media.DATE_ADDED + " DESC")) {
            if (c == null || !c.moveToFirst()) return;
            long id = c.getLong(0), added = c.getLong(2); String name = c.getString(1) == null ? "" : c.getString(1);
            if (!name.toLowerCase(java.util.Locale.US).contains("screenshot") || id == lastShot || System.currentTimeMillis() / 1000 - added > 15) return;
            lastShot = id; if (System.currentTimeMillis() - shotSeen < 6000) return;   // the system notification already showed it
            Uri u = android.content.ContentUris.withAppendedId(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
            Live l = new Live("shot", Live.NOTIF); l.title = "Screenshot saved"; l.text = "Tap to open"; l.glyph = "shot"; l.posted = System.currentTimeMillis(); l.until = l.posted + 4000;
            if (Build.VERSION.SDK_INT >= 29) try { l.icon = getContentResolver().loadThumbnail(u, new android.util.Size(160, 160), null); } catch (Throwable ignored) { }
            l.payload = new Intent(Intent.ACTION_VIEW).setDataAndType(u, "image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            put(l, false);
        } catch (Throwable ignored) { }
    }

    // ======================= one-time codes =======================
    private final java.util.Map<String, Long> codesShown = new java.util.HashMap<>();   // codes already shown, so an old one is never shown again
    private String codeSbnKey = "";

    /** a code found in a notification: its own island with the code big and a Copy button */
    static void showCode(final Live l) { H.post(() -> { if (I != null) I.code(l); }); }
    private void code(Live l) {
        if (l == null || !l.isCode()) return;
        long now = System.currentTimeMillis();
        Live old = engine.get("otp");
        if (old != null && l.extra.equals(old.extra)) {   // found twice (notification + screen): keep the better source
            if (!(old.payload instanceof StatusBarNotification) && l.payload instanceof StatusBarNotification) { old.payload = l.payload; old.icon = l.icon != null ? l.icon : old.icon; }
            return;
        }
        Long shown = codesShown.get(l.extra); if (shown != null && now - shown < 10 * 60000L) return;   // same code again (the message was updated or re-posted)
        Live c = l.copy("otp");
        c.posted = now; c.until = now + 1000L * Math.max(10, P.i("otpSec"));
        if (c.title.isEmpty()) c.title = c.sub.isEmpty() ? "Code" : c.sub;
        if (c.payload instanceof StatusBarNotification) { codeSbnKey = ((StatusBarNotification) c.payload).getKey(); engine.remove("n:" + codeSbnKey); }
        codesShown.put(c.extra, now); if (codesShown.size() > 40) codesShown.clear();
        if (P.b("border")) border(Ui.CYAN);
        put(c, true);
    }
    static void codeGone(String sbnKey) { H.post(() -> { if (I != null && sbnKey.equals(I.codeSbnKey)) { I.codeSbnKey = ""; Live o = I.engine.get("otp"); if (o != null && !I.expanded) { I.engine.remove("otp"); I.render(); } } }); }
    static boolean showing(String key) { return I != null && I.engine.get(key) != null; }

    /** Android 15+ hid the text from us: read the code from the notification on the screen (heads-up / shade) */
    static void hiddenCode(final Live l) { H.post(() -> { if (I != null) I.findOnScreen(l, 0); }); }
    private static final long[] TRIES = {250, 600, 1100, 1800, 3000};
    private void findOnScreen(final Live l, final int attempt) {
        String found = "";
        if (lastA11yCode.length() > 0 && System.currentTimeMillis() - lastA11yAt < 8000 && (l.pkg.isEmpty() || l.pkg.equals(lastA11yPkg))) found = lastA11yCode;
        if (found.isEmpty()) found = scanScreen(l.title);
        if (!found.isEmpty()) { Live c = l.copy(); c.extra = found; code(c); return; }
        if (attempt < TRIES.length) { H.postDelayed(() -> findOnScreen(l, attempt + 1), TRIES[attempt]); return; }
        // not readable: still tell, and opening it takes you to the message
        Live n = l.copy(); n.text = "Android hid the code · tap to open"; n.glyph = "otp"; n.extra = "";
        n.until = System.currentTimeMillis() + 1000L * Math.max(8, P.i("notifSec")); put(n, true);
    }
    /** the text of the notification popup / shade (SystemUI windows only), searched for a new code */
    private String scanScreen(String title) {
        if (Build.VERSION.SDK_INT < 21) return "";
        try {
            java.util.List<android.view.accessibility.AccessibilityWindowInfo> ws = getWindows();
            for (android.view.accessibility.AccessibilityWindowInfo w : ws) {
                android.view.accessibility.AccessibilityNodeInfo root = w.getRoot(); if (root == null) continue;
                CharSequence rp = root.getPackageName();
                if (rp == null || !rp.toString().equals("com.android.systemui")) continue;
                List<String> lines = new ArrayList<>(); collect(root, lines, 0, new int[]{0});
                if (lines.isEmpty()) continue;
                int from = 0;
                if (title != null && !title.isEmpty()) for (int i = 0; i < lines.size(); i++) if (lines.get(i).contains(title)) { from = i; break; }
                // newest notifications are near the top: look at the block after the sender first, then everything
                StringBuilder near = new StringBuilder(); for (int i = from; i < Math.min(lines.size(), from + 6); i++) near.append(lines.get(i)).append('\n');
                String c = Feeds.otp(near.toString()); if (!c.isEmpty() && !codesShown.containsKey(c)) return c;
                for (String line : lines) { c = Feeds.otp(line); if (!c.isEmpty() && !codesShown.containsKey(c)) return c; }
            }
        } catch (Throwable ignored) { }
        return "";
    }
    private static void collect(android.view.accessibility.AccessibilityNodeInfo n, List<String> out, int depth, int[] count) {
        if (n == null || depth > 40 || count[0]++ > 600) return;
        CharSequence t = n.getText(), d = n.getContentDescription();
        if (t != null && t.length() > 0) out.add(t.toString()); else if (d != null && d.length() > 3) out.add(d.toString());
        for (int i = 0; i < n.getChildCount(); i++) { android.view.accessibility.AccessibilityNodeInfo ch = n.getChild(i); collect(ch, out, depth + 1, count); }
    }

    /** codes in notifications as the accessibility service sees them (sometimes readable when the listener's copy is hidden) */
    private String lastA11yCode = "", lastA11yPkg = ""; private long lastA11yAt;
    private void a11yNotification(AccessibilityEvent e, String pkg) {
        if (!P.b("fOtp") || pkg.equals(getPackageName()) || !(e.getParcelableData() instanceof Notification)) return;   // a toast is not a message
        StringBuilder sb = new StringBuilder(); for (CharSequence t : e.getText()) if (t != null) sb.append(t).append(' ');
        Notification n = e.getParcelableData() instanceof Notification ? (Notification) e.getParcelableData() : null;
        if (n != null && n.extras != null) {
            for (String k : new String[]{Notification.EXTRA_TITLE, Notification.EXTRA_TEXT, Notification.EXTRA_BIG_TEXT}) { CharSequence v = n.extras.getCharSequence(k); if (v != null) sb.append(v).append(' '); }
            android.os.Parcelable[] ms = n.extras.getParcelableArray(Notification.EXTRA_MESSAGES);
            if (ms != null && ms.length > 0 && ms[ms.length - 1] instanceof Bundle) { CharSequence v = ((Bundle) ms[ms.length - 1]).getCharSequence("text"); if (v != null) sb.append(v); }
        }
        String code = Feeds.otp(sb.toString()); if (code.isEmpty() || codesShown.containsKey(code)) return;
        lastA11yCode = code; lastA11yPkg = pkg; lastA11yAt = System.currentTimeMillis();
        final String title = n != null && n.extras != null && n.extras.getCharSequence(Notification.EXTRA_TITLE) != null ? n.extras.getCharSequence(Notification.EXTRA_TITLE).toString() : "";
        final PendingIntent open = n != null ? n.contentIntent : null;
        // the listener usually shows it first (with the reply buttons); if it did not within a moment, show it from here
        H.postDelayed(() -> {
            Live o = engine.get("otp"); if (o != null && code.equals(o.extra) || codesShown.containsKey(code)) return;
            Live l = new Live("otp", Live.NOTIF); l.pkg = pkg; l.title = title; l.text = ""; l.extra = code; l.glyph = "otp"; l.payload = open;
            try { l.icon = getPackageManager().getApplicationIcon(pkg); l.sub = getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString(); } catch (Throwable ignored) { }
            code(l);
        }, 700);
    }

    /** copy to the clipboard; codes are marked sensitive so Android does not show them in its clipboard preview */
    void copy(String text, boolean sensitive) {
        try {
            android.content.ClipData cd = android.content.ClipData.newPlainText(sensitive ? "Code" : "Text", text);
            if (sensitive && Build.VERSION.SDK_INT >= 24) { android.os.PersistableBundle b = new android.os.PersistableBundle(); b.putBoolean("android.content.extra.IS_SENSITIVE", true); cd.getDescription().setExtras(b); }
            ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(cd);
        } catch (Throwable ignored) { }
    }
    private void copyCode(Live l) {
        if (l == null || l.extra.isEmpty()) return;
        copy(l.extra, true);
        Haptic.buzz(this, Haptic.OK);
        engine.remove(l.key); if (expanded) collapse();
        alert("copied", "Code " + l.extra + " copied", "done", Ui.GREEN);
    }

    // ---------------- calls ----------------
    private Object tcb; private PhoneStateListener psl;
    private int callState = TelephonyManager.CALL_STATE_IDLE; private boolean hadCall, voip, incoming, declined; private long callStart, callWall; private String callNum = "", callName = "";
    private StatusBarNotification callSbn;

    private boolean granted(String p) { return checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED; }
    boolean inCall() { return callState != TelephonyManager.CALL_STATE_IDLE || voip; }

    static void permissionsChanged() { H.post(() -> { if (I != null) { I.listenCalls(); I.startSteps(); I.startShotWatch(); I.calendarRun.run(); I.render(); } }); }

    private void listenCalls() {
        if ((tcb != null || psl != null) || !granted(Manifest.permission.READ_PHONE_STATE)) return;
        try {
            tm = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
            if (Build.VERSION.SDK_INT >= 31) { CallCb cb = new CallCb(); tcb = cb; tm.registerTelephonyCallback(getMainExecutor(), cb); }
            else { psl = new PhoneStateListener() { @Override public void onCallStateChanged(int st, String num) { callChanged(st, num); } }; tm.listen(psl, PhoneStateListener.LISTEN_CALL_STATE); }
        } catch (Throwable ignored) { tcb = null; psl = null; }
    }
    static final class CallCb extends TelephonyCallback implements TelephonyCallback.CallStateListener {
        @Override public void onCallStateChanged(int st) { if (I != null) I.callChanged(st, null); }
    }

    private void callChanged(int st, String num) {
        if (num != null && !num.isEmpty()) callNum = num;
        int was = callState; callState = st;
        if (st != TelephonyManager.CALL_STATE_IDLE && was == TelephonyManager.CALL_STATE_IDLE) callWall = System.currentTimeMillis();
        if (st == TelephonyManager.CALL_STATE_RINGING) { hadCall = true; incoming = true; callStart = 0; voip = false; showCall(true); }
        else if (st == TelephonyManager.CALL_STATE_OFFHOOK) { hadCall = true; voip = false; if (callStart == 0) callStart = SystemClock.elapsedRealtime(); showCall(false); }
        else if (was != TelephonyManager.CALL_STATE_IDLE) callEnded();
    }

    private void showCall(boolean ringing) {
        if (!P.b("call")) return;
        Live l = new Live("call", Live.CALL); l.ringing = ringing; l.chronoBase = callStart; l.posted = System.currentTimeMillis(); l.payload = callSbn;
        String name = callName;
        if (name.isEmpty() && !callNum.isEmpty()) name = contactName(callNum);
        l.title = !name.isEmpty() ? name : !callNum.isEmpty() ? callNum : "Phone call";
        l.text = ringing ? (callNum.isEmpty() || callNum.equals(l.title) ? "Incoming call" : callNum) : "";
        l.sub = callNum;
        if (callSbn != null) try { android.graphics.drawable.Icon ic = callSbn.getNotification().getLargeIcon(); if (ic != null) l.art = ic.loadDrawable(this); } catch (Throwable ignored) { }
        put(l, false);
    }

    /** the phone app's (or WhatsApp / Telegram ...) call notification: name, photo and its own Answer / Decline buttons */
    static void callNotif(final StatusBarNotification s, final boolean posted) { H.post(() -> { if (I != null) I.onCallNotif(s, posted); }); }
    private void onCallNotif(StatusBarNotification s, boolean posted) {
        if (!posted) {
            if (callSbn != null && callSbn.getKey().equals(s.getKey())) {
                callSbn = null;
                if (voip) {   // an internet call ended: how long you talked (a missed one: the app posts its own "missed call")
                    Live c = engine.get("call"); boolean rang = c == null || c.ringing; long dur = callStart > 0 ? SystemClock.elapsedRealtime() - callStart : 0; String who = callName;
                    voip = false; callStart = 0; callName = ""; engine.remove("call"); if (expanded && "call".equals(expKey)) { expanded = false; setFocus(false); }
                    if (!rang && dur > 1000 && P.b("call") && P.b("callAfter")) {
                        Live l = new Live("callend", Live.ALERT); l.posted = System.currentTimeMillis(); l.until = l.posted + 6000; l.title = "Call ended · " + Cards.mmss(dur); l.text = who; l.glyph = "☎"; l.color = Ui.GREEN; l.pkg = s.getPackageName(); put(l, false);
                    } else render();
                }
            }
            return;
        }
        Notification n = s.getNotification(); Bundle x = n.extras;
        callSbn = s; callName = NotifService.cs(x.getCharSequence(Notification.EXTRA_TITLE));
        if (callState == TelephonyManager.CALL_STATE_IDLE) {   // an internet call (no phone call going on)
            int type = x.getInt("android.callType", 0);
            boolean ring = type == 1 || (type == 0 && n.fullScreenIntent != null);
            voip = true; if (!ring && callStart == 0) callStart = n.when > 0 && x.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false) ? SystemClock.elapsedRealtime() - (System.currentTimeMillis() - n.when) : SystemClock.elapsedRealtime();
            if (ring) callStart = 0;
            callNum = ""; showCall(ring);
        } else showCall(callState == TelephonyManager.CALL_STATE_RINGING);
    }

    private PendingIntent callIntent(String extra, String... words) {
        if (callSbn == null) return null;
        Notification n = callSbn.getNotification();
        Object pi = n.extras.getParcelable(extra); if (pi instanceof PendingIntent) return (PendingIntent) pi;
        if (n.actions != null) for (Notification.Action a : n.actions) { String t = a.title == null ? "" : a.title.toString().toLowerCase(); for (String w : words) if (t.contains(w)) return a.actionIntent; }
        return null;
    }
    private void callAnswer() {
        PendingIntent pi = callIntent("android.answerIntent", "answer", "accept");
        if (pi != null) { sendPI(pi, null); return; }
        try { if (granted(Manifest.permission.ANSWER_PHONE_CALLS)) ((TelecomManager) getSystemService(TELECOM_SERVICE)).acceptRingingCall(); } catch (Throwable ignored) { }
    }
    private void callEnd() {
        if (callState == TelephonyManager.CALL_STATE_RINGING) declined = true;   // you said no: not a missed call
        PendingIntent pi = callIntent(callState == TelephonyManager.CALL_STATE_RINGING || (voip && engine.get("call") != null && engine.get("call").ringing) ? "android.declineIntent" : "android.hangUpIntent", "decline", "reject", "hang", "end");
        if (pi != null) { sendPI(pi, null); return; }
        try { if (Build.VERSION.SDK_INT >= 28 && granted(Manifest.permission.ANSWER_PHONE_CALLS)) ((TelecomManager) getSystemService(TELECOM_SERVICE)).endCall(); } catch (Throwable ignored) { }
    }
    private void speaker() {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                if (state("speaker")) am.clearCommunicationDevice();
                else for (AudioDeviceInfo d : am.getAvailableCommunicationDevices()) if (d.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) { am.setCommunicationDevice(d); break; }
            } else am.setSpeakerphoneOn(!am.isSpeakerphoneOn());
        } catch (Throwable ignored) { }
    }

    private void callEnded() {
        engine.remove("call"); if (expanded && "call".equals(expKey)) { expanded = false; setFocus(false); }
        final long dur = callStart > 0 ? SystemClock.elapsedRealtime() - callStart : 0, wall = callWall;
        final String num0 = callNum, name0 = callName.isEmpty() ? contactName(callNum) : callName; final boolean had = hadCall, in = incoming, no = declined;
        callStart = 0; callSbn = null; callName = ""; callNum = ""; voip = false; hadCall = false; incoming = false; declined = false;
        if (granted(Manifest.permission.READ_CALL_LOG)) { render(); H.postDelayed(() -> afterCall(had, dur, num0, name0, wall, in, no), 1500); }   // the call log (what really happened) is written a moment after the call
        else afterCall(had, dur, num0, name0, wall, in, no);
    }
    private void afterCall(boolean had, long dur, String num, String name, long wall, boolean in, boolean no) {
        // what happened, from the call log when we may read it: missed, declined, blocked, not answered, or how long you talked
        String title = dur > 0 ? "Call ended · " + Cards.mmss(dur) : no ? "Call declined" : in ? "Missed call" : "Call ended"; boolean bad = dur <= 0 && !no;
        String[] lc = lastCall(wall);
        if (lc != null) {
            if (num.isEmpty()) num = lc[0]; if (name.isEmpty()) name = lc[1].isEmpty() ? contactName(num) : lc[1];
            int type = 0; long secs = 0; try { type = Integer.parseInt(lc[2]); secs = Long.parseLong(lc[3]); } catch (Exception ignored) { }
            if (type == CallLog.Calls.BLOCKED_TYPE || type == 7) { render(); return; }   // blocked (its own alert), or answered on another device
            if (type == CallLog.Calls.MISSED_TYPE) { title = "Missed call"; bad = true; }
            else if (type == CallLog.Calls.REJECTED_TYPE) { title = "Call declined"; bad = false; }
            else if (type == CallLog.Calls.VOICEMAIL_TYPE) { title = "New voicemail"; bad = true; }
            else if (type == CallLog.Calls.OUTGOING_TYPE && secs == 0) { title = "No answer"; bad = true; }
            else if (secs > 0) { title = "Call ended · " + Cards.mmss(secs * 1000); bad = false; }
        }
        if (inCall()) return;   // a new call already started
        if (had && P.b("call") && P.b("callAfter")) {
            for (Live o : new ArrayList<>(engine.ordered()))   // the phone app's own "Missed call" notice: this island says it (with Call back / Message)
                if (o.type == Live.NOTIF && NotifService.NEVER_HIDE.contains(o.pkg) && "missed_call".equals(o.anim)) engine.remove(o.key);
            Live l = new Live("callend", Live.ALERT); l.posted = System.currentTimeMillis(); l.until = l.posted + 9000;
            l.title = title; l.glyph = "☎"; l.color = bad ? Ui.RED : Ui.GREEN;
            l.text = name.isEmpty() ? num : name; l.sub = num;
            List<String> ch = new ArrayList<>();
            if (!num.isEmpty()) ch.add("Message");
            if (P.b("callReminder")) { ch.add("Remind in 15 min"); ch.add("Remind in 1 hour"); }
            ch.add("Call back");
            l.payload = ch.toArray(new String[0]); put(l, false);
        } else render();
    }
    private void smsMenu() {
        Live c = engine.get("call"); String num = c != null ? c.sub : callNum;
        Live l = new Live("callsms", Live.ALERT); l.title = "Send a message"; l.text = num; l.sub = num; l.glyph = "✉"; l.color = Ui.BLUE; l.posted = System.currentTimeMillis();
        l.payload = P.s("smsReplies").split("\n"); engine.put(l); expand("callsms");
    }
    private void choice(Live l, String c) {
        if ("own".equals(l.key)) { if (c.startsWith("+")) { P.put("timerEnd", P.l("timerEnd") + 60000L); showTimer(); } else stopTimer(); return; }
        if ("timerpick".equals(l.key)) { engine.remove("timerpick"); collapse(); if (c.startsWith("Focus")) startTimer(P.i("focusMin"), "Focus"); else try { startTimer(Integer.parseInt(c.replaceAll("[^0-9]", "")), "Timer"); } catch (Exception ignored) { } return; }
        String num = l.sub;
        if ("callsms".equals(l.key)) { Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(num))).putExtra("sms_body", c); startAct(i); collapse(); return; }
        if (c.equals("Message")) { engine.remove(l.key); Live s = new Live("callsms", Live.ALERT); s.title = "Send a message"; s.text = l.text; s.sub = num; s.glyph = "✉"; s.color = Ui.BLUE; s.posted = System.currentTimeMillis(); s.payload = P.s("smsReplies").split("\n"); engine.put(s); expand("callsms"); return; }
        if (c.startsWith("Remind")) { remind(l.text, num, c.contains("hour") ? 60 : 15); engine.remove(l.key); collapse(); return; }
        if (c.equals("Call back")) { startAct(new Intent(Intent.ACTION_DIAL, num.isEmpty() ? null : Uri.parse("tel:" + Uri.encode(num)))); engine.remove(l.key); collapse(); }
    }
    private void remind(String who, String num, int min) {
        AlarmManager al = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent i = new Intent(this, Receivers.Reminder.class).putExtra("who", who).putExtra("num", num);
        PendingIntent pi = PendingIntent.getBroadcast(this, (int) (System.currentTimeMillis() % 100000), i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long t = System.currentTimeMillis() + min * 60000L;
        try { if (Build.VERSION.SDK_INT >= 31 && !al.canScheduleExactAlarms()) al.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi); else al.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi); }
        catch (Throwable e) { al.set(AlarmManager.RTC_WAKEUP, t, pi); }
        alert("remind", "Reminder in " + (min >= 60 ? "1 hour" : min + " min"), "lv:reminder", Ui.ORANGE);
    }
    private String contactName(String num) {
        if (num == null || num.isEmpty() || !granted(Manifest.permission.READ_CONTACTS)) return "";
        try (Cursor c = getContentResolver().query(Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(num)), new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Throwable ignored) { }
        return "";
    }
    private String[] lastCall(long since) {
        if (since <= 0) return null;
        if (!granted(Manifest.permission.READ_CALL_LOG)) return null;
        try (Cursor c = getContentResolver().query(CallLog.Calls.CONTENT_URI, new String[]{CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME, CallLog.Calls.DATE, CallLog.Calls.TYPE, CallLog.Calls.DURATION}, null, null, CallLog.Calls.DATE + " DESC")) {
            if (c != null && c.moveToFirst() && c.getLong(2) >= since - 15000) return new String[]{c.getString(0) == null ? "" : c.getString(0), c.getString(1) == null ? "" : c.getString(1), String.valueOf(c.getInt(3)), String.valueOf(c.getLong(4))};
        } catch (Throwable ignored) { }
        return null;
    }

    // ---------------- full screen (videos, games) ----------------
    private void startProbe() {
        probe = new View(this);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(1, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSPARENT);
        p.gravity = Gravity.START | Gravity.TOP;
        probe.setOnApplyWindowInsetsListener((v, ins) -> { checkFull(ins); return ins; });
        try { wm.addView(probe, p); } catch (Throwable ignored) { probe = null; }
    }
    private void checkFull(WindowInsets ins) {
        boolean full;
        if (Build.VERSION.SDK_INT >= 30) full = !ins.isVisible(WindowInsets.Type.statusBars());
        else full = ins.getSystemWindowInsetTop() == 0;
        if (full != fullscreen) { fullscreen = full; render(); }
    }

    // ---------------- steps ----------------
    private int steps = -1; private SensorEventListener stepL;
    private void startSteps() {
        if (stepL != null || (P.i("idleInfo") != 2 && P.i("stepGoal") <= 0)) return;
        if (Build.VERSION.SDK_INT >= 29 && !granted(Manifest.permission.ACTIVITY_RECOGNITION)) return;
        SensorManager sm = (SensorManager) getSystemService(SENSOR_SERVICE); Sensor s = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER); if (s == null) return;
        stepL = new SensorEventListener() {
            @Override public void onSensorChanged(SensorEvent e) {
                int total = (int) e.values[0]; String day = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new Date());
                if (!day.equals(P.s("stepDay")) || total < P.i("stepBase")) { P.put("stepDay", day); P.put("stepBase", total); }
                int st = total - P.i("stepBase"); if (st != steps) { steps = st; Live top = current(); if (top == null) render(); }
                int goal = P.i("stepGoal"); if (goal > 0 && steps >= goal && !day.equals(P.s("goalDay"))) { P.put("goalDay", day); alert("steps", "Step goal reached · " + steps + " steps", "lv:steps", Ui.GREEN); }
            }
            @Override public void onAccuracyChanged(Sensor s2, int a) { }
        };
        sm.registerListener(stepL, s, SensorManager.SENSOR_DELAY_NORMAL);
    }

    // ======================= online: weather, scores, your pictures and updates =======================
    private Feeds.Weather weather; private boolean askedLoc;
    private final Runnable weatherTask = this::weatherRun;
    void weatherRun() {
        H.removeCallbacks(weatherTask);
        if (!P.b("weather")) { engine.remove("weather"); render(); return; }
        final boolean f = P.b("weatherF"), gps = P.b("weatherGps") && granted(Manifest.permission.ACCESS_COARSE_LOCATION);
        final String city = P.s("weatherCity"); final String lat0 = P.s("weatherLat"), lon0 = P.s("weatherLon");
        Location loc = null;
        if (gps) try { LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE); loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER); if (loc == null) loc = lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER); } catch (SecurityException ignored) { }
        if (gps && loc == null && !askedLoc) { askedLoc = true; try { LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE); lm.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, new android.location.LocationListener() { @Override public void onLocationChanged(Location x) { H.post(IslandService.this::weatherRun); } @Override public void onStatusChanged(String a, int b, android.os.Bundle c) { } @Override public void onProviderEnabled(String a) { } @Override public void onProviderDisabled(String a) { } }, android.os.Looper.getMainLooper()); } catch (Throwable ignored) { } }
        final Location fl = loc;
        net.execute(() -> {
            double lat, lon; String place = P.s("weatherPlace");
            if (fl != null) { lat = fl.getLatitude(); lon = fl.getLongitude(); place = "My location"; }
            else if (!lat0.isEmpty()) { try { lat = Double.parseDouble(lat0); lon = Double.parseDouble(lon0); } catch (Exception e) { return; } }
            else if (!city.isEmpty()) { Object[] g = Feeds.geocode(Net.get(Feeds.geocodeUrl(city))); if (g == null) return; lat = (Double) g[0]; lon = (Double) g[1]; place = (String) g[2];
                final String pl = place, la = String.valueOf(lat), lo = String.valueOf(lon); H.post(() -> { P.put("weatherLat", la); P.put("weatherLon", lo); P.put("weatherPlace", pl); }); }
            else {   // no location yet and no city: the city of your time zone (Asia/Kolkata → Kolkata), so weather always shows
                String tz = java.util.TimeZone.getDefault().getID(); int sl = tz.lastIndexOf('/'); String guess = (sl >= 0 ? tz.substring(sl + 1) : tz).replace('_', ' ').replace("Calcutta", "Kolkata");
                Object[] g = Feeds.geocode(Net.get(Feeds.geocodeUrl(guess))); if (g == null) return; lat = (Double) g[0]; lon = (Double) g[1]; place = (String) g[2];
            }
            if (P.i("weatherSrc") == 1 && System.currentTimeMillis() - appWeatherAt < 2 * 3600000L && weather != null) return;   // "phone weather app only"
            Feeds.Weather w = Feeds.weather(Net.get(Feeds.weatherUrl(lat, lon, f)));
            if (w == null) return; w.place = place; w.fetched = System.currentTimeMillis();
            H.post(() -> {
                if (P.i("weatherSrc") != 2 && weather != null && System.currentTimeMillis() - appWeatherAt < 2 * 3600000L) { weather.hours.clear(); weather.hours.addAll(w.hours); weather.hourTemp.clear(); weather.hourTemp.addAll(w.hourTemp); weather.hourCode.clear(); weather.hourCode.addAll(w.hourCode); weather.wind = w.wind; if (weather.humidity == 0) weather.humidity = w.humidity; }
                else { weatherChanged(weather, w); weather = w; }
                postWeather(); rainCheck(weather);
            });
        });
        H.postDelayed(weatherTask, 30 * 60000L);
    }
    /** "Rain at 15:00": once, when rain is coming in the next 2 hours and it is not raining now */
    private void rainCheck(Feeds.Weather w) {
        if (!P.b("rainAlert") || isRain(w.code)) return;
        for (int i = 0; i < Math.min(2, w.hours.size()); i++) if (isRain(w.hourCode.get(i))) {
            String key = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new Date()) + w.hours.get(i);
            if (key.equals(P.s("rainSaid"))) return; P.put("rainSaid", key);
            alert("rain", Feeds.sky(w.hourCode.get(i)) + " at " + Feeds.hourLabel(w.hours.get(i)), "lv:umbrella", Ui.BLUE); return;
        }
    }
    private static boolean isRain(int c) { return c >= 51 && c <= 67 || c >= 80 && c <= 82 || c >= 95; }

    private long appWeatherAt;
    /** your phone's weather app said it (its notification): that is the weather, no location or internet needed. Hourly details from the internet stay when there are some. */
    static void phoneWeather(final Feeds.Weather w, final String pkg) {
        H.post(() -> {
            if (I == null || !P.b("weather") || P.i("weatherSrc") == 2) return;
            Feeds.Weather old = I.weather;
            if (old != null) { if (w.hours.isEmpty()) { w.hours.addAll(old.hours); w.hourTemp.addAll(old.hourTemp); w.hourCode.addAll(old.hourCode); } if (Double.isNaN(w.hi)) { w.hi = old.hi; w.lo = old.lo; } if (w.place.isEmpty()) w.place = old.place; if (w.humidity == 0) w.humidity = old.humidity; w.wind = old.wind; }
            if (Double.isNaN(w.hi)) { w.hi = w.temp; w.lo = w.temp; }
            if (w.place.isEmpty()) w.place = "Weather app";
            w.fromApp = true; I.weatherChanged(old, w);
            I.weather = w; I.appWeatherAt = System.currentTimeMillis(); P.put("weatherAppPkg", pkg);
            I.postWeather();
        });
    }
    private static final String[] SKIES = {"Clear", "Mostly clear", "Partly cloudy", "Cloudy", "Foggy", "Light rain", "Heavy rain", "Rain and snow", "Snow", "Thunderstorm", "Windy"};
    private long weatherSaidAt;
    /** the weather changed (clear → rain, cloudy → clear…): it pops up once, with its sky moving. Not more than every 20 minutes. */
    void weatherChanged(Feeds.Weather old, Feeds.Weather now) {
        if (old == null || now == null || !P.b("weather") || !P.b("weatherPop")) return;
        int a = Lively.kindOf(old.code, (float) old.wind), b = Lively.kindOf(now.code, (float) now.wind);
        boolean big = Math.abs(Math.round(now.temp) - Math.round(old.temp)) >= 4;
        if (a == b && !big || System.currentTimeMillis() - weatherSaidAt < 20 * 60000L) return;
        weatherSaidAt = System.currentTimeMillis();
        alert("weatherchange", (a != b ? "Now " + SKIES[b].toLowerCase(java.util.Locale.US) : "Now") + " · " + Math.round(now.temp) + "°", "wx:" + b + ":" + (now.day ? 0 : 1), Ui.CYAN);
    }
    private void postWeather() {
        if (weather == null || !P.b("weather")) return;
        if (!P.b("weatherIdle")) { engine.remove("weather"); render(); return; }
        Live l = new Live("weather", Live.WEATHER); l.title = Math.round(weather.temp) + "°"; l.glyph = Feeds.skyGlyph(weather.code, weather.day); l.payload = weather; l.posted = weather.fetched;
        put(l, false);
    }

    private final Runnable sportsTask = this::sportsRun;
    private List<Feeds.Match> live = new ArrayList<>(); private int rot;
    void sportsRun() {
        H.removeCallbacks(sportsTask); H.removeCallbacks(rotate);
        final List<String[]> want = new ArrayList<>();
        if (P.b("soccer")) for (String lg : P.s("soccerLeagues").split(",")) if (!lg.trim().isEmpty()) want.add(new String[]{"soccer", lg.trim()});
        for (String s : new String[]{"cricket", "nba", "mlb", "nhl"}) if (P.b(s)) want.add(new String[]{s, s});
        if (want.isEmpty()) { engine.remove("sport"); render(); return; }
        final String tz = TimeZone.getDefault().getID(), favs = P.s("favTeams");
        net.execute(() -> {
            List<Feeds.Match> all = new ArrayList<>();
            for (String[] w : want) all.addAll(Feeds.scores(Net.get(Feeds.scoreUrl(w[0], w[1], tz)), w[0], w[1]));
            final List<Feeds.Match> picked = Feeds.pick(all, favs); final List<Feeds.Match> lv = new ArrayList<>();
            for (Feeds.Match m : picked) if (m.live()) lv.add(m);
            H.post(() -> { scoreNews(lv); live = lv; postSport(); H.postDelayed(sportsTask, lv.isEmpty() ? 10 * 60000L : 60000L); });
        });
    }
    private final Runnable rotate = () -> { rot++; postSport(); };
    private void postSport() {
        H.removeCallbacks(rotate);
        if (live.isEmpty()) { engine.remove("sport"); render(); return; }
        Feeds.Match m = live.get(rot % live.size());
        Live l = new Live("sport", Live.SPORT); l.payload = live; l.posted = System.currentTimeMillis();
        l.title = P.b("sportSmall") ? m.line() : (live.size() + " live " + (live.size() == 1 ? "match" : "matches")); l.sub = P.b("sportSmall") ? m.detail : "";
        put(l, false);
        if (live.size() > 1) H.postDelayed(rotate, 1000L * Math.max(3, P.i("sportRotate")));
    }

    /** every 1000 ms while the screen is on (open or closed app): a new app version, or a new picture message from the repo. One check at a time; nothing while the screen is off. */
    private final java.util.concurrent.atomic.AtomicBoolean remoteBusy = new java.util.concurrent.atomic.AtomicBoolean();
    private void remoteRun() {
        H.removeCallbacks(remoteTick); H.postDelayed(remoteTick, 1000L);
        boolean screenOn = true; try { screenOn = ((android.os.PowerManager) getSystemService(POWER_SERVICE)).isInteractive(); } catch (Throwable ignored) { }
        if (!screenOn || !remoteBusy.compareAndSet(false, true)) return;
        net.execute(() -> {
            try {
                Feeds.Update u = Remote.checkUpdate();
                java.util.List<String> changed = Remote.sync(this);   // one small file (pics.json) for every picture folder
                H.post(() -> {
                    Intent app = new Intent(this, MainActivity.class);
                    if (u != null && P.l("notifiedUpdate") != u.code) {
                        P.put("notifiedUpdate", u.code);
                        Live l = new Live("al:update", Live.ALERT); l.title = "Update " + u.name + " ready"; l.glyph = "↻"; l.color = Ui.BLUE; l.posted = System.currentTimeMillis(); l.until = l.posted + 6000; l.payload = new Intent(app).putExtra("page", "update"); put(l, false);
                        postNote("Liquid Notch " + u.name + " is ready", "Tap to update.", new Intent(app).putExtra("page", "update"));
                    }
                    long st = Remote.stamp(Remote.POPUP);
                    if (changed.contains(Remote.POPUP) || P.l("islandPopup") == 0) {
                        if (Remote.cached(this, Remote.POPUP) != null && st > P.l("seenPopup") && st != P.l("islandPopup")) {
                            P.put("islandPopup", st); String msg = Remote.message(Remote.POPUP);
                            Live l = new Live("al:popup", Live.ALERT); l.title = msg.isEmpty() ? "New from Liquid Notch" : msg; l.glyph = "✦"; l.color = Ui.PURPLE; l.posted = System.currentTimeMillis(); l.until = l.posted + 6000; l.payload = app; put(l, false);
                        }
                    }
                });
            } finally { remoteBusy.set(false); }
        });
    }
    private final Runnable remoteTick = this::remoteRun;
    private void postNote(String title, String text, Intent i) {
        try {
            Receivers.channels(this);
            PendingIntent pi = PendingIntent.getActivity(this, 3, i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            nm.notify(42, new Notification.Builder(this, Receivers.CH).setSmallIcon(android.R.drawable.stat_sys_download_done).setContentTitle(title).setContentText(text).setContentIntent(pi).setAutoCancel(true).build());
        } catch (Throwable ignored) { }
    }
}
