package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SBUTest {

    @Test
    public void testClear() throws Exception {
        // create a cache strategy (the constructor requires an initial capacity)
        // using a modest capacity – the exact value is not important for the test
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(16);

        // put a couple of entries so the internal structures are populated
        strategy.put("one", 1);
        strategy.put("two", 2);

        // ---- pre‑clear assertions -------------------------------------------------
        // the internal map must contain the two entries
        ConcurrentHashMapNullSafe<?, ?> internalMap = (ConcurrentHashMapNullSafe<?, ?>) getPrivateField(strategy, "cache");
        assertEquals("Cache should contain two entries before clear()", 2, internalMap.size());

        // the doubly‑linked list must have at least one node between head and tail
        Object head = getPrivateField(strategy, "head");
        Object tail = getPrivateField(strategy, "tail");
        Object headNext = getPrivateField(head, "next");
        assertNotSame("head.next should not be tail before clear()", tail, headNext);
        Object tailPrev = getPrivateField(tail, "prev");
        assertNotSame("tail.prev should not be head before clear()", head, tailPrev);

        // ---- invoke clear ---------------------------------------------------------
        strategy.clear();

        // ---- post‑clear assertions ------------------------------------------------
        // the internal map must be empty
        assertEquals("Cache should be empty after clear()", 0, internalMap.size());

        // the linked list must be reset: head.next == tail and tail.prev == head
        Object headNextAfter = getPrivateField(head, "next");
        Object tailPrevAfter = getPrivateField(tail, "prev");
        assertSame("head.next should be tail after clear()", tail, headNextAfter);
        assertSame("tail.prev should be head after clear()", head, tailPrevAfter);
    }

    /**
     * Utility that uses reflection to read a private field value.
     *
     * @param target the object (or Class for static fields) containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Class<?> clazz = (target instanceof Class) ? (Class<?>) target : target.getClass();
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
