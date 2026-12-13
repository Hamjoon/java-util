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
        String unicode1 = "Straße";               // German sharp s
        String unicode2 = "STRASSE";              // Upper‑case version without ß
        assertEquals(unicode1.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(unicode1));
        // The algorithm lower‑cases each char, so "Straße".toLowerCase() == "straße"
        // and the hash must match that value.
        assertEquals(unicode1.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(unicode2));

        // Turkish dotted I / dotless i
        String turkishUpper = "İstanbul"; // capital dotted I (U+0130)
        String turkishLower = "i̇stanbul"; // lower case i + combining dot (U+0307) – after toLowerCase it becomes "i̇stanbul"
        assertEquals(turkishUpper.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(turkishUpper));
        assertEquals(turkishLower.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(turkishLower));
        assertEquals(StringUtilities.hashCodeIgnoreCase(turkishUpper),
                     StringUtilities.hashCodeIgnoreCase(turkishLower));
    }
}
