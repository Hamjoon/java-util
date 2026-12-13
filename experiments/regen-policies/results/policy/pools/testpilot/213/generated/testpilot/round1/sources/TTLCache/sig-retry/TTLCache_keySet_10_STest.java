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
        // Create a cache with a small TTL (50 ms) and a modest max size.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 50L);

        // Populate the cache.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Verify that keySet reflects the inserted keys.
        Set<String> keys = cache.keySet();
        assertEquals("Key set should contain exactly three entries", 3, keys.size());
        assertTrue("Key set should contain 'alpha'", keys.contains("alpha"));
        assertTrue("Key set should contain 'beta'",  keys.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keys.contains("gamma"));

        // Wait long enough for entries to expire.
        Thread.sleep(120L); // > 2 * TTL to be safe

        // After expiration, keySet should be empty (expired entries are purged lazily on access).
        Set<String> expiredKeys = cache.keySet();
        assertTrue("Key set should be empty after entries have expired", expiredKeys.isEmpty());
    }
}
