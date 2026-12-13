package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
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
        // 1. Direct conversion from a String – should produce a CharBuffer with the same content.
        String sourceString = "hello";
        CharBuffer fromString = CharBufferConversions.toCharBuffer(sourceString, null);
        assertNotNull("Resulting CharBuffer should not be null", fromString);
        assertEquals("CharBuffer content should match the source string", sourceString, fromString.toString());

        // 2. Passing an existing CharBuffer – the method should return the same instance.
        CharBuffer originalBuffer = CharBuffer.wrap("world");
        CharBuffer returnedBuffer = CharBufferConversions.toCharBuffer(originalBuffer, null);
        assertSame("When a CharBuffer is supplied, the same instance should be returned", originalBuffer, returnedBuffer);

        // 3. Conversion of an unsupported type via a supplied Converter.
        Integer number = 42;
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("42");
        // Configure the mock to return the expected CharBuffer when asked to convert the Integer.
        Mockito.when(mockConverter.convert(number, CharBuffer.class)).thenReturn(expectedBuffer);

        CharBuffer fromNumber = CharBufferConversions.toCharBuffer(number, mockConverter);
        assertSame("The Converter's result should be returned directly", expectedBuffer, fromNumber);
        // Verify that the mock was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(number, CharBuffer.class);
    }
}
