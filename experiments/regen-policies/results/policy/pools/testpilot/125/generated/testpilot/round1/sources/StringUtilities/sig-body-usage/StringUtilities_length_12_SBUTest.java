package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SBUTest {

    @Test
    public void testLength() {
        // null input should return 0
        CharSequence nullSeq = null;
        assertEquals("Length of null should be 0", 0, StringUtilities.length(nullSeq));

        // regular String
        String str = "hello";
        assertEquals("Length of \"hello\" should be 5", 5, StringUtilities.length(str));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("world");
        assertEquals("Length of StringBuilder \"world\" should be 5", 5, StringUtilities.length(sb));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            @Override public int length() { return 3; }
            @Override public char charAt(int index) { return "abc".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "abc".subSequence(start, end); }
            @Override public String toString() { return "abc"; }
        };
        assertEquals("Length of custom CharSequence should be 3", 3, StringUtilities.length(custom));
    }
}
