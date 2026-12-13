package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_reset_4_SBTest {

    @Test
    public void testReset() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write some data and verify the size reflects it
        byte[] firstChunk = new byte[] {10, 20, 30, 40, 50};
        baos.write(firstChunk);
        assertEquals("Size after first write", firstChunk.length, baos.size());
        assertArrayEquals("Content after first write", firstChunk, baos.toByteArray());

        // Reset the stream and verify it is empty
        baos.reset();
        assertEquals("Size after reset should be 0", 0, baos.size());
        assertArrayEquals("Content after reset should be empty", new byte[0], baos.toByteArray());

        // Write new data after reset and verify it starts from the beginning
        byte[] secondChunk = new byte[] {99, 88, 77};
        baos.write(secondChunk);
        assertEquals("Size after second write", secondChunk.length, baos.size());
        assertArrayEquals("Content after second write", secondChunk, baos.toByteArray());
    }
}
