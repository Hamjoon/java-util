package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_SBUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null should yield 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // The method must be case‑insensitive – the same hash for any case variation
        String mixed = "TeStInG123!@#";
        int hashMixed = StringUtilities.hashCodeIgnoreCase(mixed);
        assertEquals(hashMixed, StringUtilities.hashCodeIgnoreCase(mixed.toLowerCase()));
        assertEquals(hashMixed, StringUtilities.hashCodeIgnoreCase(mixed.toUpperCase()));

        // Verify that the hash matches the hash of the lower‑cased string computed
        // with the standard Java algorithm (which is what the implementation does
        // for ASCII‑compatible locales).
        String lower = mixed.toLowerCase();
        int expected = 0;
        for (int i = 0; i < lower.length(); i++) {
            expected = 31 * expected + lower.charAt(i);
        }
        assertEquals(expected, hashMixed);

        // Different strings should (almost always) produce different hashes
        String s1 = "abcdef";
        String s2 = "ABCDEF";
        String s3 = "ghijkl";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));
        assertNotEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s3));

        // Non‑ASCII characters – the method must still be case‑insensitive.
        // Use characters that have distinct upper/lower forms.
        String nonAsciiUpper = "\u00C5\u00D6\u00DC"; // Å Ö Ü
        String nonAsciiLower = "\u00E5\u00F6\u00FC"; // å ö ü
        assertEquals(StringUtilities.hashCodeIgnoreCase(nonAsciiUpper),
                     StringUtilities.hashCodeIgnoreCase(nonAsciiLower));
    }
}
