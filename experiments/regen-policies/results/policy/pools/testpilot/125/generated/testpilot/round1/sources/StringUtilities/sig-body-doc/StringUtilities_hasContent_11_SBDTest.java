package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_hasContent_11_SBDTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse("null should return false", StringUtilities.hasContent(null));

        // Empty string should be considered as having no content
        assertFalse("empty string should return false", StringUtilities.hasContent(""));

        // Whitespace‑only strings should be considered as having no content
        assertFalse("space only should return false", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should return false", StringUtilities.hasContent("\t\n\r"));

        // Strings containing any non‑whitespace character should be considered as having content
        assertTrue("single character should return true", StringUtilities.hasContent("a"));
        assertTrue("string with leading/trailing whitespace should return true", StringUtilities.hasContent("  a  "));
        assertTrue("numeric character should return true", StringUtilities.hasContent("0"));
        assertTrue("unicode non‑whitespace should return true", StringUtilities.hasContent("\u00A0a")); // non‑breaking space + a
    }
}
