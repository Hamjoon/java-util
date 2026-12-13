package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_7_STest {

    @Test
    public void testSize() {
        // Create a cache with a reasonable max size and concurrency level
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10, 10);

        // Initially the cache should be empty
        assertEquals("Cache should be empty after construction", 0, cache.size());

        // Add a first entry and verify size increments
        cache.put("key1", "value1");
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add a second distinct entry
        cache.put("key2", "value2");
        assertEquals("Cache size should be 2 after two distinct puts", 2, cache.size());

        // Adding a value for an existing key should NOT increase size
        cache.put("key2", "newValue2");
        assertEquals("Cache size should remain 2 when updating an existing key", 2, cache.size());

        // Remove one entry and verify size decrements
        cache.remove("key1");
        assertEquals("Cache size should be 1 after removing one key", 1, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache size should be 0 after clear()", 0, cache.size());
    }
}
