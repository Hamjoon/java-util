package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_15_SBUTest {

    @Test
    public void testToString() {
        // Create a cache with a small capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // 1. Verify the string representation of an empty cache.
        assertEquals("{}", cache.toString());

        // 2. Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // 3. Capture the string representation.
        String result = cache.toString();

        // 4. Basic format checks.
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'",   result.endsWith("}"));

        // 5. Verify that each entry appears exactly once.
        assertTrue("Missing entry 'one=1'",   result.contains("one=1"));
        assertTrue("Missing entry 'two=2'",   result.contains("two=2"));
        assertTrue("Missing entry 'three=3'", result.contains("three=3"));

        // 6. Verify the correct number of separators (commas) for three entries.
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly two commas separating three entries", 2, commaCount);
    }
}
