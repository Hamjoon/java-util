package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_STest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null, one non‑null should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Simple case‑insensitive match with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HelloWorld  ", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tFooBar\n", "  foobar  "));

        // Internal whitespace is not trimmed, so strings differ
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello World", "helloworld"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Foo  Bar", "foo bar"));

        // Empty strings and strings that become empty after trim are equal
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", "   "));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", "\t\n"));

        // Different content after trimming
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  apple  ", "banana"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("cat", "dog"));

        // Basic Unicode case handling (Latin characters with diacritics)
        // Using characters where Java's equalsIgnoreCase works reliably.
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("café", "CAFÉ"));
        // Note: Complex locale‑specific cases (e.g., Turkish dotted I) are not
        // guaranteed to be handled by String.equalsIgnoreCase, so they are omitted.
    }
}
