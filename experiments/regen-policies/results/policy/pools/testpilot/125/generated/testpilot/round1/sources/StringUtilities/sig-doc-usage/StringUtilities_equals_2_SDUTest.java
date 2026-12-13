package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SDUTest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue("Both null values should be equal", StringUtilities.equals(null, null));

        // One null and one non‑null should be unequal
        assertFalse("Null vs non‑null should be unequal", StringUtilities.equals(null, "text"));
        assertFalse("Non‑null vs null should be unequal", StringUtilities.equals("text", null));

        // Identical strings (case‑sensitive) should be equal
        assertTrue("Identical strings should be equal", StringUtilities.equals("hello", "hello"));
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));

        // Different case should be unequal (case‑sensitive)
        assertFalse("Different case should be unequal", StringUtilities.equals("Hello", "hello"));
        assertFalse("Different case should be unequal", StringUtilities.equals("TEXT", "text"));

        // Strings with leading/trailing whitespace are not trimmed by equals()
        assertFalse("Whitespace differences should be unequal", StringUtilities.equals(" text ", "text"));
        assertFalse("Whitespace differences should be unequal", StringUtilities.equals("text", " text "));

        // Longer strings with same content should be equal
        String long1 = "a".repeat(1000) + "b";
        String long2 = "a".repeat(1000) + "b";
        assertTrue("Long identical strings should be equal", StringUtilities.equals(long1, long2));

        // Long strings with a single differing character should be unequal
        String longDiff = "a".repeat(999) + "c";
        assertFalse("Long strings differing by one character should be unequal", StringUtilities.equals(long1, longDiff));
    }
}
