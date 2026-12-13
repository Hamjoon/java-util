package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link TTLCache#containsKey(Object)}.
 */
public class TTLCache_containsKey_7_SBDTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a cache with a very short TTL (50 ms) and a small max size.
        TTLCache<String, String> cache = new TTLCache<String, String>(5, 50L);

        // 1. Key that is not present should return false.
        assertFalse("Cache should not contain a key that was never added.", cache.containsKey("missing"));

        // 2. Add a key/value pair and verify that containsKey returns true before expiry.
        cache.put("present", "value");
        assertTrue("Cache should contain the key immediately after insertion.", cache.containsKey("present"));

        // 3. Wait until the entry expires.
        TimeUnit.MILLISECONDS.sleep(70L); // longer than the 50 ms TTL

        // 4. After expiry, containsKey must return false and the entry should be removed.
        assertFalse("Cache should not contain the key after it has expired.", cache.containsKey("present"));
        // Optional sanity check: the internal map should no longer hold the key.
        // This depends on TTLCache exposing a size() method; if not, the line can be omitted.
        // assertEquals("Cache should be empty after expiration.", 0, cache.size());
    }
}
