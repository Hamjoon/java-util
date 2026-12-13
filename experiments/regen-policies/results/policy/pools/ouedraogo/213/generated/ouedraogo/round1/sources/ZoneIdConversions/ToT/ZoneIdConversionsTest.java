package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    // Helper to create a minimal Converter instance required by the static methods.
    private static Converter createConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /* toMap tests                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToMap_WithValidZoneId_ReturnsCorrectMap() {
        ZoneId zoneId = ZoneId.of("UTC");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, createConverter());

        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Map value should be the zone id string", "UTC", result.get("zone"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_WithNullFrom_ThrowsNullPointerException() {
        ZoneIdConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidType_ThrowsClassCastException() {
        ZoneIdConversions.toMap("not a ZoneId", createConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* toTimeZone tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToTimeZone_WithValidZoneId_ReturnsMatchingTimeZone() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, createConverter());

        assertNotNull("TimeZone should not be null", tz);
        // TimeZone#getID returns the same string as ZoneId#getId() for supported zones
        assertEquals("TimeZone ID should match the ZoneId ID", "America/New_York", tz.getID());
    }

    @Test
    public void testToTimeZone_WithFixedOffsetZone_ReturnsCorrectTimeZone() {
        ZoneId zoneId = ZoneId.of("GMT+02:00");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, createConverter());

        assertNotNull(tz);
        // For a fixed‑offset zone the ID is of the form "GMT+02:00"
        assertEquals("GMT+02:00", tz.getID());
        // The raw offset (milliseconds) should be 2 hours
        assertEquals(2 * 60 * 60 * 1000, tz.getRawOffset());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_WithNullFrom_ThrowsNullPointerException() {
        ZoneIdConversions.toTimeZone(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_WithInvalidType_ThrowsClassCastException() {
        ZoneIdConversions.toTimeZone(12345, createConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* toZoneOffset tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToZoneOffset_WithUtc_ReturnsZeroOffset() {
        ZoneId zoneId = ZoneId.of("UTC");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, createConverter());

        assertNotNull("Offset should not be null", offset);
        assertEquals("UTC should have zero offset", ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_WithFixedOffset_ReturnsExactOffset() {
        ZoneId zoneId = ZoneId.of("GMT+05:30");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, createConverter());

        assertNotNull(offset);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_WithNullFrom_ThrowsNullPointerException() {
        ZoneIdConversions.toZoneOffset(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_WithInvalidType_ThrowsClassCastException() {
        ZoneIdConversions.toZoneOffset(new Object(), createConverter());
    }
}
