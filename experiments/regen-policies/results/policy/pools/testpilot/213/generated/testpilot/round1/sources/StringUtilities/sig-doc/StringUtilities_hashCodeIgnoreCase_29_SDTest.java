package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;

public class StringUtilities_hashCodeIgnoreCase_29_SDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Verify that the case‑insensitive hash code matches the hash code of the
        // upper‑cased string (using ROOT locale for deterministic behaviour).
        String[] samples = {
                "",                     // empty string
                "abc",                  // all lower case
                "AbC",                  // mixed case
                "HelloWorld",           // typical word
                "12345",                // digits only
                "aBcDeF",               // alternating case
                "ß",                    // German sharp s (maps to "SS" in upper case)
                "İ",                    // Turkish dotted capital I
                "Ω",                    // Greek capital omega (already upper case)
                "café",                 // contains a non‑ASCII lower case letter
                "Straße",               // German word with ß
                "ǅ",                    // Latin capital letter D with small letter Z with caron
        };

        for (String s : samples) {
            int expected = s.toUpperCase(Locale.ROOT).hashCode();
            int actual   = StringUtilities.hashCodeIgnoreCase(s);
            assertEquals("Hash code mismatch for \"" + s + "\"", expected, actual);
        }

        // Verify that a null argument results in a NullPointerException,
        // matching the behaviour of the standard String methods.
        try {
            StringUtilities.hashCodeIgnoreCase(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected outcome
        }
    }
}
