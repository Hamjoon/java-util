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
    public void testToZoneIdFromMap() {
        // A mock Converter is supplied – MapConversions may call it for nested conversions,
        // but for the simple cases exercised here it is not required to do anything.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is a Map containing a zone key (one of the keys in ZONE_KEYS).
        // The exact key name used by MapConversions is not public, but "zone" is a common
        // entry and is included in the ZONE_KEYS set in the source. This test verifies that
        // the map lookup works as expected.
        Map<String, Object> map = new HashMap<>();
        map.put("zone", "Europe/Paris");
        ZoneId fromMap = MapConversions.toZoneId(map, converter);
        assertEquals("Map with key 'zone' should be converted to the corresponding ZoneId",
                ZoneId.of("Europe/Paris"), fromMap);

        // 2. Input is a Map containing a string representation of a UTC zone.
        Map<String, Object> utcMap = new HashMap<>();
        utcMap.put("zone", "UTC");
        ZoneId fromUtcMap = MapConversions.toZoneId(utcMap, converter);
        assertEquals("Map with key 'zone' and value 'UTC' should be converted to ZoneId.of(\"UTC\")",
                ZoneId.of("UTC"), fromUtcMap);
    }
}
