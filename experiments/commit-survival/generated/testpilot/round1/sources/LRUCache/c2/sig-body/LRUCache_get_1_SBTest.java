package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a cache with a small capacity
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify that existing keys are returned correctly
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Verify that a non‑existent key returns null
        assertNull(cache.get("three"));

        // Access a key to ensure get does not alter the stored value
        Integer value = cache.get("one");
        assertEquals(Integer.valueOf(1), value);
    }
}
