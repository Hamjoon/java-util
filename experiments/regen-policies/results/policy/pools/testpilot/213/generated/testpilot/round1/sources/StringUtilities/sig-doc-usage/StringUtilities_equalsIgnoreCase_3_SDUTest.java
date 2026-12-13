package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // identical strings, same case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // identical strings, different case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hElLo"));

        // different strings -> false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo")); // length differs

        // CharSequence implementations other than String
        StringBuilder sb1 = new StringBuilder("CaseInsensitive");
        StringBuffer sb2 = new StringBuffer("caseinsensitive");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Mixed CharSequence types
        CharSequence cs1 = new StringBuilder("ABCdef");
        CharSequence cs2 = "abcdef";
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));

        // Ensure inputs are not mutated
        String original = "MiXeD";
        String copy = new String(original);
        assertTrue(StringUtilities.equalsIgnoreCase(original, copy));
        assertEquals("MiXeD", original); // unchanged
    }
}
