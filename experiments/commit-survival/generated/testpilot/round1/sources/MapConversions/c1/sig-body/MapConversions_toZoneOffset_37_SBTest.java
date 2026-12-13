package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toZoneOffset_37_SBTest {

    @Test
    public void testToZoneOffset() {
        // ----- scenario 1: map contains HOURS, MINUTES and SECONDS -----
        Map<String, Object> mapFull = new CompactLinkedMap<>();
        mapFull.put(MapConversions.HOURS, 5);
        mapFull.put(MapConversions.MINUTES, 30);
        mapFull.put(MapConversions.SECONDS, 15);

        // mock a Converter that simply returns the supplied Integer as int
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(5, int.class)).thenReturn(5);
        Mockito.when(converter.convert(30, int.class)).thenReturn(30);
        Mockito.when(converter.convert(15, int.class)).thenReturn(15);

        ZoneOffset resultFull = MapConversions.toZoneOffset(mapFull, converter);
        ZoneOffset expectedFull = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
        assertEquals("Full map should produce correct ZoneOffset", expectedFull, resultFull);

        // ----- scenario 2: map contains only HOURS (minutes/seconds default) -----
        Map<String, Object> mapHoursOnly = new CompactLinkedMap<>();
        mapHoursOnly.put(MapConversions.HOURS, -3);

        // configure mock for the new value
        Mockito.when(converter.convert(-3, int.class)).thenReturn(-3);
        // minutes and seconds are fetched via getOrDefault(…,0) – the mock will be asked to convert 0
        Mockito.when(converter.convert(0, int.class)).thenReturn(0);

        ZoneOffset resultHoursOnly = MapConversions.toZoneOffset(mapHoursOnly, converter);
        ZoneOffset expectedHoursOnly = ZoneOffset.ofHours(-3); // equivalent to ofHoursMinutesSeconds(-3,0,0)
        assertEquals("Map with only HOURS should default minutes/seconds to zero", expectedHoursOnly, resultHoursOnly);
    }
}
