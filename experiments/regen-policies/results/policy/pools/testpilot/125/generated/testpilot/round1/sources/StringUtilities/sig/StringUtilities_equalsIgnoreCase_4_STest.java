package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_4_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both strings are null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse("non‑null vs null should be false", StringUtilities.equalsIgnoreCase("test", null));

        // Exact same strings, same case
        assertTrue("Identical strings should be equal", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Same letters, different case
        assertTrue("Case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue("Case‑insensitive match should be true (mixed case)", StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // Different strings
        assertFalse("Different strings should be false", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld!"));
        assertFalse("Different strings should be false", StringUtilities.equalsIgnoreCase("Java", "JavA!"));

        // Empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Unicode case folding – Latin small letter sharp s (ß) vs "SS"
        // According to Java's String.equalsIgnoreCase, "ß".equalsIgnoreCase("SS") is false.
        assertFalse("Unicode ß vs SS should be false", StringUtilities.equalsIgnoreCase("ß", "SS"));

        // Unicode with diacritics – should be case‑insensitive
        assertTrue("Unicode case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
    }
}
