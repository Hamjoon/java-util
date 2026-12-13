package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

/**
 * Tests for {@link CharBufferConversions#toCharArray(Object, Converter)}.
 */
public class CharBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // a mock Converter – the method under test does not need any specific behavior
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a String – should produce a char[] with the same characters
        String str = "Hello";
        char[] fromString = CharBufferConversions.toCharArray(str, converter);
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, fromString);

        // 2. Convert an existing char[] – should return an equal char[] (a copy or the same reference is acceptable)
        char[] original = new char[]{'a', 'b', 'c'};
        char[] fromCharArray = CharBufferConversions.toCharArray(original, converter);
        assertArrayEquals(original, fromCharArray);

        // 3. Convert a java.nio.CharBuffer – should produce a char[] with the buffer's contents
        CharBuffer buffer = CharBuffer.wrap(new char[]{'x', 'y', 'z'});
        char[] fromBuffer = CharBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, fromBuffer);
    }
}
