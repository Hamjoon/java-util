package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#isEmpty(String)}.
 */
public class StringUtilities_isEmpty_9_SBTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty/whitespace
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings that contain only whitespace characters
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab only should be empty", StringUtilities.isEmpty("\t"));
        assertTrue("newline only should be empty", StringUtilities.isEmpty("\n"));
        assertTrue("mixed whitespace should be empty", StringUtilities.isEmpty(" \t\r\n "));

        // Strings that contain non‑whitespace characters should not be empty
        assertFalse("single non‑whitespace character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading whitespace but a character should not be empty", StringUtilities.isEmpty(" a"));
        assertFalse("string with trailing whitespace but a character should not be empty", StringUtilities.isEmpty("a "));
        assertFalse("string with internal whitespace should not be empty", StringUtilities.isEmpty("a b"));
    }
}
