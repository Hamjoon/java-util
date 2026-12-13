package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SBUTest {

    @Test
    public void testFloorEntry() {
        // Create a map and populate it with a null key and several integer keys
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, "nullVal");
        map.put(1, "one");
        map.put(5, "five");
        map.put(10, "ten");

        // 1. Exact match – should return the entry itself
        Map.Entry<Integer, String> e = map.floorEntry(5);
        assertNotNull("floorEntry(5) should not be null", e);
        assertEquals(Integer.valueOf(5), e.getKey());
        assertEquals("five", e.getValue());

        // 2. Key greater than an existing entry – should return the greatest key ≤ given key
        e = map.floorEntry(6);
        assertNotNull(e);
        assertEquals(Integer.valueOf(5), e.getKey());
        assertEquals("five", e.getValue());

        // 3. Key smaller than the smallest non‑null key but greater than null – should return the null entry
        e = map.floorEntry(0);
        assertNotNull(e);
        assertNull(e.getKey());
        assertEquals("nullVal", e.getValue());

        // 4. Exact null key – should return the null entry
        e = map.floorEntry(null);
        assertNotNull(e);
        assertNull(e.getKey());
        assertEquals("nullVal", e.getValue());

        // 5. Key larger than the largest entry – should return the largest entry
        e = map.floorEntry(11);
        assertNotNull(e);
        assertEquals(Integer.valueOf(10), e.getKey());
        assertEquals("ten", e.getValue());

        // 6. Key smaller than any entry when null is not present – should return null
        ConcurrentNavigableMap<Integer, String> mapNoNull = new ConcurrentNavigableMapNullSafe<>();
        mapNoNull.put(2, "two");
        mapNoNull.put(4, "four");
        e = mapNoNull.floorEntry(1);
        assertNull("floorEntry(1) should be null when map has no null key and all keys are >1", e);
    }
}
