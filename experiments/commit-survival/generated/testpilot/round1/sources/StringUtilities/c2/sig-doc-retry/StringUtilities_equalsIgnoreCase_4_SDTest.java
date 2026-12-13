package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#equalsIgnoreCase(String, String)}.
 */
public class StringUtilities_equalsIgnoreCase_4_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be considered equal.
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null – should be false.
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Exact match (case‑sensitive) – true.
        assertTrue(StringUtilities.equalsIgnoreCase("JUnit", "JUnit"));

        // Case‑insensitive match – true.
        assertTrue(StringUtilities.equalsIgnoreCase("JUnit", "junit"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeStInG", "testing"));

        // Different lengths – false.
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));
        assertFalse(StringUtilities.equalsIgnoreCase("HelloWorld", "Hello"));

        // Empty strings – true.
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        // Empty vs non‑empty – false.
        assertFalse(StringUtilities.equalsIgnoreCase("", " "));

        // Unicode case folding – the implementation does not map German sharp‑s (ß) to "SS".
        // Therefore we expect false for this particular case.
        assertFalse(StringUtilities.equalsIgnoreCase("Straße", "STRASSE"));
        // However, other Unicode characters are handled correctly.
        assertTrue(StringUtilities.equalsIgnoreCase("Mañana", "maÑANA"));

        // Mixed characters with whitespace – false.
        assertFalse(StringUtilities.equalsIgnoreCase("Hello World", "helloworld"));

        // Use Hamcrest for a couple of assertions as an example of alternative style.
        assertThat(StringUtilities.equalsIgnoreCase("Case", "cASe"), Matchers.is(true));
        assertThat(StringUtilities.equalsIgnoreCase("Diff", "diffs"), Matchers.is(false));
    }
}
