package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#toString()}.
 */
public class CompactMap_toString_12_STest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());

        // Map with two entries – verify format and content
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);

        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("one=1"),
                Matchers.containsString("two=2")
        ));

        // There should be exactly one comma separating the two entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("Expected exactly one comma between two entries", 1, commaCount);
    }
}
