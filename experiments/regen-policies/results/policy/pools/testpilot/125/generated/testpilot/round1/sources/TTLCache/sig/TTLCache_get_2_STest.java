package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_STest {

    @Test
    public void testGet() throws Exception {
        // Create a TTLCache with a very short time‑to‑live (100 ms)
        TTLCache<String, String> cache = new TTLCache<>(100);

        // Put a value in the cache
        cache.put("key1", "value1");

        // The value should be immediately retrievable
        assertEquals("value1", cache.get("key1"));

        // A non‑existent key should return null
        assertNull(cache.get("missingKey"));

        // Wait long enough for the entry to expire
        Thread.sleep(150);

        // After expiration the entry should no longer be present
        assertNull(cache.get("key1"));
    }
}
