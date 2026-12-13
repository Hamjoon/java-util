package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 */
public class TTLCache_toString_15_SDUTest {

    @Test
    public void testToString() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a couple of entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Capture the string representation.
        String representation = cache.toString();

        // Basic sanity checks – the string must be non‑null and non‑empty.
        assertNotNull("toString() must not return null", representation);
        assertFalse("toString() must not return an empty string", representation.trim().isEmpty());

        // The representation should contain the entries in map‑style format.
        assertThat("toString() should contain the first entry", representation, containsString("first=1"));
        assertThat("toString() should contain the second entry", representation, containsString("second=2"));

        // Remove one entry and verify that the string representation changes accordingly.
        cache.remove("first");
        String afterRemoval = cache.toString();

        // The new representation must differ from the previous one.
        assertNotEquals("toString() should change after cache mutation", representation, afterRemoval);

        // The new representation should no longer contain the removed entry
        // and should still contain the remaining entry.
        assertThat("after removal should not contain the first entry", afterRemoval, not(containsString("first=1")));
        assertThat("after removal should still contain the second entry", afterRemoval, containsString("second=2"));
    }
}
