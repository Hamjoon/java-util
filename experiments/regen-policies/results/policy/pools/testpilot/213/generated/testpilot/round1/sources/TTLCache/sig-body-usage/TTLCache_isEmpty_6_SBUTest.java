package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000); // 10 seconds TTL

        // Initially the cache should be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify the cache is no longer empty
        cache.put("key1", 42);
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Clear the cache and verify it becomes empty again
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
