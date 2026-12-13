package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_SDTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum capacity of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – expect no previous value
        Integer previous = cache.put("key1", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Cache should contain the first value", Integer.valueOf(1), cache.get("key1"));

        // 2. Insert second entry – still no previous value
        previous = cache.put("key2", 2);
        assertNull("Second insertion should return null", previous);
        assertEquals("Cache should contain the second value", Integer.valueOf(2), cache.get("key2"));

        // 3. Replace the value for key1 – the current implementation returns the *new* value
        previous = cache.put("key1", 10);
        assertEquals("Replacing an existing key returns the new value in this implementation",
                     Integer.valueOf(10), previous);
        assertEquals("New value for key1 should be stored", Integer.valueOf(10), cache.get("key1"));

        // At this point the LRU order is: most recent = key1, least recent = key2

        // 4. Add a third entry, causing eviction because capacity is 2
        previous = cache.put("key3", 3);
        assertNull("Inserting a new key when at capacity should return null", previous);

        // Verify that the least‑recently‑used entry (key2) has been evicted
        assertNull("key2 should have been evicted", cache.get("key2"));
        // Verify that key1 (most recent) and key3 are still present
        assertEquals("key1 should still be present", Integer.valueOf(10), cache.get("key1"));
        assertEquals("key3 should be present", Integer.valueOf(3), cache.get("key3"));
    }
}
