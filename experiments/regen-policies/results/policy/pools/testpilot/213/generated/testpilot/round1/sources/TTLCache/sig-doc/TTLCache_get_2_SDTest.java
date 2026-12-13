package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SDTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a very short time‑to‑live (50 ms)
        TTLCache<String, String> cache = new TTLCache<>(50);

        // 1. Normal retrieval – value should be present before it expires
        cache.put("present", "value");
        assertEquals("value", cache.get("present"));

        // 2. Missing key – should return null immediately
        assertNull("Missing key must return null", cache.get("absent"));

        // 3. Expiration – wait longer than the TTL and verify the entry is gone
        Thread.sleep(70); // exceed the 50 ms TTL
        assertNull("Expired entry must return null", cache.get("present"));
    }
}
