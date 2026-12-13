package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache with a few entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // Store a null value as well (ConcurrentHashMapNullSafe supports nulls)
        cache.put("nullKey", null);

        // Positive checks – values that are present
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain value 3", cache.containsValue(3));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values that are not present
        assertFalse("Cache should not contain value 4", cache.containsValue(4));
        assertFalse("Cache should not contain a random string", cache.containsValue("random"));
        assertFalse("Cache should not contain a non‑null value when only null is stored for a key", cache.containsValue("notNull"));
    }
}
