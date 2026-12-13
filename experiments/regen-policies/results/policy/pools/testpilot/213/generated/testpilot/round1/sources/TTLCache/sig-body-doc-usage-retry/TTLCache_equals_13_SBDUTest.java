package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TTLCache#equals(Object)} implementation.
 */
public class TTLCache_equals_13_SBDUTest {

    @Test
    public void testEquals() {
        // Create a TTLCache and populate it with some entries.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("a", 1);
        cache.put("b", 2);

        // 1. Reflexive: a cache must be equal to itself.
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with another Map that has the same entries.
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("a", 1);
        sameEntries.put("b", 2);
        assertTrue("Cache should be equal to a Map with identical entries", cache.equals(sameEntries));

        // 3. Inequality when the other Map differs in at least one entry.
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("a", 1);
        differentEntries.put("b", 3); // different value for key "b"
        assertFalse("Cache should not be equal to a Map with different entries", cache.equals(differentEntries));

        // 4. Inequality when the other object is not a Map.
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals("not a map"));

        // 5. Inequality when the other object is null.
        assertFalse("Cache should not be equal to null", cache.equals(null));
    }
}
