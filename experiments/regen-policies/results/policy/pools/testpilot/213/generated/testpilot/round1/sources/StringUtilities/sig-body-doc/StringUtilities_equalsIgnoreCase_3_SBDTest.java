package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Same reference -> true (covers cs1 == cs2 shortcut)
        String same = "same";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // Equal strings, same case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Equal strings, different case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hElLo"));

        // Different strings, same length -> false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Different lengths -> false
        assertFalse(StringUtilities.equalsIgnoreCase("test", "testing"));
        assertFalse(StringUtilities.equalsIgnoreCase("", "a"));

        // Empty strings -> true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // CharSequence implementations other than String
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("AbC"), "aBc"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuffer("XYZ"), "xyz"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("Java"), "JavA!"));
    }
}
