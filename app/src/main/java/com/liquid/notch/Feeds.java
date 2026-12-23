package com.liquid.notch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Reading the online feeds (plain Java, tested off the phone): Open-Meteo weather, ESPN scores, the app's own update and picture files. */
final class Feeds {
    private Feeds() {}

    // ---------------- weather (Open-Meteo, CC BY 4.0, no key) ----------------
    static final class Weather {
        double temp, feels, hi, lo, wind; int code, humidity; boolean day = true; String place = "";
        final List<String> hours = new ArrayList<>(); final List<Double> hourTemp = new ArrayList<>(); final List<Integer> hourCode = new ArrayList<>();
        long fetched; boolean fromApp;
    }

    /** your phone's own weather app (ColorOS / OxygenOS / realme, Xiaomi, Samsung, vivo, Honor / Huawei, Motorola, ASUS, Pixel's "At a glance") */
    static final java.util.regex.Pattern WEATHER_APP = java.util.regex.Pattern.compile("^(com\\.coloros\\.weather2?|com\\.oplus\\.weather\\d?|net\\.oneplus\\.weather|com\\.oneplus\\.weather|com\\.miui\\.weather2|com\\.sec\\.android\\.daemonapp|com\\.vivo\\.weather|com\\.huawei\\.android\\.totemweather|com\\.hihonor\\.android\\.totemweather|com\\.motorola\\.timeweatherwidget|com\\.asus\\.weathertime|com\\.google\\.android\\.apps\\.weather|com\\.transsion\\.weather|com\\.realme\\.weather)$");
    private static final String[][] SKY_WORDS = {{"thunder|storm|lightning", "95"}, {"snow|sleet|blizzard|flurr", "71"}, {"drizzle", "51"}, {"shower", "80"}, {"rain|wet", "61"},
            {"fog|mist|haze|smog|smoke|dust", "45"}, {"overcast", "3"}, {"partly|mostly sunny|few clouds|scattered clouds|intervals", "2"}, {"cloud", "3"}, {"clear|sunny|fair|fine", "0"}};
    /** "28°  Partly cloudy  ·  H:31° L:24°  ·  Hyderabad" from a weather app's notification; null when it holds no temperature */
    static Weather weatherFromText(String title, String text) {
        String all = ((title == null ? "" : title) + "  " + (text == null ? "" : text)).replace('\u00a0', ' ');
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(-?\\d{1,3})\\s?°\\s?([CF])?").matcher(all);
        if (!m.find()) return null;
        Weather w = new Weather(); w.temp = Double.parseDouble(m.group(1)); w.feels = w.temp; w.hi = Double.NaN; w.lo = Double.NaN;
        java.util.regex.Matcher hl = java.util.regex.Pattern.compile("(?i)(?:h:?|high:?|max:?)\\s?(-?\\d{1,3})°.{0,6}?(?:l:?|low:?|min:?)\\s?(-?\\d{1,3})°|(-?\\d{1,3})°\\s?/\\s?(-?\\d{1,3})°").matcher(all);
        if (hl.find()) { String a = hl.group(1) != null ? hl.group(1) : hl.group(3), b = hl.group(2) != null ? hl.group(2) : hl.group(4); double x = Double.parseDouble(a), y = Double.parseDouble(b); w.hi = Math.max(x, y); w.lo = Math.min(x, y); }
        String lc = all.toLowerCase(Locale.US); w.code = 2;
        for (String[] k : SKY_WORDS) if (java.util.regex.Pattern.compile(k[0]).matcher(lc).find()) { w.code = Integer.parseInt(k[1]); break; }
        int hr = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY); w.day = hr >= 6 && hr < 19;
        java.util.regex.Matcher hum = java.util.regex.Pattern.compile("(?i)humidity\\D{0,4}(\\d{1,3})\\s?%").matcher(all); if (hum.find()) w.humidity = Integer.parseInt(hum.group(1));
        String place = title == null ? "" : title.replaceAll("-?\\d{1,3}\\s?°\\s?[CF]?", "").replaceAll("[·|,]+", " ").trim();
        w.place = place.length() > 1 && place.length() < 32 && !place.toLowerCase(Locale.US).matches(".*(cloud|rain|sun|clear|storm|fog|haze|snow|shower|drizzle|wind|weather).*") ? place : "";
        w.fetched = System.currentTimeMillis();
        return w;
    }

    /** the weather app's own screen, read while it is open: "Sogbowli 29 ° Haze 18° / 32° Air quality … Now 29° 12:00 PM 30° 1:00 PM 31°…".
     *  The temperature next to "Now" (or the first one that is not a high / low), the sky named near it, the high / low and the hours. null when it is not a weather screen. */
    static Weather weatherFromScreen(String screen) {
        if (screen == null) return null;
        String s = screen.replace('\u00a0', ' ').replaceAll("\\s+", " ");
        java.util.regex.Matcher now = java.util.regex.Pattern.compile("(?i)\\bnow\\b\\D{0,12}?(-?\\d{1,3}) ?°").matcher(s);
        java.util.regex.Matcher first = java.util.regex.Pattern.compile("(?<![/\\d] ?)(-?\\d{1,3}) ?°(?! ?/)").matcher(s);
        int at; double temp;
        if (first.find()) { temp = Double.parseDouble(first.group(1)); at = first.end(); } else return null;
        if (now.find()) temp = Double.parseDouble(now.group(1));
        String near = s.substring(at, Math.min(s.length(), at + 90)).toLowerCase(Locale.US);
        int code = -1; for (String[] k : SKY_WORDS) if (java.util.regex.Pattern.compile(k[0]).matcher(near).find()) { code = Integer.parseInt(k[1]); break; }
        int degrees = s.split("°", -1).length - 1;
        if (code < 0 && degrees < 3) return null;   // not the weather screen (a city list, settings…)
        Weather w = weatherFromText(s.substring(0, Math.min(s.length(), at + 90)), "");
        if (w == null) return null;
        w.temp = temp; w.feels = temp; if (code >= 0) w.code = code;
        String place = s.substring(0, first.start()).trim(); if (place.matches("[^\\d°]{2,30}")) w.place = place;
        java.util.regex.Matcher fl = java.util.regex.Pattern.compile("(?i)feels like\\D{0,6}(-?\\d{1,3}) ?°").matcher(s); if (fl.find()) w.feels = Double.parseDouble(fl.group(1));
        java.util.regex.Matcher hr = java.util.regex.Pattern.compile("(?i)\\b(\\d{1,2})(?::(\\d{2}))? ?(am|pm)?\\b ?(-?\\d{1,3}) ?°").matcher(s);
        while (hr.find() && w.hours.size() < 6) {
            if (hr.group(2) == null && hr.group(3) == null) continue;   // a plain number, not a time
            int h = Integer.parseInt(hr.group(1)); String ap = hr.group(3) == null ? "" : hr.group(3).toLowerCase(Locale.US);
            if (h > 23 || !ap.isEmpty() && h > 12) continue;
            if (ap.equals("pm") && h < 12) h += 12; if (ap.equals("am") && h == 12) h = 0;
            w.hours.add(String.format(Locale.US, "%02d:%s", h, hr.group(2) == null ? "00" : hr.group(2))); w.hourTemp.add(Double.parseDouble(hr.group(4))); w.hourCode.add(w.code);
        }
        return w;
    }
    // ================= torrent apps: their notification only says "Downloading: 1 Seeding: 0"; the % comes from their own screen =================
    static final java.util.regex.Pattern TORRENT = java.util.regex.Pattern.compile("(?i)(torrent|bittorrent|com\\.delphicoder\\.flud|libretorrent|ttorrent|biglybt|torrdroid|vuze|frostwire)");
    /** how many are downloading, from "Downloading: 1 Seeding: 0" / "1 downloading"; -1 when it does not say */
    static int torrentActive(String lc) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?i)downloading\\s*:?\\s*(\\d+)|(\\d+)\\s+(?:active|downloading)").matcher(lc == null ? "" : lc);
        if (m.find()) return Integer.parseInt(m.group(1) != null ? m.group(1) : m.group(2));
        return lc != null && lc.matches("(?s).*\\bdownloading\\b.*") ? 1 : -1;
    }
    static final class Torrent { double pct = -1, done, total, rate; long eta = -1, at; }
    private static final java.util.Map<String, Torrent> TORRENTS = new java.util.HashMap<>();
    /** the torrent app's screen while it is open: "Infirmary 2026 1080p … 25% 268 MB/1.09 GB · 1.5 MB/s · 8m 40s". The first one in progress. */
    static Torrent torrentFromScreen(String screen) {
        if (screen == null) return null;
        String s = screen.replace('\u00a0', ' ').replaceAll("\\s+", " ");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,3}(?:[.,]\\d+)?) ?%").matcher(s);
        while (m.find()) {
            String after = s.substring(m.end(), Math.min(s.length(), m.end() + 90));
            Torrent t = new Torrent(); t.pct = Double.parseDouble(m.group(1).replace(',', '.')); if (t.pct >= 100) continue;
            java.util.regex.Matcher sz = java.util.regex.Pattern.compile("([\\d.]+) ?([KMGT]B) ?/ ?([\\d.]+) ?([KMGT]B)").matcher(after);
            if (sz.find()) { t.done = bytes(sz.group(1), sz.group(2)); t.total = bytes(sz.group(3), sz.group(4)); if (t.total > 0) t.pct = Math.min(99.9, 100 * t.done / t.total); }
            java.util.regex.Matcher rt = java.util.regex.Pattern.compile("([\\d.]+) ?([KMG]B)/s").matcher(after); if (rt.find()) t.rate = bytes(rt.group(1), rt.group(2));
            java.util.regex.Matcher et = java.util.regex.Pattern.compile("(?<![\\d.])(\\d+) ?([dhms])\\b(?: ?(\\d+) ?([hms])\\b)?(?: ?(\\d+) ?([ms])\\b)?").matcher(after.replaceAll("[KMGT]?B/s", ""));
            if (et.find()) { long e = 0; for (int g = 1; g <= 5; g += 2) if (et.group(g) != null) e += Long.parseLong(et.group(g)) * ("d".equals(et.group(g + 1)) ? 86400 : "h".equals(et.group(g + 1)) ? 3600 : "m".equals(et.group(g + 1)) ? 60 : 1); t.eta = e; }
            if (t.eta < 0 && t.rate > 0 && t.total > t.done) t.eta = (long) ((t.total - t.done) / t.rate);
            t.at = System.currentTimeMillis(); return t;
        }
        return null;
    }
    private static double bytes(String n, String u) { double v; try { v = Double.parseDouble(n); } catch (Exception e) { return 0; } return v * ("KB".equals(u) ? 1e3 : "MB".equals(u) ? 1e6 : "GB".equals(u) ? 1e9 : 1e12); }
    static void torrentSeen(String pkg, Torrent t) { if (t != null) synchronized (TORRENTS) { TORRENTS.put(pkg, t); } }
    static void torrentGone(String pkg) { synchronized (TORRENTS) { TORRENTS.remove(pkg); } }
    /** {percent (-1 unknown), seconds left (-1 unknown)} now: from the last time you had the app open, moving on with the time left it said (never 100 before the app says it is done) */
    static double[] torrentNow(String pkg, long now) {
        Torrent t; synchronized (TORRENTS) { t = TORRENTS.get(pkg); }
        if (t == null || now - t.at > 6 * 3600000L) return new double[]{-1, -1};
        double el = (now - t.at) / 1000.0;
        if (t.eta > 0) { double k = Math.min(1, el / t.eta); return new double[]{Math.min(99, t.pct + (100 - t.pct) * k), Math.max(0, t.eta - el)}; }
        return new double[]{t.pct, -1};
    }

    /** a torrent's live activity: its % and time left, now */
    static void torrentFill(Live l, String app) {
        double[] t = torrentNow(l.pkg, System.currentTimeMillis()); l.torrent = true;
        if (t[0] >= 0) { l.max = 100; l.progress = (int) Math.round(t[0]); l.sub = l.progress + "%" + (t[1] >= 0 ? " · " + leftText((long) t[1]) : ""); }
        else { l.max = 0; l.progress = -1; l.sub = "Open " + (app == null || app.isEmpty() ? "the app" : app) + " once to see the %"; }
    }
    /** a transfer that is not moving: "Paused", "Waiting for network", "No internet", "Queued" */
    static boolean stalled(String lc) { return lc != null && lc.matches("(?s).*\\b(paused|pausing|waiting for (network|wi-?fi|connection|internet)|waiting to (download|upload|retry)|no (internet|connection|network)|offline|queued|pending|retrying|stopped|interrupted)\\b.*"); }
    static String leftText(long sec) { return sec >= 3600 ? sec / 3600 + " h " + (sec % 3600) / 60 + " min left" : sec >= 60 ? (sec + 30) / 60 + " min left" : sec + " s left"; }

    /** "13:00" → "1 PM" (12-hour clock, the default) or "13:00" */
    static String hourLabel(String hhmm) {
        if (hhmm == null || P.i("clock24") == 1 || !hhmm.matches("\\d{1,2}:\\d{2}")) return hhmm;
        int h = Integer.parseInt(hhmm.substring(0, hhmm.indexOf(':'))); String m = hhmm.substring(hhmm.indexOf(':') + 1);
        return (h % 12 == 0 ? 12 : h % 12) + (m.equals("00") ? "" : ":" + m) + (h < 12 ? " AM" : " PM");
    }

    static String weatherUrl(double lat, double lon, boolean fahrenheit) {
        return String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                + "&current=temperature_2m,apparent_temperature,weather_code,is_day,relative_humidity_2m,wind_speed_10m"
                + "&hourly=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min&forecast_days=2&timezone=auto%s",
                lat, lon, fahrenheit ? "&temperature_unit=fahrenheit&wind_speed_unit=mph" : "");
    }
    static String geocodeUrl(String city) {
        try { return "https://geocoding-api.open-meteo.com/v1/search?count=1&language=en&format=json&name=" + java.net.URLEncoder.encode(city.trim(), "UTF-8"); }
        catch (Exception e) { return ""; }
    }
    /** @return {lat, lon} and the place name, or null */
    static Object[] geocode(String json) {
        Object o = Json.parse(json), r = Json.get(o, "results", 0);
        if (r == null) return null;
        String name = Json.str(r, "name"), c = Json.str(r, "country");
        return new Object[]{Json.num(r, 0, "latitude"), Json.num(r, 0, "longitude"), c.isEmpty() ? name : name + ", " + c};
    }

    static Weather weather(String json) {
        Object o = Json.parse(json); if (!(o instanceof Map) || Json.get(o, "current") == null) return null;
        Weather w = new Weather();
        w.temp = Json.num(o, 0, "current", "temperature_2m");
        w.feels = Json.num(o, w.temp, "current", "apparent_temperature");
        w.code = (int) Json.num(o, 0, "current", "weather_code");
        w.day = Json.num(o, 1, "current", "is_day") != 0;
        w.humidity = (int) Json.num(o, 0, "current", "relative_humidity_2m");
        w.wind = Json.num(o, 0, "current", "wind_speed_10m");
        w.hi = Json.num(o, w.temp, "daily", "temperature_2m_max", 0);
        w.lo = Json.num(o, w.temp, "daily", "temperature_2m_min", 0);
        String now = Json.str(o, "current", "time");
        List<Object> t = Json.list(o, "hourly", "time"), tt = Json.list(o, "hourly", "temperature_2m"), tc = Json.list(o, "hourly", "weather_code");
        int start = 0;
        for (int i = 0; i < t.size(); i++) { String s = String.valueOf(t.get(i)); if (s.compareTo(now) > 0) { start = i; break; } }
        for (int i = start; i < t.size() && w.hours.size() < 6; i++) {
            String s = String.valueOf(t.get(i)); w.hours.add(s.length() >= 16 ? s.substring(11, 16) : s);
            w.hourTemp.add(i < tt.size() && tt.get(i) instanceof Double ? (Double) tt.get(i) : w.temp);
            w.hourCode.add(i < tc.size() && tc.get(i) instanceof Double ? (int) (double) (Double) tc.get(i) : w.code);
        }
        return w;
    }

    /** WMO weather code -> words */
    static String sky(int c) {
        if (c == 0) return "Clear"; if (c == 1) return "Mostly clear"; if (c == 2) return "Partly cloudy"; if (c == 3) return "Cloudy";
        if (c == 45 || c == 48) return "Fog"; if (c >= 51 && c <= 57) return "Drizzle"; if (c >= 61 && c <= 67) return "Rain";
        if (c >= 71 && c <= 77) return "Snow"; if (c >= 80 && c <= 82) return "Showers"; if (c == 85 || c == 86) return "Snow showers";
        if (c >= 95) return "Thunderstorm"; return "—";
    }
    /** a weather symbol (shown with the text style, not as a colour emoji) */
    static String skyGlyph(int c, boolean day) {
        if (c <= 1) return day ? "☀" : "☾"; if (c <= 3) return "☁"; if (c == 45 || c == 48) return "≋";
        if (c >= 71 && c <= 77 || c == 85 || c == 86) return "❄"; if (c >= 95) return "ϟ"; return "☂";
    }
    /** colour theme of the island for the weather: {top, bottom} ARGB */
    static int[] skyColors(int c, boolean day) {
        if (!day) return new int[]{0xFF0B1636, 0xFF1F2D5C};
        if (c <= 1) return new int[]{0xFFFF9F0A, 0xFFFF5E3A};
        if (c <= 3 || c == 45 || c == 48) return new int[]{0xFF5B6B80, 0xFF2C3440};
        if (c >= 71 && c <= 77 || c == 85 || c == 86) return new int[]{0xFF8FB8DE, 0xFF4D6E91};
        if (c >= 95) return new int[]{0xFF5E2B97, 0xFF241046};
        return new int[]{0xFF2F6FD6, 0xFF173A75};
    }

    // ---------------- live scores (ESPN public scoreboards, unofficial) ----------------
    static final class Match {
        String sport = "", league = "", a = "", b = "", aName = "", bName = "", aScore = "", bScore = "", state = "pre", detail = "", link = "", id = "";
        boolean live() { return "in".equals(state); }
        String line() { return a + " " + (aScore.isEmpty() ? "" : aScore) + (live() || "post".equals(state) ? " – " : " v ") + (bScore.isEmpty() ? "" : bScore) + " " + b; }
    }

    /** sport keys and their scoreboard path; soccer leagues are added from the settings */
    static String scoreUrl(String sport, String league, String tz) {
        if ("cricket".equals(sport)) return "https://site.api.espn.com/apis/personalized/v2/scoreboard/header?sport=cricket&region=in&lang=en&tz=" + tz;
        if ("soccer".equals(sport)) return "https://site.api.espn.com/apis/site/v2/sports/soccer/" + league + "/scoreboard";
        if ("nba".equals(sport)) return "https://site.api.espn.com/apis/site/v2/sports/basketball/nba/scoreboard";
        if ("mlb".equals(sport)) return "https://site.api.espn.com/apis/site/v2/sports/baseball/mlb/scoreboard";
        if ("nhl".equals(sport)) return "https://site.api.espn.com/apis/site/v2/sports/hockey/nhl/scoreboard";
        return "";
    }

    /** Reads a scoreboard. Works for the standard scoreboard (events[].competitions[0].competitors) and the cricket header feed
     *  (sports[].leagues[].events[].competitors). Unknown shapes give an empty list, never a crash. */
    static List<Match> scores(String json, String sport, String league) {
        List<Match> out = new ArrayList<>();
        Object o = Json.parse(json); if (o == null) return out;
        List<Object> events = new ArrayList<>(Json.list(o, "events"));
        for (Object sp : Json.list(o, "sports")) for (Object lg : Json.list(sp, "leagues")) events.addAll(Json.list(lg, "events"));
        for (Object e : events) {
            List<Object> cs = Json.list(e, "competitions", 0, "competitors");
            if (cs.isEmpty()) cs = Json.list(e, "competitors");
            if (cs.size() < 2) continue;
            Object c1 = cs.get(0), c2 = cs.get(1);
            // home team second, like a scoreboard ("AWAY – HOME"), when the feed says which is which
            if ("home".equals(Json.str(c1, "homeAway"))) { Object t = c1; c1 = c2; c2 = t; }
            Match m = new Match(); m.sport = sport; m.league = league; m.id = Json.str(e, "id");
            m.a = abbr(c1); m.b = abbr(c2); m.aName = name(c1); m.bName = name(c2); m.aScore = score(c1); m.bScore = score(c2);
            String st = Json.str(e, "status", "type", "state");
            if (st.isEmpty()) st = Json.str(e, "fullStatus", "type", "state");
            if (st.isEmpty()) st = Json.str(e, "status");
            m.state = st.isEmpty() ? "pre" : st.toLowerCase(Locale.US);
            if (!m.state.equals("in") && !m.state.equals("post")) m.state = "pre";
            String d = Json.str(e, "status", "type", "shortDetail");
            if (d.isEmpty()) d = Json.str(e, "fullStatus", "type", "shortDetail");
            if (d.isEmpty()) d = Json.str(e, "summary");
            if (d.isEmpty()) d = Json.str(e, "status", "type", "detail");
            m.detail = d;
            String link = Json.str(e, "links", 0, "href"); if (link.isEmpty()) link = Json.str(e, "link");
            m.link = link.startsWith("http") ? link : "";
            out.add(m);
        }
        return out;
    }
    private static String abbr(Object c) {
        String s = Json.str(c, "team", "abbreviation"); if (s.isEmpty()) s = Json.str(c, "abbreviation");
        if (s.isEmpty()) s = Json.str(c, "team", "shortDisplayName"); if (s.isEmpty()) s = Json.str(c, "shortDisplayName");
        if (s.isEmpty()) { s = name(c); if (s.length() > 3) s = s.substring(0, 3).toUpperCase(Locale.US); }
        return s;
    }
    private static String name(Object c) { String s = Json.str(c, "team", "displayName"); if (s.isEmpty()) s = Json.str(c, "displayName"); if (s.isEmpty()) s = Json.str(c, "name"); return s; }
    private static String score(Object c) {
        Object v = Json.get(c, "score");
        if (v instanceof Map) return Json.str(v, "displayValue");
        return Json.str(c, "score");
    }

    /** Matches to show: live ones, then (if none live) today's finished and next; favourites only when a favourite list is set */
    static List<Match> pick(List<Match> all, String favs) {
        List<String> f = new ArrayList<>();
        for (String s : (favs == null ? "" : favs).split(",")) { s = s.trim().toLowerCase(Locale.US); if (!s.isEmpty()) f.add(s); }
        List<Match> live = new ArrayList<>(), other = new ArrayList<>();
        for (Match m : all) {
            if (!f.isEmpty() && !fav(m, f)) continue;
            if (m.live()) live.add(m); else other.add(m);
        }
        return live.isEmpty() ? other : live;
    }
    private static boolean fav(Match m, List<String> f) {
        for (String s : f) if (s.equalsIgnoreCase(m.a) || s.equalsIgnoreCase(m.b) || m.aName.toLowerCase(Locale.US).contains(s) || m.bName.toLowerCase(Locale.US).contains(s)) return true;
        return false;
    }

    // ---------------- reading notifications (plain Java so it is tested) ----------------
    // a one-time code: every number-like thing near an OTP word gets a score; the best one wins
    private static final java.util.regex.Pattern OTP_WORD = java.util.regex.Pattern.compile(
            "(?i)\\b(otp|one[- ]?time|verification|verify|passcode|pass code|security code|log[- ]?in code|sign[- ]?in code|auth(?:entication)? code|confirmation code|access code|2fa|tan|code|pin|password)\\b"
            + "|ओटीपी|कोड|सत्यापन|código|codice|kod|код|验证码|認証|인증");
    private static final java.util.regex.Pattern OTP_STRONG = java.util.regex.Pattern.compile(
            "(?i)\\b(otp|one[- ]?time|verification|verify|passcode|security code|log[- ]?in|sign[- ]?in|auth|2fa|confirm)|ओटीपी|सत्यापन|验证码|認証|인증");
    private static final java.util.regex.Pattern OTP_CAND = java.util.regex.Pattern.compile(
            "(?<![\\p{L}\\p{N}₹$€£.,/:#@*_-])(?:[A-Z]{1,3}-)?(\\d{3,4}[- ]\\d{3,4}|\\d{4,8}|(?=[A-Z0-9]*\\d[A-Z0-9]*\\d)(?=[A-Z0-9]*[A-Z][A-Z0-9]*[A-Z])[A-Z0-9]{4,8})(?![\\p{L}\\p{N}%@/*_-]|[.,]\\d)");
    private static final java.util.regex.Pattern PROMO = java.util.regex.Pattern.compile("(?i)\\b(off|offer|discount|cashback|coupon|promo|sale|deal|voucher|flat)\\b");
    private static final java.util.regex.Pattern BEFORE_MONEY = java.util.regex.Pattern.compile("(?i)(₹|rs\\.?|inr|usd|\\$|€|£|amt\\.?|amount( of)?)\\s*$");
    private static final java.util.regex.Pattern BEFORE_ACCOUNT = java.util.regex.Pattern.compile("(?i)(a/c|acct|account|card|ending( with| in)?|no\\.?|number|ref(erence)?|txn|order|id|mobile|ph(one)?|tracking|awb|pnr|flight|room|pin ?code|pincode|zip)\\s*(no\\.?|number|#|:)?\\s*$");
    private static final java.util.regex.Pattern BEFORE_DATE = java.util.regex.Pattern.compile("(?i)\\b(in|on|year|since|by|of|from|till|until)\\s*$");
    private static final java.util.regex.Pattern RIGHT_BEFORE = java.util.regex.Pattern.compile("(?i)(\\bis|:|=|-|–|\\bcode|\\botp|ओटीपी|है)\\s*$");

    /** a one-time code in a message ("Your OTP is 482913", "G-123456 is your Google verification code"), digits only, or "" */
    static String otp(String text) {
        if (text == null || text.isEmpty()) return "";
        String t = text.replace(' ', ' ');
        List<int[]> kws = new ArrayList<>();
        java.util.regex.Matcher w = OTP_WORD.matcher(t); while (w.find()) kws.add(new int[]{w.start(), w.end()});
        if (kws.isEmpty()) return "";
        boolean strong = OTP_STRONG.matcher(t).find(), promo = PROMO.matcher(t).find();
        if (promo && !strong) return "";
        String best = ""; int bestScore = Integer.MIN_VALUE;
        java.util.regex.Matcher m = OTP_CAND.matcher(t);
        while (m.find()) {
            String raw = m.group(1), code = raw.replace("-", "").replace(" ", "");
            boolean digits = code.matches("\\d+");
            if (code.length() < 4 || code.length() > 8) continue;
            String pre = t.substring(Math.max(0, m.start() - 18), m.start());
            if (BEFORE_MONEY.matcher(pre).find() || BEFORE_ACCOUNT.matcher(pre).find()) continue;
            if (digits && code.length() == 4 && (code.startsWith("19") || code.startsWith("20")) && BEFORE_DATE.matcher(pre).find()) continue;
            int dist = Integer.MAX_VALUE;
            for (int[] k : kws) dist = Math.min(dist, m.start() >= k[1] ? m.start() - k[1] : k[0] >= m.end() ? (k[0] - m.end()) * 3 / 2 : 0);
            boolean right = RIGHT_BEFORE.matcher(t.substring(Math.max(0, m.start() - 8), m.start())).find();
            if (!digits && (!right || promo || dist > 20)) continue;        // letters+digits only straight after "code is" / "OTP:"
            if (dist > 120) continue;
            int score = -dist + (code.length() == 6 ? 25 : 0) + (digits ? 10 : 0) + (right ? 20 : 0);
            if (score > bestScore) { bestScore = score; best = code; }
        }
        return best;
    }
    /** a phone number to call back ("+91 98765 43210", "1800-123-4567"), or "" */
    static String phone(String text) {
        if (text == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?<![\\p{L}\\d])(\\+?\\d[\\d -]{8,15}\\d)(?![\\p{L}\\d])").matcher(text);
        while (m.find()) { String d = m.group(1).replaceAll("[ -]", ""); if (d.replace("+", "").length() >= 10 && d.replace("+", "").length() <= 13) return d; }
        return "";
    }
    /** the first web link in a message, or "" */
    static String url(String text) {
        if (text == null) return "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?i)\\b((?:https?://|www\\.)[^\\s<>\"']+[^\\s<>\"'.,;:!?)\\]])").matcher(text);
        if (!m.find()) return "";
        String u = m.group(1); return u.toLowerCase(Locale.US).startsWith("www.") ? "https://" + u : u;
    }
    // ======================= which live-activity animation fits a notification =======================
    /** words in the notification → animation (first match wins; checked before the app's kind) */
    private static final String[][] ANIM_WORDS = {
            {"casting|cast to|screen cast|chromecast|screen mirroring|mirroring to", "cast"},
            {"missed (voice |video )?call", "missed_call"}, {"voicemail|voice mail", "voicemail"}, {"video call|video chat", "video_call"}, {"group call", "group_call"},
            {"out for delivery", "out_for_delivery"}, {"(order|package|parcel|shipment|food) (has )?(been )?(delivered|arrived)|delivered\\b|was delivered", "delivered"},
            {"order placed|order confirmed|order received|thanks for your order|ready for pickup|ready for pick-up", "order_placed"},
            {"shipped|dispatched|in transit", "package"}, {"your driver|driver (is|has)|your ride|cabs?\\b|rider is|captain (is|has)|pickup\\b|pick-up", "ride"},
            {"on the way|on its way|preparing your|food is|order is ready|arriving in", "delivery_food"},
            {"added to (your )?(cart|bag)|in your (cart|bag)|left in your cart|items? in cart|wishlist|price drop", "shopping_bag"},
            {"refund", "refund"}, {"cashback|coupon|promo code|voucher", "coupon"}, {"% off|sale\\b|deal of|flash deal|discount|back in stock|restocked", "sale"},
            {"wallet\\b|top-?up\\b|topped up|added to (google |apple |paytm )?wallet", "wallet"},
            {"(spent|debited|charged|used|purchase|transaction|txn)\\b.{0,40}\\bcard\\b|\\bcard\\b.{0,40}\\b(spent|debited|charged|used for|purchase|transaction|txn)|card ending", "card_payment"},
            {"credited|received ₹|received rs|received inr|you received|money received|deposited", "coin_in"}, {"debited|paid ₹|paid rs|sent ₹|you paid|payment of|spent\\b", "coin_out"},
            {"bill\\b|bills\\b|due on|due date|emi\\b|statement (is )?(ready|generated|available)|e-statement", "bill_due"}, {"bitcoin|crypto|ethereum|btc\\b|eth\\b", "crypto"},
            {"nifty|sensex|stocks?\\b(?! (up|ready|available))|share price|portfolio|stock market|markets? (open|close|rall|crash|fell|rose)", "stocks"},
            {"boarding|gate \\w?\\d|check-in|checkin|web check", "boarding"}, {"flights?\\b|departure|landed|airline", "flight"},
            {"trains?\\b|platform (no\\.? ?)?\\d|pnr|coach [a-z]?\\d|irctc", "train"}, {"bus\\b|bus booking", "bus"}, {"hotel|stay at|check in at", "hotel"},
            {"parking", "parking"}, {"charging station|ev charg", "ev_station"}, {"fuel|petrol|diesel", "fuel"},
            {"you('ve| have) arrived|arrived at|destination", "map"}, {"continue straight|go straight|keep straight|straight ahead", "straight"}, {"head (north|south|east|west)|heading (north|south|east|west)|compass", "compass"}, {"turn left", "turn_left"}, {"turn right", "turn_right"}, {"u-turn|make a u", "u_turn"}, {"roundabout", "roundabout"},
            {"heart rate|bpm\\b|ecg\\b", "heart_rate"}, {"workout|exercise|gym\\b", "workout"}, {"\\d[\\d,.]* steps|step goal|steps today|walked\\b", "steps"},
            {"(your|a|morning|evening|outdoor|treadmill) run\\b|run (summary|complete|recorded)|running (workout|session)|went for a run", "running"},
            {"(your|a|morning|evening) walk\\b|walk (summary|recorded|complete)|time to walk|take a walk|walking workout", "walking"},
            {"cycling|ride summary|bikes?\\b", "bike"}, {"sleep\\b|bedtime|wind down", "sleep"}, {"meditat|breathe\\b|mindful", "meditation"}, {"water\\b|hydrat|drink water", "water"},
            {"medicine|medication|pills?\\b|dose\\b|take your meds", "medicine"}, {"calorie|kcal|calories burned", "calories"}, {"coffee", "coffee"}, {"lunch|dinner|breakfast|recipe|food\\b", "food"},
            {"birthday", "birthday"}, {"new year|diwali|holi\\b|festival|eid\\b|christmas|fireworks", "fireworks"}, {"congrat|well done|party\\b|parties", "party"}, {"gifts?\\b|gifted|gift card", "gift"},
            {"liked your|likes your|liked a|reacted to your|loved your", "like"}, {"started following|followed you|new follower|follow request", "follow"},
            {"commented|replied to your|new comment", "comment"}, {"mentioned you|tagged you", "mention"}, {"is live|went live|started a live|live now|is streaming", "live"},
            {"story\\b|stories", "story"}, {"shared a|shared your|sent you a reel|sent a reel|sent you a post", "share"}, {"reacted", "reaction"}, {"is typing", "typing"},
            {"meeting (at|in|room|starts?|starting|invite|request|reminder|today|tomorrow|now|moved|rescheduled|cancel\\w*)|invited you to a meeting|join (the )?meeting|zoom\\b|google meet|webinar|standup|stand-up", "meeting"}, {"events?\\b|calendar|invited you|invitation", "calendar"}, {"reminder|remind\\b", "reminder"},
            {"tasks?\\b|to-do|todo|checklist", "todo"}, {"alarm", "alarm_clock"}, {"timer\\b", "hourglass"}, {"stopwatch", "stopwatch"},
            {"(upload|download)\\w* (failed|error)|couldn.t (upload|download)|failed to (upload|download)", "warning"}, {"downloading|download (complete|finished|paused)|downloaded\\b|saving to downloads", "download"}, {"uploading|upload (complete|finished)|uploaded\\b(?! (a|an|\\d+|new) (video|photo|post|reel|short|story))", "upload"},
            {"backup|backed up|sync\\b|synced|syncing|uploaded to drive", "sync"}, {"system update|software update|security update", "system_update"}, {"update available|new version", "app_updated"},
            {"new sign-in|new login|signed in|new device|security alert|suspicious|unusual activity", "security"}, {"password|passkey", "key"}, {"locked\\b|app lock|screen lock|vault\\b|account (is |has been )?locked", "lock"}, {"\\d+ new notifications|new notifications|unread notifications", "bell_badge"},
            {"earthquake|emergency|flood|cyclone|tsunami|amber alert", "emergency"}, {"warning|failed\\b|error\\b", "warning"}, {"rain\\b|raining|rainfall|rainy|storm\\b|thunderstorm|umbrella", "umbrella"},
            {"screenshot", "screenshot"}, {"printing|printer|print job", "printer"}, {"quick share|nearby share|airdrop|received a file", "nearby_share"},
            {"memories|new photos|photos?\\b|album", "photo"}, {"movie|cinema|showtime|multiplex|imax\\b|film\\b", "film"}, {"podcast", "podcast"}, {"new season|season \\d|new episode|episode\\b|now streaming|tv show|on tv\\b", "tv"}, {"new video|uploaded a video|premiere|watch now", "video"}, {"audiobook|chapter\\b", "audiobook"},
            {"breaking news|breaking:|news\\b|headline", "news"}, {"level up|leveled up|levelled up|new level|rewards? (unlocked|earned|ready)|daily reward|game\\b|games\\b|tournament|match found", "game"}, {"won\\b|winner|achievement|trophy|badge\\b", "trophy"},
            {"class\\b|assignment|homework|exams?\\b|lesson|course\\b|quiz\\b", "school"}, {"doorbell|someone is at|at your door", "doorbell"}, {"motion detected|camera detected|smart home|lights (on|off|turned)", "smart_home"},
            {"song (found|recognized|recognised|identified)|we found (the|your) song|is playing near you|tap to see lyrics", "song_found"}, {"translat", "translate"}, {"qr code|scan (the|this|to)\\b", "qr"}, {"watch battery|your watch", "watch"}, {"rocket|liftoff|launch (today|tonight|window)", "rocket"},
    };
    /** app kinds → animation, matched on the package name */
    private static final String[][] ANIM_APPS = {
            {"com\\.google\\.android\\.gm$", "gm_mail"}, {"com\\.google\\.android\\.apps\\.docs", "gd_share"}, {"com\\.google\\.android\\.apps\\.photos", "gp_memories"},
            {"com\\.google\\.android\\.apps\\.nbu\\.files", "gf_clean"}, {"com\\.google\\.android\\.apps\\.(meetings|tachyon)", "gmeet_call"}, {"com\\.google\\.android\\.calendar", "gcal_event"},
            {"com\\.google\\.android\\.apps\\.tasks", "gtasks_done"}, {"com\\.google\\.android\\.keep", "gkeep_reminder"}, {"com\\.google\\.android\\.apps\\.maps", "map"},
            {"com\\.android\\.vending", "gplay_update"}, {"com\\.google\\.android\\.apps\\.bard", "gemini_reply"}, {"com\\.openai|com\\.anthropic|ai\\.perplexity|com\\.microsoft\\.copilot|com\\.deepseek|ai\\.x\\.grok|ai\\.mistral|com\\.facebook\\.stella|com\\.meta\\.ai", "ai"}, {"com\\.google\\.android\\.apps\\.youtube\\.music", "music_note"},
            {"com\\.google\\.android\\.youtube", "yt_video"}, {"com\\.reddit|reddit", "rd_trending"}, {"com\\.google\\.android\\.dialer", "contact"}, {"com\\.flow\\.mobile|emochi", "emochi_reply"}, {"com\\.janitor\\.ai|janitorai", "janitor_reply"}, {"com\\.hiwaifu\\.app|hiwaifu", "waifu_reply"}, {"ai\\.moescape|moescape", "moe_reply"},
            {"whatsapp", "wa_message"},
            {"whatsapp|telegram|messenger|orca|signal|thoughtcrime|messaging|mms|sms|discord|slack|teams|viber|line\\.android|kakao|wechat|tencent.mm|snapchat", "message"},
            {"gmail|outlook|mail|yahoo.mobile|protonmail|spark", "email"},
            {"instagram|facebook\\.katana|twitter|threads|barcelona|tiktok|musically|reddit|linkedin|pinterest|tumblr|bluesky|mastodon", "like"},
            {"netflix|primevideo|amazon.avod|hotstar|jiocinema|sonyliv|zee5|disney|hulu|hbo|max\\.|appletv|googletv|tvlauncher", "tv"},
            {"bt\\.bms|bookmyshow|pvr|inox|cinepolis|fandango|atom\\.tickets|district", "film"},
            {"youtube|mxplayer|twitch|vimeo", "video"},
            {"shazam|soundhound|intelligence\\.sense|nowplaying|ambientmusic|songfinder|aha\\.music", "song_found"},   // a song was recognised
            {"spotify|music|gaana|saavn|wynk|soundcloud|deezer|tidal", "music_note"},
            {"swiggy|zomato|ubereats|doordash|dunzo|zepto|blinkit|grofers|bigbasket|instamart|grubhub|deliveroo|foodpanda", "delivery_food"},
            {"ubercab|uber\\.|olacabs|ola\\.|rapido|lyft|bolt|blablacar|careem|grab", "ride"},
            {"amazon\\.mshop|amazon\\.in|flipkart|myntra|meesho|ajio|nykaa|shopsy|ebay|aliexpress|shein|temu|etsy|walmart|tatacliq|jiomart", "package"},
            {"paytm|phonepe|nbu.paisa|google.android.apps.walletnfcrel|bank|hdfc|icici|sbi|axis|kotak|yesbank|paypal|cred|bhim|mobikwik|revolut|wise|venmo|cashapp|chase", "bank"},
            {"zerodha|kite|groww|upstox|robinhood|coinbase|binance|wazirx|coindcx|angel|etoro|webull|tradingview", "stocks"},
            {"irctc|railway|trainman|confirmtkt|ixigo|trainline|redbus", "train"},
            {"indigo|airindia|vistara|spicejet|akasaair|makemytrip|goibibo|cleartrip|skyscanner|kayak|expedia|united|delta|emirates|ryanair|easyjet", "flight"},
            {"booking|airbnb|oyo|agoda|trivago|hotels", "hotel"},
            {"maps|waze|osmand|here.app|sygic|organicmaps", "map"},
            {"fitness|fit\\b|strava|healthifyme|health|cult|nike|adidas|fitbit|garmin|samsung.android.app.shealth|zepp|huami|mi.health|stepcounter", "workout"},
            {"calendar", "calendar"}, {"deskclock|clock", "alarm_clock"}, {"keep|todoist|tasks|ticktick|notion|evernote|onenote|reminder", "todo"},
            {"chrome|browser|firefox|brave|opera|edge|duckduckgo|vivaldi|samsung.android.app.sbrowser", "globe"},
            {"photos|gallery", "photo"}, {"drive|dropbox|onedrive|box\\.android|mega|icloud", "sync"}, {"files|filemanager|documentsui|explorer", "file"},
            {"camera|gcam", "cam_on"}, {"game|supercell|pubg|bgmi|freefire|roblox|minecraft|mojang|king\\.|miniclip|rovio|epicgames|riot|garena", "game"},
            {"news|inshorts|dailyhunt|flipboard|bbc|cnn|ndtv|timesofindia|hindustantimes", "news"},
            {"classroom|byjus|unacademy|duolingo|coursera|udemy|khanacademy|vedantu|physicswallah", "school"},
            {"zoom|meet|webex|skype", "meeting"}, {"gemini|bard|chatgpt|openai|anthropic|claude|copilot|perplexity|assistant", "ai"},
            {"truecaller|dialer|contacts", "contact"}, {"smarthome|smartthings|alexa|googlehome|chromecast|tuya|mi.home|philips.lighting|ring\\.android|nest", "smart_home"},
            {"translate", "translate"}, {"podcast|pocketcasts|castbox", "podcast"}, {"audible|kindle|books|storytel|pocketfm", "audiobook"},
            {"tinder|bumble|hinge|okcupid|aisle", "dating"}, {"authenticator|authy|bitwarden|1password|lastpass|dashlane|keepass|proton.pass", "key"},
            {"vpn|nordvpn|expressvpn|proton.vpn|warp|cloudflare", "vpn"}, {"print", "printer"}, {"weather", "umbrella"},
            {"vending|playstore|android.vending|galaxyapps|appgallery", "app_updated"}, {"settings|android$|systemui|securitycenter", "system_update"},
    };
    /** app-specific features (checked first for these apps): {package pattern, default, word pattern, animation, …} */
    private static final String[][] APP_FEATURES = {
            {"com\\.google\\.android\\.apps\\.docs", "",
                    "upload", "gd_upload", "download|saved offline|available offline|making available offline", "gd_download", "requested access|request(ed|s)? (to )?(access|edit)|wants (to )?(access|edit)|access request", "gd_access",
                    "comment|mentioned you|assigned (you|to you)|replied", "gd_comment", "shared|invited you|added you", "gd_share"},
            {"com\\.google\\.android\\.apps\\.photos", "",
                    "backup complete|backed up|all (your )?(photos|items) (are )?(safely )?backed up|backup (is )?done", "gp_backup_done", "backing up|preparing backup|backup|uploading|uploaded", "gp_backup",
                    "free up|storage|space", "gp_free_space", "shared (an? )?(album|photo)|shared with you|sent you|added to (a |the )?shared", "share",
                    "memor|years? ago|on this day|highlight|cinematic|collage|animation|creation|rediscover|look back", "gp_memories"},
            {"com\\.google\\.android\\.apps\\.nbu\\.files", "",
                    "quick share|nearby|receiving|received \\d|sending|sent \\d|transfer", "gf_transfer", "junk|clean|free up|duplicate|large files|old screenshots|unused apps|memes", "gf_clean",
                    "copying|moving|extract|compress|unzip", "file"},
            {"com\\.google\\.android\\.calendar", "", "\\btasks?\\b|overdue|to-do", "gtasks_done"},
            {"com\\.google\\.android\\.keep", "gkeep_reminder"},
            {"com\\.google\\.android\\.apps\\.maps", "",
                    "sharing (their |your )?(real-time )?location|location sharing|shared (their )?location|is sharing", "gmaps_location_share", "offline map|download(ing|ed)? (the )?(map|area)|map (is )?downloaded", "gmaps_offline",
                    "time to leave|leave (by|now|in)\\b|commute|continue your trip|your trip", "gmaps_leave"},
            {"com\\.android\\.vending", "",
                    "play protect|harmful|was scanned|scanned|security", "gplay_protect", "installed|ready to use|update(d)? (complete|successfully)|updated \\d+ apps|apps? (were |was )?updated|successfully (installed|updated)", "gplay_installed",
                    "updat|pending|installing|downloading|download", "gplay_update"},
            {"com\\.google\\.android\\.(apps\\.nbu\\.paisa|apps\\.walletnfcrel)", "",
                    "received|credited|sent you|got (₹|rs|\\$)|cashback|reward", "gpay_received", "paid|debited|sent (₹|rs|\\$)|payment (of|to)", "coin_out", "boarding pass|flight", "boarding"},
            {"com\\.google\\.android\\.youtube$", "",
                    "uploading|upload (complete|failed|paused)|processing|your (video|short) (is|was|has been) (uploaded|published|live)|finish(ed)? uploading", "gyt_upload",
                    "downloading|downloaded|download|offline|saved to", "gyt_download",
                    "[\\d,.]+k? (new )?subscribers|subscriber milestone|new subscribers?|subscribed to (you|your channel)|[\\d,.]+k? views|milestone|reached [\\d,.]+", "yt_milestone",
                    "hearted|❤|liked your comment|likes? on your comment|people liked", "yt_heart",
                    "replied|reply|mentioned you|responded|commented|comment", "yt_reply",
                    "premier", "yt_premiere",
                    "is live|live now|went live|going live|streaming|livestream|\\blive\\b", "yt_live",
                    "\\bshorts?\\b", "yt_short",
                    "posted (a |an )?(new )?video|uploaded|new video|recommended|for you|watch", "yt_video",
                    "posted|poll|community|new post", "yt_post"},
            {"reddit", "",
                    "upvotes?|karma|awards?|awarded", "rd_upvote", "replied|reply|commented|mentioned you|u/\\S+ said", "comment", "trending|popular|recommended|you might like|hot in|new in r/|r/", "rd_trending"},
            {"com\\.linkedin", "",
                    "viewed your profile|profile views?|appeared in [\\d,]+ searches|searched for you|who.s viewed", "li_profile_view",
                    "\\bjobs?\\b|hiring|apply|applicants?|recruiter|application", "li_job"},
            {"com\\.google\\.android\\.apps\\.youtube\\.music", "", "downloading|download|offline", "gyt_download"},
            {"com\\.google\\.android\\.dialer", "", "call screen|screened|spam|suspected", "gphone_screen", "voicemail", "voicemail", "missed", "missed_call"},
            {"com\\.openai\\.chatgpt|com\\.anthropic\\.claude|ai\\.perplexity|com\\.microsoft\\.copilot|com\\.deepseek|ai\\.x\\.grok|ai\\.mistral|com\\.facebook\\.stella|com\\.meta\\.ai|com\\.google\\.android\\.apps\\.bard", "",   // AI assistants (ChatGPT, Claude, Gemini, Perplexity, Copilot, DeepSeek, Grok, Le Chat, Meta AI): what finished
                    "deep research|research (report|is ready|complete|done|finished)|report is ready|\\bsources\\b", "ai_research",
                    "\\bvideos?\\b|\\bsora\\b|\\bveo\\b", "ai_video",
                    "images?|pictures?|photos?|drawing|artwork|imagine|\\bart\\b", "ai_image",
                    "\\bcode\\b|coding|pull request|\\bpr\\b|commit|\\bbuild\\b|deploy|codex|claude code|\\brepo\\b|branch|tests? (passed|failed)", "ai_code",
                    "tasks?\\b|scheduled|routines?|reminder|summary is ready|daily|briefing|\\bagent\\b|finished working|done working|completed|is done", "ai_task"},
            {"com\\.google\\.android\\.googlequicksearchbox|com\\.google\\.android\\.apps\\.bard", "", "gemini|response|replied|answer|ready", "gemini_reply"},
            {"com\\.flow\\.mobile|emochi", "emochi_reply",
                    "image|picture|photo|selfie|\\bpics?\\b|drew|generated|art\\b", "emochi_image"},
            {"ai\\.moescape|moescape", "moe_reply",   // Moescape: "/image you" makes pictures, the film button makes a video
                    "energy (is )?(full|refilled|restored|recharged)|energy refill", "full_charge",
                    "\\d+ ?% off|discount|\\bsale\\b|premium|subscri|limited.time|special offer|\\bdeals?\\b", "sale",
                    "mochi|crystals?|daily (reward|bonus|gift|check.?in|login)|check.?in|claim (your )?|free (mochi|crystals|energy)|rewards?\\b", "gift",
                    "group|room|\\b\\d+ (characters|members?)\\b|everyone in|mentioned you|tagged you", "moe_group",
                    "video|clip|animat", "moe_video",
                    "voice (message|reply|note)|audio|sent (you )?a voice|music|song|track|🎤|🔊|🎙|🎵|🎶", "moe_voice",
                    "sent (you )?(a |an )?(new )?(image|picture|photo|selfie|pic)|(images?|pictures?|art|artwork|creation|fan ?art) (is |are )?(ready|done|finished)|generation (is )?(complete|done|finished)|generated (an? )?(image|picture)|^\\W*\\[?(image|picture|photo)s?\\]?\\W*$|📷|🖼|📸", "moe_image"},
            {"com\\.hiwaifu\\.app|hiwaifu", "waifu_reply",
                    "energy (is )?(full|refilled|restored|recharged)|energy refill", "full_charge",
                    "\\d+ ?% off|discount|\\bsale\\b|premium|subscri|limited.time|special offer|\\bdeals?\\b", "sale",
                    "mochi|crystals?|daily (reward|bonus|gift|check.?in|login)|check.?in|claim (your )?|free (mochi|crystals|energy)|rewards?\\b", "gift",
                    "group|room|\\b\\d+ (characters|members?)\\b|interacting with|everyone in", "waifu_group",
                    "sent (you )?(a |an )?(new )?(image|picture|photo|selfie|pic)|^\\W*\\[?(image|picture|photo)\\]?\\W*$|^\\W*(image|picture|photo)\\W*$|mood (picture|pic|image|photo)|scene from|new scene|drew you|generated (an? )?(image|picture)|📷|🖼|📸", "waifu_image"},   // only a picture actually sent, not a character talking about one
            {"com\\.janitor\\.ai|janitorai", "janitor_reply",
                    "new (story|stories|character|bot|world|chapter)|trending|for you|recommended|check out|just (created|published|launched)|creators? you follow|popular", "janitor_story"},
            {"com\\.instagram\\.android", "ig_dm",
                    "took a screenshot|screenshot", "ig_screenshot", "vanish mode|vanish", "ig_vanish", "message request|wants to send you a message|requested to message", "ig_message_request",
                    "requested to follow|follow request", "ig_follow_request", "close friends", "ig_close_friends", "replied to your story|reacted to your story|liked your story", "ig_story_reply",
                    "mentioned you in (their|a|his|her) story|mentioned you in story", "ig_mention_story", "tagged you", "ig_tag", "collab|invited you to (be a )?collaborat|co-author", "ig_collab",
                    "remix", "ig_remix", "original audio|used your audio|your audio", "ig_reel_audio", "highlight", "ig_highlight", "broadcast channel|\\bchannel\\b", "ig_broadcast",
                    "\\bnote\\b|notes", "ig_note", "is live|went live|started a live|live video|live now|going live", "ig_live", "liked your comment", "ig_comment_like",
                    "liked your (photo|post|reel|video)|liked your|likes your", "ig_like_double_tap", "commented|replied to your comment|comment", "comment",
                    "started following|followed you", "follow", "(added|posted) (a|to their) story|new story|stories|story", "ig_story", "\\breels?\\b", "ig_reel",
                    "posted \\d+ (photos|videos|posts)|carousel", "ig_carousel", "posted|new post|shared a post|shared a photo", "ig_post", "sent you|messaged you|message|typing", "ig_dm"},
            {"com\\.snapchat\\.android", "sc_chat",
                    "screenshot", "sc_screenshot", "replayed", "sc_replay", "opened your", "sc_opened", "streak.*(end|expir|about to|soon|lose|losing)|hourglass|⌛", "sc_streak_ending",
                    "streak|🔥", "sc_streak", "snap map|on the map|shared (their|a) location|location", "sc_snap_map", "spotlight", "sc_spotlight", "group story|shared story|private story", "sc_group_story",
                    "added to (their|a) story|posted to (their|a) story|story|stories", "sc_story", "my ai", "sc_my_ai", "calling|video chat|voice call|is ringing", "sc_call",
                    "memories|flashback|years? ago|on this day", "sc_memories", "snapscore|\\bscore\\b|trophy|charm", "sc_snapscore", "\\blens\\b|lenses|filter", "sc_lens", "bitmoji|is typing", "sc_bitmoji",
                    "added you|quick add|accepted your|friend request", "sc_added", "video snap|sent you a video", "sc_snap_video", "\\bsnaps?\\b", "sc_snap_photo", "chat|message|sent you", "sc_chat"},
            {"com\\.discord", "dc_dm",
                    "@everyone|@here", "dc_everyone", "friend request|accepted your friend|wants to be friends", "dc_friend_request", "\\bstage\\b", "dc_stage",
                    "is live|go live|started streaming|is streaming|streaming", "dc_stream_live", "left (the )?voice|disconnected", "dc_voice_leave", "joined (the )?voice|in voice|voice channel|hopped in", "dc_voice_join",
                    "incoming call|is calling|calling you|started a call", "dc_call", "\\bevent\\b|starting soon|is starting|scheduled", "dc_event", "reacted|reaction", "dc_reaction",
                    "\\bthread\\b|threads", "dc_thread", "forum|new post", "dc_forum", "boost", "dc_boost", "nitro|sent you a gift|gift", "dc_nitro_gift",
                    "activity|is playing|started playing|watch together", "dc_activity", "soundboard", "dc_soundboard", "highlight|popular|trending", "dc_highlights",
                    "is online|came online|now online", "dc_online", "\\brole\\b|roles", "dc_role", "mentioned you|replied to you|@\\w", "dc_mention", "#[\\w-]|\\bin \\S+ ·", "dc_server"},
            {"org\\.telegram|challegram|nekogram|nekox|telegram", "tg_message",
                    "secret chat", "tg_secret_chat", "self-destruct|auto-delete|disappearing", "tg_self_destruct", "live story|is live|live stream|livestream", "tg_live_story",
                    "voice chat|video chat|group call", "tg_voice_chat", "video message|round video", "tg_video_message", "voice message|🎤|audio message", "tg_voice_message",
                    "\\bquiz\\b", "tg_quiz", "\\bpoll\\b", "tg_poll", "\\bstars?\\b|⭐", "tg_stars", "\\bgift|collectible", "tg_gift", "stor(y|ies)", "tg_story",
                    "scheduled", "tg_scheduled", "reminder", "tg_reminder", "\\bbot\\b|@\\w+bot", "tg_bot", "mini app|web app|\\bgame\\b|🎮", "tg_mini_app", "boost", "tg_boost",
                    "premium", "tg_premium", "saved messages", "tg_saved", "\\btopic\\b|topics", "tg_topic", "sticker", "tg_sticker", "reacted|reaction", "tg_reaction",
                    "live location|shared (a |their )?location|location", "tg_location_live", "joined telegram|is on telegram|now on telegram", "tg_joined", "\\bchannel\\b|\\bviews\\b|subscribers|posted", "tg_channel_post"},
            {"com\\.whatsapp|whatsapp", "",
                    "missed video call", "wa_missed_call", "missed (voice )?calls?", "wa_missed_call", "incoming video call|video call|📹 calling", "wa_video_call",
                    "incoming (voice )?call|ongoing (voice )?call|calling…|calling\\.\\.\\.|\\bringing\\b|voice call", "wa_call", "security code|end-to-end|encrypted", "wa_e2ee",
                    "disappearing", "wa_disappearing", "view once", "wa_view_once", "replied to your (status|message|comment)|replied to you\\b|reply to your message", "wa_reply", "status update|posted a status|replied to your status|\\bstatus\\b", "wa_status",
                    "\\bchannels?\\b|📢", "wa_channel", "communit(y|ies)", "wa_community", "📊|\\bpoll\\b", "wa_poll", "reacted|reaction", "wa_reaction",
                    "live location", "wa_live_location", "📍|\\blocation\\b", "wa_location", "📅|\\bevent\\b", "wa_event", "payment|💸|sent you (₹|\\$|€|£)", "wa_payment",
                    "pinned", "wa_pinned", "this message was deleted|was deleted", "wa_deleted", "mentioned you", "wa_mention", "🎤|voice message|\\baudio\\b", "wa_voice",
                    "video (message|note)", "wa_video_note", "📷|\\bphotos?\\b", "wa_photo", "🎥|📹|\\bvideos?\\b|\\bgif\\b", "wa_video", "📄|📎|\\bdocuments?\\b|\\.pdf\\b", "wa_document",
                    "sticker", "wa_sticker", "👤|contact card", "wa_contact"},
            {"com\\.facebook\\.(orca|mlite)|messenger", "ms_message",
                    "vanish mode|vanish", "ms_vanish", "screenshot", "ms_screenshot", "reacted|reaction", "ms_reaction", "\\bpoll\\b|voted", "ms_poll", "\\bplans?\\b|\\bevent\\b|reminder", "ms_plan",
                    "live location|location", "ms_location_live", "\\broom\\b|joined the (call|room)|group call", "ms_room", "watch together|watching together|started watching", "ms_watch_together", "nickname", "ms_nickname",
                    "\\btheme\\b|changed the (chat )?colou?r|changed the emoji|quick reaction", "ms_theme", "end-to-end|encrypted", "ms_e2ee", "\\bnote\\b|notes", "ms_note", "\\bgame\\b|challenged you|beat your score", "ms_game",
                    "sent you (\\$|₹|€|£)|payment|\\bpaid\\b", "ms_payment", "voice message|audio clip|voice clip", "ms_voice", "\\bseen\\b|read your", "ms_seen", "missed (video )?call|is calling|video chat", "video_call"},
    };
    private static final java.util.regex.Pattern[] APP_PKG = new java.util.regex.Pattern[APP_FEATURES.length];
    private static final java.util.regex.Pattern[][] APP_WORDS = new java.util.regex.Pattern[APP_FEATURES.length][];
    static {
        for (int a = 0; a < APP_FEATURES.length; a++) {
            APP_PKG[a] = java.util.regex.Pattern.compile(APP_FEATURES[a][0]);
            APP_WORDS[a] = new java.util.regex.Pattern[(APP_FEATURES[a].length - 2) / 2];
            for (int i = 0; i < APP_WORDS[a].length; i++) APP_WORDS[a][i] = java.util.regex.Pattern.compile(APP_FEATURES[a][2 + i * 2]);
        }
    }
    /** the feature animation for Instagram, Snapchat, Discord, Telegram and Messenger notifications; "" for other apps */
    /** one plain space between words: real notifications carry double spaces, line breaks, no-break and thin spaces ("Close  Friends", "Close\u00a0Friends") */
    static String sp(String v) { return v == null ? null : SPACES.matcher(v).replaceAll(" ").trim(); }
    private static final java.util.regex.Pattern SPACES = java.util.regex.Pattern.compile("[\\s\\u00a0\\u2000-\\u200b\\u202f\\u205f\\u3000]+");
    static String appFeature(String pkg, String title, String text) {
        title = sp(title); text = sp(text);
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US), t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US);
        for (int a = 0; a < APP_FEATURES.length; a++) {
            if (!APP_PKG[a].matcher(p).find()) continue;
            for (int i = 0; i < APP_WORDS[a].length; i++) if (APP_WORDS[a][i].matcher(t).find()) return APP_FEATURES[a][3 + i * 2];
            return APP_FEATURES[a][1];
        }
        return "";
    }
    /** every word alternative must start a word: "rain" is not in "train" or "brain", "gate " is not in "navigate ", "party" is not in "third-party" */
    static String bounded(String re) {
        StringBuilder out = new StringBuilder(), alt = new StringBuilder(); int depth = 0;
        for (int i = 0; i <= re.length(); i++) {
            char c = i < re.length() ? re.charAt(i) : '|';
            if (c == '\\' && i + 1 < re.length()) { alt.append(c).append(re.charAt(++i)); continue; }
            if (c == '(') depth++; else if (c == ')') depth--;
            if (c == '|' && depth == 0) {
                if (out.length() > 0) out.append('|');
                if (alt.length() > 0 && (Character.isLetterOrDigit(alt.charAt(0)) || alt.charAt(0) == '(' && (alt.length() < 2 || alt.charAt(1) != '?'))) out.append("(?<![\\p{L}\\d-])");
                out.append(alt); alt.setLength(0);
            } else alt.append(c);
        }
        return out.toString();
    }
    private static final java.util.regex.Pattern[][] ANIM_P = new java.util.regex.Pattern[2][];
    static {
        String[][][] all = {ANIM_WORDS, ANIM_APPS};
        for (int k = 0; k < 2; k++) { ANIM_P[k] = new java.util.regex.Pattern[all[k].length]; for (int i = 0; i < all[k].length; i++) ANIM_P[k][i] = java.util.regex.Pattern.compile(k == 0 ? bounded(all[k][i][0]) : all[k][i][0]); }
    }

    // ---------------- chat messages: the words are your friend's, not the app's ----------------
    /** In a chat only the app's own wording picks a feature ("Reacted ❤ to your message", "🎤 Voice message", "sent you a Snap"),
     *  never what the person wrote: "my streak is ending lol" in a Snapchat chat is a chat, not a streak warning.
     *  {package pattern, default, pattern (at the start of the message, after the sender's name), animation, …} */
    private static final String[][] CHAT_FEATURES = {
            {"com\\.instagram\\.android", "ig_dm",
                    "^(replied to|reacted .{0,12}to|liked) your story", "ig_story_reply", "^mentioned you in (their|a|his|her) story", "ig_mention_story",
                    "^(sent|shared) (you )?(a reel|.{1,30}'s reel)", "ig_reel", "^(sent|shared) (you )?(a post|.{1,30}'s post)", "ig_post",
                    "^(reacted .{0,12}to your message|liked (a|your) message)", "reaction", "^took a screenshot", "ig_screenshot", "^(turned on |is in )?vanish mode", "ig_vanish",
                    "^(replied to|reacted .{0,12}to|liked) your note", "ig_note", "^(wants to send you a message|sent you a message request)", "ig_message_request",
                    "^(started|is starting) a video chat|^missed (a )?video chat", "video_call", "^sent (you )?a voice message|^🎤", "voicemail",
                    "^sent (you )?a video\\b", "video", "^sent (you )?(a |an )?(photo|attachment)", "photo"},
            {"com\\.snapchat\\.android", "sc_chat",
                    "^(sent|sent you) (a )?video snap", "sc_snap_video", "^(sent|sent you) (a )?snap\\b", "sc_snap_photo", "^(took a screenshot|screenshotted)", "sc_screenshot",
                    "^replayed your snap", "sc_replay", "^opened your (snap|chat)", "sc_opened", "^is typing", "sc_bitmoji",
                    "^(is sharing|shared|sent( you)?) (their |a |your )?(live )?location", "sc_snap_map", "^(is calling|started a (video|voice) (chat|call))", "sc_call",
                    "^(sent|shared) (you )?(a |their )?story", "sc_story"},
            {"com\\.discord", "dc_dm", "@everyone|@here", "dc_everyone"},
            {"org\\.telegram|challegram|nekogram|nekox|telegram", "tg_message",
                    "^🎤|^voice message", "tg_voice_message", "^📹 ?video message|^video message", "tg_video_message", "^(📊 ?)?quiz\\b", "tg_quiz", "^(📊 ?)?poll\\b", "tg_poll",
                    "^(📍 ?)?(live )?location\\b|^📍", "tg_location_live", "^(\\S{1,4} )?sticker\\b", "tg_sticker", "^(🎁|(sent you )?a gift\\b)", "tg_gift",
                    "^(⭐|(sent you )?\\d+ stars?\\b)", "tg_stars", "^reacted .{0,12}to your", "tg_reaction", "^(just )?joined telegram|^is (now )?on telegram", "tg_joined",
                    "^(sent you )?(a )?self-destructing", "tg_self_destruct", "^(started|ended) (a )?(video chat|voice chat|live stream|group call)", "tg_voice_chat",
                    "^(🎮|game\\b)", "tg_mini_app", "^(📖 ?)?story$", "tg_story"},
            {"com\\.whatsapp|whatsapp", "wa_message",
                    "^this message was deleted|^you deleted this message", "wa_deleted", "^replied to (you|your message|your status)|^↪|^reply:", "wa_reply", "^reacted .{0,16}to", "wa_reaction", "^(📊 ?)?poll:?", "wa_poll",
                    "^(📍 ?)?live location", "wa_live_location", "^(📍|location\\b)", "wa_location", "^(🎤|🎙)|^voice message|^audio\\b", "wa_voice",
                    "^(📹|🎥) ?video (message|note)|^video (message|note)", "wa_video_note", "^(📷 ?)?(view once|📷 ?photo.{0,4}view once)", "wa_view_once", "^📷|^photo\\b", "wa_photo",
                    "^(🎥|📹|👾)|^video\\b|^gif\\b", "wa_video", "^(📄|📎)|^document\\b", "wa_document", "^(\\S{1,4} )?sticker\\b", "wa_sticker", "^👤|^contact card", "wa_contact",
                    "^📅|^event\\b", "wa_event", "^(💸|sent you (₹|\\$|€|£)|payment\\b)", "wa_payment", "^(pinned|📌)", "wa_pinned", "^(✏️|✏|edited\\b)|\\(edited\\)$", "wa_edited",
                    "(turned (on|off)|changed) .{0,20}disappearing", "wa_disappearing", "^missed video call", "wa_missed_call", "^missed (voice )?call", "wa_missed_call",
                    "^(incoming )?video call", "wa_video_call", "^(incoming )?voice call", "wa_call", "^replied to your status|^(📸 )?status\\b", "wa_status",
                    "security code|end-to-end encrypted", "wa_e2ee", "(^|\\s)@[\\p{L}\\d+]", "wa_mention"},
            {"com\\.facebook\\.(orca|mlite)|messenger", "ms_message",
                    "^reacted .{0,12}to (your|a) message", "ms_reaction", "^(created a poll|voted for|changed (their|the) vote)", "ms_poll", "^(created|updated) (a|the) (plan|event)", "ms_plan",
                    "^(is sharing (their )?live location|shared (their |a )?(live )?location|sent (a|their) location)", "ms_location_live",
                    "^(changed the (chat )?(theme|colou?r|emoji)|set the (quick reaction|emoji))", "ms_theme", "^(set|changed) .{0,30}nickname", "ms_nickname",
                    "^(turned (on|off) )?vanish mode", "ms_vanish", "^took a screenshot", "ms_screenshot", "^sent (a |an )?(voice message|audio( clip)?)|^🎤", "ms_voice",
                    "^(invited you to watch together|started watching)", "ms_watch_together", "^(created|started) a room", "ms_room",
                    "^(started a video chat|is calling|missed (a )?(video )?call)", "video_call", "^(sent|requested) (you )?(\\$|₹|€|£|money|a payment)", "ms_payment",
                    "^(challenged you|beat your score|sent you a game)", "ms_game", "^(replied to|reacted .{0,12}to|liked) your note", "ms_note",
                    "^sent (a |an )?video\\b", "video", "^sent (a |an )?(photo|picture)", "photo"},
    };
    /** any other chat app: the placeholders apps write for things that are not text */
    private static final String[][] CHAT_MEDIA = {
            {"^missed (voice |video )?call", "missed_call"}, {"^reacted .{0,12}to", "reaction"}, {"^(📷 ?photo|photo$|📷)", "photo"}, {"^(🎥|📹)|^video$", "video"},
            {"^(🎤|🎙)|^voice message|^audio$", "voicemail"}, {"^(📍|live location|location$)", "location_on"}, {"^(📄|📎)|^document\\b", "file"}, {"^(👤|📇)|^contact card", "contact"},
            {"^(sent|paid) you (₹|\\$|€|£|rs)", "coin_in"}, {"^is typing", "typing"},
    };
    private static final java.util.regex.Pattern[] CHAT_PKG = new java.util.regex.Pattern[CHAT_FEATURES.length];
    private static final java.util.regex.Pattern[][] CHAT_P = new java.util.regex.Pattern[CHAT_FEATURES.length][];
    private static final java.util.regex.Pattern[] MEDIA_P = new java.util.regex.Pattern[CHAT_MEDIA.length];
    static {
        for (int a = 0; a < CHAT_FEATURES.length; a++) {
            CHAT_PKG[a] = java.util.regex.Pattern.compile(CHAT_FEATURES[a][0]); CHAT_P[a] = new java.util.regex.Pattern[(CHAT_FEATURES[a].length - 2) / 2];
            for (int i = 0; i < CHAT_P[a].length; i++) CHAT_P[a][i] = java.util.regex.Pattern.compile(CHAT_FEATURES[a][2 + i * 2]);
        }
        for (int i = 0; i < CHAT_MEDIA.length; i++) MEDIA_P[i] = java.util.regex.Pattern.compile(CHAT_MEDIA[i][0]);
    }
    /** business texts: "AX-HDFCBK", "VM-AMAZON-S", short codes "57575", "SWIGGY" (their words are the app's, so they can pick a delivery or a payment) */
    static boolean businessSender(String who) {
        String w = who == null ? "" : who.trim();
        return w.matches("[A-Za-z]{2}-[A-Za-z0-9]{3,9}(-[A-Za-z])?") || w.matches("\\d{3,8}") || w.matches("[A-Z][A-Z0-9]{3,10}");
    }
    private static final java.util.regex.Pattern SMS_APP = java.util.regex.Pattern.compile("messaging|mms|sms|android\\.messages|truecaller");   // (also used above)
    /** The animation for one chat message. body: just the newest message; sender: who wrote it; conv: the group or channel name (or ""). */
    static String chatAnim(String pkg, String category, String body, String sender, String conv) {
        body = sp(body); sender = sp(sender); conv = sp(conv);
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US), who = sender == null ? "" : sender.trim(), c = conv == null ? "" : conv.trim();
        String b = body == null ? "" : body.trim().toLowerCase(Locale.US).replace('\u00a0', ' ');
        // "Alice reacted ❤ to your message": the app's sentence starts with the sender's name
        String wl = who.toLowerCase(Locale.US);
        if (!wl.isEmpty() && b.startsWith(wl + " ")) b = b.substring(wl.length() + 1);
        else { int sp = wl.indexOf(' '); if (sp > 1 && b.startsWith(wl.substring(0, sp) + " ")) b = b.substring(sp + 1); }
        if (p.matches(".*(com\\.flow\\.mobile|emochi|com\\.janitor\\.ai|janitorai|com\\.hiwaifu\\.app|hiwaifu|ai\\.moescape|moescape).*")) {
            String f = appFeature(pkg, "", body);
            if (f.matches("gift|sale|full_charge")) f = appFeature(pkg, "", "");   // a character mentioning a gift is still a character talking
            // a HiWaifu room ("haha · 4 Member"): the message comes with the room's name, not the character's
            if (f.equals("waifu_reply") && !c.isEmpty() && !c.equalsIgnoreCase(who)) return "waifu_group";
            // Moescape: in a scene with several characters, someone other than the chat's own character speaks (Kushina in "Ai Hoshino")
            if (f.equals("moe_reply") && !c.isEmpty() && !who.isEmpty() && !c.equalsIgnoreCase(who)) return "moe_group";
            return f;
        }
        if (SMS_APP.matcher(p).find() && (businessSender(who) || businessSender(c))) {   // a shop's or a bank's text: its words tell what happened
            String hit = anim(pkg, category, "", body); return hit.isEmpty() || "message".equals(hit) ? "sms" : hit;
        }
        for (int a = 0; a < CHAT_FEATURES.length; a++) {
            if (!CHAT_PKG[a].matcher(p).find()) continue;
            for (int i = 0; i < CHAT_P[a].length; i++) if (CHAT_P[a][i].matcher(b).find()) return CHAT_FEATURES[a][3 + i * 2];
            if (p.contains("discord") && (c.startsWith("#") || c.contains(" #") || c.contains("›"))) return b.matches("(?s).*@\\w.*") ? "dc_mention" : "dc_server";
            if (p.contains("telegram") && (c.startsWith("📅") || who.startsWith("📅"))) return "tg_reminder";
            if (p.contains("whatsapp")) { for (int i = 0; i < MEDIA_P.length; i++) if (MEDIA_P[i].matcher(b).find()) return CHAT_MEDIA[i][1]; return c.isEmpty() || c.equals(who) ? "wa_message" : c.toLowerCase(Locale.US).contains("community") ? "wa_community" : "wa_group"; }
            for (int i = 0; i < MEDIA_P.length; i++) if (MEDIA_P[i].matcher(b).find()) return CHAT_MEDIA[i][1];
            return CHAT_FEATURES[a][1];
        }
        for (int i = 0; i < MEDIA_P.length; i++) if (MEDIA_P[i].matcher(b).find()) return CHAT_MEDIA[i][1];
        return SMS_APP.matcher(p).find() ? "sms" : "message";
    }
    // ================= what you taught it (Features › Teach an animation) comes before everything =================
    // A rule: this app (+ this kind of notification = its channel) (+ after you tapped this button) (+ these words) → this animation.
    private static String learnedJson = null; private static org.json.JSONArray learnedRules = new org.json.JSONArray();
    private static org.json.JSONArray rules() {
        String j = P.s("learned"); if (j == null) j = "[]";
        if (!j.equals(learnedJson)) { learnedJson = j; try { learnedRules = new org.json.JSONArray(j); } catch (Throwable e) { learnedRules = new org.json.JSONArray(); } }
        return learnedRules;
    }
    static void rulesForTest(String json, String tapPkg, String tap) { learnedJson = null; P.testSet("learned", json); synchronized (LAST_TAP) { LAST_TAP.clear(); if (tapPkg != null) LAST_TAP.put(tapPkg, new Object[]{tap, System.currentTimeMillis()}); } }
    // ================= what the island showed lately (Teach › Recent): in memory only, gone after a restart =================
    private static final java.util.LinkedList<String[]> RECENT = new java.util.LinkedList<>();
    /** remember a notification and the animation it got, with why */
    static void saw(String pkg, String app, String chan, String title, String text, String anim, boolean progress) {
        if (pkg == null || (title == null || title.isEmpty()) && (text == null || text.isEmpty())) return;
        String why = why(pkg, chan, title, text, anim), cid = chanId(chan), tl = title == null ? "" : title;
        synchronized (RECENT) {
            for (java.util.Iterator<String[]> it = RECENT.iterator(); it.hasNext(); ) { String[] r = it.next(); if (r[0].equals(pkg) && chanId(r[2]).equals(cid) && (r[3].equals(tl) || progress && "p".equals(r[9]))) it.remove(); }
            RECENT.addFirst(new String[]{pkg, app == null ? pkg : app, chan == null ? "" : chan, tl, text == null ? "" : text, anim == null ? "" : anim, why, String.valueOf(System.currentTimeMillis()), lastTap(pkg), progress ? "p" : "n"});
            while (RECENT.size() > 40) RECENT.removeLast();
        }
    }
    /** why a notification got its animation: rule (you taught it), tap (the button you tapped), chan (the app's own kind of notification), words (its words and the app), none */
    static String why(String pkg, String chan, String title, String text, String anim) {
        if (anim == null || anim.isEmpty() || "off".equals(anim)) return "none";
        if (!learned(pkg, chan, title, text).isEmpty()) return "rule";
        String h = hint(pkg); if (!h.isEmpty() && h.equals(anim)) return "tap";
        if (!byChannel(pkg, chan, title, text).isEmpty()) return "chan";
        return "words";
    }
    static String recentJson() {
        StringBuilder b = new StringBuilder("[");
        synchronized (RECENT) { for (String[] r : RECENT) { if (b.length() > 1) b.append(','); b.append('{');
            String[] k = {"p", "n", "c", "ti", "tx", "a", "why", "at", "t", "k"};
            for (int i = 0; i < k.length; i++) { if (i > 0) b.append(','); b.append(Json.quote(k[i])).append(':').append(Json.quote(r[i])); }
            b.append('}'); } }
        return b.append(']').toString();
    }
    static void clearRecent() { synchronized (RECENT) { RECENT.clear(); } }

    static String chanId(String chan) { if (chan == null) return ""; int i = chan.indexOf('|'); return i < 0 ? chan : chan.substring(0, i); }
    /** the animation you taught for this notification, "off" for none, or "" when no rule of yours fits (the most specific rule wins) */
    static String learned(String pkg, String chan, String title, String text) {
        title = sp(title); text = sp(text);
        org.json.JSONArray r = rules(); if (r.length() == 0 || pkg == null) return "";
        String t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US), tap = lastTap(pkg), cid = chanId(chan);
        String best = ""; int bestScore = -1;
        for (int i = 0; i < r.length(); i++) {
            org.json.JSONObject o = r.optJSONObject(i); if (o == null || !pkg.equals(o.optString("p"))) continue;
            int score = 0; String c = o.optString("c"), tp = o.optString("t"); org.json.JSONArray w = o.optJSONArray("w");
            if (!c.isEmpty()) { if (!c.equals(cid)) continue; score += 2; }
            if (!tp.isEmpty()) { if (!tap.contains(tp.toLowerCase(Locale.US))) continue; score += 3; }
            boolean ok = true; if (w != null) for (int k = 0; k < w.length(); k++) { String word = w.optString(k).toLowerCase(Locale.US); if (!word.isEmpty() && !t.contains(word)) { ok = false; break; } score++; }
            if (!ok) continue;
            if (score > bestScore) { bestScore = score; best = o.optString("a"); }
        }
        return best;
    }
    private static final java.util.Map<String, Object[]> LAST_TAP = new java.util.HashMap<>();
    /** the last button you tapped in this app (its words), in the last 10 minutes */
    static String lastTap(String pkg) { synchronized (LAST_TAP) { Object[] h = LAST_TAP.get(pkg); return h == null || System.currentTimeMillis() - (Long) h[1] > 10 * 60000L ? "" : (String) h[0]; } }
    /** teaching: the animation the next notification from another app gets, "" when not teaching */
    static String teaching() { return P.l("teachUntil") > System.currentTimeMillis() ? P.s("teachAnim") : ""; }
    /** an app you taught a "after you tap …" rule for: its taps are noticed too */
    static boolean tapRules(String pkg) { org.json.JSONArray r = rules(); for (int i = 0; i < r.length(); i++) { org.json.JSONObject o = r.optJSONObject(i); if (o != null && pkg.equals(o.optString("p")) && !o.optString("t").isEmpty()) return true; } return false; }

    // ================= the notification's own channel decides first =================
    // Apps sort their notifications into channels ("Posting…", "Uploads and downloads", "Incoming calls", "Downloads"…). The channel says
    // what really happened; the words can mislead ("7 min left" in a Chrome download, a friend's name in a title). Ids and names below come from
    // the channels these apps create on a real phone (Instagram, WhatsApp, Snapchat, Discord, Messenger, Telegram, Chrome, Brave, Drive, Gmail,
    // Maps, Play Store, YouTube, Netflix, ChatGPT, Claude, ColorOS clock / weather / recorder …). "@…" = decided by the words in that kind only.
    private static final String[][] CHANNELS = {
            {"com\\.android\\.chrome|com\\.brave\\.browser|com\\.microsoft\\.emmx|org\\.mozilla|com\\.opera|com\\.vivaldi|com\\.duckduckgo|sbrowser|com\\.kiwibrowser", "^downloads\\||active downloads|^download", "@dl"},
            {"com\\.android\\.chrome|com\\.brave\\.browser|com\\.microsoft\\.emmx|org\\.mozilla|com\\.opera|com\\.vivaldi|com\\.duckduckgo|sbrowser|com\\.kiwibrowser", "completed_downloads|completed downloads", "download"},
            {"com\\.android\\.chrome|com\\.brave\\.browser|com\\.microsoft\\.emmx|org\\.mozilla|com\\.opera|com\\.vivaldi|com\\.duckduckgo|sbrowser|com\\.kiwibrowser", "^media\\||playing media", "video"},
            {"com\\.android\\.chrome|com\\.brave\\.browser|com\\.microsoft\\.emmx|org\\.mozilla|com\\.opera|com\\.vivaldi|com\\.duckduckgo|sbrowser|com\\.kiwibrowser", "webrtc|camera and microphone", "cam_on"},
            {"com\\.android\\.chrome|com\\.brave\\.browser|com\\.microsoft\\.emmx|org\\.mozilla|com\\.opera|com\\.vivaldi|com\\.duckduckgo|sbrowser|com\\.kiwibrowser", "incognito|^private\\|", "@private"},
            {"com\\.instagram\\.android", "ig_posting_status|^uploads\\||posting", "@igpost"},
            {"com\\.instagram\\.android", "ig_direct_requests|message requests", "ig_message_request"}, {"com\\.instagram\\.android", "ig_comment_likes|comment likes", "ig_comment_like"},
            {"com\\.instagram\\.android", "^ig_likes\\||^likes$", "ig_like_double_tap"}, {"com\\.instagram\\.android", "ig_heads_up_comments", "comment"},
            {"com\\.instagram\\.android", "ig_new_followers|ig_friends_on_instagram|ig_connections|new followers|friends on instagram|followers and contacts", "follow"},
            {"com\\.instagram\\.android", "ig_private_user_follow_request|accepted follow requests", "follow"}, {"com\\.instagram\\.android", "ig_live_videos|live videos", "ig_live"},
            {"com\\.instagram\\.android", "ig_highlights|highlights", "ig_highlight"}, {"com\\.instagram\\.android", "ig_photos_of_you|ig_likes_and_comments_on_photos_of_you|photos of you", "ig_tag"},
            {"com\\.instagram\\.android", "ig_mentions_in_bio|mentions in bio", "mention"}, {"com\\.instagram\\.android", "ig_direct_video_chat|video calls", "video_call"},
            {"com\\.instagram\\.android", "ig_reminders|reminders", "reminder"}, {"com\\.instagram\\.android", "ig_shopping_drops|shopping drops", "shopping_bag"},
            {"com\\.instagram\\.android", "ig_view_counts|view counts", "ig_reel"}, {"com\\.instagram\\.android", "ig_alerts|^alerts$", "security"},
            {"com\\.instagram\\.android", "ig_product_announcements|product announcements", "bell_badge"}, {"com\\.instagram\\.android", "ig_support_requests", "warning"},
            {"com\\.instagram\\.android", "ig_first_posts_and_stories|first posts and stories", "@igfirst"},
            {"com\\.whatsapp", "sending_media|sending media", "@wamedia"}, {"com\\.whatsapp", "chat_history_backup|chat history backup", "sync"}, {"com\\.whatsapp", "failure_notifications", "warning"},
            {"com\\.whatsapp", "media_playback", "wa_voice"}, {"com\\.whatsapp", "group_join_requests|group join requests", "wa_community"}, {"com\\.whatsapp", "^reminders@", "reminder"},
            {"com\\.whatsapp", "critical_app_alerts", "security"},
            {"com\\.snapchat\\.android", "\\|reactions$", "reaction"}, {"com\\.snapchat\\.android", "stories in discover|story reminders", "sc_story"}, {"com\\.snapchat\\.android", "new friend suggestions|added you", "sc_added"},
            {"com\\.snapchat\\.android", "\\|memories$", "sc_memories"}, {"com\\.snapchat\\.android", "\\|typing$", "sc_bitmoji"}, {"com\\.snapchat\\.android", "spotlight snaps", "sc_spotlight"},
            {"com\\.snapchat\\.android", "trending lenses", "sc_lens"},
            {"com\\.discord", "^directmessages", "dc_dm"}, {"com\\.discord", "^calls\\|", "dc_call"}, {"com\\.discord", "^friendrequests", "dc_friend_request"}, {"com\\.discord", "^reactions", "dc_reaction"},
            {"com\\.discord", "^guildeventlive", "dc_event"}, {"com\\.discord", "^stagelive", "dc_stage"}, {"com\\.discord", "^forumthreadcreated", "dc_forum"},
            {"com\\.discord", "voice_activity|mediaconnections", "dc_voice_join"}, {"com\\.discord", "^social\\|", "dc_online"}, {"com\\.discord", "gaming", "dc_activity"},
            {"com\\.discord", "playcore-assetpacks|file downloads", "@dl"},
            {"com\\.facebook\\.(orca|mlite)", "_250_calls|_749_voip|_750_voip", "video_call"}, {"com\\.facebook\\.(orca|mlite)", "_550_friend_requests", "follow"},
            {"com\\.facebook\\.(orca|mlite)", "_500_reminders", "ms_plan"}, {"com\\.facebook\\.(orca|mlite)", "_610_communities", "mention"}, {"com\\.facebook\\.(orca|mlite)", "_800_live_location", "ms_location_live"},
            {"com\\.facebook\\.(orca|mlite)", "_400_stories", "story"}, {"com\\.facebook\\.(orca|mlite)", "_270_admin", "bell_badge"},
            {"org\\.telegram|telegram", "^0channel_channels", "tg_channel_post"}, {"org\\.telegram|telegram", "internal notifications|^other\\d", "bell_badge"},
            {"com\\.google\\.android\\.apps\\.docs", "content_sync|uploads and downloads|syncing updates", "@gdrive"}, {"com\\.google\\.android\\.apps\\.docs", ":comments|^comments\\||\\|comments$", "gd_comment"},
            {"com\\.google\\.android\\.apps\\.docs", ":shares|shared items", "gd_share"}, {"com\\.google\\.android\\.apps\\.docs", "access_requests|requests for access", "gd_access"},
            {"com\\.google\\.android\\.apps\\.docs", ":approvals|approvals", "todo"}, {"com\\.google\\.android\\.apps\\.docs", "scan_downloads|scan downloads|account_updates", "security"},
            {"com\\.google\\.android\\.apps\\.photos", "backup|upload", "@gphotos"}, {"com\\.google\\.android\\.apps\\.photos", "memor|creation|highlight", "gp_memories"},
            {"com\\.google\\.android\\.apps\\.photos", "free up|storage", "gp_free_space"}, {"com\\.google\\.android\\.apps\\.photos", "shar", "share"},
            {"com\\.google\\.android\\.apps\\.nbu\\.files", "music_channel|media playback", "music_note"},
            {"com\\.google\\.android\\.gm$", "conference\\.(call|ongoing_call|knock)|incoming calls|ongoing call|requests to join", "gmeet_call"}, {"com\\.google\\.android\\.gm$", "missed_call|missed calls", "missed_call"},
            {"com\\.google\\.android\\.gm$", "attachments", "@dl"}, {"com\\.google\\.android\\.gm$", "account_updates|account updates", "security"}, {"com\\.google\\.android\\.gm$", "account_transfer|device-to-device", "sync"},
            {"com\\.google\\.android\\.calendar", "tasks|overdue", "gtasks_done"}, {"com\\.google\\.android\\.calendar", "reminders|calendar notifications", "gcal_event"},
            {"com\\.google\\.android\\.apps\\.maps", "location sharing", "gmaps_location_share"}, {"com\\.google\\.android\\.apps\\.maps", "offline maps", "gmaps_offline"},
            {"com\\.google\\.android\\.apps\\.maps", "time to leave|continue your trip|commute|traffic", "gmaps_leave"}, {"com\\.google\\.android\\.apps\\.maps", "transit", "bus"},
            {"com\\.google\\.android\\.apps\\.maps", "parking", "parking"}, {"com\\.google\\.android\\.apps\\.maps", "messages from businesses", "message"},
            {"com\\.google\\.android\\.apps\\.maps", "milestones|badges", "trophy"}, {"com\\.google\\.android\\.apps\\.maps", "write reviews|reviews", "comment"},
            {"com\\.google\\.android\\.apps\\.maps", "share & tag photos|tag photos", "photo"}, {"com\\.google\\.android\\.apps\\.maps", "^1_foreground|navigation", "map"},
            {"com\\.android\\.vending", "updates-completed|updates completed|auto-open|app auto open", "gplay_installed"}, {"com\\.android\\.vending", "updates-available|updates available|^required", "gplay_update"},
            {"com\\.android\\.vending", "play-protect|play protect|security-and-errors|security and errors", "gplay_protect"}, {"com\\.android\\.vending", "wishlist|payments-deals|deals", "sale"},
            {"com\\.android\\.vending", "game-streaks|gaming|leagues|play-games|community", "game"}, {"com\\.android\\.vending", "open-app-reminders", "reminder"}, {"com\\.android\\.vending", "maintenance", "system_update"},
            {"com\\.google\\.android\\.googlequicksearchbox", "^7[12]\\||weather", "umbrella"}, {"com\\.google\\.android\\.googlequicksearchbox", "^73\\||public alerts", "emergency"},
            {"com\\.google\\.android\\.googlequicksearchbox", "^74\\||news & stories", "news"}, {"com\\.google\\.android\\.googlequicksearchbox", "^75\\||sports", "trophy"},
            {"com\\.google\\.android\\.googlequicksearchbox", "gemini|convmode|chat responses", "gemini_reply"}, {"com\\.google\\.android\\.googlequicksearchbox", "download", "@dl"},
            {"com\\.google\\.android\\.googlequicksearchbox", "screenshot", "screenshot"},
            {"com\\.google\\.android\\.youtube$", "^1\\||subscriptions", "@yt:yt_video"}, {"com\\.google\\.android\\.youtube$", "^2\\||livestreams", "@yt:yt_live"}, {"com\\.google\\.android\\.youtube$", "^3\\||comments and replies", "@yt:yt_reply"},
            {"com\\.google\\.android\\.youtube$", "^10\\||sent from tv", "cast"}, {"com\\.google\\.android\\.youtube$", "^11\\||sharing and messages", "share"}, {"com\\.google\\.android\\.youtube$", "^12\\||requested updates", "bell_badge"},
            {"com\\.google\\.android\\.youtube$", "offline|download", "gyt_download"}, {"com\\.google\\.android\\.youtube$", "upload", "gyt_upload"},
            {"com\\.google\\.android\\.dialer", "missed_call|missed calls", "missed_call"}, {"com\\.google\\.android\\.dialer", "voicemail", "voicemail"},
            {"com\\.google\\.android\\.apps\\.messaging", "bugle_broadcast|background tasks", "sync"},
            {"com\\.netflix\\.mediaclient", "download", "download"}, {"com\\.netflix\\.mediaclient", "playback", "tv"}, {"com\\.netflix\\.mediaclient", "mdx|cast", "cast"}, {"com\\.netflix\\.mediaclient", "game", "game"},
            {"com\\.tumblr", "^answer|^ask\\||^replies", "comment"}, {"com\\.tumblr", "^notes|conversational_notes", "like"}, {"com\\.tumblr", "^followers", "follow"}, {"com\\.tumblr", "^uploads", "upload"},
            {"com\\.anthropic\\.claude", "voice_mode", "mic_on"}, {"com\\.anthropic\\.claude", ".", "@yt:ai"},
            {"com\\.openai\\.chatgpt", "image_gen", "photo"}, {"com\\.openai\\.chatgpt", "jawbone|tasks", "todo"}, {"com\\.openai\\.chatgpt", "group_chats", "message"}, {"com\\.openai\\.chatgpt", "health", "heart_rate"},
            {"com\\.openai\\.chatgpt", ".", "@yt:ai"},
            {"deskclock|alarmclock|\\.clock", "timer_notification|timer notifications|^timer", "hourglass"}, {"deskclock|alarmclock|\\.clock", "stopwatch", "stopwatch"},
            {"deskclock|alarmclock|\\.clock", "next\\.alarm|upcoming alarm", "alarm_clock"}, {"deskclock|alarmclock|\\.clock", "default_city|world clock", "timezone"},
            {"weather", "rain", "umbrella"}, {"soundrecorder|recorder", "recorderservice|audio recording|recording", "mic_on"},
            {"phonemanager|securitycenter", "virus_scan|virus scan", "security"}, {"phonemanager|securitycenter", "abnormal|channel_0", "warning"}, {"heytap\\.cloud|cloud", "storage", "gp_free_space"},
            {"zarchiver|rarlab|winzip|7zip", "progress|background|^za_p", "file"},
            // any other app: the channel's own words
            {".", "download", "@dl"}, {".", "upload|posting|sending media", "@up"}, {".", "backup|backing up", "sync"},
    };
    private static final java.util.regex.Pattern[][] CH_P = new java.util.regex.Pattern[CHANNELS.length][];
    static { for (int i = 0; i < CHANNELS.length; i++) CH_P[i] = new java.util.regex.Pattern[]{java.util.regex.Pattern.compile(CHANNELS[i][0]), java.util.regex.Pattern.compile(CHANNELS[i][1])}; }

    /** "id|name" of a notification channel, lower case, for the table above */
    static String chan(String id, CharSequence name) { return ((id == null ? "" : id) + "|" + (name == null ? "" : name)).toLowerCase(Locale.US); }

    /** the animation the channel decides, or "" when the channel says nothing about what happened */
    static String byChannel(String pkg, String chan, String title, String text) {
        title = sp(title); text = sp(text);
        if (chan == null || chan.length() < 2) return "";
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US), t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US);
        for (int i = 0; i < CHANNELS.length; i++) {
            if (!CH_P[i][0].matcher(p).find() || !CH_P[i][1].matcher(chan).find()) continue;
            String a = CHANNELS[i][2];
            if (a.startsWith("@yt:")) { String f = appFeature(pkg, title, text); return f.isEmpty() ? a.substring(4) : f; }   // YouTube, ChatGPT, Claude: the words pick the kind (a Short, a research report, an image), the channel the fallback
            return a.startsWith("@") ? resolve(a, p, t) : a;
        }
        return "";
    }
    private static String resolve(String kind, String p, String t) {
        String dir = direction(t);
        switch (kind) {
            case "@dl": return "up".equals(dir) ? "upload" : "download";
            case "@up": return "down".equals(dir) ? "download" : "upload";
            case "@gdrive": return "down".equals(dir) || t.contains("offline") ? "gd_download" : "gd_upload";
            case "@gphotos": return t.matches("(?s).*\\b(complete|completed|backed up|done|safely)\\b.*") ? "gp_backup_done" : "gp_backup";
            case "@wamedia": return t.matches("(?s).*\\b(voice|audio)\\b.*|.*🎤.*") ? "wa_voice" : t.contains("status") ? "wa_status" : t.matches("(?s).*\\b(videos?|gif)\\b.*") ? "wa_video" : t.matches("(?s).*\\b(documents?|pdf|file)\\b.*") ? "wa_document" : t.contains("sticker") ? "wa_sticker" : "wa_photo";
            case "@igpost": return igPost(t);
            case "@private": return p.contains("brave") || t.contains("private") ? "private_tabs" : "incognito_tabs";
            case "@igfirst": return t.matches("(?s).*\\bstor(y|ies)\\b.*") ? "ig_story" : t.matches("(?s).*\\breels?\\b.*") ? "ig_reel" : "ig_post";
        }
        return "";
    }
    /** your own Instagram upload: what you tapped decides (Close Friends, Your story, a reel's Share); then the words; a plain post last */
    static String igPost(String t) {
        if (t.contains("close friends")) return "ig_close_friends";
        String h = hint("com.instagram.android"); if (!h.isEmpty()) return h;
        if (t.matches("(?s).*\\bstor(y|ies)\\b.*")) return "ig_story";
        if (t.matches("(?s).*\\bmedia\\b.*")) return "upload";   // "Media uploading…" comes first for stories and posts alike: a plain upload until Instagram says which
        if (t.matches("(?s).*\\breels?\\b.*")) return "ig_reel";
        if (t.matches("(?s).*\\bnotes?\\b.*")) return "ig_note";
        if (t.contains("highlight")) return "ig_highlight";
        if (t.matches("(?s).*\\b\\d+ (photos|videos|items|posts)\\b.*|.*carousel.*")) return "ig_carousel";
        return "ig_post";
    }

    // ================= what you just tapped in the app (the accessibility service sees the button, never what you type) =================
    private static final java.util.Map<String, Object[]> HINTS = new java.util.HashMap<>();
    static final java.util.regex.Pattern WATCH_TAPS = java.util.regex.Pattern.compile("^(com\\.instagram\\.android|com\\.snapchat\\.android|com\\.google\\.android\\.youtube|com\\.whatsapp|com\\.whatsapp\\.w4b|org\\.telegram\\.messenger|com\\.google\\.android\\.apps\\.docs|com\\.google\\.android\\.apps\\.photos|com\\.google\\.android\\.apps\\.nbu\\.files|com\\.android\\.vending)$");
    /** does this tap need the screen's words too (the last "Share" button of a post, a reel, a story)? */
    /** words in a tapped button that already say what it is */
    static final java.util.regex.Pattern TAP_WORDS = java.util.regex.Pattern.compile("(?i)close friends|your story|share|post|send|upload|story|reel|spotlight|status|download");
    static boolean needsScreen(String pkg, String label) { return label != null && label.toLowerCase(Locale.US).matches("(?s).*\\b(share|post|next|send|upload|publish|done)\\b.*"); }
    /** remember what an upload that starts in the next minutes is: the button you tapped and the screen it was on */
    /** adb logcat -s LiquidNotch : what Liquid Notch saw and decided (taps, Instagram's notifications) */
    static void log(String m) { try { android.util.Log.i("LiquidNotch", m); } catch (Throwable ignored) { } }
    static String clicked(String pkg, String label, String screen) { return clicked(pkg, label, screen, true); }
    // ---------- the screen you were last on in an app (its title, what is ticked / selected, its button ids): when an app does not report your tap
    // (Instagram's share buttons did not, on a real phone), the screen you shared from still says what it was ----------
    private static final java.util.Map<String, Object[]> SNAP = new java.util.HashMap<>();
    static void snapshot(String pkg, String screen) { if (pkg != null && screen != null && !screen.trim().isEmpty()) synchronized (SNAP) { SNAP.put(pkg, new Object[]{screen, System.currentTimeMillis()}); } }
    static void snapshotForTest(String pkg, String screen, long at) { synchronized (SNAP) { SNAP.put(pkg, new Object[]{screen, at}); } }
    /** an upload from an app with no tap noticed: what its last screen (within 90 s) says. Ticked / selected rows first ("✓My Story"), then the screen's own title */
    static String fromScreen(String pkg) {
        if (pkg == null || !hint(pkg).isEmpty()) return "";
        Object[] s; synchronized (SNAP) { s = SNAP.get(pkg); }
        if (s == null || System.currentTimeMillis() - (Long) s[1] > 90000L) return "";
        String sc = sp((String) s[0]), lc = sc.toLowerCase(Locale.US);
        StringBuilder ticked = new StringBuilder(); java.util.regex.Matcher m = java.util.regex.Pattern.compile("✓\\s*(\\S+(?: \\S+)?)").matcher(sc); while (m.find()) ticked.append(' ').append(m.group(1));
        String a = clicked(pkg, ("send" + ticked).trim(), sc, false);
        if (a.isEmpty()) {   // the screen's title / its own words
            if (pkg.equals("com.google.android.youtube") && lc.matches("(?s).*\\b(upload video|upload short|add details|create a short|uploading)\\b.*")) a = "gyt_upload";
            else if (pkg.equals("org.telegram.messenger") && lc.matches("(?s).*\\b(post story|share story|who can view this story|story privacy)\\b.*")) a = "tg_story";
            else if (pkg.equals("com.snapchat.android") && lc.matches("(?s).*\\bpost to spotlight\\b.*")) a = "sc_spotlight";
            else if (pkg.startsWith("com.whatsapp") && lc.matches("(?s).*\\b(my status|add status|status privacy)\\b.*")) a = "wa_status";
            if (!a.isEmpty()) synchronized (HINTS) { HINTS.put(pkg, new Object[]{a, System.currentTimeMillis()}); }
        }
        if (!a.isEmpty()) log("screen you shared from in " + pkg + " says -> " + a);
        return a;
    }
    static String clicked(String pkg, String label, String screen, boolean record) {
        label = sp(label); screen = sp(screen);
        String l = label == null ? "" : label.toLowerCase(Locale.US).trim(), sc = screen == null ? "" : screen.toLowerCase(Locale.US);
        if (l.isEmpty()) return "";
        if (record) synchronized (LAST_TAP) { LAST_TAP.put(pkg, new Object[]{l.length() > 60 ? l.substring(0, 60) : l, System.currentTimeMillis()}); }
        String a = "";
        if (pkg.equals("com.instagram.android")) {
            if (l.matches("(?s).*(close friends|close_friend|closefriend|besties|bestie_|best_friends|mejores amigos|amigos próximos|amis proches|enge freunde|amici più stretti|करीबी दोस्त|친한 친구|親しい友達|密友).*")) a = "ig_close_friends";   // its words, its view id (Instagram calls them "besties" inside), other languages
            else if (l.matches("(?s).*\\b(share|post|done|send)\\b.*") && sc.matches("(?s).*✓[^✓]*close friends.*")) a = "ig_close_friends";   // the share sheet: Close Friends was ticked
            else if (l.matches("(?s).*\\b(share|post|done|send)\\b.*") && sc.matches("(?s).*✓[^✓]*your story.*")) a = "ig_story";
            else if (l.matches("(?s).*\\b(your story|share to (your )?story|add to (your )?story)\\b.*|^story$")) a = "ig_story";
            else if (l.matches("(?s).*\\bshare story button\\b.*|.*share_story_button.*")) a = "ig_story";   // the story editor's own Share: a story (Close Friends only when ticked, above)
            else if (l.contains("highlight")) a = "ig_highlight";
            else if (l.matches("(?s).*\\b(share|post|done)\\b.*")) {
                a = sc.matches("(?s).*\\bclose friends\\b.*") && sc.matches("(?s).*\\baudience\\b.*") ? "ig_close_friends" : sc.matches("(?s).*\\bnew reel\\b.*|.*\\breel\\b.*") ? "ig_reel" : sc.matches("(?s).*\\bnew note\\b.*") ? "ig_note" : sc.matches("(?s).*\\bnew post\\b.*") ? "ig_post" : "";
            }
        } else if (pkg.equals("com.snapchat.android")) {
            if (l.matches("(?s).*\\b(my story|add to story|post to story|send to story|story button|my story row)\\b.*")) a = "sc_story"; else if (l.contains("spotlight")) a = "sc_spotlight";
            else if (l.matches("(?s).*\\b(send|post)\\b.*")) a = sc.matches("(?s).*✓[^✓]*spotlight.*") ? "sc_spotlight" : sc.matches("(?s).*✓[^✓]*(my story|story).*") ? "sc_story" : sc.contains("video") ? "sc_snap_video" : "sc_snap_photo";
        } else if (pkg.equals("com.google.android.youtube")) {
            if (l.matches("(?s).*\\b(download|offline)\\b.*") && !l.contains("downloads")) a = "gyt_download";
            else if (l.matches("(?s).*\\b(upload|publish|post|upload short|upload video)\\b.*")) a = "gyt_upload";
        } else if (pkg.startsWith("com.whatsapp")) {
            if (l.matches("(?s).*\\b(send|post)\\b.*") && sc.matches("(?s).*\\b(my status|status)\\b.*") || l.matches("(?s).*\\b(my status|status send|add status)\\b.*")) a = "wa_status";
        } else if (pkg.equals("org.telegram.messenger")) {
            if (l.matches("(?s).*\\b(post story|share story|publish story|add story)\\b.*")) a = "tg_story";
        } else if (pkg.equals("com.google.android.apps.docs")) {   // Google Drive
            if (l.matches("(?s).*\\b(upload|uploads?)\\b.*")) a = "gd_upload"; else if (l.matches("(?s).*\\b(download|available offline|make available offline)\\b.*")) a = "gd_download";
        } else if (pkg.equals("com.google.android.apps.photos")) {
            if (l.matches("(?s).*\\b(back ?up( now)?|turn on backup)\\b.*")) a = "gp_backup"; else if (l.matches("(?s).*\\bfree up\\b.*")) a = "gp_free_space";
        } else if (pkg.equals("com.google.android.apps.nbu.files")) {
            if (l.matches("(?s).*\\b(quick share|nearby share|send)\\b.*")) a = "gf_transfer"; else if (l.matches("(?s).*\\b(clean|free up|delete)\\b.*")) a = "gf_clean";
        } else if (pkg.equals("com.android.vending")) {
            if (l.matches("(?s).*\\b(install|update|update all)\\b.*")) a = "gplay_update";
        }
        if (!a.isEmpty()) synchronized (HINTS) { HINTS.put(pkg, new Object[]{a, System.currentTimeMillis()}); }
        return a;
    }
    /** what you tapped in this app in the last 10 minutes, or "" */
    static String hint(String pkg) {
        synchronized (HINTS) { Object[] h = HINTS.get(pkg); if (h == null) return ""; if (System.currentTimeMillis() - (Long) h[1] > 10 * 60000L) { HINTS.remove(pkg); return ""; } return (String) h[0]; }
    }
    static void hintUsed(String pkg) { synchronized (HINTS) { HINTS.remove(pkg); } }
    /** the upload it was for finished: the hint stays 3 more minutes, for "Your story was shared" and its friends, then goes */
    static void hintDone(String pkg) { synchronized (HINTS) { Object[] h = HINTS.get(pkg); if (h != null) { long left = System.currentTimeMillis() - 7 * 60000L; if ((Long) h[1] < left) h[1] = left; HINTS.put(pkg, new Object[]{h[0], Math.max((Long) h[1], left)}); } } }
    /** for the "taps noticed" check: {app, words, seconds ago, what it means} */
    static String tapsJson() {
        StringBuilder b = new StringBuilder("["); long now = System.currentTimeMillis();
        synchronized (LAST_TAP) { for (java.util.Map.Entry<String, Object[]> e : LAST_TAP.entrySet()) {
            if (b.length() > 1) b.append(',');
            b.append("{\"p\":").append(Json.quote(e.getKey())).append(",\"t\":").append(Json.quote((String) e.getValue()[0])).append(",\"ago\":").append((now - (Long) e.getValue()[1]) / 1000).append(",\"h\":").append(Json.quote(hint(e.getKey()))).append('}'); } }
        return b.append(']').toString();
    }
    static void hintForTest(String pkg, String anim) { synchronized (HINTS) { HINTS.put(pkg, new Object[]{anim, System.currentTimeMillis()}); } }

    /** animations that only say "something is moving": a better one found later replaces them, never the other way round */
    static final java.util.Set<String> GENERIC = new java.util.HashSet<>(java.util.Arrays.asList("", "download", "upload", "file", "sync"));

    /** what is uploading or downloading: what you tapped, the channel, the app's own kinds (a close friends story, a Snap, a Drive file), then download / upload. Never the app's own picture (Chrome is not a globe). */
    static String progressAnim(String pkg, String title, String text) { return progressAnim(pkg, "", title, text); }
    static String progressAnim(String pkg, String chan, String title, String text) {
        title = sp(title); text = sp(text);
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US), t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US);
        String m = learned(pkg, chan, title, text); if (!m.isEmpty()) return m;
        if (p.contains("instagram.android")) return igPost(t);
        String h = hint(p); if (!h.isEmpty()) return h;
        String c = byChannel(pkg, chan, title, text); if (!c.isEmpty()) return c;
        if (p.contains("snapchat")) return t.contains("spotlight") ? "sc_spotlight" : t.contains("story") ? "sc_story" : t.contains("video") ? "sc_snap_video" : t.contains("memor") ? "sc_memories" : "sc_snap_photo";
        if (p.matches(".*(telegram|challegram|nekogram|nekox).*")) return t.contains("video message") ? "tg_video_message" : t.matches("(?s).*\\b(voice|audio)\\b.*") ? "tg_voice_message" : t.contains("story") ? "tg_story" : "up".equals(direction(t)) ? "upload" : "download";
        if (p.contains("discord")) return t.contains("stream") ? "dc_stream_live" : "up".equals(direction(t)) ? "upload" : "download";
        if (p.contains("whatsapp")) return t.matches("(?s).*\\b(backup|backing up|restor\\w*)\\b.*") ? "sync" : resolve("@wamedia", p, t);
        if (p.matches(".*(facebook\\.orca|facebook\\.mlite|messenger).*")) return t.matches("(?s).*\\b(voice|audio)\\b.*") ? "ms_voice" : t.matches("(?s).*\\b(photo|image)s?\\b.*") ? "photo" : t.contains("video") ? "video" : "upload";
        String f = appFeature(pkg, title, text);
        if (!f.isEmpty() && !f.equals("gm_mail") && !f.equals("gd_share") && !f.equals("emochi_reply") && !f.equals("janitor_reply") && !f.equals("waifu_reply") && !f.equals("moe_reply")) return f;   // Drive upload, Photos backup, a Play Store update, an offline map…
        if (t.matches("(?s).*\\b(backup|backing up|syncing|sync)\\b.*")) return "sync";
        if (t.matches("(?s).*\\b(extract\\w*|compress\\w*|unzip\\w*|copying|moving|zipping)\\b.*")) return "file";
        if (t.matches("(?s).*\\b(print|printing)\\b.*")) return "printer";
        if (t.matches("(?s).*\\b(install|installing|updating)\\b.*")) return p.equals("com.android.vending") ? "gplay_update" : "app_updated";   // another store: the plain "app updated", the Play Store one stays the Play Store's
        String d = direction(t);
        return "up".equals(d) ? "upload" : "download";
    }
    /** anim() for any notification: chat messages go through chatAnim(), everything else through the words */
    static String anim(String pkg, String category, String title, String text, String chatBody, String sender, String conv) { return anim(pkg, "", category, title, text, chatBody, sender, conv); }
    /** the channel decides first (what kind of notification it is), then chats by their content, then the app's own features, the words, the app */
    /** AI character chat apps (HiWaifu, Moescape, Emochi, Janitor): their notifications are plain ones (no chat style), so the character,
     *  the room and the message are read from the title and text however the app words them. Returns {who, conv, body} or null. */
    static final java.util.regex.Pattern AI_CHAT = java.util.regex.Pattern.compile("com\\.hiwaifu\\.app|ai\\.moescape|com\\.flow\\.mobile|com\\.janitor\\.ai");
    static final java.util.regex.Pattern AI_PROMO = java.util.regex.Pattern.compile("\\benergy (is )?(full|refilled|restored|recharged)|\\benergy refill|\\d+ ?% off|\\bdiscount|\\bsale\\b|\\bpremium\\b|\\bsubscri|\\blimited.time|\\bspecial offer|\\bmochi\\b|\\bcrystals?\\b|\\bdaily (reward|bonus|gift|check.?in|login)|\\bcheck.?in\\b|\\bclaim (your )?|\\bfree (mochi|crystals|energy)");
    /** Bluetooth: which connect animation fits the device (Apple-style: earbuds pop out of their case, headphones, a speaker, a car).
     *  major / minor = BluetoothClass numbers (0 when unknown). Names win over the class: many earbuds call themselves "headphones". null = the classic icon. */
    static String btLook(String name, int major, int minor) {
        String n = name == null ? "" : name.toLowerCase(Locale.US);
        if (n.matches("(?s).*\\b(buds?\\d*|airpods?|pods|earbuds?|tws|airdots|freebuds|nord ?buds|ear ?\\(|ear ?\\d|redmi ?buds|galaxy ?buds|enco|liberty|life ?p|witty|in-?ear|neckband|bullets)\\b.*|.*(buds|pods)\\b.*")) return "bt_earbuds";
        if (n.matches("(?s).*\\b(car|sync|uconnect|carkit|car ?kit|my ?car|mazda|toyota|honda|hyundai|kia|ford|bmw|audi|vw|skoda|suzuki|maruti|tata|mahindra|nexon|creta|tesla|android ?auto)\\b.*") || minor == 0x0420 || minor == 0x0408) return "bt_car";
        if (n.matches("(?s).*\\b(speaker|soundbar|boom|flip|charge ?\\d|go ?\\d|soundlink|soundcore (motion|flare)|partybox|stone|rockerz ?\\d{3}s|echo|home ?pod|nest)\\b.*") || minor == 0x0414) return "bt_speaker";
        if (n.matches("(?s).*\\b(headphones?|wh-?\\d+\\w*|qc ?\\d+|quietcomfort|studio|max|over.?ear|on.?ear|momentum|xm\\d|rockerz|bassheads|tune ?\\d{3})\\b.*")) return "bt_overear";
        if (major == 0x0400) return "bt_earbuds";   // other audio: most are earbuds today
        return null;
    }
    static String[] aiChat(String pkg, String title, String text) {
        if (pkg == null || !AI_CHAT.matcher(pkg).find()) return null;
        String t = title == null ? "" : sp(title).trim(), b = text == null ? "" : sp(text).trim(), who = t, conv = "";
        if (t.isEmpty() && b.isEmpty()) return null;
        if (AI_PROMO.matcher((t + " " + b).toLowerCase(Locale.US)).find()) return null;   // free Mochi, energy refilled, a sale: the app talking, not a character
        // the app's own name as title ("Moescape", "HiWaifu: AI Chat"): the character is in the text, "Ai Hoshino: hey"
        boolean appTitle = t.isEmpty() || t.toLowerCase(Locale.US).matches("(?s).*\\b(hiwaifu|moescape|emochi|janitor ?ai|new messages?|message)\\b.*") && !t.matches("(?s).*\\b(from|by)\\b.*");
        java.util.regex.Matcher m;
        if ((m = java.util.regex.Pattern.compile("(?i)^(?:new (?:message|reply) from|message from|reply from)\\s+(.{1,40}?)[:!.]?$").matcher(t)).find()) who = m.group(1).trim();
        else if ((m = java.util.regex.Pattern.compile("(?i)^(.{1,40}?)\\s+(?:sent you\\b.*|sent (?:a|an) .*|replied(?: to you)?|messaged you|wrote|says|is typing.*)[:!.…]*$").matcher(t)).find()) who = m.group(1).trim();
        else if (appTitle) who = "";
        // "Name: message" in the text: the speaker; the title is then the chat or room (or the app)
        if ((m = java.util.regex.Pattern.compile("^([^:\\n]{1,32}):\\s+(.+)$", java.util.regex.Pattern.DOTALL).matcher(b)).find() && !m.group(1).matches("(?i).*(https?|\\d{1,2}).*")) {
            String sp2 = m.group(1).trim();
            if (!appTitle && !who.isEmpty() && !who.equalsIgnoreCase(sp2)) conv = who;
            who = sp2; b = m.group(2).trim();
        }
        if (who.isEmpty() && b.isEmpty()) return null;
        return new String[]{who, conv, b.isEmpty() ? t : b};
    }
    static String anim(String pkg, String chan, String category, String title, String text, String chatBody, String sender, String conv) {
        title = sp(title); text = sp(text); chatBody = sp(chatBody); sender = sp(sender); conv = sp(conv);
        String m = learned(pkg, chan, title, chatBody != null ? chatBody : text); if (!m.isEmpty()) return m;
        String tt = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US);
        if (chatBody == null && tt.matches("(?s).*\\bclose (all )?(incognito|private|inprivate) (tabs?|windows?)\\b.*")) return pkg != null && pkg.contains("brave") || tt.contains("private") ? "private_tabs" : "incognito_tabs";   // the "close your private tabs" notification while they are open
        String c = byChannel(pkg, chan, title, text);
        if (c.isEmpty()) c = chatBody != null ? chatAnim(pkg, category, chatBody, sender, conv) : anim(pkg, category, title, text);
        return chatBody != null ? c : ownShare(pkg, title, text, c);   // a chat message is never your own upload
    }
    /** your own story / post / reel notification ("Your story was shared", "Sharing…", "Couldn't post"): the button you tapped a moment ago in that app
     *  (Close Friends, Your story…) says which one it really is. Someone else's story ("asha added to their story") never takes it. */
    /** the animations of each app that the button you tapped may turn into another one of the same app (a story into close friends, a snap into a story…) */
    static final java.util.Map<String, String> OWN_SHARE = new java.util.HashMap<>();
    static {
        OWN_SHARE.put("com.instagram.android", "ig_(story|post|reel|carousel|close_friends|note|highlight)");
        OWN_SHARE.put("com.snapchat.android", "sc_(story|spotlight|snap_photo|snap_video)");
        OWN_SHARE.put("org.telegram.messenger", "tg_story|upload|video|photo");
        OWN_SHARE.put("com.whatsapp", "wa_status|upload"); OWN_SHARE.put("com.whatsapp.w4b", "wa_status|upload");
        OWN_SHARE.put("com.google.android.youtube", "gyt_(upload|download)|upload|download");
    }
    static String ownShare(String pkg, String title, String text, String picked) {
        title = sp(title); text = sp(text);
        if (pkg == null || !OWN_SHARE.containsKey(pkg) || !picked.matches(OWN_SHARE.get(pkg))) return picked;
        String t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US);
        if (t.contains("close friends")) return "ig_close_friends";
        if (t.matches("(?s).*\\b(their|his|her)\\b.*|.*\\bjust (shared|posted)\\b.*|.*\\bnew (story|post|reel) from\\b.*")) return picked;
        if (!t.matches("(?s).*\\b(your|you|sharing|shared|posting|posted|uploading|uploaded|couldn't|could not|failed|retry|ready|done|finish\\w*)\\b.*")) return picked;
        String h = hint(pkg); return h.isEmpty() ? picked : h;
    }
    /** email: a person's mail stays "email"; only a shop's, bank's or airline's wording changes it */
    private static final java.util.Set<String> EMAIL_OK = new java.util.HashSet<>(java.util.Arrays.asList("out_for_delivery", "delivered", "order_placed", "package", "ride", "delivery_food", "refund",
            "coin_in", "coin_out", "bill_due", "boarding", "flight", "train", "bus", "hotel", "security", "key", "system_update", "app_updated", "calendar", "meeting", "missed_call", "voicemail"));
    /** The live-activity animation for a notification: from its words first, then from the kind of app; "" when nothing fits.
     *  "stocks" becomes stocks_up / stocks_down from the words (up, gain, + / down, fall, -). */
    static String anim(String pkg, String category, String title, String text) {
        title = sp(title); text = sp(text);
        String feature = appFeature(pkg, title, text); if (!feature.isEmpty()) return feature;
        String t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US), p = pkg == null ? "" : pkg.toLowerCase(Locale.US);
        String hit = "";
        for (int i = 0; i < ANIM_WORDS.length && hit.isEmpty(); i++) if (ANIM_P[0][i].matcher(t).find()) hit = ANIM_WORDS[i][1];
        if (hit.isEmpty()) {
            if ("call".equals(category) || "missed_call".equals(category)) hit = "missed_call";
            else if ("email".equals(category)) hit = "email";
            else if ("event".equals(category)) hit = "calendar";
            else if ("alarm".equals(category)) hit = "alarm_clock";
            else if ("reminder".equals(category)) hit = "reminder";
            else if ("social".equals(category)) hit = "like";
            else if ("transport".equals(category)) hit = "music_note";
        }
        String app = ""; for (int i = 0; i < ANIM_APPS.length && app.isEmpty(); i++) if (ANIM_P[1][i].matcher(p).find()) app = ANIM_APPS[i][1];
        // the words and the app together: an Amazon parcel "on the way" is a delivery van, a Swiggy "rider is near" is food, an Uber "arriving" is a car
        if ("package".equals(app) && ("delivery_food".equals(hit) || "ride".equals(hit))) hit = "out_for_delivery";
        else if ("delivery_food".equals(app) && ("ride".equals(hit) || "package".equals(hit) || "map".equals(hit))) hit = "delivery_food";
        else if ("ride".equals(app) && ("delivery_food".equals(hit) || "map".equals(hit))) hit = "ride";
        else if ("podcast".equals(app) && ("tv".equals(hit) || "music_note".equals(hit))) hit = "podcast";
        else if ("song_found".equals(app) && ("music_note".equals(hit) || "live".equals(hit) || "video".equals(hit))) hit = "song_found";   // Shazam, SoundHound, Now Playing: a song was found
        if (("email".equals(category) || "email".equals(app) || "gm_mail".equals(app)) && !EMAIL_OK.contains(hit)) hit = "gm_mail".equals(app) ? "gm_mail" : "email";
        if (hit.isEmpty()) hit = app;
        if (hit.isEmpty() && "msg".equals(category)) hit = "message";
        if ("stocks".equals(hit)) hit = t.matches("(?s).*(\\bdown\\b|fell|fall|loss|drop|−|-\\d|red).*") ? "stocks_down" : "stocks_up";
        if ("map".equals(hit) && t.contains("turn left")) hit = "turn_left";
        return hit;
    }

    /** Android 15+ hides OTP messages from apps that read notifications */
    static boolean hidden(String text) {
        String l = text == null ? "" : text.toLowerCase(Locale.US);
        return l.contains("sensitive notification content hidden") || l.contains("sensitive content hidden") || l.contains("content hidden");
    }
    private static final java.util.regex.Pattern MONEY = java.util.regex.Pattern.compile("(?i)(₹|rs\\.?|inr|\\$|€|£)\\s?([0-9][0-9,]*(?:\\.[0-9]{1,2})?)");
    /** "+₹500" (received) or "−₹250" (paid) from a payment / bank message, or "" */
    static String payment(String text, boolean payApp) {
        if (text == null) return "";
        String l = text.toLowerCase(Locale.US);
        boolean in = l.matches("(?s).*\\b(received|credited|added to|got|refund(ed)?|cashback)\\b.*"), out = l.matches("(?s).*\\b(paid|debited|sent|spent|withdrawn|payment of|transferred)\\b.*");
        if (!in && !out) return "";
        if (!payApp && !l.matches("(?s).*\\b(a/c|acct|account|upi|bank|card|wallet)\\b.*")) return "";
        java.util.regex.Matcher m = MONEY.matcher(text); if (!m.find()) return "";
        String cur = m.group(1); if (cur.toLowerCase(Locale.US).startsWith("rs") || cur.equalsIgnoreCase("inr")) cur = "₹";
        return (in && !out ? "+" : "−") + cur + m.group(2);
    }
    /** "up" for uploads / backups / sending, "down" for downloads, "" otherwise */
    static String direction(String lc) {
        if (lc.matches("(?s).*\\b(upload(ing)?|backing up|backup|sending|syncing|sharing)\\b.*")) return "up";
        if (lc.matches("(?s).*\\b(download(ing)?|receiving|install(ing)?|updating|saving)\\b.*")) return "down";
        return "";
    }
    static String left(double seconds) {
        if (seconds <= 0 || Double.isInfinite(seconds) || Double.isNaN(seconds)) return "";
        long s = Math.round(seconds); if (s < 60) return s + " s left"; if (s < 3600) return (s / 60) + " min left"; return (s / 3600) + " h " + (s / 60 % 60) + " min left";
    }
    /** network speed "2.3 MB/s" */
    static String speed(double bytesPerSec) {
        if (bytesPerSec < 1024) return Math.round(bytesPerSec) + " B/s";
        if (bytesPerSec < 1024 * 1024) return Math.round(bytesPerSec / 1024) + " KB/s";
        return String.format(Locale.US, "%.1f MB/s", bytesPerSec / 1024 / 1024);
    }
    /** a goal (football / hockey) or a wicket (cricket) since the last check, or "" */
    static String scoreNews(Match old, Match now) {
        if (old == null || now == null || !now.live()) return "";
        if ("cricket".equals(now.sport)) {
            int w0 = wickets(old.aScore) + wickets(old.bScore), w1 = wickets(now.aScore) + wickets(now.bScore);
            return w1 > w0 ? "Wicket! " + now.line() : "";
        }
        if (!"soccer".equals(now.sport) && !"nhl".equals(now.sport)) return "";
        try { int a0 = Integer.parseInt(old.aScore.trim()), b0 = Integer.parseInt(old.bScore.trim()), a1 = Integer.parseInt(now.aScore.trim()), b1 = Integer.parseInt(now.bScore.trim());
            if (a1 + b1 > a0 + b0) return "GOAL! " + now.line(); } catch (Exception ignored) { }
        return "";
    }
    private static int wickets(String s) { int i = s == null ? -1 : s.indexOf('/'); if (i < 0) return 0; try { return Integer.parseInt(s.substring(i + 1).replaceAll("[^0-9].*$", "")); } catch (Exception e) { return 0; } }

    // ---------------- the app's own files (written by the workflow) ----------------
    static final class Update { long code; String name = "", apk = "", sha256 = "", notes = ""; long size; }
    static Update update(String json) {
        Object o = Json.parse(json); if (!(o instanceof Map)) return null;
        Update u = new Update(); u.code = (long) Json.num(o, 0, "versionCode"); u.name = Json.str(o, "versionName");
        u.apk = Json.str(o, "apk"); u.sha256 = Json.str(o, "sha256").toLowerCase(Locale.US); u.notes = Json.str(o, "notes"); u.size = (long) Json.num(o, 0, "size");
        if (u.code <= 0 || !u.apk.startsWith("https://") || !u.sha256.matches("[0-9a-f]{64}")) return null;
        return u;
    }

    static final class Pic { String file = "", message = ""; long stamp; }
    static Pic pic(String json) { return picOf(Json.parse(json)); }
    static Pic picOf(Object o) {
        if (!(o instanceof Map)) return null;
        Pic p = new Pic(); p.file = Json.str(o, "file"); p.stamp = (long) Json.num(o, 0, "stamp"); p.message = Json.str(o, "message");
        if (p.file.isEmpty() || p.file.contains("/") || p.file.contains("..") || p.stamp <= 0) return null;
        return p;
    }

    /** a screen recorder (Android's own in System UI, OnePlus / OPPO / realme, Xiaomi, Samsung, Vivo…), not a voice recorder */
    static boolean screenRecorder(String pkg, String lc) {
        String p = pkg.toLowerCase(java.util.Locale.US);
        return p.contains("screenrecord") || p.contains("screen_record") || p.contains("smartcapture") || p.contains("screencapture")
            || ((p.contains("systemui") || p.equals("android")) && lc.matches("(?s).*\\b(screen|recording screen|screen recording|screen recorder)\\b.*"));
    }

}
