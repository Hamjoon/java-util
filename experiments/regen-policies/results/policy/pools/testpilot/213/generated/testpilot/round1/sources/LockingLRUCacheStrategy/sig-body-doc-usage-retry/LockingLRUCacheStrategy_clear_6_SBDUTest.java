package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LockingLRUCacheStrategy_clear_6_SBDUTest {

    @Test
    public void testClear() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a cache strategy instance and inject a mock Lock.
        // -----------------------------------------------------------------
        // LockingLRUCacheStrategy does not have a no‑arg constructor – it requires
        // an initial capacity (the exact value is not important for this test).
        LockingLRUCacheStrategy<Integer, String> strategy = new LockingLRUCacheStrategy<>(10);

        // The lock field is private; replace it with a Mockito mock so we can verify
        // that lock() and unlock() are each called exactly once.
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Lock mockLock = mock(Lock.class);
        lockField.set(strategy, mockLock);

        // -----------------------------------------------------------------
        // 2. Populate the cache with a couple of entries.
        // -----------------------------------------------------------------
        strategy.put(1, "one");
        strategy.put(2, "two");

        // Verify that the internal cache map actually contains the entries.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Integer, String> internalMap =
                (ConcurrentHashMapNullSafe<Integer, String>) cacheField.get(strategy);
        assertEquals("Pre‑condition: cache should contain 2 entries", 2, internalMap.size());

        // -----------------------------------------------------------------
        // 3. Capture the head and tail nodes before clearing – they are
        //    private inner‑class objects, but we only need to compare references.
        // -----------------------------------------------------------------
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object headNode = headField.get(strategy);
        Object tailNode = tailField.get(strategy);

        // -----------------------------------------------------------------
        // 4. Invoke clear().
        // -----------------------------------------------------------------
        strategy.clear();

        // -----------------------------------------------------------------
        // 5. Verify that the lock was used correctly.
        // -----------------------------------------------------------------
        InOrder inOrder = inOrder(mockLock);
        inOrder.verify(mockLock).lock();
        inOrder.verify(mockLock).unlock();
        verifyNoMoreInteractions(mockLock);

        // -----------------------------------------------------------------
        // 6. Verify that the internal map is now empty.
        // -----------------------------------------------------------------
        assertEquals("Cache should be empty after clear()", 0, internalMap.size());

        // -----------------------------------------------------------------
        // 7. Verify that the doubly‑linked list has been reset:
        //    head.next == tail && tail.prev == head
        // -----------------------------------------------------------------
        Field headNextField = headNode.getClass().getDeclaredField("next");
        Field tailPrevField = tailNode.getClass().getDeclaredField("prev");
        headNextField.setAccessible(true);
        tailPrevField.setAccessible(true);
        Object headNext = headNextField.get(headNode);
        Object tailPrev = tailPrevField.get(tailNode);

        assertSame("After clear, head.next should point to tail", tailNode, headNext);
        assertSame("After clear, tail.prev should point to head", headNode, tailPrev);
    }
}
