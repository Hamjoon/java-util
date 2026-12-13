package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_STest {

    @Test
    public void testSize() {
        // Create a fresh cache instance
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy();

        // Initially the cache should be empty
        assertEquals("New cache should have size 0", 0, cache.size());

        // Add first entry and verify size increments
        cache.put("key1", "value1");
        assertEquals("Cache should have size 1 after one put", 1, cache.size());

        // Add second entry and verify size increments again
        cache.put("key2", "value2");
        assertEquals("Cache should have size 2 after two puts", 2, cache.size());

        // Remove one entry and verify size decrements
        cache.remove("key1");
        assertEquals("Cache should have size 1 after removing one entry", 1, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Cache should have size 0 after clear()", 0, cache.size());
    }
}
