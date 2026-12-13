package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a very short TTL (50 ms) and a modest max size.
        TTLCache<String, String> cache = new TTLCache<>(50L, 10);

        // 1. Verify that a missing key returns null.
        assertNull("Missing key should return null", cache.get("missing"));

        // 2. Put a value and verify that it can be retrieved before it expires.
        cache.put("key1", "value1");
        assertEquals("Value should be returned for a present, non‑expired entry",
                     "value1", cache.get("key1"));

        // 3. Wait until the entry expires.
        Thread.sleep(60L); // longer than the 50 ms TTL

        // 4. After expiration the entry should be removed and get should return null.
        assertNull("Expired entry should return null", cache.get("key1"));
    }
}
