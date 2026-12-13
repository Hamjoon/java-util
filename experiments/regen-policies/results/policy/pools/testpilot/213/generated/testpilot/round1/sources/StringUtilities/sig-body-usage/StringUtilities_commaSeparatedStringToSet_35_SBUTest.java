package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class StringUtilities_commaSeparatedStringToSet_35_SBUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Null input should yield an empty set
        assertTrue(StringUtilities.commaSeparatedStringToSet(null).isEmpty());

        // Empty string should yield an empty set
        assertTrue(StringUtilities.commaSeparatedStringToSet("").isEmpty());

        // Whitespace‑only string should yield an empty set
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());

        // Simple comma‑separated values
        Set<String> result = StringUtilities.commaSeparatedStringToSet("a,b,c");
        assertEquals(3, result.size());
        assertThat(result, Matchers.containsInAnyOrder("a", "b", "c"));

        // Values with surrounding whitespace are trimmed
        result = StringUtilities.commaSeparatedStringToSet("  foo , bar ,baz  ");
        assertEquals(3, result.size());
        assertThat(result, Matchers.containsInAnyOrder("foo", "bar", "baz"));

        // Empty elements (consecutive commas or commas with only spaces) are ignored
        result = StringUtilities.commaSeparatedStringToSet("x,,y, ,z");
        assertEquals(3, result.size());
        assertThat(result, Matchers.containsInAnyOrder("x", "y", "z"));

        // Duplicate entries are collapsed by the Set; case is preserved (method is case‑sensitive)
        result = StringUtilities.commaSeparatedStringToSet("dup,dup, DUP ");
        assertEquals(2, result.size());
        assertTrue(result.contains("dup"));
        assertTrue(result.contains("DUP"));
    }
}
