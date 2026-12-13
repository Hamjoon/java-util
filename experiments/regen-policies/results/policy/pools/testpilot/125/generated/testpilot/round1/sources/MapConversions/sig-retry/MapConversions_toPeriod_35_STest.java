package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Period;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toPeriod_35_STest {

    @Test
    public void testToPeriod() {
        // 1. Convert a Map representation of a period
        Map<String, Object> periodMap = new HashMap<>();
        periodMap.put("years", 1);
        periodMap.put("months", 2);
        periodMap.put("days", 3);
        Period fromMap = MapConversions.toPeriod(periodMap, null);
        assertEquals("Map conversion failed", Period.of(1, 2, 3), fromMap);

        // 2. Pass an already‑created Period – should be returned unchanged
        Period original = Period.of(5, 6, 7);
        Period fromPeriod = MapConversions.toPeriod(original, null);
        assertSame("Existing Period should be returned as‑is", original, fromPeriod);

        // 3. Null input should yield null output
        assertNull("Null input must produce null", MapConversions.toPeriod(null, null));
    }
}
