package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_10_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size so we can test eviction.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that values that were put are reported as present.
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain value 3", cache.containsValue(3));

        // Verify that a value that was never added is reported as absent.
        assertFalse("Cache should not contain value 99", cache.containsValue(99));

        // Add a fourth entry, causing the least‑recently‑used entry ("one") to be evicted.
        cache.put("four", 4);

        // After eviction, value 1 should no longer be present, but the others should.
        assertFalse("Value 1 should have been evicted", cache.containsValue(1));
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should still contain value 3", cache.containsValue(3));
        assertTrue("Cache should contain newly added value 4", cache.containsValue(4));

        // Test that null values are handled correctly (they should not be considered present
        // unless a null was explicitly stored). The cache does not store nulls, so this must be false.
        assertFalse("Cache should not contain null value", cache.containsValue(null));
    }
}
