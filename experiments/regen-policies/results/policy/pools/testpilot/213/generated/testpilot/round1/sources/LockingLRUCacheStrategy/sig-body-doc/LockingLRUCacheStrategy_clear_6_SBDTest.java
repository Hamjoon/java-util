package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_6_SBDTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache with a small capacity and add a few entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify that the entries are present before clear.
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Invoke the method under test.
        cache.clear();

        // After clear, all look‑ups must return null.
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Verify that the internal map is empty via reflection.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, String> internalMap =
                (ConcurrentHashMapNullSafe<String, String>) cacheField.get(cache);
        assertEquals(0, internalMap.size());

        // Verify that the doubly‑linked list has been reset (head.next == tail && tail.prev == head).
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object headNode = headField.get(cache);
        Object tailNode = tailField.get(cache);

        // The node class has 'next' and 'prev' fields.
        Field nextField = headNode.getClass().getDeclaredField("next");
        Field prevField = tailNode.getClass().getDeclaredField("prev");
        nextField.setAccessible(true);
        prevField.setAccessible(true);
        Object headNext = nextField.get(headNode);
        Object tailPrev = prevField.get(tailNode);

        assertSame("After clear, head.next should be tail", tailNode, headNext);
        assertSame("After clear, tail.prev should be head", headNode, tailPrev);
    }
}
