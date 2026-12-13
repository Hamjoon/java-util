package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBUTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a TTLCache with a small max size and a short TTL (100 ms)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 100L);

        // 1. Key that is present and not yet expired
        cache.put("present", 1);
        assertTrue("Key should be reported as present before expiration", cache.containsKey("present"));

        // 2. Key that has never been added
        assertFalse("Missing key must return false", cache.containsKey("missing"));

        // 3. Let the entry expire
        Thread.sleep(150L); // wait longer than the TTL

        // After expiration containsKey must return false and the entry must be removed
        assertFalse("Expired key must return false", cache.containsKey("present"));
        assertNull("Expired entry should be removed from the cache", cache.get("present"));
    }
}
