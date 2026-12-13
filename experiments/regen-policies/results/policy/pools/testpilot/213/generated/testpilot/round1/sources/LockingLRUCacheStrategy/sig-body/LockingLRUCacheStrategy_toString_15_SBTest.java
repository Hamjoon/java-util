package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a cache with a small capacity; the exact capacity is not important for toString()
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // 1. Empty cache should produce "{}"
        assertEquals("Empty cache should be represented as {}", "{}", cache.toString());

        // 2. Populate the cache with a few entries
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Capture the string representation
        String representation = cache.toString();

        // Verify the representation starts with '{' and ends with '}'
        assertTrue("String should start with '{'", representation.startsWith("{"));
        assertTrue("String should end with '}'", representation.endsWith("}"));

        // Verify that each key/value pair appears exactly once
        assertThat(representation, both(containsString("alpha=1"))
                                   .and(containsString("beta=2"))
                                   .and(containsString("gamma=3")));

        // Verify that there is no trailing comma before the closing brace
        // The pattern ", }" would indicate a trailing comma; it must not be present.
        assertFalse("Representation must not contain a trailing comma before the closing brace",
                representation.matches(".*?, \\}$"));

        // Verify that the number of commas equals the number of entries minus one
        int commaCount = representation.length() - representation.replace(",", "").length();
        assertEquals("There should be exactly two commas for three entries", 2, commaCount);
    }
}
