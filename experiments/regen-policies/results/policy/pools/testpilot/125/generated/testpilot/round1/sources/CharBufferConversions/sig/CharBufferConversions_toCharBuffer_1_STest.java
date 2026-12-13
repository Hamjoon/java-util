package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // 1. Convert a String – should produce a CharBuffer containing the same characters.
        CharBuffer fromString = CharBufferConversions.toCharBuffer("hello", null);
        assertNotNull("Resulting CharBuffer from String should not be null", fromString);
        assertEquals("CharBuffer content from String is incorrect", "hello", fromString.toString());

        // 2. Convert a char[] – should produce a CharBuffer with the array's contents.
        char[] chars = new char[]{'a', 'b', 'c'};
        CharBuffer fromArray = CharBufferConversions.toCharBuffer(chars, null);
        assertNotNull("Resulting CharBuffer from char[] should not be null", fromArray);
        assertEquals("CharBuffer content from char[] is incorrect", "abc", fromArray.toString());

        // 3. Use a custom Converter – the method should delegate to the Converter when it cannot handle the type itself.
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expected = CharBuffer.wrap("converted");
        Mockito.when(mockConverter.convert(Mockito.eq("custom"), Mockito.eq(CharBuffer.class)))
               .thenReturn(expected);

        CharBuffer fromCustom = CharBufferConversions.toCharBuffer("custom", mockConverter);
        assertSame("CharBuffer should be the one returned by the custom Converter", expected, fromCustom);
        Mockito.verify(mockConverter).convert("custom", CharBuffer.class);
    }
}
