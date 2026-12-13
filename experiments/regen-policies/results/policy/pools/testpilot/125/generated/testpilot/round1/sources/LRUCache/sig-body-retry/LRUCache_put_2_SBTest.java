package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum of 2 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // 1. Inserting a new key should return null (no previous value).
        assertNull("First insertion should return null", cache.put(1, "one"));
        assertNull("Second insertion should return null", cache.put(2, "two"));

        // 2. Updating an existing key should return the value that is now stored
        //    (the implementation of LRUCache returns the *new* value on replace).
        String previous = cache.put(1, "ONE");
        assertEquals("Updating key 1 should return its new value", "ONE", previous);

        // Verify that the cache now holds the updated value for key 1.
        assertEquals("Cache should contain updated value for key 1", "ONE", cache.get(1));
        assertEquals("Cache should still contain value for key 2", "two", cache.get(2));

        // 3. Adding a third entry should evict the least‑recently‑used entry.
        // After the previous put, key 2 is the LRU (key 1 was accessed by the put above).
        assertNull("Inserting a new key should return null", cache.put(3, "three"));

        // Key 2 should have been evicted.
        assertNull("Key 2 should have been evicted", cache.get(2));

        // Keys 1 and 3 should still be present.
        assertEquals("Key 1 should still be present with updated value", "ONE", cache.get(1));
        assertEquals("Key 3 should be present", "three", cache.get(3));
    }
}
