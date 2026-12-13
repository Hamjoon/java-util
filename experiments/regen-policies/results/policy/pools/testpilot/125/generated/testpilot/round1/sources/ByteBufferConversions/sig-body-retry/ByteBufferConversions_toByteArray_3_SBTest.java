package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;

/**
 * Tests for {@link ByteBufferConversions#toByteArray(Object, Converter)}.
 */
public class ByteBufferConversions_toByteArray_3_SBTest {

    @Test
    public void testToByteArray_normalAndEmpty() {
        // -------------------------------------------------
        // 1) Normal, non‑empty ByteBuffer should be converted
        // -------------------------------------------------
        byte[] source = new byte[] {10, 20, 30, 40};
        ByteBuffer buffer = ByteBuffer.wrap(source);
        byte[] result = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals("ByteBuffer should be converted to identical byte array", source, result);

        // -------------------------------------------------
        // 2) Empty ByteBuffer should yield an empty array
        // -------------------------------------------------
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
        byte[] emptyResult = ByteBufferConversions.toByteArray(emptyBuffer, null);
        assertEquals("Empty ByteBuffer should return an empty array", 0, emptyResult.length);
    }

    @Test
    public void testToByteArray_nullInput() {
        // The current implementation does not accept a null source; it throws NPE.
        // Verify that this behaviour is observed.
        assertThrows(NullPointerException.class,
                () -> ByteBufferConversions.toByteArray(null, null));
    }
}
