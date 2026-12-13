package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_SBTest {

    @Test
    public void testLastKey() {
        // Create a null‑safe concurrent navigable map
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate with a null key and two regular keys
        map.put(null, 1);
        map.put("a", 2);
        map.put("b", 3);

        // The highest (last) key should be "b" – null is considered lower than any non‑null key
        assertEquals("b", map.lastKey());

        // Now test the edge case where the map contains only a null key
        map.clear();
        map.put(null, 42);

        // The last key should be unmasked back to null
        assertNull(map.lastKey());
    }
}
