package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SBDUTest {

    @Test
    public void testSize() {
        // Create a cache with a modest maximum size (the exact value is not important for the test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two entries and verify the size reflects them
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache size after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases
        cache.remove("one");
        assertEquals("Cache size after removing one entry", 1, cache.size());

        // Clear the cache and verify the size returns to zero
        cache.clear();
        assertEquals("Cache size after clear", 0, cache.size());
    }
}
