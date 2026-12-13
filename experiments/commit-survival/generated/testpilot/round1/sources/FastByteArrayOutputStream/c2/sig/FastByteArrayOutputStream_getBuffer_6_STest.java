package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FastByteArrayOutputStream_getBuffer_6_STest {

    @Test
    public void testGetBuffer() {
        // Arrange: create a stream and write known data
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = "hello".getBytes();
        baos.write(data, 0, data.length);

        // Act: obtain the internal buffer
        byte[] buffer = baos.getBuffer();

        // Assert: the buffer length must be at least the amount of data written
        assertTrue("Buffer length should be >= data length", buffer.length >= data.length);

        // Assert: the first bytes of the buffer must match the data written
        for (int i = 0; i < data.length; i++) {
            assertEquals("Byte at index " + i + " should match", data[i], buffer[i]);
        }

        // Assert: modifying the returned buffer should affect the stream's content
        buffer[0] = (byte) 'H';
        byte[] result = baos.toByteArray();
        assertEquals("Modified first byte should be reflected in toByteArray()", (byte) 'H', result[0]);
    }
}
