package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_31_SBDUTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return the constant EMPTY (i.e., "")
        assertEquals("Expected empty string for null input", "", StringUtilities.trimToEmpty(null));

        // Input with only whitespace should be trimmed to empty string
        assertEquals("Expected empty string for whitespace-only input", "", StringUtilities.trimToEmpty("   \t\n  "));

        // Input with leading and trailing whitespace should be trimmed
        assertEquals("Expected trimmed value", "text", StringUtilities.trimToEmpty("  text  "));

        // Input without any surrounding whitespace should be returned unchanged
        assertEquals("Expected unchanged value", "alreadyTrimmed", StringUtilities.trimToEmpty("alreadyTrimmed"));

        // Verify that the method never returns null for any input
        String[] testValues = {null, "", " ", "  abc  ", "xyz"};
        for (String val : testValues) {
            assertNotNull("trimToEmpty must never return null", StringUtilities.trimToEmpty(val));
        }
    }
}
