package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_4_SBUTest {

    @Test
    public void testIsEmpty() {
        // The ThreadedLRUCacheStrategy requires a maximum size argument.
        // A small size (e.g., 10) is sufficient for this test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify the cache is no longer empty.
        cache.put("key1", 42);
        assertFalse("Cache should not be empty after a put operation", cache.isEmpty());

        // Remove the entry and verify the cache becomes empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache, and verify emptiness.
        cache.put("k1", 1);
        cache.put("k2", 2);
        assertFalse("Cache should not be empty after adding entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
