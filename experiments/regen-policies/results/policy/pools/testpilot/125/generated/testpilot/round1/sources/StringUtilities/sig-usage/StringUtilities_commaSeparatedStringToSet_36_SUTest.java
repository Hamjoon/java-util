package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;
import java.util.Arrays;

/**
 * Tests for {@link StringUtilities#commaSeparatedStringToSet(String)}.
 */
public class StringUtilities_commaSeparatedStringToSet_36_SUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Simple comma‑separated values
        Set<String> simple = StringUtilities.commaSeparatedStringToSet("a,b,c");
        assertEquals("Expected three elements", 3, simple.size());
        assertTrue("Set should contain a, b, c", simple.containsAll(Arrays.asList("a", "b", "c")));

        // Values with surrounding whitespace – they should be trimmed
        Set<String> spaced = StringUtilities.commaSeparatedStringToSet(" a , b ,c ");
        assertEquals("Whitespace should be ignored, still three elements", 3, spaced.size());
        assertTrue("Set should contain trimmed a, b, c", spaced.containsAll(Arrays.asList("a", "b", "c")));

        // Empty string should yield an empty set
        Set<String> empty = StringUtilities.commaSeparatedStringToSet("");
        assertTrue("Empty input should produce an empty set", empty.isEmpty());

        // Null input should also produce an empty set (defensive behavior)
        Set<String> nullInput = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Null input should produce an empty set", nullInput.isEmpty());
    }
}
