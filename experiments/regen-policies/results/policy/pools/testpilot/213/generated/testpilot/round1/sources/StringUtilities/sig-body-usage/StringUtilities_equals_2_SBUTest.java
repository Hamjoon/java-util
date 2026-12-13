package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBUTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue("Both null should be equal", StringUtilities.equals((String) null, null));

        // one null, one non‑null -> false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("text", null));

        // identical strings (same reference) -> true
        String a = "same";
        assertTrue("Same reference should be equal", StringUtilities.equals(a, a));

        // identical content, different objects -> true
        assertTrue("Equal content should be true", StringUtilities.equals(new String("hello"), new String("hello")));

        // different content -> false
        assertFalse("Different content should be false", StringUtilities.equals("hello", "world"));

        // case sensitivity
        assertFalse("Case‑sensitive compare should be false", StringUtilities.equals("Hello", "hello"));
        assertTrue("Exact same case should be true", StringUtilities.equals("Hello", "Hello"));

        // empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equals("", ""));
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equals("", "nonempty"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equals("nonempty", ""));

        // strings with whitespace – should be considered different because no trim is applied
        assertFalse("Whitespace differences should be false", StringUtilities.equals(" text ", "text"));
        assertFalse("Leading whitespace only should be false", StringUtilities.equals(" text", "text"));
        assertFalse("Trailing whitespace only should be false", StringUtilities.equals("text ", "text"));
    }
}
