package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() {
        // 1. Null source should yield an empty byte array
        byte[] resultNull = ByteBufferConversions.toByteArray(null, null);
        assertNotNull("Result must not be null", resultNull);
        assertEquals("Null input should produce empty array", 0, resultNull.length);

        // 2. Empty ByteBuffer should also yield an empty byte array
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
        byte[] resultEmpty = ByteBufferConversions.toByteArray(emptyBuffer, null);
        assertNotNull("Result must not be null", resultEmpty);
        assertEquals("Empty ByteBuffer should produce empty array", 0, resultEmpty.length);

        // 3. Non‑empty ByteBuffer should return its remaining bytes
        byte[] original = new byte[] {10, 20, 30, 40, 50};
        ByteBuffer buffer = ByteBuffer.wrap(original);
        // Simulate a partial read by moving the position
        buffer.position(1); // now remaining bytes are {20,30,40,50}
        byte[] expected = new byte[] {20, 30, 40, 50};

        byte[] result = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals("ByteBuffer remaining bytes should be returned", expected, result);
    }
}
