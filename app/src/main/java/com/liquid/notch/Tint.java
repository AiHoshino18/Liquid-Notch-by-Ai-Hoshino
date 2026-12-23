package com.liquid.notch;

/**
 * The music wave's colour from the album cover (pure Java, so it is unit tested: TintTest).
 * The old way only looked at colourful pixels: a white, grey or black-and-white cover had none, so the wave fell back to blue.
 * Now a cover that is mostly white / grey / black gets a matching neutral (white for a white cover), and a colourful one its main colour,
 * picked by area (the colour most of the cover has), not the average of every colour (which turned red + green covers brown).
 */
final class Tint {
    private Tint() { }
    static final int WHITE = 0xFFF5F5F7, SILVER = 0xFFC7C7CC;

    /** pixels: ARGB of a small copy of the cover (24×24 is plenty). Returns an opaque colour, never 0 for a real picture. */
    static int cover(int[] px) {
        if (px == null || px.length == 0) return 0;
        float[] hsv = new float[3];
        long[] hue = new long[24]; long colourful = 0, seen = 0, light = 0; double lum = 0;
        long[] hr = new long[24], hg = new long[24], hb = new long[24];
        for (int p : px) {
            if ((p >>> 24) < 200) continue;
            int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255; seen++;
            toHsv(r, g, b, hsv); double l = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0; lum += l; if (l > 0.72) light++;
            if (hsv[1] >= 0.28f && hsv[2] >= 0.28f) { int k = Math.min(23, (int) (hsv[0] / 15f)); hue[k]++; hr[k] += r; hg[k] += g; hb[k] += b; colourful++; }
        }
        if (seen == 0) return 0;
        if (colourful < seen * 0.12) {   // a white, grey or black-and-white cover: a neutral wave that matches it
            double avg = lum / seen;
            return light >= seen * 0.35 || avg > 0.6 ? WHITE : SILVER;   // a black cover gets silver: a black wave would vanish on the black island
        }
        int best = 0; long bn = -1;   // the strongest hue band, with its two neighbours (a gradient cover is one colour, not three)
        for (int k = 0; k < 24; k++) { long n = hue[k] * 2 + hue[(k + 23) % 24] + hue[(k + 1) % 24]; if (n > bn) { bn = n; best = k; } }
        long n = hue[best]; if (n == 0) return SILVER;
        int r = (int) (hr[best] / n), g = (int) (hg[best] / n), b = (int) (hb[best] / n);
        toHsv(r, g, b, hsv); hsv[1] = Math.min(1f, hsv[1] * 1.2f); hsv[2] = Math.max(0.8f, hsv[2]);   // bright enough to read on black
        return fromHsv(hsv);
    }

    static void toHsv(int r, int g, int b, float[] o) {
        float rf = r / 255f, gf = g / 255f, bf = b / 255f, max = Math.max(rf, Math.max(gf, bf)), min = Math.min(rf, Math.min(gf, bf)), d = max - min;
        float h = 0;
        if (d > 0) { if (max == rf) h = 60 * (((gf - bf) / d) % 6); else if (max == gf) h = 60 * ((bf - rf) / d + 2); else h = 60 * ((rf - gf) / d + 4); }
        if (h < 0) h += 360;
        o[0] = h; o[1] = max == 0 ? 0 : d / max; o[2] = max;
    }
    static int fromHsv(float[] hsv) {
        float h = hsv[0], s = hsv[1], v = hsv[2], c = v * s, x = c * (1 - Math.abs((h / 60f) % 2 - 1)), m = v - c, r, g, b;
        if (h < 60) { r = c; g = x; b = 0; } else if (h < 120) { r = x; g = c; b = 0; } else if (h < 180) { r = 0; g = c; b = x; }
        else if (h < 240) { r = 0; g = x; b = c; } else if (h < 300) { r = x; g = 0; b = c; } else { r = c; g = 0; b = x; }
        return 0xFF000000 | (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }
}
