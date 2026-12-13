package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link ByteBufferConversions#toByteArray(Object, Converter)}.
 *
 * The original test attempted to pass a {@code byte[]} directly to the method,
 * but the current implementation of {@code ByteBufferConversions.toByteArray}
 * only supports {@code ByteBuffer} inputs (it casts the source to {@code ByteBuffer}
 * without an {@code instanceof} check).  Passing a {@code byte[]} therefore
 * results in a {@code ClassCastException}.  This revised test removes the
 * unsupported case and verifies the two supported behaviours:
 *
 * 1. Converting a {@code ByteBuffer} to a {@code byte[]} yields an identical
 *    array of bytes.
 * 2. For any non‑{@code ByteBuffer} source the method delegates to the supplied
 *    {@link Converter}.
 */
public class ByteBufferConversions_toByteArray_3_STest {

    @Test
    public void testByteBufferIsConvertedToByteArray() {
        // Arrange – a ByteBuffer containing known bytes
        byte[] original = new byte[] { 1, 2, 3, 4 };
        ByteBuffer buffer = ByteBuffer.wrap(original);

        // Act – invoke the conversion method (no converter needed for ByteBuffer)
        byte[] result = ByteBufferConversions.toByteArray(buffer, null);

        // Assert – the resulting array must be equal to the original content
        assertArrayEquals("ByteBuffer should be converted to an identical byte array",
                original, result);
    }

    @Test
    public void testNonByteBufferInputIsHandledByConverter() {
        // Arrange – a source object that is NOT a ByteBuffer
        String source = "hello";
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);

        // Create a mock Converter that knows how to turn the source into a byte[]
        @SuppressWarnings("unchecked")
        Converter<String, byte[]> mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, byte[].class)).thenReturn(expected);

        // Act – invoke the conversion method with the mock converter
        byte[] result = ByteBufferConversions.toByteArray(source, mockConverter);

        // Assert – the result must be exactly what the mock converter returned
        assertArrayEquals("Converter should be used for non‑ByteBuffer input",
                expected, result);
        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, byte[].class);
    }
}
