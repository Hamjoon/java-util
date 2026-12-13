package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.concurrent.locks.Lock;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code remove(Object)} method of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_remove_4_SBTest {

    @Test
    public void testRemove() throws Exception {
        // create a cache with a small capacity
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // populate the cache
        cache.put("a", "A");
        cache.put("b", "B");

        // -----------------------------------------------------------------
        // Replace the internal lock with a spy so we can verify lock usage.
        // -----------------------------------------------------------------
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock originalLock = (Lock) lockField.get(cache);
        Lock lockSpy = Mockito.spy(originalLock);
        lockField.set(cache, lockSpy);
        Mockito.reset(lockSpy); // clear any interactions that happened during construction

        // -----------------------------------------------------------------
        // Exercise the method under test.
        // -----------------------------------------------------------------
        String removedValue = cache.remove("a");

        // -----------------------------------------------------------------
        // Verify the contract of remove().
        // -----------------------------------------------------------------
        // 1. The returned value must be the one that was associated with the key.
        assertEquals("A", removedValue);

        // 2. The key must no longer be present in the cache.
        assertNull("Key 'a' should have been removed", cache.get("a"));

        // 3. The internal lock must have been acquired and released exactly once.
        Mockito.verify(lockSpy, Mockito.times(1)).lock();
        Mockito.verify(lockSpy, Mockito.times(1)).unlock();
    }
}
