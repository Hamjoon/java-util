package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentSet_toString_3_STest {

    @Test
    public void testToString() {
        // Test empty set representation
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        assertEquals("[]", emptySet.toString());

        // Test non‑empty set representation
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(42);
        set.add(7);
        set.add(19);

        String result = set.toString();

        // Basic format checks
        assertThat(result, Matchers.startsWith("["));
        assertThat(result, Matchers.endsWith("]"));

        // Ensure all elements appear in the string representation
        assertThat(result, Matchers.containsString("42"));
        assertThat(result, Matchers.containsString("7"));
        assertThat(result, Matchers.containsString("19"));

        // Ensure commas separate elements (at least two commas for three elements)
        int commaCount = result.length() - result.replace(",", "").length();
        assertTrue("Expected at least two commas separating three elements", commaCount >= 2);
    }
}
