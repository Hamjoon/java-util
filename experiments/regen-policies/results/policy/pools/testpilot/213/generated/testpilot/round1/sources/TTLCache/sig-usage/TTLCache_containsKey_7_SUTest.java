package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SUTest {

    @Test
    public void testContainsKey() throws InterruptedException {
        // Create a TTLCache with a short time‑to‑live (200 ms)
        TTLCache<String, String> cache = new TTLCache<>(200L);

        // Put a single entry and verify that the key is reported as present
        cache.put("present", "value");
        assertTrue("Key should be present immediately after put()", cache.containsKey("present"));

        // Verify that a non‑existent key is reported as absent
        assertFalse("Non‑existent key must return false", cache.containsKey("absent"));

        // Wait long enough for the entry to expire
        Thread.sleep(300L);

        // After expiration the key must no longer be reported as present
        assertFalse("Key should be absent after TTL expires", cache.containsKey("present"));
    }
}
