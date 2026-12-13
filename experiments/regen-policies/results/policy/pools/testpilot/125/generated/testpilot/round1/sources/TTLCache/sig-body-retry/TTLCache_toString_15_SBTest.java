package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TTLCache_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a cache with a very large TTL so entries effectively never expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(Long.MAX_VALUE);

        // Empty cache should produce "{}"
        assertEquals("{}", cache.toString());

        // Populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);

        String result = cache.toString();

        // Basic structural checks
        assertTrue("Result should start with '{' and end with '}'",
                result.startsWith("{") && result.endsWith("}"));

        // Both entries must appear (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2")
        ));

        // When more than one entry a comma and space should separate them
        assertThat(result, Matchers.containsString(", "));
    }
}
