package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link TTLCache}.
 *
 * The original test failed because {@link TTLCache#values()} does not
 * automatically purge expired entries.  The cache must be asked to
 * expire its entries (via {@link TTLCache#expireEntries()}) before
 * the collection reflects the removal of stale data.
 */
public class TTLCache_values_11_STest {

    @Test
    public void testValues() throws Exception {
        // Create a cache with a short default TTL (1 second)
        TTLCache<String, Integer> cache = new TTLCache<>(1_000L);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that values() returns all inserted values while they are still valid
        Collection<Integer> initialValues = cache.values();
        assertThat("Initial values should contain all three entries",
                initialValues, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals("Initial size should be 3", 3, initialValues.size());

        // Wait until the entries expire
        Thread.sleep(1_200L); // a little longer than the TTL

        // Explicitly purge expired entries – TTLCache does not do this lazily on values()
        cache.expireEntries();

        // After expiration, values() should be empty
        Collection<Integer> afterExpiry = cache.values();
        assertTrue("Values collection should be empty after TTL expiry", afterExpiry.isEmpty());
        assertEquals("Size after expiry should be 0", 0, afterExpiry.size());
    }
}
