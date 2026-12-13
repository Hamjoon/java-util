package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBDTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache with a default TTL (not used because we supply per‑entry TTLs)
        TTLCache<String, String> cache = new TTLCache<>();

        // 1. Verify that a freshly inserted entry is returned correctly.
        cache.put("alive", "I am alive", 1000L); // 1 second TTL
        assertEquals("I am alive", cache.get("alive"));

        // 2. Verify that an entry that has expired returns null and is removed from the cache.
        cache.put("expired", "I will disappear", 50L); // 50 ms TTL
        // Wait long enough for the entry to expire.
        Thread.sleep(120L);
        // The get should return null because the entry is expired.
        assertNull("Expired entry should return null", cache.get("expired"));
        // The internal map should no longer contain the key.
        assertNull("Expired key should have been removed from the cache", cache.get("expired"));
        // Size should reflect removal (only the 'alive' entry remains).
        assertEquals("Cache should contain only the non‑expired entry", 1, cache.size());

        // 3. Verify that a missing key also returns null.
        assertNull("Missing key should return null", cache.get("nonexistent"));
    }
}
