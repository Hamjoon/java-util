package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;

public class ByteBufferConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBuffer() {
        // 1. Convert a byte[] into a ByteBuffer
        byte[] sourceArray = new byte[] {10, 20, 30, 40};
        ByteBuffer bufferFromArray = ByteBufferConversions.toByteBuffer(sourceArray, null);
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
        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, null);
        assertSame("When a ByteBuffer is supplied, the same instance should be returned", original, result);
        // Ensure the content is unchanged
        assertEquals("Long value should be preserved", 0x1122334455667788L, result.getLong());
    }
}
