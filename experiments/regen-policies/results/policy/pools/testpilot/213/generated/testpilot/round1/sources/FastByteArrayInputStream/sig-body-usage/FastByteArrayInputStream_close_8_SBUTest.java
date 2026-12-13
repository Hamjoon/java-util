package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SBUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream with known content
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: read a couple of bytes before closing
        assertEquals('h', stream.read());
        assertEquals('e', stream.read());

        // Close the stream – the method should not throw
        stream.close();

        // Verify that the stream can still be used after close (FastByteArrayInputStream's close is a no‑op)
        assertEquals('l', stream.read());
        assertEquals('l', stream.read());
        assertEquals('o', stream.read());

        // End of stream should be indicated by -1
        assertEquals(-1, stream.read());
    }
}
