package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_SDTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small capacity to test eviction as well.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // The cache should contain the values we just added.
        assertTrue("Cache should contain value1", cache.containsValue("value1"));
        assertTrue("Cache should contain value2", cache.containsValue("value2"));

        // A value that was never added must not be reported as present.
        assertFalse("Cache should not contain value3", cache.containsValue("value3"));

        // Insert a third entry, causing the least‑recently‑used entry (key1) to be evicted.
        cache.put("key3", null);

        // After eviction, value1 should no longer be present.
        assertFalse("Evicted value1 should no longer be present", cache.containsValue("value1"));

        // value2 should still be present because it is now the most‑recently‑used entry.
        assertTrue("value2 should still be present", cache.containsValue("value2"));

        // The cache should correctly report the presence of a null value.
        assertTrue("Cache should contain null value", cache.containsValue(null));
    }
}
