package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Exact same reference -> true
        String s = "HelloWorld";
        assertTrue(StringUtilities.equalsIgnoreCase(s, s));

        // Same characters, same case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("OpenAI", "OpenAI"));

        // Same characters, different case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("OpenAI", "openai"));
        assertTrue(StringUtilities.equalsIgnoreCase("OpenAI", "OpEnAi"));
        assertTrue(StringUtilities.equalsIgnoreCase("openai", "OPENAI"));

        // Different strings -> false
        assertFalse(StringUtilities.equalsIgnoreCase("OpenAI", "OpenAI!"));
        assertFalse(StringUtilities.equalsIgnoreCase("OpenAI", "Open A I"));
        assertFalse(StringUtilities.equalsIgnoreCase("OpenAI", "OpenAiX"));

        // Empty strings -> true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        // Empty vs non‑empty -> false
        assertFalse(StringUtilities.equalsIgnoreCase("", " "));
        assertFalse(StringUtilities.equalsIgnoreCase(" ", ""));

        // Unicode case handling (Latin-1 supplement)
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
        // The German ß is not universally mapped to "SS" by StringUtilities,
        // so we expect the comparison to be case‑insensitive but not
        // character‑equivalent.
        assertFalse(StringUtilities.equalsIgnoreCase("Straße", "STRASSE"));
    }
}
