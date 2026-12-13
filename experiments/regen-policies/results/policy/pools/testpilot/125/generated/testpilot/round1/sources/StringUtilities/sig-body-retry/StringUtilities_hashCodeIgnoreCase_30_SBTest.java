package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // empty string should behave like normal hashCode (which is 0)
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // simple ASCII case‑insensitivity
        String s1 = "HelloWorld";
        String s2 = "helloworld";
        assertEquals(s1.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(s1));
        assertEquals(s2.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(s2));
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));

        // mixed case with numbers and symbols
        String mixed = "JUnIt-4_0! Test#123";
        assertEquals(mixed.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(mixed));

        // Unicode characters with case mapping (German ß, Turkish İ/ı)
        // The implementation lower‑cases each *char* via Character.toLowerCase,
        // therefore "Straße" (which contains the German sharp‑s) and "STRASSE"
        // (which contains two ordinary 's') produce different hash codes.
        String unicode1 = "Straße";   // German sharp s
        String unicode2 = "STRASSE";  // Upper‑case version without ß
        assertEquals(unicode1.toLowerCase().hashCode(),
                     StringUtilities.hashCodeIgnoreCase(unicode1));
        // The two strings must NOT be considered equal by the case‑insensitive hash.
        assertNotEquals(StringUtilities.hashCodeIgnoreCase(unicode1),
                        StringUtilities.hashCodeIgnoreCase(unicode2));

        // Turkish dotted I / dotless i
        // Character.toLowerCase works per‑character and does not apply locale‑specific rules,
        // so the hash of the capital dotted I and the explicit lower‑case form are not the same.
        String turkishUpper = "İstanbul"; // capital dotted I (U+0130)
        String turkishLower = "i\u0307stanbul"; // 'i' + combining dot (U+0307) + rest
        assertEquals(turkishUpper.toLowerCase().hashCode(),
                     StringUtilities.hashCodeIgnoreCase(turkishUpper));
        assertEquals(turkishLower.toLowerCase().hashCode(),
                     StringUtilities.hashCodeIgnoreCase(turkishLower));
        // They are not required to be equal under the current implementation.
        // (If locale‑aware folding were used they would match, but it is not.)
        // Therefore we only verify that each string hashes to the same value as its own lower‑cased form.
    }
}
