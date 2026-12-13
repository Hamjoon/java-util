package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.stubbing.Answer;

public class MapConversions_toOffsetTime_26_SBTest {

    @Test
    public void testToOffsetTime() throws Exception {
        // -----------------------------------------------------------------
        // 1. Test the branch that builds an OffsetTime from individual fields
        // -----------------------------------------------------------------
        // Retrieve the constant field names from MapConversions via reflection
        String HOUR = (String) MapConversions.class.getDeclaredField("HOUR").get(null);
        String MINUTE = (String) MapConversions.class.getDeclaredField("MINUTE").get(null);
        String SECOND = (String) MapConversions.class.getDeclaredField("SECOND").get(null);
        String NANOS = (String) MapConversions.class.getDeclaredField("NANOS").get(null);
        String OFFSET_HOUR = (String) MapConversions.class.getDeclaredField("OFFSET_HOUR").get(null);
        String OFFSET_MINUTE = (String) MapConversions.class.getDeclaredField("OFFSET_MINUTE").get(null);
        String TIME = (String) MapConversions.class.getDeclaredField("TIME").get(null);

        Map<String, Object> map = new HashMap<>();
        map.put(HOUR, 10);
        map.put(MINUTE, 30);
        map.put(SECOND, 15);
        map.put(NANOS, 123_456_789);
        map.put(OFFSET_HOUR, 2);
        map.put(OFFSET_MINUTE, 0);

        // Mock a Converter that simply returns the integer value for int.class conversions
        Converter converter = mock(Converter.class);
        when(converter.convert(any(), eq(int.class))).thenAnswer((Answer<Integer>) inv -> {
            Object arg = inv.getArgument(0);
            return ((Number) arg).intValue();
        });

        // Call the method under test
        OffsetTime result = MapConversions.toOffsetTime(map, converter);

        // Expected OffsetTime
        OffsetTime expected = OffsetTime.of(10, 30, 15, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 0));

        assertEquals("OffsetTime built from map fields should match expected value", expected, result);

        // -----------------------------------------------------------------
        // 2. Test the fallback branch that uses the TIME key and delegates to Converter
        // -----------------------------------------------------------------
        Map<String, Object> timeMap = new HashMap<>();
        String timeString = "12:34:56+01:00";
        timeMap.put(TIME, timeString);

        // Configure the mock to return a parsed OffsetTime when asked for OffsetTime.class
        OffsetTime parsed = OffsetTime.parse(timeString);
        when(converter.convert(eq(timeString), eq(OffsetTime.class))).thenReturn(parsed);

        OffsetTime resultFromTimeKey = MapConversions.toOffsetTime(timeMap, converter);
        assertEquals("OffsetTime obtained via TIME key should be the one returned by the converter",
                parsed, resultFromTimeKey);
    }
}
