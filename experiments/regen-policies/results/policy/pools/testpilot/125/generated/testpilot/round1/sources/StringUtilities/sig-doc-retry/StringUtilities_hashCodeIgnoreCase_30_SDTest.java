package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Null input should be handled gracefully (expected 0 as per typical implementation)
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Empty string
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // Simple ASCII strings, different cases
        String s1 = "HelloWorld";
        String s2 = "helloworld";
        String s3 = "HeLLoWoRLd";

        // The implementation of hashCodeIgnoreCase uses Character.toLowerCase(),
        // therefore the expected value is the hash of the lower‑cased string.
        int expected = s1.toLowerCase().hashCode();
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(s1));
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(s2));
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(s3));

        // Strings with spaces and punctuation
        String s4 = "  Java-Unit_Test!  ";
        String s5 = "  java-unit_test!  ";
        int expectedSpaces = s4.toLowerCase().hashCode();
        assertEquals(expectedSpaces, StringUtilities.hashCodeIgnoreCase(s4));
        assertEquals(expectedSpaces, StringUtilities.hashCodeIgnoreCase(s5));

        // Unicode characters (Latin‑1 Supplement)
        String s6 = "Café";
        String s7 = "café";
        int expectedUnicode = s6.toLowerCase().hashCode(); // same as s7.toLowerCase().hashCode()
        assertEquals(expectedUnicode, StringUtilities.hashCodeIgnoreCase(s6));
        assertEquals(expectedUnicode, StringUtilities.hashCodeIgnoreCase(s7));

        // Verify that two different strings (ignoring case) produce different hash codes
        String a = "StringOne";
        String b = "StringTwo";
        assertNotEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase(b));
    }
}
