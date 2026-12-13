package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_toString_13_SBUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());

        // Populate map with several entries, including a null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", null);
        map.put("c", 3);

        String result = map.toString();

        // Basic structural checks
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // Verify that each entry appears in the string representation
        assertThat(result, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=null"),
                Matchers.containsString("c=3")
        ));

        // There should be exactly two commas for three entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("Incorrect number of commas in map string", 2, commaCount);
    }
}
