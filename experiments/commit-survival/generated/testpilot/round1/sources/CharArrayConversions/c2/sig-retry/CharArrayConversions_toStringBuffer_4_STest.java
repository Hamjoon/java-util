package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharArrayConversions_toStringBuffer_4_STest {

    @Test
    public void testToStringBuffer_withCharArray() {
        // Char array should be converted directly without using a Converter
        char[] chars = new char[] { 'a', 'b', 'c' };
        StringBuffer sb = CharArrayConversions.toStringBuffer(chars, null);
        assertNotNull("Result should not be null for char[] input", sb);
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testToStringBuffer_withString() {
        // A plain String should be turned into a StringBuffer.
        // CharArrayConversions only accepts a char[]; therefore we convert the String to a char[] first.
        String source = "hello world";
        StringBuffer sb = CharArrayConversions.toStringBuffer(source.toCharArray(), null);
        assertNotNull("Result should not be null for String input", sb);
        assertEquals(source, sb.toString());
    }
}
