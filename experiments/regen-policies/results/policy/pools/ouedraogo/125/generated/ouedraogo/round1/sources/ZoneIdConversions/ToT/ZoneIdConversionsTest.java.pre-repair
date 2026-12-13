package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    /* -------------------------------------------------
     *  Tests for ZoneIdConversions.toMap(...)
     * ------------------------------------------------- */

    @Test
    public void testToMapTypicalZoneId() {
        ZoneId zone = ZoneId.of("America/New_York");
        Map<String, Object> result = ZoneIdConversions.toMap(zone, null);

        // Verify map type and content
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Value should be the zone's string representation", zone.toString(), result.get("zone"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullArgument() {
        // Passing null should trigger a NullPointerException when the method attempts to cast
        ZoneIdConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWrongTypeArgument() {
        // Provide an object that is not a ZoneId – the cast inside the method will fail
        ZoneIdConversions.toMap("not a zone", null);
    }

    /* -------------------------------------------------
     *  Tests for ZoneIdConversions.toTimeZone(...)
     * ------------------------------------------------- */

    @Test
    public void testToTimeZoneTypicalZoneId() {
        ZoneId zone = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, null);

        assertNotNull("TimeZone must not be null", tz);
        assertEquals("TimeZone ID should match the ZoneId string", zone.toString(), tz.getID());
    }

    @Test
    public void testToTimeZoneOffsetBasedZoneId() {
        // ZoneId created from a fixed offset, e.g., UTC+02:00
        ZoneId offsetZone = ZoneId.ofOffset("UTC", ZoneOffset.ofHours(2));
        TimeZone tz = ZoneIdConversions.toTimeZone(offsetZone, null);

        assertNotNull(tz);
        // TimeZone.getTimeZone for an offset returns "GMT+02:00"
        assertEquals("GMT+02:00", tz.getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZoneNullArgument() {
        ZoneIdConversions.toTimeZone(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZoneWrongTypeArgument() {
        ZoneIdConversions.toTimeZone(12345, null);
    }

    /* -------------------------------------------------
     *  Tests for ZoneIdConversions.toZoneOffset(...)
     * ------------------------------------------------- */

    @Test
    public void testToZoneOffsetTypicalZoneId() {
        ZoneId zone = ZoneId.of("UTC");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zone, null);

        assertNotNull(offset);
        // For UTC the offset should always be zero
        assertEquals(ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffsetMatchesDirectRuleLookup() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZoneOffset fromMethod = ZoneIdConversions.toZoneOffset(zone, null);
        ZoneOffset fromRule = zone.getRules().getOffset(Instant.now());

        assertNotNull(fromMethod);
        assertEquals("Method should return the same offset as a direct rule lookup", fromRule, fromMethod);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffsetNullArgument() {
        ZoneIdConversions.toZoneOffset(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffsetWrongTypeArgument() {
        ZoneIdConversions.toZoneOffset(new Object(), null);
    }
}
