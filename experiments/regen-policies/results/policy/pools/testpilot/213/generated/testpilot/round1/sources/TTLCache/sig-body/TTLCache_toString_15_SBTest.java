package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a TTLCache with a generous TTL so entries stay alive for the duration of the test
        TTLCache<String, Integer> cache = new TTLCache<>(10000L); // 10 seconds TTL

        // Populate the cache with a few distinct entries
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Obtain the string representation
        String result = cache.toString();

        // Basic structural checks
        assertNotNull("toString() should not return null", result);
        assertTrue("String should start with '{'", result.startsWith("{"));
        assertTrue("String should end with '}'", result.endsWith("}"));

        // Verify that each key‑value pair appears in the output
        assertTrue("Result should contain 'alpha=1'", result.contains("alpha=1"));
        assertTrue("Result should contain 'beta=2'", result.contains("beta=2"));
        assertTrue("Result should contain 'gamma=3'", result.contains("gamma=3"));

        // Ensure that the pairs are separated by a comma and a space when more than one entry exists
        // (the exact order is not guaranteed, so we just check the delimiter count)
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly two commas separating three entries", 2, commaCount);
    }
}
