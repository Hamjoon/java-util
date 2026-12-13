package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_4_SBTest {

    @Test
    public void testRemove() {
        // Create a small LRU cache with a capacity of 5 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Populate the cache with three entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertTrue(cache.containsKey("two"));

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be in the cache.
        assertNull(cache.get("two"));
        assertFalse(cache.containsKey("two"));

        // The cache size should have decreased by one.
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and leave the cache unchanged.
        assertNull(cache.remove("four"));
        assertEquals(2, cache.size());

        // Remaining entries must still be accessible.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
