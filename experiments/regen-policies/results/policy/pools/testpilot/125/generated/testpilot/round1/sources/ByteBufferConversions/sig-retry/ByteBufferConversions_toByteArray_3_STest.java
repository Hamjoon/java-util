package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toByteArray_3_STest {

    /**
     * Verify that a direct {@link ByteBuffer} is converted to a byte array containing
     * exactly the remaining bytes of the buffer.
     */
    @Test
    public void testToByteArray_directByteBuffer() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{1, 2, 3, 4});
        byte[] result = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals(new byte[]{1, 2, 3, 4}, result);
    }

    /**
     * Verify that a {@link ByteBuffer} that has a non‑zero position returns only the
     * bytes from the current position to the limit (i.e. the “remaining” bytes).
     */
    @Test
    public void testToByteArray_byteBufferWithOffset() {
        byte[] data = new byte[]{5, 6, 7, 8, 9};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // Move the position so that only the last three bytes are “remaining”.
        buffer.position(2);
        byte[] result = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals(new byte[]{7, 8, 9}, result);
    }

    /**
     * Verify that when the source type is not directly supported, the method delegates
     * to the supplied {@link Converter}.
     */
    @Test
    public void testToByteArray_delegatesToConverter() {
        // Arrange a mock converter that knows how to turn a String into a byte[]
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "hello";
        byte[] expected = source.getBytes();
        Mockito.when(mockConverter.convert(source, byte[].class)).thenReturn(expected);

        // Act
        byte[] result = ByteBufferConversions.toByteArray(source, mockConverter);

        // Assert
        assertArrayEquals(expected, result);
        Mockito.verify(mockConverter).convert(source, byte[].class);
    }
}
