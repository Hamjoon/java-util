package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 */
public class TTLCache_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a cache with a generous TTL so that entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000);

        // Empty cache should produce "{}"
        assertEquals("{}", cache.toString());

        // Populate the cache with two entries.
        cache.put("a", 1);
        cache.put("b", 2);

        // Capture the string representation.
        String result = cache.toString();

        // Verify the basic structure and that both entries appear (order is not guaranteed).
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));

        // When more than one entry is present a comma separator must be used.
        assertTrue("Expected a comma separating entries", result.contains(","));
    }
}
