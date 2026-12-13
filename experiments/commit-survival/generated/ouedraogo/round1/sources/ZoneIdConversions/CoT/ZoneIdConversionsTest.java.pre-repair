package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    // Helper to obtain a dummy Converter instance (the methods under test do not use it)
    private Converter dummyConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------
    // Tests for toMap(Object, Converter)
    // -----------------------------------------------------------------

    @Test
    public void testToMapBasic() {
        ZoneId zone = ZoneId.of("UTC");
        Map<String, Object> result = ZoneIdConversions.toMap(zone, dummyConverter());

        // Verify the map type is a CompactLinkedMap (or at least implements Map)
        assertTrue("Result should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify expected content
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key \"zone\"", result.containsKey("zone"));
        assertEquals("Value should be the ZoneId string representation",
                "UTC", result.get("zone"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        // Passing null should cause a NullPointerException when casting to ZoneId
        ZoneIdConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidFrom() {
        // Passing an object that is not a ZoneId should cause a ClassCastException
        ZoneIdConversions.toMap("not-a-zone-id", dummyConverter());
    }

    // -----------------------------------------------------------------
    // Tests for toTimeZone(Object, Converter)
    // -----------------------------------------------------------------

    @Test
    public void testToTimeZoneBasic() {
        ZoneId zone = ZoneId.of("America/New_York");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, dummyConverter());

        assertNotNull("Resulting TimeZone must not be null", tz);
        // TimeZone.getTimeZone returns a TimeZone whose ID matches the ZoneId ID
        assertEquals("TimeZone ID should match the ZoneId ID",
                "America/New_York", tz.getID());
    }

    @Test
    public void testToTimeZoneUtc() {
        ZoneId zone = ZoneId.of("UTC");
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, dummyConverter());

        assertNotNull(tz);
        assertEquals("UTC", tz.getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZoneNullFrom() {
        // Null should trigger NPE when casting to ZoneId
        ZoneIdConversions.toTimeZone(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToTimeZoneInvalidFrom() {
        // Non‑ZoneId argument should cause a ClassCastException
        ZoneIdConversions.toTimeZone(12345, dummyConverter());
    }

    // -----------------------------------------------------------------
    // Additional edge‑case: verify that the converter argument is truly ignored
    // -----------------------------------------------------------------

    @Test
    public void testToMapIgnoresConverter() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        // Pass a null converter – method should still work
        Map<String, Object> result = ZoneIdConversions.toMap(zone, null);
        assertEquals("Paris", result.get("zone"));
    }

    @Test
    public void testToTimeZoneIgnoresConverter() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        // Pass a null converter – method should still work
        TimeZone tz = ZoneIdConversions.toTimeZone(zone, null);
        assertEquals("Europe/Paris", tz.getID());
    }
}
