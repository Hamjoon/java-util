package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SDUTest {

    @Test
    public void testEquals() {
        // Both null should be equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // One null, one non‑null should be unequal
        assertFalse("null vs non‑null should be unequal", StringUtilities.equals(null, "abc"));
        assertFalse("non‑null vs null should be unequal", StringUtilities.equals("abc", null));

        // Identical strings (case‑sensitive) should be equal
        assertTrue("Identical strings should be equal", StringUtilities.equals("hello", "hello"));

        // Different case should be unequal
        assertFalse("Different case should be unequal", StringUtilities.equals("Hello", "hello"));

        // Different lengths should be unequal
        assertFalse("Different lengths should be unequal", StringUtilities.equals("hello", "helloo"));

        // Different CharSequence implementations with same content should be equal
        CharSequence cs1 = new StringBuilder("builder");
        CharSequence cs2 = new StringBuffer("builder");
        assertTrue("StringBuilder vs StringBuffer with same content should be equal",
                StringUtilities.equals(cs1, cs2));

        // Different CharSequence content should be unequal
        CharSequence cs3 = new StringBuilder("builder1");
        assertFalse("Different CharSequence content should be unequal",
                StringUtilities.equals(cs1, cs3));

        // Unicode characters – same code point should be equal
        assertTrue("Same Unicode character should be equal",
                StringUtilities.equals("\u00E9", "\u00E9")); // é

        // Unicode vs plain ASCII should be unequal
        assertFalse("Unicode vs ASCII should be unequal",
                StringUtilities.equals("\u00E9", "e"));
    }
}
