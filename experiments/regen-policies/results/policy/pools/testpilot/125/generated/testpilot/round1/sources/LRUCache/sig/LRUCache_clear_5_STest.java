package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_5_STest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);
        cache.put("four",  4);
        cache.put("five",  5);

        // Verify that the cache contains the expected number of entries
        assertEquals("Cache should contain 5 entries before clear", 5, cache.size());

        // Verify that each key returns the correct value
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(Integer.valueOf(4), cache.get("four"));
        assertEquals(Integer.valueOf(5), cache.get("five"));

        // Clear the cache
        cache.clear();

        // After clear the size must be zero
        assertEquals("Cache should be empty after clear", 0, cache.size());

        // All previously stored keys must now return null
        assertNull("Key 'one' should be absent after clear", cache.get("one"));
        assertNull("Key 'two' should be absent after clear", cache.get("two"));
        assertNull("Key 'three' should be absent after clear", cache.get("three"));
        assertNull("Key 'four' should be absent after clear", cache.get("four"));
        assertNull("Key 'five' should be absent after clear", cache.get("five"));

        // The cache should still accept new entries after being cleared
        cache.put("six", 6);
        assertEquals("Cache should contain the newly added entry", 1, cache.size());
        assertEquals(Integer.valueOf(6), cache.get("six"));
    }
}
