package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with default settings (no TTL)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Initially the cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify the cache is no longer empty
        cache.put("one", 1);
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // Remove the entry and verify the cache becomes empty again
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add multiple entries, clear the cache and verify emptiness
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertFalse("Cache should not be empty after adding multiple entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
