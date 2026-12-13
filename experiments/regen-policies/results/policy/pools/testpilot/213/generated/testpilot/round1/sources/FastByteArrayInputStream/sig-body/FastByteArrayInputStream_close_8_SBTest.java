package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: a simple byte array and the stream under test
        byte[] data = new byte[] {10, 20, 30};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: read a byte before closing
        assertEquals("First byte before close", 10, stream.read());

        // Act: close the stream – should not throw
        stream.close();

        // Assert: FastByteArrayInputStream (like ByteArrayInputStream) remains usable after close
        assertEquals("Second byte after close", 20, stream.read());
        assertEquals("Third byte after close", 30, stream.read());
        assertEquals("End of stream after close", -1, stream.read());

        // Act: close again to ensure idempotence
        stream.close(); // no exception expected
    }
}
