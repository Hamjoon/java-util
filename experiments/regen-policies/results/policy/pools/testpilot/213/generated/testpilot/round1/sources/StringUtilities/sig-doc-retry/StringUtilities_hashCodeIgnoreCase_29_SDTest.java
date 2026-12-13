package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;

public class StringUtilities_hashCodeIgnoreCase_29_SDTest {

    /**
     * Computes the hash code that {@code StringUtilities.hashCodeIgnoreCase}
     * is expected to produce. The original implementation works on a per‑character
     * basis using {@link Character#toUpperCase(char)} (or {@code toLowerCase}),
     * which does **not** perform locale‑aware multi‑character expansions such as
     * the German sharp‑s (ß → "SS"). This method mirrors that behaviour.
     */
    private static int computeExpectedHashIgnoreCase(String s) {
        int h = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            // Use the same case‑folding strategy as the utility method.
            // The original code uses Character.toUpperCase for each char.
            char upper = Character.toUpperCase(c);
            h = 31 * h + upper;
        }
        return h;
    }

    @Test
    public void testHashCodeIgnoreCase() {
        // Verify that the case‑insensitive hash code matches the hash code
        // produced by the per‑character upper‑casing algorithm used by
        // StringUtilities.hashCodeIgnoreCase.
        String[] samples = {
                "",                     // empty string
                "abc",                  // all lower case
                "AbC",                  // mixed case
                "HelloWorld",           // typical word
                "12345",                // digits only
                "aBcDeF",               // alternating case
                "ß",                    // German sharp s (maps to "SS" in full upper case, but not per‑char)
                "İ",                    // Turkish dotted capital I
                "Ω",                    // Greek capital omega (already upper case)
                "café",                 // contains a non‑ASCII lower case letter
                "Straße",               // German word with ß
                "ǅ",                    // Latin capital letter D with small letter Z with caron
        };

        for (String s : samples) {
            int expected = computeExpectedHashIgnoreCase(s);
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
