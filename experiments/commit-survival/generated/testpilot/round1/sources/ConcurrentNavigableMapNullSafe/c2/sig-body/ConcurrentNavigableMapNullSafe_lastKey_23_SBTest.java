package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_SBTest {

    @Test
    public void testLastKey() {
        // Create a null‑safe concurrent navigable map for String keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map with a few non‑null keys.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // The highest (last) key according to natural ordering should be "c".
        assertEquals("c", map.lastKey());

        // Clear the map and insert only a null key.
        map.clear();
        map.put(null, 0);

        // When the only key is null, lastKey() must return null (after unmasking).
        assertNull(map.lastKey());
    }
}
