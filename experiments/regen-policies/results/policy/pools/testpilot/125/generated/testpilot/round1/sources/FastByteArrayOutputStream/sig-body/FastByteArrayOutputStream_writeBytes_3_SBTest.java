package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeBytes_3_SBTest {

    @Test
    public void testWriteBytes() {
        // Arrange
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] payload = new byte[] { 10, 20, 30, 40, 50 };

        // Act
        stream.writeBytes(payload);

        // Assert – the stream should contain exactly the bytes we wrote
        assertArrayEquals("The written bytes should match the source array", payload, stream.toByteArray());

        // Act & Assert – passing a null array must throw NullPointerException
        try {
            stream.writeBytes(null);
            fail("Expected NullPointerException when writing a null byte array");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
