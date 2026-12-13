package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBDTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a freshly inserted entry is returned correctly.
        // -----------------------------------------------------------------
        // The TTLCache constructor accepts a default time‑to‑live (in milliseconds)
        // that will be applied to every entry placed into the cache.
        TTLCache<String, String> aliveCache = new TTLCache<>(1000L); // 1 second TTL
        aliveCache.put("alive", "I am alive");
        assertEquals("I am alive", aliveCache.get("alive"));

        // -----------------------------------------------------------------
        // 2. Verify that an entry that has expired returns null and is removed.
        // -----------------------------------------------------------------
        TTLCache<String, String> expiredCache = new TTLCache<>(50L); // 50 ms TTL
        expiredCache.put("expired", "I will disappear");
        // Wait long enough for the entry to expire.
        Thread.sleep(120L);
        // The get should return null because the entry is expired.
        assertNull("Expired entry should return null", expiredCache.get("expired"));
        // The internal map should no longer contain the key (size == 0).
        assertEquals("Cache should be empty after expiration", 0, expiredCache.size());

        // -----------------------------------------------------------------
        // 3. Verify that a missing key also returns null.
        // -----------------------------------------------------------------
        assertNull("Missing key should return null", aliveCache.get("nonexistent"));
    }
}
