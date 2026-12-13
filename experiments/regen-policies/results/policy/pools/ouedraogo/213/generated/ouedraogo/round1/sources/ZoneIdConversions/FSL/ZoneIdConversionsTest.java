package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    // Helper to create a minimal Converter instance – the conversion methods do not use it.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_WithSimpleZoneId() {
        ZoneId zoneId = ZoneId.of("UTC");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, dummyConverter());

        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Map value should be the zone ID string",
                     "UTC", result.get("zone"));
    }

    @Test
    public void testToMap_WithRegionBasedZoneId() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, dummyConverter());

        assertEquals("America/New_York", result.get("zone"));
    }

    @Test
    public void testToMap_AllowsModificationOfReturnedMap() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, dummyConverter());

        // The contract does not forbid modifications; ensure we can change it without exception.
        result.put("extra", "value");
        assertEquals("value", result.get("extra"));
        assertEquals(2, result.size());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInputThrowsNPE() {
        ZoneIdConversions.toMap(null, dummyConverter());
    }

    @Test
    public void testToTimeZone_WithUtc() {
        ZoneId zoneId = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, dummyConverter());

        assertNotNull("TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", "UTC", tz.getID());
    }

    @Test
    public void testToTimeZone_WithRegionBasedZoneId() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, dummyConverter());

        assertEquals("Asia/Tokyo", tz.getID());
    }

    @Test
    public void testToTimeZone_WithFixedOffsetZoneId() {
        ZoneId zoneId = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, dummyConverter());

        // TimeZone IDs for fixed offsets are of the form "GMT+05:30"
        assertEquals("GMT+05:30", tz.getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullInputThrowsNPE() {
        ZoneIdConversions.toTimeZone(null, dummyConverter());
    }

    @Test
    public void testToZoneOffset_WithUtc() {
        ZoneId zoneId = ZoneId.of("UTC");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, dummyConverter());

        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_WithFixedOffsetZoneId() {
        ZoneId zoneId = ZoneOffset.ofHoursMinutes(-4, 0); // -04:00
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, dummyConverter());

        assertEquals(ZoneOffset.ofHoursMinutes(-4, 0), offset);
    }

    @Test
    public void testToZoneOffset_WithRegionBasedZoneId() {
        ZoneId zoneId = ZoneId.of("America/Los_Angeles");
        ZoneOffset expected = zoneId.getRules().getOffset(Instant.now());

        ZoneOffset actual = ZoneIdConversions.toZoneOffset(zoneId, dummyConverter());

        assertEquals("Offset should match the current offset for the zone",
                     expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_NullInputThrowsNPE() {
        ZoneIdConversions.toZoneOffset(null, dummyConverter());
    }
}
