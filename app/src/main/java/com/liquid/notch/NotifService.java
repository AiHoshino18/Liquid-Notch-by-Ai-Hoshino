package com.liquid.notch;

import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.os.SystemClock;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Reads notifications (Android's notification access) and the music sessions, and turns them into island items. */
public class NotifService extends NotificationListenerService {
    static NotifService I;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Map<String, Integer> iconColors = new HashMap<>();

    static final Set<String> NAV_APPS = new HashSet<>(Arrays.asList("com.google.android.apps.maps", "com.waze", "com.here.app.maps", "net.osmand", "net.osmand.plus", "com.sygic.aura", "app.organicmaps", "com.mapswithme.maps.pro", "ru.yandex.yandexnavi", "com.tomtom.gplay.navapp", "com.google.android.apps.mapslite"));
    static final Set<String> DELIVERY_APPS = new HashSet<>(Arrays.asList("in.swiggy.android", "com.application.zomato", "com.ubercab.eats", "com.dd.doordash", "com.grofers.customerapp", "com.zeptoconsumerapp",
            "in.amazon.mShop.android.shopping", "com.amazon.mShop.android.shopping", "com.flipkart.android", "com.ubercab", "com.olacabs.customer", "com.rapido.passenger", "com.instacart.client",
            "com.grubhub.android", "com.deliveroo.orderapp", "com.global.foodpanda.android", "com.talabat", "com.bigbasket.mobileapp", "com.myntra.android", "com.meesho.supply", "com.dunzo.user", "com.bt.bms", "com.makemytrip", "com.ixigo.train.ixitrain"));
    static final Set<String> PAY_APPS = new HashSet<>(Arrays.asList("com.google.android.apps.nbu.paisa.user", "com.phonepe.app", "net.one97.paytm", "in.org.npci.upiapp", "in.amazon.mShop.android.shopping",
            "com.mobikwik_new", "com.freecharge.android", "com.sbi.upi", "com.csam.icici.bank.imobile", "com.snapwork.hdfc", "com.axis.mobile", "com.dreamplug.androidapp", "money.super.payments",
            "com.google.android.apps.walletnfcrel", "com.paypal.android.p2pmobile", "com.venmo", "com.squareup.cash", "com.google.android.apps.messaging", "com.samsung.android.messaging"));
    private final Map<String, double[]> rates = new HashMap<>();
    private final Map<String, Live> wasProgress = new HashMap<>(); private final Set<String> alerted = new HashSet<>();
    /** what each notification said last time, and messages already shown: an app re-posting the same thing (you read it on another device,
     *  your own reply was added, the app restarted) is not news, so the island does not pop up again */
    private final Map<String, String> said = lru(400); private final Set<String> seenMsgs = java.util.Collections.newSetFromMap(lru(800));
    private final Set<String> arrivedKeys = new HashSet<>();
    private static <V> Map<String, V> lru(final int max) { return new java.util.LinkedHashMap<String, V>(64, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<String, V> e) { return size() > max; } }; }
    /** "1 min left" from how fast the progress moves (empty until it can tell) */
    private String eta(String key, int prog, int max) {
        if (prog < 0 || max <= 0) return "";
        long now = SystemClock.elapsedRealtime(); double[] r = rates.get(key);
        if (r == null) { rates.put(key, new double[]{prog, now, 0}); return ""; }
        double dp = prog - r[0], dt = (now - r[1]) / 1000.0; if (dt < 0.8 || dp <= 0) return r[2] > 0 ? Feeds.left((max - prog) / r[2]) : "";
        double rate = dp / dt; r[2] = r[2] <= 0 ? rate : r[2] * 0.6 + rate * 0.4; r[0] = prog; r[1] = now;
        if (rates.size() > 40) rates.clear();
        return Feeds.left((max - prog) / r[2]);
    }
    static final Set<String> CHAT_APPS = new HashSet<>(Arrays.asList("com.instagram.android", "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger", "org.thunderdog.challegram", "com.facebook.orca", "com.snapchat.android",
            "com.discord", "com.Slack", "com.microsoft.teams", "org.thoughtcrime.securesms", "com.google.android.apps.messaging", "com.samsung.android.messaging", "com.twitter.android", "com.viber.voip", "jp.naver.line.android",
            "com.kakao.talk", "com.google.android.gm", "com.linkedin.android", "com.reddit.frontpage", "com.instagram.barcelona", "com.truecaller", "com.skype.raider"));
    static final Set<String> CLOCK_APPS = new HashSet<>(Arrays.asList("com.google.android.deskclock", "com.android.deskclock", "com.sec.android.app.clockpackage", "com.oneplus.deskclock", "com.coloros.alarmclock", "com.oplus.alarmclock", "com.huawei.deskclock", "com.miui.clock", "com.motorola.timeweatherwidget", "com.asus.deskclock"));

    @Override public void onListenerConnected() {
        I = this; P.init(this);
        MusicWatch.start(this);   // the music players (also started by the island service, so music never waits for this listener)
        try { StatusBarNotification[] all = getActiveNotifications(); if (all != null) for (StatusBarNotification s : all) handle(s, false); } catch (Throwable ignored) { }
        unread(0);
        h.postDelayed(this::syncHide, 3000);
    }

    @Override public void onListenerDisconnected() {
        if (I == this) I = null;
        if (Build.VERSION.SDK_INT >= 24) try { requestRebind(new ComponentName(this, NotifService.class)); } catch (Throwable ignored) { }
    }

    @Override public void onNotificationPosted(StatusBarNotification sbn) { try { handle(sbn, true); } catch (Throwable ignored) { } }
    @Override public void onNotificationPosted(StatusBarNotification sbn, RankingMap rm) {
        try { if (hiding(sbn.getPackageName())) hidePopups(sbn.getPackageName(), true); } catch (Throwable ignored) { }
        try {
            boolean pop = true;
            if (rm != null) { Ranking r = new Ranking();
                if (rm.getRanking(sbn.getKey(), r)) {
                    if (Build.VERSION.SDK_INT >= 26 && hiding(sbn.getPackageName()) && r.getChannel() != null) lowerNow(sbn.getPackageName(), r.getChannel());
                    android.os.Bundle bx = sbn.getNotification().extras;
                    boolean keep = isOngoingKind(sbn) || wasProgress.containsKey(sbn.getKey()) || Feeds.AI_CHAT.matcher(sbn.getPackageName()).find() && r.getImportance() > android.app.NotificationManager.IMPORTANCE_NONE || bx != null && (bx.getInt(Notification.EXTRA_PROGRESS_MAX, 0) > 0 || bx.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false));   // a quiet upload / download is still a live activity
                    if (!keep && "com.instagram.android".equals(sbn.getPackageName()) && (r.getImportance() <= android.app.NotificationManager.IMPORTANCE_MIN || !P.b("notifSilent") && r.getImportance() < android.app.NotificationManager.IMPORTANCE_DEFAULT)) Feeds.log("Instagram notification SKIPPED: its channel is silent (importance " + r.getImportance() + ")");
                    if (!keep && (r.getImportance() <= android.app.NotificationManager.IMPORTANCE_MIN || !P.b("notifSilent") && r.getImportance() < android.app.NotificationManager.IMPORTANCE_DEFAULT)) return;
                    if (!r.matchesInterruptionFilter() && P.b("notifDnd")) pop = false;   // Do Not Disturb holds it back: it waits quietly in the shade, so no pop-up here either
                } }
            handle(sbn, pop);
            unread(colorFor(sbn.getPackageName(), sbn.getNotification()));
        } catch (Throwable ignored) { }
    }
    /** clearable notifications from other apps (the camera light pulses while there are some) */
    private void unread(int color) {
        int n = 0; try { StatusBarNotification[] a = getActiveNotifications(); if (a != null) for (StatusBarNotification s : a) if (s.isClearable() && !s.getPackageName().equals(getPackageName()) && (s.getNotification().flags & Notification.FLAG_GROUP_SUMMARY) == 0) n++; } catch (Throwable ignored) { }
        IslandService.unreadChanged(n, color);
    }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        unread(0);
        String k = sbn.getKey();
        if (recKeys.remove(k) && recKeys.isEmpty()) IslandService.screenRec(true, false);   // recording stopped
        IslandService.removeKey("n:" + k); IslandService.removeKey("t:" + k); IslandService.removeKey("p:" + k); IslandService.removeKey("a:" + k);
        IslandService.codeGone(k); wasProgress.remove(k); alerted.remove(k); rates.remove(k); said.remove(k); arrivedKeys.remove(k);
        IslandService.callNotif(sbn, false);
    }

    private final java.util.Set<String> recKeys = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private boolean isOngoingKind(StatusBarNotification s) {
        Notification n = s.getNotification(); String cat = n.category;
        return Notification.CATEGORY_CALL.equals(cat) || Notification.CATEGORY_ALARM.equals(cat) || NAV_APPS.contains(s.getPackageName()) || (n.flags & Notification.FLAG_ONGOING_EVENT) != 0;
    }

    // ---------------- classify a notification ----------------
    static final java.util.regex.Pattern SMS_PKG = java.util.regex.Pattern.compile("messaging|\\bmms\\b|\\.mms|sms|android\\.messages|truecaller");
    void handle(StatusBarNotification s, boolean fresh) {
        if (SMS_PKG.matcher(s.getPackageName()).find()) { android.os.Bundle bx = s.getNotification().extras; Feeds.log("SMS notification arrived from " + s.getPackageName() + ": \"" + bx.getCharSequence(Notification.EXTRA_TITLE) + "\" / \"" + bx.getCharSequence(Notification.EXTRA_TEXT) + "\" category=" + s.getNotification().category + " channel=" + s.getNotification().getChannelId() + " group summary=" + ((s.getNotification().flags & Notification.FLAG_GROUP_SUMMARY) != 0) + " messages=" + (bx.getParcelableArray(Notification.EXTRA_MESSAGES) == null ? 0 : bx.getParcelableArray(Notification.EXTRA_MESSAGES).length) + " fresh=" + fresh); }
        if (Feeds.AI_CHAT.matcher(s.getPackageName()).find()) Feeds.log("AI chat notification arrived from " + s.getPackageName() + ": \"" + s.getNotification().extras.getCharSequence(Notification.EXTRA_TITLE) + "\" / \"" + s.getNotification().extras.getCharSequence(Notification.EXTRA_TEXT) + "\" category=" + s.getNotification().category + " channel=" + s.getNotification().getChannelId() + " messages=" + (s.getNotification().extras.getParcelableArray(Notification.EXTRA_MESSAGES) != null) + " fresh=" + fresh);
        if ("com.instagram.android".equals(s.getPackageName())) Feeds.log("Instagram notification arrived: " + s.getNotification().extras.getCharSequence(Notification.EXTRA_TITLE) + " / " + s.getNotification().extras.getCharSequence(Notification.EXTRA_TEXT) + " progress " + s.getNotification().extras.getInt(Notification.EXTRA_PROGRESS) + "/" + s.getNotification().extras.getInt(Notification.EXTRA_PROGRESS_MAX) + " fresh=" + fresh);
        P.init(this);
        String pkg = s.getPackageName(); if (pkg.equals(getPackageName())) return;
        Notification n = s.getNotification(); Bundle x = n.extras; if (x == null) x = new Bundle();
        String tpl = x.getString(Notification.EXTRA_TEMPLATE, "");
        boolean ongoing = (n.flags & Notification.FLAG_ONGOING_EVENT) != 0 || (n.flags & Notification.FLAG_FOREGROUND_SERVICE) != 0;
        if (tpl.contains("MediaStyle") || x.containsKey(Notification.EXTRA_MEDIA_SESSION)) return;   // music: from the media session
        String title = cs(x.getCharSequence(Notification.EXTRA_TITLE)), text = cs(x.getCharSequence(Notification.EXTRA_BIG_TEXT));
        if (text.isEmpty()) text = cs(x.getCharSequence(Notification.EXTRA_TEXT));
        if (title.isEmpty()) title = cs(x.getCharSequence(Notification.EXTRA_TITLE_BIG));
        if (text.isEmpty()) { CharSequence[] lines = x.getCharSequenceArray(Notification.EXTRA_TEXT_LINES); if (lines != null && lines.length > 0) text = cs(lines[lines.length - 1]); }
        if (text.isEmpty()) text = cs(x.getCharSequence(Notification.EXTRA_SUMMARY_TEXT));
        if (text.isEmpty()) text = cs(x.getCharSequence(Notification.EXTRA_SUB_TEXT));
        if (text.isEmpty() && n.tickerText != null) text = cs(n.tickerText);
        if (title.isEmpty() && !text.isEmpty()) title = label(pkg);
        String chan = "";   // the notification's own channel ("Posting…", "Downloads", "Incoming calls"): what kind of notification it is
        if (Build.VERSION.SDK_INT >= 26) { CharSequence cname = null; try { Ranking r = new Ranking(); if (getCurrentRanking().getRanking(s.getKey(), r) && r.getChannel() != null) cname = r.getChannel().getName(); } catch (Throwable ignored) { } chan = Feeds.chan(n.getChannelId(), cname); }
        String teach = fresh ? Feeds.teaching() : "";
        if (!teach.isEmpty() && !pkg.equals("android") && !pkg.equals("com.android.systemui") && !(title.isEmpty() && text.isEmpty())) learn(pkg, chan, title, text, teach);
        if (Feeds.WEATHER_APP.matcher(pkg).find() || pkg.equals("com.google.android.googlequicksearchbox") && chan.matches("^7[12]\\|.*")) {   // your phone's own weather app: its notification is the weather
            Feeds.Weather w = Feeds.weatherFromText(title, text); if (w != null) IslandService.phoneWeather(w, pkg);
        }
        String lc = (title + " " + text).toLowerCase();

        if (Notification.CATEGORY_CALL.equals(n.category) || tpl.contains("CallStyle")) {
            boolean live = tpl.contains("CallStyle") || n.fullScreenIntent != null || (n.flags & Notification.FLAG_ONGOING_EVENT) != 0 || (n.flags & Notification.FLAG_FOREGROUND_SERVICE) != 0;
            if (live && !lc.matches("(?s).*\\bmissed\\b.*")) { if (P.b("call")) IslandService.callNotif(s, true); return; }
            // a "Missed call" notice: an ordinary notification below
        }

        boolean firing = n.fullScreenIntent != null || Notification.CATEGORY_ALARM.equals(n.category) && ongoing && !lc.matches("(?s).*\\b(upcoming|snooz\\w*|missed|skipped|dismissed)\\b.*");
        if (P.b("timers") && CLOCK_APPS.contains(pkg) && firing) {   // a ringing alarm or timer, not "Upcoming alarm" / "Snoozing" / "Missed alarm"
            Live l = base("a:" + s.getKey(), Live.ALARM, s, title.isEmpty() ? "Alarm" : title, text); l.ringing = true; l.glyph = "⏰"; post(l); return;
        }
        boolean chrono = x.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false);
        boolean record = ongoing && lc.contains("record") && !lc.matches("(?s).*\\b(saved|stopped|finished|ready to share|tap to view)\\b.*") && (pkg.contains("systemui") || pkg.contains("record") || pkg.contains("capture") || pkg.equals("android"));
        if (record && Feeds.screenRecorder(pkg, lc)) {   // the screen recorder's own notice: the island's steady red dot (one item, however many ways we learn it)
            recKeys.add(s.getKey()); IslandService.screenRec(true, true); return;
        }
        if (record && P.b("alerts") && P.b("aRecord")) {
            Live l = base("t:" + s.getKey(), Live.TIMER, s, "Recording", text); l.glyph = "lv:rec"; l.chrono = true; l.chronoBase = base(n.when > 0 ? n.when : System.currentTimeMillis()); l.color = Ui.RED; post(l); return;
        }
        if (P.b("timers") && chrono && (ongoing || CLOCK_APPS.contains(pkg))) {
            Live l = base("t:" + s.getKey(), Live.TIMER, s, title, text); l.chrono = true; l.chronoBase = base(n.when);
            if (Build.VERSION.SDK_INT >= 24) l.countDown = x.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN, false);
            post(l); return;
        }
        if (NAV_APPS.contains(pkg) && fresh && lc.matches("(?s).*\\b(you('ve| have) arrived|arrived at|destination reached|you've reached|you have reached)\\b.*") && arrivedKeys.add(s.getKey())) IslandService.arrived(title.isEmpty() ? "You have arrived" : title);
        if (NAV_APPS.contains(pkg) && ongoing) { if (P.b("track") && P.b("nav")) { Live l = base("p:" + s.getKey(), Live.NAV, s, title, text); l.anim = Feeds.anim(pkg, null, title, text); if (!l.anim.matches("map|turn_left|turn_right|straight|u_turn|roundabout|compass|parking|fuel|ev_station")) l.anim = "map"; /* driving: the route and its turns, never a "time to leave" */ post(l); } return; }
        int max = x.getInt(Notification.EXTRA_PROGRESS_MAX, 0), prog = x.getInt(Notification.EXTRA_PROGRESS, 0); boolean indet = x.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false);
        boolean delivery = DELIVERY_APPS.contains(pkg), progressStyle = tpl.contains("ProgressStyle");
        // torrent apps: "Downloading: 1 Seeding: 0" and no bar. It stays as a download (its % from the app's own screen) until the app says none is downloading
        if (Feeds.TORRENT.matcher(pkg).find() && max <= 0 && !delivery) {
            int act = Feeds.torrentActive(lc);
            if (act == 0) {
                Live was = wasProgress.remove(s.getKey());
                if (was != null) {
                    IslandService.removeKey("p:" + s.getKey()); Feeds.torrentGone(pkg);
                    java.util.regex.Matcher sd = java.util.regex.Pattern.compile("seeding\\s*:?\\s*(\\d+)").matcher(lc);
                    if (P.b("track") && (sd.find() && Integer.parseInt(sd.group(1)) > 0 || lc.contains("complete"))) { Live dn = base("n:" + s.getKey(), Live.NOTIF, s, "Download complete", label(pkg)); dn.glyph = "done"; dn.anim = "download"; dn.until = System.currentTimeMillis() + 6000; post(dn); }
                }
                return;
            }
            if (act > 0 && P.b("track") && P.b("downloads")) {
                Live l = base("p:" + s.getKey(), Live.PROGRESS, s, title, text); l.chan = chan; l.extra = "down"; l.anim = "download"; Feeds.torrentFill(l, label(pkg)); l.stalled = Feeds.stalled(lc);
                wasProgress.put(s.getKey(), l); Feeds.saw(pkg, label(pkg), chan, title, text, l.anim, true); post(l); IslandService.torrentTick(); return;
            }
        }
        boolean transferChan = chan.matches("(?s).*(download|upload|posting|sending|backup|sync|transfer).*");
        boolean barRunning = max > 0 && prog < max && !indet;   // a bar that is not full yet: still going, whatever its words say ("Downloaded 45 MB of 100 MB")
        boolean doneWords = !barRunning && lc.matches("(?s).*\\b(complete|completed|done|finished|failed|saved|posted|shared|uploaded|downloaded)\\b.*");
        if ((ongoing || barRunning || transferChan && !doneWords) && (max > 0 || indet || progressStyle || delivery)) {
            if (P.b("track") && (delivery || progressStyle || P.b("downloads"))) {
                Live l = base("p:" + s.getKey(), Live.PROGRESS, s, title, text); l.chan = chan; l.max = max; l.progress = indet ? -1 : prog; if (max <= 0) { l.max = 0; l.progress = -1; }
                if (P.b("fTransfer") && !delivery) l.extra = Feeds.direction(lc);
                if (Feeds.WATCH_TAPS.matcher(pkg).find()) Feeds.fromScreen(pkg);   // no tap noticed: the screen you shared from decides
                l.anim = Feeds.progressAnim(pkg, chan, title, text);
                if (Feeds.WATCH_TAPS.matcher(pkg).find() || Feeds.AI_CHAT.matcher(pkg).find() || SMS_PKG.matcher(pkg).find()) Feeds.log("upload/download " + pkg + " chan=" + chan + " \"" + title + "\" \"" + text + "\" " + prog + "/" + max + " last tap hint=" + Feeds.hint(pkg) + " -> " + l.anim);
                l.stalled = Feeds.stalled(lc);   // paused, waiting for the network: the animation goes grey
                Live before0 = wasProgress.get(s.getKey());   // what it is stays for the whole upload / download: no switching between kinds (no flicker)
                if (before0 != null && Feeds.learned(pkg, chan, title, text).isEmpty() && !l.anim.equals(Feeds.hint(pkg)) && !Feeds.GENERIC.contains(before0.anim) && (Feeds.GENERIC.contains(l.anim) || !"ig_post".equals(before0.anim))) l.anim = before0.anim;   // only a plain "post" may still turn out to be a story or close friends   // the story / reel / Snap / file that is moving, its own colours fill in as it goes
                l.sub = eta(s.getKey(), l.progress, l.max); if (l.sub.isEmpty()) l.sub = label(l.pkg);
                wasProgress.put(s.getKey(), l); Feeds.saw(pkg, label(pkg), chan, title, text, l.anim, true); post(l);
            }
            return;
        }
        Live done = wasProgress.remove(s.getKey()); if (done != null) Feeds.hintDone(pkg);   // the "shared" notification that follows still needs it
        if (done != null) {
            IslandService.removeKey("p:" + s.getKey()); rates.remove(s.getKey());
            boolean complete = max <= 0 || prog >= max;
            if (!ongoing && fresh && complete && P.b("fTransfer") && !DELIVERY_APPS.contains(pkg) && !lc.matches("(?s).*\\b(fail(ed|ure)?|error|cancel(l)?ed|paused|couldn.t|can.t|unable|unsuccessful|waiting|queued|pending|stopped|interrupted|retry(ing)?|no connection|offline)\\b.*")) {
                Live f = base("n:" + s.getKey(), Live.NOTIF, s, title.isEmpty() ? done.title : title, text.isEmpty() ? done.title : text);
                f.sub = "up".equals(done.extra) ? "Upload complete" : "down".equals(done.extra) ? "Download complete" : "Done"; f.glyph = "done"; f.color = Ui.GREEN; f.anim = done.anim;
                f.until = System.currentTimeMillis() + 4000; alerted.add(s.getKey()); IslandService.notify(f); return;
            }
        }
        if (ongoing && !P.b("notifOngoing")) return;
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0 && hasChildren(s)) return;
        // chats: the newest message and who sent it
        Parcelable[] msgs = x.getParcelableArray(Notification.EXTRA_MESSAGES);
        String body = null, who = "", conv = cs(x.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)); long mts = 0; boolean news;
        String before = said.get(s.getKey());
        if (msgs != null && msgs.length > 0 && msgs[msgs.length - 1] instanceof Bundle) {
            Bundle m = (Bundle) msgs[msgs.length - 1]; String mt = cs(m.getCharSequence("text")); who = cs(m.getCharSequence("sender")); mts = m.getLong("time", 0);
            // Android 9+: the sender is a Person. A contact with no saved name (a plain number, a business) can have a Person whose name is empty: it is still SOMEONE ELSE,
            // not you (only a message with no sender at all is yours). It used to be taken for your own reply, so every message after the first one stayed quiet.
            Object person = null; try { person = m.get("sender_person"); } catch (Throwable ignored) { }
            if (who.isEmpty() && person != null) { try { Object pn = person.getClass().getMethod("getName").invoke(person); if (pn != null) who = pn.toString(); } catch (Throwable ignored) { } if (who.isEmpty()) who = !conv.isEmpty() ? conv : title; if (who.isEmpty()) who = "Someone"; }
            for (int i = 0; i < msgs.length - 1; i++) if (msgs[i] instanceof Bundle) { Bundle o = (Bundle) msgs[i]; seenMsgs.add(pkg + "|" + cs(o.getCharSequence("sender")) + "|" + o.getLong("time", 0) + "|" + cs(o.getCharSequence("text"))); }
            String self = cs(x.getCharSequence(Notification.EXTRA_SELF_DISPLAY_NAME));
            boolean mine = !who.isEmpty() && who.equals(self) || who.isEmpty() && person == null && before != null;   // your own reply added to the conversation (your own name, or no sender at all)
            boolean fresh1 = seenMsgs.add(pkg + "|" + who + "|" + mts + "|" + mt);              // false: this message was shown before (an older one came back to the top, or a re-post)
            news = fresh1 && !mine;
            said.put(s.getKey(), who + "|" + mts + "|" + mt);
            if (!mt.isEmpty()) { body = mt; text = mt; if (!conv.isEmpty()) { title = conv; if (!who.isEmpty()) text = who + ": " + mt; } else if (!who.isEmpty()) title = who; }
        } else {
            String sig = title + "|" + text + (ongoing || (n.flags & Notification.FLAG_ONLY_ALERT_ONCE) != 0 ? "" : "|" + n.when); said.put(s.getKey(), sig);
            CharSequence[] hist = x.getCharSequenceArray(Notification.EXTRA_REMOTE_INPUT_HISTORY);
            boolean replied = hist != null && hist.length > 0 && hist[0] != null && before != null && (before.startsWith(title + "|" + text) || cs(hist[0]).trim().equals(text.trim()));   // Android added your reply to it (same message, or the text IS your reply). A NEW message from them after you once replied is news: some apps keep the reply history on every later post, and those messages used to stay quiet
            news = !sig.equals(before) && !replied;
            if (Notification.CATEGORY_MESSAGE.equals(n.category) && !text.isEmpty()) { body = text; who = title; }
            String[] ai = Feeds.aiChat(pkg, title, text);   // HiWaifu, Moescape…: a character's message in a plain notification
            if (ai != null) { who = ai[0]; conv = ai[1]; body = ai[2]; if (!conv.isEmpty()) { title = conv; text = who + ": " + body; } else if (!who.isEmpty()) { title = who; text = body; } }
        }
        if (!fresh || !P.b("notif") || P.inSet("notifBlock", pkg)) return;
        boolean silentApp = (n.flags & Notification.FLAG_GROUP_SUMMARY) == 0 && "silent".equals(n.getGroup()) && n.getGroupAlertBehavior() == Notification.GROUP_ALERT_SUMMARY;   // the app posted it silently
        boolean quiet = ((n.flags & Notification.FLAG_ONLY_ALERT_ONCE) != 0 || ongoing) && alerted.contains(s.getKey()) || P.b("notifDedupe") && !news || silentApp;
        if (SMS_PKG.matcher(pkg).find()) Feeds.log("SMS from \"" + who + "\": new=" + news + " quiet=" + quiet + (quiet ? " (shown before, or your own reply)" : ""));
        alerted.add(s.getKey()); if (alerted.size() > 300) alerted.clear();
        if (title.isEmpty() && text.isEmpty()) return;

        Live l = base("n:" + s.getKey(), Live.NOTIF, s, title, text); l.chan = chan;
        Object pic = x.getParcelable(Notification.EXTRA_PICTURE); if (pic instanceof Bitmap) l.art = pic;
        boolean convo = body != null && (msgs != null && msgs.length > 0 || Notification.CATEGORY_MESSAGE.equals(n.category) || Feeds.AI_CHAT.matcher(pkg).find());
        if (!convo && Feeds.WATCH_TAPS.matcher(pkg).find() && lc.matches("(?s).*\\b(upload\\w*|shar(ing|ed)|post(ing|ed)|sending|sent|backed up|backing up)\\b.*")) Feeds.fromScreen(pkg);   // only your own upload / share
        l.anim = Feeds.anim(pkg, chan, n.category, title, text, convo ? body : null, who, conv);   // the live-activity animation for what happened (a story reply, a delivery, a voice message); a friend's own words never pick it
        if (Feeds.WATCH_TAPS.matcher(pkg).find()) Feeds.log("notification " + pkg + " chan=" + chan + " \"" + title + "\" \"" + text + "\" last tap hint=" + Feeds.hint(pkg) + " -> " + l.anim);
        if (!quiet) Feeds.saw(pkg, label(pkg), chan, title, text, l.anim, false);
        boolean chat = Notification.CATEGORY_MESSAGE.equals(n.category) || (msgs != null && msgs.length > 0) || tpl.contains("Messaging") || CHAT_APPS.contains(pkg) || Feeds.AI_CHAT.matcher(pkg).find();
        if (chat) { l.glyph = "chat"; try { if (n.getLargeIcon() != null) l.badge = appIcon(pkg); } catch (Throwable ignored) { } }
        else if (Notification.CATEGORY_EMAIL.equals(n.category)) l.glyph = "mail";
        else if (pkg.equals("android") || pkg.equals("com.android.systemui") || Notification.CATEGORY_SYSTEM.equals(n.category) || Notification.CATEGORY_STATUS.equals(n.category)) l.glyph = "system";
        if (quiet) { if (IslandService.showing(l.key)) { l.until = System.currentTimeMillis() + 1000L * Math.max(2, P.i("notifSec")); post(l); } return; }   // nothing new: refresh what shows, no pop-up
        if (P.b("fOtp")) {
            String code = Feeds.otp(title + " " + text);
            if (!code.isEmpty()) { l.extra = code; l.glyph = "otp"; IslandService.showCode(l); return; }
            if (Feeds.hidden(text) || Feeds.hidden(title)) { l.glyph = "otp"; IslandService.hiddenCode(l); return; }
        }
        if (l.extra.isEmpty() && P.b("fPay")) { String amt = Feeds.payment(title + " " + text, PAY_APPS.contains(pkg)); if (!amt.isEmpty()) { l.extra = amt; l.glyph = "pay"; l.color = amt.startsWith("+") ? Ui.GREEN : Ui.RED; } }
        if (lc.contains("screenshot") && (pkg.contains("systemui") || pkg.contains("capture") || pkg.contains("screenshot"))) { if (!P.b("fShot")) return; IslandService.shotSeen = System.currentTimeMillis(); l.glyph = "shot"; l.title = "Screenshot saved"; }
        l.until = System.currentTimeMillis() + 1000L * Math.max(2, P.i("notifSec"));
        IslandService.notify(l);
    }

    private Live base(String key, int type, StatusBarNotification s, String title, String text) {
        Live l = new Live(key, type); Notification n = s.getNotification();
        l.pkg = s.getPackageName(); l.title = title; l.text = text; l.posted = s.getPostTime(); l.payload = s; l.ongoing = (n.flags & Notification.FLAG_ONGOING_EVENT) != 0;
        l.sub = label(l.pkg);
        Drawable big = null;
        try { Icon li = n.getLargeIcon(); if (li != null) big = li.loadDrawable(this); } catch (Throwable ignored) { }
        l.icon = big != null ? big : appIcon(l.pkg);
        l.color = colorFor(l.pkg, n);
        return l;
    }
    private static long base(long when) { return SystemClock.elapsedRealtime() + (when - System.currentTimeMillis()); }
    private static void post(Live l) { IslandService.postLive(l); }
    static String cs(CharSequence c) { return c == null ? "" : c.toString().trim(); }

    String label(String pkg) { try { PackageManager pm = getPackageManager(); ApplicationInfo ai = pm.getApplicationInfo(pkg, 0); return pm.getApplicationLabel(ai).toString(); } catch (Throwable e) { return ""; } }
    Drawable appIcon(String pkg) { try { return getPackageManager().getApplicationIcon(pkg); } catch (Throwable e) { return null; } }

    /** island colour for an app: your own colour for it, or (auto colour) the colour of its icon */
    int colorFor(String pkg, Notification n) {
        int own = P.appColor(pkg); if (own != 0) return own;
        if (!P.b("autoColor")) return 0;
        Integer c = iconColors.get(pkg);
        if (c == null) { c = dominant(toBitmap(appIcon(pkg), 24)); iconColors.put(pkg, c); }
        if (c == 0 && n != null && n.color != 0 && n.color != Notification.COLOR_DEFAULT) c = n.color | 0xFF000000;
        return c;
    }

    static Bitmap toBitmap(Drawable d, int size) {
        if (d == null) return null;
        try {
            if (d instanceof BitmapDrawable && ((BitmapDrawable) d).getBitmap() != null) return Bitmap.createScaledBitmap(((BitmapDrawable) d).getBitmap(), size, size, true);
            Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b); d.setBounds(0, 0, size, size); d.draw(c); return b;
        } catch (Throwable e) { return null; }
    }
    /** the most colourful common colour of a small picture (0 = none) */
    static int dominant(Bitmap b) {
        if (b == null) return 0;
        long r = 0, g = 0, bl = 0, n = 0; float[] hsv = new float[3];
        for (int y = 0; y < b.getHeight(); y += 2) for (int x = 0; x < b.getWidth(); x += 2) {
            int p = b.getPixel(x, y); if (Color.alpha(p) < 200) continue; Color.colorToHSV(p, hsv);
            if (hsv[1] < 0.25f || hsv[2] < 0.25f) continue; r += Color.red(p); g += Color.green(p); bl += Color.blue(p); n++;
        }
        if (n == 0) return 0;
        int c = Color.rgb((int) (r / n), (int) (g / n), (int) (bl / n)); Color.colorToHSV(c, hsv); hsv[1] = Math.min(1f, hsv[1] * 1.25f); hsv[2] = Math.max(0.75f, hsv[2]);
        return Color.HSVToColor(hsv);
    }

    /** Teach an animation: this notification (its app, its kind = channel, the button you just tapped there) gets the animation you chose. The rule is kept; you can make it stricter or delete it in Features › Teach an animation. */
    void learn(String pkg, String chan, String title, String text, String anim) {
        try {
            org.json.JSONArray r; try { r = new org.json.JSONArray(P.s("learned")); } catch (Throwable e) { r = new org.json.JSONArray(); }
            String cid = Feeds.chanId(chan), tap = Feeds.lastTap(pkg); org.json.JSONArray keep = new org.json.JSONArray();   // taught the same thing again: the new one replaces it
            for (int i = 0; i < r.length(); i++) { org.json.JSONObject x = r.optJSONObject(i); if (x != null && pkg.equals(x.optString("p")) && cid.equals(x.optString("c")) && (Feeds.hint(pkg).isEmpty() ? "" : tap).equals(x.optString("t")) && (x.optJSONArray("w") == null || x.optJSONArray("w").length() == 0)) continue; if (x != null) keep.put(x); }
            r = keep;
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("p", pkg).put("n", label(pkg)).put("c", Feeds.chanId(chan)).put("cn", chan.contains("|") ? chan.substring(chan.indexOf('|') + 1) : "").put("t", Feeds.hint(pkg).isEmpty() ? "" : tap).put("t0", tap).put("w", new org.json.JSONArray()).put("a", anim)
             .put("ex", (title + " · " + text).length() > 140 ? (title + " · " + text).substring(0, 140) : title + " · " + text).put("at", System.currentTimeMillis());
            r.put(o); P.put("learned", r.toString()); P.put("teachAnim", ""); P.put("teachUntil", 0L);
            Live ok = new Live("taught", Live.NOTIF); ok.pkg = pkg; ok.title = "Learned ✓"; ok.text = label(pkg) + ": " + (title.isEmpty() ? text : title); ok.anim = anim; ok.color = Ui.GREEN; ok.until = System.currentTimeMillis() + 4500;
            IslandService.notify(ok);
        } catch (Throwable ignored) { }
    }
    /** another notification of the same group is showing (then this summary only repeats them) */
    private boolean hasChildren(StatusBarNotification sum) {
        String g = sum.getNotification().getGroup(); if (g == null) return false;
        try { for (StatusBarNotification o : getActiveNotifications()) if (o != sum && sum.getPackageName().equals(o.getPackageName()) && g.equals(o.getNotification().getGroup()) && (o.getNotification().flags & Notification.FLAG_GROUP_SUMMARY) == 0) return true; } catch (Throwable ignored) { }
        return false;
    }

    // ---------------- no double pop-ups ----------------
    // With the companion link (Setup › No double pop-ups) a notification listener may change other apps' notification channels.
    // For the apps you choose, channels that pop up over the screen become "sound, no pop-up": the notification still arrives
    // (sound, vibration, shade, lock screen) but only the island shows it. The old setting is kept and put back when you turn it off.
    static final Set<String> NEVER_HIDE = new HashSet<>(Arrays.asList("com.android.dialer", "com.google.android.dialer", "com.samsung.android.dialer", "com.android.server.telecom", "com.android.phone", "android", "com.android.systemui"));
    static boolean hiding(String pkg) { return pkg != null && !NEVER_HIDE.contains(pkg) && !CLOCK_APPS.contains(pkg) && (P.b("hideAll") || P.inSet("hidePkgs", pkg)); }
    private static final Set<String> checked = new HashSet<>();
    /** this channel just popped up: make it "sound, no pop-up" now (only the island shows it), keeping the old setting to put back */
    void lowerNow(String pkg, android.app.NotificationChannel ch) {
        if (Build.VERSION.SDK_INT < 26 || ch == null || ch.getImportance() < android.app.NotificationManager.IMPORTANCE_HIGH) return;
        String id = ch.getId() == null ? "" : ch.getId().toLowerCase(java.util.Locale.US), name = ch.getName() == null ? "" : ch.getName().toString().toLowerCase(java.util.Locale.US);
        if (id.contains("call") || id.contains("ring") || id.contains("alarm") || id.contains("voip") || name.contains("call") || name.contains("alarm")) return;
        try {
            String k = "hc:" + pkg + ":" + ch.getId();
            P.sp.edit().putInt(k, ch.getImportance()).putString("hn:" + pkg + ":" + ch.getId(), ch.getName() == null ? "" : ch.getName().toString()).apply();
            ch.setImportance(android.app.NotificationManager.IMPORTANCE_DEFAULT); updateNotificationChannel(pkg, android.os.Process.myUserHandle(), ch);
            backupLater();
        } catch (Throwable ignored) { }
    }
    private final Runnable backup = () -> { try { Backup.write(this); } catch (Throwable ignored) { } };
    void backupLater() { h.removeCallbacks(backup); h.postDelayed(backup, 3000); }
    /** put pop-ups back from a saved file: Liquid Notch's own backup, or Dynamic Notch's notif_setting_dynamic_island.json */
    int restoreFrom(String json) {
        int n = 0;
        if (Build.VERSION.SDK_INT < 26) return 0;
        try {
            org.json.JSONObject o = new org.json.JSONObject(json); android.os.UserHandle me = android.os.Process.myUserHandle();
            for (java.util.Iterator<String> it = o.keys(); it.hasNext(); ) {
                String key = it.next(); Object v = o.get(key);
                org.json.JSONObject a = v instanceof String ? new org.json.JSONObject((String) v) : (org.json.JSONObject) v;
                String pkg = a.optString("packageName", key.replace("_appValue", ""));
                org.json.JSONArray ids = a.optJSONArray("channelsId"), imps = a.optJSONArray("importance"); if (ids == null || imps == null) continue;
                java.util.Map<String, Integer> want = new HashMap<>(); for (int i = 0; i < ids.length() && i < imps.length(); i++) want.put(ids.getString(i), imps.getInt(i));
                try {
                    for (android.app.NotificationChannel ch : getNotificationChannels(pkg, me)) {
                        Integer w = want.get(ch.getId()); if (w == null || w == ch.getImportance()) continue;
                        ch.setImportance(w); updateNotificationChannel(pkg, me, ch); P.sp.edit().remove("hc:" + pkg + ":" + ch.getId()).remove("hn:" + pkg + ":" + ch.getId()).apply(); n++;
                    }
                } catch (Throwable ignored) { }
            }
        } catch (Throwable ignored) { }
        return n;
    }
    void hidePopups(String pkg, boolean hide) {
        if (Build.VERSION.SDK_INT < 26 || pkg == null || pkg.equals(getPackageName())) return;
        if (hide && !checked.add(pkg + "@" + (System.currentTimeMillis() / 600000))) return;   // look again at most every 10 minutes (new channels)
        try {
            android.os.UserHandle me = android.os.Process.myUserHandle();
            for (android.app.NotificationChannel ch : getNotificationChannels(pkg, me)) {
                String id = ch.getId() == null ? "" : ch.getId().toLowerCase(java.util.Locale.US), name = ch.getName() == null ? "" : ch.getName().toString().toLowerCase(java.util.Locale.US);
                if (id.contains("call") || id.contains("ring") || id.contains("alarm") || name.contains("call") || name.contains("alarm")) continue;   // calls and alarms keep their full-screen pop-up
                String k = "hc:" + pkg + ":" + ch.getId();
                if (hide && ch.getImportance() >= android.app.NotificationManager.IMPORTANCE_HIGH) {
                    P.sp.edit().putInt(k, ch.getImportance()).putString("hn:" + pkg + ":" + ch.getId(), ch.getName() == null ? "" : ch.getName().toString()).apply(); ch.setImportance(android.app.NotificationManager.IMPORTANCE_DEFAULT); updateNotificationChannel(pkg, me, ch); backupLater();
                } else if (!hide && P.sp.contains(k)) {
                    ch.setImportance(P.sp.getInt(k, android.app.NotificationManager.IMPORTANCE_HIGH)); updateNotificationChannel(pkg, me, ch); P.sp.edit().remove(k).remove("hn:" + pkg + ":" + ch.getId()).apply(); backupLater();
                }
            }
        } catch (Throwable ignored) { }   // no companion link yet: nothing changes
    }
    /** after you change the list: hide for chosen apps, put back the others */
    void syncHide() {
        checked.clear();
        java.util.Set<String> was = new HashSet<>();
        for (String k : P.sp.getAll().keySet()) if (k.startsWith("hc:")) { String rest = k.substring(3); int i = rest.indexOf(':'); if (i > 0) was.add(rest.substring(0, i)); }
        for (String pkg : was) if (!hiding(pkg)) hidePopups(pkg, false);
        if (!P.b("hideAll")) for (String pkg : P.set("hidePkgs")) hidePopups(pkg, true);
        else new Thread(() -> { try { for (ApplicationInfo ai : getPackageManager().getInstalledApplications(0)) if (hiding(ai.packageName)) hidePopups(ai.packageName, true); } catch (Throwable ignored) { } }, "hide-all").start();
    }
    static void syncHideNow() { if (I != null) I.h.post(I::syncHide); }
    static boolean linked(android.content.Context c) {
        try { android.companion.CompanionDeviceManager cdm = c.getSystemService(android.companion.CompanionDeviceManager.class); return cdm != null && !cdm.getAssociations().isEmpty(); } catch (Throwable e) { return false; }
    }
}
