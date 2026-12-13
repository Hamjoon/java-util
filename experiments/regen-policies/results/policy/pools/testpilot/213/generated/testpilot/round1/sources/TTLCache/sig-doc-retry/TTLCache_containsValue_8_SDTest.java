package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_SDTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small TTL (500 ms) and a modest max size.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(3, 500L);

        // Populate the cache with a couple of values and a null value.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("nullVal", null);

        // Verify that the cache reports the values that are present.
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Verify that a value not stored is correctly reported as absent.
        assertFalse("Cache should not contain value 3", cache.containsValue(3));

        // Allow the entries to expire.
        try {
            Thread.sleep(600); // longer than the 500 ms TTL
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // After expiration, containsValue must return false for all previously stored values.
        assertFalse("Expired value 1 should no longer be reported", cache.containsValue(1));
        assertFalse("Expired value 2 should no longer be reported", cache.containsValue(2));
        assertFalse("Expired null value should no longer be reported", cache.containsValue(null));
    }
}
