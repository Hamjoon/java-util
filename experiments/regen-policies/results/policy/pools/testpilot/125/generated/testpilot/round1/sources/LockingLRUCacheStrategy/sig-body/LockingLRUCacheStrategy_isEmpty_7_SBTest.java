package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small max size – the exact value is not important for the test.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(3);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify that the cache is no longer empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Add another entry – still not empty.
        cache.put("key2", "value2");
        assertFalse("Cache should remain non‑empty after additional puts", cache.isEmpty());

        // Clear the cache and verify that it becomes empty again.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
