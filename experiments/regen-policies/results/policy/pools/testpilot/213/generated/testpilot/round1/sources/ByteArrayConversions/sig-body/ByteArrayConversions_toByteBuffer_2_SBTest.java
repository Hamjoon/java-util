package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;

public class ByteArrayConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Normal case: wrap a byte[] and verify contents
        byte[] source = new byte[] { 10, 20, 30, 40 };
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, null);
        assertNotNull("Returned ByteBuffer should not be null", buffer);
        assertEquals("Buffer limit should match source length", source.length, buffer.limit());
        assertEquals("Buffer position should start at 0", 0, buffer.position());

        // Verify each byte is correctly wrapped
        for (int i = 0; i < source.length; i++) {
            assertEquals("Byte at index " + i + " should match source", source[i], buffer.get(i));
        }

        // Verify that the buffer shares the underlying array (wrap does not copy)
        source[0] = 99;
        assertEquals("Modification of source array should be visible in buffer", (byte) 99, buffer.get(0));

        // Error case: passing a non‑byte[] should result in ClassCastException
        try {
            ByteArrayConversions.toByteBuffer("not a byte array", null);
            fail("Expected ClassCastException when passing a non‑byte[] argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
