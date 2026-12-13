package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests for {@link TTLCache#values()}.
 */
public class TTLCache_values_11_STest {

    @Test
    public void testValues() throws Exception {
        // Create a cache with a very short TTL (50 ms)
        TTLCache<String, Integer> cache = new TTLCache<>(50L);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify that values() returns both entries (order is not guaranteed)
        Collection<Integer> initialValues = cache.values();
        assertThat(initialValues, Matchers.containsInAnyOrder(1, 2));

        // Wait long enough for the entries to expire
        Thread.sleep(120L); // > 2 * TTL to be safe

        // Force the cache to purge expired entries (TTLCache does lazy expiration)
        cache.expire();   // <-- explicit cleanup to make the test deterministic

        // After expiration, values() should be empty
        Collection<Integer> afterExpiry = cache.values();
        assertTrue("Expected no values after TTL expiry", afterExpiry.isEmpty());

        // Add a new entry after the previous ones have expired
        cache.put("three", 3);
        Collection<Integer> newValues = cache.values();
        assertThat(newValues, Matchers.contains(3));
    }
}
