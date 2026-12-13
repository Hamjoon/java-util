package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBUTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<>(50L);

        // 1️⃣  Key that is present and not yet expired
        cache.put("present", "value");
        assertTrue("Cache should contain a freshly added key", cache.containsKey("present"));

        // 2️⃣  Key that has never been added
        assertFalse("Cache must report false for a missing key", cache.containsKey("missing"));

        // 3️⃣  Let the entry expire and verify that containsKey returns false
        Thread.sleep(60L); // wait longer than the TTL
        assertFalse("Cache should not contain an expired key", cache.containsKey("present"));
    }
}
