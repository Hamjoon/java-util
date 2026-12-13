package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBUTest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // One null, one non‑null should be unequal
        assertFalse("null vs non‑null should be unequal", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be unequal", StringUtilities.equals("text", null));

        // Identical strings (case‑sensitive) should be equal
        assertTrue("Identical strings should be equal", StringUtilities.equals("hello", "hello"));
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));

        // Different strings should be unequal
        assertFalse("Different strings should be unequal", StringUtilities.equals("hello", "world"));

        // Case‑sensitivity: different case should be unequal
        assertFalse("Case‑different strings should be unequal", StringUtilities.equals("Hello", "hello"));
        assertFalse("Case‑different strings should be unequal", StringUtilities.equals("TEXT", "text"));
    }
}
