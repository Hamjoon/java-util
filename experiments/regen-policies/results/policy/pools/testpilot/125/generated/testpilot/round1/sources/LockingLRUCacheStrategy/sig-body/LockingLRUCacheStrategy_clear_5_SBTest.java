package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_5_SBTest {

    @Test
    public void testClear() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a strategy with a modest capacity.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(10);

        // -----------------------------------------------------------------
        // 2. Populate the internal cache map directly (the public API is not
        //    needed for this unit‑test).  Verify the map is non‑empty.
        // -----------------------------------------------------------------
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> cacheMap = (Map<Object, Object>) cacheField.get(strategy);
        cacheMap.put("one", 1);
        cacheMap.put("two", 2);
        assertEquals("pre‑condition: cache should contain two entries", 2, cacheMap.size());

        // -----------------------------------------------------------------
        // 3. Corrupt the linked‑list pointers (head.next and tail.prev) so that
        //    they are *not* in their default state.  This lets us verify that
        //    clear() restores the proper relationships.
        // -----------------------------------------------------------------
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(strategy);
        Object tail = tailField.get(strategy);

        // Find the private inner class that represents a node.
        Class<?> nodeClass = null;
        for (Class<?> c : LockingLRUCacheStrategy.class.getDeclaredClasses()) {
            if ("Node".equals(c.getSimpleName())) {
                nodeClass = c;
                break;
            }
        }
        assertNotNull("Node inner class must exist", nodeClass);

        // Create a dummy node instance.
        Constructor<?> nodeCtor = nodeClass.getDeclaredConstructor();
        nodeCtor.setAccessible(true);
        Object dummyNode = nodeCtor.newInstance();

        // head.next = dummyNode
        Field nextField = nodeClass.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(head, dummyNode);

        // tail.prev = dummyNode
        Field prevField = nodeClass.getDeclaredField("prev");
        prevField.setAccessible(true);
        prevField.set(tail, dummyNode);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        strategy.clear();

        // -----------------------------------------------------------------
        // 5. Verify that the internal cache map is empty.
        // -----------------------------------------------------------------
        assertTrue("Cache map should be empty after clear()", cacheMap.isEmpty());

        // -----------------------------------------------------------------
        // 6. Verify that the linked‑list pointers have been restored to the
        //    default state (head.next == tail && tail.prev == head).
        // -----------------------------------------------------------------
        Object headNext = nextField.get(head);
        Object tailPrev = prevField.get(tail);
        assertSame("head.next must point to tail after clear()", tail, headNext);
        assertSame("tail.prev must point to head after clear()", head, tailPrev);

        // -----------------------------------------------------------------
        // 7. Verify that the lock is not held after the method returns.
        // -----------------------------------------------------------------
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(strategy);
        assertFalse("Lock must be released after clear()", lock.isLocked());
    }
}
