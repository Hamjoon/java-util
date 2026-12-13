package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZoneOffset;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class ZoneOffsetConversionsTest {

    private final Converter converter = new Converter(new ConverterOptions());

    @Test
    public void testToMap_WithUtcOffset() {
        ZoneOffset offset = ZoneOffset.UTC; // "Z"
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertEquals("UTC offset should be represented as \"Z\"",
                "Z", result.get(MapConversions.ZONE_OFFSET));
    }

    @Test
    public void testToMap_WithPositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0); // "+02:00"
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("+02:00", result.get(MapConversions.ZONE_OFFSET));
    }

    @Test
    public void testToMap_WithNegativeOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30); // "-05:30"
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("-05:30", result.get(MapConversions.ZONE_OFFSET));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidObjectThrowsClassCastException() {
        // Passing a type that is not a ZoneOffset should cause a ClassCastException
        ZoneId notAnOffset = ZoneId.of("America/New_York");
        ZoneOffsetConversions.toMap(notAnOffset, converter);
    }

    @Test
    public void testToZoneId_ReturnsSameInstance() {
        ZoneId zoneId = ZoneOffset.ofHours(3); // "+03:00"
        ZoneId result = ZoneOffsetConversions.toZoneId(zoneId, converter);
        assertSame("toZoneId should return the exact same instance", zoneId, result);
    }

    @Test
    public void testToTimeZone_UtcOffset() {
        ZoneOffset offset = ZoneOffset.UTC;
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, converter);

        assertNotNull("TimeZone must not be null", tz);
        assertEquals("UTC should map to ID \"GMT\"", "GMT", tz.getID());
        assertEquals("UTC raw offset must be zero", 0, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_PositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // "+05:30"
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, converter);

        assertNotNull(tz);
        assertEquals("GMT+05:30", tz.getID());

        int expectedMillis = (int) (offset.getTotalSeconds() * 1000L);
        assertEquals("Raw offset must match the ZoneOffset total seconds", expectedMillis, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_NegativeOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-4, -45); // "-04:45"
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, converter);

        assertNotNull(tz);
        assertEquals("GMT-04:45", tz.getID());

        int expectedMillis = (int) (offset.getTotalSeconds() * 1000L);
        assertEquals("Raw offset must match the ZoneOffset total seconds", expectedMillis, tz.getRawOffset());
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_WithInvalidObjectThrowsClassCastException() {
        // Passing a non‑ZoneOffset object should result in a ClassCastException
        ZoneId notAnOffset = ZoneId.of("Europe/Paris");
        ZoneOffsetConversions.toTimeZone(notAnOffset, converter);
    }
}
