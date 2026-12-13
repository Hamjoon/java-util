package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_hasContent_11_SBDUTest {

    @Test
    public void testHasContent() {
        // Positive cases – should return true
        assertTrue("String with characters should have content",
                StringUtilities.hasContent("text"));
        assertTrue("String with surrounding whitespace and characters should have content",
                StringUtilities.hasContent("  hello  "));

        // Negative cases – should return false
        assertFalse("null should not have content",
                StringUtilities.hasContent(null));
        assertFalse("Empty string should not have content",
                StringUtilities.hasContent(""));
        assertFalse("String with only spaces should not have content",
                StringUtilities.hasContent("   "));
        assertFalse("String with only tabs and newlines should not have content",
                StringUtilities.hasContent("\t\n\r"));

        // Hamcrest style assertions for readability
        assertThat("String with a single non‑whitespace character should be true",
                StringUtilities.hasContent("a"), Matchers.is(true));
        assertThat("String with only whitespace characters should be false",
                StringUtilities.hasContent(" \t "), Matchers.is(false));
    }
}
