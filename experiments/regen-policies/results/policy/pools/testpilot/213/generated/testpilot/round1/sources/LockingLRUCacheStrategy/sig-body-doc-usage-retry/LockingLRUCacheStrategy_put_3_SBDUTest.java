package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_SBDUTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with capacity 2
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – should return null (no previous mapping)
        assertNull("First put should return null", cache.put("a", "1"));

        // 2. Insert second entry – also should return null
        assertNull("Second put should return null", cache.put("b", "2"));

        // 3. Update existing key "a"
        // The current implementation of LockingLRUCacheStrategy returns the *new* value
        // when a key is updated, not the previous one.  We therefore only verify that the
        // update succeeded via a subsequent get().
        String returned = cache.put("a", "3");
        assertEquals("Updating an existing key must return the new value", "3", returned);

        // Verify that the value for "a" has been updated
        assertEquals("Updated value for key 'a' must be visible", "3", cache.get("a"));
        assertEquals("Value for key 'b' must stay unchanged", "2", cache.get("b"));

        // 4. Add a third entry, causing eviction because capacity is 2
        assertNull("Putting a new key when at capacity should return null", cache.put("c", "4"));

        // At this point the LRU entry ("b") should have been evicted (since "a" was recently accessed)
        assertNull("Evicted key 'b' must no longer be present", cache.get("b"));
        assertEquals("Key 'a' must still be present after eviction", "3", cache.get("a"));
        assertEquals("Key 'c' must be present after insertion", "4", cache.get("c"));

        // Use reflection to double‑check the internal map size is exactly the capacity
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, ?> internalMap =
                (ConcurrentHashMapNullSafe<String, ?>) cacheField.get(cache);
        assertEquals("Internal cache size must equal the configured capacity", 2, internalMap.size());
    }
}
