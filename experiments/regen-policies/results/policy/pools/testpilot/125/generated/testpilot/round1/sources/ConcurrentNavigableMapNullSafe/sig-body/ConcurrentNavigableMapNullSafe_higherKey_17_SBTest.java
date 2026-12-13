package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherKey_17_SBTest {

    @Test
    public void testHigherKey() {
        // Create a null‑safe concurrent navigable map and populate it with several keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // higherKey should return the next greater key, or null if none exists.
        assertEquals("c", map.higherKey("a"));
        assertEquals("e", map.higherKey("c"));
        assertNull(map.higherKey("e"));

        // When the argument is null, it is treated as the smallest possible key.
        // The first (lowest) key in the map should be returned.
        assertEquals("a", map.higherKey(null));

        // Insert an explicit null key – the wrapper masks it internally.
        map.put(null, 0);

        // higherKey(null) should still return the smallest *non‑null* key.
        assertEquals("a", map.higherKey(null));

        // Keys that are not present should still yield the correct higher key.
        assertEquals("c", map.higherKey("b"));
        assertEquals("e", map.higherKey("d"));

        // A key greater than any existing key yields null.
        assertNull(map.higherKey("z"));
    }
}
