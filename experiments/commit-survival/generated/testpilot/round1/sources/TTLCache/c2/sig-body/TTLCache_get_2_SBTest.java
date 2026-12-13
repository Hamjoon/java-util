package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a short TTL (100 ms) and a generous max size.
        TTLCache<String, String> cache = new TTLCache<>(100L, 10);

        // 1. Verify that a missing key returns null.
        assertNull("Cache should return null for a key that was never added", cache.get("missing"));

        // 2. Add an entry and verify it can be retrieved before it expires.
        cache.put("key", "value");
        assertEquals("Cache should return the stored value before expiration", "value", cache.get("key"));

        // 3. Wait until the entry expires and verify that get now returns null.
        Thread.sleep(150L); // longer than the 100 ms TTL
        assertNull("Cache should return null for an expired entry", cache.get("key"));
    }
}
