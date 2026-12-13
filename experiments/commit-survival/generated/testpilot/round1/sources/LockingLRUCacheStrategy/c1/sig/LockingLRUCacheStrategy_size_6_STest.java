package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum capacity of 3 entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // Initially the cache should be empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add first entry
        cache.put("one", "1");
        assertEquals("Cache size should be 1 after first put", 1, cache.size());

        // Add second entry
        cache.put("two", "2");
        assertEquals("Cache size should be 2 after second put", 2, cache.size());

        // Adding a duplicate key should NOT increase the size
        cache.put("one", "ONE");
        assertEquals("Cache size should remain 2 after updating existing key", 2, cache.size());

        // Add third entry – cache reaches its max capacity
        cache.put("three", "3");
        assertEquals("Cache size should be 3 after reaching capacity", 3, cache.size());

        // Adding a fourth entry forces eviction of the least‑recently‑used entry
        cache.put("four", "4");
        assertEquals("Cache size should stay at capacity (3) after eviction", 3, cache.size());

        // Verify that the evicted entry is no longer present
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("two"));

        // Remove an existing entry and verify size decreases
        cache.remove("one");
        assertEquals("Cache size should be 2 after removal", 2, cache.size());

        // Clear the cache and verify size resets to zero
        cache.clear();
        assertEquals("Cache size should be 0 after clear", 0, cache.size());
    }
}
