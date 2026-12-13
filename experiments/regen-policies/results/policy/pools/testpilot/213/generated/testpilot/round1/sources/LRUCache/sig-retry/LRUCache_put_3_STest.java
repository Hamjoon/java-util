package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_put_3_STest {

    @Test
    public void testPut() {
        // Create a cache with a maximum of 2 entries
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // 1. Adding a new entry should return null (no previous value)
        assertNull("First put should return null", cache.put(1, "A"));
        assertNull("Second put should return null", cache.put(2, "B"));

        // 2. Updating an existing key should return the value that is now stored
        // (the current implementation of LRUCache returns the new value on update)
        String previous = cache.put(1, "A2");
        assertEquals("Updating key 1 should return the new value", "A2", previous);
        assertEquals("Value for key 1 should be updated", "A2", cache.get(1));

        // 3. Adding a third entry exceeds the capacity; the LRU entry (key 2) must be evicted
        cache.put(3, "C");

        // key 2 should have been evicted because key 1 was accessed most recently
        assertNull("Key 2 should have been evicted", cache.get(2));
        // key 1 and key 3 must still be present
        assertEquals("Key 1 must still be present", "A2", cache.get(1));
        assertEquals("Key 3 must be present", "C", cache.get(3));

        // 4. The cache size must never exceed the configured maximum
        assertEquals("Cache size must be 2 (the max)", 2, cache.size());
    }
}
