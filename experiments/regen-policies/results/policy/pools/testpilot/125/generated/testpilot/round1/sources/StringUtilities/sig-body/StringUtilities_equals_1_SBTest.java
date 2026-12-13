package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#equals(CharSequence, CharSequence)}.
 */
public class StringUtilities_equals_1_SBTest {

    @Test
    public void testEquals() {
        // 1. Both null -> true (reference equality)
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // 2. One null, one non‑null -> false
        assertFalse("Null vs non‑null should be unequal", StringUtilities.equals(null, "test"));
        assertFalse("Non‑null vs null should be unequal", StringUtilities.equals("test", null));

        // 3. Same String reference -> true
        String s = "same";
        assertTrue("Same String reference should be equal", StringUtilities.equals(s, s));

        // 4. Different String objects, same content -> true
        String a = new String("content");
        String b = new String("content");
        assertTrue("Different String objects with same content should be equal", StringUtilities.equals(a, b));

        // 5. Different String content, same length -> false
        assertFalse("Different content should be unequal", StringUtilities.equals("abcd", "abce"));

        // 6. Different length strings -> false
        assertFalse("Different length strings should be unequal", StringUtilities.equals("short", "longer"));

        // 7. StringBuilder vs String with same content -> true
        StringBuilder sb = new StringBuilder("builder");
        assertTrue("StringBuilder and String with same content should be equal",
                StringUtilities.equals(sb, "builder"));

        // 8. Custom CharSequence implementation with same characters -> true
        CharSequence custom = new CharSequence() {
            private final char[] data = {'c', 'u', 's', 't', 'o', 'm'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertTrue("Custom CharSequence matching a String should be equal",
                StringUtilities.equals(custom, "custom"));

        // 9. Mismatch at a later index -> false
        CharSequence mismatch = new CharSequence() {
            private final String base = "mismatchX";
            @Override public int length() { return base.length(); }
            @Override public char charAt(int index) { return base.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return base.subSequence(start, end); }
            @Override public String toString() { return base; }
        };
        assertFalse("Sequences differing at last character should be unequal",
                StringUtilities.equals(mismatch, "mismatchY"));
    }
}
