package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeZoneConversionsTest {

    // ------------------------------------------------------------------------
    // Helper to create a minimal Converter instance (the methods under test do not use it)
    // ------------------------------------------------------------------------
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    // 1. Basic tests for toString(Object, Converter)
    // ------------------------------------------------------------------------
    @Test
    public void testToStringReturnsTimeZoneId() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        String result = TimeZoneConversions.toString(tz, createConverter());
        assertEquals("America/New_York", result);
    }

    @Test
    public void testToStringWithDefaultTimeZone() {
        TimeZone tz = TimeZone.getDefault();
        String result = TimeZoneConversions.toString(tz, createConverter());
        assertEquals(tz.getID(), result);
    }

    @Test
    public void testToStringWithNullConverter() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // The converter argument is not used; passing null should not affect the outcome
        String result = TimeZoneConversions.toString(tz, null);
        assertEquals("UTC", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullTimeZoneThrowsNPE() {
        // Cast null to Object; the method will attempt tz.getID() -> NPE
        TimeZoneConversions.toString(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithInvalidObjectThrowsClassCastException() {
        // Pass an object that is not a TimeZone; cast will fail
        TimeZoneConversions.toString("not-a-timezone", createConverter());
    }

    // ------------------------------------------------------------------------
    // 2. Basic tests for toZoneId(Object, Converter)
    // ------------------------------------------------------------------------
    @Test
    public void testToZoneIdReturnsCorrespondingZoneId() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, createConverter());
        assertEquals(ZoneId.of("Europe/Paris"), zoneId);
    }

    @Test
    public void testToZoneIdWithUTC() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, createConverter());
        assertEquals(ZoneId.of("UTC"), zoneId);
    }

    @Test
    public void testToZoneIdWithNullConverter() {
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId zoneId = TimeZoneConversions.toZoneId(tz, null);
        assertEquals(ZoneId.of("GMT+02:00"), zoneId);
    }

    @Test(expected = NullPointerException.class)
    public void testToZoneIdWithNullTimeZoneThrowsNPE() {
        TimeZoneConversions.toZoneId(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToZoneIdWithInvalidObjectThrowsClassCastException() {
        TimeZoneConversions.toZoneId(12345, createConverter());
    }

    // ------------------------------------------------------------------------
    // 3. Basic tests for toMap(Object, Converter)
    // ------------------------------------------------------------------------
    @Test
    public void testToMapContainsZoneKeyWithCorrectId() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, createConverter());

        assertNotNull(map);
        assertThat(map, hasKey(MapConversions.ZONE));
        assertEquals(tz.getID(), map.get(MapConversions.ZONE));
        // Ensure map implementation is CompactLinkedMap (optional, but we can check class)
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void testToMapWithNullConverter() {
        TimeZone tz = TimeZone.getTimeZone("GMT");
        Map<String, Object> map = TimeZoneConversions.toMap(tz, null);
        assertEquals("GMT", map.get(MapConversions.ZONE));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullTimeZoneThrowsNPE() {
        TimeZoneConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidObjectThrowsClassCastException() {
        TimeZoneConversions.toMap(new Object(), createConverter());
    }

    // ------------------------------------------------------------------------
    // 4. Edge‑case: TimeZone with empty ID (rare, but possible via custom subclass)
    // ------------------------------------------------------------------------
    @Test
    public void testToStringWithEmptyIdTimeZone() {
        // Create a TimeZone using the constructor that accepts an ID; empty string is allowed.
        TimeZone emptyIdTz = TimeZone.getTimeZone("");
        String result = TimeZoneConversions.toString(emptyIdTz, createConverter());
        // TimeZone.getTimeZone("") returns "GMT"
        assertEquals("GMT", result);
    }

    @Test
    public void testToMapWithEmptyIdTimeZone() {
        TimeZone emptyIdTz = TimeZone.getTimeZone("");
        Map<String, Object> map = TimeZoneConversions.toMap(emptyIdTz, createConverter());
        assertEquals("GMT", map.get(MapConversions.ZONE));
    }

    // ------------------------------------------------------------------------
    // 5. Verify that the converter argument is truly ignored (no side effects)
    // ------------------------------------------------------------------------
    @Test
    public void testConverterArgumentIsIgnoredInAllMethods() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
        Converter dummy = new Converter(null) {
            @Override
            public <T> T convert(Object from, Class<T> toType) {
                fail("Converter.convert should not be called by TimeZoneConversions");
                return null;
            }
        };

        // toString
        assertEquals("America/Los_Angeles", TimeZoneConversions.toString(tz, dummy));

        // toZoneId
        assertEquals(ZoneId.of("America/Los_Angeles"), TimeZoneConversions.toZoneId(tz, dummy));

        // toMap
        Map<String, Object> map = TimeZoneConversions.toMap(tz, dummy);
        assertEquals("America/Los_Angeles", map.get(MapConversions.ZONE));
    }
}
