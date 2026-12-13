package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_8_SBUTest {

    @Test
    public void testSize() {
        // Create a cache with a modest max size (the exact value is not important for size testing)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        // If the implementation provides a setter for the maximum size, use it.
        // This works for both implementations that have a no‑arg constructor and those that
        // require the size to be set after construction.
        cache.setMaxSize(10);

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two distinct entries
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache should contain two entries", 2, cache.size());

        // Adding an entry with an existing key must NOT increase the size
        cache.put("two", 22);
        assertEquals("Replacing an existing key must not change size", 2, cache.size());

        // Remove one entry and verify size decreases
        cache.remove("one");
        assertEquals("Cache should contain one entry after removal", 1, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
