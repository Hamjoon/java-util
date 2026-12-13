package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One argument null – should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Same characters, different case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "HELLO"));

        // Different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // Whitespace strings – case‑insensitive but whitespace matters
        assertTrue(StringUtilities.equalsIgnoreCase(" ", " "));
        assertFalse(StringUtilities.equalsIgnoreCase(" ", ""));

        // Unicode case folding (Å vs å)
        assertTrue(StringUtilities.equalsIgnoreCase("\u00C5", "\u00E5"));
    }
}
