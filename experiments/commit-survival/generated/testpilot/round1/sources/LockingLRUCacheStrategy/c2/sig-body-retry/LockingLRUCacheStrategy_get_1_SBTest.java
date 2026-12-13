package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a small capacity (the constructor without args exists in the library)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<String, String>();

        // Populate the cache using the public API
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // -----------------------------------------------------------------
        // 1) Normal retrieval – the key is present and the lock is free.
        // -----------------------------------------------------------------
        String v1 = cache.get("key1");
        assertEquals("value1", v1);

        // -----------------------------------------------------------------
        // 2) Retrieval when the internal lock is already held.
        //    The tryLock() call will fail, but the method must still return
        //    the correct value without throwing.
        // -----------------------------------------------------------------
        // Obtain the private lock field via reflection.
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock internalLock = (ReentrantLock) lockField.get(cache);

        // Acquire the lock manually so that tryLock() inside get() will return false.
        internalLock.lock();
        try {
            String v2 = cache.get("key2");
            assertEquals("value2", v2);
        } finally {
            // Always release the lock to avoid dead‑locks for subsequent test steps.
            internalLock.unlock();
        }

        // -----------------------------------------------------------------
        // 3) Retrieval of a missing key – should return null.
        // -----------------------------------------------------------------
        assertNull(cache.get("non‑existent"));
    }
}
