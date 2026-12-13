package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a cache with a generous TTL so entries don't expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000); // 10 seconds

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add three distinct entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that size reflects the number of inserted entries
        assertEquals("Cache size after three puts", 3, cache.size());

        // Remove one entry and verify the size decreases accordingly
        cache.remove("key2");
        assertEquals("Cache size after removing one entry", 2, cache.size());

        // Overwrite an existing key – size should stay the same because the key already exists
        cache.put("key1", "newValue1");
        assertEquals("Cache size after overwriting an existing key", 2, cache.size());

        // Clear the cache and ensure size returns to zero
        cache.clear();
        assertEquals("Cache size after clear()", 0, cache.size());
    }
}
