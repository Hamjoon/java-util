package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_reset_6_STest {

    @Test
    public void testReset() throws IOException {
        // Prepare a known byte sequence
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Read the first half of the data
        byte[] firstHalf = new byte[5];
        int readFirst = in.read(firstHalf);
        assertEquals("Should read 5 bytes the first time", 5, readFirst);
        assertArrayEquals("First half should match", "Hello".getBytes(StandardCharsets.UTF_8), firstHalf);

        // Reset the stream – it should go back to the beginning
        in.reset();

        // After reset, the stream should report the full length as available
        assertEquals("Available bytes after reset should equal full length", data.length, in.available());

        // Read the whole content again
        byte[] all = new byte[data.length];
        int totalRead = 0;
        int n;
        while ((n = in.read(all, totalRead, all.length - totalRead)) != -1) {
            totalRead += n;
        }
        assertEquals("Should have read the full length after reset", data.length, totalRead);
        assertArrayEquals("Content after reset should be identical to original", data, all);

        // Verify that after reading to the end, available is zero
        assertEquals("No bytes should be available after full read", 0, in.available());

        // Reset again and ensure we can read from the start once more
        in.reset();
        assertEquals("Available bytes after second reset should equal full length", data.length, in.available());
        int firstByte = in.read();
        assertEquals("First byte after second reset should match original", data[0] & 0xFF, firstByte);
    }
}
