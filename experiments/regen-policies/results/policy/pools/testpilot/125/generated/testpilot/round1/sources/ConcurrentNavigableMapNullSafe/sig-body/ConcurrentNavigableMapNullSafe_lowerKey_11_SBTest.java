package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lowerKey_11_SBTest {

    @Test
    public void testLowerKey() {
        // Create a null‑safe concurrent navigable map and populate it with ordered keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Standard case: key has a lower entry.
        assertEquals("a", map.lowerKey("b"));
        // Edge case: key is the smallest entry – should return null.
        assertNull(map.lowerKey("a"));
        // Key greater than any existing entry – should return the greatest key.
        assertEquals("c", map.lowerKey("d"));
        // Null key – the wrapper treats null as the lowest possible key, so no lower key exists.
        assertNull(map.lowerKey(null));
    }
}
