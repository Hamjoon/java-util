package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_STest {

    @Test
    public void testClear() {
        // Create a TTLCache with a reasonable default TTL (e.g., 5 seconds)
        TTLCache<String, String> cache = new TTLCache<>(5000L);

        // Populate the cache with a few entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that the entries are present
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));
        assertEquals(3, cache.size());

        // Clear the cache
        cache.clear();

        // After clear, the cache should be empty and all look‑ups should return null
        assertEquals(0, cache.size());
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));
        assertNull(cache.get("key3"));

        // The cache should still be usable after being cleared
        cache.put("key4", "value4");
        assertEquals(1, cache.size());
        assertEquals("value4", cache.get("key4"));
    }
}
