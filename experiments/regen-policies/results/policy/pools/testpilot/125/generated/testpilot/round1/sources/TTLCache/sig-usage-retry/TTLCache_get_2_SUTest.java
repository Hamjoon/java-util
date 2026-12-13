package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_get_2_SUTest {

    @Test
    public void testGet() throws Exception {
        // Create a TTLCache with a small capacity and a short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 50L);

        // 1. Verify that a missing key returns null
        assertNull("Cache should return null for a key that was never added", cache.get("missing"));

        // 2. Put a value and retrieve it before it expires
        cache.put("key1", "value1");
        assertEquals("Cache should return the stored value before TTL expires", "value1", cache.get("key1"));

        // 3. Wait for the TTL to elapse and verify that the entry is expired
        Thread.sleep(60L); // sleep longer than the 50 ms TTL
        assertNull("Cache should return null after the entry's TTL has expired", cache.get("key1"));

        // 4. Ensure that a second put after expiration works correctly
        cache.put("key2", "value2");
        assertEquals("Cache should return the newly added value", "value2", cache.get("key2"));
    }
}
