package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_7_SUTest {

    @Test
    public void testSize() {
        // Create an LRUCache with a maximum capacity of 3 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add three distinct entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);
        assertEquals("Cache should contain three entries", 3, cache.size());

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        cache.put("four", 4);
        // Size must still be the configured maximum.
        assertEquals("Cache size must stay at the configured maximum after eviction", 3, cache.size());

        // Verify that the evicted key ("one") is no longer present,
        // while the newly added key is present.
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("one"));
        assertNotNull("Newly added entry must be present", cache.get("four"));

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
