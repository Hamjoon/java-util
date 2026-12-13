package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SUTest {

    @Test
    public void testClose() {
        // Arrange: create a stream with some data
        byte[] data = new byte[] { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act: close the stream
        stream.close();

        // Assert: subsequent read operations should indicate end of stream
        int readResult = stream.read();
        assertEquals("After closing, read() should return -1", -1, readResult);

        // Also verify that calling close again does not throw an exception
        stream.close(); // should be a no‑op / safe
    }
}
