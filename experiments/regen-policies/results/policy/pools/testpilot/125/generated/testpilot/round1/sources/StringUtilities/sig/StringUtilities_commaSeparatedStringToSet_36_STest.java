package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link StringUtilities#commaSeparatedStringToSet(String)}.
 */
public class StringUtilities_commaSeparatedStringToSet_36_STest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Null input should yield an empty set (not null)
        Set<String> nullResult = StringUtilities.commaSeparatedStringToSet(null);
        assertNotNull("Result for null input must not be null", nullResult);
        assertTrue("Result for null input must be empty", nullResult.isEmpty());

        // Empty string input should also yield an empty set
        Set<String> emptyResult = StringUtilities.commaSeparatedStringToSet("");
        assertNotNull("Result for empty string must not be null", emptyResult);
        assertTrue("Result for empty string must be empty", emptyResult.isEmpty());

        // Simple comma‑separated values
        Set<String> simple = StringUtilities.commaSeparatedStringToSet("a,b,c");
        assertEquals("Simple CSV should contain three elements", 3, simple.size());
        assertThat(simple, Matchers.containsInAnyOrder("a", "b", "c"));

        // Values with surrounding whitespace should be trimmed
        Set<String> trimmed = StringUtilities.commaSeparatedStringToSet("  a ,  b ,c  ");
        assertEquals("Whitespace‑trimmed CSV should contain three elements", 3, trimmed.size());
        assertThat(trimmed, Matchers.containsInAnyOrder("a", "b", "c"));

        // Duplicate entries should be eliminated (set semantics)
        Set<String> duplicates = StringUtilities.commaSeparatedStringToSet("a,a,b");
        assertEquals("Duplicate entries must be removed", 2, duplicates.size());
        assertThat(duplicates, Matchers.containsInAnyOrder("a", "b"));

        // Empty tokens (consecutive commas) should be ignored
        Set<String> emptyTokens = StringUtilities.commaSeparatedStringToSet("a,,b, ,c");
        assertEquals("Empty tokens should be ignored", 3, emptyTokens.size());
        assertThat(emptyTokens, Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
