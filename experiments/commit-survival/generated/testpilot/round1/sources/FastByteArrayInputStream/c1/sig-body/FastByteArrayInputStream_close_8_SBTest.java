package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SBTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream with known content
        byte[] data = "test".getBytes("UTF-8");
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: reading before close works
        int firstByte = stream.read();
        assertEquals('t', firstByte);

        // Act: close the stream – should not throw
        stream.close();

        // Assert: subsequent read either returns -1 (EOF) or throws IOException.
        // Both behaviours are acceptable for a close implementation.
        try {
            int afterClose = stream.read();
            assertEquals("After close, read() should return -1 (EOF)", -1, afterClose);
        } catch (IOException e) {
            // Expected for some implementations – test passes
        }

        // Act & Assert: calling close again must be safe and not throw
        stream.close(); // no exception expected
    }
}
