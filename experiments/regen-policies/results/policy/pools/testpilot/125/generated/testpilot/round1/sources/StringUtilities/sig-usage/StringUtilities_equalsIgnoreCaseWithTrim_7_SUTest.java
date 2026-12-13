package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SUTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Basic case‑insensitive with trimming
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(" Text ", "text"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("TEXT", "text"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  TeSt  ", "  test"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("abc", "ABC"));

        // Different content
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("abc", "def"));

        // Null handling
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(" abc", null));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // Empty / whitespace only strings
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", "   "));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", "   "));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   a", "a   "));
    }
}
