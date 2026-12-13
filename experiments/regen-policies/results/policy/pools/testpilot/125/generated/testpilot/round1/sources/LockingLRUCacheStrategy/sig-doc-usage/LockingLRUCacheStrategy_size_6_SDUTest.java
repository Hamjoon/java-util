package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SDUTest {

    @Test
    public void testSize() {
        // Create a cache with a modest capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two distinct entries
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Adding a duplicate key should replace the value, not increase the size
        cache.put("one", 10);
        assertEquals("Cache size should remain unchanged when updating an existing key", 2, cache.size());

        // Remove one entry
        cache.remove("two");
        assertEquals("Cache should contain one entry after removing one key", 1, cache.size());

        // Clear the cache
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
