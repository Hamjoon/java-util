package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_6_SBTest {

    @Test
    public void testClear() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a strategy with a small capacity (capacity value is irrelevant)
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy strategy = new LockingLRUCacheStrategy(5);

        // -----------------------------------------------------------------
        // 2. Populate the cache using the public API so that the LRU list is
        //    correctly linked (head <-> node <-> tail)
        // -----------------------------------------------------------------
        strategy.put("key1", "value1");
        strategy.put("key2", "value2");

        // Obtain the internal map via reflection only for verification purposes.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalCache =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(strategy);

        // Verify that the cache really contains the entries we added.
        assertFalse("Pre‑condition: cache should contain entries", internalCache.isEmpty());

        // -----------------------------------------------------------------
        // 3. Obtain the head and tail sentinel nodes of the LRU list
        // -----------------------------------------------------------------
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object headNode = headField.get(strategy);
        Object tailNode = tailField.get(strategy);

        // Verify that the list is currently linked (head.next should NOT be tail because we added entries)
        Field nextField = headNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object headNextBefore = nextField.get(headNode);
        assertNotSame("Pre‑condition: head.next should not be tail before clear()", tailNode, headNextBefore);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        strategy.clear();

        // -----------------------------------------------------------------
        // 5. Verify that the internal cache has been emptied
        // -----------------------------------------------------------------
        assertTrue("Cache should be empty after clear()", internalCache.isEmpty());

        // -----------------------------------------------------------------
        // 6. Verify that the LRU linked list has been reset to its sentinel state
        //    (head.next == tail && tail.prev == head)
        // -----------------------------------------------------------------
        // head.next
        Object headNextAfter = nextField.get(headNode);
        // tail.prev
        Field prevField = tailNode.getClass().getDeclaredField("prev");
        prevField.setAccessible(true);
        Object tailPrevAfter = prevField.get(tailNode);

        assertSame("After clear(), head.next must point to tail", tailNode, headNextAfter);
        assertSame("After clear(), tail.prev must point to head", headNode, tailPrevAfter);
    }
}
