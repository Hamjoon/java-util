package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_get_2_SUTest {

    /**
     * Verifies that {@link TTLCache#get(Object)} returns the stored value while the entry is
     * within its time‑to‑live window and returns {@code null} after the TTL has elapsed.
     * Also checks that a lookup for a non‑existent key yields {@code null}.
     */
    @Test
    public void testGet() throws Exception {
        // Create a cache with a small capacity and a TTL of 100 ms.
        // The constructor signature of TTLCache is (int capacity, long ttlMillis).
        // Use explicit generic type arguments for compatibility with older Java versions.
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 100L);

        // 1. Normal retrieval before expiration.
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));

        // 2. Retrieval of a missing key should be null.
        assertNull("Missing key should return null", cache.get("unknown"));

        // 3. After the TTL expires the entry must be considered stale and get() should return null.
        // Sleep a little longer than the TTL to guarantee expiration.
        Thread.sleep(150L);
        assertNull("Expired entry should return null", cache.get("key1"));
    }
}
