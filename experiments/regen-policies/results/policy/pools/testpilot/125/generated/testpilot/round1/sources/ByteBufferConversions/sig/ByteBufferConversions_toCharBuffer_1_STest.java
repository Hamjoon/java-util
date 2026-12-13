package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String sourceString = "JUnitTest";
        CharBuffer sourceBuffer = CharBuffer.wrap("AlreadyCharBuffer");

        // Act – convert a String
        CharBuffer fromString = ByteBufferConversions.toCharBuffer(sourceString, mockConverter);
        // Act – convert an existing CharBuffer
        CharBuffer fromBuffer = ByteBufferConversions.toCharBuffer(sourceBuffer, mockConverter);

        // Assert – String conversion yields a CharBuffer with the same content
        assertNotNull("Resulting CharBuffer should not be null", fromString);
        assertEquals("Length of CharBuffer should match source string length",
                sourceString.length(), fromString.length());
        assertEquals("Content of CharBuffer should equal the source string",
                sourceString, fromString.toString());

        // Assert – Passing a CharBuffer returns the same instance (no copy)
        assertSame("When a CharBuffer is supplied, the same instance should be returned",
                sourceBuffer, fromBuffer);

        // Verify that the Converter was never invoked – the method should handle these types directly
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
