package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_7_SDUTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries.
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add three entries – size should reflect the number of entries.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        assertEquals("Cache should contain three entries", 3, cache.size());

        // Access one entry to make it most‑recently used.
        assertEquals("one", cache.get(1));

        // Adding a fourth entry forces eviction of the least‑recently used entry.
        cache.put(4, "four");
        assertEquals("Cache size must stay at the configured maximum after eviction", 3, cache.size());

        // Verify that the LRU entry (key 2) was evicted.
        assertNull("Least‑recently used entry should have been evicted", cache.get(2));
        // The other entries should still be present.
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals("four", cache.get(4));

        // Remove an entry and verify the size decreases.
        cache.remove(3);
        assertEquals("Cache size should decrease after removal", 2, cache.size());

        // Clear the cache and verify it is empty.
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
