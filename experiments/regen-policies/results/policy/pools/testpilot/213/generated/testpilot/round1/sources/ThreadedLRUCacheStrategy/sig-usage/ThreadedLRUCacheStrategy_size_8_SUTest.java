package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_8_SUTest {

    @Test
    public void testSize() {
        // Create a cache instance (default constructor)
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy();

        // Initially the cache should be empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add a single entry and verify size increments
        cache.put("one", 1);
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add a few more entries
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Cache size should be 3 after three puts", 3, cache.size());

        // Remove one entry and verify size decrements
        cache.remove("two");
        assertEquals("Cache size should be 2 after removing one entry", 2, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache size should be 0 after clear()", 0, cache.size());
    }
}
