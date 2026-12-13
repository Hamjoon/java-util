package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_STest {

    @Test
    public void testClear() {
        // Create a TTLCache with a modest capacity and a TTL of 1 second (value does not matter for this test)
        TTLCache<String, String> cache = new TTLCache<String, String>(5, 1000L);

        // Populate the cache with a couple of entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present
        assertEquals("Cache should contain 2 entries before clear", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Invoke clear()
        cache.clear();

        // After clear the cache must be empty and all look‑ups must return null
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("key1 should no longer be present after clear", cache.get("key1"));
        assertNull("key2 should no longer be present after clear", cache.get("key2"));

        // Ensure the cache can still be used after being cleared
        cache.put("key3", "value3");
        assertEquals("Cache should contain 1 entry after adding post‑clear", 1, cache.size());
        assertEquals("value3", cache.get("key3"));
    }
}
