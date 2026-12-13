package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a String (no Converter supplied)
        // -----------------------------------------------------------------
        CharBuffer fromString = CharBufferConversions.toCharBuffer("hello", null);
        assertNotNull("Resulting CharBuffer should not be null", fromString);
        assertEquals("CharBuffer content should match the source String", "hello", fromString.toString());

        // -----------------------------------------------------------------
        // 2. Direct conversion from a char[] (no Converter supplied)
        // -----------------------------------------------------------------
        char[] chars = new char[] { 'a', 'b', 'c' };
        CharBuffer fromCharArray = CharBufferConversions.toCharBuffer(chars, null);
        assertNotNull("Resulting CharBuffer should not be null", fromCharArray);
        assertEquals("CharBuffer content should match the source char[]", "abc", fromCharArray.toString());

        // -----------------------------------------------------------------
        // 3. Conversion of an unsupported type using a supplied Converter
        // -----------------------------------------------------------------
        Object unsupported = new Object();                     // some type that CharBufferConversions does not handle directly
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("converted");

        // Mock the Converter to return the expected CharBuffer when asked to convert the unsupported object
        Mockito.when(mockConverter.convert(unsupported, CharBuffer.class)).thenReturn(expectedBuffer);

        CharBuffer fromConverter = CharBufferConversions.toCharBuffer(unsupported, mockConverter);
        assertSame("When a Converter is supplied, its result should be returned directly", expectedBuffer, fromConverter);

        // Verify that the mock was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unsupported, CharBuffer.class);
    }
}
