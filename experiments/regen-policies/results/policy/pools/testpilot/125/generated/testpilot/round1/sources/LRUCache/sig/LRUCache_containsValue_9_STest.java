package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small capacity so we can test eviction.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);

        // Verify that values that were put are reported as present.
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));

        // Verify that a value that was never added is reported as absent.
        assertFalse("Cache should not contain value 3", cache.containsValue(3));

        // Add a third entry – this should evict the least‑recently‑used entry ("one").
        cache.put("three", 3);

        // The evicted value must no longer be reported.
        assertFalse("Value 1 should have been evicted", cache.containsValue(1));
        // The remaining values must still be reported.
        assertTrue("Cache should still contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain newly added value 3", cache.containsValue(3));

        // Test handling of null values.
        cache.put("nullKey", null);
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Remove the null entry and verify it is no longer reported.
        cache.remove("nullKey");
        assertFalse("Cache should no longer contain a null value", cache.containsValue(null));
    }
}
