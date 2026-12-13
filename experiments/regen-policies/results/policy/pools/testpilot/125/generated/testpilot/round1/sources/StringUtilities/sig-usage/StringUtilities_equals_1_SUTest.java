package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SUTest {

    @Test
    public void testEquals() {
        // both null should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // one null and one non‑null should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("text", null));

        // identical String instances
        assertTrue("Identical strings should be equal", StringUtilities.equals("text", "text"));

        // different strings (case‑sensitive)
        assertFalse("Different strings should be false", StringUtilities.equals("Text", "text"));
        assertFalse("Different strings should be false", StringUtilities.equals("text1", "text2"));

        // empty strings
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equals("", "a"));

        // CharSequence implementations other than String
        StringBuilder sb1 = new StringBuilder("builder");
        StringBuilder sb2 = new StringBuilder("builder");
        StringBuilder sb3 = new StringBuilder("different");

        assertTrue("StringBuilder with same content should be equal", StringUtilities.equals(sb1, sb2));
        assertFalse("StringBuilder with different content should be false", StringUtilities.equals(sb1, sb3));

        // Mixed types: String vs StringBuilder with same content
        assertTrue("String vs StringBuilder with same content should be equal", StringUtilities.equals("mix", new StringBuilder("mix")));
        assertFalse("String vs StringBuilder with different content should be false", StringUtilities.equals("mix", new StringBuilder("different")));

        // Verify length check: same prefix but different length
        assertFalse("Same prefix but different length should be false", StringUtilities.equals("abc", "abcd"));
    }
}
