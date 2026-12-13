package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TTLCache_isEmpty_6_SBDTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a TTLCache with a short time‑to‑live (1 second)
        TTLCache<String, String> cache = new TTLCache<>(1000L);

        // Initially the cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify the cache is no longer empty
        cache.put("key", "value");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Wait for the entry to expire
        Thread.sleep(1100L);

        // Access the cache to trigger lazy expiration cleanup
        cache.get("key");

        // After expiration the cache should be empty again
        assertTrue("Cache should be empty after the entry expires and cleanup runs", cache.isEmpty());

        // Additionally, verify that isEmpty() behaves like the underlying map size check
        assertThat(cache.size(), is(0));
    }
}
