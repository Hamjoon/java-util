package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "nonNull"));
        assertFalse(StringUtilities.equalsIgnoreCase("nonNull", null));

        // identical reference -> true (covers same object shortcut)
        String same = "SameString";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // equal content, same case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // equal content, different case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hElLo"));

        // different length -> false
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));

        // same length, different characters -> false
        assertFalse(StringUtilities.equalsIgnoreCase("abcde", "abCdf"));

        // different CharSequence implementations (StringBuilder vs String) -> true
        StringBuilder sb = new StringBuilder("MixedCase");
        assertTrue(StringUtilities.equalsIgnoreCase(sb, "mixedcase"));

        // StringBuffer vs String -> true
        StringBuffer sbuf = new StringBuffer("BufferTest");
        assertTrue(StringUtilities.equalsIgnoreCase(sbuf, "buffertest"));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'C', 'u', 'S', 't', 'O', 'M'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "custom"));
        assertFalse(StringUtilities.equalsIgnoreCase(custom, "custoM!"));
    }
}
