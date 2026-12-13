package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorKey_13_SBTest {

    @Test
    public void testFloorKey() {
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<>());

        // Populate the map with a few entries
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Exact match – floorKey should return the key itself
        assertEquals(Integer.valueOf(5), map.floorKey(5));

        // Key between existing entries – should return the greatest key less than or equal to the argument
        assertEquals(Integer.valueOf(3), map.floorKey(4));
        assertEquals(Integer.valueOf(1), map.floorKey(2));

        // Key lower than any entry – there is no floor, should return null
        assertNull(map.floorKey(0));

        // Null key – the implementation masks null as a special sentinel that is lower than any real key,
        // therefore floorKey(null) must also return null (no real key is ≤ null)
        assertNull(map.floorKey(null));
    }
}
