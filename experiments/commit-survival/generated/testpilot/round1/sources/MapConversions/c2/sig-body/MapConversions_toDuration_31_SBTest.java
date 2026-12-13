package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toDuration_31_SBTest {

    @Test
    public void testToDuration() {
        // ---------- scenario 1: both SECONDS and NANOS present ----------
        Map<String, Object> mapWithBoth = new CompactLinkedMap<>();
        mapWithBoth.put(MapConversions.SECONDS, 10L);
        mapWithBoth.put(MapConversions.NANOS, 500);

        Converter converter = Mockito.mock(Converter.class);
        // mock conversion of seconds to long
        Mockito.when(converter.convert(10L, long.class)).thenReturn(10L);
        // mock conversion of nanos to int
        Mockito.when(converter.convert(500, int.class)).thenReturn(500);

        Duration resultBoth = MapConversions.toDuration(mapWithBoth, converter);
        assertEquals(Duration.ofSeconds(10, 500), resultBoth);

        // ---------- scenario 2: SECONDS present, NANOS missing ----------
        Map<String, Object> mapWithoutNanos = new CompactLinkedMap<>();
        mapWithoutNanos.put(MapConversions.SECONDS, 7L);
        // NANOS key is absent → map.get(NANOS) returns null

        // mock conversion of seconds to long
        Mockito.when(converter.convert(7L, long.class)).thenReturn(7L);
        // mock conversion of null to int (should be treated as 0 by the implementation)
        Mockito.when(converter.convert(null, int.class)).thenReturn(0);

        Duration resultNoNanos = MapConversions.toDuration(mapWithoutNanos, converter);
        assertEquals(Duration.ofSeconds(7, 0), resultNoNanos);
    }
}
