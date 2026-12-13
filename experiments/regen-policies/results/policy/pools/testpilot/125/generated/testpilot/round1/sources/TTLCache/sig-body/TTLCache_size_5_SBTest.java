package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two entries and verify the size reflects them
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases
        cache.remove("key1");
        assertEquals("Cache should contain one entry after removing one", 1, cache.size());

        // Clear the cache and verify the size returns to zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
