package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherKey_17_SBUTest {

    @Test
    public void testHigherKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 0);   // null key is allowed by the wrapper
        map.put("a", 1);
        map.put("c", 3);

        // The wrapper does not define a higher key for a null argument,
        // so the expected result is null.
        assertNull(map.higherKey(null));

        // The least key greater than an existing key.
        assertEquals("c", map.higherKey("a"));

        // The least key greater than a non‑existent key that falls between existing keys.
        assertEquals("c", map.higherKey("b"));

        // When there is no greater key, higherKey must return null.
        assertNull(map.higherKey("c"));
        assertNull(map.higherKey("z"));
    }
}
