package com.liquid.notch;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.Test;

/** Every setting the settings page (assets/ui/app.js) reads or writes exists on the phone side with a default,
 *  and every page the page links to is defined. */
public class UiKeysTest {
    private static String read(String p) throws Exception {
        java.io.File f = new java.io.File(p); if (!f.exists()) f = new java.io.File("app/" + p);
        return new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
    }
    @Test public void settingsUsedByThePageExist() throws Exception {
        java.lang.reflect.Field fd = P.class.getDeclaredField("DEF"); fd.setAccessible(true);
        @SuppressWarnings("unchecked") Map<String, Object> def = (Map<String, Object>) fd.get(null);
        String js = read("src/main/assets/ui/app.js");
        Pattern[] ps = {Pattern.compile("\\btg\\('(\\w+)'"), Pattern.compile("\\brange\\('[^']*', '(\\w+)'"), Pattern.compile("\\bseg\\('[^']*', '(\\w+)'"),
                Pattern.compile("\\bcolors\\('[^']*', '(\\w+)'"), Pattern.compile("\\bfield\\('[^']*', '[^']*', '(\\w+)'"), Pattern.compile("onOff\\('(\\w+)'\\)"),
                Pattern.compile("data-set=\"(\\w+)\""), Pattern.compile("nApps\\('(\\w+)'\\)"), Pattern.compile("\\bS\\.(\\w+)")};
        int n = 0;
        for (Pattern p : ps) { Matcher m = p.matcher(js); while (m.find()) { n++; assertTrue("the page uses a setting the phone does not know: " + m.group(1), def.containsKey(m.group(1))); } }
        assertTrue("checked " + n, n > 150);
    }
    @Test public void everyLinkedPageExists() throws Exception {
        String js = read("src/main/assets/ui/app.js");
        Matcher m = Pattern.compile("nav\\('\\w+', K\\.\\w+, '[^']*', .*?, '([\\w:]+)'(?:, '[^']*')?\\)").matcher(js); int n = 0;
        while (m.find()) { String pg = m.group(1); n++; if (pg.startsWith("apps:")) continue; assertTrue("missing page " + pg, js.contains("P." + pg + " = ")); }
        assertTrue(n > 30);
    }
    @Test public void bridgeActionsTheBridgeKnows() throws Exception {
        String js = read("src/main/assets/ui/app.js"), jv = read("src/main/java/com/liquid/notch/MainActivity.java");
        Matcher m = Pattern.compile("act\\('(\\w+)'").matcher(js);
        java.util.Set<String> local = new java.util.HashSet<>(java.util.Arrays.asList("demo", "resetDisplay", "city", "refetch", "checkUpdate", "copy", "restoreSheet", "restore", "reset", "resetYes", "closeSheet", "install", "popupOk", "gLater", "gGo", "gBack1", "gBack2", "gDone", "setAll", "swapSet", "swapReset", "teachNew", "teachGo", "teachStop", "learnDel", "learnToggle", "learnWord", "learnPick", "learnSet", "ctxPick", "ctxSet", "ctxOff", "ctxSwap", "playAnim", "recentFix", "recentClear", "playWx", "playChg"));   // the setup guide buttons are handled in app.js (guideAct)
        while (m.find()) { String a = m.group(1); if (local.contains(a) && !jv.contains("case \"" + a + "\"")) continue; assertTrue("the phone side has no action " + a, jv.contains("case \"" + a + "\"")); }
        Matcher m2 = Pattern.compile("data-act=\"(\\w+)\"|step\\([^)]*'(open|ask)'").matcher(js);
        while (m2.find()) { String a = m2.group(1) != null ? m2.group(1) : m2.group(2); if (local.contains(a)) continue; assertTrue("unknown button action " + a, jv.contains("case \"" + a + "\"")); }
    }
}
