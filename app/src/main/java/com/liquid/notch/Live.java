package com.liquid.notch;

/** One thing the island can show. Plain Java (icons and payloads are kept as Object) so the choosing logic is tested off the phone. */
final class Live {
    // types, also the default priority order: a smaller number wins the island
    static final int CALL = 0, ALARM = 1, VOLUME = 2, QUICK = 3, UNLOCK = 4, CHARGE = 5, NOTIF = 6, ALERT = 7, BT = 8, NAV = 9,
            MUSIC = 10, TIMER = 11, PROGRESS = 12, NET = 13, SPORT = 14, WEATHER = 15, IDLE = 16;
    static final String[] NAMES = {"call", "alarm", "volume", "quick", "unlock", "charge", "notif", "alert", "bt", "nav",
            "music", "timer", "progress", "net", "sport", "weather", "idle"};

    final String key; final int type;
    int style = -1; boolean torrent, stalled; float speed = 1f;   // speed: how fast the media plays now (1.5× video, 0 while it loads)   // Playground: this charging style instead of yours
    String anim = "", chan = "";   // chan: the notification's channel "id|name" (what kind of notification)          // a live-activity animation shown with it (Lively.NAMES: "delivery_food", "flight" …)
    String pkg = "", title = "", text = "", sub = "", glyph = "", album = "", extra = "";   // extra: an OTP code, a payment amount, "up" / "down" for transfers
    Object icon, art, bg, badge; // Bitmap / Drawable on the phone (bg: blurred album art, badge: the app's icon on a chat avatar)
    int color;                   // 0 = theme / app colour
    long posted, until;          // until: when a passing item (charging, notification, alert) goes away; 0 = stays
    long chronoBase; boolean countDown, chrono;
    int progress = -1, max = 100;
    boolean playing, ringing, ongoing, canSkip;   // canSkip: the music app can jump inside a song (10 s back / forward)
    Object payload;              // StatusBarNotification, MediaController, list of matches ...

    Live full;                   // the real content while the lock screen shows a private version

    Live(String key, int type) { this.key = key; this.type = type; }
    Live copy() { return copy(key); }
    Live copy(String newKey) {
        Live c = new Live(newKey, type); c.pkg = pkg; c.title = title; c.text = text; c.sub = sub; c.glyph = glyph; c.album = album; c.extra = extra; c.anim = anim; c.chan = chan; c.style = style; c.torrent = torrent; c.stalled = stalled; c.speed = speed;
        c.icon = icon; c.art = art; c.bg = bg; c.badge = badge; c.color = color; c.posted = posted; c.until = until; c.chronoBase = chronoBase; c.countDown = countDown; c.chrono = chrono;
        c.progress = progress; c.max = max; c.playing = playing; c.ringing = ringing; c.ongoing = ongoing; c.canSkip = canSkip; c.payload = payload; return c;
    }
    boolean isCode() { return "otp".equals(glyph) && !extra.isEmpty(); }

    boolean expired(long now) { return until > 0 && now >= until; }
    boolean passing() { return until > 0; }

    /** Same content shown already? Used so an app that re-posts the same notification does not flash the island again. */
    boolean sameAs(Live o) {
        return o != null && o.type == type && eq(o.title, title) && eq(o.text, text) && eq(o.sub, sub) && eq(o.extra, extra) && o.progress == progress && o.playing == playing && o.ringing == ringing && o.canSkip == canSkip;
    }
    private static boolean eq(String a, String b) { return a == null ? b == null : a.equals(b); }
}
