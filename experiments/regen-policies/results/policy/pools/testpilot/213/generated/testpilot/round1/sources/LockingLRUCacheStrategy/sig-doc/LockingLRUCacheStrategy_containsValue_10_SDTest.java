package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_10_SDTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size to trigger eviction.
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries.
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        // Both values should be reported as present.
        assertTrue("Cache should contain value 'v1' after insertion", cache.containsValue("v1"));
        assertTrue("Cache should contain value 'v2' after insertion", cache.containsValue("v2"));
        assertFalse("Cache should not contain a value that was never added", cache.containsValue("v3"));

        // Add a third entry, causing the least‑recently‑used entry ("k1"/"v1") to be evicted.
        cache.put("k3", "v3");

        // Verify that the evicted value is no longer reported.
        assertFalse("Cache should no longer contain evicted value 'v1'", cache.containsValue("v1"));
        // The remaining values should still be reported as present.
        assertTrue("Cache should still contain value 'v2'", cache.containsValue("v2"));
        assertTrue("Cache should contain newly added value 'v3'", cache.containsValue("v3"));
    }
}
