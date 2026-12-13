package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompactMap_toString_12_STest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString());

        // Populate map with several entries, including a null key/value
        map.put("one", 1);
        map.put(null, null);
        map.put("two", 2);

        String result = map.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Verify each entry appears in the string representation
        assertThat(result, Matchers.containsString("one=1"));
        assertThat(result, Matchers.containsString("two=2"));
        assertThat(result, Matchers.containsString("null=null"));

        // There should be exactly two commas separating the three entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals(2, commaCount);
    }
}
