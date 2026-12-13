package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify entries are present
        assertEquals("Cache should contain two entries before clear", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertTrue(cache.containsKey("key1"));
        assertTrue(cache.containsKey("key2"));

        // Clear the cache
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Getting a cleared key should return null", cache.get("key1"));
        assertNull("Getting a cleared key should return null", cache.get("key2"));
        assertFalse("Cache should not contain cleared keys", cache.containsKey("key1"));
        assertFalse("Cache should not contain cleared keys", cache.containsKey("key2"));

        // Verify that the cache can be used again after clear
        cache.put("key3", "value3");
        assertEquals("Cache should contain one entry after re‑adding", 1, cache.size());
        assertEquals("value3", cache.get("key3"));
        assertTrue(cache.containsKey("key3"));
    }
}
