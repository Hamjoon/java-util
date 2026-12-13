package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SUTest {

    @Test
    public void testContainsKey() throws InterruptedException {
        // Create a TTLCache with a very short time‑to‑live (50 ms)
        TTLCache<String, String> cache = new TTLCache<>(50L);

        // Put a key/value pair into the cache
        cache.put("key1", "value1");

        // The key should be present immediately after insertion
        assertTrue("Key should be present right after put()", cache.containsKey("key1"));

        // A key that was never added must not be reported as present
        assertFalse("Non‑existent key must not be present", cache.containsKey("missing"));

        // Wait long enough for the entry to expire
        Thread.sleep(120L); // > 50 ms TTL

        // After expiration the key must no longer be reported as present
        assertFalse("Key should have expired and be absent", cache.containsKey("key1"));
    }
}
