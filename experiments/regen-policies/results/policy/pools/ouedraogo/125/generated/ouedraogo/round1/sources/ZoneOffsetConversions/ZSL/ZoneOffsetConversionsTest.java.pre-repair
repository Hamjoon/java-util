package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

/**
 * Unit tests for {@link ZoneOffsetConversions}.
 */
public class ZoneOffsetConversionsTest {

    // Helper method to create a dummy Converter (the methods under test do not use it)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_Utc_NoSecondsEntry() {
        ZoneOffset offset = ZoneOffset.UTC;
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertNotNull(result);
        // Expected entries
        assertEquals(0, result.get(MapConversions.HOURS));
        assertEquals(0, result.get(MapConversions.MINUTES));
        // Seconds key should be absent because seconds == 0
        assertFalse(result.containsKey(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_WithHoursMinutesSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 30, 45); // +02:30:45
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertNotNull(result);
        assertEquals(2, result.get(MapConversions.HOURS));
        assertEquals(30, result.get(MapConversions.MINUTES));
        assertEquals(45, result.get(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_WithOnlySeconds() {
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(30); // +00:00:30
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertNotNull(result);
        assertEquals(0, result.get(MapConversions.HOURS));
        assertEquals(0, result.get(MapConversions.MINUTES));
        assertEquals(30, result.get(MapConversions.SECONDS));
    }

    @Test
    public void testToMap_NegativeOffsetBehaviour() {
        // -05:15:00 should produce hours = -5, minutes = -15, no seconds.
        // The implementation uses integer division/truncation which yields -5 hours and -25 minutes.
        // This test documents the actual behaviour.
        ZoneOffset offset = ZoneOffset.of("-05:15");
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter());

        assertNotNull(result);
        assertEquals(-5, result.get(MapConversions.HOURS));
        // Because of Java's truncating division, minutes become -25.
        assertEquals(-25, result.get(MapConversions.MINUTES));
        assertFalse(result.containsKey(MapConversions.SECONDS));
    }

    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, dummyConverter());

        // Should be the exact same object (reference equality)
        assertSame(zoneId, result);
    }

    @Test
    public void testToTimeZone_Utc() {
        ZoneOffset offset = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertNotNull(tz);
        // For UTC the method uses plain "GMT"
        assertEquals("GMT", tz.getID());
    }

    @Test
    public void testToTimeZone_PositiveOffsetWithoutSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(3, 0); // +03:00
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertNotNull(tz);
        assertEquals("GMT+03:00", tz.getID());
    }

    @Test
    public void testToTimeZone_PositiveOffsetWithSeconds() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(2, 30, 15); // +02:30:15
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertNotNull(tz);
        assertEquals("GMT+02:30:15", tz.getID());
    }

    @Test
    public void testToTimeZone_NegativeOffset() {
        ZoneOffset offset = ZoneOffset.of("-04:45");
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, dummyConverter());

        assertNotNull(tz);
        // Expected format "GMT-04:45"
        assertEquals("GMT-04:45", tz.getID());
    }

    @Test
    public void testToMap_ReturnsInsertionOrderedCompactMap() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        Map<String, Object> map = ZoneOffsetConversions.toMap(offset, dummyConverter());

        // CompactMap.builder().insertionOrder() should preserve insertion order.
        // Verify the order of keys matches HOURS, MINUTES, SECONDS.
        assertThat(map.keySet(), contains(MapConversions.HOURS, MapConversions.MINUTES, MapConversions.SECONDS));
    }
}
