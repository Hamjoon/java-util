package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorKey_13_STest {

    @Test
    public void testFloorKey() {
        // Set up a simple underlying map with a known ordering.
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // 1. Exact match – the floor of an existing key is the key itself.
        assertEquals(Integer.valueOf(3), map.floorKey(3));

        // 2. In‑between value – the floor of 4 should be the greatest key ≤ 4, i.e., 3.
        assertEquals(Integer.valueOf(3), map.floorKey(4));

        // 3. Below the smallest key – there is no key ≤ 0, so null is expected.
        assertNull(map.floorKey(0));

        // 4. Null argument – the method must be null‑safe and return null rather than throwing NPE.
        assertNull(map.floorKey(null));
    }
}
