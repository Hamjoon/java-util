package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link TTLCache}.
 */
public class TTLCache_toString_15_SBUTest {

    @Test
    public void testToString() {
        // ----- empty cache -------------------------------------------------
        TTLCache<String, Integer> emptyCache = new TTLCache<String, Integer>();
        assertEquals("{}", emptyCache.toString());

        // ----- cache with entries -----------------------------------------
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("alpha", 10);
        cache.put("beta", 20);

        String result = cache.toString();

        // basic sanity checks
        assertNotNull(result);
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));
        assertTrue("Result should contain a comma separating entries", result.contains(","));

        // verify that both key‑value pairs appear (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=20")
        ));
    }
}
