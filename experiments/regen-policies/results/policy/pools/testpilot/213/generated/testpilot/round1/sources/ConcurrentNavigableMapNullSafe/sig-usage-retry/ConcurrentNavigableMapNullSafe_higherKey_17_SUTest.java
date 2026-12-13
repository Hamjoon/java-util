package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_SUTest {

    @Test
    public void testHigherKey() {
        // Create a null‑safe concurrent navigable map backed by a SkipListMap (which is naturally sorted)
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(
                new ConcurrentSkipListMap<Integer, String>());

        // Populate the map with a few keys
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1 → next higher key is 3
        assertEquals(Integer.valueOf(3), map.higherKey(1));

        // 3 → next higher key is 5
        assertEquals(Integer.valueOf(5), map.higherKey(3));

        // 5 → there is no higher key
        assertNull(map.higherKey(5));

        // A key that is not present but lies between existing keys
        // 2 is not in the map, the least key greater than 2 is 3
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // Null key handling – the implementation is defined to be null‑safe,
        // therefore it should simply return null rather than throwing NPE
        assertNull(map.higherKey(null));
    }
}
