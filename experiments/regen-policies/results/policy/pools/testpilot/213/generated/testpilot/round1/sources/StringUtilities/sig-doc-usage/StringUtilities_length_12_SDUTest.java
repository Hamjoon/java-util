package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SDUTest {

    @Test
    public void testLength() {
        // null CharSequence should return 0
        assertEquals(0, StringUtilities.length((CharSequence) null));

        // Empty String
        assertEquals(0, StringUtilities.length(""));

        // Regular non‑empty String
        assertEquals(5, StringUtilities.length("hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("world");
        assertEquals(5, StringUtilities.length(sb));

        // Anonymous CharSequence implementation
        CharSequence custom = new CharSequence() {
            @Override
            public int length() {
                return 4;
            }

            @Override
            public char charAt(int index) {
                return "test".charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return "test".subSequence(start, end);
            }

            @Override
            public String toString() {
                return "test";
            }
        };
        assertEquals(4, StringUtilities.length(custom));
    }
}
