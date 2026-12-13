package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code get(Object)} method of {@link LockingLRUCacheStrategy}.
 * The test covers:
 * <ul>
 *   <li>Returning the stored value when the key exists.</li>
 *   <li>Moving the accessed node to the head of the LRU list.</li>
 *   <li>Returning {@code null} when the key is not present.</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a cache strategy instance (capacity 2 is arbitrary).
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(2);

        // -----------------------------------------------------------------
        // 2. Populate the cache using the public API so that internal links
        //    (head/tail/prev/next) are correctly established.
        // -----------------------------------------------------------------
        strategy.put("key1", 42);   // becomes head
        strategy.put("key2", 84);   // becomes new head, key1 is now tail

        // -----------------------------------------------------------------
        // 3. Access the second key – this should move its node to the head.
        // -----------------------------------------------------------------
        Integer result = strategy.get("key2");
        assertEquals(Integer.valueOf(84), result);

        // -----------------------------------------------------------------
        // 4. Verify that the accessed node is now the head of the LRU list.
        // -----------------------------------------------------------------
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(strategy);
        assertNotNull("Head node must not be null after get()", headNode);

        // The Node class is a private static inner class; obtain its 'key' field.
        Class<?> nodeClass = headNode.getClass();
        Field keyField = nodeClass.getDeclaredField("key");
        keyField.setAccessible(true);
        String headKey = (String) keyField.get(headNode);
        assertEquals("The accessed node should be moved to the head of the list", "key2", headKey);

        // -----------------------------------------------------------------
        // 5. Call get() for a missing key and verify that null is returned.
        // -----------------------------------------------------------------
        assertNull("Missing keys must return null", strategy.get("non‑existent"));
    }
}
