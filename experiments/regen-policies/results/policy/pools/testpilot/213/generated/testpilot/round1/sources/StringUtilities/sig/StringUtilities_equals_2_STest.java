package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.StringUtilities
// public static boolean equals(String s1, String s2)
public class StringUtilities_equals_2_STest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One null and one non‑null should not be equal
        assertFalse(StringUtilities.equals(null, "test"));
        assertFalse(StringUtilities.equals("test", null));

        // Identical non‑null strings should be equal
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertTrue(StringUtilities.equals("", ""));
        assertTrue(StringUtilities.equals("Hello, World!", "Hello, World!"));

        // Different strings (including case differences) should not be equal
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertFalse(StringUtilities.equals("Hello, World!", "Hello World!"));
        assertFalse(StringUtilities.equals(" ", ""));
    }
}
