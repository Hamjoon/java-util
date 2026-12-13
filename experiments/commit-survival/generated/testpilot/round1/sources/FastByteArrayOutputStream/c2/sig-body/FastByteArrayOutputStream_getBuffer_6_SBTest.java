package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_getBuffer_6_SBTest {

    @Test
    public void testGetBuffer() throws Exception {
        // Arrange: create a stream and write known data
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] written = new byte[] { 10, 20, 30, 40, 50 };
        baos.write(written);

        // Act: obtain the buffer copy
        byte[] buffer = baos.getBuffer();

        // Assert: the returned buffer matches the written data exactly
        assertArrayEquals("Buffer content should match written bytes", written, buffer);
        assertEquals("Buffer length should equal number of written bytes", written.length, buffer.length);

        // Modify the returned array and verify it does NOT affect the stream's internal state
        buffer[0] = (byte) 99;
        byte[] bufferAfterModification = baos.getBuffer();

        // The stream must still return the original data, proving a defensive copy was made
        assertEquals("First byte should remain unchanged in the stream after external modification",
                     written[0], bufferAfterModification[0]);
        assertArrayEquals("Subsequent calls must return the original data", written, bufferAfterModification);

        // Also ensure that each call returns a new array instance (no shared reference)
        assertNotSame("Each call to getBuffer should return a new array instance", buffer, bufferAfterModification);

        // Edge case: an empty stream should return an empty array, not null
        FastByteArrayOutputStream emptyBaos = new FastByteArrayOutputStream();
        byte[] emptyBuffer = emptyBaos.getBuffer();
        assertNotNull("Empty buffer should not be null", emptyBuffer);
        assertEquals("Empty buffer length should be zero", 0, emptyBuffer.length);
    }
}
