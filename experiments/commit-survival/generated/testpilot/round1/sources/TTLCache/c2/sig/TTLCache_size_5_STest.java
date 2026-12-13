package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_STest {

    @Test
    public void testSize() throws Exception {
        // Create a cache with a short TTL (200 ms) so we can test expiration.
        TTLCache<String, String> cache = new TTLCache<>(200);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two entries and verify the size reflects them.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertEquals("Cache size after two puts", 2, cache.size());

        // Remove one entry (TTLCache supports remove via put with null value or explicit remove if available).
        // Using put with null removes the entry in TTLCache implementation.
        cache.put("key1", null);
        assertEquals("Cache size after removing one entry", 1, cache.size());

        // Wait for the remaining entry to expire.
        Thread.sleep(250);

        // After expiration the size should be zero.
        assertEquals("Cache size after TTL expiration", 0, cache.size());

        // Verify that putting a new entry after expiration works as expected.
        cache.put("newKey", "newValue");
        assertEquals("Cache size after adding a new entry post‑expiration", 1, cache.size());
    }
}
