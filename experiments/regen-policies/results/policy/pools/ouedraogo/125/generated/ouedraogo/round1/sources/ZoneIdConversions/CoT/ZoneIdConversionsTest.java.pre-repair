package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneIdConversionsTest {

    // A mock Converter is sufficient because the conversion methods never invoke it.
    private static final Converter MOCK_CONVERTER = Mockito.mock(Converter.class);

    /**
     * List of public (package‑private static) methods in ZoneIdConversions:
     *
     * 1. static Map<String, Object> toMap(Object from, Converter converter)
     * 2. static TimeZone toTimeZone(Object from, Converter converter)
     * 3. static ZoneOffset toZoneOffset(Object from, Converter converter)
     */

    /* -------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------- */

    @Test
    public void testToMap_basic() {
        ZoneId zoneId = ZoneId.of("UTC");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, MOCK_CONVERTER);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key 'zone'", result.containsKey("zone"));
        assertEquals("Value must be the ZoneId string", zoneId.toString(), result.get("zone"));
    }

    @Test
    public void testToTimeZone_basic() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, MOCK_CONVERTER);

        assertNotNull("TimeZone must not be null", tz);
        assertEquals("TimeZone ID must match ZoneId ID", zoneId.getId(), tz.getID());
    }

    @Test
    public void testToZoneOffset_basic() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(zoneId, MOCK_CONVERTER);

        assertNotNull("ZoneOffset must not be null", offset);
        // Compute the expected offset using the same logic the method uses.
        ZoneOffset expected = zoneId.getRules().getOffset(Instant.now());
        assertEquals("Offset must match the current rules of the ZoneId", expected, offset);
    }

    /* -------------------------------------------------
     *  EDGE CASE / EXCEPTION TESTS
     * ------------------------------------------------- */

    // ----- toMap edge cases -----
    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput() {
        ZoneIdConversions.toMap(null, MOCK_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_wrongType() {
        ZoneIdConversions.toMap("I am not a ZoneId", MOCK_CONVERTER);
    }

    // ----- toTimeZone edge cases -----
    @Test(expected = NullPointerException.class)
    public void testToTimeZone_nullInput() {
        ZoneIdConversions.toTimeZone(null, MOCK_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZone_wrongType() {
        ZoneIdConversions.toTimeZone(12345, MOCK_CONVERTER);
    }

    // ----- toZoneOffset edge cases -----
    @Test(expected = NullPointerException.class)
    public void testToZoneOffset_nullInput() {
        ZoneIdConversions.toZoneOffset(null, MOCK_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneOffset_wrongType() {
        ZoneIdConversions.toZoneOffset(Boolean.TRUE, MOCK_CONVERTER);
    }

    // Additional edge case: a ZoneId with a fixed offset (e.g., UTC+02:00) to verify deterministic result.
    @Test
    public void testToZoneOffset_fixedOffset() {
        ZoneId fixed = ZoneId.of("UTC+02:00");
        ZoneOffset offset = ZoneIdConversions.toZoneOffset(fixed, MOCK_CONVERTER);
        assertEquals("Fixed offset ZoneId should always return +02:00", ZoneOffset.ofHours(2), offset);
    }

    // Verify that the map returned by toMap is a CompactMap (insertion‑order builder was used)
    @Test
    public void testToMap_returnsCompactMap() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        Map<String, Object> map = ZoneIdConversions.toMap(zoneId, MOCK_CONVERTER);
        assertTrue("Returned map should be an instance of CompactMap", map instanceof CompactMap);
    }
}
