package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SBDTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache with a small capacity
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify entries are present before clear
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Clear the cache
        cache.clear();

        // After clear, all look‑ups must return null
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Verify internal linked‑list has been reset (head.next == tail && tail.prev == head)
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(cache);

        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        Object tail = tailField.get(cache);

        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object headNext = nextField.get(head);

        Field prevField = tail.getClass().getDeclaredField("prev");
        prevField.setAccessible(true);
        Object tailPrev = prevField.get(tail);

        assertSame("head.next should point to tail after clear", tail, headNext);
        assertSame("tail.prev should point to head after clear", head, tailPrev);
    }
}
