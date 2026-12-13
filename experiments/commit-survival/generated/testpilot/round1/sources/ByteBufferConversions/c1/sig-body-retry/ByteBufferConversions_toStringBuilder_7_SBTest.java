package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class ByteBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange: create a mock Converter that knows how to convert a ByteBuffer to a CharBuffer
        Converter converter = Mockito.mock(Converter.class);
        CharBuffer expectedCharBuffer = CharBuffer.wrap("converted-value");

        // The source value must be a ByteBuffer, not a String, because the method expects a ByteBuffer.
        ByteBuffer sourceByteBuffer = ByteBuffer.wrap("source-value".getBytes(StandardCharsets.UTF_8));

        // Mock the conversion: when the converter is asked to convert the ByteBuffer to CharBuffer,
        // it should return the prepared CharBuffer.
        Mockito.when(converter.convert(sourceByteBuffer, CharBuffer.class))
               .thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(sourceByteBuffer, converter);

        // Assert: the result should contain the characters from the CharBuffer returned by the mock
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("converted-value", result.toString());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1))
               .convert(sourceByteBuffer, CharBuffer.class);
    }
}
