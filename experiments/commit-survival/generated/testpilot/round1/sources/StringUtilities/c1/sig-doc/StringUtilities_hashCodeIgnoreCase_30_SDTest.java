package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_hashCodeIgnoreCase_30_SDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Verify that the case‑insensitive hash matches the hash of the upper‑cased string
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
            int expected = s.toUpperCase().hashCode();
            int actual   = StringUtilities.hashCodeIgnoreCase(s);
            assertEquals("Hash code mismatch for input: \"" + s + "\"", expected, actual);
        }

        // Different strings (ignoring case) should normally produce different hash codes
        assertNotEquals(
                StringUtilities.hashCodeIgnoreCase("abc"),
                StringUtilities.hashCodeIgnoreCase("abd")
        );

        // Null input should result in a NullPointerException (consistent with typical String methods)
        try {
            StringUtilities.hashCodeIgnoreCase(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
