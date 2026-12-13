package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_3_SBUTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum of 2 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // 1. Insert first entry – no previous value should be returned.
        Integer previous = cache.put("a", 1);
        assertNull("First insertion should return null", previous);
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // 2. Insert second entry – still no previous value.
        previous = cache.put("b", 2);
        assertNull("Second insertion should return null", previous);
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // 3. Replace existing entry – LRUCache.put returns the *new* value (as per current implementation).
        previous = cache.put("a", 10);
        assertEquals("Replacing an existing key should return the new value (implementation detail)", Integer.valueOf(10), previous);
        assertEquals(Integer.valueOf(10), cache.get("a"));

        // 4. Insert third entry – cache capacity is 2, so the LRU entry ("b") must be evicted.
        previous = cache.put("c", 3);
        assertNull("Inserting a new key when capacity is full should return null", previous);
        assertNull("Key 'b' should have been evicted as the LRU entry", cache.get("b"));
        assertEquals(Integer.valueOf(10), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // 5. Verify the cache size is still 2.
        assertEquals("Cache size should remain equal to its max capacity", 2, cache.size());
    }
}
