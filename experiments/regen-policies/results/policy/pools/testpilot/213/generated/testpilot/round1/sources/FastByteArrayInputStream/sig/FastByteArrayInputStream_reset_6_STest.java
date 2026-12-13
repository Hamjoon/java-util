// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// com.cedarsoftware.util.FastByteArrayInputStream
// public void reset()
import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_reset_6_STest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create a known byte array and the stream under test
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act: read the first two bytes
        int firstByte = stream.read();
        int secondByte = stream.read();

        // Verify the initial reads are as expected
        assertEquals("First byte before reset should be 10", 10, firstByte);
        assertEquals("Second byte before reset should be 20", 20, secondByte);

        // Act: reset the stream to the beginning (default mark is 0)
        stream.reset();

        // Act: read the first two bytes again after reset
        int firstAfterReset = stream.read();
        int secondAfterReset = stream.read();

        // Assert: the bytes after reset should match the original first two bytes
        assertEquals("First byte after reset should be 10", 10, firstAfterReset);
        assertEquals("Second byte after reset should be 20", 20, secondAfterReset);
    }
}
