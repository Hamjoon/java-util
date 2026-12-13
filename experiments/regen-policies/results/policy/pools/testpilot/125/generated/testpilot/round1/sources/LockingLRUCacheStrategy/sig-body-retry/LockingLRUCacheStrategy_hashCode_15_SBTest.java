package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBTest {

    /**
     * Helper that reproduces the hashCode algorithm used by {@link LockingLRUCacheStrategy}.
     * It walks the cache in the order its iterator provides (which is the order used by
     * {@code LockingLRUCacheStrategy#hashCode()}), and combines the hash codes of the keys
     * and values exactly as the implementation does.
     */
    private static int computeExpectedHashCode(LockingLRUCacheStrategy<String, String> cache) {
        int h = 1;
        for (Map.Entry<String, String> e : cache.entrySet()) {
            String k = e.getKey();
            String v = e.getValue();
            h = 31 * h + (k == null ? 0 : k.hashCode());
            h = 31 * h + (v == null ? 0 : v.hashCode());
        }
        return h;
    }

    @Test
    public void testHashCodeReflectsLruOrder() {
        // Create a cache with a small capacity (the exact value is not important for the test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache – insertion order is key1 then key2
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Expected hashCode calculated using the same algorithm the cache uses.
        int expected = computeExpectedHashCode(cache);
        assertEquals("Hash code should reflect the cache's current LRU order (initial state)",
                expected, cache.hashCode());

        // Access key2 – this moves the node to the front of the LRU list,
        // changing the iteration order to key2 then key1
        cache.get("key2");

        // Re‑calculate the expected hash code for the new order
        int expectedAfterAccess = computeExpectedHashCode(cache);
        assertEquals("Hash code should reflect LRU order after an access",
                expectedAfterAccess, cache.hashCode());

        // Verify that repeated calls without mutation return the same value
        int firstCall = cache.hashCode();
        int secondCall = cache.hashCode();
        assertEquals("Hash code must be stable when the cache is unchanged",
                firstCall, secondCall);
    }
}
