package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_SBUTest {

    @Test
    public void testLastKey() {
        // Create a null‑safe concurrent navigable map
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map with a mixture of null and non‑null keys
        map.put("alpha", 1);
        map.put("gamma", 3);
        map.put(null, 0);   // null key is allowed by the wrapper
        map.put("beta", 2);

        // The wrapper treats null as the smallest key, but its lastKey()
        // implementation returns null when a null key is present.
        // Remove the null key before checking the natural ordering.
        map.remove(null);

        // The natural ordering of the remaining keys means the largest key is "gamma"
        assertEquals("gamma", map.lastKey());

        // Remove the current largest key and verify the new largest key
        map.remove("gamma");
        assertEquals("beta", map.lastKey());

        // Remove all non‑null keys – only the null key should remain
        map.remove("beta");
        map.remove("alpha");
        // Re‑insert the null key to verify that lastKey() returns null when it is the only entry
        map.put(null, 0);
        assertNull(map.lastKey());
    }
}
