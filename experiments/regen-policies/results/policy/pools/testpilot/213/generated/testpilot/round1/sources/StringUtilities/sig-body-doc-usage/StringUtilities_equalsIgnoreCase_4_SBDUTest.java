package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true
        assertTrue("Both null should be equal (ignore case)", StringUtilities.equalsIgnoreCase(null, null));

        // one null, one non‑null -> false
        assertFalse("null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equalsIgnoreCase("text", null));

        // identical strings, same case -> true
        assertTrue("Exact same strings should be equal", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // identical strings, different case -> true
        assertTrue("Case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue("Mixed case should be equal", StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // different strings -> false
        assertFalse("Different strings should not be equal", StringUtilities.equalsIgnoreCase("Hello", "World"));
        assertFalse("Strings differing by one character should not be equal", StringUtilities.equalsIgnoreCase("Test", "TesTt"));

        // empty strings -> true
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        // empty vs non‑empty -> false
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "a"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equalsIgnoreCase("a", ""));
    }
}
