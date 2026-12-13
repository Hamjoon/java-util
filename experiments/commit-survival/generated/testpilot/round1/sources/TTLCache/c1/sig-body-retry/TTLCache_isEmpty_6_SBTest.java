package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a TTLCache with a generous TTL so that entries do not expire during the test.
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify that the cache reports non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should report non‑empty after a put()", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add another entry, wait for it to expire, and verify that isEmpty() reflects the expiration.
        cache.put("key2", "value2");
        // Sleep slightly longer than the TTL to ensure expiration.
        Thread.sleep(11_000L);

        // Force eviction of expired entries. TTLCache provides a public purge() method that
        // removes any entries whose TTL has elapsed.
        cache.purge();

        assertTrue("Cache should be empty after the entry expires", cache.isEmpty());
    }
}
