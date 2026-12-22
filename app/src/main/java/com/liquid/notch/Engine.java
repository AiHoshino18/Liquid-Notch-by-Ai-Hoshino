package com.liquid.notch;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds everything that wants the island and picks what shows: the most important item in the big island,
 *  the next one (of another kind) in the small second island ("dual notch"). Swiping sideways cycles through them. */
final class Engine {
    private final Map<String, Live> items = new LinkedHashMap<>();
    private String pinned;   // a key the user swiped to; it stays first until it goes away or something more urgent comes

    /** @return true when the visible content changed */
    boolean put(Live l) {
        Live old = items.get(l.key);
        items.put(l.key, l);
        // something new: a new notification, a new message in a chat already there, a new upload / download. The blank page lets it through
        if (old == null || l.type == Live.NOTIF && l.posted > old.posted || l.type == Live.ALERT && l.posted > old.posted) freshAt.put(l.key, System.currentTimeMillis());
        // a NEW live activity (music starting, a download, a timer, plugging in …) comes to the front; swipe to go back to the one you had
        if (old == null && l.until <= 0 && swipeable(l) && l.type != Live.CHARGE && !blank()) pinned = l.key;   // on the blank page it stays blank
        return old == null || !old.sameAs(l);
    }
    /** things you can swipe between (not a ringing call or an open panel, not the idle island) */
    static boolean swipeable(Live l) { return l.type > Live.QUICK && l.type != Live.IDLE && l.type != Live.UNLOCK; }
    /** a pop-up that comes and goes by itself (a notification, an alert) */
    static boolean popup(Live l) { return l.until > 0 && (l.type == Live.NOTIF || l.type == Live.ALERT || l.type == Live.UNLOCK || l.type == Live.BT); }
    boolean remove(String key) { if (key.equals(pinned)) pinned = null; return items.remove(key) != null; }
    Live get(String key) { return items.get(key); }
    boolean has(int type) { for (Live l : items.values()) if (l.type == type) return true; return false; }
    int size() { return items.size(); }

    void removeType(int type) {
        for (Iterator<Live> it = items.values().iterator(); it.hasNext(); ) { Live l = it.next(); if (l.type == type) { if (l.key.equals(pinned)) pinned = null; it.remove(); } }
    }

    /** Drops passing items whose time is up. @return true if something went */
    boolean sweep(long now) {
        boolean ch = false;
        for (Iterator<Live> it = items.values().iterator(); it.hasNext(); ) { Live l = it.next(); if (l.expired(now)) { if (l.key.equals(pinned)) pinned = null; it.remove(); ch = true; } }
        return ch;
    }

    /** Next time a passing item ends (0 = none) */
    long nextExpiry() { long t = 0; for (Live l : items.values()) if (l.until > 0 && (t == 0 || l.until < t)) t = l.until; return t; }

    /** Everything in show order: urgent first (call, alarm, volume, quick controls), then the pinned one, then by type, newest first */
    List<Live> ordered() {
        List<Live> l = new ArrayList<>(items.values());
        java.util.Collections.sort(l, (a, b) -> {
            int ra = rank(a), rb = rank(b);
            if (ra != rb) return ra - rb;
            return Long.compare(b.posted, a.posted);
        });
        return l;
    }
    private int rank(Live l) {
        if (l.type <= Live.QUICK) return (l.type - 100) * 10;
        if (popup(l)) return -600;
        if (l.type == Live.CHARGE && System.currentTimeMillis() - l.posted <= 8000) return -550;   // just plugged in: shows first for a moment, like a pop-up   // a pop-up passes in front, then the island goes back to yours
        if (l.key.equals(pinned)) return -500;
        if (l.type == Live.CHARGE && System.currentTimeMillis() - l.posted > 8000) return Live.MUSIC * 10 + 5;   // charging stays all the way, but behind music after its first moments
        return l.type * 10;
    }
    /** the order without your pick (swiping goes round this) */
    private List<Live> natural() { String was = pinned; pinned = null; List<Live> o = ordered(); pinned = was; List<Live> out = new ArrayList<>(); for (Live x : o) if (swipeable(x) && !popup(x)) out.add(x); return out; }
    /** {this one's place, how many} among the live activities you can swipe between */
    int[] page(String key) { List<Live> n = natural(); for (int i = 0; i < n.size(); i++) if (n.get(i).key.equals(key)) return new int[]{i, n.size()}; return new int[]{0, 0}; }

    Live top() { List<Live> o = ordered(); return o.isEmpty() ? null : o.get(0); }

    /** The second island: the first item of a different kind than the top one */
    Live second() {
        List<Live> o = ordered(); if (o.size() < 2) return null;
        Live t = o.get(0);
        for (int i = 1; i < o.size(); i++) if (o.get(i).type != t.type) return o.get(i);
        return null;
    }

    /** bring this item to the big island (tap on the second island) */
    void pin(String key) { if (items.containsKey(key)) pinned = key; }

    /** the blank page: you swiped to an empty island; it stays empty (live activities wait behind it, pop-ups still pass) until you swipe again */
    static final String BLANK = "__blank__";
    static final Live BLANK_LIVE = new Live(BLANK, Live.IDLE);
    boolean blank() { return BLANK.equals(pinned); }
    final java.util.Map<String, Long> freshAt = new java.util.HashMap<>();
    /** on the blank page the newest thing still shows, for its full time (at least the animation time), then the island is blank again */
    boolean justNew(Live l) { Long t = freshAt.get(l.key); return t != null && System.currentTimeMillis() - t < 1000L * Math.max(8, P.i("animSec")) + 500; }

    /** Swipe: bring the next (dir > 0) or previous item to the front. Goes round all of them (not just the first two), and the blank page after the last one. */
    Live cycle(int dir) {
        List<Live> o = ordered();
        if (!o.isEmpty() && o.get(0).type <= Live.QUICK) return o.get(0);   // a ringing call or open panel cannot be swiped away
        if (!o.isEmpty() && popup(o.get(0))) items.remove(o.get(0).key);   // swiping a passing pop-up sends it away
        if (!o.isEmpty() && o.get(0).type == Live.CHARGE) o.get(0).posted = Math.min(o.get(0).posted, System.currentTimeMillis() - 9000);   // swiped past the "just plugged in" moment: charging goes back in line
        List<Live> nat = natural(); if (nat.isEmpty()) { boolean was = blank(); pinned = null; return was ? BLANK_LIVE : null; }
        boolean withBlank = P.b("swipeBlank"); int n = nat.size(), slots = n + (withBlank ? 1 : 0);
        int idx = -1;
        if (blank()) idx = n;
        else {
            String cur = o.isEmpty() ? "" : o.get(0).key; for (int i = 0; i < n; i++) if (nat.get(i).key.equals(cur)) idx = i;
            if (idx < 0) { for (int i = 0; i < n; i++) if (nat.get(i).key.equals(pinned)) idx = i; if (idx < 0) { pinned = nat.get(0).key; return nat.get(0); } }
        }
        if (slots < 2) return nat.get(0);
        int next = ((idx + (dir > 0 ? 1 : -1)) % slots + slots) % slots;
        if (next == n) { pinned = BLANK; return BLANK_LIVE; }
        Live l = nat.get(next); pinned = l.key;   // stays on the one you swiped to
        return l;
    }
}
