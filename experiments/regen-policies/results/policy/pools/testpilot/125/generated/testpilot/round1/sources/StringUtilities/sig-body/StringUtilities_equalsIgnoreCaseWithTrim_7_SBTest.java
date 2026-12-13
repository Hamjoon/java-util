package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SBTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null -> true
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("abc", null));

        // Equal strings after trimming and ignoring case
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Hello ", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tWorld\n", "world"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  TeStInG  ", "testing"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(" 123 ", "123"));

        // Strings that differ (even after trim) -> false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));
        // Internal whitespace is not removed by trim, so should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("He llo", "hello"));

        // Strings consisting only of whitespace are trimmed to empty strings and thus equal
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", "\t"));
    }
}
