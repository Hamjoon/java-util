package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBUTest {

    @Test
    public void testGet() {
        // -----------------------------------------------------------------
        // 1. Verify that a missing key returns null.
        // -----------------------------------------------------------------
        TTLCache<String, String> emptyCache = new TTLCache<String, String>(10, 5_000L);
        assertNull("Getting a non‑existent key should return null", emptyCache.get("noKey"));

        // -----------------------------------------------------------------
        // 2. Verify that a present, non‑expired entry is returned.
        // -----------------------------------------------------------------
        TTLCache<String, String> ttlCache = new TTLCache<String, String>(10, 5_000L); // 5 seconds TTL
        ttlCache.put("key1", "value1");
        String result = ttlCache.get("key1");
        assertEquals("The cached value should be returned while it has not expired", "value1", result);

        // -----------------------------------------------------------------
        // 3. Verify that an entry with a TTL of 0 is considered expired
        //    immediately, that get() returns null and the entry is removed.
        // -----------------------------------------------------------------
        TTLCache<String, String> zeroTtlCache = new TTLCache<String, String>(10, 0L); // immediate expiry
        zeroTtlCache.put("key2", "value2");

        // First call should see the entry as expired and therefore return null
        assertNull("An entry with TTL 0 must be treated as expired", zeroTtlCache.get("key2"));

        // Subsequent call must also return null because the entry should have been removed
        assertNull("The expired entry should have been removed from the cache", zeroTtlCache.get("key2"));
    }
}
