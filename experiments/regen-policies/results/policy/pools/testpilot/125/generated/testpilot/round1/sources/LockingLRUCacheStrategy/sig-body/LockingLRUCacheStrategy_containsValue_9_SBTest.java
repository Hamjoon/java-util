package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size to trigger eviction.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", null);   // also test handling of a null value

        // Verify that the values we just added are reported as present.
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Verify that a value not present returns false.
        assertFalse("Cache should not contain value 3", cache.containsValue(3));

        // Add another entry to force eviction of the least‑recently‑used entry ("a").
        cache.put("d", 4);

        // After eviction, the value associated with "a" should no longer be present.
        assertFalse("Cache should no longer contain evicted value 1", cache.containsValue(1));

        // The other values should still be present.
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should still contain a null value", cache.containsValue(null));
        assertTrue("Cache should contain newly added value 4", cache.containsValue(4));
    }
}
