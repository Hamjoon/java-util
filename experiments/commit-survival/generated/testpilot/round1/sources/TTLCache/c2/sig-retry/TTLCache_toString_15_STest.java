package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TTLCache#toString()} implementation.
 */
public class TTLCache_toString_15_STest {

    @Test
    public void testToString() {
        // Create a TTLCache with a generous TTL so entries stay alive for the duration of the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, 10);
        // Populate the cache with a couple of entries
        cache.put("alpha", 1);
        cache.put("beta", 2);

        // Obtain the string representation
        String representation = cache.toString();

        // Basic sanity checks
        assertNotNull("toString() should never return null", representation);
        assertFalse("toString() should not be empty", representation.isEmpty());

        // The representation should look like a map (e.g., "{alpha=1, beta=2}")
        assertTrue("String should start with '{'", representation.startsWith("{"));
        assertTrue("String should end with '}'", representation.endsWith("}"));

        // The representation should contain the key/value pairs that were inserted
        assertThat("String should contain the first entry", representation, Matchers.containsString("alpha=1"));
        assertThat("String should contain the second entry", representation, Matchers.containsString("beta=2"));
    }
}
