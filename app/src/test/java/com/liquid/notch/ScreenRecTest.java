package com.liquid.notch;

import org.junit.Test;
import static org.junit.Assert.*;

/** v8.1: the screen recorder's notice gives the island's steady red dot; a voice recorder keeps its own red timer. */
public class ScreenRecTest {
    @Test public void screenRecordersAreFound() {
        assertTrue(Feeds.screenRecorder("com.oplus.screenrecorder", "screen recorder · recording 00:12"));
        assertTrue(Feeds.screenRecorder("com.miui.screenrecorder", "recording"));
        assertTrue(Feeds.screenRecorder("com.samsung.android.app.smartcapture", "screen recorder · tap to stop"));
        assertTrue(Feeds.screenRecorder("com.android.systemui", "recording screen · tap to stop"));
        assertTrue(Feeds.screenRecorder("com.android.systemui", "screen recording"));
    }
    @Test public void voiceRecordersAreNot() {
        assertFalse(Feeds.screenRecorder("com.android.soundrecorder", "recording · 01:22"));
        assertFalse(Feeds.screenRecorder("com.coloros.soundrecorder", "recording"));
        assertFalse(Feeds.screenRecorder("com.android.systemui", "call recording"));
    }
}
