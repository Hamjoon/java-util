package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharArray_39_SBTest {

    @Test
    public void testToCharArray() {
        // 1. Normal non‑empty string
        char[] result1 = StringConversions.toCharArray("Hello", null);
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, result1);

        // 2. Empty string should yield an empty char array
        char[] result2 = StringConversions.toCharArray("", null);
        assertArrayEquals(new char[0], result2);

        // 3. Object with a custom toString() implementation
        Object custom = new Object() {
            @Override
            public String toString() {
                return "World";
            }
        };
        char[] result3 = StringConversions.toCharArray(custom, null);
        assertArrayEquals(new char[]{'W', 'o', 'r', 'l', 'd'}, result3);
    }
}
