package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBDUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should yield 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // empty string should also yield 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(""));

        // case‑insensitivity: different capitalisations must give the same hash
        String s1 = "Text";
        String s2 = "text";
        String s3 = "TeXt";

        int h1 = StringUtilities.hashCodeIgnoreCase(s1);
        int h2 = StringUtilities.hashCodeIgnoreCase(s2);
        int h3 = StringUtilities.hashCodeIgnoreCase(s3);

        assertEquals(h1, h2);
        assertEquals(h1, h3);

        // the hash must match the hashCode of the lower‑cased string (no new strings are created internally)
        assertEquals(s1.toLowerCase().hashCode(), h1);
        assertEquals(s2.toLowerCase().hashCode(), h2);
        assertEquals(s3.toLowerCase().hashCode(), h3);

        // Unicode characters – the algorithm works on char values, so lower‑casing must still match
        String unicode = "Åßç";
        String unicodeLower = unicode.toLowerCase();
        assertEquals(unicodeLower.hashCode(), StringUtilities.hashCodeIgnoreCase(unicode));

        // Different strings should (very likely) produce different hashes
        assertNotEquals(StringUtilities.hashCodeIgnoreCase("abc"),
                        StringUtilities.hashCodeIgnoreCase("abd"));
    }
}
