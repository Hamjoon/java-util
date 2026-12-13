package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBDTest {

    @Test
    public void testClear() {
        // Create a cache instance (default TTL is fine for this test)
        TTLCache<String, String> cache = new TTLCache<String, String>();

        // Populate the cache with a couple of entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify the entries are present
        assertEquals("Cache should contain 2 entries before clear", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Invoke the method under test
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertTrue("Cache should report empty after clear", cache.isEmpty());
        assertNull("Getting a previously stored key should return null after clear", cache.get("key1"));
        assertNull("Getting another previously stored key should return null after clear", cache.get("key2"));

        // The cache should be reusable after a clear
        cache.put("key3", "value3");
        assertEquals("Cache should contain 1 entry after reusing", 1, cache.size());
        assertEquals("value3", cache.get("key3"));
    }
}
