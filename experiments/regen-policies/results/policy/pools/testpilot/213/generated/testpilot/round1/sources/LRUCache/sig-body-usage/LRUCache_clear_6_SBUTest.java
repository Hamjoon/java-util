package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_6_SBUTest {

    @Test
    public void testClear() {
        // Create a cache with a modest maximum size
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Populate the cache with a few entries
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the entries are present before clearing
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("one"));
        assertTrue(cache.containsKey("two"));
        assertTrue(cache.containsKey("three"));
        assertFalse(cache.isEmpty());

        // Invoke the method under test
        cache.clear();

        // After clear the cache must be empty
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());

        // And previously stored keys must no longer be found
        assertFalse(cache.containsKey("one"));
        assertFalse(cache.containsKey("two"));
        assertFalse(cache.containsKey("three"));
    }
}
