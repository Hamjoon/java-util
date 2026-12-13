package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one side null – not equal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // empty strings – equal
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // identical strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // identical strings, different case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hElLo"));

        // different content
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // strings with leading/trailing whitespace
        assertTrue(StringUtilities.equalsIgnoreCase("  spaced  ", "  SPACED  "));

        // Unicode characters – case‑insensitive match
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
    }
}
