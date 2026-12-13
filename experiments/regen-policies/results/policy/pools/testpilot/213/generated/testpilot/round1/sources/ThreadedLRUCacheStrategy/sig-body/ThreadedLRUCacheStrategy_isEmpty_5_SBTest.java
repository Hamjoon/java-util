package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest capacity and no TTL (0 means entries never expire)
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10, 0L);

        // Initially the cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify the cache is no longer empty
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove the entry and verify the cache becomes empty again
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache and verify emptiness
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        assertFalse("Cache should not be empty after adding two entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
