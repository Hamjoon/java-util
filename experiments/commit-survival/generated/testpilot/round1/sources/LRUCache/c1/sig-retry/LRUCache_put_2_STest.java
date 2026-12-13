package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache with a capacity of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // First insertion – no previous value should be returned
        assertNull("First put should return null", cache.put("a", 1));

        // Second insertion – still no previous value
        assertNull("Second put should return null", cache.put("b", 2));

        // Verify the cache size matches the capacity
        assertEquals("Cache should contain 2 entries", 2, cache.size());

        // Updating an existing key should return the new value (as per current implementation)
        Integer returned = cache.put("a", 10);
        assertEquals("Updating existing key should return the new value", Integer.valueOf(10), returned);

        // The value associated with the key must be updated
        assertEquals("Value for key 'a' should be updated", Integer.valueOf(10), cache.get("a"));

        // At this point, 'a' is the most‑recently used entry, 'b' is LRU.
        // Adding a third entry forces eviction of the LRU entry ('b')
        cache.put("c", 3);

        // Cache size must stay at the defined capacity
        assertEquals("Cache size should remain at capacity after eviction", 2, cache.size());

        // The evicted entry should no longer be present
        assertNull("Least‑recently used entry should have been evicted", cache.get("b"));

        // Remaining entries must be present with correct values
        assertEquals("Entry 'a' should still be present", Integer.valueOf(10), cache.get("a"));
        assertEquals("Entry 'c' should be present", Integer.valueOf(3), cache.get("c"));
    }
}
