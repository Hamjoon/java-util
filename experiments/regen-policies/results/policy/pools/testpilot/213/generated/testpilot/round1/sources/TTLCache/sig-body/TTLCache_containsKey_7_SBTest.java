package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<>(50L);

        // 1) key that is present and not yet expired
        cache.put("present", "value");
        assertTrue("Cache should contain the key immediately after put()", cache.containsKey("present"));

        // 2) key that has never been added
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("absent"));

        // 3) let the entry expire
        Thread.sleep(100L); // wait longer than the TTL

        // After expiration the key must be reported as absent
        assertFalse("Cache should not contain the key after it has expired", cache.containsKey("present"));

        // 4) verify that the expired entry has been removed from the internal map
        // (containsKey should still be false, but we call it again to ensure no side‑effects)
        assertFalse("Cache should still report the key as absent after a second check", cache.containsKey("present"));
    }
}
