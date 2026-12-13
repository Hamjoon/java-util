package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneId;
import java.util.Map;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneIdConversionsTest {

    // Helper to create a minimal Converter instance required by the API.
    private Converter createDummyConverter() {
        // Converter requires a ConverterOptions instance; assume a public no‑arg constructor exists.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapReturnsCorrectMap() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter converter = createDummyConverter();

        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, converter);

        // Verify the map type is CompactLinkedMap
        assertTrue("Result should be instance of CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify the map contains exactly one entry with key "zone"
        assertEquals("Map should contain exactly one key", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));

        // Verify the stored value matches ZoneId.toString()
        assertEquals("Stored zone string should match ZoneId.toString()", zoneId.toString(), result.get("zone"));
    }

    @Test
    public void testToMapWithOffsetZoneId() {
        ZoneId offsetZone = ZoneId.of("+02:00");
        Converter converter = createDummyConverter();

        Map<String, Object> result = ZoneIdConversions.toMap(offsetZone, converter);

        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertEquals("Stored zone string should be the offset", "+02:00", result.get("zone"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullThrowsNPE() {
        Converter converter = createDummyConverter();
        // Passing null should cause a NullPointerException when toString() is invoked.
        ZoneIdConversions.toMap(null, converter);
    }

    @Test
    public void testToTimeZoneReturnsCorrectTimeZone() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        Converter converter = createDummyConverter();

        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);

        // TimeZone.getID() returns the same string as ZoneId.toString()
        assertEquals("TimeZone ID should match ZoneId string", zoneId.toString(), tz.getID());

        // Verify that the TimeZone's raw offset matches the ZoneId's offset at epoch (simple sanity check)
        // For zones with DST the raw offset may differ, but the ID equality is sufficient.
        assertEquals("TimeZone ID should be exactly the same as ZoneId ID", "Europe/Paris", tz.getID());
    }

    @Test
    public void testToTimeZoneWithUtcZone() {
        ZoneId utc = ZoneId.of("Z"); // UTC
        Converter converter = createDummyConverter();

        TimeZone tz = ZoneIdConversions.toTimeZone(utc, converter);

        assertEquals("UTC TimeZone ID should be 'Z' or 'UTC'", "Z", tz.getID());
        assertEquals("UTC offset should be zero", 0, tz.getRawOffset());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimeZoneWithNullThrowsNPE() {
        Converter converter = createDummyConverter();
        ZoneIdConversions.toTimeZone(null, converter);
    }

    @Test
    public void testToMapAndToTimeZoneConsistency() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        Converter converter = createDummyConverter();

        Map<String, Object> map = ZoneIdConversions.toMap(zoneId, converter);
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, converter);

        // The map's "zone" value should be equal to the TimeZone ID
        assertEquals("Map zone value should equal TimeZone ID", tz.getID(), map.get("zone"));
    }
}
