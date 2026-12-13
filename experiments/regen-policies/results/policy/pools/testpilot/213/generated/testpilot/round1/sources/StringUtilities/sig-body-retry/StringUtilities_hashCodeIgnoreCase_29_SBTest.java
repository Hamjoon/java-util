package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_SBTest {

    /**
     * Verifies that {@link StringUtilities#hashCodeIgnoreCase(String)} returns the same value as a
     * reference implementation that upper‑cases the whole string (using {@link String#toUpperCase(Locale)})
     * and then applies the standard {@code String.hashCode()} algorithm. This mirrors the behaviour
     * of {@code hashCodeIgnoreCase} in the current library version, which performs a case‑fold via
     * {@code toUpperCase(Locale.ROOT)} before hashing.
     *
     * The test covers:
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
     * Reference implementation that mimics the current {@code hashCodeIgnoreCase} logic:
     * the string is converted to upper‑case using {@link Locale#ROOT} (to avoid locale‑specific
     * transformations) and then the ordinary {@code String.hashCode()} algorithm is applied.
     *
     * @param s the input string (may be {@code null})
     * @return the case‑insensitive hash code
     */
    private static int expectedHashIgnoreCase(String s) {
        if (s == null) {
            return 0;
        }
        // Use ROOT locale to get deterministic, locale‑independent upper‑casing.
        return s.toUpperCase(Locale.ROOT).hashCode();
    }
}
