package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size to also test eviction behaviour.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        cache.put("first",  1);
        cache.put("second", 2);

        // Verify that values that are present are reported correctly.
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));

        // Insert a null value and verify that null is handled correctly.
        cache.put("nullValue", null);
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // At this point the cache size limit (2) forces an eviction.
        // The least‑recently‑used entry ("first") should have been evicted.
        assertFalse("Cache should no longer contain evicted value 1", cache.containsValue(1));
        // The remaining values should still be present.
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should still contain null value", cache.containsValue(null));

        // Verify that a value never added is reported as absent.
        assertFalse("Cache should not contain value 99", cache.containsValue(99));
    }
}
