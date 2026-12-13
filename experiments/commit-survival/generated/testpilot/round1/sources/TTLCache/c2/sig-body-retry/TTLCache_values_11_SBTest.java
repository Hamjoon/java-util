package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link TTLCache}.
 */
public class TTLCache_values_11_SBTest {

    @Test
    public void testValues() {
        // Create a TTLCache with a modest size and a long TTL so nothing expires during the test.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 60_000L); // 60 seconds TTL

        // Populate the cache with a few entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the collection of values.
        Collection<Integer> values = cache.values();

        // Verify that the collection contains exactly the values we inserted.
        assertEquals("The number of values returned should match the number of entries added.", 3, values.size());
        assertThat("The values collection should contain all inserted values, in any order.",
                values, Matchers.containsInAnyOrder(1, 2, 3));
    }
}
