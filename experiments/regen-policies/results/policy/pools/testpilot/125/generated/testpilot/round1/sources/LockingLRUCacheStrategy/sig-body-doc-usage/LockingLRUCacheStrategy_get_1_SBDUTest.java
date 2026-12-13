package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_get_1_SBDUTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a small capacity (capacity is not important for this test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // Insert a known entry using the public API
        cache.put("myKey", "myValue");

        // Replace the internal lock with a Mockito mock so we can control its behaviour
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        // Simulate successful tryLock() and a no‑op unlock()
        when(mockLock.tryLock()).thenReturn(true);
        doNothing().when(mockLock).unlock();
        lockField.set(cache, mockLock);

        // Spy on the cache to be able to verify internal method calls (moveToHead is package‑private)
        LockingLRUCacheStrategy<String, String> spyCache = Mockito.spy(cache);

        // Perform the get operation
        String result = spyCache.get("myKey");

        // Verify the returned value is correct
        assertEquals("myValue", result);

        // Verify that the lock was actually used
        verify(mockLock, times(1)).tryLock();
        verify(mockLock, times(1)).unlock();

        // Verify that the LRU list was updated (moveToHead was called)
        // moveToHead is package‑private, so we can verify it via the spy
        verify(spyCache, times(1)).moveToHead(any());
    }
}
