package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Fixed test for {@link TTLCache#equals(Object)}.
 * The original test failed because {@code TTLCache} does not have a no‑arg constructor.
 * The cache is now instantiated with a valid TTL value (1 second) using the
 * {@code TTLCache(long)} constructor.
 */
public class TTLCache_equals_13_SBUTest {

    @Test
    public void testEquals() {
        // Create a TTLCache with a 1‑second TTL and populate it with some entries
        TTLCache<String, Integer> cache = new TTLCache<>(1000L);
        cache.put("a", 1);
        cache.put("b", 2);

        // A regular map with the same entries – should be equal
        Map<String, Integer> same = new HashMap<>();
        same.put("a", 1);
        same.put("b", 2);
        assertTrue("Cache should be equal to a map with identical entries", cache.equals(same));

        // Symmetry: the regular map should also consider the cache equal
        assertTrue("Map should be equal to a cache with identical entries", same.equals(cache));

        // A map with a different value – should not be equal
        Map<String, Integer> differentValue = new HashMap<>();
        differentValue.put("a", 1);
        differentValue.put("b", 3);
        assertFalse("Cache should not be equal to a map with a different value", cache.equals(differentValue));

        // A map with an extra entry – should not be equal
        Map<String, Integer> extraEntry = new HashMap<>(same);
        extraEntry.put("c", 3);
        assertFalse("Cache should not be equal to a map with an extra entry", cache.equals(extraEntry));

        // Null comparison – should be false
        assertFalse("Cache should not be equal to null", cache.equals(null));

        // Comparison with a non‑Map object – should be false
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals("not a map"));
    }
}
