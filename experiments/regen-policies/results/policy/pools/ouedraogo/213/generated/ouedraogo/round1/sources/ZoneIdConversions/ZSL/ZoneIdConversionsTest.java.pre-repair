package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Map;
import java.util.TimeZone;

/**
 * Unit tests for {@link ZoneIdConversions}.
 *
 * These tests exercise the three static conversion methods:
 * <ul>
 *   <li>{@code toMap}</li>
 *   <li>{@code toTimeZone}</li>
 *   <li>{@code toZoneOffset}</li>
 * </ul>
 *
 * The {@code Converter} argument is not used by the implementation, but a real instance
 * is supplied to satisfy the method signature.
 */
public class ZoneIdConversionsTest {

    /** Helper to create a minimal {@link Converter} instance. */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     *  Tests for toMap
     * -------------------------------------------------------------- */

    @Test
    public void testToMap_WithValidZoneId_ReturnsCorrectMap() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Converter converter = createConverter();

        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, converter);

        // The map must contain exactly one entry with key "zone"
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Map value should be the zone ID string",
                zoneId.toString(),
                result.get("zone"));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidObject_ThrowsClassCastException() {
        // Passing a non‑ZoneId object forces the cast inside toMap to fail.
        String notAZoneId = "not-a-zone-id";
        Converter converter = createConverter();

        ZoneIdConversions.toMap(notAZoneId, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_WithNull_ThrowsNullPointerException() {
        Converter converter = createConverter();
        ZoneIdConversions.toMap(null, converter);
    }

    /* --------------------------------------------------------------
     *  Tests for toTimeZone
     * -------------------------------------------------------------- */

    @Test
    public void testToTimeZone_WithValidZoneId_ReturnsMatchingTimeZone() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter converter = createConverter();

        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);

        // TimeZone.getID() should be identical to the ZoneId string representation.
        assertEquals("TimeZone ID must match ZoneId string", zoneId.toString(), tz.getID());

        // Verify that the raw offset corresponds to the current offset for the zone.
        // Because daylight‑saving rules can change during the test run, we compare
        // against the offset computed by the same ZoneId at the moment of the assertion.
        ZoneOffset expectedOffset = zoneId.getRules().getOffset(Instant.now());
        int expectedMillis = expectedOffset.getTotalSeconds() * 1000;
        assertEquals("Raw offset should match the zone's current offset",
                expectedMillis,
                tz.getRawOffset());
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_WithInvalidObject_ThrowsClassCastException() {
        Integer notAZoneId = 42;
        Converter converter = createConverter();

        ZoneIdConversions.toTimeZone(notAZoneId, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_WithNull_ThrowsNullPointerException() {
        Converter converter = createConverter();
        ZoneIdConversions.toTimeZone(null, converter);
    }

    /* --------------------------------------------------------------
     *  Tests for toZoneOffset
     * -------------------------------------------------------------- */

    @Test
    public void testToZoneOffset_WithUtcZone_ReturnsUtcOffset() {
        ZoneId utc = ZoneId.of("UTC");
        Converter converter = createConverter();

        ZoneOffset offset = ZoneIdConversions.toZoneOffset(utc, converter);

        assertNotNull("Offset should not be null", offset);
        assertEquals("UTC zone must return ZoneOffset.UTC", ZoneOffset.UTC, offset);
    }

    @Test
    public void testToZoneOffset_WithNonUtcZone_ReturnsCurrentOffset() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo"); // UTC+09:00 (no DST)
        Converter converter = createConverter();

        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, converter);

        assertNotNull("Offset should not be null", offset);
        // Compute the expected offset using the same Instant.now() call for consistency.
        ZoneOffset expected = zoneId.getRules().getOffset(Instant.now());
        assertEquals("Offset should match the zone's current offset", expected, offset);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_WithInvalidObject_ThrowsClassCastException() {
        Double notAZoneId = 3.14;
        Converter converter = createConverter();

        ZoneIdConversions.toZoneOffset(notAZoneId, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_WithNull_ThrowsNullPointerException() {
        Converter converter = createConverter();
        ZoneIdConversions.toZoneOffset(null, converter);
    }
}
