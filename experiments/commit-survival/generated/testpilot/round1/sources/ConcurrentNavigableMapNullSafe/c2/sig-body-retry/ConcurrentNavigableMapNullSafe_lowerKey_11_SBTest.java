package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lowerKey_11_SBTest {

    @Test
    public void testLowerKey() {
        // Create a map and populate it with a few keys
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Normal case: key present in the map
        assertEquals("a", map.lowerKey("b"));   // the key lower than "b" is "a"

        // Edge case: the lowest key has no lower key
        assertNull(map.lowerKey("a"));          // nothing lower than "a"

        // Null key handling: null is treated as the greatest possible key,
        // so the lower key should be the highest existing key.
        assertEquals("c", map.lowerKey(null));   // highest key is "c"

        // Non‑existent key that falls between existing keys
        assertEquals("b", map.lowerKey("bb"));  // "bb" is between "b" and "c"

        // Non‑existent key greater than any existing key
        assertEquals("c", map.lowerKey("d"));   // "d" is after "c"

        // Verify behaviour on an empty map
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.lowerKey("any"));
    }
}
