package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_STest {

    @Test
    public void testEquals() {
        // both null → true
        assertTrue(StringUtilities.equals(null, null));

        // one null → false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // equal plain strings → true
        assertTrue(StringUtilities.equals("test", "test"));

        // different plain strings → false
        assertFalse(StringUtilities.equals("test", "Test"));
        assertFalse(StringUtilities.equals("short", "longer"));

        // equal StringBuilder instances (different objects) → true
        StringBuilder sb1 = new StringBuilder("builder");
        StringBuilder sb2 = new StringBuilder("builder");
        assertTrue(StringUtilities.equals(sb1, sb2));

        // different StringBuilder content → false
        StringBuilder sb3 = new StringBuilder("builderX");
        assertFalse(StringUtilities.equals(sb1, sb3));

        // custom CharSequence implementation matching a String → true
        CharSequence custom = new CharSequence() {
            @Override public int length() { return 3; }
            @Override public char charAt(int index) { return "abc".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "abc".subSequence(start, end); }
            @Override public String toString() { return "abc"; }
        };
        assertTrue(StringUtilities.equals(custom, "abc"));

        // case‑sensitive check → false
        assertFalse(StringUtilities.equals("abc", "ABC"));
    }
}
