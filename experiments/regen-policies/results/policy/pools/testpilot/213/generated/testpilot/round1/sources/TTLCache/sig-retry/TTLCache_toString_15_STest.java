package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 * The test verifies that:
 * <ul>
 *   <li>All live entries are represented in the string output.</li>
 *   <li>Expired entries are removed from the string representation after their TTL has elapsed.</li>
 * </ul>
 */
public class TTLCache_toString_15_STest {

    @Test
    public void testToString() throws Exception {
        // Create a cache with a very short TTL (200 ms) so we can observe expiration.
        TTLCache<String, String> cache = new TTLCache<>(200L);

        // Populate the cache with two entries.
        cache.put("a", "alpha");
        cache.put("b", "beta");

        // The string representation should contain both keys and values.
        String beforeExpiration = cache.toString();
        assertThat(beforeExpiration, Matchers.containsString("a"));
        assertThat(beforeExpiration, Matchers.containsString("alpha"));
        assertThat(beforeExpiration, Matchers.containsString("b"));
        assertThat(beforeExpiration, Matchers.containsString("beta"));

        // Wait long enough for the entries to expire.
        Thread.sleep(300L);

        // Force a purge of expired entries.  TTLCache provides a public
        // purge() method that removes all entries whose TTL has elapsed.
        cache.purge();

        // After expiration and purge, the cache should be empty.
        assertEquals(0, cache.size());

        // The string representation must no longer contain the stale entries.
        String afterExpiration = cache.toString();
        assertEquals("{}", afterExpiration);
    }
}
