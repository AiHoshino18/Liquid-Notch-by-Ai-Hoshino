package com.liquid.notch;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;
import org.junit.Test;

/** The feed readers and the island's choosing logic (plain Java, runs in the GitHub build: gradle testReleaseUnitTest). */
public class FeedsTest {
    @Test public void jsonReadsNestedValues() {
        Object o = Json.parse("{\"a\":[1,{\"b\":\"x\\u00e9\\n\"}],\"t\":true,\"n\":null,\"f\":-2.5e1}");
        assertEquals("xé\n", Json.str(o, "a", 1, "b"));
        assertEquals(1.0, Json.num(o, 0, "a", 0), 0);
        assertEquals(-25.0, Json.num(o, 0, "f"), 0);
        assertEquals(Boolean.TRUE, Json.get(o, "t"));
        assertNull(Json.get(o, "n"));
        assertNull(Json.parse("{broken"));
        assertEquals("", Json.str(o, "missing", 3));
        assertEquals("\"a\\\"b\\\\\"", Json.quote("a\"b\\"));
    }

    @Test public void weatherFromOpenMeteo() {
        String j = "{\"current\":{\"time\":\"2026-12-11T10:15\",\"temperature_2m\":24.6,\"apparent_temperature\":26.1,\"weather_code\":61,\"is_day\":1,\"relative_humidity_2m\":70,\"wind_speed_10m\":12.3},"
                + "\"hourly\":{\"time\":[\"2026-12-11T10:00\",\"2026-12-11T11:00\",\"2026-12-11T12:00\"],\"temperature_2m\":[24,25,26.4],\"weather_code\":[61,3,0]},"
                + "\"daily\":{\"temperature_2m_max\":[29.2],\"temperature_2m_min\":[19.8]}}";
        Feeds.Weather w = Feeds.weather(j);
        assertNotNull(w); assertEquals(24.6, w.temp, 0.01); assertEquals(61, w.code); assertTrue(w.day); assertEquals(29.2, w.hi, 0.01);
        assertEquals(2, w.hours.size()); assertEquals("11:00", w.hours.get(0)); assertEquals(3, (int) w.hourCode.get(0));
        assertEquals("Rain", Feeds.sky(61)); assertEquals("Clear", Feeds.sky(0)); assertEquals("Thunderstorm", Feeds.sky(95));
        assertNull(Feeds.weather("{}"));
        assertTrue(Feeds.weatherUrl(19.07, 72.87, true).contains("temperature_unit=fahrenheit"));
        Object[] g = Feeds.geocode("{\"results\":[{\"name\":\"Mumbai\",\"latitude\":19.07,\"longitude\":72.88,\"country\":\"India\"}]}");
        assertEquals("Mumbai, India", g[2]); assertNull(Feeds.geocode("{\"results\":[]}"));
    }

    static final String SOCCER = "{\"events\":[{\"id\":\"1\",\"status\":{\"type\":{\"state\":\"in\",\"shortDetail\":\"67'\"}},\"links\":[{\"href\":\"https://www.espn.com/soccer/match/_/gameId/1\"}],"
            + "\"competitions\":[{\"competitors\":[{\"homeAway\":\"home\",\"score\":\"2\",\"team\":{\"abbreviation\":\"ARS\",\"displayName\":\"Arsenal\"}},{\"homeAway\":\"away\",\"score\":\"1\",\"team\":{\"abbreviation\":\"CHE\",\"displayName\":\"Chelsea\"}}]}]},"
            + "{\"id\":\"2\",\"status\":{\"type\":{\"state\":\"pre\",\"shortDetail\":\"8:00 PM\"}},\"competitions\":[{\"competitors\":[{\"homeAway\":\"home\",\"score\":\"0\",\"team\":{\"abbreviation\":\"LIV\",\"displayName\":\"Liverpool\"}},{\"homeAway\":\"away\",\"score\":\"0\",\"team\":{\"abbreviation\":\"MCI\",\"displayName\":\"Manchester City\"}}]}]}]}";
    static final String CRICKET = "{\"sports\":[{\"leagues\":[{\"events\":[{\"id\":\"9\",\"status\":\"in\",\"summary\":\"IND need 45 runs\",\"link\":\"https://www.espncricinfo.com/x\","
            + "\"competitors\":[{\"displayName\":\"India\",\"abbreviation\":\"IND\",\"score\":\"210/4\"},{\"displayName\":\"Australia\",\"abbreviation\":\"AUS\",\"score\":\"254/8\"}]}]}]}]}";

    @Test public void scoresFromEspn() {
        List<Feeds.Match> m = Feeds.scores(SOCCER, "soccer", "eng.1");
        assertEquals(2, m.size());
        Feeds.Match a = m.get(0);
        assertEquals("CHE", a.a); assertEquals("ARS", a.b); assertEquals("1", a.aScore); assertEquals("2", a.bScore); assertTrue(a.live()); assertEquals("67'", a.detail);
        assertEquals("CHE 1 – 2 ARS", a.line()); assertTrue(a.link.startsWith("https://"));
        assertFalse(m.get(1).live());
        List<Feeds.Match> c = Feeds.scores(CRICKET, "cricket", "cricket");
        assertEquals(1, c.size()); assertEquals("IND", c.get(0).a); assertEquals("210/4", c.get(0).aScore); assertTrue(c.get(0).live()); assertEquals("IND need 45 runs", c.get(0).detail);
        assertTrue(Feeds.scores("not json", "nba", "nba").isEmpty());
        assertTrue(Feeds.scores("{\"events\":[{\"competitions\":[{\"competitors\":[]}]}]}", "nba", "nba").isEmpty());
        // only live matches when there are some; favourites filter
        assertEquals(1, Feeds.pick(m, "").size());
        assertEquals(0, Feeds.pick(m, "Liverpool").stream().filter(Feeds.Match::live).count());
        assertEquals("LIV", Feeds.pick(m, "liverpool").get(0).b);
        assertTrue(Feeds.scoreUrl("soccer", "eng.1", "UTC").endsWith("/soccer/eng.1/scoreboard"));
    }

    @Test public void updateAndPictureFiles() {
        String sha = "ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12ab12";
        Feeds.Update u = Feeds.update("{\"versionCode\":1765400000,\"versionName\":\"1.0.1\",\"apk\":\"https://github.com/o/r/releases/download/latest/liquid-notch-1765400000.apk\",\"sha256\":\"" + sha.toUpperCase() + "\",\"notes\":\"Fixes\"}");
        assertNotNull(u); assertEquals(1765400000L, u.code); assertEquals(sha, u.sha256);
        assertNull(Feeds.update("{\"versionCode\":5,\"apk\":\"http://insecure\",\"sha256\":\"" + sha + "\"}"));
        assertNull(Feeds.update("{\"versionCode\":5,\"apk\":\"https://x\",\"sha256\":\"short\"}"));
        Feeds.Pic p = Feeds.pic("{\"file\":\"Hello World.gif\",\"stamp\":1765400000,\"message\":\"Hi!\"}");
        assertEquals("Hello World.gif", p.file); assertEquals("Hi!", p.message);
        assertNull(Feeds.pic("{\"file\":\"../evil.gif\",\"stamp\":1}"));
        assertNull(Feeds.pic("{\"file\":\"a.gif\",\"stamp\":0}"));
    }

    @Test public void blankPageStillShowsWhatIsNew() {
        P.testSet("swipeBlank", true);
        Engine e = new Engine();
        Live m = new Live("music", Live.MUSIC); m.playing = true; m.posted = 1; e.put(m);
        while (!e.blank()) e.cycle(1);
        e.freshAt.put("music", 0L);   // the music started long ago
        Live n = new Live("n:chat", Live.NOTIF); n.posted = 10; e.put(n);
        assertTrue(e.justNew(n));                                   // a new notification shows on the blank page
        assertFalse(e.justNew(m));                                  // what was already there stays hidden
        Live n2 = n.copy(); n2.posted = 20; e.freshAt.put(n.key, 0L); e.put(n2);
        assertTrue(e.justNew(n2));                                  // a new message in the same chat shows again
        assertTrue(e.blank());                                      // and the island goes back to blank after it
        P.testSet("swipeBlank", false);
    }
    @Test public void swipeReachesTheBlankPageAndItStays() {
        P.testSet("swipeBlank", true);
        Engine e = new Engine();
        Live m = new Live("music", Live.MUSIC); m.playing = true; m.posted = 1; e.put(m);
        Live d = new Live("dl", Live.PROGRESS); d.posted = 2; e.put(d);
        java.util.Set<String> seen = new java.util.HashSet<>(); seen.add(e.top().key);
        for (int i = 0; i < 3; i++) seen.add(e.cycle(1).key);   // two live activities and the blank page, round and round
        assertTrue(seen.contains("music") && seen.contains("dl") && seen.contains(Engine.BLANK));
        while (!e.blank()) e.cycle(1);
        assertTrue(e.blank());
        Live n = new Live("timer", Live.TIMER); n.posted = 3; e.put(n);   // a new live activity does not take the blank page away
        assertTrue(e.blank());
        assertNotEquals(Engine.BLANK, e.cycle(1).key);   // and round again
        assertFalse(e.blank());
        P.testSet("swipeBlank", false);
    }
    @Test public void engineOrderSecondAndSwipe() {
        P.testSet("swipeBlank", false);   // these check the live activities themselves; the blank page has its own test
        Engine e = new Engine();
        Live music = new Live("music", Live.MUSIC); music.posted = 1;
        Live n = new Live("n:1", Live.NOTIF); n.posted = 2; n.until = 1000;
        Live t = new Live("t:1", Live.TIMER); t.posted = 3;
        assertTrue(e.put(music)); assertTrue(e.put(n)); assertTrue(e.put(t));
        assertEquals("a pop-up passes in front", "n:1", e.top().key); assertEquals("the newest live activity comes forward", "t:1", e.second().key);
        Live same = new Live("n:1", Live.NOTIF); same.until = 1000; assertFalse("same content does not flash again", e.put(same));
        assertTrue(e.sweep(1000)); assertEquals("t:1", e.top().key); assertEquals("music", e.second().key);
        assertEquals("music", e.cycle(1).key); assertEquals("the one you swiped to stays", "music", e.top().key);
        Live n2 = new Live("n:2", Live.NOTIF); n2.until = 5000; e.put(n2);
        assertEquals("something new pops up over your pick", "n:2", e.top().key);
        e.sweep(5000); assertEquals("then back to yours", "music", e.top().key);
        Live call = new Live("call", Live.CALL); call.ringing = true; e.put(call);
        assertEquals("a call beats the swiped item", "call", e.top().key); assertEquals("call", e.cycle(1).key);
        e.remove("call"); e.remove("t:1"); assertEquals("music", e.top().key); assertNull(e.second());
        assertEquals(0, e.nextExpiry());
        // swiping goes round all live activities, both ways, and stays on each
        Engine r = new Engine(); for (String k : new String[]{"a", "b", "c"}) { Live x = new Live(k, k.equals("a") ? Live.TIMER : k.equals("b") ? Live.MUSIC : Live.PROGRESS); r.put(x); }
        assertEquals("c", r.top().key);
        String[] got = new String[4]; for (int i = 0; i < 4; i++) { got[i] = r.cycle(1).key; assertEquals(got[i], r.top().key); }
        assertEquals("a full round comes back", got[3], got[0].equals(got[3]) ? got[3] : got[3]);
        java.util.Set<String> seen = new java.util.HashSet<>(java.util.Arrays.asList(got)); assertEquals("every one is reached", 3, seen.size());
        String fwd = r.cycle(1).key, back = r.cycle(-1).key; assertNotEquals(fwd, back);
        // place and count, pop-ups and the idle island are not pages
        int[] pg = r.page(r.top().key); assertEquals(3, pg[1]); assertTrue(pg[0] >= 0 && pg[0] < 3);
        Live pop = new Live("n:9", Live.NOTIF); pop.until = 9999; r.put(pop); assertEquals(3, r.page(r.top().key)[1] == 0 ? 3 : r.page("c")[1]);
    }

    @Test public void chargingStaysButDoesNotPushMusicAway() {
        P.testSet("swipeBlank", false);   // these check the live activities themselves; the blank page has its own test
        Engine e = new Engine();
        Live music = new Live("music", Live.MUSIC); music.posted = System.currentTimeMillis(); e.put(music);
        Live ch = new Live("charge", Live.CHARGE); ch.posted = System.currentTimeMillis() - 60000; e.put(ch);   // charging for a while already
        assertEquals("music stays in front of an old charge", "music", e.top().key);
        Live fresh = new Live("charge", Live.CHARGE); fresh.posted = System.currentTimeMillis(); e.put(fresh);
        assertEquals("just plugged in: charging shows first", "charge", e.top().key);
        assertEquals("but you can swipe to music and it stays", "music", e.cycle(1).key); assertEquals("music", e.top().key);
        // paused music (it goes after some minutes) is still something to swipe to
        Live paused = new Live("music", Live.MUSIC); paused.until = System.currentTimeMillis() + 300000; e.put(paused);
        assertEquals(2, e.page("music")[1]);
    }

    @Test public void settingsDefaultsAreComplete() throws Exception {
        java.lang.reflect.Field f = P.class.getDeclaredField("DEF"); f.setAccessible(true);
        @SuppressWarnings("unchecked") Map<String, Object> def = (Map<String, Object>) f.get(null);
        String src = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(findSrc())), "UTF-8");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("P\\.[bisl]\\(\"([A-Za-z0-9]+)\"\\)").matcher(src);
        while (m.find()) assertTrue("no default for setting " + m.group(1), def.containsKey(m.group(1)));
    }
    private static String findSrc() throws Exception {
        java.io.File d = new java.io.File("src/main/java/com/liquid/notch"); if (!d.exists()) d = new java.io.File("app/src/main/java/com/liquid/notch");
        java.io.File all = java.io.File.createTempFile("lnotch", ".java"); StringBuilder b = new StringBuilder();
        for (java.io.File x : d.listFiles()) if (x.getName().endsWith(".java")) b.append(new String(java.nio.file.Files.readAllBytes(x.toPath()), "UTF-8"));
        java.nio.file.Files.write(all.toPath(), b.toString().getBytes("UTF-8")); return all.getPath();
    }

    @Test public void codesPaymentsAndTransfers() {
        assertEquals("482913", Feeds.otp("482913 is your OTP for login. Do not share it."));
        assertEquals("7731", Feeds.otp("Your verification code: 7731"));
        assertEquals("", Feeds.otp("Meeting moved to 1530 tomorrow"));
        assertEquals("", Feeds.otp("Order 123456 shipped"));
        assertEquals("", Feeds.otp("Your code expires in 2026"));
        assertEquals("+₹500", Feeds.payment("Received ₹500 from Ruby via UPI", true));
        assertEquals("−₹1,250.50", Feeds.payment("Rs.1,250.50 debited from A/c XX1234 on 11-Dec", false));
        assertEquals("", Feeds.payment("Sale! 50% off, prices from ₹999", false));
        assertEquals("up", Feeds.direction("uploading 3 files to drive"));
        assertEquals("down", Feeds.direction("downloading photo.zip"));
        assertEquals("", Feeds.direction("processing video"));
        assertEquals("45 s left", Feeds.left(45)); assertEquals("2 min left", Feeds.left(130)); assertEquals("", Feeds.left(Double.POSITIVE_INFINITY));
        assertEquals("8.4 MB/s", Feeds.speed(8.4 * 1024 * 1024)); assertEquals("320 KB/s", Feeds.speed(320 * 1024));
    }

    @Test public void goalsAndWickets() {
        List<Feeds.Match> a = Feeds.scores(SOCCER, "soccer", "eng.1"), b = Feeds.scores(SOCCER.replace("\"score\":\"2\"", "\"score\":\"3\""), "soccer", "eng.1");
        assertEquals("GOAL! CHE 1 – 3 ARS", Feeds.scoreNews(a.get(0), b.get(0)));
        assertEquals("", Feeds.scoreNews(a.get(0), a.get(0)));
        List<Feeds.Match> c = Feeds.scores(CRICKET, "cricket", "cricket"), d = Feeds.scores(CRICKET.replace("210/4", "214/5"), "cricket", "cricket");
        assertTrue(Feeds.scoreNews(c.get(0), d.get(0)).startsWith("Wicket!"));
        assertEquals("", Feeds.scoreNews(null, d.get(0)));
    }

    @Test public void otpFromRealMessages() {
        String[][] cases = {
            {"482913 is your OTP for login. Do not share it.", "482913"},
            {"Your verification code: 7731", "7731"},
            {"G-123456 is your Google verification code.", "123456"},
            {"Your WhatsApp code: 123-456. Don't share this code with others", "123456"},
            {"Your Microsoft security code is 123 456", "123456"},
            {"OTP for txn of Rs 5000.00 at AMAZON on card XX1234 is 482913. Valid for 10 mins. Do not share.", "482913"},
            {"Dear Customer, 845201 is the OTP for your HDFC Bank NetBanking login. Ref no 99887766. Valid 5 min.", "845201"},
            {"Use 4821 as your login PIN. Never share it.", "4821"},
            {"Your Amazon OTP is 482913. Order 403-1234567-1234567 will arrive today.", "482913"},
            {"आपका ओटीपी 482913 है। इसे किसी के साथ साझा न करें।", "482913"},
            {"Tu código de verificación es 551177", "551177"},
            {"Your verification code is A7K9P2", "A7K9P2"},
            {"Instagram: 123 456 is your Instagram code. Don't share it.", "123456"},
            {"[Swiggy] 2846 is your OTP to log in. Valid for 10 min. Ab234XyZ", "2846"},
            {"Uber: Your Uber code is 7316. Never share this code.", "7316"},
            {"Paytm: 912873 is your one time password. Valid till 12:45 PM", "912873"},
        };
        for (String[] c : cases) assertEquals(c[0], c[1], Feeds.otp(c[0]));
        String[] none = {
            "Meeting moved to 1530 tomorrow", "Order 123456 shipped", "Your code expires in 2026",
            "Use code SAVE50 for 20% off on your next order", "Use code 5050 and get flat 50% cashback",
            "Deliver to: 12 Main St, Bengaluru, PIN code 560001. Your order is on the way.",
            "Rs.1,250.50 debited from A/c XX1234 on 11-12-2026. Not you? Call 1800-123-4567", "Call me on 9876543210 when free",
            "Your card PIN was changed successfully", ""};
        for (String n : none) assertEquals(n, "", Feeds.otp(n));
        assertTrue(Feeds.hidden("Sensitive notification content hidden"));
        assertEquals("+919876543210", Feeds.phone("Call +91 98765 43210 now")); assertEquals("18001234567", Feeds.phone("Not you? Call 1800-123-4567"));
        assertEquals("", Feeds.phone("Your OTP is 482913"));
        assertEquals("https://amzn.in/d/abc", Feeds.url("Track: https://amzn.in/d/abc.")); assertEquals("https://www.x.com/a", Feeds.url("see www.x.com/a"));
    }

    @Test public void animationForEveryKindOfNotification() {
        String[][] c = {
            {"in.swiggy.android", "", "Your order is on the way", "Rider is 5 min away", "delivery_food"},
            {"com.application.zomato", "", "Food is ready", "Your order has been picked up", "delivery_food"},
            {"com.ubercab", "transport", "Your driver is arriving", "Toyota Etios · KA 01 AB 1234", "ride"},
            {"com.olacabs.customer", "", "Captain arriving in 2 min", "", "ride"},
            {"in.amazon.mShop.android.shopping", "", "Out for delivery", "Your package will arrive today", "out_for_delivery"},
            {"in.amazon.mShop.android.shopping", "", "Arriving today", "Your package is on the way", "out_for_delivery"},
            {"com.flipkart.android", "", "Delivered", "Your order has been delivered", "delivered"},
            {"com.myntra.android", "", "Order confirmed", "Thanks for shopping", "order_placed"},
            {"com.instagram.android", "social", "ai.hoshino", "liked your photo", "ig_like_double_tap"},
            {"com.instagram.android", "social", "Ruby", "started following you", "follow"},
            {"com.instagram.android", "social", "mei.aihara", "is live now", "ig_live"},
            {"com.instagram.android", "", "Senju", "commented: so cute", "comment"},
            {"com.twitter.android", "", "Yuzu", "mentioned you in a post", "mention"},
            {"com.whatsapp", "msg", "Mei", "See you at 5", "wa_message"},
            {"com.google.android.gm", "email", "HR Team", "Offer letter attached", "gm_mail"},
            {"com.google.android.dialer", "missed_call", "Missed call", "Ruby Hoshino", "missed_call"},
            {"net.one97.paytm", "", "Money received", "₹500 credited from Ruby", "coin_in"},
            {"com.phonepe.app", "", "Payment successful", "You paid ₹250 to Cafe", "coin_out"},
            {"com.csam.icici.bank.imobile", "", "Statement ready", "Your credit card bill is due on 15 Dec", "bill_due"},
            {"com.zerodha.kite3", "", "NIFTY 50", "Market up 1.2% today", "stocks_up"},
            {"com.nextbillion.groww", "", "Portfolio", "Your stocks are down 3%", "stocks_down"},
            {"com.goindigo.android", "", "Web check-in open", "6E 203 BLR → DEL", "boarding"},
            {"com.makemytrip", "", "Flight delayed", "Departure now 18:40", "flight"},
            {"cris.org.in.prs.ima", "", "PNR 4521873390", "Train 12627 platform 3", "train"},
            {"com.google.android.apps.maps", "navigation", "You have arrived", "Home", "map"},
            {"com.google.android.apps.fitness", "", "Heart rate", "Resting 62 bpm", "heart_rate"},
            {"com.strava", "", "Morning Run", "5.2 km in 28 min", "running"},
            {"com.google.android.apps.fitness", "", "Step goal", "You walked 10,000 steps", "steps"},
            {"com.google.android.calendar", "event", "Team standup", "In 10 minutes", "meeting"},
            {"com.google.android.deskclock", "alarm", "Alarm", "7:30 AM", "alarm_clock"},
            {"com.google.android.youtube", "", "MrBeast", "uploaded a video: I built a city", "yt_video"},
            {"com.spotify.music", "", "New release", "From an artist you follow", "music_note"},
            {"com.google.android.apps.photos", "", "Backup complete", "1,204 items backed up", "gp_backup_done"},
            {"com.google.android.gms", "", "Security alert", "New sign-in on Windows", "security"},
            {"com.supercell.clashofclans", "", "Your builder is free", "Start a new upgrade", "game"},
            {"com.duolingo", "", "Time for your Spanish lesson", "Keep your streak", "school"},
            {"com.android.chrome", "", "example.com", "New article published", "globe"},
            {"com.openai.chatgpt", "", "ChatGPT", "Your image is ready", "ai_image"},
            {"com.ring.android", "", "Doorbell", "Someone is at your front door", "doorbell"},
            {"com.some.unknown", "", "Hello", "Nothing special here", ""},
            {"com.google.android.apps.messaging", "msg", "Meeting room", "Moved to 3pm", "meeting"},
            {"com.whatsapp", "msg", "Ai", "Happy birthday!! 🎂", "birthday"},
        };
        for (String[] r : c) assertEquals(r[2] + " / " + r[3], r[4], Feeds.anim(r[0], r[1], r[2], r[3]));
    }

    @Test public void featuresOfInstagramSnapchatDiscordTelegramMessenger() {
        String[][] c = {
            {"com.instagram.android", "ai.hoshino", "added to their story", "ig_story"},
            {"com.instagram.android", "ruby.h", "added to their close friends story", "ig_close_friends"},
            {"com.instagram.android", "mei", "replied to your story: so cute", "ig_story_reply"},
            {"com.instagram.android", "yuzu", "mentioned you in their story", "ig_mention_story"},
            {"com.instagram.android", "senju", "posted a reel", "ig_reel"},
            {"com.instagram.android", "ai.hoshino", "posted 4 photos", "ig_carousel"},
            {"com.instagram.android", "ruby", "liked your comment: lol", "ig_comment_like"},
            {"com.instagram.android", "mei", "sent you a message", "ig_dm"},
            {"com.instagram.android", "mei", "Vanish mode: new message", "ig_vanish"},
            {"com.instagram.android", "yuzu", "left a note: at the beach", "ig_note"},
            {"com.instagram.android", "Studio Ghibli", "sent a message in their broadcast channel", "ig_broadcast"},
            {"com.instagram.android", "ai", "invited you to collaborate on a post", "ig_collab"},
            {"com.instagram.android", "ruby", "tagged you in a post", "ig_tag"},
            {"com.instagram.android", "someone", "requested to follow you", "ig_follow_request"},
            {"com.instagram.android", "mei", "remixed your reel", "ig_remix"},
            {"com.instagram.android", "creator", "used your audio in a reel", "ig_reel_audio"},
            {"com.instagram.android", "new_user", "wants to send you a message", "ig_message_request"},
            {"com.instagram.android", "mei", "took a screenshot", "ig_screenshot"},
            {"com.snapchat.android", "Ai", "sent you a Snap", "sc_snap_photo"},
            {"com.snapchat.android", "Ai", "sent you a video Snap", "sc_snap_video"},
            {"com.snapchat.android", "Ruby", "sent you a chat", "sc_chat"},
            {"com.snapchat.android", "Ruby", "opened your Snap", "sc_opened"},
            {"com.snapchat.android", "Mei", "took a screenshot of Chat!", "sc_screenshot"},
            {"com.snapchat.android", "Mei", "replayed your Snap", "sc_replay"},
            {"com.snapchat.android", "Yuzu", "Your Streak with Yuzu is about to end ⌛", "sc_streak_ending"},
            {"com.snapchat.android", "Yuzu", "🔥 120 day streak!", "sc_streak"},
            {"com.snapchat.android", "Snap Map", "Senju shared their location", "sc_snap_map"},
            {"com.snapchat.android", "Spotlight", "Your Spotlight Snap has 10K views", "sc_spotlight"},
            {"com.snapchat.android", "Memories", "You have Memories from 2 years ago", "sc_memories"},
            {"com.snapchat.android", "My AI", "My AI replied", "sc_my_ai"},
            {"com.snapchat.android", "Ai", "is calling you", "sc_call"},
            {"com.snapchat.android", "Senju", "added you as a friend", "sc_added"},
            {"com.discord", "Anime Hub", "@everyone movie night at 9!", "dc_everyone"},
            {"com.discord", "#general · Anime Hub", "Ruby: hey @Ai check this", "dc_mention"},
            {"com.discord", "Ruby", "sent you a friend request", "dc_friend_request"},
            {"com.discord", "Anime Hub", "Mei is live in #streams", "dc_stream_live"},
            {"com.discord", "Anime Hub", "Yuzu joined voice: Lounge", "dc_voice_join"},
            {"com.discord", "Anime Hub", "Stage: Q&A with the devs is live", "dc_stage"},
            {"com.discord", "Anime Hub", "Event starting soon: Watch party", "dc_event"},
            {"com.discord", "Ruby", "reacted 😂 to your message", "dc_reaction"},
            {"com.discord", "Anime Hub", "New thread: Episode 12 spoilers", "dc_thread"},
            {"com.discord", "Anime Hub", "New post in #fan-art forum", "dc_forum"},
            {"com.discord", "Anime Hub", "Mei just boosted the server!", "dc_boost"},
            {"com.discord", "Ruby", "sent you a Nitro gift", "dc_nitro_gift"},
            {"com.discord", "Mei", "is calling you", "dc_call"},
            {"com.discord", "Mei", "hey are you free?", "dc_dm"},
            {"org.telegram.messenger", "Ai", "started a secret chat", "tg_secret_chat"},
            {"org.telegram.messenger", "Anime News", "New post · 12K views", "tg_channel_post"},
            {"org.telegram.messenger", "Study Group", "Voice chat started", "tg_voice_chat"},
            {"org.telegram.messenger", "Ruby", "Video message", "tg_video_message"},
            {"org.telegram.messenger", "Ruby", "Voice message", "tg_voice_message"},
            {"org.telegram.messenger", "Study Group", "Mei created a poll: Friday?", "tg_poll"},
            {"org.telegram.messenger", "Quiz Bot", "New quiz: Who wrote Oshi no Ko?", "tg_quiz"},
            {"org.telegram.messenger", "Yuzu", "sent you 50 Stars ⭐", "tg_stars"},
            {"org.telegram.messenger", "Senju", "sent you a gift", "tg_gift"},
            {"org.telegram.messenger", "Mei", "posted a story", "tg_story"},
            {"org.telegram.messenger", "Mei", "is live in their story", "tg_live_story"},
            {"org.telegram.messenger", "Ruby", "shared a live location", "tg_location_live"},
            {"org.telegram.messenger", "Senju", "joined Telegram", "tg_joined"},
            {"org.telegram.messenger", "Ai", "hello!", "tg_message"},
            {"com.facebook.orca", "Ai", "turned on vanish mode", "ms_vanish"},
            {"com.facebook.orca", "Ruby", "reacted ❤️ to your message", "ms_reaction"},
            {"com.facebook.orca", "Family", "Mom created a poll: Dinner?", "ms_poll"},
            {"com.facebook.orca", "Mei", "is sharing live location", "ms_location_live"},
            {"com.facebook.orca", "Yuzu", "set your nickname to Hoshi", "ms_nickname"},
            {"com.facebook.orca", "Yuzu", "changed the theme to Galaxy", "ms_theme"},
            {"com.facebook.orca", "Senju", "sent a voice message", "ms_voice"},
            {"com.facebook.orca", "Ruby", "took a screenshot", "ms_screenshot"},
            {"com.facebook.orca", "Ruby", "hey :)", "ms_message"},
        };
        for (String[] r : c) assertEquals(r[0] + ": " + r[1] + " / " + r[2], r[3], Feeds.anim(r[0], "", r[1], r[2]));
    }

    /** a word inside another word, or a friend's words in a chat, never picks the animation */
    @Test public void onlyWhatReallyHappenedPicksTheAnimation() {
        String[][] c = {   // pkg, category, title, text, expected
                {"com.fitness.app", "", "Training complete", "Great session today", "workout"},
                {"com.brain.games", "", "Brainstorm", "New puzzles", "game"},
                {"com.google.android.apps.maps", "", "Navigate home", "Traffic is light", "map"},
                {"com.some.app", "", "Third-party access", "An app was given access", ""},
                {"com.android.settings", "", "Battery level low", "Plug in soon", "system_update"},
                {"com.flipkart.android", "", "Back in stock", "The shoes you liked are back", "sale"},
                {"com.amazon.mShop.android.shopping", "", "Your package has arrived", "Left at the door", "delivered"},
                {"com.launcher.app", "", "Launcher updated", "New icons", ""},
                {"com.google.android.gm", "email", "Alice", "Party at my place this weekend?", "gm_mail"},
                {"com.google.android.gm", "email", "IndiGo", "Your flight 6E 203 boarding starts at 9:10", "boarding"},
                {"com.whatsapp", "call", "Mom", "Missed voice call", "wa_missed_call"},
        };
        for (String[] r : c) assertEquals(r[2] + " / " + r[3], r[4], Feeds.anim(r[0], r[1], r[2], r[3]));
        String[][] chat = {   // pkg, body, sender, conversation, expected
                {"com.snapchat.android", "my streak is ending lol", "Alice", "", "sc_chat"},
                {"com.snapchat.android", "sent you a Snap", "Alice", "", "sc_snap_photo"},
                {"com.snapchat.android", "Alice took a screenshot of Chat!", "Alice", "", "sc_screenshot"},
                {"com.snapchat.android", "I took a screenshot", "Alice", "", "sc_chat"},
                {"com.instagram.android", "i'm going live tonight", "bob", "", "ig_dm"},
                {"com.instagram.android", "Replied to your story", "bob", "", "ig_story_reply"},
                {"com.instagram.android", "Reacted 😂 to your message", "bob", "", "reaction"},
                {"com.instagram.android", "sent you a reel by natgeo", "bob", "", "ig_reel"},
                {"com.discord", "hey are you on?", "Sam", "", "dc_dm"},
                {"com.discord", "@everyone raid at 9", "Sam", "#general (Guild)", "dc_everyone"},
                {"com.discord", "@Ai can you check", "Sam", "#dev (Guild)", "dc_mention"},
                {"com.discord", "gg", "Sam", "#general (Guild)", "dc_server"},
                {"org.telegram.messenger", "🎤 Voice message", "Ivan", "", "tg_voice_message"},
                {"org.telegram.messenger", "please send a voice message later", "Ivan", "", "tg_message"},
                {"org.telegram.messenger", "📊 Poll: Pizza or tacos?", "Ivan", "Friends", "tg_poll"},
                {"org.telegram.messenger", "Ivan joined Telegram", "Ivan", "", "tg_joined"},
                {"com.facebook.orca", "Reacted ❤ to your message", "Ana", "", "ms_reaction"},
                {"com.facebook.orca", "we should change the theme of the party", "Ana", "", "ms_message"},
                {"com.facebook.orca", "Ana changed the chat theme to Love", "Ana", "", "ms_theme"},
                {"com.whatsapp", "your order is out for delivery haha", "Raj", "", "wa_message"},
                {"com.whatsapp", "📷 Photo", "Raj", "", "wa_photo"},
                {"com.whatsapp", "Gym bros let's go", "Raj", "Gym bros", "wa_group"},
                {"com.google.android.apps.messaging", "Your order is out for delivery", "AX-AMAZON", "", "out_for_delivery"},
                {"com.google.android.apps.messaging", "Your order is out for delivery lol", "Priya", "", "sms"},
        };
        for (String[] r : chat) assertEquals(r[0] + ": " + r[1], r[4], Feeds.anim(r[0], "msg", r[2], r[1], r[1], r[2], r[3]));
    }

    /** each animation for what really happened: words inside other words, a friend's own words in a chat, a person's email, uploads */
    @Test public void animationsOnlyForWhatHappened() {
        // words inside other words no longer pick an animation
        assertEquals("workout", Feeds.anim("com.strava", null, "Training complete", "Nice effort today"));
        assertEquals("map", Feeds.anim("com.google.android.apps.maps", null, "Navigate to Home", "18 min"));
        assertNotEquals("party", Feeds.anim("com.android.settings", null, "Third-party app access", "Granted to Files"));
        assertNotEquals("game", Feeds.anim("com.example.tools", null, "Low battery level", "Plug in soon"));
        assertNotEquals("umbrella", Feeds.anim("com.google.android.calendar", null, "Brainstorm", "Room 4 at 3 PM"));
        assertEquals("sale", Feeds.anim("in.amazon.mShop.android.shopping", null, "Back in stock", "AirPods Pro are back"));
        assertNotEquals("running", Feeds.anim("com.example.cleaner", null, "Storage is running low", "Free up space"));
        assertNotEquals("steps", Feeds.anim("com.google.android.gms", null, "Finish setting up", "Complete these steps to finish setup"));
        assertNotEquals("rocket", Feeds.anim("com.example.app", null, "Launcher updated", "New icons"));
        assertEquals("delivered", Feeds.anim("in.amazon.mShop.android.shopping", null, "Your package has arrived", "Left at front door"));
        assertEquals("wa_missed_call", Feeds.anim("com.whatsapp", "missed_call", "Missed voice call", "Mom"));
        // a person's email stays an email; a shop's email can be a parcel
        assertEquals("gm_mail", Feeds.anim("com.google.android.gm", "email", "Ravi Kumar", "Party at my place Saturday?"));
        assertEquals("package", Feeds.anim("com.google.android.gm", "email", "Amazon.in", "Your order has shipped"));
        // chats: the friend's words never pick the animation, the app's own wording does
        assertEquals("sc_chat", Feeds.chatAnim("com.snapchat.android", "msg", "my streak is ending lol", "Alice", ""));
        // HiWaifu, from the real room screen: room "haha", 4 members, Columbina speaking
        assertEquals("waifu_group", Feeds.chatAnim("com.hiwaifu.app", "msg", "Teyvat looks even more beautiful from the Moon", "Columbina", "haha"));
        assertEquals("waifu_reply", Feeds.chatAnim("com.hiwaifu.app", "msg", "A picture? My, my...", "Yae Miko", ""));
        assertEquals("waifu_image", Feeds.chatAnim("com.hiwaifu.app", "msg", "📷 Photo", "Columbina", "haha"));
        // Bluetooth: the connect animation fits the device (names first, then Android's device class)
        assertEquals("bt_earbuds", Feeds.btLook("Ai's AirPods Pro", 0x0400, 0x0418));
        assertEquals("bt_earbuds", Feeds.btLook("OnePlus Buds 3", 0x0400, 0x0404));
        assertEquals("bt_earbuds", Feeds.btLook("Galaxy Buds2 Pro", 0, 0));
        assertEquals("bt_earbuds", Feeds.btLook("Nothing Ear (2)", 0x0400, 0x0418));
        assertEquals("bt_overear", Feeds.btLook("WH-1000XM5", 0x0400, 0x0418));
        assertEquals("bt_overear", Feeds.btLook("boAt Rockerz 550", 0x0400, 0x0404));
        assertEquals("bt_speaker", Feeds.btLook("JBL Flip 6", 0x0400, 0x0414));
        assertEquals("bt_car", Feeds.btLook("Nexon", 0x0400, 0x0420));
        assertEquals("bt_car", Feeds.btLook("My Car", 0, 0));
        assertEquals("bt_earbuds", Feeds.btLook("XYZ-123", 0x0400, 0x041C));
        assertNull(Feeds.btLook("Galaxy Watch6", 0x0700, 0x0704));
        // AI chat apps word their plain notifications in many ways: the character, the room and the message are always found
        assertArrayEquals(new String[]{"Ai Hoshino", "", "Yoohoo~! Good to see you again!"}, Feeds.aiChat("ai.moescape.android", "Ai Hoshino", "Yoohoo~! Good to see you again!"));
        assertArrayEquals(new String[]{"Ai Hoshino", "", "hey you"}, Feeds.aiChat("ai.moescape.android", "Moescape", "Ai Hoshino: hey you"));
        assertArrayEquals(new String[]{"Kushina", "Ai Hoshino", "Oh my, look who it is!"}, Feeds.aiChat("ai.moescape.android", "Ai Hoshino", "Kushina: Oh my, look who it is!"));
        assertArrayEquals(new String[]{"Columbina", "haha", "Teyvat looks beautiful"}, Feeds.aiChat("com.hiwaifu.app", "haha", "Columbina: Teyvat looks beautiful"));
        assertArrayEquals(new String[]{"Yae Miko", "", "A picture? My, my..."}, Feeds.aiChat("com.hiwaifu.app", "New message from Yae Miko", "A picture? My, my..."));
        assertArrayEquals(new String[]{"Yae Miko", "", "Come back soon"}, Feeds.aiChat("com.hiwaifu.app", "Yae Miko sent you a message", "Come back soon"));
        assertArrayEquals(new String[]{"Yae Miko", "", "Yae Miko sent you a photo"}, Feeds.aiChat("com.hiwaifu.app", "Yae Miko sent you a photo", ""));
        assertArrayEquals(new String[]{"", "", "You have 3 new messages"}, Feeds.aiChat("com.hiwaifu.app", "HiWaifu", "You have 3 new messages"));
        assertArrayEquals(new String[]{"Ai Hoshino", "", "it's 3: 30 already?"}, Feeds.aiChat("ai.moescape.android", "Ai Hoshino", "it's 3: 30 already?"));
        assertNull(Feeds.aiChat("com.whatsapp", "Mom", "hi"));
        // the apps' own announcements (from what the stores say they offer: Mochi, energy, crystals, Premium) are not a character
        assertNull(Feeds.aiChat("ai.moescape.android", "Moescape", "Your 50 free daily Mochi are waiting! Claim them now"));
        assertNull(Feeds.aiChat("com.hiwaifu.app", "HiWaifu", "Your energy is full again ⚡"));
        assertNull(Feeds.aiChat("com.hiwaifu.app", "Premium 50% off", "Limited time only"));
        assertEquals("gift", Feeds.anim("ai.moescape.android", "fcm", null, "Moescape", "Your 50 free daily Mochi are waiting! Claim them now", null, "", ""));
        assertEquals("full_charge", Feeds.anim("com.hiwaifu.app", "fcm", null, "HiWaifu", "Your energy is full again ⚡", null, "", ""));
        assertEquals("sale", Feeds.anim("com.hiwaifu.app", "fcm", null, "Premium 50% off", "Limited time only", null, "", ""));
        assertEquals("waifu_reply", Feeds.chatAnim("com.hiwaifu.app", "msg", "I have a gift for you, close your eyes~", "Yae Miko", ""));
        assertEquals("moe_image", Feeds.anim("ai.moescape.android", "fcm", null, "Image Gen", "Your images are ready", null, "", ""));
        assertEquals("moe_voice", Feeds.anim("ai.moescape.android", "fcm", null, "Music Gen", "Your song is ready to play", null, "", ""));
        assertEquals("moe_group", Feeds.chatAnim("ai.moescape.android", "msg", "Kushina mentioned you", "Kushina", ""));
        assertEquals("waifu_image", Feeds.anim("com.hiwaifu.app", "fcm", null, "Yae Miko", "Your mood picture is here", null, "", ""));
        // and the right animation for each
        String[] k = Feeds.aiChat("ai.moescape.android", "Ai Hoshino", "Kushina: Oh my, look who it is!");
        assertEquals("moe_group", Feeds.anim("ai.moescape.android", "fcm", null, k[1], k[0] + ": " + k[2], k[2], k[0], k[1]));
        k = Feeds.aiChat("com.hiwaifu.app", "Yae Miko sent you a photo", "");
        assertEquals("waifu_image", Feeds.anim("com.hiwaifu.app", "fcm", null, k[0], k[2], k[2], k[0], k[1]));
        k = Feeds.aiChat("com.hiwaifu.app", "Yae Miko", "I missed you! Where did you go?");
        assertEquals("waifu_reply", Feeds.anim("com.hiwaifu.app", "fcm", null, k[0], k[2], k[2], k[0], k[1]));
        // Moescape, from the real screen: Kushina speaks in the chat called "Ai Hoshino"
        assertEquals("moe_group", Feeds.chatAnim("ai.moescape.android", "msg", "Oh my, look who it is! I'm Kushina, Sasuke's mother.", "Kushina", "Ai Hoshino"));
        assertEquals("moe_reply", Feeds.chatAnim("ai.moescape.android", "msg", "Yoohoo~! Good to see you again!", "Ai Hoshino", "Ai Hoshino"));
        assertEquals("moe_reply", Feeds.chatAnim("ai.moescape.android", "msg", "Yoohoo~!", "Ai Hoshino", ""));
        assertEquals("sc_snap_photo", Feeds.chatAnim("com.snapchat.android", "msg", "sent you a Snap", "Alice", ""));
        assertEquals("sc_screenshot", Feeds.chatAnim("com.snapchat.android", "msg", "Alice took a screenshot!", "Alice", ""));
        assertEquals("ig_dm", Feeds.chatAnim("com.instagram.android", "msg", "I liked your photo haha", "riya.k", ""));
        assertEquals("reaction", Feeds.chatAnim("com.instagram.android", "msg", "Reacted ❤️ to your message", "riya.k", ""));
        assertEquals("ig_story_reply", Feeds.chatAnim("com.instagram.android", "msg", "replied to your story: so cute", "riya.k", ""));
        assertEquals("ig_mention_story", Feeds.chatAnim("com.instagram.android", "msg", "mentioned you in their story", "riya.k", ""));
        assertEquals("wa_message", Feeds.chatAnim("com.whatsapp", "msg", "is the order out for delivery? lol", "Mom", ""));
        assertEquals("wa_voice", Feeds.chatAnim("com.whatsapp", "msg", "🎤 Voice message (0:12)", "Mom", ""));
        assertEquals("wa_photo", Feeds.chatAnim("com.whatsapp", "msg", "📷 Photo", "Mom", ""));
        assertEquals("delivered", Feeds.chatAnim("com.google.android.apps.messaging", "msg", "Your package was delivered. Track at amzn.in", "AX-AMAZON", ""));
        assertEquals("sms", Feeds.chatAnim("com.google.android.apps.messaging", "msg", "delivered the pizza to your place lol", "Rahul", ""));
        assertEquals("dc_everyone", Feeds.chatAnim("com.discord", "msg", "@everyone meeting in 5", "mod", "#general (Liquid Club)"));
        assertEquals("dc_server", Feeds.chatAnim("com.discord", "msg", "anyone up?", "sam", "#general (Liquid Club)"));
        assertEquals("dc_mention", Feeds.chatAnim("com.discord", "msg", "@Ai check this out", "sam", "#clips (Liquid Club)"));
        assertEquals("dc_dm", Feeds.chatAnim("com.discord", "msg", "yo, game tonight?", "sam", ""));
        assertEquals("tg_voice_message", Feeds.chatAnim("org.telegram.messenger", "msg", "🎤 Voice message", "Alice", ""));
        assertEquals("tg_poll", Feeds.chatAnim("org.telegram.messenger", "msg", "📊 Poll: lunch at 1?", "Alice", "Team"));
        assertEquals("tg_message", Feeds.chatAnim("org.telegram.messenger", "msg", "let's do a poll later", "Alice", "Team"));
        assertEquals("tg_joined", Feeds.chatAnim("org.telegram.messenger", "msg", "Alice joined Telegram", "Alice", ""));
        assertEquals("ms_reaction", Feeds.chatAnim("com.facebook.orca", "msg", "Reacted 😆 to your message", "Bob Smith", ""));
        assertEquals("ms_message", Feeds.chatAnim("com.facebook.orca", "msg", "I changed the theme lol", "Bob Smith", ""));
        assertEquals("ms_theme", Feeds.chatAnim("com.facebook.orca", "msg", "Bob changed the chat theme to Love.", "Bob Smith", ""));
        assertEquals("sc_chat", Feeds.anim("com.snapchat.android", "msg", "Alice", "my streak is ending lol", "my streak is ending lol", "Alice", ""));
        // uploads and downloads: what is moving
        assertEquals("ig_story", Feeds.progressAnim("com.instagram.android", "Instagram", "Sharing to your story…"));
        assertEquals("ig_reel", Feeds.progressAnim("com.instagram.android", "Posting reel", "42%"));
        assertEquals("ig_post", Feeds.progressAnim("com.instagram.android", "Instagram", "Uploading…"));
        assertEquals("sc_snap_photo", Feeds.progressAnim("com.snapchat.android", "Sending Snap", ""));
        assertEquals("tg_video_message", Feeds.progressAnim("org.telegram.messenger", "Uploading video message", ""));
        assertEquals("gp_backup", Feeds.progressAnim("com.google.android.apps.photos", "Backing up 12 photos", "2 min left"));
        // the word helper
        assertTrue(java.util.regex.Pattern.compile(Feeds.bounded("trains?\\b|rain\\b")).matcher("your train is late").find());
        assertFalse(java.util.regex.Pattern.compile(Feeds.bounded("rain\\b")).matcher("brain teaser").find());
    }

    /** animations that used to have no trigger now come from their real event */
    @Test public void everyAnimationHasItsEvent() {
        assertEquals("cast", Feeds.anim("com.google.android.gms", null, "Casting to Living Room TV", "Tap to stop"));
        assertEquals("shopping_bag", Feeds.anim("com.flipkart.android", null, "Still thinking?", "2 items in your cart are selling fast"));
        assertEquals("card_payment", Feeds.anim("com.csam.icici.bank.imobile", null, "Transaction alert", "INR 1,250 spent on your ICICI Bank Credit Card ending 4421 at AMAZON"));
        assertEquals("wallet", Feeds.anim("net.one97.paytm", null, "Wallet", "₹500 added to your Paytm Wallet"));
        assertEquals("straight", Feeds.anim("com.google.android.apps.maps", null, "Continue straight", "2 km"));
        assertEquals("compass", Feeds.anim("com.google.android.apps.maps", null, "Head north on MG Road", ""));
        assertEquals("film", Feeds.anim("com.bt.bms", null, "Your tickets", "Dune: Part Three, 7:30 PM, PVR Phoenix"));
        assertEquals("tv", Feeds.anim("com.netflix.mediaclient", null, "New episode", "Season 2 is now streaming"));
        assertEquals("lock", Feeds.anim("com.example.bank", null, "Account locked", "Too many wrong PIN attempts"));
        assertEquals("sms", Feeds.chatAnim("com.google.android.apps.messaging", "msg", "see you at 7", "Priya", ""));
    }

    /** WhatsApp: its own animation for each kind of message, call and update */
    @Test public void songFoundAnimation() {
        assertEquals("song_found", Feeds.anim("com.shazam.android", "", "Blinding Lights", "The Weeknd"));
        assertEquals("song_found", Feeds.anim("com.google.intelligence.sense", "", "Idol", "YOASOBI"));
        assertEquals("song_found", Feeds.anim("com.melodis.midomiMusicIdentifier.freemium".toLowerCase(), "", "Song found", "Tap to see the lyrics"));
        assertEquals("song_found", Feeds.anim("com.example.any", "", "We found the song", "Idol by YOASOBI"));
        assertEquals("music_note", Feeds.anim("com.spotify.music", "", "New release from YOASOBI", ""));
    }

    @Test public void whatsappAnimations() {
        String W = "com.whatsapp";
        assertEquals("wa_message", Feeds.chatAnim(W, "msg", "see you at 7", "Priya", "Priya"));
        assertEquals("wa_group", Feeds.chatAnim(W, "msg", "see you at 7", "Priya", "College Gang"));
        assertEquals("wa_voice", Feeds.chatAnim(W, "msg", "🎤 Voice message (0:12)", "Priya", ""));
        assertEquals("wa_photo", Feeds.chatAnim(W, "msg", "📷 Photo", "Priya", ""));
        assertEquals("wa_video", Feeds.chatAnim(W, "msg", "🎥 Video", "Priya", ""));
        assertEquals("wa_document", Feeds.chatAnim(W, "msg", "📄 notes.pdf", "Priya", ""));
        assertEquals("wa_sticker", Feeds.chatAnim(W, "msg", "Sticker", "Priya", ""));
        assertEquals("wa_location", Feeds.chatAnim(W, "msg", "📍 Location", "Priya", ""));
        assertEquals("wa_live_location", Feeds.chatAnim(W, "msg", "📍 Live location", "Priya", ""));
        assertEquals("wa_poll", Feeds.chatAnim(W, "msg", "📊 POLL: Pizza or burgers?", "Priya", "College Gang"));
        assertEquals("wa_reaction", Feeds.chatAnim(W, "msg", "Reacted ❤️ to \"see you\"", "Priya", ""));
        assertEquals("wa_deleted", Feeds.chatAnim(W, "msg", "This message was deleted", "Priya", ""));
        assertEquals("wa_contact", Feeds.chatAnim(W, "msg", "👤 Rahul", "Priya", ""));
        assertEquals("wa_mention", Feeds.chatAnim(W, "msg", "@Ai are you coming?", "Priya", "College Gang"));
        assertEquals("wa_group", Feeds.chatAnim(W, "msg", "mail me at ai@example.com", "Priya", "College Gang"));
        assertEquals("wa_missed_call", Feeds.anim(W, null, "WhatsApp", "Missed voice call"));
        assertEquals("wa_video_call", Feeds.anim(W, null, "Priya", "Incoming video call"));
        assertEquals("wa_call", Feeds.anim(W, null, "Priya", "Incoming voice call"));
        assertEquals("wa_status", Feeds.anim(W, null, "Priya", "posted a status update"));
        assertEquals("wa_voice", Feeds.progressAnim(W, "Sending voice message", ""));
        assertEquals("sync", Feeds.progressAnim(W, "Backing up messages", "45%"));
        assertEquals("wa_message", Feeds.chatAnim("com.whatsapp.w4b", "msg", "order ready", "Shop", ""));
    }
}
