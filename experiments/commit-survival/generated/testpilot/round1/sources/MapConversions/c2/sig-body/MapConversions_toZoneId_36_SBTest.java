package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.ZoneId;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toZoneId_36_SBTest {

    @Test
    public void testToZoneId() {
        // ----- Scenario 1: map contains ZONE key (takes precedence) -----
        Converter converter1 = mock(Converter.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        when(converter1.convert("myZone", ZoneId.class)).thenReturn(expectedZone);

        CompactLinkedMap<String, Object> mapWithZone = new CompactLinkedMap<>();
        mapWithZone.put(MapConversions.ZONE, "myZone");
        mapWithZone.put(MapConversions.ID, "myId"); // also present, should be ignored

        ZoneId result1 = MapConversions.toZoneId(mapWithZone, converter1);
        assertEquals("Converter should return the ZoneId from ZONE entry", expectedZone, result1);
        verify(converter1, times(1)).convert("myZone", ZoneId.class);
        verify(converter1, never()).convert("myId", ZoneId.class);

        // ----- Scenario 2: map contains only ID key -----
        Converter converter2 = mock(Converter.class);
        ZoneId expectedIdZone = ZoneId.of("Europe/Paris");
        when(converter2.convert("myIdOnly", ZoneId.class)).thenReturn(expectedIdZone);

        CompactLinkedMap<String, Object> mapWithId = new CompactLinkedMap<>();
        mapWithId.put(MapConversions.ID, "myIdOnly");

        ZoneId result2 = MapConversions.toZoneId(mapWithId, converter2);
        assertEquals("Converter should return the ZoneId from ID entry", expectedIdZone, result2);
        verify(converter2, times(1)).convert("myIdOnly", ZoneId.class);
        verify(converter2, never()).convert(anyString(), eq(ZoneId.class));

        // ----- Scenario 3: map contains neither ZONE nor ID (fallback) -----
        // The fallback ultimately calls fromMap which also uses the converter.
        // We simulate this by providing a map with a key that fromMap knows how to handle,
        // e.g., the string representation of a ZoneId.
        Converter converter3 = mock(Converter.class);
        ZoneId expectedFallbackZone = ZoneId.of("UTC");
        when(converter3.convert("UTC", ZoneId.class)).thenReturn(expectedFallbackZone);

        CompactLinkedMap<String, Object> mapFallback = new CompactLinkedMap<>();
        // No ZONE or ID; we give a key that fromMap will try to convert.
        mapFallback.put("zoneString", "UTC");

        // The actual fallback logic inside MapConversions.fromMap will look for any
        // entry that can be converted to ZoneId. For the purpose of this test we
        // only need to ensure that the method returns the value supplied by the
        // mocked converter.
        ZoneId result3 = MapConversions.toZoneId(mapFallback, converter3);
        assertEquals("Fallback conversion should return the ZoneId supplied by the converter", expectedFallbackZone, result3);
        // Verify that the converter was asked to convert the fallback value.
        verify(converter3, atLeastOnce()).convert("UTC", ZoneId.class);
    }
}
