package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_2_SUTest {

    @Test
    public void testGet() {
        // Create a cache with a capacity of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Initially, a missing key should return null
        assertNull("Cache should return null for unknown key", cache.get("missing"));

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that the values are retrievable
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // Access 'a' to make it most‑recently used
        cache.get("a");

        // Add a third entry, causing eviction of the least‑recently used entry ('b')
        cache.put("c", 3);

        // 'b' should have been evicted
        assertNull("Least‑recently used entry should be evicted", cache.get("b"));

        // 'a' and 'c' should still be present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
