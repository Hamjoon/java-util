package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LockingLRUCacheStrategy}.
 * The test verifies both the empty‑cache representation and the representation
 * after a few entries have been added.  The order of entries is not asserted
 * because the LRU ordering is an implementation detail; instead we assert that
 * each expected key/value pair appears and that the overall format is correct.
 */
public class LockingLRUCacheStrategy_toString_14_SBTest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1. Empty cache should produce "{}"
        // --------------------------------------------------------------------
        // The strategy requires a maximum size; 10 is more than enough for this test.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);
        assertEquals("Empty cache string representation", "{}", cache.toString());

        // --------------------------------------------------------------------
        // 2. Populate the cache and verify the string format
        // --------------------------------------------------------------------
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.put("gamma", 30);

        String representation = cache.toString();

        // Basic structural checks
        assertThat("String should start with '{'", representation, Matchers.startsWith("{"));
        assertThat("String should end with '}'", representation, Matchers.endsWith("}"));

        // All inserted entries must appear (order is not guaranteed)
        assertThat("Must contain first entry", representation, Matchers.containsString("alpha=10"));
        assertThat("Must contain second entry", representation, Matchers.containsString("beta=20"));
        assertThat("Must contain third entry", representation, Matchers.containsString("gamma=30"));

        // No trailing comma before the closing brace
        assertFalse("Should not have a trailing comma before '}'",
                representation.matches(".*?, \\}$"));
    }
}
