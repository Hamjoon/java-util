package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_4_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null – should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Identical strings
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Same letters, different case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // Whitespace strings
        assertTrue(StringUtilities.equalsIgnoreCase(" ", " "));

        // Completely different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Different lengths
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));

        // Unicode characters with case differences
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));

        // Null vs empty – should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, ""));

        // Additional Hamcrest assertion
        assertThat(StringUtilities.equalsIgnoreCase("Test", "tESt"), Matchers.is(true));
    }
}
