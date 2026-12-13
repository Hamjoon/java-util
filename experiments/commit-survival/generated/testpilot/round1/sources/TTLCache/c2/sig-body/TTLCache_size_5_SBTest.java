package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a TTLCache with a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Initially the cache should be empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add two entries and verify the size reflects the number of entries added
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases accordingly
        cache.remove("one");
        assertEquals("Cache should contain one entry after removal", 1, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
