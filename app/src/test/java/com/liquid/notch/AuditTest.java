package com.liquid.notch;

import static org.junit.Assert.assertTrue;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

/** Every tested example (AllAnimationsTest.CASES, ~300 real notifications) checked in the situations that used to give wrong animations. */
public class AuditTest {
    static final String APP_ONLY = "^(ig|sc|dc|tg|ms|wa|gd|gp|gf|gm|gmeet|gcal|gtasks|gkeep|gmaps|gplay|gemini|gpay|gyt|gphone|emochi|janitor)_.*";

    /** an app's own animation (Instagram's story ring, a Snapchat streak, a Drive upload…) never comes from another app saying the same words */
    @Test public void noAppAnimationLeaksToOtherApps() {
        List<String> bad = new ArrayList<>();
        for (String[] c : AllAnimationsTest.CASES) {
            if (!c[5].matches(APP_ONLY)) continue;
            String[] o = c.clone(); o[0] = "com.example.other"; o[1] = ""; if (o[2].startsWith("h:")) o[2] = "p";
            String got = AllAnimationsTest.run(o);
            String fam = c[5].substring(0, c[5].indexOf('_') + 1);
            if (got.startsWith(fam)) bad.add(c[0] + " \"" + c[3] + " / " + c[4] + "\" from another app gave " + got);
        }
        assertTrue(bad.size() + " leaks:\n" + String.join("\n", bad), bad.isEmpty());
    }

    /** a friend typing the same words in a chat never picks it: it stays a chat */
    @Test public void friendsWordsNeverPickIt() {
        List<String> bad = new ArrayList<>();
        for (String[] c : AllAnimationsTest.CASES) {
            String body = (c[3] + " " + c[4]).trim();
            String got = Feeds.anim("com.whatsapp", "", "msg", "Ravi", body, body, "Ravi", "");
            if (!got.startsWith("wa_")) bad.add("\"" + body + "\" from a friend gave " + got);
        }
        assertTrue(bad.size() + " wrong:\n" + String.join("\n", bad), bad.isEmpty());
    }

    /** the same notification in capitals or with extra spaces gets the same animation */
    @Test public void capitalsAndSpacesDoNotMatter() {
        List<String> bad = new ArrayList<>();
        for (String[] c : AllAnimationsTest.CASES) {
            String[] u = c.clone(); u[3] = c[3].toUpperCase(java.util.Locale.US); u[4] = c[4].toUpperCase(java.util.Locale.US);
            String[] w = c.clone(); w[3] = " " + c[3].replace(" ", "  ") + " "; w[4] = c[4].replace(" ", "  ") + " ";
            String gu = AllAnimationsTest.run(u), gw = AllAnimationsTest.run(w);
            String[] d = c.clone(); d[3] = c[3].replace("…", "..."); d[4] = c[4].replace("…", "..."); String gd = AllAnimationsTest.run(d);
            if (!gd.equals(c[5])) bad.add("DOTS " + c[0] + " \"" + c[3] + " / " + c[4] + "\" gave " + gd + " not " + c[5]);
            if (!gu.equals(c[5])) bad.add("CAPS " + c[0] + " \"" + c[3] + " / " + c[4] + "\" gave " + gu + " not " + c[5]);
            if (!gw.equals(c[5])) bad.add("SPACES " + c[0] + " \"" + c[3] + " / " + c[4] + "\" gave " + gw + " not " + c[5]);
        }
        assertTrue(bad.size() + " wrong:\n" + String.join("\n", bad), bad.isEmpty());
    }
    /** the button you tap in one app never changes another app's notification */
    @Test public void tapsStayInTheirApp() {
        Feeds.clicked("com.instagram.android", "Close Friends", "");
        List<String> bad = new ArrayList<>();
        for (String[] c : AllAnimationsTest.CASES) { if (c[0].equals("com.instagram.android") || c[2].startsWith("h:")) continue; String got = AllAnimationsTest.run(c); if (!got.equals(c[5])) bad.add(c[0] + " \"" + c[3] + "\" gave " + got); }
        Feeds.hintUsed("com.instagram.android");
        assertTrue(bad.size() + " changed:\n" + String.join("\n", bad), bad.isEmpty());
    }
}
