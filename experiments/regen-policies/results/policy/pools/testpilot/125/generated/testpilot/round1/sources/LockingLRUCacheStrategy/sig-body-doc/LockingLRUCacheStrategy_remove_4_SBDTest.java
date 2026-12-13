package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests for {@link LockingLRUCacheStrategy#remove(Object)}.
 */
public class LockingLRUCacheStrategy_remove_4_SBDTest {

    @Test
    public void testRemove() throws Exception {
        // Create a cache with a generous capacity and add a single entry.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);
        cache.put("key1", 123);
        cache.put("key2", 456);

        // Verify that the entry is present before removal.
        assertEquals(Integer.valueOf(123), cache.get("key1"));
        assertEquals(Integer.valueOf(456), cache.get("key2"));

        // Replace the internal lock with a Mockito mock so we can verify lock usage.
        ReentrantLock mockLock = Mockito.mock(ReentrantLock.class);
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(cache, mockLock);

        // Remove an existing key and check the returned value.
        Integer removedValue = cache.remove("key1");
        assertEquals(Integer.valueOf(123), removedValue);

        // The key must no longer be present in the cache.
        assertNull(cache.get("key1"));
        // Other entries must remain untouched.
        assertEquals(Integer.valueOf(456), cache.get("key2"));

        // Verify that the lock was correctly acquired and released exactly once.
        Mockito.verify(mockLock, Mockito.times(1)).lock();
        Mockito.verify(mockLock, Mockito.times(1)).unlock();

        // Removing a non‑existent key should return null and not affect the cache.
        Integer missingRemoval = cache.remove("nonexistent");
        assertNull(missingRemoval);
        assertEquals(Integer.valueOf(456), cache.get("key2"));
    }
}
