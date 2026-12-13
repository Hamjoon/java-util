package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_6_SUTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum capacity of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Initially the cache is empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two distinct entries – size should reflect the number of entries
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache should contain two entries", 2, cache.size());

        // Adding a third entry exceeds the max capacity; the LRU entry should be evicted
        cache.put("three", 3);
        assertEquals("Cache size must never exceed the configured max size", 2, cache.size());

        // The evicted entry should be the least‑recently‑used ("one")
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("one"));
        assertNotNull("Most recent entry should still be present", cache.get("three"));
        assertNotNull("Second entry should still be present", cache.get("two"));

        // Updating an existing key does not change the size
        cache.put("two", 22);
        assertEquals("Updating an existing key must not change size", 2, cache.size());

        // Removing a key reduces the size
        cache.remove("two");
        assertEquals("Size should decrease after removal", 1, cache.size());

        // Clearing the cache resets size to zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
