package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDTest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1. Verify the representation of an empty map is exactly "{}"
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> emptyMap =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
                    // No additional implementation required for this test.
                };

        assertEquals("Empty map should render as {}", "{}", emptyMap.toString());

        // --------------------------------------------------------------------
        // 2. Populate the map with several entries and verify the string format.
        //    The order of entries is not guaranteed for a ConcurrentHashMap,
        //    therefore we compare the set of "key=value" tokens.
        // --------------------------------------------------------------------
        emptyMap.put("alpha", 10);
        emptyMap.put("beta", 20);
        emptyMap.put("gamma", 30);

        String result = emptyMap.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Extract the inner comma‑separated tokens
        String inner = result.substring(1, result.length() - 1).trim();
        assertFalse("Result should contain entries", inner.isEmpty());

        String[] tokensArray = inner.split(",\\s*");
        Set<String> tokens = new HashSet<>(Arrays.asList(tokensArray));

        Set<String> expected = new HashSet<>(Arrays.asList(
                "alpha=10",
                "beta=20",
                "gamma=30"
        ));

        assertEquals("Map string should contain exactly the expected key=value pairs",
                expected, tokens);
    }
}
