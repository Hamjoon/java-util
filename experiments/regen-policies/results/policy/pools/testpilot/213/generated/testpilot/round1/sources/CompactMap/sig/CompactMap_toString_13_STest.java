package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_toString_13_STest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString());

        // Populate with a couple of entries and verify format
        map.put("a", 1);
        map.put("b", 2);
        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));
        assertThat(result, Matchers.containsString("a=1"));
        assertThat(result, Matchers.containsString("b=2"));
        // Ensure entries are separated by a comma (order is not guaranteed)
        assertTrue(result.contains(","));

        // Add a null key and null value and verify they appear correctly
        map.put(null, null);
        String withNull = map.toString();
        assertThat(withNull, Matchers.containsString("null=null"));
    }
}
