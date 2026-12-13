package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 */
public class TTLCache_toString_15_SBDTest {

    @Test
    public void testToString() {
        // Create a TTLCache with a generous TTL so entries stay alive for the duration of the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a couple of entries.
        cache.put("alpha", 42);
        cache.put("beta", 7);

        // Obtain the string representation.
        String result = cache.toString();

        // Verify the basic structure of the string.
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Verify that both entries appear (order is not guaranteed).
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=42"),
                Matchers.containsString("beta=7")
        ));

        // Verify that the string does not contain any unexpected characters.
        // The only characters allowed are braces, commas, spaces, equals signs and the key/value literals.
        assertThat(result, Matchers.matchesPattern("\\{(?:[a-zA-Z0-9]+=[0-9]+)(?:, [a-zA-Z0-9]+=[0-9]+)*\\}"));
    }
}
