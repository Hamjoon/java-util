package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SUTest {

    @Test
    public void testFirstKey() {
        // Create an empty map and verify that firstKey() returns null instead of throwing.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("firstKey() should return null for an empty map", map.firstKey());

        // Populate the map with several keys in non‑sorted order.
        map.put("beta", 2);
        map.put("alpha", 1);
        map.put("gamma", 3);
        map.put("delta", 4);

        // The smallest key (lexicographically) is "alpha".
        assertEquals("firstKey() should return the smallest key", "alpha", map.firstKey());

        // Remove the smallest key and verify that the next smallest is returned.
        map.remove("alpha");
        assertEquals("firstKey() should now return the next smallest key", "beta", map.firstKey());

        // Clear the map again and confirm null is returned.
        map.clear();
        assertNull("firstKey() should return null after clearing the map", map.firstKey());
    }
}
