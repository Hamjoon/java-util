package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream with known content
        byte[] data = new byte[] { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: read a byte before closing to ensure the stream works normally
        assertEquals(10, stream.read());

        // Close the stream – the method under test
        stream.close();

        // After close, the stream should behave as an exhausted stream:
        //  * read() returns -1 (EOF)
        //  * available() returns 0
        //  * subsequent close() calls are harmless
        assertEquals(-1, stream.read());
        assertEquals(0, stream.available());

        // Closing again must not throw any exception
        stream.close();
    }
}
