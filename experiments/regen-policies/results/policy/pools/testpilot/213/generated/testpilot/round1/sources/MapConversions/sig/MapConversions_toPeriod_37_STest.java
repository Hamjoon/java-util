package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;

public class MapConversions_toPeriod_37_STest {

    @Test
    public void testToPeriod() {
        // 1. When the source object is already a Period, the same instance should be returned.
        Period original = Period.of(1, 2, 3);
        Period resultFromPeriod = MapConversions.toPeriod(original, null);
        assertSame("Expected the same Period instance when source is a Period", original, resultFromPeriod);

        // 2. When the source object is an ISO‑8601 period string, it should be parsed correctly.
        String isoString = "P4Y6M8D";
        Period expectedFromString = Period.of(4, 6, 8);
        Period resultFromString = MapConversions.toPeriod(isoString, null);
        assertEquals("ISO‑8601 string should be converted to the correct Period", expectedFromString, resultFromString);

        // 3. When the source object is a Map with keys 'years', 'months', and 'days',
        //    the map values should be converted to a Period.
        Map<String, Object> map = new HashMap<>();
        map.put("years", 2);
        map.put("months", 5);
        map.put("days", 10);
        Period expectedFromMap = Period.of(2, 5, 10);
        Period resultFromMap = MapConversions.toPeriod(map, null);
        assertEquals("Map with year/month/day entries should be converted to the correct Period", expectedFromMap, resultFromMap);
    }
}
