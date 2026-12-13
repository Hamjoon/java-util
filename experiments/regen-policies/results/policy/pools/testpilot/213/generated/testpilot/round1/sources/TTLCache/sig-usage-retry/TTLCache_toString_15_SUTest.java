package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 * The test verifies that the string representation:
 * <ul>
 *   <li>is never {@code null}</li>
 *   <li>contains the simple class name {@code TTLCache}</li>
 *   <li>reflects the current size of the cache</li>
 *   <li>includes keys and values that are present in the cache</li>
 *   <li>does not contain entries that have been removed</li>
 * </ul>
 */
public class TTLCache_toString_15_SUTest {

    @Test
    public void testToString() {
        // Create a cache with a generous capacity and TTL (the exact constructor signature
        // may vary; the default constructor is also supported). The test does not depend
        // on expiration semantics, only on insertion/removal.
        TTLCache<String, String> cache = new TTLCache<String, String>();

        // Populate the cache with two entries.
        cache.put("alpha", "A");
        cache.put("beta",  "B");

        // Verify the basic contract of toString().
        String representation = cache.toString();
        assertNotNull("toString() must not return null", representation);
        assertThat("Representation should contain the class name",
                representation, Matchers.containsString("TTLCache"));
        assertThat("Representation should contain the current size",
                representation, Matchers.containsString(Integer.toString(cache.size())));
        assertThat("Representation should contain the first key",
                representation, Matchers.containsString("alpha"));
        assertThat("Representation should contain the first value",
                representation, Matchers.containsString("A"));
        assertThat("Representation should contain the second key",
                representation, Matchers.containsString("beta"));
        assertThat("Representation should contain the second value",
                representation, Matchers.containsString("B"));

        // Remove one entry and verify that the string no longer mentions it,
        // while still reflecting the updated size.
        cache.remove("alpha");
        representation = cache.toString();

        assertThat("After removal, representation should reflect new size",
                representation, Matchers.containsString(Integer.toString(cache.size())));
        assertThat("Removed key should no longer appear in the representation",
                representation, Matchers.not(Matchers.containsString("alpha")));
        assertThat("Removed value should no longer appear in the representation",
                representation, Matchers.not(Matchers.containsString("A")));

        // The remaining entry must still be present.
        assertThat("Remaining key must still appear",
                representation, Matchers.containsString("beta"));
        assertThat("Remaining value must still appear",
                representation, Matchers.containsString("B"));
    }
}
