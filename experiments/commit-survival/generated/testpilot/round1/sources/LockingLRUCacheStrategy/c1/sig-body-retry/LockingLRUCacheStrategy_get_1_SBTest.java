package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a spy of the strategy that calls real methods.
        //    We use CALLS_REAL_METHODS because the class does not have a
        //    no‑arg constructor.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<String, String> spy =
                mock(LockingLRUCacheStrategy.class, CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 2. Replace the internal cache with a fresh ConcurrentHashMapNullSafe.
        // -----------------------------------------------------------------
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Object> cacheMap = new ConcurrentHashMapNullSafe<>();
        cacheField.set(spy, cacheMap);

        // -----------------------------------------------------------------
        // 3. Create a Node instance that the cache will return.
        //    The Node class is a static inner class of LockingLRUCacheStrategy.
        // -----------------------------------------------------------------
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
        // constructor: Node(K key, V value, Node<K,V> prev, Node<K,V> next)
        var nodeCtor = nodeClass.getDeclaredConstructor(Object.class, Object.class,
                nodeClass, nodeClass);
        nodeCtor.setAccessible(true);
        Object node = nodeCtor.newInstance("key1", "value1", null, null);

        // put the node into the cache map
        cacheMap.put("key1", node);

        // -----------------------------------------------------------------
        // 4. Replace the internal lock with a Mockito mock so we can control
        //    its behaviour (tryLock true / false) and verify unlock().
        // -----------------------------------------------------------------
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        lockField.set(spy, mockLock);

        // -----------------------------------------------------------------
        // Scenario A: lock.tryLock() returns true → the entry is returned
        //               and the lock is released.
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(true);

        String resultA = spy.get("key1");
        assertEquals("value1", resultA);

        // verify lock usage
        verify(mockLock, times(1)).tryLock();
        verify(mockLock, times(1)).unlock();

        // -----------------------------------------------------------------
        // Reset the mock for the next scenario.
        // -----------------------------------------------------------------
        reset(mockLock);
        when(mockLock.tryLock()).thenReturn(false);

        // -----------------------------------------------------------------
        // Scenario B: lock.tryLock() returns false → the entry is still
        //               returned but unlock() must not be called.
        // -----------------------------------------------------------------
        String resultB = spy.get("key1");
        assertEquals("value1", resultB);

        verify(mockLock, times(1)).tryLock();
        verify(mockLock, never()).unlock(); // unlock should not be called when tryLock fails
    }
}
