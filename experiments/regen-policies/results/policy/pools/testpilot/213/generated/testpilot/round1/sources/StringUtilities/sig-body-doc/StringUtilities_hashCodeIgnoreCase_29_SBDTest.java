package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Locale;

/**
 * Tests for {@link StringUtilities#hashCodeIgnoreCase(String)}.
 */
public class StringUtilities_hashCodeIgnoreCase_29_SBDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // empty string should behave like normal hashCode (which is 0)
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // Helper to compute the expected hash: lower‑case the string using the ROOT locale
        // and then use the normal String.hashCode().
        java.util.function.Function<String, Integer> expected = s ->
                s.toLowerCase(Locale.ROOT).hashCode();

        // Various ASCII strings – the method must be case‑insensitive.
        String[] samples = {
                "abc",
                "AbC",
                "ABC",
                "aBcDeF",
                "HelloWorld",
                "JUnit4Test"
        };

        for (String s : samples) {
            int actual = StringUtilities.hashCodeIgnoreCase(s);
            int exp = expected.apply(s);
            assertEquals("Hash mismatch for \"" + s + "\"", exp, actual);
        }

        // Different strings that are case‑insensitively equal must yield the same hash.
        assertEquals(
                StringUtilities.hashCodeIgnoreCase("TestString"),
                StringUtilities.hashCodeIgnoreCase("teststring")
        );

        // Verify that two different strings (case‑insensitively) produce different hashes.
        assertNotEquals(
                StringUtilities.hashCodeIgnoreCase("TestOne"),
                StringUtilities.hashCodeIgnoreCase("TestTwo")
        );
    }
}
