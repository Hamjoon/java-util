package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_5_SBTest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity.
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Populate the cache.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(3, cache.size());

        // Clear the cache.
        cache.clear();

        // After clearing, the cache should be empty and return null for any key.
        assertEquals(0, cache.size());
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));
    }
}
