package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_2_SBUTest {

    @Test
    public void testGet() {
        // Create a cache with a small capacity to test eviction order
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Initially the cache is empty – get should return null
        assertNull("Cache should return null for a missing key", cache.get("missing"));

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that values are retrievable
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // Access 'a' to make it the most recently used entry
        cache.get("a");

        // Add a new entry, causing the least recently used ('b') to be evicted
        cache.put("c", 3);

        // 'b' should have been evicted
        assertNull("Least recently used entry should be evicted", cache.get("b"));

        // 'a' and 'c' should still be present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
