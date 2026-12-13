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
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Clear the cache.
        cache.clear();

        // After clear the cache must be empty and all look‑ups must return null.
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Entry 'one' should be gone after clear", cache.get("one"));
        assertNull("Entry 'two' should be gone after clear", cache.get("two"));
        assertNull("Entry 'three' should be gone after clear", cache.get("three"));
    }
}
