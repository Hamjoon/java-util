package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link LockingLRUCacheStrategy#toString()} implementation.
 */
public class LockingLRUCacheStrategy_toString_14_SBUTest {

    @Test
    public void testToString() {
        // Create a cache with a small capacity – the capacity is not relevant for the toString test.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // 1. Empty cache should render as "{}"
        assertEquals("{}", cache.toString());

        // 2. Populate the cache with two entries.
        cache.put("a", 1);
        cache.put("b", 2);

        // 3. Retrieve the string representation.
        String representation = cache.toString();

        // 4. Basic structural checks.
        assertTrue("String should start with '{' and end with '}'",
                representation.startsWith("{") && representation.endsWith("}"));

        // 5. Both key‑value pairs must be present (order is not guaranteed).
        assertThat(representation, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));

        // 6. Verify that the two entries are separated by a comma and a space.
        //    Accept either order: "{a=1, b=2}" or "{b=2, a=1}".
        String regex = "\\{\\s*(a=1\\s*,\\s*b=2|b=2\\s*,\\s*a=1)\\s*\\}";
        assertThat("Representation should contain a single comma separator", representation,
                Matchers.matchesPattern(regex));
    }
}
