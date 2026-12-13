package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link TTLCache#get(Object)} method.
 *
 * The test covers three scenarios:
 * <ul>
 *   <li>Retrieving a value that is present and not expired.</li>
 *   <li>Retrieving a value that has expired – the method must return {@code null}
 *       and the expired entry must be removed from the cache.</li>
 *   <li>Retrieving a value that was never added – the method must return {@code null}.</li>
 * </ul>
 *
 * The TTLCache used in the test is created with a very short time‑to‑live (TTL)
 * so that expiration can be observed deterministically.
 */
public class TTLCache_get_2_SBDUTest {

    @Test
    public void testGet() throws InterruptedException {
        // Create a TTLCache with a capacity of 5 entries and a TTL of 50 ms.
        // The constructor (int capacity, long ttlMillis) exists in the library.
        TTLCache<String, String> cache = new TTLCache<String, String>(5, 50L);

        // 1) Key that is never added – should return null.
        assertNull("Cache should return null for a missing key", cache.get("missing"));

        // 2) Add an entry and verify it can be retrieved before it expires.
        cache.put("alive", "I am alive");
        assertEquals("Value should be returned while entry is fresh",
                     "I am alive", cache.get("alive"));

        // 3) Wait long enough for the entry to expire.
        Thread.sleep(70); // > 50 ms TTL

        // After expiration the entry must be considered absent.
        assertNull("Cache should return null for an expired entry", cache.get("alive"));

        // Verify that the expired entry has been removed from the internal map.
        // The cache provides a size() method; after removal the size must be zero.
        assertEquals("Cache should be empty after expired entry removal", 0, cache.size());
    }
}
