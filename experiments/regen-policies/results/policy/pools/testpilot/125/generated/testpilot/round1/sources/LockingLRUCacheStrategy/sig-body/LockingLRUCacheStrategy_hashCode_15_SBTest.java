package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBTest {

    @Test
    public void testHashCode() {
        // Create a cache with a small capacity (the exact value is not important for the test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache – insertion order is key1 then key2
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Expected hashCode calculated exactly as the implementation does:
        // start with 1, then for each node (key, value) in insertion order:
        int expected = 1;
        expected = 31 * expected + "key1".hashCode();
        expected = 31 * expected + "value1".hashCode();
        expected = 31 * expected + "key2".hashCode();
        expected = 31 * expected + "value2".hashCode();

        assertEquals("Hash code should reflect insertion order", expected, cache.hashCode());

        // Access key2 – this moves the node to the front of the LRU list,
        // changing the iteration order to key2 then key1
        cache.get("key2");

        // Re‑calculate the expected hash code for the new order
        int expectedAfterAccess = 1;
        expectedAfterAccess = 31 * expectedAfterAccess + "key2".hashCode();
        expectedAfterAccess = 31 * expectedAfterAccess + "value2".hashCode();
        expectedAfterAccess = 31 * expectedAfterAccess + "key1".hashCode();
        expectedAfterAccess = 31 * expectedAfterAccess + "value1".hashCode();

        assertEquals("Hash code should reflect LRU order after access", expectedAfterAccess, cache.hashCode());

        // Verify that repeated calls without mutation return the same value
        int firstCall = cache.hashCode();
        int secondCall = cache.hashCode();
        assertEquals("Hash code must be stable when the cache is unchanged", firstCall, secondCall);
    }
}
