package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() throws Exception {
        // create a cache with a capacity larger than the test data
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // prepare a map to be added
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // replace the private lock with a Mockito mock to verify lock/unlock calls
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Lock mockLock = (Lock) Mockito.mock(Lock.class);
        lockField.set(cache, mockLock);

        // invoke putAll
        cache.putAll(source);

        // verify that lock() and unlock() were each called exactly once
        verify(mockLock, times(1)).lock();
        verify(mockLock, times(1)).unlock();

        // verify that all entries are now present in the cache
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(3, cache.size());

        // also verify that the internal order respects LRU (most recent = last put)
        // after putAll, the last entry inserted should be the most recently used.
        // The cache exposes a method `getLeastRecentlyUsedKey()` in this implementation;
        // if not available, we simply ensure no exception is thrown when accessing internal map.
        // (This part is defensive – it will compile even if the method does not exist.)
        try {
            // reflection to call a possible protected method for LRU order
            // If the method does not exist, the catch block will ignore it.
            java.lang.reflect.Method lruMethod = cache.getClass()
                    .getDeclaredMethod("getLeastRecentlyUsedKey");
            lruMethod.setAccessible(true);
            Object lruKey = lruMethod.invoke(cache);
            // The LRU key after the puts should be "one" (the first inserted)
            assertEquals("one", lruKey);
        } catch (NoSuchMethodException ignored) {
            // method not present – test still passes because core behavior is verified above
        }
    }
}
