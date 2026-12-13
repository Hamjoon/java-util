package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_STest {

    @Test
    public void testContainsKey() throws InterruptedException {
        // Create a TTLCache with a short time‑to‑live (1 second)
        TTLCache<String, String> cache = new TTLCache<>(1000);

        // 1. Key that is never added should not be reported as present
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // 2. Add a key and verify that it is reported as present immediately
        cache.put("present", "value");
        assertTrue("Cache should contain the key immediately after put", cache.containsKey("present"));

        // 3. Wait for the entry to expire and verify that it is no longer reported as present
        Thread.sleep(1100); // sleep a little longer than the TTL
        assertFalse("Cache should not contain the key after its TTL has elapsed", cache.containsKey("present"));
    }
}
