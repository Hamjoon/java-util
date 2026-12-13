package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_5_SBUTest {

    @Test
    public void testRemove() {
        // Create a small LRU cache and populate it
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Remove an existing entry and verify the returned value
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key must no longer be present
        assertNull(cache.get("two"));
        assertFalse(cache.containsKey("two"));

        // The cache size must have decreased by one
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and not affect the cache
        assertNull(cache.remove("nonexistent"));
        assertEquals(2, cache.size());

        // Remaining entries must still be accessible
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertTrue(cache.containsKey("one"));
        assertTrue(cache.containsKey("three"));
    }
}
