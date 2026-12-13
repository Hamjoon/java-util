package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SBDUTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache strategy instance and populate it with a couple of entries.
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>();
        strategy.put("one", 1);
        strategy.put("two", 2);

        // Verify that the cache reports the expected size before clearing.
        assertEquals("Cache should contain two entries before clear()", 2, strategy.size());

        // Invoke the method under test.
        strategy.clear();

        // 1. The public size() method must now report zero.
        assertEquals("Cache should be empty after clear()", 0, strategy.size());

        // 2. The internal map (field named 'cache') must be empty.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(strategy);
        // The internal cache is a ConcurrentHashMapNullSafe; it implements java.util.Map.
        @SuppressWarnings("unchecked")
        java.util.Map<?, ?> map = (java.util.Map<?, ?>) internalCache;
        assertTrue("Internal map should be empty after clear()", map.isEmpty());

        // 3. The doubly‑linked list used for LRU ordering must be reset:
        //    head.next == tail  and  tail.prev == head.
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(strategy);
        Object tail = tailField.get(strategy);

        // The node class is a private inner class; it has 'next' and 'prev' fields.
        Field nextField = head.getClass().getDeclaredField("next");
        Field prevField = tail.getClass().getDeclaredField("prev");
        nextField.setAccessible(true);
        prevField.setAccessible(true);
        Object headNext = nextField.get(head);
        Object tailPrev = prevField.get(tail);

        assertSame("head.next should point to tail after clear()", tail, headNext);
        assertSame("tail.prev should point to head after clear()", head, tailPrev);
    }
}
