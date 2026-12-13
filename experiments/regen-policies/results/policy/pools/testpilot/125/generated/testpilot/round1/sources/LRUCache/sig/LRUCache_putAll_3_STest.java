package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LRUCache_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 3
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Fill the cache to capacity
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it most‑recently used (so "c" becomes LRU)
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Prepare a map for putAll: one new entry and one that overwrites an existing key
        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("d", 4);   // new entry – will cause eviction because capacity is 3
        toAdd.put("b", 20);  // existing key – should replace the old value

        // Perform the putAll operation
        cache.putAll(toAdd);

        // After putAll the cache must still respect its max size (3)
        assertEquals(3, cache.size());

        // The LRU entry ("c") should have been evicted
        assertFalse("Entry 'c' should have been evicted", cache.containsKey("c"));

        // Existing entry "b" must have been updated
        assertTrue(cache.containsKey("b"));
        assertEquals(Integer.valueOf(20), cache.get("b"));

        // New entry "d" must be present
        assertTrue(cache.containsKey("d"));
        assertEquals(Integer.valueOf(4), cache.get("d"));

        // Previously accessed entry "a" must still be present and unchanged
        assertTrue(cache.containsKey("a"));
        assertEquals(Integer.valueOf(1), cache.get("a"));
    }
}
