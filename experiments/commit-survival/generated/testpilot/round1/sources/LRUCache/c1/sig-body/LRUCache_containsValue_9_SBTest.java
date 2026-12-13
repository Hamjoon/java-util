package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Positive checks – values that are present
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain value 3", cache.containsValue(3));

        // Negative check – value that is not present
        assertFalse("Cache should not contain value 99", cache.containsValue(99));

        // Null handling – put a null value and verify detection
        cache.put("nullValue", null);
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Remove an entry and verify that its value is no longer reported
        cache.remove("two");
        assertFalse("Cache should no longer contain value 2 after removal", cache.containsValue(2));

        // Ensure that eviction works and that containsValue reflects evicted entries
        // Adding a fourth entry forces eviction of the least‑recently‑used entry ("one")
        cache.put("four", 4);
        assertFalse("Cache should have evicted the value 1", cache.containsValue(1));
        assertTrue("Cache should still contain value 3", cache.containsValue(3));
        assertTrue("Cache should still contain value 4", cache.containsValue(4));
    }
}
