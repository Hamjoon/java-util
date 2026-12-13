package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_6_SBTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Initially the cache is empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add a single entry and verify size increments
        cache.put(1, "one");
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add two more entries – cache should now be full
        cache.put(2, "two");
        cache.put(3, "three");
        assertEquals("Cache size should be 3 after filling to capacity", 3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used entry (key 1)
        cache.put(4, "four");
        assertEquals("Cache size should remain 3 after eviction", 3, cache.size());

        // Verify that the LRU entry (key 1) was evicted
        assertNull("Key 1 should have been evicted", cache.get(1));
        // Verify that the newly added entry is present
        assertEquals("Key 4 should be present", "four", cache.get(4));
    }
}
