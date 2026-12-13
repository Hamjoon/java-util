package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SUTest {

    /**
     * Verifies the contract of {@link StringUtilities#equals(CharSequence, CharSequence)}:
     * <ul>
     *   <li>Two {@code null} references are considered equal.</li>
     *   <li>A {@code null} reference is not equal to a non‑null reference.</li>
     *   <li>Equality is based on the character sequence returned by {@code toString()} and is case‑sensitive.</li>
     *   <li>Any {@link CharSequence} implementation (String, StringBuilder, custom) participates correctly.</li>
     * </ul>
     */
    @Test
    public void testEquals() {
        // both null → true
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // one null, one non‑null → false
        assertFalse("null vs non‑null should be unequal", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be unequal", StringUtilities.equals("text", null));

        // identical String instances
        assertTrue("Identical strings should be equal", StringUtilities.equals("hello", "hello"));

        // different strings
        assertFalse("Different strings should be unequal", StringUtilities.equals("hello", "world"));

        // same characters, different CharSequence implementations
        StringBuilder sb = new StringBuilder("builder");
        assertTrue("String vs StringBuilder with same content should be equal",
                StringUtilities.equals("builder", sb));

        // case sensitivity
        assertFalse("Case‑sensitive comparison should fail for different case",
                StringUtilities.equals("Case", "case"));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'c','u','s','t','o','m'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertTrue("Custom CharSequence with same content should be equal",
                StringUtilities.equals(custom, "custom"));

        // different lengths
        assertFalse("Sequences of different lengths should be unequal",
                StringUtilities.equals("short", "longer"));
    }
}
