package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_STest {

    @Test
    public void testSize() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Initially the cache should be empty
        assertEquals("Cache should be empty on creation", 0, cache.size());

        // Add two entries
        cache.put("first", "value1");
        cache.put("second", "value2");

        // Size should reflect the two entries
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Remove one entry and verify size decreases
        cache.remove("first");
        assertEquals("Cache should contain one entry after removing one", 1, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
