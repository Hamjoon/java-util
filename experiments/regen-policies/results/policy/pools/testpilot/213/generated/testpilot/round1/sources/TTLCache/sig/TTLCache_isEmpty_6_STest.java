package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_STest {

    @Test
    public void testIsEmpty() {
        // Create a cache instance (default TTL is fine for this test)
        TTLCache<String, String> cache = new TTLCache<>();

        // A newly created cache should be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify the cache is no longer empty
        cache.put("testKey", "testValue");
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());
    }
}
