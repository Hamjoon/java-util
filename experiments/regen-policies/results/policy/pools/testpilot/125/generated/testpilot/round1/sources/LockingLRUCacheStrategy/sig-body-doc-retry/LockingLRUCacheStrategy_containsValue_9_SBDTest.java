package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_SBDTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a cache with a small capacity so we can test eviction.
        // The constructor of LockingLRUCacheStrategy takes the maximum number of entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Basic positive/negative checks.
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertFalse("Cache should not contain value 4", cache.containsValue(4));

        // Null handling – put a null value and verify detection.
        cache.put("d", null);
        // Adding "d" exceeds capacity, so the least‑recently‑used entry ("a") is evicted.
        assertTrue("Cache should contain a null value", cache.containsValue(null));
        assertFalse("Value 1 should have been evicted after inserting 'd'", cache.containsValue(1));

        // Adding a fourth entry forces eviction of the next least‑recently‑used entry ("b").
        cache.put("e", 5);

        // After the second eviction, value 2 (associated with key "b") must no longer be present.
        assertFalse("Value 2 should have been evicted after inserting 'e'", cache.containsValue(2));

        // Values that remain should still be reported correctly.
        assertTrue("Cache should still contain value 3", cache.containsValue(3));
        assertTrue("Cache should still contain value 5", cache.containsValue(5));
        assertTrue("Cache should still contain a null value", cache.containsValue(null));
    }
}
