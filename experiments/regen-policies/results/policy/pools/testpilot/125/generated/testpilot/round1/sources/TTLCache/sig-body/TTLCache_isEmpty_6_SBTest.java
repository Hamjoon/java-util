package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TTLCache#isEmpty()} method.
 *
 * The test verifies three scenarios in a single @Test method:
 * <ol>
 *   <li>The cache reports empty immediately after construction.</li>
 *   <li>The cache reports non‑empty after an entry is added.</li>
 *   <li>The cache reports empty again after the entry expires (TTL = 200 ms).</li>
 * </ol>
 */
public class TTLCache_isEmpty_6_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // 1. Create a TTLCache with a short time‑to‑live (200 ms) so we can test expiration quickly.
        TTLCache<String, String> cache = new TTLCache<>(200L);

        // Immediately after construction the cache must be empty.
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // 2. Add an entry and verify the cache is no longer empty.
        cache.put("key", "value");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Wait for the entry to expire and verify the cache becomes empty again.
        Thread.sleep(250L); // wait longer than the TTL
        // Accessing the cache forces it to purge expired entries.
        cache.get("key"); // returns null after expiration
        assertTrue("Cache should be empty after the entry expires", cache.isEmpty());
    }
}
