package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_6_STest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertEquals(3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Clear the cache.
        cache.clear();

        // After clear the cache should be empty and return null for any key.
        assertEquals(0, cache.size());
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // The cache should be usable again after being cleared.
        cache.put("four", 4);
        assertEquals(1, cache.size());
        assertEquals(Integer.valueOf(4), cache.get("four"));
    }
}
