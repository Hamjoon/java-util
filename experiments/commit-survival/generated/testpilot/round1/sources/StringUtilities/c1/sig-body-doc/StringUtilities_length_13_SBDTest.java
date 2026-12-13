package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBDTest {

    @Test
    public void testLength() {
        // Direct edge‑case checks
        assertEquals("null should yield 0", 0, StringUtilities.length(null));
        assertEquals("empty string should yield 0", 0, StringUtilities.length(""));

        // Typical strings
        assertEquals("Hello".length(), StringUtilities.length("Hello"));
        assertEquals("Hello World".length(), StringUtilities.length("Hello World"));

        // Unicode – surrogate pair counts as two char units in Java
        String smile = "😀";               // length() == 2
        assertEquals(smile.length(), StringUtilities.length(smile));

        // Mixed ASCII and surrogate pair
        String mixed = "A😀B";            // length() == 4 (A=1, 😀=2, B=1)
        assertEquals(mixed.length(), StringUtilities.length(mixed));

        // Additional sample set exercised in a loop
        String[] samples = {
                "abc",
                "こんにちは",   // Japanese greeting, each char is a single code unit
                "𐍈",           // Gothic letter, also a surrogate pair (length 2)
                "A𐍈B",         // mix of BMP and non‑BMP characters
                null
        };

        for (String s : samples) {
            int expected = (s == null) ? 0 : s.length();
            assertEquals("Incorrect length for: " + s, expected, StringUtilities.length(s));
        }
    }
}
