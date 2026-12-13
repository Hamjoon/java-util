package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_hasContent_11_STest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse(StringUtilities.hasContent(null));

        // Empty string and strings that contain only whitespace should have no content
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent("\t\n  "));

        // Strings that contain at least one non‑whitespace character should have content
        assertTrue(StringUtilities.hasContent("a"));
        assertTrue(StringUtilities.hasContent(" a "));
        assertTrue(StringUtilities.hasContent("0"));
        assertTrue(StringUtilities.hasContent("Hello, World!"));

        // Using Hamcrest for a couple of explicit checks
        assertThat(StringUtilities.hasContent("x"), Matchers.is(true));
        assertThat(StringUtilities.hasContent("   x   "), Matchers.is(true));
        assertThat(StringUtilities.hasContent("   "), Matchers.is(false));
    }
}
