package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactSet_toString_16_SBTest {

    @Test
    public void testToString() {
        // Test empty set representation
        CompactSet<String> emptySet = new CompactSet<>();
        assertEquals("[]", emptySet.toString());

        // Test non‑empty set representation
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        String result = set.toString();

        // Verify the format and content
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("["),
                Matchers.endsWith("]"),
                Matchers.containsString("alpha"),
                Matchers.containsString("beta"),
                Matchers.containsString("gamma")
        ));

        // Verify that there are exactly three elements separated by commas
        // (allowing any order that a Set might produce)
        String[] parts = result.substring(1, result.length() - 1).split("\\s*,\\s*");
        assertEquals(3, parts.length);
        assertTrue(java.util.Arrays.asList(parts).containsAll(java.util.Arrays.asList("alpha", "beta", "gamma")));
    }
}
