package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharArray_39_SBTest {

    @Test
    public void testToCharArray() {
        // Non‑empty string should be converted to its char array
        char[] hello = StringConversions.toCharArray("hello", null);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, hello);

        // Empty string should result in an empty char array (the EMPTY_CHAR_ARRAY constant)
        char[] empty = StringConversions.toCharArray("", null);
        assertEquals(0, empty.length);

        // An arbitrary object whose toString() returns a non‑empty value should be converted correctly
        char[] number = StringConversions.toCharArray(Integer.valueOf(42), null);
        assertArrayEquals(new char[]{'4', '2'}, number);
    }
}
