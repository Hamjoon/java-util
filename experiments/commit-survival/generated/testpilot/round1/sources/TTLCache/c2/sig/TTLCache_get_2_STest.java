package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

/**
 * Tests the {@code get(Object)} method of {@link TTLCache}.
 * The test verifies that a value can be retrieved before it expires
 * and that {@code null} is returned after the entry's TTL has elapsed.
 */
public class TTLCache_get_2_STest {

    @Test
    public void testGet() throws InterruptedException {
        // Create a cache where each entry lives for 50 milliseconds.
        TTLCache<String, String> cache = new TTLCache<>(50L);

        // Put a value into the cache.
        cache.put("key", "value");

        // The value should be immediately available.
        assertEquals("value", cache.get("key"));

        // Wait longer than the TTL so the entry expires.
        TimeUnit.MILLISECONDS.sleep(100L);

        // After expiration the cache must return null for the same key.
        assertNull("Expired entry should return null", cache.get("key"));

        // A key that was never added should also return null.
        assertNull("Non‑existent key should return null", cache.get("missing"));
    }
}
