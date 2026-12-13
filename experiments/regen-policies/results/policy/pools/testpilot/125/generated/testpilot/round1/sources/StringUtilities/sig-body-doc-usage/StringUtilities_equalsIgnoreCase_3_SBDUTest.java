package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_3_SBDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null and one non‑null should be unequal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse(StringUtilities.equalsIgnoreCase("text", null));

        // Identical strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Identical strings, different case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // Different lengths – must be false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "HelloWorld"));

        // Same length but different characters – must be false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Hella"));

        // Using other CharSequence implementations (StringBuilder, StringBuffer)
        CharSequence cs1 = new StringBuilder("MiXeD");
        CharSequence cs2 = new StringBuffer("mixed");
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertFalse(StringUtilities.equalsIgnoreCase("", "a"));
        assertFalse(StringUtilities.equalsIgnoreCase("a", ""));
    }
}
