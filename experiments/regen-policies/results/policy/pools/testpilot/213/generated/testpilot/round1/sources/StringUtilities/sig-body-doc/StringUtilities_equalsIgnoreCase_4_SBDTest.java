package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse("non‑null vs null should be false", StringUtilities.equalsIgnoreCase("test", null));

        // Identical strings, same case
        assertTrue("Exact match should be true", StringUtilities.equalsIgnoreCase("JUnit", "JUnit"));

        // Identical strings, different case
        assertTrue("Case‑insensitive match should be true (lowercase)", StringUtilities.equalsIgnoreCase("junit", "JUnit"));
        assertTrue("Case‑insensitive match should be true (uppercase)", StringUtilities.equalsIgnoreCase("JUNIT", "jUnit"));

        // Different strings
        assertFalse("Different content should be false", StringUtilities.equalsIgnoreCase("JUnit", "TestNG"));

        // Empty strings
        assertTrue("Two empty strings should be true", StringUtilities.equalsIgnoreCase("", ""));
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Unicode case handling (Latin small letter i with dot above vs regular i)
        assertTrue("Unicode case‑insensitive match should be true", 
                StringUtilities.equalsIgnoreCase("\u0130", "i"));
    }
}
