package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBTest {

    @Test
    public void testClear() {
        // Create a cache instance (using the no‑arg constructor – it exists in the library)
        TTLCache<String, String> cache = new TTLCache<String, String>();

        // Populate the cache with a couple of entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present
        assertEquals("Cache should contain two entries before clear", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Invoke the method under test
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Previously stored key should return null after clear", cache.get("key1"));
        assertNull("Previously stored key should return null after clear", cache.get("key2"));

        // Verify that the cache can be used again after being cleared
        cache.put("key3", "value3");
        assertEquals("Cache should contain one entry after adding post‑clear", 1, cache.size());
        assertEquals("value3", cache.get("key3"));
    }
}
