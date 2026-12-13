package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_4_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One argument null – should be false
        assertFalse("Null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse("Non‑null vs null should be false", StringUtilities.equalsIgnoreCase("test", null));

        // Exact same strings (same case) – true
        assertTrue("Identical strings should be equal",
                StringUtilities.equalsIgnoreCase("OpenAI", "OpenAI"));

        // Same letters, different case – true
        assertTrue("Case‑insensitive match should be true",
                StringUtilities.equalsIgnoreCase("OpenAI", "openai"));
        assertTrue("Mixed case match should be true",
                StringUtilities.equalsIgnoreCase("OpenAI", "OpEnAi"));

        // Different strings – false
        assertFalse("Different strings should be false",
                StringUtilities.equalsIgnoreCase("OpenAI", "ChatGPT"));
        assertFalse("Same length but different characters should be false",
                StringUtilities.equalsIgnoreCase("abcde", "abCdf"));

        // Strings with leading/trailing whitespace – false (whitespace is significant)
        assertFalse("Whitespace differences should be false",
                StringUtilities.equalsIgnoreCase("  test", "test"));
        assertFalse("Whitespace differences should be false",
                StringUtilities.equalsIgnoreCase("test  ", "test"));
    }
}
