package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SDUTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue(StringUtilities.equals(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equals(null, "text"));
        assertFalse(StringUtilities.equals("text", null));

        // identical literals -> true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // different objects with same content -> true
        String a = new String("world");
        String b = new String("world");
        assertTrue(StringUtilities.equals(a, b));

        // case sensitivity -> false
        assertFalse(StringUtilities.equals("Text", "text"));
        assertFalse(StringUtilities.equals("TEXT", "text"));

        // empty strings -> true
        assertTrue(StringUtilities.equals("", ""));
        // empty vs non‑empty -> false
        assertFalse(StringUtilities.equals("", " "));
        assertFalse(StringUtilities.equals(" ", ""));

        // whitespace is significant – no trimming performed
        assertFalse(StringUtilities.equals(" text ", "text"));
        assertFalse(StringUtilities.equals("text", " text "));
        assertTrue(StringUtilities.equals(" text ", " text "));

        // strings with special characters
        assertTrue(StringUtilities.equals("!@#$%^&*()", "!@#$%^&*()"));
        assertFalse(StringUtilities.equals("!@#$%^&*()", "!@#$%^&*"));
    }
}
