package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_STest {

    @Test
    public void testLastEntry() {
        // ----- non‑empty map scenario -----
        ConcurrentNavigableMap<String, Integer> baseMap = new ConcurrentSkipListMap<>();
        baseMap.put("a", 1);
        baseMap.put("c", 3);
        baseMap.put("b", 2); // natural ordering will be a, b, c

        // Explicit generic arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(baseMap);
        Map.Entry<String, Integer> last = safeMap.lastEntry();

        assertNotNull("lastEntry() should not return null for a non‑empty map", last);
        assertEquals("The key of the last entry should be the highest according to natural ordering",
                     "c", last.getKey());
        assertEquals("The value of the last entry should match the stored value",
                     Integer.valueOf(3), last.getValue());

        // ----- empty map scenario -----
        ConcurrentNavigableMap<String, Integer> emptyBase = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> emptySafe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(emptyBase);
        assertNull("lastEntry() should return null for an empty map", emptySafe.lastEntry());
    }
}
