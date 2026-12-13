package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be true (consistent with typical utility implementations)
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One null – should be false
        assertFalse("Null vs non‑null should be unequal", StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse("Non‑null vs null should be unequal", StringUtilities.equalsIgnoreCase("text", null));

        // Exact same string, same case
        assertTrue("Identical strings should be equal", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Same letters, different case
        assertTrue("Case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue("Case‑insensitive match should be true (mixed case)", StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // Different strings
        assertFalse("Different strings should be unequal", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld!"));
        assertFalse("Different strings should be unequal", StringUtilities.equalsIgnoreCase("Java", "Kotlin"));

        // Empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        assertFalse("Empty vs non‑empty should be unequal", StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse("Non‑empty vs empty should be unequal", StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Strings that differ only by surrounding whitespace – should be false because no trimming is performed
        assertFalse("Whitespace differences should be considered", StringUtilities.equalsIgnoreCase(" text ", "text"));
        assertFalse("Whitespace differences should be considered", StringUtilities.equalsIgnoreCase("\tText\n", "text"));
    }
}
