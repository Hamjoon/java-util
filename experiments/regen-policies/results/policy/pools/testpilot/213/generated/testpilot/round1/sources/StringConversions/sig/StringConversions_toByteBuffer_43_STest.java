package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toByteBuffer(Object, Converter)}.
 */
public class StringConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer() {
        // 1. Convert a String – should produce a UTF‑8 encoded ByteBuffer
        ByteBuffer stringBuf = StringConversions.toByteBuffer("test", null);
        byte[] expectedStringBytes = "test".getBytes(StandardCharsets.UTF_8);
        assertEquals("String conversion length mismatch", expectedStringBytes.length, stringBuf.remaining());
        byte[] actualStringBytes = new byte[stringBuf.remaining()];
        stringBuf.get(actualStringBytes);
        assertArrayEquals("String conversion content mismatch", expectedStringBytes, actualStringBytes);

        // 2. Convert a byte[] – should wrap the same array (content must match)
        byte[] rawBytes = new byte[]{10, 20, 30};
        ByteBuffer arrayBuf = StringConversions.toByteBuffer(rawBytes, null);
        assertEquals("byte[] conversion length mismatch", rawBytes.length, arrayBuf.remaining());
        byte[] actualArrayBytes = new byte[arrayBuf.remaining()];
        arrayBuf.get(actualArrayBytes);
        assertArrayEquals("byte[] conversion content mismatch", rawBytes, actualArrayBytes);

        // 3. Use a mock Converter for an unsupported type (e.g., Integer)
        Converter mockConverter = Mockito.mock(Converter.class);
        ByteBuffer mockResult = ByteBuffer.wrap(new byte[]{5, 6, 7});
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ByteBuffer.class))).thenReturn(mockResult);

        ByteBuffer convertedBuf = StringConversions.toByteBuffer(42, mockConverter);
        assertSame("Converter should be used for unsupported types", mockResult, convertedBuf);
        Mockito.verify(mockConverter).convert(42, ByteBuffer.class);
    }
}
