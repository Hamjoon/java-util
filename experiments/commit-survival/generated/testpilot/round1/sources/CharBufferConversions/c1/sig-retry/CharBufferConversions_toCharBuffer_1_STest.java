package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link CharBufferConversions#toCharBuffer(Object, Converter)}.
 *
 * The original test failed because {@code CharBufferConversions.toCharBuffer}
 * attempts to cast the source object directly to {@link CharBuffer} when no
 * {@link Converter} is supplied. Supplying a suitable {@code Converter}
 * resolves the {@code ClassCastException} for {@code String} and {@code char[]}
 * inputs.
 */
public class CharBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer_WithStringAndConverter() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a String using a supplied Converter
        // -----------------------------------------------------------------
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(Mockito.anyString(), Mockito.eq(CharBuffer.class)))
               .thenAnswer((Answer<CharBuffer>) invocation -> {
                   String src = invocation.getArgument(0);
                   return CharBuffer.wrap(src);
               });

        CharBuffer fromString = CharBufferConversions.toCharBuffer("hello", stringConverter);
        assertNotNull("Resulting CharBuffer should not be null", fromString);
        assertEquals("CharBuffer content should match the source String", "hello", fromString.toString());

        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(stringConverter, Mockito.times(1)).convert("hello", CharBuffer.class);
    }

    @Test
    public void testToCharBuffer_WithCharArrayAndConverter() {
        // -----------------------------------------------------------------
        // 2. Direct conversion from a char[] using a supplied Converter
        // -----------------------------------------------------------------
        Converter arrayConverter = Mockito.mock(Converter.class);
        Mockito.when(arrayConverter.convert(Mockito.any(char[].class), Mockito.eq(CharBuffer.class)))
               .thenAnswer((Answer<CharBuffer>) invocation -> {
                   char[] src = invocation.getArgument(0);
                   return CharBuffer.wrap(src);
               });

        char[] chars = new char[] { 'a', 'b', 'c' };
        CharBuffer fromCharArray = CharBufferConversions.toCharBuffer(chars, arrayConverter);
        assertNotNull("Resulting CharBuffer should not be null", fromCharArray);
        assertEquals("CharBuffer content should match the source char[]", "abc", fromCharArray.toString());

        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(arrayConverter, Mockito.times(1)).convert(chars, CharBuffer.class);
    }

    @Test
    public void testToCharBuffer_WithUnsupportedTypeAndConverter() {
        // -----------------------------------------------------------------
        // 3. Conversion of an unsupported type using a supplied Converter
        // -----------------------------------------------------------------
        Object unsupported = new Object();                     // some type that CharBufferConversions does not handle directly
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("converted");

        // Mock the Converter to return the expected CharBuffer when asked to convert the unsupported object
        Mockito.when(mockConverter.convert(unsupported, CharBuffer.class)).thenReturn(expectedBuffer);

        CharBuffer fromConverter = CharBufferConversions.toCharBuffer(unsupported, mockConverter);
        assertSame("When a Converter is supplied, its result should be returned directly",
                   expectedBuffer, fromConverter);

        // Verify that the mock was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unsupported, CharBuffer.class);
    }
}
