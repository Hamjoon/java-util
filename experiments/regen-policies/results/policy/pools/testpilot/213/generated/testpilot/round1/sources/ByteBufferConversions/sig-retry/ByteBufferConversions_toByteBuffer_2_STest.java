package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toByteBuffer_2_STest {

    /**
     * A minimal {@link Converter} implementation that knows how to turn a {@code byte[]} into a {@link ByteBuffer}.
     * The real library provides a full‑featured implementation, but for the purpose of this unit test we only need
     * to support the single conversion used here.
     */
    private static final Converter BYTE_ARRAY_TO_BYTEBUFFER = new Converter() {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            if (source instanceof byte[] && ByteBuffer.class.equals(targetClass)) {
                return (T) ByteBuffer.wrap((byte[]) source);
            }
            throw new IllegalArgumentException(
                    "Unsupported conversion: " + source.getClass() + " -> " + targetClass);
        }
    };

    @Test
    public void testToByteBuffer() {
        // 1. Convert a byte[] into a ByteBuffer using the custom Converter
        byte[] sourceArray = new byte[]{10, 20, 30, 40};
        ByteBuffer bufferFromArray = ByteBufferConversions.toByteBuffer(sourceArray, BYTE_ARRAY_TO_BYTEBUFFER);
        assertNotNull("Resulting ByteBuffer should not be null", bufferFromArray);
        assertEquals("ByteBuffer should contain the same number of bytes as the source array",
                sourceArray.length, bufferFromArray.remaining());

        // Verify the content
        byte[] extracted = new byte[bufferFromArray.remaining()];
        bufferFromArray.get(extracted);
        assertArrayEquals("ByteBuffer content must match the source array", sourceArray, extracted);

        // 2. Pass an existing ByteBuffer – the method should return the same instance
        ByteBuffer original = ByteBuffer.allocate(8);
        original.putLong(0x1122334455667788L);
        original.flip(); // prepare for reading

        // The converter is irrelevant when the source is already a ByteBuffer, but we pass the same one for consistency
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, BYTE_ARRAY_TO_BYTEBUFFER);
        assertSame("When a ByteBuffer is supplied, the same instance should be returned", original, result);

        // Ensure the content is unchanged
        assertEquals("Long value should be preserved", 0x1122334455667788L, result.getLong());
    }
}
