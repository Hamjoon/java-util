package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SBTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache strategy with a small capacity.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(3);

        // Populate the cache.
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify that the entries are present.
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Invoke clear().
        cache.clear();

        // After clear, all look‑ups must return null.
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Verify that the internal map is empty via reflection.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalMap =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(cache);
        assertEquals("Internal map should be empty after clear()", 0, internalMap.size());

        // Verify that the linked‑list pointers have been reset (head.next == tail && tail.prev == head).
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(cache);
        Object tail = tailField.get(cache);

        // head.next should be tail
        Field headNextField = head.getClass().getDeclaredField("next");
        headNextField.setAccessible(true);
        Object headNext = headNextField.get(head);
        assertSame("head.next should point to tail after clear()", tail, headNext);

        // tail.prev should be head
        Field tailPrevField = tail.getClass().getDeclaredField("prev");
        tailPrevField.setAccessible(true);
        Object tailPrev = tailPrevField.get(tail);
        assertSame("tail.prev should point to head after clear()", head, tailPrev);
    }
}
