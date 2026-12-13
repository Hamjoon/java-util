package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_get_1_SBDTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a cache instance (capacity 2 – any positive number works)
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> realCache = new LockingLRUCacheStrategy<>(2);

        // -----------------------------------------------------------------
        // 2. Insert a known entry using the public API (put)
        // -----------------------------------------------------------------
        realCache.put("key1", 42);

        // -----------------------------------------------------------------
        // 3. Replace the internal lock with a mock that *does* acquire the lock
        // -----------------------------------------------------------------
        Lock lockThatSucceeds = mock(Lock.class);
        when(lockThatSucceeds.tryLock()).thenReturn(true);
        // unlock() is a void method – we just let it do nothing
        doNothing().when(lockThatSucceeds).unlock();

        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(realCache, lockThatSucceeds);

        // -----------------------------------------------------------------
        // 4. Spy the cache so we can verify that moveToHead(Node) is invoked
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<String, Integer> spyCache = (LockingLRUCacheStrategy<String, Integer>) Mockito.spy(realCache);

        // -----------------------------------------------------------------
        // 5. Call get() – it should return the stored value and try to move the node
        // -----------------------------------------------------------------
        Integer result = spyCache.get("key1");
        assertEquals("Cache should return the value associated with the key", Integer.valueOf(42), result);

        // Verify that the lock was actually tried and released
        verify(lockThatSucceeds, times(1)).tryLock();
        verify(lockThatSucceeds, times(1)).unlock();

        // Verify that moveToHead was called (the method is protected in the real class)
        verify(spyCache, times(1)).moveToHead(any());

        // -----------------------------------------------------------------
        // 6. Now replace the lock with a mock that *fails* to acquire the lock
        // -----------------------------------------------------------------
        Lock lockThatFails = mock(Lock.class);
        when(lockThatFails.tryLock()).thenReturn(false);
        // unlock() must never be called when tryLock() returns false
        lockField.set(spyCache, lockThatFails);

        // -----------------------------------------------------------------
        // 7. Call get() again – it should still return the correct value but NOT move the node
        // -----------------------------------------------------------------
        Integer secondResult = spyCache.get("key1");
        assertEquals("Cache should still return the correct value when lock is not acquired", Integer.valueOf(42), secondResult);

        // Verify that tryLock was called again, but unlock was NOT called this time
        verify(lockThatFails, times(1)).tryLock();
        verify(lockThatFails, never()).unlock();

        // moveToHead should NOT be invoked a second time because the lock wasn't obtained
        verify(spyCache, times(1)).moveToHead(any()); // still only the first invocation
    }
}
