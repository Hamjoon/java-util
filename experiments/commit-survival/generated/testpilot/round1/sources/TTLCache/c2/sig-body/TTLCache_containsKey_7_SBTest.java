package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (50 ms)
        TTLCache<String, Integer> cache = new TTLCache<>(50L);

        // 1. Key that has never been added → should be false
        assertFalse("Cache should not contain a never‑added key", cache.containsKey("missing"));

        // 2. Add a key and verify that it is reported as present before it expires
        cache.put("present", 42);
        assertTrue("Cache should contain the key immediately after put", cache.containsKey("present"));

        // 3. Wait until the entry expires and verify that containsKey returns false
        Thread.sleep(70L); // sleep longer than the TTL
        assertFalse("Cache should not contain the key after it has expired", cache.containsKey("present"));

        // 4. Verify that the expired entry has been removed (containsKey should still be false)
        assertFalse("Cache should still not contain the key after another check", cache.containsKey("present"));
    }
}
