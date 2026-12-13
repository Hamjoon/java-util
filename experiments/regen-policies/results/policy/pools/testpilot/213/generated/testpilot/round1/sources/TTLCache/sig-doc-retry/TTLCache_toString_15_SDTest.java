package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 */
public class TTLCache_toString_15_SDTest {

    @Test
    public void testToString() {
        // Create a cache and populate it with a couple of entries.
        TTLCache<String, String> cache = new TTLCache<String, String>();
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Obtain the string representation.
        String representation = cache.toString();

        // Basic sanity checks – the result must be non‑null and non‑empty.
        assertNotNull("toString() returned null", representation);
        assertFalse("toString() returned an empty string", representation.isEmpty());

        // The representation should contain the simple class name.
        assertThat("Missing class name", representation, Matchers.containsString("TTLCache"));

        // It should contain the keys and values we inserted.
        assertThat("Missing key1", representation, Matchers.containsString("key1"));
        assertThat("Missing key2", representation, Matchers.containsString("key2"));
        assertThat("Missing value1", representation, Matchers.containsString("value1"));
        assertThat("Missing value2", representation, Matchers.containsString("value2"));

        // If the implementation reports size, verify that it reflects the two entries.
        if (representation.matches(".*size\\s*=\\s*\\d+.*")) {
            assertThat("Incorrect size reported", representation, Matchers.containsString("size=2"));
        }
    }
}
