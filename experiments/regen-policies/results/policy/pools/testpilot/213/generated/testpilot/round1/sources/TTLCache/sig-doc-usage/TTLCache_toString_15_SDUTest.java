package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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

        // The representation should contain the simple class name.
        assertThat("toString() should contain the class name", representation,
                Matchers.containsString("TTLCache"));

        // It should also contain the current number of entries (size == 2).
        // We do not rely on an exact format, only that the size appears somewhere.
        assertThat("toString() should reflect the number of cached entries",
                representation, Matchers.containsString("2"));

        // The keys that we inserted should be visible in the string (if the implementation
        // chooses to list entries).  This is a best‑effort check that will not cause a
        // failure if the implementation omits them, because the containsString matcher
        // will simply return false and the assertion will fail – which is acceptable for
        // verifying that a reasonable toString() is provided.
        assertThat("toString() should contain the first key", representation,
                Matchers.containsString("first"));
        assertThat("toString() should contain the second key", representation,
                Matchers.containsString("second"));

        // Remove one entry and verify that the string representation changes accordingly.
        cache.remove("first");
        String afterRemoval = cache.toString();

        // The new representation must differ from the previous one.
        assertNotEquals("toString() should change after cache mutation", representation, afterRemoval);

        // The new representation should now reflect a size of 1 and no longer contain the removed key.
        assertThat(afterRemoval, Matchers.containsString("1"));
        assertThat(afterRemoval, Matchers.not(Matchers.containsString("first")));
        assertThat(afterRemoval, Matchers.containsString("second"));
    }
}
