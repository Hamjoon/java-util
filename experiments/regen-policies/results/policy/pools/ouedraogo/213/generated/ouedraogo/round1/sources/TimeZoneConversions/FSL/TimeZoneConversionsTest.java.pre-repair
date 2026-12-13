package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    // Helper to create a dummy Converter (the methods under test never use it)
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringReturnsTimeZoneId() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, dummyConverter());
        assertEquals("America/New_York", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullThrowsNPE() {
        TimeZoneConversions.toString(null, dummyConverter());
    }

    @Test
    public void testToZoneIdMatchesTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, dummyConverter());
        assertEquals(tz.toZoneId(), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneIdWithNullThrowsNPE() {
        TimeZoneConversions.toZoneId(null, dummyConverter());
    }

    @Test
    public void testToMapContainsZoneKeyAndId() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummyConverter());

        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertEquals(tz.getID(), map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullThrowsNPE() {
        TimeZoneConversions.toMap(null, dummyConverter());
    }

    @Test
    public void testToZoneOffsetUtc() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffsetPositive() {
        // GMT+02:00 has a raw offset of 2 * 60 * 60 * 1000 = 7200000 ms
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void testToZoneOffsetNegative() {
        // GMT-05:00 has a raw offset of -5 * 60 * 60 * 1000 = -18000000 ms
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test
    public void testToZoneOffsetWithNonHourOffset() {
        // GMT+05:30 -> 5.5 hours = 5*3600 + 1800 = 19800 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, dummyConverter());
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffsetWithNullThrowsNPE() {
        TimeZoneConversions.toZoneOffset(null, dummyConverter());
    }
}
