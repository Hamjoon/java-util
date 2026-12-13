package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_STest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // Set‑up a real ConcurrentNavigableMap and wrap it with the null‑safe
        // implementation.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> realMap = new ConcurrentSkipListMap<>();
        realMap.put(1, "a");
        realMap.put(2, "b");
        realMap.put(3, "c");
        realMap.put(4, "d");
        realMap.put(5, "e");

        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(realMap);

        // --------------------------------------------------------------------
        // 1. Normal sub‑map request (both bounds inclusive/exclusive).
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> sub = safeMap.subMap(2, true, 4, false);
        // Expected keys: 2 and 3
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertThat("Sub‑map keys", sub.keySet(), Matchers.contains(2, 3));
        assertEquals("Value for key 2", "b", sub.get(2));
        assertEquals("Value for key 3", "c", sub.get(3));
        assertNull("Key 4 must be excluded", sub.get(4));

        // --------------------------------------------------------------------
        // 2. Null lower bound – the null‑safe wrapper must return an empty map
        //    rather than throwing NPE.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullLow = safeMap.subMap(null, true, 3, true);
        assertTrue("Sub‑map with null lower bound should be empty", nullLow.isEmpty());

        // --------------------------------------------------------------------
        // 3. Null upper bound – also expected to be empty.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullHigh = safeMap.subMap(2, true, null, true);
        assertTrue("Sub‑map with null upper bound should be empty", nullHigh.isEmpty());

        // --------------------------------------------------------------------
        // 4. fromKey > toKey – should yield an empty map (no exception).
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> reversed = safeMap.subMap(4, true, 2, true);
        assertTrue("Sub‑map where fromKey > toKey should be empty", reversed.isEmpty());

        // --------------------------------------------------------------------
        // 5. Verify that the returned map is still a ConcurrentNavigableMap
        //    (i.e., it supports further navigable operations).
        // --------------------------------------------------------------------
        assertTrue("Returned sub‑map must implement ConcurrentNavigableMap",
                sub instanceof ConcurrentNavigableMap);
        // For example, firstKey() should work on the sub‑map.
        assertEquals("First key of sub‑map should be 2", Integer.valueOf(2), sub.firstKey());
    }
}
