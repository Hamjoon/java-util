package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_reset_4_SBTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create stream and write initial data
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {1, 2, 3, 4, 5};
        baos.write(firstChunk);
        // Verify initial state
        assertEquals("Initial size should match written bytes", firstChunk.length, baos.size());
        assertArrayEquals("Initial content should match written bytes", firstChunk, baos.toByteArray());

        // Act: reset the stream
        baos.reset();

        // Assert: after reset the stream should be empty
        assertEquals("Size after reset should be zero", 0, baos.size());
        assertArrayEquals("Content after reset should be empty", new byte[0], baos.toByteArray());

        // Act: write new data after reset
        byte[] secondChunk = new byte[] {9, 8};
        baos.write(secondChunk);

        // Assert: new data should be stored correctly and count should reflect only the new write
        assertEquals("Size after second write should match new bytes", secondChunk.length, baos.size());
        assertArrayEquals("Content after second write should match new bytes", secondChunk, baos.toByteArray());
    }
}
