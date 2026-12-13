package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_size_5_SDUTest {

    @Test
    public void testSize() throws Exception {
        // Create a TTLCache with a short TTL (500 ms) so we can test expiration.
        TTLCache<String, Integer> cache = new TTLCache<>(500L);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two entries.
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("one");
        assertEquals("Cache should contain one entry after a removal", 1, cache.size());

        // Wait for the remaining entry to expire.
        Thread.sleep(600L); // longer than the TTL

        // Access the remaining key to force the cache to purge expired entries.
        // The get() call will return null for an expired entry and trigger internal cleanup.
        cache.get("two");

        // After expiration the size should be zero.
        assertEquals("Cache should be empty after entries have expired", 0, cache.size());

        // Verify that adding after expiration works as expected.
        cache.put("three", 3);
        assertEquals("Cache should contain one entry after adding post‑expiration", 1, cache.size());

        // Clear the cache explicitly and verify size is zero.
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
