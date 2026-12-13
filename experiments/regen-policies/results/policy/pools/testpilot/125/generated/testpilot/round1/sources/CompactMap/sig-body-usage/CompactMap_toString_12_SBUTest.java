package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactMap#toString()} implementation.
 */
public class CompactMap_toString_12_SBUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        String emptyStr = empty.toString();
        assertEquals("Empty CompactMap should be represented as {}", "{}", emptyStr);

        // Populate a map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // All key‑value pairs must appear (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // The string should contain exactly three commas (i.e., three entries)
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly two commas separating three entries", 2, commaCount);
    }
}
