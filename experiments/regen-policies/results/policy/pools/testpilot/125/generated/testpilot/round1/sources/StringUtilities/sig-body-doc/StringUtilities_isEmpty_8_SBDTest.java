package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_isEmpty_8_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // strings that contain only whitespace characters should be considered empty
        assertTrue("whitespace only (space) should be empty", StringUtilities.isEmpty("   "));
        assertTrue("whitespace only (tab) should be empty", StringUtilities.isEmpty("\t"));
        assertTrue("whitespace only (newline) should be empty", StringUtilities.isEmpty("\n"));
        assertTrue("mixed whitespace should be empty", StringUtilities.isEmpty(" \t\r\n "));

        // non‑empty strings should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading whitespace but content should not be empty", StringUtilities.isEmpty("  a"));
        assertFalse("string with trailing whitespace but content should not be empty", StringUtilities.isEmpty("a  "));
        assertFalse("string with internal whitespace but content should not be empty", StringUtilities.isEmpty("a b"));
        assertFalse("numeric string should not be empty", StringUtilities.isEmpty("123"));
        assertFalse("symbol string should not be empty", StringUtilities.isEmpty("@#$%"));
    }
}
