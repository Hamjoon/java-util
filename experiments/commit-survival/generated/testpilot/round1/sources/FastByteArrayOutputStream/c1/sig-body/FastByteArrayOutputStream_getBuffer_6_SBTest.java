package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_getBuffer_6_SBTest {

    @Test
    public void testGetBuffer() {
        // Arrange: create a stream and write a known sequence of bytes
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {10, 20, 30, 40, 50};
        baos.write(firstChunk, 0, firstChunk.length);

        // Act: obtain the buffer copy
        byte[] buffer = baos.getBuffer();

        // Assert 1: the returned buffer contains exactly the bytes written so far
        assertArrayEquals("Buffer should contain the bytes that were written", firstChunk, buffer);

        // Assert 2: the returned buffer is a copy, not the internal mutable array
        // (modifying the returned array must not affect the stream's internal state)
        buffer[0] = (byte) 99;
        byte[] afterModification = baos.getBuffer(); // get a fresh copy from the stream
        assertEquals("Modifying the returned buffer must not change the stream's data",
                     firstChunk[0] & 0xFF, afterModification[0] & 0xFF);

        // Act 3: write additional data to force an internal buffer expansion
        byte[] secondChunk = new byte[100];
        for (int i = 0; i < secondChunk.length; i++) {
            secondChunk[i] = (byte) i;
        }
        baos.write(secondChunk, 0, secondChunk.length);

        // Act 4: retrieve the buffer again
        byte[] expandedBuffer = baos.getBuffer();

        // Assert 3: the expanded buffer contains the concatenation of both writes
        byte[] expected = new byte[firstChunk.length + secondChunk.length];
        System.arraycopy(firstChunk, 0, expected, 0, firstChunk.length);
        System.arraycopy(secondChunk, 0, expected, firstChunk.length, secondChunk.length);
        assertArrayEquals("Buffer after expansion should contain all written bytes", expected, expandedBuffer);

        // Assert 4: the length of the returned buffer matches the total count of bytes written
        assertEquals("Returned buffer length must equal total bytes written",
                     firstChunk.length + secondChunk.length, expandedBuffer.length);
    }
}
