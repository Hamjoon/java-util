package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real instance of the strategy (using the default ctor)
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, String> real = new LockingLRUCacheStrategy<>();

        // -----------------------------------------------------------------
        // 2. Replace the internal cache with a fresh ConcurrentHashMapNullSafe
        // -----------------------------------------------------------------
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Object> cacheMap = new ConcurrentHashMapNullSafe<>();
        cacheField.set(real, cacheMap);

        // -----------------------------------------------------------------
        // 3. Create a Node instance that the cache will return.
        //    The Node class is a static inner class of LockingLRUCacheStrategy.
        // -----------------------------------------------------------------
        Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
        Constructor<?> nodeCtor = nodeClass.getDeclaredConstructor(Object.class, Object.class,
                nodeClass, nodeClass);
        nodeCtor.setAccessible(true);
        Object node = nodeCtor.newInstance("key1", "value1", null, null);

        // put the node into the (mocked) cache map
        cacheMap.put("key1", node);

        // -----------------------------------------------------------------
        // 4. Replace the internal lock with a Mockito mock so we can control
        //    its behaviour (tryLock true / false) and verify unlock().
        // -----------------------------------------------------------------
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock mockLock = mock(ReentrantLock.class);
        lockField.set(real, mockLock);

        // -----------------------------------------------------------------
        // 5. Spy the strategy so we can verify that moveToHead(Node) is called
        //    when the lock is successfully acquired.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<String, String> spy = (LockingLRUCacheStrategy<String, String>) Mockito.spy(real);

        // -----------------------------------------------------------------
        // Scenario A: lock.tryLock() returns true → moveToHead should be invoked.
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(true);
        // unlock() does nothing (default mock behaviour is fine)

        String resultA = spy.get("key1");
        assertEquals("value1", resultA);
        // verify that moveToHead was called exactly once with our node
        verify(spy, times(1)).moveToHead(node);
        // verify lock usage
        verify(mockLock, times(1)).tryLock();
        verify(mockLock, times(1)).unlock();

        // -----------------------------------------------------------------
        // Reset interactions for the next scenario.
        // -----------------------------------------------------------------
        reset(spy, mockLock);
        // re‑inject the same node (the cache map still contains it)
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(false);

        // -----------------------------------------------------------------
        // Scenario B: lock.tryLock() returns false → moveToHead must NOT be called.
        // -----------------------------------------------------------------
        String resultB = spy.get("key1");
        assertEquals("value1", resultB);
        verify(spy, never()).moveToHead(any());
        verify(mockLock, times(1)).tryLock();
        verify(mockLock, never()).unlock(); // unlock should not be called when tryLock fails
    }
}
