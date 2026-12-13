package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_6_SUTest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify the cache is filled
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));

        // Clear the cache
        cache.clear();

        // After clear the cache must be empty and return null for any key
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Getting a key after clear should return null", cache.get(1));
        assertNull("Getting a key after clear should return null", cache.get(2));
        assertNull("Getting a key after clear should return null", cache.get(3));

        // The cache should still be usable after being cleared
        cache.put(4, "four");
        assertEquals("Cache should contain one entry after adding post‑clear", 1, cache.size());
        assertEquals("four", cache.get(4));
    }
}
