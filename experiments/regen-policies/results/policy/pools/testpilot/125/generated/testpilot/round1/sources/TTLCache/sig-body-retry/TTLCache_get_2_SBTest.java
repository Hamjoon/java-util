package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a small max size and a short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 50L);

        // 1. Verify that a missing key returns null
        assertNull("Missing key should return null", cache.get("missing"));

        // 2. Put a value and retrieve it before it expires
        cache.put("key1", "value1");
        String immediate = cache.get("key1");
        assertEquals("Value should be returned before expiry", "value1", immediate);

        // 3. Wait until the entry expires and verify that get returns null
        Thread.sleep(60L); // sleep longer than the TTL
        String afterExpiry = cache.get("key1");
        assertNull("Expired entry should return null", afterExpiry);
    }
}
