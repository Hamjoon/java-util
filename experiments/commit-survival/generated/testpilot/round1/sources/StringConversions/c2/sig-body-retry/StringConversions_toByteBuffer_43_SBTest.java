package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link StringConversions#toByteBuffer(Object, Converter)}.
 */
public class StringConversions_toByteBuffer_43_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple string and a mock Converter that knows how to turn it into a byte[]
        String input = "hello world";
        byte[] expectedBytes = input.getBytes(StandardCharsets.UTF_8);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // The StringConversions implementation ultimately calls converter.convert(..., byte[].class)
        Mockito.when(mockConverter.convert(eq(input), eq(byte[].class))).thenReturn(expectedBytes);

        // StringConversions also asks the converter for its options to obtain the charset.
        // Provide a real ConverterOptions instance with a UTF‑8 charset to avoid NPE.
        ConverterOptions options = new ConverterOptions();
        options.setCharset(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Act – invoke the method under test
        ByteBuffer result = StringConversions.toByteBuffer(input, mockConverter);

        // Assert – the ByteBuffer should wrap the exact byte[] we supplied
        assertNotNull("Resulting ByteBuffer must not be null", result);
        // The buffer should be positioned at the start and its remaining bytes should equal the array length
        assertEquals("ByteBuffer remaining should match byte array length",
                expectedBytes.length, result.remaining());

        // Verify the content byte‑by‑byte
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("ByteBuffer content must match the expected UTF‑8 bytes", expectedBytes, actual);

        // Verify that the mock was used exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(eq(input), eq(byte[].class));
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
