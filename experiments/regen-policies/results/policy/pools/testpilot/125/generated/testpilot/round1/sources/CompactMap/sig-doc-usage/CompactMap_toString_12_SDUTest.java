package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactMap#toString()} implementation.
 */
public class CompactMap_toString_12_SDUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());

        // Populate map with a mixture of normal, null key and null value entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", null);
        map.put(null, 30);

        // The string must be wrapped in braces
        String result = map.toString();
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that each key‑value pair appears in the output in the expected "key=value" format
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=null"),
                Matchers.containsString("null=30")
        ));

        // Ensure that the number of commas matches the number of entries minus one
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly two commas for three entries", 2, commaCount);
    }
}
