package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeZoneConversionsTest {

    /** Helper to create a minimal Converter instance required by the conversion methods. */
    private static Converter buildConverter() {
        // Converter has a public constructor that accepts a ConverterOptions instance.
        // The default constructor of ConverterOptions is assumed to be available.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_ReturnsTimeZoneId() {
        Converter conv = buildConverter();

        TimeZone utc = TimeZone.getTimeZone("UTC");
        String resultUtc = TimeZoneConversions.toString(utc, conv);
        assertEquals("UTC", resultUtc);

        TimeZone pst = TimeZone.getTimeZone("America/Los_Angeles");
        String resultPst = TimeZoneConversions.toString(pst, conv);
        assertEquals("America/Los_Angeles", resultPst);
    }

    @Test
    public void testToZoneId_ConvertsCorrectly() {
        Converter conv = buildConverter();

        TimeZone utc = TimeZone.getTimeZone("UTC");
        ZoneId zoneIdUtc = TimeZoneConversions.toZoneId(utc, conv);
        assertEquals(ZoneId.of("UTC"), zoneIdUtc);

        TimeZone est = TimeZone.getTimeZone("America/New_York");
        ZoneId zoneIdEst = TimeZoneConversions.toZoneId(est, conv);
        // The ZoneId produced by TimeZone should match the one from ZoneId.of()
        assertEquals(ZoneId.of("America/New_York"), zoneIdEst);
    }

    @Test
    public void testToMap_ProducesMapWithZoneKey() {
        Converter conv = buildConverter();

        TimeZone tokyo = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tokyo, conv);

        // Verify the map is not null and contains exactly one entry
        assertNotNull(map);
        assertThat(map.keySet(), contains(MapConversions.ZONE));
        assertEquals("Asia/Tokyo", map.get(MapConversions.ZONE));

        // The map implementation should be a CompactMap (insertion‑order variant)
        assertTrue(map instanceof CompactMap);
        // Verify insertion order – the ZONE key should be the first (and only) key
        assertEquals(MapConversions.ZONE, map.keySet().iterator().next());
    }

    @Test
    public void testToZoneOffset_ZeroOffset() {
        Converter conv = buildConverter();

        TimeZone utc = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(utc, conv);
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_PositiveWholeHour() {
        Converter conv = buildConverter();

        // GMT+2 (e.g., Europe/Berlin without DST)
        TimeZone tz = TimeZone.getTimeZone("Europe/Berlin");
        // Force the raw offset to the standard offset (ignoring DST) by using a date in winter
        // However, getRawOffset already returns the standard offset, which for Berlin is +01:00 in winter.
        // To test a +02:00 offset we use a zone that is permanently +02:00, such as Africa/Johannesburg.
        TimeZone plusTwo = TimeZone.getTimeZone("Africa/Johannesburg");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(plusTwo, conv);
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void testToZoneOffset_NegativeWholeHour() {
        Converter conv = buildConverter();

        // GMT-5 (e.g., America/New_York standard time)
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(newYork, conv);
        // In standard time New York is -05:00; getRawOffset returns -5 * 60 * 60 * 1000
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test
    public void testToZoneOffset_NonWholeHour() {
        Converter conv = buildConverter();

        // Asia/Kolkata is UTC+05:30 (non‑whole hour)
        TimeZone kolkata = TimeZone.getTimeZone("Asia/Kolkata");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(kolkata, conv);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullArgumentThrows() {
        Converter conv = buildConverter();
        TimeZoneConversions.toString(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullArgumentThrows() {
        Converter conv = buildConverter();
        TimeZoneConversions.toZoneId(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullArgumentThrows() {
        Converter conv = buildConverter();
        TimeZoneConversions.toMap(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_NullArgumentThrows() {
        Converter conv = buildConverter();
        TimeZoneConversions.toZoneOffset(null, conv);
    }
}
