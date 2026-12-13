package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(5);

        // The cache is empty – containsValue should return false for any argument, including null.
        assertFalse("Empty cache should not contain any value", cache.containsValue("any"));
        assertFalse("Empty cache should not contain null", cache.containsValue(null));

        // Populate the cache with distinct keys/values.
        String key1 = "key1";
        String value1 = "value1";
        String key2 = "key2";
        String value2 = "value2";
        String key3 = "key3";
        Object value3 = null; // test null value handling

        cache.put(key1, value1);
        cache.put(key2, value2);
        cache.put(key3, value3);

        // Positive checks – the values we just inserted must be reported as present.
        assertTrue("Cache should contain value1", cache.containsValue(value1));
        assertTrue("Cache should contain value2", cache.containsValue(value2));
        assertTrue("Cache should contain null value", cache.containsValue(null));

        // Negative checks – a value that was never added must not be reported as present.
        assertFalse("Cache should not contain an unknown value", cache.containsValue("unknown"));

        // Remove one entry and verify that its value is no longer reported.
        cache.remove(key2);
        assertFalse("Cache should no longer contain value2 after removal", cache.containsValue(value2));

        // Ensure that other values are still reported correctly.
        assertTrue("Cache should still contain value1", cache.containsValue(value1));
        assertTrue("Cache should still contain null value", cache.containsValue(null));
    }
}
