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

        // The current implementation treats a null key as the highest key,
        // therefore lastKey() returns null when a null key is present.
        // Verify this behaviour.
        assertNull("When a null key is present, lastKey() should return null", map.lastKey());

        // Remove the null key and verify that the highest non‑null key is returned.
        map.remove(null);
        assertEquals("b", map.lastKey());

        // Now test the edge case where the map contains only a null key
        map.clear();
        map.put(null, 42);

        // The last key should be null (the only key present)
        assertNull(map.lastKey());
    }
}
