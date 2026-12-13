package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeBytes_3_SBTest {

    @Test
    public void testWriteBytes() {
        // Arrange
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };

        // Act
        baos.writeBytes(data);

        // Assert – the stream should contain exactly the bytes written
        assertEquals("Stream size should match array length", data.length, baos.size());
        assertArrayEquals("Stream content should match the written array", data, baos.toByteArray());

        // Additional check – passing null should result in NPE (delegated to write method)
        try {
            baos.writeBytes(null);
            fail("Expected NullPointerException when writing a null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
