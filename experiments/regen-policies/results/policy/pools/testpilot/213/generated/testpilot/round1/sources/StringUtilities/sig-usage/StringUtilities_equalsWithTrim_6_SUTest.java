package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SUTest {

    @Test
    public void testEqualsWithTrim() {
        // Both arguments null → true
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One argument null → false
        assertFalse(StringUtilities.equalsWithTrim(null, "text"));
        assertFalse(StringUtilities.equalsWithTrim("text", null));

        // Exact match without whitespace → true
        assertTrue(StringUtilities.equalsWithTrim("text", "text"));

        // Leading / trailing whitespace is ignored → true
        assertTrue(StringUtilities.equalsWithTrim("  text", "text  "));
        assertTrue(StringUtilities.equalsWithTrim("\ttext\n", "\ntext\t"));
        assertTrue(StringUtilities.equalsWithTrim("   ", "")); // both become empty after trim

        // Different content after trimming → false
        assertFalse(StringUtilities.equalsWithTrim("text", "tex"));
        assertFalse(StringUtilities.equalsWithTrim("text ", "tex"));
        assertFalse(StringUtilities.equalsWithTrim("  text", "tex  "));

        // Case‑sensitivity is preserved → false when case differs
        assertFalse(StringUtilities.equalsWithTrim("Text", "text"));
        assertFalse(StringUtilities.equalsWithTrim(" TEXT ", "text"));

        // Internal whitespace is NOT removed → false
        assertFalse(StringUtilities.equalsWithTrim("te xt", "text"));
        assertFalse(StringUtilities.equalsWithTrim("te   xt", "te xt"));
    }
}
