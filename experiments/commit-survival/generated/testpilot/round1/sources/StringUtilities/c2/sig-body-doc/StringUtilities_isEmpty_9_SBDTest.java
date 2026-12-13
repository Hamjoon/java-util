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
        // Null should be considered empty (as per typical utility behavior)
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string is empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Whitespace-only strings are considered empty
        assertTrue("whitespace-only string should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline whitespace should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Strings containing non‑whitespace characters are not empty
        assertFalse("single non‑whitespace character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("mixed whitespace and characters should not be empty", StringUtilities.isEmpty(" a "));
        assertFalse("regular word should not be empty", StringUtilities.isEmpty("test"));
    }
}
