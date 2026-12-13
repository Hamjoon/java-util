package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code values()} method of {@link TTLCache}.
 */
public class TTLCache_values_11_SBDTest {

    @Test
    public void testValues() {
        // Create a cache with the default (no‑expiration) settings.
        TTLCache<String, Integer> cache = new TTLCache<>();

        // Populate the cache.
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);

        // Verify that the collection returned by values() contains all inserted values,
        // regardless of order.
        assertThat("Cache should contain the three inserted values",
                cache.values(),
                Matchers.containsInAnyOrder(1, 2, 3));

        // Remove one entry and verify that the values view reflects the change.
        cache.remove("second");
        assertThat("After removal, values() should no longer contain the removed value",
                cache.values(),
                Matchers.containsInAnyOrder(1, 3));

        // Clear the cache and ensure the values collection is empty.
        cache.clear();
        assertTrue("After clear(), values() should be empty", cache.values().isEmpty());
    }
}
