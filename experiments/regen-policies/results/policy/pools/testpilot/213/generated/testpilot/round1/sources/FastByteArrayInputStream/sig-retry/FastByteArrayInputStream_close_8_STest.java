package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code close()} method of {@link FastByteArrayInputStream}.
 */
public class FastByteArrayInputStream_close_8_STest {

    @Test
    public void testClose() {
        // Arrange – create a stream with known data
        byte[] data = new byte[] {10, 20, 30};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act – read a byte to prove the stream is functional before closing
        assertEquals(10, stream.read());

        // Close the stream – should not throw
        stream.close();

        // Closing a second time must be a no‑op and must not throw
        stream.close();

        // Assert – any further read operation must indicate end‑of‑stream (‑1)
        assertEquals("Reading after close should return -1 (EOF)", -1, stream.read());

        // Assert – calling available() after close must return 0
        assertEquals("available() after close should return 0", 0, stream.available());
    }
}
