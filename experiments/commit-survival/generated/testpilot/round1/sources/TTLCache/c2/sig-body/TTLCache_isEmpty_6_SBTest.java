package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a TTLCache with a generous TTL (1 second) so entries don't expire during the test
        TTLCache<String, String> cache = new TTLCache<>(1000);

        // Initially the cache should be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify the cache reports non‑empty
        cache.put("key", "value");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove the entry via clear() and verify it is empty again
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
