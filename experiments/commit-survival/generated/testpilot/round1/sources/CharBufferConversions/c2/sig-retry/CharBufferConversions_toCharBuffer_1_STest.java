package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharBuffer(Object, Converter)}.
 *
 * The original test attempted to convert a {@link String} directly without providing a {@link Converter},
 * which caused a {@code ClassCastException} because {@code CharBufferConversions.toCharBuffer}
 * only returns the source when it is already a {@code CharBuffer} or delegates to the supplied
 * {@code Converter} for other types.  This fixed version supplies a mock {@code Converter}
 * that knows how to handle {@code String} and {@code Integer} inputs.
 */
public class CharBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // --------------------------------------------------------------------
        // 1. Convert a String via a supplied Converter – should produce a
        //    CharBuffer with the same content.
        // --------------------------------------------------------------------
        String sourceString = "hello";

        // Create a mock Converter that knows how to convert a String to CharBuffer.
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer stringBuffer = CharBuffer.wrap(sourceString);
        Mockito.when(mockConverter.convert(sourceString, CharBuffer.class)).thenReturn(stringBuffer);

        CharBuffer fromString = CharBufferConversions.toCharBuffer(sourceString, mockConverter);
        assertNotNull("Resulting CharBuffer should not be null", fromString);
        assertEquals("CharBuffer content should match the source string", sourceString, fromString.toString());

        // Verify that the mock was invoked exactly once for the String conversion.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceString, CharBuffer.class);

        // --------------------------------------------------------------------
        // 2. Passing an existing CharBuffer – the method should return the same instance.
        // --------------------------------------------------------------------
        CharBuffer originalBuffer = CharBuffer.wrap("world");
        CharBuffer returnedBuffer = CharBufferConversions.toCharBuffer(originalBuffer, null);
        assertSame("When a CharBuffer is supplied, the same instance should be returned",
                originalBuffer, returnedBuffer);

        // --------------------------------------------------------------------
        // 3. Conversion of an unsupported type (Integer) via a supplied Converter.
        // --------------------------------------------------------------------
        Integer number = 42;
        CharBuffer expectedBuffer = CharBuffer.wrap("42");
        // Configure the mock to return the expected CharBuffer when asked to convert the Integer.
        Mockito.when(mockConverter.convert(number, CharBuffer.class)).thenReturn(expectedBuffer);

        CharBuffer fromNumber = CharBufferConversions.toCharBuffer(number, mockConverter);
        assertSame("The Converter's result should be returned directly", expectedBuffer, fromNumber);

        // Verify that the mock was invoked exactly once for the Integer conversion.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(number, CharBuffer.class);
    }
}
