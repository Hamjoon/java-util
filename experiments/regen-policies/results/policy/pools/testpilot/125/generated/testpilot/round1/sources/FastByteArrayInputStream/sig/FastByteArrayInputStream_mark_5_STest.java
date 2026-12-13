package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code mark(int)} method of {@link FastByteArrayInputStream}.
 * The test verifies that a mark can be set, that the supplied {@code readLimit}
 * does not affect the behaviour (as per the contract of {@code ByteArrayInputStream}),
 * and that {@code reset()} correctly returns the stream to the marked position.
 */
public class FastByteArrayInputStream_mark_5_STest {

    @Test
    public void testMark() throws Exception {
        // Prepare a known byte sequence.
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Read the first 5 bytes ("Hello").
        byte[] firstPart = new byte[5];
        int read = in.read(firstPart);
        assertEquals("Should read 5 bytes the first time", 5, read);
        assertArrayEquals("First part should be 'Hello'",
                "Hello".getBytes(StandardCharsets.UTF_8), firstPart);

        // Set a mark at the current position (after "Hello").
        // The readLimit argument is ignored by FastByteArrayInputStream, but we test with a non‑zero value.
        in.mark(10);

        // Read the remaining 5 bytes ("World").
        byte[] secondPart = new byte[5];
        read = in.read(secondPart);
        assertEquals("Should read the next 5 bytes", 5, read);
        assertArrayEquals("Second part should be 'World'",
                "World".getBytes(StandardCharsets.UTF_8), secondPart);

        // Reset to the previously set mark and read again.
        in.reset();

        byte[] afterReset = new byte[5];
        read = in.read(afterReset);
        assertEquals("After reset, should read 5 bytes again", 5, read);
        assertArrayEquals("After reset, bytes should again be 'World'",
                "World".getBytes(StandardCharsets.UTF_8), afterReset);

        // After consuming the whole stream, available() must be zero.
        assertEquals("No bytes should remain after full consumption", 0, in.available());

        // Verify that calling mark with a readLimit of zero behaves identically.
        // Re‑initialize the stream.
        in = new FastByteArrayInputStream(data);
        in.mark(0); // mark at the very beginning
        // Read the whole content.
        byte[] all = new byte[data.length];
        read = in.read(all);
        assertEquals("Should read all bytes", data.length, read);
        assertArrayEquals("All bytes should match original data", data, all);
        // Reset to the start and read the first byte again.
        in.reset();
        int firstByte = in.read();
        assertEquals("First byte after reset should be 'H'", 'H', firstByte);
    }
}
