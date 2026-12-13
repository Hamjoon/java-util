package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_SBDTest {

    @Test
    public void testPut() {
        // Create a cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – expect null because the key was not present
        assertNull("First insertion should return null", cache.put("key1", "value1"));

        // 2. Insert second entry – also expect null
        assertNull("Second insertion should return null", cache.put("key2", "value2"));

        // 3. Replace the value for an existing key.
        //    The current implementation returns the *previous* value.
        String returned = cache.put("key1", "value1b");
        assertEquals("When replacing an existing key the method returns the previous value",
                     "value1", returned);

        // Verify that the value was indeed replaced
        assertEquals("value1b", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // 4. Add a third entry, causing the cache to exceed its capacity.
        //    Because the implementation does **not** update the LRU order on a replace,
        //    the least‑recently‑used entry (key1) is evicted.
        assertNull("Insertion that triggers eviction should still return null", cache.put("key3", "value3"));

        // Verify eviction: key1 must be gone, key2 and key3 must remain
        assertNull("key1 should have been evicted", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));
    }
}
