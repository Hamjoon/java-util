package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBDUTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (200 ms)
        TTLCache<String, String> cache = new TTLCache<>(200L);

        // 1. Key that is present and not yet expired
        cache.put("present", "value");
        assertTrue("Key should be reported as present before expiration", cache.containsKey("present"));

        // 2. Key that is absent
        assertFalse("Non‑existent key should return false", cache.containsKey("absent"));

        // 3. Wait until the entry expires
        Thread.sleep(300L); // longer than the TTL

        // After expiration, containsKey must return false
        assertFalse("Key should be reported as absent after expiration", cache.containsKey("present"));

        // 4. Verify that the expired entry has been removed from the internal map.
        // A second call to containsKey must still return false and must not re‑introduce the key.
        assertFalse("Expired key should remain absent on subsequent checks", cache.containsKey("present"));
    }
}
