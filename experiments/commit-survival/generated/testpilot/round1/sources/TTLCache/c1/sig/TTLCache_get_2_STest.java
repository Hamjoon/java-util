package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_STest {

    @Test
    public void testGet() throws InterruptedException {
        // Create a cache with a very short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<>(50L);

        // Put a value into the cache
        cache.put("key", "value");

        // The value should be immediately retrievable
        assertEquals("value", cache.get("key"));

        // Wait long enough for the entry to expire
        Thread.sleep(60L);

        // After expiration the cache should return null for the same key
        assertNull(cache.get("key"));
    }
}
