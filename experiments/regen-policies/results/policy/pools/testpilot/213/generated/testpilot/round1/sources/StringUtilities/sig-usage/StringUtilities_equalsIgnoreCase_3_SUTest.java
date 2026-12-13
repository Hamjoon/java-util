package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null – not equal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // empty strings – equal
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder(""), new StringBuffer("")));

        // simple case‑insensitive matches
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertTrue(StringUtilities.equalsIgnoreCase("Hello World", "hello world"));
        assertTrue(StringUtilities.equalsIgnoreCase("MiXeD CaSe", "mixed case"));

        // CharSequence implementations other than String
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("AbC"), "aBc"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuffer("Hello World"), new StringBuilder("hello world")));

        // different lengths – not equal
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abcd"));

        // same length but different characters – not equal
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
        assertFalse(StringUtilities.equalsIgnoreCase("Java", "Javb"));
    }
}
