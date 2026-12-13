package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_4_SUTest {

    @Test
    public void testRemove() {
        // Create a cache with a capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify initial size
        assertEquals(3, cache.size());

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The key should no longer be present
        assertNull(cache.get("two"));

        // Size should have decreased by one
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and not affect size
        assertNull(cache.remove("nonexistent"));
        assertEquals(2, cache.size());

        // Ensure the remaining entries are still accessible
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
