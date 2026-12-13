package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeBytes_3_SBTest {

    @Test
    public void testWriteBytes() {
        // Arrange
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {10, 20, 30, 40, 50};

        // Act – write a non‑empty array
        baos.writeBytes(firstChunk);

        // Assert – the internal buffer should contain exactly the written bytes
        assertArrayEquals("Buffer should match the first written array", firstChunk, baos.toByteArray());

        // Act – write a second array and verify concatenation
        byte[] secondChunk = new byte[] {60, 70, 80};
        baos.writeBytes(secondChunk);

        byte[] expected = new byte[firstChunk.length + secondChunk.length];
        System.arraycopy(firstChunk, 0, expected, 0, firstChunk.length);
        System.arraycopy(secondChunk, 0, expected, firstChunk.length, secondChunk.length);
        assertArrayEquals("Buffer should contain both arrays concatenated", expected, baos.toByteArray());

        // Act & Assert – passing null should result in NPE (the underlying write method will throw it)
        try {
            baos.writeBytes(null);
            fail("Expected NullPointerException when passing null to writeBytes");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
