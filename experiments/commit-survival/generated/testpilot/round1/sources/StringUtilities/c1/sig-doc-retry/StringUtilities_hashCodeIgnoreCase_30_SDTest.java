package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Verify that the case‑insensitive hash matches the hash of the lower‑cased string.
        // This is the behaviour of StringUtilities.hashCodeIgnoreCase: it builds the hash
        // using Character.toLowerCase for each character, which is equivalent to the
        // hash code of the whole string after applying String.toLowerCase().
        String[] inputs = {
                "HelloWorld",
                "helloworld",
                "HeLLoWoRLd",
                "",
                "A",
                "a",
                "ß",          // German sharp s (lowercase)
                "ẞ",          // German sharp s (uppercase)
                "İstanbul",   // Turkish dotted I
                "iSTANBUL"
        };

        for (String s : inputs) {
            int expected = s.toLowerCase().hashCode();
            int actual   = StringUtilities.hashCodeIgnoreCase(s);
            assertEquals("Hash code mismatch for input: \"" + s + "\"", expected, actual);
        }

        // Different strings (ignoring case) should normally produce different hash codes
        assertNotEquals(
                StringUtilities.hashCodeIgnoreCase("abc"),
                StringUtilities.hashCodeIgnoreCase("abd")
        );

        // Null input should result in a hash code of 0 (the implementation returns 0 for null)
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }
}
