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

import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.Assert.*;

public class TimeZoneConversionsTest {

    // a simple Converter instance – the conversion methods under test ignore it,
    // but the signature requires a non‑null value.
    private final Converter converter = new Converter(new ConverterOptions());

    @Test
    public void testToStringReturnsTimeZoneId() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        String result = TimeZoneConversions.toString(tz, converter);
        assertEquals("UTC", result);
    }

    @Test
    public void testToZoneIdMatchesTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, converter);
        assertEquals(tz.toZoneId(), zoneId);
    }

    @Test
    public void testToMapContainsZoneKeyWithCorrectValue() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, converter);
        assertNotNull(map);
        assertTrue(map.containsKey(ZONE));
        assertEquals(tz.getID(), map.get(ZONE));
        // Map should contain exactly one entry
        assertEquals(1, map.size());
    }

    @Test
    public void testToZoneOffsetZeroUtc() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffsetPositiveWholeHours() {
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void testToZoneOffsetNegativeWholeHours() {
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.ofHours(-5), offset);
    }

    @Test
    public void testToZoneOffsetPositiveHalfHour() {
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
        ZoneOffset offset = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), offset);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithInvalidSourceThrowsException() {
        // Passing a non‑TimeZone object should cause a ClassCastException
        String notATimeZone = "I am not a TimeZone";
        TimeZoneConversions.toString(notATimeZone, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneIdWithInvalidSourceThrowsException() {
        Integer notATimeZone = 42;
        TimeZoneConversions.toZoneId(notATimeZone, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidSourceThrowsException() {
        Object notATimeZone = new Object();
        TimeZoneConversions.toMap(notATimeZone, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffsetWithInvalidSourceThrowsException() {
        Double notATimeZone = 3.14;
        TimeZoneConversions.toZoneOffset(notATimeZone, converter);
    }
}
