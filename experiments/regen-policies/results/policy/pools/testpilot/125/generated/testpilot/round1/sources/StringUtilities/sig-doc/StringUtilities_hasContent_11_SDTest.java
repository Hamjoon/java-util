package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_hasContent_11_SDTest {

    @Test
    public void testHasContent() {
        // Null input – should be false
        assertFalse(StringUtilities.hasContent(null));

        // Empty string – should be false
        assertFalse(StringUtilities.hasContent(""));

        // Whitespace‑only strings – should be false
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent("\t\n\r"));
        assertFalse(StringUtilities.hasContent(" \u2003 ")); // EM SPACE

        // Strings containing non‑whitespace characters – should be true
        assertTrue(StringUtilities.hasContent("a"));
        assertTrue(StringUtilities.hasContent("  a  "));
        assertTrue(StringUtilities.hasContent("0"));
        assertTrue(StringUtilities.hasContent("false"));
        assertTrue(StringUtilities.hasContent("\u00A0x")); // NO‑BREAK SPACE + char

        // Additional checks using Hamcrest for readability
        assertThat(StringUtilities.hasContent("hello"), Matchers.is(true));
        assertThat(StringUtilities.hasContent("  \n\t"), Matchers.is(false));
    }
}
