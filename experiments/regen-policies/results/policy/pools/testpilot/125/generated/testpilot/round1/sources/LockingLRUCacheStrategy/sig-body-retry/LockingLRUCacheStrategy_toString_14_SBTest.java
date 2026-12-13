package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_14_SBTest {

    @Test
    public void testToString() {
        // ----- empty cache -------------------------------------------------
        // LockingLRUCacheStrategy does not have a zero‑argument constructor;
        // it requires an initial capacity (the exact value is irrelevant for the test).
        LockingLRUCacheStrategy<String, Integer> emptyCache = new LockingLRUCacheStrategy<>(10);
        assertEquals("{}", emptyCache.toString());

        // ----- cache with several entries ---------------------------------
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.put("gamma", 30);

        String result = cache.toString();

        // Basic structural checks
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Strip the surrounding braces and split the remaining string
        String inner = result.substring(1, result.length() - 1);
        String[] parts = inner.isEmpty() ? new String[0] : inner.split(", ");

        // Verify we have exactly three key‑value pairs
        assertEquals("Expected three entries in the string representation", 3, parts.length);

        // Verify each expected key=value pair is present (order is not asserted)
        Set<String> expected = new HashSet<>(Arrays.asList("alpha=10", "beta=20", "gamma=30"));
        Set<String> actual = new HashSet<>(Arrays.asList(parts));
        assertEquals("String representation does not contain the expected key/value pairs", expected, actual);
    }
}
