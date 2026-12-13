package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(2);

        // Initially the cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify that the cache is no longer empty
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache and verify emptiness
        cache.put("key2", "value2");
        cache.put("key3", "value3");
        assertFalse("Cache should not be empty after adding two entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
