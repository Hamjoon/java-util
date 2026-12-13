package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a ThreadedLRUCacheStrategy with a modest capacity.
        // The generic types are Object for simplicity.
        ThreadedLRUCacheStrategy<Object, Object> cache = new ThreadedLRUCacheStrategy<>();
        // The capacity is configured via the setter (the constructor does not accept a size argument).
        cache.setMaxSize(10);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify that the cache is no longer empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache and verify emptiness.
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        assertFalse("Cache should not be empty after adding two entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
