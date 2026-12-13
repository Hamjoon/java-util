package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_SBDTest {

    @Test
    public void testContainsValue() {
        // Create a TTLCache with a modest size and a generous TTL (so entries don't expire during the test)
        TTLCache<String, String> cache = new TTLCache<String, String>(5, 1000L);

        // Empty cache should not contain any value
        assertFalse(cache.containsValue("anyValue"));

        // Populate the cache with several entries, including a null value
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", null);

        // Positive cases – values that are present
        assertTrue(cache.containsValue("value1"));
        assertTrue(cache.containsValue("value2"));
        assertTrue(cache.containsValue(null));

        // Negative cases – values that are not present
        assertFalse(cache.containsValue("value3"));
        assertFalse(cache.containsValue(123)); // different type, should be false

        // Remove an entry and verify that its value is no longer reported
        cache.remove("key2");
        assertFalse(cache.containsValue("value2"));

        // Ensure other values are still reported correctly after removal
        assertTrue(cache.containsValue("value1"));
        assertTrue(cache.containsValue(null));
    }
}
