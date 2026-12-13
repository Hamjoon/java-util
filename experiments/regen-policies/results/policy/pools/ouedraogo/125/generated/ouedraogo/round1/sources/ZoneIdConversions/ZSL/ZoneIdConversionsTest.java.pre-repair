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

    // A reusable Converter instance – the conversion methods do not actually use it,
    // but the API requires it.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    @Test
    public void testToMapProducesCompactMapWithZoneString() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, CONVERTER);

        // The result should be a CompactMap (builder creates that concrete type)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);

        // It must contain exactly one entry with key "zone"
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));

        // The stored value must be the zoneId's string representation
        assertEquals("Stored zone string must match ZoneId.toString()", zoneId.toString(),
                result.get("zone"));
    }

    @Test
    public void testToMapPreservesInsertionOrder() {
        // Insertion order matters only for iteration; we verify that the iterator
        // returns the key we inserted first.
        ZoneId zoneId = ZoneId.of("America/Los_Angeles");
        Map<String, Object> map = ZoneIdConversions.toMap(zoneId, CONVERTER);

        // The map has only one entry, so order is trivially correct, but we still
        // assert that the first key returned by the iterator is "zone".
        String firstKey = map.keySet().iterator().next();
        assertEquals("First (and only) key should be 'zone'", "zone", firstKey);
    }

    @Test
    public void testToMapWithNullThrowsNPE() {
        try {
            ZoneIdConversions.toMap(null, CONVERTER);
            fail("Expected NullPointerException when passing null to toMap");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToMapWithInvalidTypeThrowsClassCastException() {
        try {
            ZoneIdConversions.toMap("not-a-zone-id", CONVERTER);
            fail("Expected ClassCastException when passing non‑ZoneId to toMap");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToTimeZoneReturnsCorrectTimeZone() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, CONVERTER);

        assertNotNull("TimeZone should not be null", tz);
        assertEquals("TimeZone ID must match ZoneId ID", zoneId.getId(), tz.getID());
    }

    @Test
    public void testToTimeZoneWithNullThrowsNPE() {
        try {
            ZoneIdConversions.toTimeZone(null, CONVERTER);
            fail("Expected NullPointerException when passing null to toTimeZone");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToTimeZoneWithInvalidTypeThrowsClassCastException() {
        try {
            ZoneIdConversions.toTimeZone(12345, CONVERTER);
            fail("Expected ClassCastException when passing non‑ZoneId to toTimeZone");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToZoneOffsetMatchesZoneRulesNow() {
        ZoneId zoneId = ZoneId.of("Europe/London");
        ZoneOffset expected = zoneId.getRules().getOffset(Instant.now());

        ZoneOffset actual = ZoneIdConversions.toZoneOffset(zoneId, CONVERTER);
        assertNotNull("ZoneOffset should not be null", actual);
        assertEquals("ZoneOffset must match the current offset of the ZoneId", expected, actual);
    }

    @Test
    public void testToZoneOffsetWithNullThrowsNPE() {
        try {
            ZoneIdConversions.toZoneOffset(null, CONVERTER);
            fail("Expected NullPointerException when passing null to toZoneOffset");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToZoneOffsetWithInvalidTypeThrowsClassCastException() {
        try {
            ZoneIdConversions.toZoneOffset(Boolean.TRUE, CONVERTER);
            fail("Expected ClassCastException when passing non‑ZoneId to toZoneOffset");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
