package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertEquals("Cache should contain three entries after puts", 3, cache.size());

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("b");
        assertEquals("Removed value should be the one associated with key 'b'", Integer.valueOf(2), removed);

        // The key should no longer be present
        assertNull("Key 'b' should no longer be in the cache", cache.get("b"));
        assertEquals("Cache size should decrease after removal", 2, cache.size());

        // Removing a non‑existent key should return null and not affect the cache
        assertNull("Removing a missing key should return null", cache.remove("nonexistent"));
        assertEquals("Cache size should remain unchanged after removing a missing key", 2, cache.size());

        // Ensure the remaining entries are still accessible
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
