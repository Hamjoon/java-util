package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeZoneConversionsTest {

    /** Helper to create a dummy Converter – the methods under test never use it. */
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor if available.
        // If not, passing null works because the methods ignore the converter argument.
        return new Converter(null);
    }

    /* -------------------------------------------------
       Tests for toString(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void testToStringTypical() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("America/New_York", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        TimeZoneConversions.toString(null, dummyConverter());
    }

    /* -------------------------------------------------
       Tests for toZoneId(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void testToZoneIdTypical() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneIdNullInput() {
        TimeZoneConversions.toZoneId(null, dummyConverter());
    }

    /* -------------------------------------------------
       Tests for toMap(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void testToMapContainsZoneKey() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        // The map should contain exactly one entry with key MapConversions.ZONE
        assertThat(map, aMapWithSize(1));
        assertTrue("Map should contain the ZONE key", map.containsKey(MapConversions.ZONE));
        assertEquals("UTC", map.get(MapConversions.ZONE));
    }

    @Test
    public void testToMapInsertionOrderPreserved() {
        // CompactMap.builder().insertionOrder() creates a map that preserves insertion order.
        // Since we only insert one entry, we verify that the iterator returns the entry we expect.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        // Verify the first (and only) key is the ZONE constant.
        String firstKey = map.keySet().iterator().next();
        assertEquals(MapConversions.ZONE, firstKey);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        TimeZoneConversions.toMap(null, dummyConverter());
    }

    /* -------------------------------------------------
       Tests for toZoneOffset(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void testToZoneOffsetZero() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffsetPositiveWholeHours() {
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void testToZoneOffsetNegativeWholeHours() {
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test
    public void testToZoneOffsetNonWholeHour() {
        // Asia/Kathmandu is UTC+05:45 (5 hours 45 minutes)
        TimeZone tz = TimeZone.getTimeZone("Asia/Kathmandu");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());

        // Expected offset in seconds: 5 * 3600 + 45 * 60 = 20700 seconds
        ZoneOffset expected = ZoneOffset.ofTotalSeconds(20700);
        assertEquals(expected, offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffsetNullInput() {
        TimeZoneConversions.toZoneOffset(null, dummyConverter());
    }
}
