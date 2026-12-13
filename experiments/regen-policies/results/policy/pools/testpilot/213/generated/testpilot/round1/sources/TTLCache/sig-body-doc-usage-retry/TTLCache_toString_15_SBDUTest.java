package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TTLCache#toString()} implementation.
 */
public class TTLCache_toString_15_SBDUTest {

    @Test
    public void testToString() {
        // ----- empty cache -------------------------------------------------
        TTLCache<String, Integer> emptyCache = new TTLCache<String, Integer>();
        String emptyString = emptyCache.toString();
        assertEquals("Empty cache should be represented as {}", "{}", emptyString);

        // ----- cache with entries -------------------------------------------
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        String result = cache.toString();

        // Basic structural checks
        assertTrue("Result must start with '{'", result.startsWith("{"));
        assertTrue("Result must end with '}'", result.endsWith("}"));

        // All key‑value pairs must be present (order is not guaranteed)
        assertTrue("Result must contain alpha=1", result.contains("alpha=1"));
        assertTrue("Result must contain beta=2", result.contains("beta=2"));
        assertTrue("Result must contain gamma=3", result.contains("gamma=3"));

        // The number of commas should be one less than the number of entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly 2 commas for 3 entries", 2, commaCount);

        // Ensure no stray characters outside the braces
        String inner = result.substring(1, result.length() - 1).trim();
        assertFalse("Inner representation should not be empty", inner.isEmpty());

        // Verify that the string can be parsed back into the same key‑value pairs
        String[] pairs = inner.split(",\\s*");
        assertEquals("Should have three key‑value pairs", 3, pairs.length);
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            assertEquals("Each pair must contain exactly one '='", 2, kv.length);
            String key = kv[0];
            String value = kv[1];
            // Simple sanity check that the key exists in the cache and maps to the same value
            assertTrue("Cache should contain key " + key, cache.containsKey(key));
            assertEquals("Value for key " + key + " should match", cache.get(key).toString(), value);
        }
    }
}
