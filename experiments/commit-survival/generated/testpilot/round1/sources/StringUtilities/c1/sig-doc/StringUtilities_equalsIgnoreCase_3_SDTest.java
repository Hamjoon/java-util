package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#equalsIgnoreCase(CharSequence, CharSequence)}.
 */
public class StringUtilities_equalsIgnoreCase_3_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Same content, same case → true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Same content, different case → true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // Different content → false
        assertFalse(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld!"));
        assertFalse(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorle"));

        // Different lengths → false
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));

        // Using other CharSequence implementations
        CharSequence sb1 = new StringBuilder("CaseInsensitive");
        CharSequence sb2 = new StringBuffer("caseinsensitive");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertFalse(StringUtilities.equalsIgnoreCase("", " "));
        assertFalse(StringUtilities.equalsIgnoreCase(" ", ""));

        // Unicode characters with case mapping
        assertTrue(StringUtilities.equalsIgnoreCase("İstanbul", "i̇stanbul")); // Turkish dotted I
        assertTrue(StringUtilities.equalsIgnoreCase("\u00DF", "\u00DF")); // German sharp s (no case)

        // Verify that the method does not modify the inputs (especially mutable CharSequences)
        CharSequence mutable = new StringBuilder("Mutable");
        StringUtilities.equalsIgnoreCase(mutable, "mutable");
        assertEquals("Mutable", mutable.toString());
    }
}
