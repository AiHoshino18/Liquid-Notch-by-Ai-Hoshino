package com.liquid.notch;

import org.junit.Test;
import static org.junit.Assert.*;

/** The music wave colour from the cover: a white cover gives a white wave (it used to fall back to blue). */
public class TintTest {
    private static int[] fill(int argb, int n) { int[] a = new int[n]; java.util.Arrays.fill(a, argb); return a; }
    private static int hue(int c) { float[] h = new float[3]; Tint.toHsv((c >> 16) & 255, (c >> 8) & 255, c & 255, h); return Math.round(h[0]); }

    @Test public void whiteCoverGivesWhiteWave() {
        assertEquals(Tint.WHITE, Tint.cover(fill(0xFFFFFFFF, 576)));
        int[] px = fill(0xFFF2F2F2, 576); for (int i = 0; i < 40; i++) px[i] = 0xFF202020;   // white cover with black writing
        assertEquals(Tint.WHITE, Tint.cover(px));
        int[] tiny = fill(0xFFFAFAFA, 576); for (int i = 0; i < 30; i++) tiny[i] = 0xFF2E7DFF;   // a small blue logo on white: still a white cover
        assertEquals(Tint.WHITE, Tint.cover(tiny));
    }
    @Test public void blackOrGreyCoverGivesSilverNotBlue() {
        assertEquals(Tint.SILVER, Tint.cover(fill(0xFF000000, 576)));
        assertEquals(Tint.SILVER, Tint.cover(fill(0xFF555555, 576)));
    }
    @Test public void colourfulCoverKeepsItsColour() {
        int red = Tint.cover(fill(0xFFD0201A, 576)); int h = hue(red); assertTrue("red hue " + h, h < 15 || h > 345);
        int[] mix = fill(0xFF1FAF3A, 576); for (int i = 0; i < 150; i++) mix[i] = 0xFFE0261F;   // mostly green, some red: green, not a brown average
        int g = hue(Tint.cover(mix)); assertTrue("green hue " + g, g > 90 && g < 160);
    }
    @Test public void transparentOrEmptyGivesNothing() {
        assertEquals(0, Tint.cover(new int[0]));
        assertEquals(0, Tint.cover(fill(0x00FFFFFF, 100)));
    }
}
