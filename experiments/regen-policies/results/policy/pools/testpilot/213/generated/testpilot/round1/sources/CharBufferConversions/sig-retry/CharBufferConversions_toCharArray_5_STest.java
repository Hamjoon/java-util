package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

/**
 * Tests for {@link CharBufferConversions#toCharArray(Object, Converter)}.
 *
 * The original test attempted to pass a {@link String} directly to {@code toCharArray},
 * but the current implementation of {@code CharBufferConversions.toCharArray} expects
 * either a {@link CharBuffer} or a {@code char[]} (or other types handled internally).
 * Passing a {@code String} results in a {@code ClassCastException}.  This test has been
 * updated to use a {@code CharBuffer} that wraps the string's characters, which is
 * compatible with the method under test.
 */
public class CharBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // a mock Converter – the method under test does not need any specific behavior
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a CharBuffer that wraps a String – should produce a char[] with the same characters
        String str = "Hello";
        CharBuffer stringBuffer = CharBuffer.wrap(str.toCharArray());
        char[] fromStringBuffer = CharBufferConversions.toCharArray(stringBuffer, converter);
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, fromStringBuffer);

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
