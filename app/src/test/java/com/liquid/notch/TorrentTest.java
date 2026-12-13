package com.liquid.notch;

import static org.junit.Assert.*;
import org.junit.Test;

/** torrent apps (BitTorrent, µTorrent…): counts from the notification, the % from the app's own screen, moving on with the time left */
public class TorrentTest {
    @Test public void counts() {
        assertEquals(1, Feeds.torrentActive("downloading: 1 seeding: 0"));
        assertEquals(0, Feeds.torrentActive("downloading: 0 seeding: 1"));
        assertEquals(-1, Feeds.torrentActive("seeding: 2"));
        assertTrue(Feeds.TORRENT.matcher("com.bittorrent.client").find() && Feeds.TORRENT.matcher("com.utorrent.client").find());
    }
    @Test public void bitTorrentScreen() {
        Feeds.Torrent t = Feeds.torrentFromScreen("Torrents All In Progress Completed In Progress(1) Pause All Infirmary 2026 1080p WEB-D... 25% 268 MB/1.09 GB · 1.5 MB/s · 8m 40s Want an Ad-free experience?");
        assertNotNull(t);
        assertEquals(24.6, t.pct, 0.5);   // 268 MB of 1.09 GB
        assertEquals(520, t.eta);
        assertEquals(1.5e6, t.rate, 1);
    }
    @Test public void movesOnAndNeverHits100() {
        Feeds.Torrent t = Feeds.torrentFromScreen("Movie 25% 268 MB/1.09 GB · 1.5 MB/s · 8m 40s"); Feeds.torrentSeen("com.bittorrent.client", t);
        double[] half = Feeds.torrentNow("com.bittorrent.client", t.at + 260000L);
        assertTrue(half[0] > 55 && half[0] < 70); assertEquals(260, half[1], 1);
        assertEquals(99, Feeds.torrentNow("com.bittorrent.client", t.at + 3600000L)[0], 0.01);
        Feeds.torrentGone("com.bittorrent.client");
        assertEquals(-1, Feeds.torrentNow("com.bittorrent.client", t.at)[0], 0);
    }
    @Test public void pausedOrWaitingIsGrey() {
        assertTrue(Feeds.stalled("paused · movie.mkv")); assertTrue(Feeds.stalled("waiting for network")); assertTrue(Feeds.stalled("download pending"));
        assertFalse(Feeds.stalled("downloading… 2 min left")); assertFalse(Feeds.stalled("movie.mkv 223 mb / 2.11 gb"));
    }
    @Test public void leftText() { assertEquals("9 min left", Feeds.leftText(520)); assertEquals("1 h 5 min left", Feeds.leftText(3900)); assertEquals("40 s left", Feeds.leftText(40)); }
}
