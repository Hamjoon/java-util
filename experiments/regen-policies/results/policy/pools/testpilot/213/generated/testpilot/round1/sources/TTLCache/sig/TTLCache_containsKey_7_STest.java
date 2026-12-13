package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_STest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a TTLCache with a very short time‑to‑live (100 ms)
        TTLCache<String, Integer> cache = new TTLCache<>(100);

        // 1. Key not present initially
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // 2. Add a key/value pair and verify presence
        cache.put("present", 42);
        assertTrue("Cache should contain the key immediately after put", cache.containsKey("present"));

        // 3. Verify that a different key is still absent
        assertFalse("Cache should not contain an unrelated key", cache.containsKey("other"));

        // 4. Wait for the entry to expire
        Thread.sleep(150); // longer than the 100 ms TTL

        // 5. After expiration the key should no longer be reported as present
        assertFalse("Cache should not contain the key after its TTL has elapsed", cache.containsKey("present"));

        // 6. Re‑insert the same key and ensure it is reported again
        cache.put("present", 99);
        assertTrue("Cache should contain the key after it is re‑added", cache.containsKey("present"));
    }
}
