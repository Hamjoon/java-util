package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_SBUTest {

    @Test
    public void testRemove() throws Exception {
        // The LockingLRUCacheStrategy does not provide a no‑arg constructor.
        // It requires a maximum size for the cache; we use a small size that is
        // sufficient for the test scenario.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that removal returns the correct value
        String removed = cache.remove("key1");
        assertEquals("value1", removed);

        // After removal the key should no longer be present
        assertNull(cache.get("key1"));

        // The other entry must still be present
        assertEquals("value2", cache.get("key2"));

        // Removing a non‑existent key should return null
        assertNull(cache.remove("nonexistent"));

        // Use reflection to inspect the internal map size to ensure the node was really removed
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, String> internalMap =
                (ConcurrentHashMapNullSafe<String, String>) cacheField.get(cache);
        assertEquals("Internal map should contain exactly one entry after removal", 1, internalMap.size());
    }
}
