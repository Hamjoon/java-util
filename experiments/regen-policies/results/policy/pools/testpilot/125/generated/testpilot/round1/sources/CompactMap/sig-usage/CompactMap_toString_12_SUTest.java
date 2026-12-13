package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactMap#toString()} implementation.
 */
public class CompactMap_toString_12_SUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString());

        // Populate the map with a mixture of values, including a null
        map.put("alpha", 10);
        map.put("beta", null);
        map.put("gamma", 30);

        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Verify that each entry appears in the string representation
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=null"),
                Matchers.containsString("gamma=30")
        ));

        // The representation should contain exactly two commas (three entries)
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals(2, commaCount);
    }
}
