package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_SBTest {

    /**
     * Verifies that {@link StringUtilities#hashCodeIgnoreCase(String)} returns the same value as a
     * reference implementation that lower‑cases each character (using {@link Character#toLowerCase(char)})
     * and then applies the standard 31‑multiplier hash algorithm. The test covers:
     * <ul>
     *   <li>Null input (should return 0)</li>
     *   <li>Pure ASCII strings (fast path)</li>
     *   <li>Mixed‑case ASCII strings (case‑insensitivity)</li>
     *   <li>Unicode characters outside the ASCII range (slow path)</li>
     * </ul>
     */
    @Test
    public void testHashCodeIgnoreCase() {
        // null handling
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // ASCII only – fast path
        String ascii = "AbCxyzXYZ";
        assertEquals(expectedHashIgnoreCase(ascii), StringUtilities.hashCodeIgnoreCase(ascii));

        // Same letters, different case – should yield identical hash
        assertEquals(StringUtilities.hashCodeIgnoreCase("TestString"),
                     StringUtilities.hashCodeIgnoreCase("tESTsTRING"));

        // Unicode characters – slow path
        String unicode = "ÄÖÜßéñç";
        assertEquals(expectedHashIgnoreCase(unicode), StringUtilities.hashCodeIgnoreCase(unicode));

        // Mixed ASCII & Unicode
        String mixed = "HelloÄWorldß";
        assertEquals(expectedHashIgnoreCase(mixed), StringUtilities.hashCodeIgnoreCase(mixed));
    }

    /**
     * Reference implementation of the hash code algorithm used by {@code hashCodeIgnoreCase}.
     * It lower‑cases each character with {@link Character#toLowerCase(char)} and then
     * builds the hash using the classic 31‑multiplier scheme.
     *
     * @param s the input string (may be {@code null})
     * @return the case‑insensitive hash code
     */
    private static int expectedHashIgnoreCase(String s) {
        if (s == null) {
            return 0;
        }
        int hash = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toLowerCase(s.charAt(i));
            hash = 31 * hash + c;
        }
        return hash;
    }
}
