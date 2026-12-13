package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_hasContent_11_STest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content.
        assertFalse(StringUtilities.hasContent(null));

        // Empty string should be considered as having no content.
        assertFalse(StringUtilities.hasContent(""));

        // Strings that contain only whitespace characters should be considered as having no content.
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent("\n\t"));

        // Strings with at least one non‑whitespace character should be considered as having content.
        assertTrue(StringUtilities.hasContent("a"));
        assertTrue(StringUtilities.hasContent("  a  "));
        assertTrue(StringUtilities.hasContent("\u2603")); // Unicode snowman character

        // Demonstrate Hamcrest matcher usage.
        assertThat(StringUtilities.hasContent("content"), Matchers.is(true));
    }
}
