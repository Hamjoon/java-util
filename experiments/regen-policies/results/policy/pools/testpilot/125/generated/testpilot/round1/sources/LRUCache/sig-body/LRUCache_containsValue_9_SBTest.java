package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size so we can test eviction.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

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

        // The evicted value should no longer be reported as present.
        assertFalse("Cache should no longer contain evicted value 1", cache.containsValue(1));

        // The remaining values should still be reported as present.
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should still contain value 3", cache.containsValue(3));
        assertTrue("Cache should contain newly added value 4", cache.containsValue(4));
    }
}
