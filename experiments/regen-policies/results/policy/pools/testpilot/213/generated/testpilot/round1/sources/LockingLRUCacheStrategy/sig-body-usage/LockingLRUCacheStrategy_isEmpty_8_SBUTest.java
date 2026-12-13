package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small max size – the exact value is not important for the test.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // Add an entry and verify that the cache reports non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove the entry (or clear the cache) and verify that it becomes empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache and verify emptiness once more.
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
