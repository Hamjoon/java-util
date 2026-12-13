package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equalsIgnoreCase("text", null));

        // Same string, same case
        assertTrue("Exact same strings should be equal", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Same string, different case
        assertTrue("Different case should be ignored", StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue("Mixed case should be ignored", StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // Different strings
        assertFalse("Different content should be false", StringUtilities.equalsIgnoreCase("Hello", "World"));
        assertFalse("Trailing space makes strings different", StringUtilities.equalsIgnoreCase("text", "text "));

        // Empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "nonempty"));

        // Strings with only whitespace – case‑insensitive does not trim
        assertFalse("Whitespace differences should be false", StringUtilities.equalsIgnoreCase("  text", "text"));
        assertFalse("Leading whitespace should be false", StringUtilities.equalsIgnoreCase("text  ", "text"));
    }
}
