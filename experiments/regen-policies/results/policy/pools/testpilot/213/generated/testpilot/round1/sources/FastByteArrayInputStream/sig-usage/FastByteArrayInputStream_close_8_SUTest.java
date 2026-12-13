package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream with some data
        byte[] data = new byte[] { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act: close the stream
        stream.close();

        // Assert: subsequent read operations should throw IOException
        try {
            stream.read();
            fail("Expected IOException after closing the stream");
        } catch (IOException expected) {
            // Expected path – the stream is closed
        }

        // Also verify that calling close again does not throw an exception
        stream.close(); // should be a no‑op / safe
    }
}
