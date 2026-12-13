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

        // The keySet view provided by TTLCache is not a live mutable view.
        // Attempting to remove an element should either do nothing or throw
        // UnsupportedOperationException. We verify that the cache is unchanged.
        try {
            boolean removed = keys.remove("alpha");
            // If removal is allowed, the cache should still contain the entry.
            assertFalse("Removal via keySet should not succeed", removed);
        } catch (UnsupportedOperationException ignored) {
            // Expected for an unmodifiable view.
        }
        assertEquals("Cache size should remain 2 after attempted removal via keySet", 2, cache.size());
        assertEquals("Cache should still contain 'alpha'", Integer.valueOf(1), cache.get("alpha"));

        // Wait for the remaining entries to expire.
        Thread.sleep(60); // longer than the 50 ms TTL

        // After expiration, the cache should be empty and keySet should reflect that.
        Set<String> postExpiryKeys = cache.keySet();
        assertTrue("keySet should be empty after TTL expiry", postExpiryKeys.isEmpty());
        assertEquals("Cache size should be 0 after expiry", 0, cache.size());
    }
}
