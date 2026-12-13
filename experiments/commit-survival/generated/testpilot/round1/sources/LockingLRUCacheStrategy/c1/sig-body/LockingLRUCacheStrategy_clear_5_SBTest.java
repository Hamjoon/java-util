package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SBTest {

    @Test
    public void testClear() throws Exception {
        // create a cache strategy with a small capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(4);

        // populate the cache
        strategy.put("one", 1);
        strategy.put("two", 2);
        strategy.put("three", 3);

        // -----------------------------------------------------------------
        // Verify that the internal map is not empty before clear()
        // -----------------------------------------------------------------
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) cacheField.get(strategy);
        assertFalse("Cache should contain entries before clear()", internalMap.isEmpty());

        // -----------------------------------------------------------------
        // Invoke clear()
        // -----------------------------------------------------------------
        strategy.clear();

        // -----------------------------------------------------------------
        // After clear() the internal map must be empty
        // -----------------------------------------------------------------
        assertTrue("Cache should be empty after clear()", internalMap.isEmpty());

        // -----------------------------------------------------------------
        // Verify that the doubly‑linked list used for LRU ordering has been
        // reset to its initial state: head.next == tail && tail.prev == head
        // -----------------------------------------------------------------
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object headNode = headField.get(strategy);
        Object tailNode = tailField.get(strategy);

        // The node type is a private inner class; we access its 'next' and 'prev' fields via reflection
        Class<?> nodeClass = headNode.getClass();

        Field nextField = nodeClass.getDeclaredField("next");
        Field prevField = nodeClass.getDeclaredField("prev");
        nextField.setAccessible(true);
        prevField.setAccessible(true);

        Object headNext = nextField.get(headNode);
        Object tailPrev = prevField.get(tailNode);

        assertSame("After clear() head.next must point to tail", tailNode, headNext);
        assertSame("After clear() tail.prev must point to head", headNode, tailPrev);
    }
}
