package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_STest {

    @Test
    public void testRead() {
        // Prepare a byte array with a mix of positive, zero, and negative values.
        byte[] data = new byte[] { 0, 1, -1, 127 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Read first byte (0) and verify the returned int value.
        int first = stream.read();
        assertEquals("First byte should be 0", 0, first);

        // Read second byte (1) and verify.
        int second = stream.read();
        assertEquals("Second byte should be 1", 1, second);

        // Read third byte (-1). In Java InputStream.read() the byte is unsigned,
        // so -1 (0xFF) should be returned as 255.
        int third = stream.read();
        assertEquals("Third byte should be 255 (unsigned -1)", 255, third);

        // Read fourth byte (127) and verify.
        int fourth = stream.read();
        assertEquals("Fourth byte should be 127", 127, fourth);

        // After all bytes are consumed, read() must return -1 to indicate EOF.
        int eof = stream.read();
        assertEquals("EOF should be indicated by -1", -1, eof);

        // Verify that subsequent reads continue to return -1.
        assertEquals("Subsequent reads after EOF should still be -1", -1, stream.read());

        // Additional sanity check: an empty stream should immediately return -1.
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Empty stream should return -1 on first read", -1, emptyStream.read());
    }
}
