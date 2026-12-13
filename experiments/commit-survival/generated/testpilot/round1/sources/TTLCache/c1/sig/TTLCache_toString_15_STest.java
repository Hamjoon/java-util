package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 */
public class TTLCache_toString_15_STest {

    @Test
    public void testToString() {
        // Create a TTLCache with a generous TTL so entries stay alive for the duration of the test.
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a few distinct entries.
        cache.put("alpha", "A");
        cache.put("beta",  "B");
        cache.put("gamma", "C");

        // Obtain the string representation.
        String representation = cache.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", representation);
        assertFalse("toString() must not be empty", representation.isEmpty());

        // The representation should contain the class name (or a recognizable identifier).
        assertThat("String should contain the cache class name",
                representation, Matchers.containsString(TTLCache.class.getSimpleName()));

        // Verify that each key/value pair appears in the output.
        assertThat("Representation should contain key 'alpha'", representation, Matchers.containsString("alpha"));
        assertThat("Representation should contain value 'A'",    representation, Matchers.containsString("A"));
        assertThat("Representation should contain key 'beta'",  representation, Matchers.containsString("beta"));
        assertThat("Representation should contain value 'B'",  representation, Matchers.containsString("B"));
        assertThat("Representation should contain key 'gamma'", representation, Matchers.containsString("gamma"));
        assertThat("Representation should contain value 'C'",   representation, Matchers.containsString("C"));

        // Optionally, ensure the size reported (if any) matches the number of entries.
        // Many toString implementations include the size, e.g., "size=3". Guard against false positives.
        if (representation.matches(".*\\bsize\\s*=\\s*\\d+.*")) {
            assertThat("Reported size should be 3", representation, Matchers.containsString("size=3"));
        }
    }
}
