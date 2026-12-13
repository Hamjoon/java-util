package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // empty string should behave like String.hashCode() (which is 0)
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // basic ASCII string – result must equal the hash of its lower‑cased form
        String s1 = "HelloWorld";
        assertEquals(s1.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(s1));

        // different case variants must produce the same hash code
        String s2 = "HeLLoWoRLd";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));

        // Unicode characters – toLowerCase must be applied correctly
        String s3 = "Café";
        assertEquals(s3.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(s3));

        // strings that differ (beyond case) should normally have different hash codes
        String a = "abc";
        String b = "abd";
        assertNotEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase(b));
    }
}
