package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SBUTest {

    /**
     * Verifies that {@link StringUtilities#length(CharSequence)} correctly handles
     * <ul>
     *   <li>null references (returns 0)</li>
     *   <li>empty CharSequence instances</li>
     *   <li>standard {@link String} objects</li>
     *   <li>mutable {@link StringBuilder} instances</li>
     *   <li>a custom {@link CharSequence} implementation</li>
     * </ul>
     */
    @Test
    public void testLength() {
        // null should be treated as length 0
        assertEquals("null CharSequence should have length 0", 0, StringUtilities.length(null));

        // empty String
        assertEquals("empty String should have length 0", 0, StringUtilities.length(""));

        // non‑empty String
        String hello = "Hello, world!";
        assertEquals("String length should match String.length()", hello.length(),
                StringUtilities.length(hello));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("StringBuilder");
        assertEquals("StringBuilder length should match its length()", sb.length(),
                StringUtilities.length(sb));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'a', 'b', 'c', 'd', 'e'};

            @Override
            public int length() {
                return data.length;
            }

            @Override
            public char charAt(int index) {
                return data[index];
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return new String(data, start, end - start);
            }

            @Override
            public String toString() {
                return new String(data);
            }
        };
        assertEquals("Custom CharSequence length should be 5", 5, StringUtilities.length(custom));
    }
}
