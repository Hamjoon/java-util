package com.cedarsoftware.util.convert;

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
        // 1. Normal, non‑empty ByteBuffer should be converted
        //    to a byte array containing the same data.
        // -------------------------------------------------
        byte[] original = new byte[] {10, 20, 30, 40, 50};
        ByteBuffer buffer = ByteBuffer.wrap(original);
        byte[] fromBuffer = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals("ByteBuffer should be converted to identical byte array", original, fromBuffer);

        // -------------------------------------------------
        // 2. Empty ByteBuffer should result in an empty array
        //    (the method returns a constant EMPTY_BYTE_ARRAY,
        //    but we only need to verify length == 0).
        // -------------------------------------------------
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
        byte[] fromEmpty = ByteBufferConversions.toByteArray(emptyBuffer, null);
        assertNotNull("Result must never be null", fromEmpty);
        assertEquals("Empty ByteBuffer must yield empty byte array", 0, fromEmpty.length);

        // -------------------------------------------------
        // 3. Null input should throw a NullPointerException.
        // -------------------------------------------------
        assertThrows("Null input must throw NullPointerException",
                NullPointerException.class,
                () -> ByteBufferConversions.toByteArray(null, null));
    }
}
