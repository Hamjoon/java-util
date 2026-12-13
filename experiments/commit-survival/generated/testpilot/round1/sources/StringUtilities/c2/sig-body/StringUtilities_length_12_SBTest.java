package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SBTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // Simple String (implements CharSequence)
        CharSequence simple = "hello";
        assertEquals(5, StringUtilities.length(simple));

        // StringBuilder (also a CharSequence)
        CharSequence builder = new StringBuilder("world");
        assertEquals(5, StringUtilities.length(builder));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int index) {
                return "abc".charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return "abc".subSequence(start, end);
            }

            @Override
            public String toString() {
                return "abc";
            }
        };
        assertEquals(3, StringUtilities.length(custom));
    }
}
