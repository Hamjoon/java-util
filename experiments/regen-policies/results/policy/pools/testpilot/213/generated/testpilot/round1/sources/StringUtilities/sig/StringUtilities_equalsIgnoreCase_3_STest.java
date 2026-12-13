package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one side null – not equal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // empty CharSequences
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder(), ""));
        assertTrue(StringUtilities.equalsIgnoreCase("", new StringBuilder()));

        // identical strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // identical strings, different case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("HeLLo"), "hElLo"));

        // different lengths – never equal
        assertFalse(StringUtilities.equalsIgnoreCase("test", "testing"));
        assertFalse(StringUtilities.equalsIgnoreCase("testing", "test"));

        // non‑String CharSequence implementations
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("MiXeD"), "mixed"));
        assertTrue(StringUtilities.equalsIgnoreCase(new java.util.StringTokenizer("abc").nextToken(), "ABC"));

        // Unicode characters with case differences
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
        assertTrue(StringUtilities.equalsIgnoreCase("naïve", "NAÏVE"));
    }
}
