package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_5_STest {

    @Test
    public void testRemove() {
        // Create a cache with a small capacity
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Remove an existing entry and verify the returned value
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The cache size must have decreased
        assertEquals(2, cache.size());

        // The removed key must no longer be present
        assertNull(cache.get("two"));

        // Removing a non‑existent key should return null and not affect the cache
        assertNull(cache.remove("four"));
        assertEquals(2, cache.size());

        // Remaining entries must still be accessible
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Adding a new entry after a removal should succeed and respect capacity
        cache.put("four", 4);
        assertEquals(3, cache.size());
        assertEquals(Integer.valueOf(4), cache.get("four"));
    }
}
