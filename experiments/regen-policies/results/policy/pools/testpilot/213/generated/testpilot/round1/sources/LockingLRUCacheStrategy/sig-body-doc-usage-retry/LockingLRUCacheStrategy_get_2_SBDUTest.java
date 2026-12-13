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

        // Spy the strategy so we can verify internal calls (if needed)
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

        // The Node has private fields 'prev' and 'next'.  Initialise them to a
        // sentinel value so we can detect whether moveToHead() mutates them.
        Field prevField = nodeClass.getDeclaredField("prev");
        Field nextField = nodeClass.getDeclaredField("next");
        prevField.setAccessible(true);
        nextField.setAccessible(true);
        Object sentinelPrev = new Object();   // any distinct object
        prevField.set(node, sentinelPrev);
        nextField.set(node, null);

        // Insert the node directly into the cache map.
        testCache.put("key1", node);

        // -----------------------------------------------------------------
        // 3. Scenario A – lock.tryLock() returns true → node should be moved
        //    to the head of the LRU list (its 'prev' becomes null).
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(true);

        String resultA = strategy.get("key1");
        assertEquals("value1", resultA);

        // Verify that the node was promoted to the head (prev == null)
        assertNull("Node should have been moved to head (prev == null)", prevField.get(node));

        // -----------------------------------------------------------------
        // 4. Scenario B – lock.tryLock() returns false → node must NOT be moved.
        // -----------------------------------------------------------------
        // Reset the sentinel so we can detect a change.
        prevField.set(node, sentinelPrev);
        when(mockLock.tryLock()).thenReturn(false);

        String resultB = strategy.get("key1");
        assertEquals("value1", resultB);

        // Verify that the node's prev field is still the sentinel (i.e., not moved)
        assertSame("Node should NOT have been moved when lock not acquired",
                sentinelPrev, prevField.get(node));

        // -----------------------------------------------------------------
        // 5. Verify that a missing key returns null.
        // -----------------------------------------------------------------
        when(mockLock.tryLock()).thenReturn(true); // lock state irrelevant for missing key
        assertNull(strategy.get("non-existent"));
    }
}
