package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link TTLCache#keySet()}.
 */
public class TTLCache_keySet_10_SDTest {

    @Test
    public void testKeySet() throws Exception {
        // Create a cache with a generous TTL so entries stay alive for the first part of the test.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 5_000L); // maxSize=10, ttl=5 seconds

        // Populate the cache.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Verify that keySet reflects the inserted keys.
        Set<String> keys = cache.keySet();
        assertEquals("keySet should contain three elements", 3, keys.size());
        assertTrue("keySet should contain 'alpha'", keys.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keys.contains("beta"));
        assertTrue("keySet should contain 'gamma'", keys.contains("gamma"));

        // Remove a key via the Set view and verify the cache is updated.
        boolean removed = keys.remove("beta");
        assertTrue("Removing 'beta' via keySet should succeed", removed);
        assertNull("Cache should no longer contain value for 'beta'", cache.get("beta"));
        assertEquals("keySet size should shrink after removal", 2, keys.size());
        assertFalse("keySet should no longer contain 'beta'", keys.contains("beta"));

        // Now test that expired entries disappear from the keySet.
        // Create a cache with a very short TTL.
        TTLCache<String, String> shortTTLCache = new TTLCache<String, String>(5, 100L); // ttl = 100 ms
        shortTTLCache.put("temp", "value");
        shortTTLCache.put("persist", "value2");

        // Immediately the keys should be present.
        Set<String> shortKeys = shortTTLCache.keySet();
        assertTrue("Key 'temp' should be present immediately after put", shortKeys.contains("temp"));
        assertTrue("Key 'persist' should be present immediately after put", shortKeys.contains("persist"));

        // Wait long enough for the short‑TTL entry to expire.
        Thread.sleep(200L);

        // After expiration, the expired key should have been removed from the cache and its keySet.
        Set<String> afterSleepKeys = shortTTLCache.keySet();
        assertFalse("Expired key 'temp' should no longer be present after TTL elapsed", afterSleepKeys.contains("temp"));
        assertTrue("Non‑expired key 'persist' should still be present", afterSleepKeys.contains("persist"));
        assertEquals("Only the non‑expired key should remain", 1, afterSleepKeys.size());
    }
}
