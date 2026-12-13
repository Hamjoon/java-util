package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (50 ms) so we can test expiration quickly.
        TTLCache<String, String> cache = new TTLCache<>(50);

        // 1. Key that has never been added should return false.
        assertFalse("Cache should not contain a key that was never added.", cache.containsKey("missing"));

        // 2. Add a key and verify that containsKey returns true before it expires.
        cache.put("present", "value");
        assertTrue("Cache should contain the key immediately after put.", cache.containsKey("present"));

        // 3. Wait until the entry expires and verify that containsKey now returns false.
        Thread.sleep(70); // Sleep longer than the TTL (50 ms) to ensure expiration.
        assertFalse("Cache should not contain the key after it has expired.", cache.containsKey("present"));

        // 4. Verify that the expired entry has been removed by checking that a subsequent get returns null.
        assertNull("Expired entry should have been removed from the cache.", cache.get("present"));
    }
}
