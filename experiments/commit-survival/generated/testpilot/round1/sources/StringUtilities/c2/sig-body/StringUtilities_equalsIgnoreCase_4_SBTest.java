package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_4_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One argument null, the other non‑null – not equal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Exact same strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("OpenAI", "OpenAI"));

        // Same letters, different case
        assertTrue(StringUtilities.equalsIgnoreCase("OpenAI", "openai"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeStInG", "tEsTiNg"));

        // Different strings
        assertFalse(StringUtilities.equalsIgnoreCase("OpenAI", "ChatGPT"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertFalse(StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse(StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Using Hamcrest for a more expressive assertion
        assertThat(StringUtilities.equalsIgnoreCase("CaseInsensitive", "caseinsensitive"),
                Matchers.is(true));
    }
}
