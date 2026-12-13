package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_reset_4_STest {

    @Test
    public void testReset() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();

        // Write some data and verify the size and content
        byte[] firstChunk = new byte[] {1, 2, 3, 4};
        stream.write(firstChunk, 0, firstChunk.length);
        assertEquals("Size before reset should match written bytes", firstChunk.length, stream.size());
        assertArrayEquals("Content before reset should match written bytes", firstChunk, stream.toByteArray());

        // Reset the stream and verify it is empty
        stream.reset();
        assertEquals("Size after reset should be zero", 0, stream.size());
        assertArrayEquals("Content after reset should be empty", new byte[0], stream.toByteArray());

        // Write new data after reset and verify it works as a fresh stream
        byte[] secondChunk = new byte[] {5, 6};
        stream.write(secondChunk, 0, secondChunk.length);
        assertEquals("Size after writing post‑reset should match new bytes", secondChunk.length, stream.size());
        assertArrayEquals("Content after writing post‑reset should match new bytes", secondChunk, stream.toByteArray());
    }
}
