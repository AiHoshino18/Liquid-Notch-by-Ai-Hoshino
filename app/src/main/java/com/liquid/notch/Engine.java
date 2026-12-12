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
        return old == null || !old.sameAs(l);
    }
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
        if (l.type <= Live.QUICK) return l.type - 100;
        if (l.key.equals(pinned)) return -50;
        return l.type;
    }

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

    /** Swipe: bring the next (dir > 0) or previous item to the front. Goes round all of them (not just the first two). */
    Live cycle(int dir) {
        List<Live> o = ordered(); if (o.size() < 2) return o.isEmpty() ? null : o.get(0);
        if (o.get(0).type <= Live.QUICK) return o.get(0);   // a ringing call or open panel cannot be swiped away
        String cur = o.get(0).key, was = pinned; pinned = null;
        List<Live> nat = ordered(); pinned = was;          // the natural order, without the pin
        int idx = 0; for (int i = 0; i < nat.size(); i++) if (nat.get(i).key.equals(cur)) idx = i;
        int n = nat.size(), next = ((idx + (dir > 0 ? 1 : -1)) % n + n) % n;
        Live l = nat.get(next); pinned = next == 0 ? null : l.key;
        return l;
    }
}
