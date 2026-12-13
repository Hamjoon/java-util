package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_SBDUTest {

    @Test
    public void testRemove() throws Exception {
        // create a cache with a small capacity (capacity is not relevant for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // sanity check that the entries are present
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // ---- remove an existing key -------------------------------------------------
        Integer removed = cache.remove("b");

        // the method must return the previous value
        assertEquals(Integer.valueOf(2), removed);
        // the key must no longer be retrievable via the public API
        assertNull(cache.get("b"));

        // ---- internal state verification -------------------------------------------
        // 1. the underlying map must no longer contain the key
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) cacheField.get(cache);
        assertFalse("internal map should not contain the removed key", internalMap.containsKey("b"));

        // 2. the lock must be released after the operation
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(cache);
        assertFalse("lock must be unlocked after remove()", lock.isLocked());

        // ---- remove a non‑existent key -----------------------------------------------
        Integer missing = cache.remove("nonexistent");
        assertNull("removing a missing key should return null", missing);
        // ensure the cache still contains the other entries
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
        // internal map must still contain the remaining keys
        assertTrue(internalMap.containsKey("a"));
        assertTrue(internalMap.containsKey("c"));
    }
}
