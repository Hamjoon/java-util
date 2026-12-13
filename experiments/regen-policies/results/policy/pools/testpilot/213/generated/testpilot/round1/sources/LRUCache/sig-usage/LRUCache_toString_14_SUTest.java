package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link LRUCache#toString()} implementation.
 */
public class LRUCache_toString_14_SUTest {

    @Test
    public void testToString() {
        // Create a cache with a modest capacity.
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Populate the cache with a few entries.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Obtain the string representation.
        String representation = cache.toString();

        // Basic sanity checks – the representation should not be null or empty.
        assertNotNull("toString() returned null", representation);
        assertFalse("toString() returned an empty string", representation.isEmpty());

        // The representation should contain the class name to make debugging easier.
        assertThat("Missing class identifier", representation, Matchers.containsString("LRUCache"));

        // All inserted keys and values should appear somewhere in the output.
        assertThat("Missing key 'alpha'", representation, Matchers.containsString("alpha"));
        assertThat("Missing key 'beta'", representation, Matchers.containsString("beta"));
        assertThat("Missing key 'gamma'", representation, Matchers.containsString("gamma"));
        assertThat("Missing value '1'", representation, Matchers.containsString("1"));
        assertThat("Missing value '2'", representation, Matchers.containsString("2"));
        assertThat("Missing value '3'", representation, Matchers.containsString("3"));

        // The size reported (if any) should be at least the number of inserted entries.
        // We tolerate any format, so we just look for the number "3".
        assertThat("Size information seems incorrect", representation, Matchers.containsString("3"));
    }
}
