package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;

/**
 * Tests for {@link ByteBufferConversions#toByteArray(Object, Converter)}.
 */
public class ByteBufferConversions_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() {
        // -------------------------------------------------
        // 1) Normal, non‑empty ByteBuffer should be converted
        // -------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40};
        ByteBuffer buffer = ByteBuffer.wrap(source);
        byte[] result = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals("ByteBuffer should be converted to identical byte array", source, result);

        // -------------------------------------------------
        // 2) Empty ByteBuffer should yield the shared EMPTY_BYTE_ARRAY
        // -------------------------------------------------
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
        byte[] emptyResult = ByteBufferConversions.toByteArray(emptyBuffer, null);
        assertEquals("Empty ByteBuffer should return an empty array", 0, emptyResult.length);

        // -------------------------------------------------
        // 3) Null input should also yield an empty array
        // -------------------------------------------------
        byte[] nullResult = ByteBufferConversions.toByteArray(null, null);
        assertEquals("Null input should return an empty array", 0, nullResult.length);
    }
}
