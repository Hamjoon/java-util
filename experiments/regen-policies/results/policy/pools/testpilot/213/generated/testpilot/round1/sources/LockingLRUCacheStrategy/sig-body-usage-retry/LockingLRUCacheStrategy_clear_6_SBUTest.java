package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_6_SBUTest {

    @Test
    public void testClear() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create an instance of the strategy (try the (int) ctor first,
        //    otherwise fall back to a no‑arg ctor).
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<Object, Object> strategy;
        try {
            Constructor<?> ctor = LockingLRUCacheStrategy.class.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            LockingLRUCacheStrategy<Object, Object> s =
                    (LockingLRUCacheStrategy<Object, Object>) ctor.newInstance(5);
            strategy = s;
        } catch (NoSuchMethodException e) {
            // If there is no int‑arg constructor, use the no‑arg constructor.
            strategy = new LockingLRUCacheStrategy<Object, Object>();
        }

        // -----------------------------------------------------------------
        // 2. Reach into the private fields: cache, head and tail.
        // -----------------------------------------------------------------
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> cache =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(strategy);

        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(strategy);

        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        Object tail = tailField.get(strategy);

        // -----------------------------------------------------------------
        // 3. Populate the cache with a couple of entries so that clear()
        //    has observable work to do.
        // -----------------------------------------------------------------
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals(2, cache.size());

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        strategy.clear();

        // -----------------------------------------------------------------
        // 5. Verify that the internal map is empty.
        // -----------------------------------------------------------------
        assertTrue("Cache should be empty after clear()", cache.isEmpty());

        // -----------------------------------------------------------------
        // 6. Verify that the doubly‑linked list has been reset:
        //    head.next == tail  &&  tail.prev == head
        // -----------------------------------------------------------------
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object headNext = nextField.get(head);
        assertSame("head.next should point to tail after clear()", tail, headNext);

        Field prevField = tail.getClass().getDeclaredField("prev");
        prevField.setAccessible(true);
        Object tailPrev = prevField.get(tail);
        assertSame("tail.prev should point to head after clear()", head, tailPrev);
    }
}
