package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_SBDUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Case‑insensitivity for pure ASCII strings
        String mixed = "AbCdeF";
        String lower = "abcdef";
        String upper = "ABCDEF";
        assertEquals(StringUtilities.hashCodeIgnoreCase(mixed),
                     StringUtilities.hashCodeIgnoreCase(lower));
        assertEquals(StringUtilities.hashCodeIgnoreCase(mixed),
                     StringUtilities.hashCodeIgnoreCase(upper));

        // Verify the algorithm against a manual calculation that uses
        // Character.toLowerCase (the same conversion used in the slow path).
        int manual = 0;
        for (int i = 0; i < mixed.length(); i++) {
            char c = Character.toLowerCase(mixed.charAt(i));
            manual = 31 * manual + c;
        }
        assertEquals(manual, StringUtilities.hashCodeIgnoreCase(mixed));

        // Non‑ASCII characters – the result should still equal the manual
        // lower‑casing calculation.
        String unicode = "ÄßΩç";
        int manualUnicode = 0;
        for (int i = 0; i < unicode.length(); i++) {
            char c = Character.toLowerCase(unicode.charAt(i));
            manualUnicode = 31 * manualUnicode + c;
        }
        assertEquals(manualUnicode, StringUtilities.hashCodeIgnoreCase(unicode));

        // Ensure that different strings with the same letters but different
        // cases produce the same hash, while a different letter changes it.
        assertEquals(StringUtilities.hashCodeIgnoreCase("HelloWorld"),
                     StringUtilities.hashCodeIgnoreCase("helloworld"));
        assertNotEquals(StringUtilities.hashCodeIgnoreCase("HelloWorld"),
                        StringUtilities.hashCodeIgnoreCase("helloworlD!"));
    }
}
