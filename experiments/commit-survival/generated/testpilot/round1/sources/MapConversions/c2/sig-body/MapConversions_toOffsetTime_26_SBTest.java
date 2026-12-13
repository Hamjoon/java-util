package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class MapConversions_toOffsetTime_26_SBTest {

    @Test
    public void testToOffsetTime() {
        // ----- Scenario 1: full map with hour/minute/second/nano and offset hour/minute -----
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> map1 = new CompactLinkedMap();
        map1.put(MapConversions.HOUR, "10");
        map1.put(MapConversions.MINUTE, "20");
        map1.put(MapConversions.SECOND, "30");
        map1.put(MapConversions.NANOS, "400");
        map1.put(MapConversions.OFFSET_HOUR, "5");
        map1.put(MapConversions.OFFSET_MINUTE, "15");

        // mock conversions from String to int
        when(converter.convert(eq("10"), eq(int.class))).thenReturn(10);
        when(converter.convert(eq("20"), eq(int.class))).thenReturn(20);
        when(converter.convert(eq("30"), eq(int.class))).thenReturn(30);
        when(converter.convert(eq("400"), eq(int.class))).thenReturn(400);
        when(converter.convert(eq("5"), eq(int.class))).thenReturn(5);
        when(converter.convert(eq("15"), eq(int.class))).thenReturn(15);

        OffsetTime expected1 = OffsetTime.of(10, 20, 30, 400, ZoneOffset.ofHoursMinutes(5, 15));
        OffsetTime actual1 = MapConversions.toOffsetTime(map1, converter);
        assertEquals("OffsetTime created from full map does not match expected value", expected1, actual1);

        // ----- Scenario 2: map contains only a TIME entry, conversion delegated to Converter -----
        Converter converter2 = Mockito.mock(Converter.class);
        Map<String, Object> map2 = new CompactLinkedMap();
        String timeString = "12:34+02:00";
        map2.put(MapConversions.TIME, timeString);

        OffsetTime expected2 = OffsetTime.parse(timeString);
        when(converter2.convert(eq(timeString), eq(OffsetTime.class))).thenReturn(expected2);

        OffsetTime actual2 = MapConversions.toOffsetTime(map2, converter2);
        assertEquals("OffsetTime created from TIME entry does not match expected value", expected2, actual2);
    }
}
