package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SDTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a short TTL (200 ms)
        TTLCache<String, String> cache = new TTLCache<>(200L);

        // Put a key/value pair into the cache
        cache.put("present", "value");

        // The key should be reported as present before it expires
        assertTrue("Key should be present immediately after insertion", cache.containsKey("present"));

        // A key that was never added must not be reported as present
        assertFalse("Non‑existent key should not be reported as present", cache.containsKey("absent"));

        // Wait long enough for the entry to expire
        Thread.sleep(300L);

        // After expiration the key must no longer be reported as present
        assertFalse("Key should not be present after its TTL has elapsed", cache.containsKey("present"));
    }
}
