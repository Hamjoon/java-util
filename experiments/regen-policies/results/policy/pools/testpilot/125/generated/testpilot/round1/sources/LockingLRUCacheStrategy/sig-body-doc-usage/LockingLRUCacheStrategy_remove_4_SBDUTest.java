package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_SBDUTest {

    @Test
    public void testRemove() throws Exception {
        // Create a cache with a generous capacity
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the values are present before removal
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Remove an existing key and verify the returned value
        String removed = cache.remove("key1");
        assertEquals("value1", removed);

        // The key should no longer be present
        assertNull(cache.get("key1"));

        // Removing a non‑existent key should return null
        assertNull(cache.remove("nonexistent"));

        // ---- Internal state verification via reflection ----
        // 1. The internal map should no longer contain the removed key
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, ?> internalMap = (ConcurrentHashMapNullSafe<String, ?>) cacheField.get(cache);
        assertFalse("Internal map should not contain the removed key", internalMap.containsKey("key1"));
        assertTrue("Internal map should still contain the other key", internalMap.containsKey("key2"));

        // 2. The lock must be released after the operation
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(cache);
        assertFalse("Lock should be released after remove()", lock.isLocked());
    }
}
