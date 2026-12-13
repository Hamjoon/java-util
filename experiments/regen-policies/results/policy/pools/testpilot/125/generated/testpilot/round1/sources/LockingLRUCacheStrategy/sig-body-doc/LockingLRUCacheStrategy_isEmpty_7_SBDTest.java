package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // The cache should be empty right after construction.
        assertTrue("Cache should be empty initially", cache.isEmpty());

        // Add a single entry and verify that the cache is no longer empty.
        cache.put("key1", 42);
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // Clear the cache and confirm that it becomes empty again.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
