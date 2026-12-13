package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests for {@link TTLCache#keySet()}.
 */
public class TTLCache_keySet_10_SBDTest {

    @Test
    public void testKeySet() throws Exception {
        // 1. Create a cache with a relatively long TTL so entries stay alive for the first part of the test.
        TTLCache<String, Integer> cache = new TTLCache<>(5000L); // 5 seconds TTL

        // 2. Populate the cache.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // 3. Verify that keySet returns exactly the inserted keys (order is not guaranteed).
        Set<String> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(3, keys.size());

        // 4. Remove one key and verify that a fresh keySet no longer contains it.
        cache.remove("beta");
        Set<String> keysAfterRemoval = cache.keySet();
        assertThat(keysAfterRemoval, Matchers.containsInAnyOrder("alpha", "gamma"));
        assertFalse(keysAfterRemoval.contains("beta"));
        assertEquals(2, keysAfterRemoval.size());

        // 5. Verify that keySet reflects expiration.
        //    Create a cache with a very short TTL, add an entry, wait for it to expire, then check keySet.
        TTLCache<String, String> shortTTLCache = new TTLCache<>(50L); // 50 ms TTL
        shortTTLCache.put("temp", "value");

        // Ensure the entry is present immediately after insertion.
        assertThat(shortTTLCache.keySet(), Matchers.contains("temp"));

        // Wait longer than the TTL.
        Thread.sleep(100L);

        // Access the entry to trigger expiration cleanup.
        // The get() call will return null for an expired entry and remove it from the cache.
        assertNull(shortTTLCache.get("temp"));

        // After expiration the key should have been purged; keySet should be empty.
        Set<String> expiredKeys = shortTTLCache.keySet();
        assertTrue(expiredKeys.isEmpty());
    }
}
