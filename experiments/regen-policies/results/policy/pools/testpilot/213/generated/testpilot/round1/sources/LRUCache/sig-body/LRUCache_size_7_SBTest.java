package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_7_SBTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Initially the cache is empty
        assertEquals(0, cache.size());

        // Add two entries and verify the size
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals(2, cache.size());

        // Fill the cache to its capacity and verify the size
        cache.put("three", 3);
        assertEquals(3, cache.size());

        // Adding a fourth entry should evict the least‑recently used entry,
        // but the size must stay at the configured maximum (3)
        cache.put("four", 4);
        assertEquals(3, cache.size());

        // Remove an existing entry and verify the size decreases
        cache.remove("two");
        assertEquals(2, cache.size());

        // Clear the cache and verify the size returns to zero
        cache.clear();
        assertEquals(0, cache.size());
    }
}
