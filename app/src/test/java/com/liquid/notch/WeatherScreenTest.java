package com.liquid.notch;

import static org.junit.Assert.*;
import org.junit.Test;

/** the phone's weather app, read from its screen (ColorOS Weather on a real phone) */
public class WeatherScreenTest {
    @Test public void colorOsWeather() {
        Feeds.Weather w = Feeds.weatherFromScreen("Sogbowli 29 ° Haze 18° / 32° Air quality: 129 - Unhealthy for Sensitive Groups Pollen Very low pollen count View details "
            + "Now 29° 12:00PM 30° 1:00PM 31° 2:00PM 32° 3:00PM 32° 4:00PM 31° Multi-day forecast Line List Today Dec 13 Mostly sunny Tomorrow Dec 14 Partly cloudy");
        assertNotNull(w);
        assertEquals(29, Math.round(w.temp));
        assertEquals(45, w.code);   // haze: the fog sky, not the sun
        assertEquals(32, Math.round(w.hi)); assertEquals(18, Math.round(w.lo));
        assertEquals("Sogbowli", w.place);
        assertEquals("12:00", w.hours.get(0)); assertEquals("13:00", w.hours.get(1)); assertEquals(5, w.hours.size() >= 5 ? 5 : w.hours.size());
        assertEquals(31, Math.round(w.hourTemp.get(1)));
    }
    @Test public void notAWeatherScreen() {
        assertNull(Feeds.weatherFromScreen("Manage cities Add city Settings"));
    }
    @Test public void twelveHour() {
        assertEquals("12 PM", Feeds.hourLabel("12:00")); assertEquals("1 PM", Feeds.hourLabel("13:00")); assertEquals("12 AM", Feeds.hourLabel("00:00")); assertEquals("9:30 AM", Feeds.hourLabel("09:30"));
    }
}
