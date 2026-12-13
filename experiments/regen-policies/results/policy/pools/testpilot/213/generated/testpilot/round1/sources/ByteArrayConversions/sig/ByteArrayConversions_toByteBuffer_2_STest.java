package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteArrayConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBuffer() {
        // 1. null input should return null (converter is irrelevant)
        assertNull(ByteArrayConversions.toByteBuffer(null, null));

        // 2. When the source is already a ByteBuffer it should be returned unchanged
        ByteBuffer original = ByteBuffer.allocate(4);
        original.putInt(0x01020304);
        original.flip(); // prepare for reading
        ByteBuffer same = ByteArrayConversions.toByteBuffer(original, null);
        assertSame("ByteBuffer instance should be returned unchanged", original, same);

        // 3. When the source is a byte[] it should be wrapped in a new ByteBuffer with identical content
        byte[] bytes = new byte[]{1, 2, 3, 4};
        ByteBuffer wrapped = ByteArrayConversions.toByteBuffer(bytes, null);
        assertNotNull("Resulting ByteBuffer must not be null", wrapped);
        // read back the bytes without altering the original buffer position
        byte[] readBack = new byte[bytes.length];
        wrapped.rewind();
        wrapped.get(readBack);
        assertArrayEquals("ByteBuffer must contain the same bytes as the source array", bytes, readBack);

        // 4. For an unsupported type the method must delegate to the supplied Converter
        Object unknown = new Object();
        byte[] converted = new byte[]{9, 8, 7};
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, byte[].class)).thenReturn(converted);

        ByteBuffer fromConverter = ByteArrayConversions.toByteBuffer(unknown, mockConverter);
        assertNotNull("ByteBuffer produced via Converter must not be null", fromConverter);
        byte[] fromConvRead = new byte[converted.length];
        fromConverter.rewind();
        fromConverter.get(fromConvRead);
        assertArrayEquals("ByteBuffer must contain the bytes returned by the Converter", converted, fromConvRead);

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, byte[].class);
    }
}
