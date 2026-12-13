package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_SBTest {

    @Test
    public void testHigherKey() {
        // Set up an underlying ConcurrentSkipListMap and wrap it with the null‑safe view.
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic arguments for the constructor to avoid inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // Populate the map with a few entries.
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1) Normal usage – key that has a higher entry.
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // 2) Normal usage – key that is the greatest element returns null.
        assertNull(map.higherKey(5));

        // 3) Null key – should return the smallest key in the map.
        assertEquals(Integer.valueOf(1), map.higherKey(null));

        // 4) Verify that a null key can be stored and that higherKey(null) still returns the next key.
        map.put(null, "nullValue");
        // The map now contains a null key, but higherKey(null) must return the first *non‑null* key.
        assertEquals(Integer.valueOf(1), map.higherKey(null));

        // 5) A key smaller than the smallest existing key also yields the smallest key.
        assertEquals(Integer.valueOf(1), map.higherKey(0));
    }
}
