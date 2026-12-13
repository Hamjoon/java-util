package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeZoneConversionsTest {

    // ------------------------------------------------------------
    // Helper – a minimal Converter instance required by the API
    // ------------------------------------------------------------
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    // ------------------------------------------------------------
    // 1. List of public (package‑visible) static methods in TimeZoneConversions
    // ------------------------------------------------------------
    // static String toString(Object from, Converter converter)
    // static ZoneId toZoneId(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static ZoneOffset toZoneOffset(Object from, Converter converter)

    // ------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------

    @Test
    public void testToString_WithUtcTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        String result = TimeZoneConversions.toString(tz, CONVERTER);
        assertEquals("UTC", result);
    }

    @Test
    public void testToString_WithNewYorkTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, CONVERTER);
        assertEquals("America/New_York", result);
    }

    @Test
    public void testToZoneId_ReturnsEquivalentZoneId() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, CONVERTER);
        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test
    public void testToMap_ContainsZoneKeyWithCorrectId() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, CONVERTER);
        assertThat(map, hasKey(MapConversions.ZONE));
        assertEquals("Asia/Tokyo", map.get(MapConversions.ZONE));
        // The map should be an instance of CompactMap (builder creates that type)
        assertTrue(map instanceof CompactMap);
    }

    @Test
    public void testToZoneOffset_UtcZeroOffset() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, CONVERTER);
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_PositiveOffset() {
        // GMT+02:00 has raw offset 2 * 60 * 60 * 1000 = 7200000 ms
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, CONVERTER);
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void testToZoneOffset_NegativeOffset() {
        // GMT-05:00 has raw offset -5 * 60 * 60 * 1000 = -18000000 ms
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, CONVERTER);
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    // ------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToString_NullFromThrowsNPE() {
        TimeZoneConversions.toString(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneId_NullFromThrowsNPE() {
        TimeZoneConversions.toZoneId(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFromThrowsNPE() {
        TimeZoneConversions.toMap(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_NullFromThrowsNPE() {
        TimeZoneConversions.toZoneOffset(null, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WrongObjectTypeThrowsCCE() {
        TimeZoneConversions.toString("NotATimeZone", CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneId_WrongObjectTypeThrowsCCE() {
        TimeZoneConversions.toZoneId(12345, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongObjectTypeThrowsCCE() {
        TimeZoneConversions.toMap(new Object(), CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_WrongObjectTypeThrowsCCE() {
        TimeZoneConversions.toZoneOffset(new java.util.Date(), CONVERTER);
    }

    @Test(expected = java.time.DateTimeException.class)
    public void testToZoneOffset_OffsetOutOfRangeThrowsException() {
        // Create a TimeZone with an artificial offset beyond +/-18 hours.
        // Since java.util.TimeZone does not allow such values directly,
        // we use a custom subclass (allowed because it does not mock or
        // subclass library abstractions, only java.util.TimeZone).
        TimeZone tz = new TimeZone() {
            @Override
            public String getID() { return "GMT+20:00"; }

            @Override
            public int getRawOffset() { return 20 * 60 * 60 * 1000; } // 20 hours in ms

            @Override
            public void setRawOffset(int offsetMillis) {}

            @Override
            public int getOffset(long date) { return getRawOffset(); }

            @Override
            public void setID(String ID) {}

            @Override
            public boolean useDaylightTime() { return false; }

            @Override
            public boolean inDaylightTime(java.util.Date date) { return false; }

            @Override
            public Object clone() { return this; }
        };
        // This should trigger ZoneOffset.ofTotalSeconds to throw DateTimeException
        TimeZoneConversions.toZoneOffset(tz, CONVERTER);
    }

    // ------------------------------------------------------------
    // Additional sanity checks for map ordering (insertion order preserved)
    // ------------------------------------------------------------
    @Test
    public void testToMap_InsertionOrderPreserved() {
        TimeZone tz = TimeZone.getTimeZone("Europe/London");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, CONVERTER);
        // The map created by CompactMap.builder().insertionOrder() should retain insertion order.
        // Since we only put a single entry, the iterator order must contain that entry first.
        assertEquals("Europe/London", map.entrySet().iterator().next().getValue());
    }
}
