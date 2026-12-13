package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link SystemUtilities#getEnvironmentVariables(java.util.function.Predicate)}.
 */
public class SystemUtilities_getEnvironmentVariables_11_SBUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Null predicate should return a non‑null map containing *all* environment variables.
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull("Map returned for null predicate must not be null", allVars);
        // The map may be empty on a very constrained environment, but it must be a map instance.
        // No further assertions are made about its contents because they are platform dependent.

        // 2. Predicate that always returns false must yield an empty map.
        Map<String, String> none = SystemUtilities.getEnvironmentVariables(key -> false);
        assertNotNull("Map returned for always‑false predicate must not be null", none);
        assertTrue("Map should be empty when predicate never matches", none.isEmpty());

        // 3. Predicate that matches a known key (if any) should return exactly that entry.
        // Pick the first key from the real environment (if one exists) to avoid platform‑specific assumptions.
        String anyKey = System.getenv().keySet().stream().findFirst().orElse(null);
        if (anyKey != null) {
            Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(k -> k.equals(anyKey));
            assertThat("Filtered map should contain exactly the matched key",
                    filtered.keySet(), Matchers.contains(anyKey));
            assertEquals("Value for the matched key must be identical to System.getenv()",
                    System.getenv(anyKey), filtered.get(anyKey));
        }
    }
}
