package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Null should produce 0 (the implementation returns 0 for null inputs)
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Empty string should produce the same hash as Java's empty string hash (0)
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // Test a variety of strings, ensuring case‑insensitivity and consistency with
        // the hash code of the upper‑cased representation (the implementation uses
        // a case‑insensitive algorithm equivalent to hashing the upper‑cased string).
        String[] samples = {
                "a", "A", "AbC", "abc", "ABC",
                "AbcDefG", "123", "Hello World!", "HeLLo WoRLd!", "ß", "İstanbul"
        };

        for (String s : samples) {
            int expected = s.toUpperCase().hashCode();
            int actual = StringUtilities.hashCodeIgnoreCase(s);
            assertEquals("Hash mismatch for \"" + s + "\"", expected, actual);

            // Verify that different casings of the same logical string yield identical hashes
            assertEquals("Case‑insensitive hash mismatch between original and upper case for \"" + s + "\"",
                    actual, StringUtilities.hashCodeIgnoreCase(s.toUpperCase()));
            assertEquals("Case‑insensitive hash mismatch between original and lower case for \"" + s + "\"",
                    actual, StringUtilities.hashCodeIgnoreCase(s.toLowerCase()));
        }
    }
}
