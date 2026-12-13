package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_7_SBUTest {

    @Test
    public void testSize() {
        // Create an LRUCache with a maximum capacity of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Initially the cache should be empty
        assertEquals("Cache should start empty", 0, cache.size());

        // Add a single entry and verify size increments
        cache.put(1, "one");
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add two more entries; size should now equal the capacity
        cache.put(2, "two");
        cache.put(3, "three");
        assertEquals("Cache size should be 3 after reaching capacity", 3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used entry
        // and keep the size at the maximum capacity
        cache.put(4, "four");
        assertEquals("Cache size should remain 3 after eviction", 3, cache.size());

        // Verify that the evicted entry (key 1) is no longer present
        assertNull("Key 1 should have been evicted", cache.get(1));

        // Verify that the newly added entry is present
        assertEquals("Key 4 should be present with its value", "four", cache.get(4));
    }
}
