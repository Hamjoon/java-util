package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_SBDUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // The cache should be empty right after construction
        assertTrue("Cache should be empty initially", cache.isEmpty());

        // Add a single entry and verify that the cache is no longer empty
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove all entries and verify that the cache reports empty again
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
