package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    // Helper to create a dummy Converter – the methods under test ignore it
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapCreatesCorrectEntry() {
        ZoneId zone = ZoneId.of("UTC");
        Map<String, Object> map = ZoneIdConversions.toMap(zone, dummyConverter());

        assertNotNull("Resulting map must not be null", map);
        assertEquals("Map must contain exactly one entry", 1, map.size());
        assertTrue("Map must contain key \"zone\"", map.containsKey("zone"));
        assertEquals("Value must be the zone's string representation",
                zone.toString(), map.get("zone"));
    }

    @Test
    public void testToMapReturnsCompactMapInstance() {
        ZoneId zone = ZoneId.of("America/New_York");
        Map<String, Object> map = ZoneIdConversions.toMap(zone, dummyConverter());

        assertTrue("Returned map should be an instance of CompactMap",
                map instanceof CompactMap);
    }

    @Test
    public void testToMapWithVariousZoneIds() {
        ZoneId[] zones = new ZoneId[] {
                ZoneId.of("UTC"),
                ZoneId.of("Europe/Paris"),
                ZoneId.ofOffset("UTC", ZoneOffset.ofHours(5)),
                ZoneId.of("Asia/Kolkata")
        };

        for (ZoneId zone : zones) {
            Map<String, Object> map = ZoneIdConversions.toMap(zone, dummyConverter());
            assertEquals("Map should contain the correct string for zone " + zone,
                    zone.toString(), map.get("zone"));
        }
    }

    @Test
    public void testToMapNullInputThrowsNPE() {
        try {
            ZoneIdConversions.toMap(null, dummyConverter());
            fail("Expected NullPointerException when passing null to toMap");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToTimeZoneMatchesZoneId() {
        ZoneId zone = ZoneId.of("Europe/London");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, dummyConverter());

        assertNotNull("TimeZone must not be null", tz);
        assertEquals("TimeZone ID must match ZoneId ID",
                zone.getId(), tz.getID());
    }

    @Test
    public void testToTimeZoneWithFixedOffsetZone() {
        ZoneId zone = ZoneId.ofOffset("UTC", ZoneOffset.ofHours(-7));
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, dummyConverter());

        assertNotNull(tz);
        // TimeZone represents offsets as "GMT-07:00"
        assertEquals("GMT-07:00", tz.getID());
    }

    @Test
    public void testToTimeZoneNullInputThrowsNPE() {
        try {
            ZoneIdConversions.toTimeZone(null, dummyConverter());
            fail("Expected NullPointerException when passing null to toTimeZone");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToZoneOffsetMatchesRules() {
        ZoneId zone = ZoneId.of("America/New_York");
        ZoneOffset offsetFromMethod = ZoneIdConversions.toZoneOffset(zone, dummyConverter());
        ZoneOffset expected = zone.getRules().getOffset(Instant.now());

        assertEquals("Offset returned by toZoneOffset must match the zone's rules",
                expected, offsetFromMethod);
    }

    @Test
    public void testToZoneOffsetWithFixedOffset() {
        ZoneOffset fixed = ZoneOffset.ofHours(3);
        ZoneId zone = ZoneId.ofOffset("UTC", fixed);
        ZoneOffset result = ZoneIdConversions.toZoneOffset(zone, dummyConverter());

        assertEquals("Fixed offset zone must return its exact offset",
                fixed, result);
    }

    @Test
    public void testToZoneOffsetNullInputThrowsNPE() {
        try {
            ZoneIdConversions.toZoneOffset(null, dummyConverter());
            fail("Expected NullPointerException when passing null to toZoneOffset");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
