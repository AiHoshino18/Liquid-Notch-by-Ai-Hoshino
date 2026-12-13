package com.liquid.notch;

import static org.junit.Assert.assertEquals;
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
        assertEquals(312, n);
    }
    @Test public void learnedWinsTheWholePipeline() {
        Feeds.rulesForTest(RULES, null, null);
        assertEquals("download", Feeds.progressAnim("com.android.chrome", "downloads|Active downloads", "Downloading file.zip", "7 min left"));
        Feeds.rulesForTest("[]", null, null);
    }
}
