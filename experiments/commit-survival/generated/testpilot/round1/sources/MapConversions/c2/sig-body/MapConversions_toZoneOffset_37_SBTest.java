package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 */
public class MapConversions_toZoneOffset_37_SBTest {

    @Test
    public void testToZoneOffset() {
        // -------------------------------------------------
        // Arrange – a mock Converter that simply returns the int value of the supplied argument
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), eq(int.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   // The method may receive Integer, Long, etc.; we coerce to int
                   return ((Number) arg).intValue();
               });

        // -------------------------------------------------
        // Scenario 1 – full map with hours, minutes and seconds
        // -------------------------------------------------
        Map<String, Object> fullMap = new CompactLinkedMap<>();
        fullMap.put("hours",   2);
        fullMap.put("minutes", 30);
        fullMap.put("seconds", 15);

        ZoneOffset resultFull = MapConversions.toZoneOffset(fullMap, converter);
        ZoneOffset expectedFull = ZoneOffset.ofHoursMinutesSeconds(2, 30, 15);
        assertEquals("ZoneOffset should reflect hours, minutes and seconds from the map", expectedFull, resultFull);

        // -------------------------------------------------
        // Scenario 2 – map with only hours (minutes & seconds default to 0)
        // -------------------------------------------------
        Map<String, Object> hourOnlyMap = new CompactLinkedMap<>();
        hourOnlyMap.put("hours", -5);   // negative offset is allowed

        ZoneOffset resultHourOnly = MapConversions.toZoneOffset(hourOnlyMap, converter);
        ZoneOffset expectedHourOnly = ZoneOffset.ofHours(-5);
        assertEquals("ZoneOffset should default missing minutes/seconds to zero", expectedHourOnly, resultHourOnly);
    }
}
