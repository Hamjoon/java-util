package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_SBUTest {

    @Test
    public void testGet() {
        // Create a cache with a capacity of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify that existing entries are returned correctly
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Verify that a missing key returns null
        assertNull(cache.get("three"));

        // Access "two" to make it the most‑recently‑used entry
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Add a third entry, causing the least‑recently‑used ("one") to be evicted
        cache.put("three", 3);

        // "one" should have been evicted
        assertNull(cache.get("one"));

        // The remaining entries should still be present
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
