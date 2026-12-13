package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBUTest {

    @Test
    public void testSize() {
        // Create a cache with a reasonable TTL (milliseconds). The exact constructor
        // signature may vary; if TTLCache has a no‑arg constructor, it will be used.
        TTLCache<String, String> cache = new TTLCache<>(5000); // 5‑second TTL

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add first entry and verify size increments.
        cache.put("key1", "value1");
        assertEquals("Cache size after one put", 1, cache.size());

        // Add second entry and verify size increments again.
        cache.put("key2", "value2");
        assertEquals("Cache size after two puts", 2, cache.size());

        // Overwrite an existing key – size should stay the same.
        cache.put("key1", "newValue1");
        assertEquals("Cache size after overwriting existing key", 2, cache.size());

        // Remove one entry and verify size decrements.
        cache.remove("key2");
        assertEquals("Cache size after removal", 1, cache.size());

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Cache size after clear", 0, cache.size());
    }
}
