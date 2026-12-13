package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_8_SBDUTest {

    @Test
    public void testIsEmpty() {
        // Null and empty cases
        assertTrue("null should be considered empty", StringUtilities.isEmpty(null));
        assertTrue("empty string should be considered empty", StringUtilities.isEmpty(""));
        // Whitespace only cases
        assertTrue("spaces only should be considered empty", StringUtilities.isEmpty("   "));
        assertTrue("tabs and newlines only should be considered empty", StringUtilities.isEmpty("\t\n\r"));
        // Non‑empty cases
        assertFalse("non‑empty string should not be considered empty", StringUtilities.isEmpty("a"));
        assertFalse("string with non‑whitespace characters should not be considered empty", StringUtilities.isEmpty(" a "));
        // CharSequence implementations other than String
        assertTrue("empty StringBuilder should be considered empty", StringUtilities.isEmpty(new StringBuilder()));
        assertTrue("StringBuilder with only whitespace should be considered empty", StringUtilities.isEmpty(new StringBuilder("   ")));
        assertFalse("StringBuilder with content should not be considered empty", StringUtilities.isEmpty(new StringBuilder("test")));
    }
}
