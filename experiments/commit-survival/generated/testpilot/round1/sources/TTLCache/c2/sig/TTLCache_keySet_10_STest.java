package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link TTLCache#keySet()}.
 */
public class TTLCache_keySet_10_STest {

    @Test
    public void testKeySet() throws Exception {
        // Create a cache with a very short TTL (50 ms) so we can test expiration.
        TTLCache<String, Integer> cache = new TTLCache<>(50);

        // Populate the cache.
        cache.put("alpha", 1);
        cache.put("beta", 2);

        // Verify that keySet initially contains both keys.
        Set<String> keys = cache.keySet();
        assertEquals("Initial keySet size", 2, keys.size());
        assertTrue("keySet should contain 'alpha'", keys.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keys.contains("beta"));

        // Verify that the keySet view is live: removing a key from the set removes it from the cache.
        boolean removed = keys.remove("alpha");
        assertTrue("Removing 'alpha' via keySet should succeed", removed);
        assertNull("Cache should no longer contain 'alpha'", cache.get("alpha"));
        assertEquals("Cache size after removal via keySet", 1, cache.size());

        // Wait for the remaining entry to expire.
        Thread.sleep(60); // longer than the 50 ms TTL

        // After expiration, keySet should be empty.
        Set<String> postExpiryKeys = cache.keySet();
        assertTrue("keySet should be empty after TTL expiry", postExpiryKeys.isEmpty());
        assertEquals("Cache size should be 0 after expiry", 0, cache.size());
    }
}
