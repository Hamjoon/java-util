package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class StringUtilities_commaSeparatedStringToSet_36_SBUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Null input should yield an empty set
        Set<String> nullResult = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(nullResult.isEmpty());

        // Empty or whitespace‑only strings should also yield an empty set
        assertTrue(StringUtilities.commaSeparatedStringToSet("").isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());

        // Normal comma‑separated values
        Set<String> simple = StringUtilities.commaSeparatedStringToSet("a,b,c");
        assertEquals(3, simple.size());
        assertThat(simple, Matchers.containsInAnyOrder("a", "b", "c"));

        // Values with surrounding whitespace and duplicates
        Set<String> complex = StringUtilities.commaSeparatedStringToSet("  a , b ,c , a ,  d  ,");
        // The trailing comma creates an empty token which should be filtered out
        assertEquals(4, complex.size());
        assertThat(complex, Matchers.containsInAnyOrder("a", "b", "c", "d"));
    }
}
