package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SDUTest {

    @Test
    public void testEquals() {
        // Both null should be equal
        assertTrue(StringUtilities.equals(null, null));

        // One null and one non‑null should not be equal
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // Identical CharSequences should be equal (case‑sensitive)
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertTrue(StringUtilities.equals(new StringBuilder("builder"), new StringBuilder("builder")));

        // Different case should not be equal
        assertFalse(StringUtilities.equals("hello", "Hello"));
        assertFalse(StringUtilities.equals("Text", "text"));

        // Different CharSequence implementations with same content should be equal
        StringBuilder sb = new StringBuilder("test");
        StringBuffer sbf = new StringBuffer("test");
        assertTrue(StringUtilities.equals(sb, sbf));

        // Different lengths should not be equal
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // Unicode characters – same code point
        assertTrue(StringUtilities.equals("\u00E9", "\u00E9")); // é

        // Unicode characters – different case (still case‑sensitive)
        assertFalse(StringUtilities.equals("\u00E9", "\u00C9")); // é vs É
    }
}
