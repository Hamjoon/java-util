package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ZoneIdConversions}.
 *
 * The tests are written in the same package so that the package‑private static
 * methods of {@code ZoneIdConversions} are accessible.
 */
public class ZoneIdConversionsTest {

    // ------------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // ------------------------------------------------------------------------
    // 1. toMap(Object, Converter)
    // ------------------------------------------------------------------------

    /**
     * Verify that a valid {@link ZoneId} is converted to a map containing the
     * correct string representation under the key {@code "zone"}.
     */
    @Test
    public void testToMap_WithValidZoneId() {
        ZoneId zone = ZoneId.of("UTC");
        Map<String, Object> result = ZoneIdConversions.toMap(zone, DUMMY_CONVERTER);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key \"zone\"", result.containsKey("zone"));
        assertEquals("Map value must be the zone's string representation",
                "UTC", result.get("zone"));
    }

    /**
     * Passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the method casts the argument to
     * {@code ZoneId} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMap_WithNullSource() {
        ZoneIdConversions.toMap(null, DUMMY_CONVERTER);
    }

    /**
     * Passing an object of the wrong type (e.g., a {@link String}) should cause
     * a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidType() {
        ZoneIdConversions.toMap("not-a-zone-id", DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 2. toTimeZone(Object, Converter)
    // ------------------------------------------------------------------------

    /**
     * Verify that a {@link ZoneId} is correctly transformed into a {@link TimeZone}
     * with the same ID.
     */
    @Test
    public void testToTimeZone_WithValidZoneId() {
        ZoneId zone = ZoneId.of("America/New_York");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, DUMMY_CONVERTER);

        assertNotNull("TimeZone must not be null", tz);
        assertEquals("TimeZone ID must match the ZoneId ID",
                "America/New_York", tz.getID());
    }

    /**
     * A {@link ZoneId} that represents a fixed offset (e.g., +02:00) should be
     * converted to a {@link TimeZone} whose ID is the same offset string.
     */
    @Test
    public void testToTimeZone_WithFixedOffsetZoneId() {
        ZoneId fixed = ZoneOffset.ofHours(2); // "+02:00"
        TimeZone tz = ZoneIdConversions.toTimeZone(fixed, DUMMY_CONVERTER);

        assertNotNull(tz);
        // TimeZone uses the format "GMT+02:00"
        assertEquals("GMT+02:00", tz.getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_WithNullSource() {
        ZoneIdConversions.toTimeZone(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_WithInvalidType() {
        ZoneIdConversions.toTimeZone(12345, DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 3. toZoneOffset(Object, Converter)
    // ------------------------------------------------------------------------

    /**
     * For a fixed‑offset {@link ZoneId} the returned {@link ZoneOffset}
     * must be equal to that offset.
     */
    @Test
    public void testToZoneOffset_WithFixedOffsetZoneId() {
        ZoneId fixed = ZoneOffset.ofHoursMinutesSeconds(-5, 30, 0); // "-05:30"
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(fixed, DUMMY_CONVERTER);

        assertNotNull(offset);
        assertEquals(ZoneOffset.ofHoursMinutes(-5, -30), offset);
    }

    /**
     * For a region‑based zone (e.g., "Europe/Paris") the method should
     * return a non‑null {@link ZoneOffset}. The exact value depends on the
     * current instant (DST), therefore we only assert non‑null.
     */
    @Test
    public void testToZoneOffset_WithRegionBasedZoneId() {
        ZoneId paris = ZoneId.of("Europe/Paris");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(paris, DUMMY_CONVERTER);

        assertNotNull("Offset must not be null for a valid ZoneId", offset);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_WithNullSource() {
        ZoneIdConversions.toZoneOffset(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_WithInvalidType() {
        ZoneIdConversions.toZoneOffset(new Object(), DUMMY_CONVERTER);
    }

    // ------------------------------------------------------------------------
    //  Summary of public (package‑private static) methods extracted from ZoneIdConversions
    // ------------------------------------------------------------------------
    // static Map<String, Object> toMap(Object from, Converter converter)
    // static TimeZone toTimeZone(Object from, Converter converter)
    // static ZoneOffset toZoneOffset(Object from, Converter converter)
}
