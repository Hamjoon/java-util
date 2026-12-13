package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

/**
 * Tests for {@link FastByteArrayInputStream#close()}.
 */
public class FastByteArrayInputStream_close_8_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream with known data
        byte[] data = new byte[] { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: reading before close works as expected
        assertEquals(10, stream.read());

        // Close the stream
        stream.close();

        // Verify that a second close does not throw an exception (idempotent)
        stream.close();

        // After close, any further read operation should indicate end‑of‑stream (return -1)
        assertEquals("Read after close should return -1", -1, stream.read());

        // Also verify that read(byte[]) returns -1 after close
        assertEquals("read(byte[]) after close should return -1", -1, stream.read(new byte[1]));
    }
}
