package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Locale;
import java.util.function.Function;

import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // empty string
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(""));

        // Helper to compute expected hash using Character.toUpperCase (matches the implementation)
        Function<String, Integer> expectedHash = s -> {
            if (s == null) return 0;
            int hash = 0;
            for (int i = 0; i < s.length(); i++) {
                hash = 31 * hash + Character.toUpperCase(s.charAt(i));
            }
            return hash;
        };

        // Various strings with mixed case
        String[] testStrings = {
                "HelloWorld",
                "helloworld",
                "HELLOWORLD",
                "HeLLoWoRLd",
                "JavaJUnitTest",
                "jAvAjuNiTtEsT",
                "ČĆŽŠđ",               // some Unicode characters
                "ß",                    // German sharp s (lowercase only)
                "İstanbul",            // Turkish capital I with dot
                "ıstanbul",            // Turkish small dotless i
                "𝔘𝔫𝔦𝔠𝔬𝔡𝔢"               // Mathematical bold script letters (outside BMP)
        };

        for (String s : testStrings) {
            int actual = StringUtilities.hashCodeIgnoreCase(s);
            int expected = expectedHash.apply(s);
            assertEquals("Hash mismatch for string: \"" + s + "\"", expected, actual);

            // Verify case‑insensitivity: the hash of the upper‑cased version must be identical
            String upper = s.toUpperCase(Locale.ROOT);
            assertEquals("Case‑insensitive hash mismatch for string: \"" + s + "\"",
                    actual, StringUtilities.hashCodeIgnoreCase(upper));
        }
    }
}
