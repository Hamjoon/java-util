package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a small LRU cache with a capacity of 5 entries
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Populate the cache with two entries
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify initial size
        assertEquals(2, cache.size());

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("first");
        assertEquals(Integer.valueOf(1), removed);

        // The removed key should no longer be present
        assertNull(cache.get("first"));

        // Size should have decreased by one
        assertEquals(1, cache.size());

        // Removing a non‑existent key should return null and not affect size
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());

        // Removing the remaining key works as expected
        Integer lastRemoved = cache.remove("second");
        assertEquals(Integer.valueOf(2), lastRemoved);
        assertTrue(cache.isEmpty());
    }
}
