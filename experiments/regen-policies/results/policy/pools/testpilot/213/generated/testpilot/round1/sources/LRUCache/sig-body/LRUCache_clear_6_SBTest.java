package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_6_SBTest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that the entries are present
        assertEquals("one",   cache.get(1));
        assertEquals("two",   cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(3, cache.size());

        // Clear the cache
        cache.clear();

        // After clear the cache must be empty and all look‑ups must return null
        assertEquals(0, cache.size());
        assertNull(cache.get(1));
        assertNull(cache.get(2));
        assertNull(cache.get(3));
        assertTrue(cache.isEmpty());
    }
}
