package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests the {@code close()} method of {@link FastByteArrayInputStream}.
 * The implementation is expected to be a no‑op, so the stream should remain usable
 * after being closed and multiple close calls should not cause any side effects.
 */
public class FastByteArrayInputStream_close_8_SBTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: a simple byte array and a stream over it
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: read the first byte, then close the stream
        int firstByte = stream.read();
        assertEquals("First byte should be 10", 10, firstByte);

        // close should not throw and should be a no‑op
        stream.close();

        // The stream must still be usable after close
        int secondByte = stream.read();
        assertEquals("Second byte should be 20 after close", 20, secondByte);

        // Verify that the remaining bytes are still available
        int available = stream.available();
        assertEquals("Three bytes should remain after reading two", 3, available);

        // Closing again must also be safe
        stream.close();

        // Continue reading to the end to ensure normal behavior
        assertEquals(30, stream.read());
        assertEquals(40, stream.read());
        assertEquals(50, stream.read());
        assertEquals(-1, stream.read()); // end of stream
    }
}
