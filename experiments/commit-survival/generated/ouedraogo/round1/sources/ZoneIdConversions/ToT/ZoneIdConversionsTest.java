package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;

/**
 * Comprehensive JUnit‑4 test suite for {@link ZoneIdConversions}.
 *
 * The suite covers:
 * <ul>
 *   <li>Typical successful conversions for both {@code toMap} and {@code toTimeZone}.</li>
 *   <li>Edge‑case handling of {@code null} source objects.</li>
 *   <li>Incorrect source types that should trigger {@code ClassCastException}.</li>
 *   <li>Verification that the returned {@link Map} is an instance of {@link CompactLinkedMap} and contains
 *       exactly the expected entry.</li>
 *   <li>Verification that the {@link TimeZone} returned from {@code toTimeZone} matches the original {@link ZoneId}.</li>
 * </ul>
 *
 * The {@code Converter} argument is not used by the implementation; therefore {@code null}
 * is passed for simplicity.
 */
public class ZoneIdConversionsTest {

    // -------------------------------------------------------------------------
    // toMap() tests
    // -------------------------------------------------------------------------

    @Test
    public void testToMap_WithValidZoneId_ReturnsCorrectMap() {
        ZoneId zone = ZoneId.of("America/New_York");
        Map<String, Object> result = ZoneIdConversions.toMap(zone, null);

        // The result must be a CompactLinkedMap instance
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // It must contain exactly one entry with key "zone" and the string representation of the ZoneId
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Map value should match ZoneId's toString()", zone.toString(), result.get("zone"));
    }

    @Test
    public void testToMap_WithNullSource_ThrowsNullPointerException() {
        try {
            ZoneIdConversions.toMap(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testToMap_WithIncorrectSourceType_ThrowsClassCastException() {
        try {
            ZoneIdConversions.toMap("not a ZoneId", null);
            fail("Expected ClassCastException when source is not a ZoneId");
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    // -------------------------------------------------------------------------
    // toTimeZone() tests
    // -------------------------------------------------------------------------

    @Test
    public void testToTimeZone_WithValidZoneId_ReturnsMatchingTimeZone() {
        ZoneId zone = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, null);

        assertNotNull("Returned TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", zone.getId(), tz.getID());

        // Verify that the offset for UTC is zero
        assertEquals("UTC offset must be zero", 0, tz.getRawOffset());
    }

    @Test
    public void testToTimeZone_WithDifferentValidZoneId_ReturnsCorrectTimeZone() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, null);

        assertNotNull("Returned TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", zone.getId(), tz.getID());

        // The raw offset for Europe/Paris varies with DST; we only assert that the ID matches.
    }

    @Test
    public void testToTimeZone_WithNullSource_ThrowsNullPointerException() {
        try {
            ZoneIdConversions.toTimeZone(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testToTimeZone_WithIncorrectSourceType_ThrowsClassCastException() {
        try {
            ZoneIdConversions.toTimeZone(12345, null);
            fail("Expected ClassCastException when source is not a ZoneId");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
