package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public class ZoneIdConversionsTest {

    // Helper method to create a minimal Converter instance (the Converter is not used by the methods under test)
    private static Converter createDummyConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_WithUtcZone() {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createDummyConverter();

        Map<String, Object> result = ZoneIdConversions.toMap(zone, converter);

        // Verify the concrete map type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        // Verify map contents
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Value should be the zone ID string", "UTC", result.get("zone"));
    }

    @Test
    public void testToMap_WithNonUtcZone() {
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = createDummyConverter();

        Map<String, Object> result = ZoneIdConversions.toMap(zone, converter);

        assertEquals("America/New_York", result.get("zone"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullZoneThrowsNPE() {
        Converter converter = createDummyConverter();
        // The method casts the input to ZoneId and will throw NPE when calling a method on null
        ZoneIdConversions.toMap(null, converter);
    }

    @Test
    public void testToTimeZone_WithUtcZone() {
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = createDummyConverter();

        TimeZone tz = ZoneIdConversions.toTimeZone(zone, converter);

        assertNotNull("TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", zone.getId(), tz.getID());
    }

    @Test
    public void testToTimeZone_WithDifferentZone() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = createDummyConverter();

        TimeZone tz = ZoneIdConversions.toTimeZone(zone, converter);

        assertEquals("Europe/Paris", tz.getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZone_NullZoneThrowsNPE() {
        Converter converter = createDummyConverter();
        ZoneIdConversions.toTimeZone(null, converter);
    }

    @Test
    public void testConverterArgumentIsIgnored() {
        // Use a Converter that is deliberately mis‑configured (null options) to prove that the conversion methods do not depend on it.
        Converter weirdConverter = new Converter(null);

        ZoneId zone = ZoneId.of("Asia/Tokyo");

        // toMap should still succeed
        Map<String, Object> mapResult = ZoneIdConversions.toMap(zone, weirdConverter);
        assertEquals("Asia/Tokyo", mapResult.get("zone"));

        // toTimeZone should still succeed
        TimeZone tzResult = ZoneIdConversions.toTimeZone(zone, weirdConverter);
        assertEquals("Asia/Tokyo", tzResult.getID());
    }
}
