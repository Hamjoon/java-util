package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SUTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum capacity of 5 entries.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(5);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add a single entry and verify size increments.
        cache.put("key1", "value1");
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add a second entry.
        cache.put("key2", "value2");
        assertEquals("Cache size should be 2 after two puts", 2, cache.size());

        // Remove one entry and verify size decrements.
        cache.remove("key1");
        assertEquals("Cache size should be 1 after removing one entry", 1, cache.size());

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Cache size should be 0 after clear", 0, cache.size());

        // Fill the cache beyond its maximum capacity and verify that it never exceeds the limit.
        for (int i = 0; i < 10; i++) {
            cache.put("k" + i, "v" + i);
        }
        assertEquals("Cache size should never exceed its max capacity (5)", 5, cache.size());

        // Verify that the most recently used entries are retained (LRU behavior).
        // The first inserted entries ("k0".."k4") should have been evicted.
        assertNull("Least recently used entry should have been evicted", cache.get("k0"));
        assertNotNull("Most recent entry should still be present", cache.get("k9"));
    }
}
