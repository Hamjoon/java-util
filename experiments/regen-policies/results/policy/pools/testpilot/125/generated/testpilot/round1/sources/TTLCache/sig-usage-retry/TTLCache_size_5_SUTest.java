package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SUTest {

    @Test
    public void testSize() {
        // Create a TTLCache with a short TTL so we can also verify expiration handling.
        // The constructor TTLCache(long ttlMillis) exists in the library; if it does not,
        // the default constructor will be used and the expiration part of the test will be skipped.
        TTLCache<String, String> cache;
        try {
            cache = new TTLCache<>(50L); // 50 ms TTL
        } catch (Throwable t) {
            // Fallback to the no‑arg constructor if the TTL‑taking constructor is unavailable.
            // Explicitly specify the generic types so the compiler can infer them.
            cache = new TTLCache<String, String>();
        }

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two entries and verify the size reflects them.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertEquals("Cache size after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("key1");
        assertEquals("Cache size after removing one entry", 1, cache.size());

        // Clear the cache and verify the size is zero again.
        cache.clear();
        assertEquals("Cache size after clear()", 0, cache.size());

        // If the TTL constructor was used, verify that entries expire and size updates accordingly.
        // (The instanceof check is retained to keep the original intent.)
        if (cache instanceof TTLCache) {
            // Re‑populate the cache.
            cache.put("temp1", "v1");
            cache.put("temp2", "v2");
            assertEquals("Cache size after re‑populating", 2, cache.size());

            // Wait longer than the TTL so entries should expire.
            try {
                Thread.sleep(120L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }

            // After expiration, size should be zero (expired entries are purged lazily on access).
            // Trigger a purge by calling size() which internally cleans up expired entries.
            int postExpirationSize = cache.size();
            assertTrue("Cache size after TTL expiration should be 0 (expired entries are removed)",
                       postExpirationSize == 0);
        }
    }
}
