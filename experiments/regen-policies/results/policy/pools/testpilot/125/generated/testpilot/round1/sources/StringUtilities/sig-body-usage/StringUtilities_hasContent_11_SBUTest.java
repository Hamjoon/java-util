package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_hasContent_11_SBUTest {

    @Test
    public void testHasContent() {
        // null should be considered no content
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // empty string
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // whitespace‑only strings
        assertFalse("spaces only", StringUtilities.hasContent("   "));
        assertFalse("tabs and newlines", StringUtilities.hasContent("\t\n\r  "));

        // strings containing at least one non‑whitespace character
        assertTrue("simple word", StringUtilities.hasContent("text"));
        assertTrue("leading/trailing whitespace", StringUtilities.hasContent("  hello  "));
        assertTrue("unicode characters", StringUtilities.hasContent("\u00A0\u00A0\u00A0a")); // non‑breaking spaces + a

        // additional checks using Hamcrest matchers
        assertThat("hamcrest true", StringUtilities.hasContent("x"), Matchers.is(true));
        assertThat("hamcrest false", StringUtilities.hasContent("   "), Matchers.is(false));
    }
}
