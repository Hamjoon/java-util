package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_clear_6_SBTest {

    @Test
    public void testClear() throws Exception {
        // Create a strategy with a small capacity (the exact value is not important for this test)
        LockingLRUCacheStrategy strategy = new LockingLRUCacheStrategy(5);

        // -----------------------------------------------------------------
        // 1. Populate the internal cache directly (bypassing any public API)
        // -----------------------------------------------------------------
        // The cache field is a ConcurrentHashMapNullSafe; we obtain it via reflection.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internalCache =
                (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(strategy);

        // Insert a couple of entries so that the cache is non‑empty before clear().
        internalCache.put("key1", "value1");
        internalCache.put("key2", "value2");
        assertFalse("Pre‑condition: cache should contain entries", internalCache.isEmpty());

        // --------------------------------------------------------------
        // 2. Obtain the head and tail sentinel nodes of the LRU list
        // --------------------------------------------------------------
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

        // --------------------------------------------------------------
        // 3. Invoke the method under test
        // --------------------------------------------------------------
        strategy.clear();

        // --------------------------------------------------------------
        // 4. Verify that the internal cache has been emptied
        // --------------------------------------------------------------
        assertTrue("Cache should be empty after clear()", internalCache.isEmpty());

        // --------------------------------------------------------------
        // 5. Verify that the LRU linked list has been reset to its sentinel state
        //    (head.next == tail && tail.prev == head)
        // --------------------------------------------------------------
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
