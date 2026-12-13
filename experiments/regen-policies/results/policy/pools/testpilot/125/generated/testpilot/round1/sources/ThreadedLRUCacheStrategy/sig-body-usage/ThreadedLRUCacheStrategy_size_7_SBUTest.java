package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_7_SBUTest {

    @Test
    public void testSize() {
        // Create a cache strategy instance.  The no‑arg constructor uses the library's
        // default max size and TTL, which is sufficient for exercising the size() method.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add a few entries and verify the size grows accordingly.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Cache size after three puts", 3, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("two");
        assertEquals("Cache size after removing one entry", 2, cache.size());

        // Clear the cache and verify the size returns to zero.
        cache.clear();
        assertEquals("Cache size after clear()", 0, cache.size());
    }
}
