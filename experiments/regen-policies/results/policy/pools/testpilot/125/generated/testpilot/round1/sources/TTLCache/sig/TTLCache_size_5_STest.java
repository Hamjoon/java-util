package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_STest {

    @Test
    public void testSize() {
        // Create a TTLCache with a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L);

        // Initially the cache should be empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add first entry and verify size
        cache.put("first", 1);
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add second entry and verify size
        cache.put("second", 2);
        assertEquals("Cache size should be 2 after two puts", 2, cache.size());

        // Updating an existing key must not change the size
        cache.put("first", 10);
        assertEquals("Cache size should remain 2 when updating an existing key", 2, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache size should be 0 after clear", 0, cache.size());
    }
}
