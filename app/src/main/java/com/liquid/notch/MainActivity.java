package com.liquid.notch;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.app.role.RoleManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.LruCache;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The settings app: the Liquid Dark glass UI (assets/ui, a web page) in a WebView, talking to the phone through window.LN. */
public class MainActivity extends Activity {
    static final String HOST = "ln.app", BASE = "https://" + HOST + "/";
    final Handler h = new Handler(Looper.getMainLooper());
    private WebView web;
    private final LruCache<String, byte[]> icons = new LruCache<>(200);
    private volatile File updateApk; private volatile Feeds.Update update;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        P.init(this);
        new Thread(() -> {   // after an update: its APK files go, and the "update ready" note too when nothing newer is waiting
            Remote.cleanInstalled(this);
            if (P.l("notifiedUpdate") <= Remote.installedCode(this)) try { ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(42); } catch (Throwable ignored) { }
        }, "clean").start();
        getWindow().setStatusBarColor(0xFF000000); getWindow().setNavigationBarColor(0xFF000000);
        web = new WebView(this);
        web.setBackgroundColor(0xFF000000);
        WebSettings ws = web.getSettings();
        ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true); ws.setAllowFileAccess(false); ws.setAllowContentAccess(false);
        ws.setTextZoom(100); ws.setMediaPlaybackRequiresUserGesture(true);
        web.setVerticalScrollBarEnabled(false); web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "LN");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return serve(r.getUrl()); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl(); if (HOST.equals(u.getHost())) return false;
                open(new Intent(Intent.ACTION_VIEW, u)); return true;
            }
        });
        web.setOnApplyWindowInsetsListener((v, ins) -> {
            int t, bt;
            if (Build.VERSION.SDK_INT >= 30) { android.graphics.Insets i = ins.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()); t = i.top; bt = i.bottom; }
            else { t = ins.getSystemWindowInsetTop(); bt = ins.getSystemWindowInsetBottom(); }
            float d = getResources().getDisplayMetrics().density; insets = "{\"top\":" + Math.round(t / d) + ",\"bottom\":" + Math.round(bt / d) + "}";
            send("insets", insets);
            return ins;
        });
        setContentView(web);
        web.loadUrl(BASE + "ui/index.html");
        if ("update".equals(getIntent().getStringExtra("page"))) h.postDelayed(() -> checkUpdate(true), 1500);
        pendingAnim = "anim".equals(getIntent().getStringExtra("page")) ? getIntent().getStringExtra("anim") : null;
    }
    private String insets = "{\"top\":24,\"bottom\":16}";

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); if ("update".equals(i.getStringExtra("page"))) checkUpdate(true); if ("anim".equals(i.getStringExtra("page")) && i.getStringExtra("anim") != null) send("changeAnim", i.getStringExtra("anim")); }
    private String pendingAnim;
    private volatile boolean shownNow;
    @Override protected void onPause() { shownNow = false; super.onPause(); }
    @Override protected void onResume() { super.onResume(); shownNow = true;
        if (update != null && Remote.installedCode(this) >= update.code) { update = null; updateApk = null; }   // back from the installer with the new version: nothing left to update
        IslandService.guide(null); IslandService.permissionsChanged(); send("resume", "{}"); }
    @Override protected void onDestroy() { if (web != null) { web.removeJavascriptInterface("LN"); web.destroy(); } super.onDestroy(); }
    @Override public void onBackPressed() {
        if (web == null) { super.onBackPressed(); return; }
        web.evaluateJavascript("window.lnBack?String(window.lnBack()):'false'", v -> { if (!"\"true\"".equals(v) && !"true".equals(v)) finish(); });
    }

    /** an event for the page: window.lnEvent(name, data) */
    void send(final String name, final String json) {
        h.post(() -> { if (web != null) web.evaluateJavascript("window.lnEvent&&window.lnEvent(" + Json.quote(name) + "," + (json == null ? "null" : json) + ")", null); });
    }
    void toast(String s) { send("toast", Json.quote(s)); }
    void open(Intent i) { h.post(() -> { try { startActivity(i); } catch (Throwable e) { toast("Could not open that screen on this phone"); } }); }

    // ---------------- the app's own files for the page ----------------
    private WebResourceResponse serve(Uri u) {
        if (!HOST.equals(u.getHost())) return null;
        String p = u.getPath() == null ? "" : u.getPath();
        try {
            if (p.startsWith("/ui/")) { String f = p.substring(4); if (f.isEmpty() || f.contains("..")) f = "index.html"; return res(mime(f), getAssets().open("ui/" + f)); }
            if (p.startsWith("/icon/")) {
                String pkg = Uri.decode(p.substring(6)); byte[] png = icons.get(pkg);
                if (png == null) { Bitmap bm = NotifService.toBitmap(getPackageManager().getApplicationIcon(pkg), 96); ByteArrayOutputStream o = new ByteArrayOutputStream(); bm.compress(Bitmap.CompressFormat.PNG, 100, o); png = o.toByteArray(); icons.put(pkg, png); }
                return res("image/png", new ByteArrayInputStream(png));
            }
            if (p.startsWith("/pic/")) { File f = Remote.cached(this, p.substring(5)); if (f != null) return res(mime(f.getName()), new FileInputStream(f)); }
            if (p.equals("/bt.png")) { File f = new File(getFilesDir(), "bt.png"); if (f.exists()) return res("image/png", new FileInputStream(f)); }
        } catch (Throwable ignored) { }
        return new WebResourceResponse("text/plain", "UTF-8", 404, "Not found", new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
    }
    private static WebResourceResponse res(String mime, InputStream in) {
        Map<String, String> hd = new HashMap<>(); hd.put("Cache-Control", "no-cache");
        return new WebResourceResponse(mime, mime.startsWith("text") || mime.contains("javascript") ? "UTF-8" : null, 200, "OK", hd, in);
    }
    private static String mime(String f) {
        String e = f.contains(".") ? f.substring(f.lastIndexOf('.') + 1).toLowerCase(Locale.US) : "";
        switch (e) { case "html": return "text/html"; case "css": return "text/css"; case "js": return "application/javascript"; case "gif": return "image/gif"; case "png": return "image/png";
            case "jpg": case "jpeg": return "image/jpeg"; case "webp": return "image/webp"; case "svg": return "image/svg+xml"; default: return "application/octet-stream"; }
    }

    // ---------------- state for the page ----------------
    boolean has(String p) { return checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED; }
    boolean a11yOn() { String s = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES); return s != null && s.toLowerCase(Locale.US).contains((getPackageName() + "/").toLowerCase(Locale.US)); }
    boolean listenerOn() { String s = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners"); return s != null && s.contains(getPackageName()); }
    boolean blockerRole() { if (Build.VERSION.SDK_INT < 29) return false; RoleManager rm = getSystemService(RoleManager.class); return rm != null && rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING); }

    /** Android 13+: is "Allow restricted settings" done for this app? allowed / restricted / unknown (an app installed from a file is locked out of
     *  Accessibility and Notification access until it is). A phone that does not know answers "unknown", never a wrong "allowed". */
    String restricted() {
        if (Build.VERSION.SDK_INT < 33) return "allowed";
        try {
            android.app.AppOpsManager am = (android.app.AppOpsManager) getSystemService(APP_OPS_SERVICE);
            int mode = am.unsafeCheckOpNoThrow("android:access_restricted_settings", android.os.Process.myUid(), getPackageName());
            return mode == android.app.AppOpsManager.MODE_ALLOWED ? "allowed" : mode == android.app.AppOpsManager.MODE_ERRORED ? "restricted" : "unknown";
        } catch (Throwable e) { return "unknown"; }
    }
    String status() {
        StringBuilder s = new StringBuilder("{");
        kv(s, "a11y", a11yOn()); kv(s, "listener", listenerOn()); kv(s, "running", IslandService.running());
        kv(s, "version", BuildConfig.VERSION_NAME); kv(s, "build", BuildConfig.VERSION_CODE); kv(s, "updCheck", Remote.lastCheck); kv(s, "updErr", Remote.lastErr); kv(s, "repo", BuildConfig.REPO); kv(s, "maker", Build.MANUFACTURER); kv(s, "sdk", Build.VERSION.SDK_INT);
        kv(s, "phone", has(Manifest.permission.READ_PHONE_STATE) && has(Manifest.permission.ANSWER_PHONE_CALLS));
        kv(s, "bt", Build.VERSION.SDK_INT < 31 || has(Manifest.permission.BLUETOOTH_CONNECT));
        kv(s, "notif", Build.VERSION.SDK_INT < 33 || has(Manifest.permission.POST_NOTIFICATIONS));
        kv(s, "battery", ((PowerManager) getSystemService(POWER_SERVICE)).isIgnoringBatteryOptimizations(getPackageName()));
        kv(s, "install", getPackageManager().canRequestPackageInstalls()); kv(s, "write", Settings.System.canWrite(this));
        kv(s, "dnd", ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).isNotificationPolicyAccessGranted()); kv(s, "blocker", blockerRole());
        kv(s, "location", has(Manifest.permission.ACCESS_COARSE_LOCATION)); kv(s, "activity", Build.VERSION.SDK_INT < 29 || has(Manifest.permission.ACTIVITY_RECOGNITION));
        kv(s, "calendar", has(Manifest.permission.READ_CALENDAR)); kv(s, "photos", has(Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_IMAGES" : Manifest.permission.READ_EXTERNAL_STORAGE));
        kv(s, "linked", NotifService.linked(this)); kv(s, "restricted", restricted());
        kv(s, "btImg", new File(getFilesDir(), "bt.png").exists()); kv(s, "splash", Remote.cached(this, Remote.SPLASH) != null); kv(s, "base", BASE);
        s.append("\"pics\":{"); boolean first = true;
        for (String f : Remote.ALL) { if (Remote.cached(this, f) == null) continue; if (!first) s.append(','); first = false; s.append(Json.quote(f)).append(':').append(Remote.stamp(f)); }
        return s.append("}}").toString();
    }
    private static void kv(StringBuilder s, String k, Object v) { s.append(Json.quote(k)).append(':').append(v instanceof String ? Json.quote((String) v) : String.valueOf(v)).append(','); }

    String battery() {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)); if (i == null) return "{}";
        BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
        int lv = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / Math.max(1, i.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        int plug = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0), st = i.getIntExtra(BatteryManager.EXTRA_STATUS, 0), hl = i.getIntExtra(BatteryManager.EXTRA_HEALTH, 0);
        StringBuilder s = new StringBuilder("{"); kv(s, "level", lv);
        kv(s, "status", st == BatteryManager.BATTERY_STATUS_CHARGING ? "Charging" : st == BatteryManager.BATTERY_STATUS_FULL ? "Full" : "On battery");
        if (Build.VERSION.SDK_INT >= 28 && plug != 0) { long ms = bm.computeChargeTimeRemaining(); if (ms > 0) kv(s, "full", "Full in " + (ms / 3600000 > 0 ? ms / 3600000 + " h " : "") + (ms / 60000 % 60) + " min"); }
        kv(s, "plugged", plug == BatteryManager.BATTERY_PLUGGED_AC ? "Charger" : plug == BatteryManager.BATTERY_PLUGGED_USB ? "USB" : plug == BatteryManager.BATTERY_PLUGGED_WIRELESS ? "Wireless" : "No");
        kv(s, "health", hl == BatteryManager.BATTERY_HEALTH_GOOD ? "Good" : hl == BatteryManager.BATTERY_HEALTH_OVERHEAT ? "Overheating" : hl == BatteryManager.BATTERY_HEALTH_DEAD ? "Dead" : hl == BatteryManager.BATTERY_HEALTH_COLD ? "Cold" : "Unknown");
        kv(s, "temp", String.format(Locale.US, "%.1f °C", i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f));
        kv(s, "voltage", i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) + " mV");
        String tech = i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY); if (tech != null) kv(s, "tech", tech);
        long now = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW); if (now != Long.MIN_VALUE && now != 0) kv(s, "current", (Math.abs(now) > 20000 ? now / 1000 : now) + " mA");
        long cc = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER); if (cc > 0 && lv > 0) kv(s, "capacity", (cc / 10 / lv) + " mAh");
        int cyc = i.getIntExtra("android.os.extra.CYCLE_COUNT", -1); if (cyc >= 0) kv(s, "cycles", String.valueOf(cyc));
        s.setLength(s.length() - 1); return s.append('}').toString();
    }

    // ---------------- actions from the page ----------------
    public final class Bridge {
        @JavascriptInterface public String get() { return P.allJson(); }
        @JavascriptInterface public void put(String k, String json) { P.putJson(k, json); IslandService.refresh(); if ("hideAll".equals(k) || "hidePkgs".equals(k)) NotifService.syncHideNow(); }
        @JavascriptInterface public String status() { return MainActivity.this.status(); }
        @JavascriptInterface public String action(String name, String arg) { return act(name, arg == null ? "" : arg); }
    }

    String act(String a, String arg) {
        switch (a) {
            case "ready":
                send("insets", insets);
                if (pendingAnim != null) { final String pa = pendingAnim; pendingAnim = null; h.postDelayed(() -> send("changeAnim", pa), 400); }
                new Thread(() -> {   // your pictures from the repo, refreshed in the background
                    for (String f : Remote.ALL) Remote.fetch(this, f);
                    long st = Remote.stamp(Remote.POPUP);
                    if (st > P.l("seenPopup") && Remote.cached(this, Remote.POPUP) != null) send("popup", "{\"stamp\":" + st + ",\"message\":" + Json.quote(Remote.message(Remote.POPUP)) + "}");
                }).start();
                h.postDelayed(() -> checkUpdate(false), 3000);   // every start looks for a new version (it was once an hour)
                return "";
            case "teach":   // the next notification from another app gets this animation: go and do the task now
                P.put("teachAnim", arg); P.put("teachUntil", System.currentTimeMillis() + 5 * 60000L); toast("Now do it: the next notification is learned");
                h.postDelayed(() -> moveTaskToBack(true), 900); return "";
            case "recent": return Feeds.recentJson();
            case "taps": return Feeds.tapsJson();
            case "recentClear": Feeds.clearRecent(); return "";
            case "teachCancel": P.put("teachAnim", ""); P.put("teachUntil", 0L); return "";
            case "restorePopups":   // pick Liquid Notch's or Dynamic Notch's saved file (Download › dynamic_island › notif_setting_dynamic_island.json)
                try { startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), 13); } catch (Throwable e) { toast("No file picker on this phone"); }
                return "";
            case "saveBackup": new Thread(() -> { try { Backup.write(this); toast("Saved in Download › Liquid Notch"); } catch (Throwable e) { toast("Could not save"); } }).start(); return "";
            case "open":
                switch (arg) {
                    case "weatherApp": {   // the phone's weather app's notification settings: turn on its weather notification so the island can read it
                        String wp = P.s("weatherAppPkg");
                        if (wp.isEmpty()) for (String c : new String[]{"com.coloros.weather2", "com.oplus.weather", "com.oplus.weather2", "net.oneplus.weather", "com.miui.weather2", "com.sec.android.daemonapp", "com.vivo.weather", "com.huawei.android.totemweather", "com.hihonor.android.totemweather", "com.motorola.timeweatherwidget", "com.asus.weathertime", "com.google.android.apps.weather"})
                            try { getPackageManager().getPackageInfo(c, 0); wp = c; break; } catch (Throwable ignored) { }
                        if (wp.isEmpty()) { toast("No weather app found: the island uses the internet"); break; }
                        Intent li = getPackageManager().getLaunchIntentForPackage(wp);   // open the weather app itself: the island reads its screen
                        if (li != null) open(li); else try { open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, wp)); } catch (Throwable e) { open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + wp))); }
                        break; }
                    case "accessibility": open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); break;
                    case "listener":
                        if (Build.VERSION.SDK_INT >= 30) open(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, new ComponentName(this, NotifService.class).flattenToString()));
                        else open(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); break;
                    case "appinfo": open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))); break;
                    case "battery": open(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName()))); break;
                    case "bgactivity": new Thread(this::openBackgroundActivity).start(); break;   // the phone's own page: Allow background activity + Allow auto launch (like Liquid Dark)
                    case "install": open(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()))); break;
                    case "write": open(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName()))); break;
                    case "dnd": open(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)); break;
                    case "blocker": h.post(this::askBlocker); break;
                }
                return "";
            case "ask": {
                String[] perms;
                switch (arg) {
                    case "phone": perms = new String[]{Manifest.permission.READ_PHONE_STATE, Manifest.permission.ANSWER_PHONE_CALLS, Manifest.permission.READ_CALL_LOG, Manifest.permission.READ_CONTACTS}; break;
                    case "bt": perms = new String[]{Manifest.permission.BLUETOOTH_CONNECT}; break;
                    case "notif": perms = new String[]{Manifest.permission.POST_NOTIFICATIONS}; break;
                    case "location": perms = new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}; break;
                    case "activity": perms = new String[]{Manifest.permission.ACTIVITY_RECOGNITION}; break;
                    case "calendar": perms = new String[]{Manifest.permission.READ_CALENDAR}; break;
                    case "photos": perms = new String[]{Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_IMAGES" : Manifest.permission.READ_EXTERNAL_STORAGE}; break;
                    default: return "";
                }
                final String[] ps = perms; h.post(() -> requestPermissions(ps, 11)); return "";
            }
            case "pollPics": {   // every second while the app is open: a picture you upload shows right away, a new version is found right away
                if (update != null && updateApk == null && !downloading.get() && System.currentTimeMillis() - failedAt > 60000) update = null;   // a failed download is tried again a minute later (it used to wait for an app restart)
                if (!checking && update == null) { checking = true; new Thread(() -> {
                    Feeds.Update u = Remote.checkUpdate(); checking = false; if (u == null) return; P.put("lastUpdateCheck", System.currentTimeMillis());
                    if (update != null && update.code == u.code) return;   // this version is already downloading or ready
                    update = u; send("update", "{\"name\":" + Json.quote(u.name) + ",\"notes\":" + Json.quote(u.notes) + "}"); download(u);
                }).start(); }
                new Thread(() -> {
                    java.util.List<String> ch = Remote.sync(this); if (ch.isEmpty()) return;
                    StringBuilder j = new StringBuilder("["); for (String f : ch) { if (j.length() > 1) j.append(','); j.append(Json.quote(f)); }
                    send("pics", j.append(']').toString());
                    long st = Remote.stamp(Remote.POPUP);
                    if (ch.contains(Remote.POPUP) && st > P.l("seenPopup") && Remote.cached(this, Remote.POPUP) != null) send("popup", "{\"stamp\":" + st + ",\"message\":" + Json.quote(Remote.message(Remote.POPUP)) + "}");
                }).start();
                return "";
            }
            case "finish": h.post(this::goHomeAndClose); return "";   // "Allow restricted settings" only shows when you open App info yourself
            case "guide": IslandService.guide(arg.isEmpty() ? null : arg); return "";   // the island tells you what to switch on while you are in Settings
            case "demo": if (!IslandService.running()) toast("Turn on the island first (Setup › Accessibility)"); else IslandService.demo(arg); return "";
            case "refetch": IslandService.refetch(); return "";
            case "pickBt": h.post(() -> { try { startActivityForResult(Intent.createChooser(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), "Bluetooth picture"), 12); } catch (Throwable e) { toast("No gallery app found"); } }); return "";
            case "removeBt": new File(getFilesDir(), "bt.png").delete(); send("resume", "{}"); return "";
            case "checkUpdate": checkUpdate(true); return "";
            case "link": h.post(this::link); return "";
            case "unhide": P.put("hideAll", false); P.put("hidePkgs", ""); NotifService.syncHideNow(); send("resume", "{}"); return "";
            case "retryUpdate": if (update != null) download(update); return "";
            case "install": h.post(this::install); return "";
            case "installAuto": h.post(() -> { if (shownNow && updateApk != null && (Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls())) install(); }); return "";   // the download finished while the app is open: open the installer by itself (no permission page by surprise; OK does that)
            case "copy": h.post(() -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Liquid Notch settings", P.export()))); return "";
            case "share": open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, P.export()), "Liquid Notch settings")); return "";
            case "restore": { int n = P.restore(arg); IslandService.refresh(); return String.valueOf(n); }
            case "resetAll": P.sp.edit().clear().apply(); IslandService.refresh(); return "";
            case "reset": P.reset(arg); IslandService.refresh(); return "";
            case "url": if (arg.startsWith("https://")) open(new Intent(Intent.ACTION_VIEW, Uri.parse(arg))); return "";
            case "appNotif": open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, arg)); return "";
            case "apps": new Thread(this::sendApps).start(); return "";
            case "battery": return battery();
            case "city": {
                final String q = arg;
                new Thread(() -> {
                    Object[] r = Feeds.geocode(Net.get(Feeds.geocodeUrl(q)));
                    if (r == null) { send("city", "{}"); return; }
                    P.put("weatherCity", q); P.put("weatherLat", String.valueOf(r[0])); P.put("weatherLon", String.valueOf(r[1])); P.put("weatherPlace", (String) r[2]); P.put("weather", true); P.put("weatherGps", false);
                    IslandService.refresh(); send("city", "{\"place\":" + Json.quote((String) r[2]) + "}");
                }).start(); return "";
            }
            case "seenPopup": try { P.put("seenPopup", Long.parseLong(arg)); } catch (Exception ignored) { } return "";
        }
        return "";
    }

    private void sendApps() {
        PackageManager pm = getPackageManager(); List<String[]> out = new ArrayList<>(); java.util.Set<String> seen = new java.util.HashSet<>();
        for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            String p = ri.activityInfo.packageName; if (!seen.add(p) || p.equals(getPackageName())) continue;
            out.add(new String[]{p, ri.loadLabel(pm).toString()});
        }
        Collections.sort(out, (x, y) -> x[1].compareToIgnoreCase(y[1]));
        StringBuilder s = new StringBuilder("[");
        for (String[] x : out) { if (s.length() > 1) s.append(','); s.append("{\"p\":").append(Json.quote(x[0])).append(",\"n\":").append(Json.quote(x[1])).append('}'); }
        send("apps", s.append(']').toString());
    }

    void askBlocker() {
        if (Build.VERSION.SDK_INT < 29) { toast("Needs Android 10 or newer"); return; }
        RoleManager rm = getSystemService(RoleManager.class);
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) { try { startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 13); } catch (Throwable e) { toast("This phone does not allow a call blocker app"); } }
        else toast("This phone does not allow a call blocker app");
    }

    // ---------------- companion link: lets Liquid Notch turn off other apps' system pop-ups (and see Android 15+ codes) ----------------
    /** Android shows "Choose a device to be managed by Liquid Notch" with nearby Wi-Fi networks; picking any one makes the link. Nothing is sent to that network. */
    @SuppressWarnings("deprecation")
    void link() {
        try {
            android.companion.CompanionDeviceManager cdm = getSystemService(android.companion.CompanionDeviceManager.class);
            if (cdm == null) { toast("This phone does not support it"); return; }
            if (!cdm.getAssociations().isEmpty()) { toast("Already linked"); send("resume", "{}"); NotifService.syncHideNow(); return; }
            android.companion.AssociationRequest req = new android.companion.AssociationRequest.Builder()
                    .addDeviceFilter(new android.companion.WifiDeviceFilter.Builder().build()).setSingleDevice(false).build();
            cdm.associate(req, new android.companion.CompanionDeviceManager.Callback() {
                @Override public void onDeviceFound(android.content.IntentSender chooser) {
                    try { startIntentSenderForResult(chooser, 14, null, 0, 0, 0); } catch (Throwable e) { toast("Could not open the device list"); }
                }
                @Override public void onFailure(CharSequence error) { toast("Turn on Wi-Fi, then try again" + (error == null ? "" : " (" + error + ")")); }
            }, null);
        } catch (Throwable e) { toast("This phone does not support it"); }
    }

    // ---------------- updates: found, downloaded by itself, then Install ----------------
    private volatile boolean checking; private volatile long failedAt;
    void checkUpdate(final boolean user) {
        if (checking) return; checking = true;
        new Thread(() -> {
            Feeds.Update u = Remote.checkUpdate(); P.put("lastUpdateCheck", System.currentTimeMillis()); checking = false;
            if (u == null) { if (user) send("noUpdate", "{}"); return; }
            update = u; send("update", "{\"name\":" + Json.quote(u.name) + ",\"notes\":" + Json.quote(u.notes) + "}");
            download(u);
        }).start();
    }
    /** one download at a time (the check every second, the hourly check and OK used to start several at once, and they broke each other's file) */
    private final java.util.concurrent.atomic.AtomicBoolean downloading = new java.util.concurrent.atomic.AtomicBoolean();
    private void download(final Feeds.Update u) {
        if (updateApk != null && update != null && update.code == u.code) { send("updateReady", "{}"); return; }
        if (!downloading.compareAndSet(false, true)) return;
        new Thread(() -> {
            try {
                final int[] last = {-1};
                File f = Remote.downloadApk(this, u, (done, total) -> { if (total > 0) { int pc = (int) Math.min(99, done * 100 / total); if (pc != last[0]) { last[0] = pc; send("updateProgress", String.valueOf(pc)); } } });
                updateApk = f; if (f == null) failedAt = System.currentTimeMillis(); send(f == null ? "updateFailed" : "updateReady", f == null ? "{\"why\":" + Json.quote(Remote.lastErr) + "}" : "{}");
            } catch (Throwable e) { updateApk = null; failedAt = System.currentTimeMillis(); send("updateFailed", "{}"); }
            finally { downloading.set(false); }
        }, "update").start();
    }
    /** OK: every check again, then Android's own installer screen (like Liquid Dark). Your settings stay. */
    private volatile boolean installing;
    private void install() {
        if (update == null) return;
        if (updateApk == null) { download(update); return; }
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) { toast("Allow Liquid Notch to install updates, then tap OK again"); open(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()))); return; }
        if (installing) return; installing = true;
        final File f = updateApk; final Feeds.Update u = update;
        new Thread(() -> {
            String err = Remote.verify(this, f, u);
            h.post(() -> {
                installing = false;
                if (err != null) { updateApk = null; f.delete(); toast("Downloading the update again (" + err + ")"); send("updateProgress", "0"); download(u); return; }
                try { Remote.install(this, f); } catch (Throwable e) { toast("Could not open the installer: " + e.getMessage()); send("updateReady", "{}"); }
            });
        }, "verify").start();
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) { super.onRequestPermissionsResult(code, p, r); IslandService.permissionsChanged(); send("resume", "{}"); }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 13 && res == RESULT_OK && data != null && data.getData() != null) {
            final Uri u = data.getData();
            new Thread(() -> {
                try (InputStream in = getContentResolver().openInputStream(u)) {
                    java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream(); byte[] buf = new byte[8192]; int r; while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
                    NotifService ns = NotifService.I; if (ns == null) { toast("Turn on Notification access first"); return; }
                    if (!NotifService.linked(this)) { toast("Link first: Setup › No double pop-ups (the Wi-Fi step)"); return; }
                    int n = ns.restoreFrom(bo.toString("UTF-8")); ns.backupLater();
                    toast(n > 0 ? "Put back " + n + " notification settings" : "Nothing to change: they are already like the file");
                } catch (Throwable e) { toast("Could not read that file"); }
            }).start();
        }
        if (req == 12 && res == RESULT_OK && data != null && data.getData() != null) {
            try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                Bitmap b = BitmapFactory.decodeStream(in); if (b == null) throw new Exception("not a picture");
                int s = Math.min(b.getWidth(), b.getHeight()); Bitmap sq = Bitmap.createBitmap(b, (b.getWidth() - s) / 2, (b.getHeight() - s) / 2, s, s);
                try (FileOutputStream o = new FileOutputStream(new File(getFilesDir(), "bt.png"))) { Bitmap.createScaledBitmap(sq, 256, 256, true).compress(Bitmap.CompressFormat.PNG, 100, o); }
                toast("Bluetooth picture saved");
            } catch (Throwable e) { toast("Could not use that picture"); }
        }
        if (req == 14) { if (res == RESULT_OK) { toast("Linked. Choose the apps below."); NotifService.syncHideNow(); } else toast("Not linked"); }
        send("resume", "{}");
    }

    // ---------------- "Allow background activity" + "Allow auto launch": the phone's own per-app power page (ported from Liquid Dark) ----------------
    /** OnePlus / OPPO / Realme (ColorOS, OxygenOS): the app's "Power consumption controls" page; other phones: Android's Battery usage page, then the maker's own page;
     *  when nothing opens directly, App info (its "Battery usage" row is that page) with a short hint. */
    private void openBackgroundActivity() {
        String pkg = getPackageName(); Uri u = Uri.parse("package:" + pkg); String via = "";
        if (oplusFamily()) { if (openOplusPage(pkg)) via = "oplus"; else if (tryStart(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, u))) via = "app-info"; }
        if (via.isEmpty()) {
            if (tryStart(new Intent("android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL", u))) via = "battery-usage";
            else if (openOemPage(pkg)) via = "oem";
            else { android.content.ComponentName f = null; try { f = powerPageScan(); } catch (Throwable ignored) { } if (f != null && bgStart(f, pkg)) via = "scan"; }
            if (via.isEmpty()) { Intent mi = new Intent(); mi.setClassName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"); mi.putExtra("package_name", pkg); mi.putExtra("package_label", "Liquid Notch"); if (tryStart(mi)) via = "miui"; }
            if (via.isEmpty() && tryStart(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, u))) via = "app-info";
        }
        if ("app-info".equals(via)) h.post(() -> android.widget.Toast.makeText(this, "Tap Battery usage, then turn on Allow background activity and Allow auto launch.", android.widget.Toast.LENGTH_LONG).show());
        if (via.isEmpty()) toast("Could not open that screen on this phone");
    }
    private boolean tryStart(Intent i) { try { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); return true; } catch (Throwable e) { return false; } }
    private static boolean oplusFamily() { String m = (Build.MANUFACTURER + " " + Build.BRAND).toLowerCase(Locale.ROOT); return m.contains("oneplus") || m.contains("oppo") || m.contains("realme"); }
    private boolean bgStart(android.content.ComponentName c, String pkg) {
        Intent i = new Intent(); i.setComponent(c); i.setData(Uri.parse("package:" + pkg));
        i.putExtra("package_name", pkg); i.putExtra("packageName", pkg); i.putExtra("pkg_name", pkg); i.putExtra("android.intent.extra.PACKAGE_NAME", pkg);
        return tryStart(i);
    }
    private volatile android.content.ComponentName oplusCache;
    private boolean openOplusPage(String pkg) {
        if (oplusCache != null && bgStart(oplusCache, pkg)) return true;
        String[][] known = {{"com.oplus.battery", "com.oplus.powermanager.fuelgaue.PowerControlActivity"}, {"com.oplus.battery", "com.oplus.powermanager.fuelgaue.PowerConsumptionActivity"}, {"com.coloros.oppoguardelf", "com.coloros.powermanager.fuelgaue.PowerConsumptionActivity"}};
        for (String[] k : known) { android.content.ComponentName c = new android.content.ComponentName(k[0], k[1]); if (bgStart(c, pkg)) { oplusCache = c; return true; } }
        android.content.ComponentName f = null; try { f = powerPageScan(); } catch (Throwable ignored) { }
        if (f != null && bgStart(f, pkg)) { oplusCache = f; return true; }
        return false;
    }
    /** an exported page of a pre-installed battery / power app that looks like the per-app power page ("power consumption", then "app battery detail") */
    @SuppressWarnings("deprecation")
    private android.content.ComponentName powerPageScan() {
        PackageManager pm = getPackageManager(); android.content.ComponentName best = null; int bestRank = 99;
        for (android.content.pm.PackageInfo pi : pm.getInstalledPackages(PackageManager.GET_ACTIVITIES)) {
            if (pi.activities == null || pi.applicationInfo == null || (pi.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0) continue;
            String pk = pi.packageName.toLowerCase(Locale.ROOT);
            if (pk.startsWith("com.android.settings") || pk.startsWith("com.google.android.settings")) continue;
            if (!(pk.contains("battery") || pk.contains("power") || pk.contains("oppoguard") || pk.contains("oplus") || pk.contains("coloros") || pk.contains("oneplus") || pk.contains("settings"))) continue;
            for (android.content.pm.ActivityInfo ai : pi.activities) {
                if (ai.name == null || !ai.exported || !ai.enabled) continue;
                String n = ai.name.toLowerCase(Locale.ROOT); if (n.contains("advancedpowerusage")) continue;
                int r = (n.contains("powerconsumption") || n.endsWith("powercontrolactivity")) ? 0 : (n.contains("appbatterydetail") || n.contains("appbatteryusage") || n.contains("appbatterymanage")) ? 1
                        : (n.contains("batterydetail") || n.contains("powerdetail") || n.contains("powerusagedetail") || (n.contains("fuelgaue") && n.contains("detail"))) ? 2 : -1;
                if (r >= 0 && r < bestRank) { bestRank = r; best = new android.content.ComponentName(ai.packageName, ai.name); }
            }
        }
        return best;
    }
    /** the phone maker's page with the background / auto-start switch (Vivo, Samsung, Huawei, Xiaomi, Asus, Tecno) */
    private boolean openOemPage(String pkg) {
        String m = (Build.MANUFACTURER + " " + Build.BRAND).toLowerCase(Locale.ROOT); java.util.List<String[]> c = new java.util.ArrayList<>();
        if (m.contains("oppo") || m.contains("realme") || m.contains("oneplus")) { c.add(new String[]{"com.oplus.battery", "com.oplus.powermanager.fuelgaue.PowerUsageModelActivity"}); c.add(new String[]{"com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"}); }
        if (m.contains("vivo") || m.contains("iqoo")) { c.add(new String[]{"com.vivo.abe", "com.vivo.applicationbehaviorengine.ui.ExcessivePowerManagerActivity"}); c.add(new String[]{"com.iqoo.powersaving", "com.iqoo.powersaving.PowerSavingManagerActivity"}); c.add(new String[]{"com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"}); }
        if (m.contains("samsung")) { c.add(new String[]{"com.samsung.android.lool", "com.samsung.android.sm.battery.ui.usage.CheckableAppListActivity"}); c.add(new String[]{"com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"}); }
        if (m.contains("huawei") || m.contains("honor")) { c.add(new String[]{"com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"}); c.add(new String[]{"com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"}); }
        if (m.contains("xiaomi") || m.contains("redmi") || m.contains("poco")) c.add(new String[]{"com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"});
        if (m.contains("asus")) c.add(new String[]{"com.asus.mobilemanager", "com.asus.mobilemanager.autostart.AutoStartActivity"});
        if (m.contains("tecno") || m.contains("infinix") || m.contains("itel")) c.add(new String[]{"com.transsion.phonemaster", "com.cyin.himgr.autostart.AutoStartActivity"});
        for (String[] x : c) { Intent i = new Intent(); i.setClassName(x[0], x[1]); i.putExtra("package_name", pkg); i.putExtra("packageName", pkg); if (tryStart(i)) return true; }
        return false;
    }

    // Accessibility step 2 ("OK"): show the HOME SCREEN first, then close. Closing alone makes Android show the previous app (e.g. YouTube) instead of home.
    void goHomeAndClose() {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(home);
        } catch (Throwable ignored) { }
        try { finishAndRemoveTask(); } catch (Throwable t) { try { moveTaskToBack(true); } catch (Throwable ignored) { } }
    }
}
