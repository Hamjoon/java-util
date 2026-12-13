package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache should be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry.
        cache.put("key1", "value1");

        // After adding an entry the cache must no longer be empty.
        assertFalse("Cache should not be empty after a put operation", cache.isEmpty());

        // Remove the entry.
        cache.remove("key1");

        // The cache should be empty again.
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, then clear the cache.
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        cache.clear();

        // After clear the cache must be empty.
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
