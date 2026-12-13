package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SDTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify that the cache is no longer empty.
        cache.put("one", 1);
        assertFalse("Cache should report non‑empty after a put()", cache.isEmpty());

        // Remove the entry via clear() and verify emptiness again.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());

        // Add multiple entries, then remove one by one using remove() and check the state.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertFalse("Cache should be non‑empty after adding several entries", cache.isEmpty());

        cache.remove("a");
        cache.remove("b");
        cache.remove("c");
        assertTrue("Cache should be empty after removing all entries", cache.isEmpty());
    }
}
