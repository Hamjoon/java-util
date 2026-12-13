package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactMap#toString()} implementation.
 */
public class CompactMap_toString_13_SDUTest {

    @Test
    public void testToString() {
        // Empty map should be represented by "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should render as {}", "{}", empty.toString());

        // Populate the map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullKey", null);
        map.put(null, 99);   // CompactMap allows null keys/values

        String result = map.toString();

        // Basic structural checks
        assertThat("Result should start with '{' and end with '}'",
                result, Matchers.allOf(Matchers.startsWith("{"), Matchers.endsWith("}")));

        // Verify that each key‑value pair appears in the string representation
        assertThat(result, Matchers.allOf(
                Matchers.containsString("one=1"),
                Matchers.containsString("two=2"),
                Matchers.containsString("nullKey=null"),
                Matchers.containsString("null=99")
        ));

        // Ensure that entries are separated by a comma and a space
        // The exact order is not guaranteed, so we just check that there are three separators
        int separatorCount = (result.length() - result.replace(", ", "").length()) / 2;
        assertEquals("There should be three \", \" separators for four entries", 3, separatorCount);
    }
}
