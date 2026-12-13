package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_STest {

    @Test
    public void testContainsKey() throws InterruptedException {
        // Create a TTLCache with a very short time‑to‑live (100 ms)
        TTLCache<String, String> cache = new TTLCache<>(100);

        // Put a key/value pair into the cache
        cache.put("present", "value");

        // The key we just added must be reported as present
        assertTrue("Key should be present immediately after put", cache.containsKey("present"));

        // A key that was never added must be reported as absent
        assertFalse("Non‑existent key should not be reported as present", cache.containsKey("absent"));

        // Wait long enough for the entry to expire
        Thread.sleep(150);

        // After expiration the key must no longer be reported as present
        assertFalse("Key should be absent after its TTL has elapsed", cache.containsKey("present"));

        // Re‑insert the same key and verify that containsKey works again
        cache.put("present", "newValue");
        assertTrue("Key should be present after being re‑added", cache.containsKey("present"));
    }
}
