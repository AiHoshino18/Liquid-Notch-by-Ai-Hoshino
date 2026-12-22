package com.liquid.notch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** "Teach an animation": your own rules win, the most specific one first, and only for the app they were taught in */
public class LearnedTest {
    static final String RULES = "[" +
        "{\"p\":\"com.instagram.android\",\"c\":\"ig_posting_status\",\"t\":\"\",\"w\":[],\"a\":\"ig_post\"}," +
        "{\"p\":\"com.instagram.android\",\"c\":\"ig_posting_status\",\"t\":\"close friends\",\"w\":[],\"a\":\"ig_close_friends\"}," +
        "{\"p\":\"com.android.chrome\",\"c\":\"\",\"t\":\"\",\"w\":[\"downloading\"],\"a\":\"download\"}," +
        "{\"p\":\"com.whatsapp\",\"c\":\"\",\"t\":\"\",\"w\":[\"mom\"],\"a\":\"off\"}]";

    @Test public void channelRule() {
        Feeds.rulesForTest(RULES, null, null);
        assertEquals("ig_post", Feeds.learned("com.instagram.android", "ig_posting_status|Posting…", "Posting…", "Sharing"));
        assertEquals("", Feeds.learned("com.instagram.android", "direct|Messages", "Ana", "hi"));
    }
    @Test public void tapRuleIsMoreSpecific() {
        Feeds.rulesForTest(RULES, "com.instagram.android", "close friends");
        assertEquals("ig_close_friends", Feeds.learned("com.instagram.android", "ig_posting_status|Posting…", "Posting…", "Sharing"));
    }
    @Test public void wordsAndOff() {
        Feeds.rulesForTest(RULES, null, null);
        assertEquals("download", Feeds.learned("com.android.chrome", "downloads|Active downloads", "Downloading file.zip", "7 min left"));
        assertEquals("", Feeds.learned("com.android.chrome", "downloads|Active downloads", "file.zip", "Done"));
        assertEquals("off", Feeds.learned("com.whatsapp", "msg|Messages", "Mom", "call me"));
        assertEquals("", Feeds.learned("com.google.android.youtube", "x|y", "Mom", "x"));
    }
    @Test public void closeFriendsAlsoForPlainNotifications() {
        Feeds.rulesForTest("[]", null, null);
        Feeds.hintForTest("com.instagram.android", "ig_close_friends");
        assertEquals("ig_close_friends", Feeds.anim("com.instagram.android", "", null, "Instagram", "Your story was shared.", null, "", ""));
        assertEquals("ig_close_friends", Feeds.anim("com.instagram.android", "ig_posting_status|Posting…", null, "Sharing…", "", null, "", ""));
        assertEquals("ig_story", Feeds.anim("com.instagram.android", "", null, "Instagram", "asha added to their story", null, "", ""));
        Feeds.hintUsed("com.instagram.android");
        assertEquals("ig_story", Feeds.anim("com.instagram.android", "", null, "Instagram", "Your story was shared.", null, "", ""));
    }
    @Test public void closeFriendsEveryWay() {
        String ig = "com.instagram.android";
        String[][] taps = {
            {"Close Friends", ""},                                   // its words
            {"  id close friends button ", ""},                      // its view id only (no words)
            {"id besties share button", ""},                         // Instagram's own name inside
            {"Mejores amigos", ""}, {"Amis proches", ""},            // another phone language
            {"Share", "Your story Close Friends ✓Close Friends"},    // the Share sheet with Close Friends ticked
        };
        for (String[] t : taps) { Feeds.hintUsed(ig); assertEquals(t[0], "ig_close_friends", Feeds.clicked(ig, t[0], t[1])); }
        // the upload finishes: the "shared" notification after it is still the green ring
        Feeds.hintDone(ig);
        assertEquals("ig_close_friends", Feeds.anim(ig, "", null, "Instagram", "Your story was shared.", null, "", ""));
        assertEquals("ig_close_friends", Feeds.progressAnim(ig, "ig_posting_status|Posting…", "Sharing…", ""));
        assertEquals("ig_close_friends", Feeds.progressAnim(ig, "", "Posting", "Sharing your story"));
        // a friend's story is never yours
        assertEquals("ig_story", Feeds.anim(ig, "", null, "Instagram", "asha added to their story", null, "", ""));
        assertTrue(Feeds.tapsJson().contains("ig_close_friends"));
        // Your story stays the normal ring
        Feeds.hintUsed(ig); assertEquals("ig_story", Feeds.clicked(ig, "Your story", ""));
        assertEquals("ig_story", Feeds.anim(ig, "", null, "Instagram", "Your story was shared.", null, "", ""));
        Feeds.hintUsed(ig);
    }
    @Test public void otherAppsTaps() {
        String[][] t = {
            {"com.snapchat.android", "My Story", "", "sc_story"}, {"com.snapchat.android", "Send", "Send to ✓My Story", "sc_story"}, {"com.snapchat.android", "Spotlight", "", "sc_spotlight"},
            {"com.google.android.youtube", "Download", "", "gyt_download"}, {"com.google.android.youtube", "Upload", "", "gyt_upload"},
            {"com.whatsapp", "Send", "My status Add status", "wa_status"}, {"org.telegram.messenger", "Post Story", "", "tg_story"},
            {"com.google.android.apps.docs", "Upload", "", "gd_upload"}, {"com.google.android.apps.photos", "Back up now", "", "gp_backup"},
            {"com.google.android.apps.nbu.files", "Quick Share", "", "gf_transfer"}, {"com.android.vending", "Update all", "", "gplay_update"} };
        for (String[] x : t) { Feeds.hintUsed(x[0]); assertEquals(x[0] + " " + x[1], x[3], Feeds.clicked(x[0], x[1], x[2])); Feeds.hintUsed(x[0]); }
        // a friend's chat right after you posted a status stays a chat
        Feeds.clicked("com.whatsapp", "Send", "My status");
        assertEquals("wa_message", Feeds.anim("com.whatsapp", "", "msg", "Asha", "are you there?", "are you there?", "Asha", ""));
        Feeds.hintUsed("com.whatsapp");
    }
    @Test public void instagramRealPhone() {   // from a real phone's log
        String ig = "com.instagram.android";
        Feeds.rulesForTest("[]", null, null);
        Feeds.hintUsed(ig); assertEquals("ig_story", Feeds.clicked(ig, "Share Share Share  id share story button", "Story settings Add to highlight Share"));   // was taken for a highlight
        Feeds.hintUsed(ig); assertEquals("ig_close_friends", Feeds.clicked(ig, "close friends", ""));
        assertEquals("ig_close_friends", Feeds.progressAnim(ig, "ig_posting_status|posting…", "Media uploading…", ""));
        assertEquals("ig_close_friends", Feeds.anim(ig, "ig_posting_status|posting…", null, "Story uploaded!", "", null, "", ""));
        Feeds.hintUsed(ig); assertEquals("ig_story", Feeds.clicked(ig, "your story", ""));
        assertEquals("ig_story", Feeds.anim(ig, "ig_posting_status|posting…", null, "Story uploaded!", "", null, "", ""));
        Feeds.hintUsed(ig); assertEquals("upload", Feeds.progressAnim(ig, "ig_posting_status|posting…", "Media uploading…", ""));
    }
    @Test public void theScreenYouSharedFrom() {
        Feeds.rulesForTest("[]", null, null); long now = System.currentTimeMillis();
        String[][] t = {
            {"com.snapchat.android", "Send To Best Friends ✓My Story Spotlight Send", "sc_story"},
            {"com.snapchat.android", "Send To ✓Spotlight My Story Send", "sc_spotlight"},
            {"com.whatsapp", "My status Who can see my status ✓My contacts Send", "wa_status"},
            {"com.google.android.youtube", "Add details Upload video Title Visibility", "gyt_upload"},
            {"org.telegram.messenger", "Who can view this story ✓Everyone Post Story", "tg_story"},
            {"com.instagram.android", "Your story Close Friends Share to", ""},          // Instagram: the catcher decides, never a guess
        };
        for (String[] x : t) { Feeds.hintUsed(x[0]); Feeds.snapshotForTest(x[0], x[1], now); assertEquals(x[0], x[2], Feeds.fromScreen(x[0])); Feeds.hintUsed(x[0]); }
        Feeds.snapshotForTest("com.snapchat.android", "Send To ✓My Story", now - 120000L);
        assertEquals("", Feeds.fromScreen("com.snapchat.android"));                           // too long ago
        assertTrue(!Feeds.tapsJson().contains("\"t\":\"send"));                         // a screen is not a tap you made
    }
    @Test public void shareSheetTickedRow() {
        Feeds.hintUsed("com.instagram.android");
        Feeds.clicked("com.instagram.android", "Share", "Share Your story Close Friends Send ✓Close Friends 12 people");
        assertEquals("ig_close_friends", Feeds.hint("com.instagram.android"));
        Feeds.clicked("com.instagram.android", "Share", "Share Your story Close Friends ✓Your story");
        assertEquals("ig_story", Feeds.hint("com.instagram.android"));
        Feeds.clicked("com.instagram.android", "Close Friends", "");
        assertEquals("ig_close_friends", Feeds.hint("com.instagram.android"));
        Feeds.hintUsed("com.instagram.android");
    }
    @Test public void recentSaysWhy() {
        Feeds.rulesForTest(RULES, null, null); Feeds.clearRecent();
        Feeds.saw("com.android.chrome", "Chrome", "downloads|Active downloads", "Downloading file.zip", "7 min left", "download", true);
        Feeds.saw("com.android.chrome", "Chrome", "downloads|Active downloads", "Downloading file.zip", "6 min left", "download", true);   // the same download: listed once
        assertEquals(1, Feeds.recentJson().split("\\{").length - 1);
        assertEquals("rule", Feeds.why("com.android.chrome", "downloads|Active downloads", "Downloading file.zip", "", "download"));
        Feeds.rulesForTest("[]", null, null);
        assertEquals("chan", Feeds.why("com.android.chrome", "downloads|Active downloads", "Downloading file.zip", "", "download"));
        assertEquals("none", Feeds.why("com.whatsapp", "", "Mom", "hi", ""));
        assertEquals(true, Feeds.recentJson().contains("\"why\":\"rule\""));
        Feeds.clearRecent();
    }
    @Test public void guideCoversEveryAnimation() throws Exception {
        String src = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(System.getProperty("user.dir"), "..", "tools", "lively.src")), "UTF-8");
        String js = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(System.getProperty("user.dir"), "src", "main", "assets", "ui", "where.js")), "UTF-8");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("// ICONS\\d*: (.*)").matcher(src); int n = 0;
        while (m.find()) for (String a : m.group(1).trim().split("\\s+")) { n++; org.junit.Assert.assertTrue("the guide has no " + a, js.contains("\"" + a + "\":{")); }
        assertEquals(344, n);
    }
    @Test public void learnedWinsTheWholePipeline() {
        Feeds.rulesForTest(RULES, null, null);
        assertEquals("download", Feeds.progressAnim("com.android.chrome", "downloads|Active downloads", "Downloading file.zip", "7 min left"));
        Feeds.rulesForTest("[]", null, null);
    }
}
