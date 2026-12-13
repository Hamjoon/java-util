package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toZoneId_38_SBTest {

    @Test
    public void testToZoneId() {
        // A mock Converter is supplied – MapConversions may call it for nested conversions,
        // but for the simple cases exercised here it is not required to do anything.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is already a ZoneId – the same instance should be returned.
        ZoneId original = ZoneId.of("America/New_York");
        ZoneId fromZoneId = MapConversions.toZoneId(original, converter);
        assertSame("When the source object is a ZoneId, the same instance should be returned", original, fromZoneId);

        // 2. Input is a String that represents a valid zone ID.
        ZoneId fromString = MapConversions.toZoneId("UTC", converter);
        assertEquals("String 'UTC' should be converted to ZoneId.of(\"UTC\")", ZoneId.of("UTC"), fromString);

        // 3. Input is a Map containing a zone key (one of the keys in ZONE_KEYS).
        // The exact key name used by MapConversions is not public, but "zone" is a common
        // entry and is included in the ZONE_KEYS set in the source. This test verifies that
        // the map lookup works as expected.
        Map<String, Object> map = new HashMap<>();
        map.put("zone", "Europe/Paris");
        ZoneId fromMap = MapConversions.toZoneId(map, converter);
        assertEquals("Map with key 'zone' should be converted to the corresponding ZoneId",
                ZoneId.of("Europe/Paris"), fromMap);
    }
}
