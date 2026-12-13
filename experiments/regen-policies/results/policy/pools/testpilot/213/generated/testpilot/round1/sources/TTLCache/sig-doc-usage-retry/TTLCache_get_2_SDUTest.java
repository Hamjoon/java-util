package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_get_2_SDUTest {

    @Test
    public void testGet() throws Exception {
        // Create a TTLCache with a small capacity and a short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<String, String>(2, 50L);

        // 1. Normal retrieval – key present and not expired
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));

        // 2. Retrieval of a missing key should return null
        assertNull("Missing key should return null", cache.get("missing"));

        // 3. Wait until the entry expires and verify that get returns null
        Thread.sleep(60L); // sleep longer than the TTL
        assertNull("Expired entry should return null", cache.get("key1"));
    }
}
