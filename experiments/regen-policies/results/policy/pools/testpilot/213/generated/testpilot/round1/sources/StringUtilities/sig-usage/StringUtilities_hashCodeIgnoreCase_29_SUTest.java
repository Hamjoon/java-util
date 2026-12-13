package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_29_SUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // The hash code should be identical to the hash code of the lower‑cased string.
        String original = "HelloWorld";
        int expected = original.toLowerCase().hashCode();
        int actual = StringUtilities.hashCodeIgnoreCase(original);
        assertEquals("Hash should match lower‑cased hashCode", expected, actual);

        // Different capitalisations must yield the same result.
        assertEquals(actual, StringUtilities.hashCodeIgnoreCase("helloworld"));
        assertEquals(actual, StringUtilities.hashCodeIgnoreCase("HeLLoWoRLd"));
        assertEquals(actual, StringUtilities.hashCodeIgnoreCase("HELLOWORLD"));

        // Empty string – should behave like String.hashCode().
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // A completely different string should (in the overwhelming majority of cases) produce a different hash.
        int different = StringUtilities.hashCodeIgnoreCase("AnotherString");
        assertNotEquals("Different strings should usually have different hash codes", actual, different);
    }
}
