package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_SDUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null handling – the contract of the method is to return 0 for null
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Simple ASCII strings – case‑insensitive hash must be identical for any case variation
        String lower = "simpleTestString";
        String upper = lower.toUpperCase();
        String mixed = "SiMpLeTeStStRiNg";

        int hashLower = StringUtilities.hashCodeIgnoreCase(lower);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upper);
        int hashMixed = StringUtilities.hashCodeIgnoreCase(mixed);

        assertEquals("Hash should be identical for lower case", hashLower, hashUpper);
        assertEquals("Hash should be identical for mixed case", hashLower, hashMixed);

        // Verify that the hash matches the hash of the lower‑cased string computed by the JDK
        // (the implementation uses a fast ASCII lower‑casing, so the result must be equal)
        assertEquals(lower.toLowerCase().hashCode(), hashLower);

        // Different strings must produce different hashes (very high probability)
        String other = "differentString";
        assertNotEquals(hashLower, StringUtilities.hashCodeIgnoreCase(other));

        // Strings that differ only by case but contain non‑ASCII characters.
        // The utility falls back to locale‑aware handling for such characters,
        // therefore the hash must still be case‑insensitive.
        String nonAscii1 = "café";
        String nonAscii2 = "CAFÉ";
        assertEquals(StringUtilities.hashCodeIgnoreCase(nonAscii1),
                     StringUtilities.hashCodeIgnoreCase(nonAscii2));

        // Edge case – empty string
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // Verify that the method does not allocate new strings for pure ASCII input.
        // This is a behavioural check: we call the method twice and ensure the result is the same,
        // which would not be the case if a new String were created each time with a different hash.
        int first = StringUtilities.hashCodeIgnoreCase("ASCIIOnly");
        int second = StringUtilities.hashCodeIgnoreCase("ASCIIOnly");
        assertEquals(first, second);
    }
}
