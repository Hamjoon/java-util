package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link MapConversions#toZoneId(Object, Converter)}.
 */
public class MapConversions_toZoneId_36_SBTest {

    @Test
    public void testToZoneId() {
        // Mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // Prepare expected ZoneId instances
        ZoneId zoneFromZoneKey = ZoneId.of("America/New_York");
        ZoneId zoneFromIdKey   = ZoneId.of("Europe/Paris");
        ZoneId zoneFromFallback = ZoneId.of("UTC");

        // Define mock behaviour for the converter
        Mockito.when(converter.convert(eq("America/New_York"), eq(ZoneId.class))).thenReturn(zoneFromZoneKey);
        Mockito.when(converter.convert(eq("Europe/Paris"), eq(ZoneId.class))).thenReturn(zoneFromIdKey);
        // Fallback – any other value (including null) returns UTC
        Mockito.when(converter.convert(any(), eq(ZoneId.class))).thenReturn(zoneFromFallback);

        // 1. Map contains ZONE key – should use that value
        Map<String, Object> mapWithZone = new CompactLinkedMap<>();
        mapWithZone.put(MapConversions.ZONE, "America/New_York");
        ZoneId resultZone = MapConversions.toZoneId(mapWithZone, converter);
        assertEquals("Should convert using ZONE key", zoneFromZoneKey, resultZone);
        Mockito.verify(converter).convert(eq("America/New_York"), eq(ZoneId.class));

        // 2. Map contains ID key but no ZONE – should use ID value
        Map<String, Object> mapWithId = new CompactLinkedMap<>();
        mapWithId.put(MapConversions.ID, "Europe/Paris");
        ZoneId resultId = MapConversions.toZoneId(mapWithId, converter);
        assertEquals("Should convert using ID key", zoneFromIdKey, resultId);
        Mockito.verify(converter).convert(eq("Europe/Paris"), eq(ZoneId.class));

        // 3. Map contains neither ZONE nor ID – fallback path
        Map<String, Object> emptyMap = new CompactLinkedMap<>();
        ZoneId resultFallback = MapConversions.toZoneId(emptyMap, converter);
        // The fallback implementation ultimately calls the converter; we expect the generic stubbed value.
        assertEquals("Fallback should return the generic mocked ZoneId", zoneFromFallback, resultFallback);
        // Verify that the converter was invoked at least once for the fallback case (the exact argument is internal).
        Mockito.verify(converter, Mockito.atLeastOnce()).convert(any(), eq(ZoneId.class));
    }
}
