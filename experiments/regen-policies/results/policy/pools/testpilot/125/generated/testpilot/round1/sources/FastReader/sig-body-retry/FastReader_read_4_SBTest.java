package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;

public class FastReader_read_4_SBTest {

    @Test
    public void testRead() throws IOException {
        // Prepare a FastReader over a known string.
        String source = "HelloWorld";
        // FastReader requires a Reader and two int arguments (buffer size and max chars).
        // Use a reasonably large buffer and -1 for unlimited characters.
        FastReader reader = new FastReader(new StringReader(source), 1024, -1);

        // Buffer larger than needed so we can test the offset handling.
        char[] buffer = new char[15];
        // Fill buffer with a sentinel value to detect unchanged positions.
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = '*';
        }

        // First read: request 5 characters, start writing at offset 2.
        int readCount1 = reader.read(buffer, 2, 5);
        assertEquals("First read should return 5 characters", 5, readCount1);
        // Verify that the characters were placed correctly.
        assertEquals('H', buffer[2]);
        assertEquals('e', buffer[3]);
        assertEquals('l', buffer[4]);
        assertEquals('l', buffer[5]);
        assertEquals('o', buffer[6]);
        // Positions before and after the written range should remain the sentinel.
        assertEquals('*', buffer[0]);
        assertEquals('*', buffer[1]);
        assertEquals('*', buffer[7]);

        // Second read: request the remaining 5 characters, write from the start of the buffer.
        int readCount2 = reader.read(buffer, 0, 5);
        assertEquals("Second read should return the remaining 5 characters", 5, readCount2);
        assertEquals('W', buffer[0]);
        assertEquals('o', buffer[1]);
        assertEquals('r', buffer[2]);
        assertEquals('l', buffer[3]);
        assertEquals('d', buffer[4]);

        // Third read: attempt to read beyond EOF, should return -1.
        int readCount3 = reader.read(buffer, 0, 1);
        assertEquals("Reading after EOF should return -1", -1, readCount3);
    }
}
