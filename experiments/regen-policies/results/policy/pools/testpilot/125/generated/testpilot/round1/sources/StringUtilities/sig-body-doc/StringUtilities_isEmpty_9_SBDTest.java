package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null input should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters should be considered empty
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline only should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Strings containing non‑whitespace characters should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with mixed whitespace and characters should not be empty", StringUtilities.isEmpty("  a  "));
        assertFalse("string with punctuation should not be empty", StringUtilities.isEmpty("!@#"));
    }
}
