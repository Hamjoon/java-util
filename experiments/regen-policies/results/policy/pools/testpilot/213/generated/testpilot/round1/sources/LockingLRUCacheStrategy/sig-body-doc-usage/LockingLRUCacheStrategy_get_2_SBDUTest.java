package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_get_2_SBDUTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real strategy instance (capacity 5 – the exact value is
        //    irrelevant for this test) and replace its internal fields with
        //    test‑friendly objects.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, String> realStrategy = new LockingLRUCacheStrategy<>(5);

        // Replace the internal cache with a fresh ConcurrentHashMapNullSafe
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> testCache = new ConcurrentHashMapNullSafe<>();
        cacheField.set(realStrategy, testCache);

        // Replace the internal lock with a Mockito mock so we can control tryLock()
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        lockField.set(realStrategy, mockLock);

        // Spy the strategy so we can verify internal calls (moveToHead)
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<String, String> strategy = spy(realStrategy);

        // -----------------------------------------------------------------
        // 2. Build a Node instance that the cache expects.
        //    The Node class is a private static inner class of the strategy.
        // -----------------------------------------------------------------
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
        Constructor<?> nodeCtor = nodeClass.getDeclaredConstructor(Object.class, Object.class);
        nodeCtor.setAccessible(true);
        Object node = nodeCtor.newInstance("key1", "value1");

        // Insert the node directly into the cache map.
        testCache.put("key1", node);

        // -----------------------------------------------------------------
        // 3. Scenario A – lock.tryLock() returns true → moveToHead should be called.
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(true);

        String resultA = strategy.get("key1");
        assertEquals("value1", resultA);
        // verify that moveToHead was invoked exactly once with the node we created
        verify(strategy, times(1)).moveToHead(node);
        // reset interactions for the next scenario
        reset(strategy);
        when(mockLock.tryLock()).thenReturn(false);

        // -----------------------------------------------------------------
        // 4. Scenario B – lock.tryLock() returns false → moveToHead must NOT be called.
        // -----------------------------------------------------------------
        String resultB = strategy.get("key1");
        assertEquals("value1", resultB);
        // moveToHead should never be called when the lock cannot be acquired
        verify(strategy, never()).moveToHead(any());

        // -----------------------------------------------------------------
        // 5. Verify that a missing key returns null.
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(true); // lock state irrelevant for missing key
        assertNull(strategy.get("non‑existent"));
    }
}
