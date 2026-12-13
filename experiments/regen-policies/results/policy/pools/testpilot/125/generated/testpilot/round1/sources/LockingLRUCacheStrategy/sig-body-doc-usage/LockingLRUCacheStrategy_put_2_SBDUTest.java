package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_SBDUTest {

    @Test
    public void testPut() {
        // Create a cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – expect no previous value (null)
        assertNull("First put should return null", cache.put("key1", "value1"));

        // 2. Insert second entry – also expect null
        assertNull("Second put should return null", cache.put("key2", "value2"));

        // 3. Update an existing key – the implementation returns the *new* value
        assertEquals("Updating an existing key should return the new value",
                "value1-updated", cache.put("key1", "value1-updated"));

        // 4. Insert a third distinct key, causing eviction because capacity is 2
        assertNull("Putting a new key when at capacity should return null", cache.put("key3", "value3"));

        // 5. Verify that the least‑recently‑used entry (key2) was evicted
        assertNull("key2 should have been evicted", cache.get("key2"));

        // 6. Verify that the other entries are still present and have the correct values
        assertEquals("value1-updated", cache.get("key1"));
        assertEquals("value3", cache.get("key3"));
    }
}
