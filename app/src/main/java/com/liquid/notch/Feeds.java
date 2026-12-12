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
        long fetched;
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
            {"meeting|zoom\\b|google meet|webinar|standup|stand-up", "meeting"}, {"events?\\b|calendar|invited you|invitation", "calendar"}, {"reminder|remind\\b", "reminder"},
            {"tasks?\\b|to-do|todo|checklist", "todo"}, {"alarm", "alarm_clock"}, {"timer\\b", "hourglass"}, {"stopwatch", "stopwatch"},
            {"backup|backed up|sync\\b|synced|syncing|uploaded to drive", "sync"}, {"system update|software update|security update", "system_update"}, {"update available|new version", "app_updated"},
            {"new sign-in|new login|signed in|new device|security alert|suspicious|unusual activity", "security"}, {"password|passkey", "key"}, {"locked\\b|app lock|screen lock|vault\\b|account (is |has been )?locked", "lock"}, {"\\d+ new notifications|new notifications|unread notifications", "bell_badge"},
            {"earthquake|emergency|flood|cyclone|tsunami|amber alert", "emergency"}, {"warning|failed\\b|error\\b", "warning"}, {"rain\\b|raining|rainfall|rainy|storm\\b|thunderstorm|umbrella", "umbrella"},
            {"screenshot", "screenshot"}, {"printing|printer|print job", "printer"}, {"quick share|nearby share|airdrop|received a file", "nearby_share"},
            {"memories|new photos|photos?\\b|album", "photo"}, {"movie|cinema|showtime|multiplex|imax\\b|film\\b", "film"}, {"new season|season \\d|new episode|episode\\b|now streaming|tv show|on tv\\b", "tv"}, {"new video|uploaded a video|premiere|watch now", "video"}, {"podcast", "podcast"}, {"audiobook|chapter\\b", "audiobook"},
            {"breaking news|breaking:|news\\b|headline", "news"}, {"level up|leveled up|levelled up|new level|rewards? (unlocked|earned|ready)|daily reward|game\\b|games\\b|tournament|match found", "game"}, {"won\\b|winner|achievement|trophy|badge\\b", "trophy"},
            {"class\\b|assignment|homework|exams?\\b|lesson|course\\b|quiz\\b", "school"}, {"doorbell|someone is at|at your door", "doorbell"}, {"motion detected|camera detected|smart home|lights (on|off|turned)", "smart_home"},
            {"song (found|recognized|recognised|identified)|we found (the|your) song|is playing near you|tap to see lyrics", "song_found"}, {"translat", "translate"}, {"qr code|scan (the|this|to)\\b", "qr"}, {"watch battery|your watch", "watch"}, {"rocket|liftoff|launch (today|tonight|window)", "rocket"},
    };
    /** app kinds → animation, matched on the package name */
    private static final String[][] ANIM_APPS = {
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
                    "is live|go live|started streaming|is streaming|streaming", "dc_stream_live", "joined (the )?voice|in voice|voice channel|hopped in", "dc_voice_join", "left (the )?voice|disconnected", "dc_voice_leave",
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
                    "disappearing", "wa_disappearing", "view once", "wa_view_once", "status update|posted a status|replied to your status|\\bstatus\\b", "wa_status",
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
    static String appFeature(String pkg, String title, String text) {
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
                    "^this message was deleted|^you deleted this message", "wa_deleted", "^reacted .{0,16}to", "wa_reaction", "^(📊 ?)?poll:?", "wa_poll",
                    "^(📍 ?)?live location", "wa_live_location", "^(📍|location\\b)", "wa_location", "^(🎤|🎙)|^voice message|^audio\\b", "wa_voice",
                    "^(📹|🎥) ?video (message|note)|^video (message|note)", "wa_video_note", "^(📷 ?)?(view once|📷 ?photo.{0,4}view once)", "wa_view_once", "^📷|^photo\\b", "wa_photo",
                    "^(🎥|📹|👾)|^video\\b|^gif\\b", "wa_video", "^(📄|📎)|^document\\b", "wa_document", "^(\\S{1,4} )?sticker\\b", "wa_sticker", "^👤|^contact card", "wa_contact",
                    "^📅|^event\\b", "wa_event", "^(💸|sent you (₹|\\$|€|£)|payment\\b)", "wa_payment", "^(pinned|📌)", "wa_pinned", "^(✏️|✏|edited\\b)", "wa_edited",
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
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US), who = sender == null ? "" : sender.trim(), c = conv == null ? "" : conv.trim();
        String b = body == null ? "" : body.trim().toLowerCase(Locale.US).replace('\u00a0', ' ');
        // "Alice reacted ❤ to your message": the app's sentence starts with the sender's name
        String wl = who.toLowerCase(Locale.US);
        if (!wl.isEmpty() && b.startsWith(wl + " ")) b = b.substring(wl.length() + 1);
        else { int sp = wl.indexOf(' '); if (sp > 1 && b.startsWith(wl.substring(0, sp) + " ")) b = b.substring(sp + 1); }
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
    /** what is uploading or downloading, as the app's own animation: an Instagram story posting is the story ring, a reel the reel, a Snap the Snap */
    static String progressAnim(String pkg, String title, String text) {
        String p = pkg == null ? "" : pkg.toLowerCase(Locale.US), t = ((title == null ? "" : title) + " " + (text == null ? "" : text)).toLowerCase(Locale.US);
        if (p.contains("instagram.android")) return t.contains("story") ? (t.contains("close friends") ? "ig_close_friends" : "ig_story") : t.matches("(?s).*\\breels?\\b.*") ? "ig_reel" : t.contains("note") ? "ig_note" : t.contains("highlight") ? "ig_highlight" : "ig_post";
        if (p.contains("snapchat")) return t.contains("spotlight") ? "sc_spotlight" : t.contains("story") ? "sc_story" : t.contains("video") ? "sc_snap_video" : t.contains("memor") ? "sc_memories" : t.matches("(?s).*\\bsnaps?\\b.*|.*sending.*") ? "sc_snap_photo" : "sc_chat";
        if (p.matches(".*(telegram|challegram|nekogram|nekox).*")) return t.contains("video message") ? "tg_video_message" : t.matches("(?s).*\\b(voice|audio)\\b.*") ? "tg_voice_message" : t.contains("story") ? "tg_story" : t.matches("(?s).*\\b(photo|image)s?\\b.*") ? "photo" : t.contains("video") ? "video" : "file";
        if (p.contains("discord")) return t.contains("stream") ? "dc_stream_live" : "file";
        if (p.contains("whatsapp")) return t.matches("(?s).*\\b(backup|backing up|restor).*") ? "sync" : t.matches("(?s).*\\b(voice|audio)\\b.*") ? "wa_voice" : t.contains("status") ? "wa_status" : t.matches("(?s).*\\b(photo|image)s?\\b.*") ? "wa_photo" : t.contains("video") ? "wa_video" : "wa_document";
        if (p.matches(".*(facebook\\.orca|facebook\\.mlite|messenger).*")) return t.matches("(?s).*\\b(voice|audio)\\b.*") ? "ms_voice" : t.matches("(?s).*\\b(photo|image)s?\\b.*") ? "photo" : t.contains("video") ? "video" : "ms_message";
        String w = anim(pkg, null, title, text);
        return w.equals("message") || w.equals("warning") ? "" : w;
    }
    /** anim() for any notification: chat messages go through chatAnim(), everything else through the words */
    static String anim(String pkg, String category, String title, String text, String chatBody, String sender, String conv) {
        return chatBody != null ? chatAnim(pkg, category, chatBody, sender, conv) : anim(pkg, category, title, text);
    }
    /** email: a person's mail stays "email"; only a shop's, bank's or airline's wording changes it */
    private static final java.util.Set<String> EMAIL_OK = new java.util.HashSet<>(java.util.Arrays.asList("out_for_delivery", "delivered", "order_placed", "package", "ride", "delivery_food", "refund",
            "coin_in", "coin_out", "bill_due", "boarding", "flight", "train", "bus", "hotel", "security", "key", "system_update", "app_updated", "calendar", "meeting", "missed_call", "voicemail"));
    /** The live-activity animation for a notification: from its words first, then from the kind of app; "" when nothing fits.
     *  "stocks" becomes stocks_up / stocks_down from the words (up, gain, + / down, fall, -). */
    static String anim(String pkg, String category, String title, String text) {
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
        else if ("song_found".equals(app) && ("music_note".equals(hit) || "live".equals(hit) || "video".equals(hit))) hit = "song_found";   // Shazam, SoundHound, Now Playing: a song was found
        if (("email".equals(category) || "email".equals(app)) && !EMAIL_OK.contains(hit)) hit = "email";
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
}
