package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange: a mock Converter that returns UTF‑8 as the charset
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Input containing ASCII and non‑ASCII characters
        String input = "Hello, 世界";

        // Convert the string to a ByteBuffer using the same charset the converter will use
        ByteBuffer byteBuffer = ByteBuffer.wrap(input.getBytes(StandardCharsets.UTF_8));

        // Act: invoke the method under test
        CharBuffer result = ByteBufferConversions.toCharBuffer(byteBuffer, converter);

        // Assert: the CharBuffer is not null and contains the expected characters
        assertNotNull("Resulting CharBuffer should not be null", result);
        assertEquals("CharBuffer content should match the original string", input, result.toString());
    }
}
