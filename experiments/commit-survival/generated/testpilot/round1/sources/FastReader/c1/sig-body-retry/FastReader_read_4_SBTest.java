package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

public class FastReader_read_4_SBTest {

    @Test
    public void testRead() throws IOException {
        // Prepare a FastReader over a known string.
        String source = "HelloWorld";
        // FastReader's only public constructor requires a Reader and two int arguments
        // (buffer size and read‑ahead limit). Use a generous buffer size and a limit of 0.
        FastReader reader = new FastReader(new StringReader(source), 1024, 0);

        // Buffer larger than needed so we can test the offset handling.
        char[] buffer = new char[15];
        // Fill buffer with a sentinel value to detect untouched positions.
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = '*';
        }

        // Read 5 characters starting at offset 2.
        int charsRead = reader.read(buffer, 2, 5);
        assertEquals("Should read 5 characters", 5, charsRead);
        // Expected buffer content: **Hello*********
        assertEquals('*', buffer[0]);
        assertEquals('*', buffer[1]);
        assertEquals('H', buffer[2]);
        assertEquals('e', buffer[3]);
        assertEquals('l', buffer[4]);
        assertEquals('l', buffer[5]);
        assertEquals('o', buffer[6]);
        // Positions after the read should remain untouched.
        for (int i = 7; i < buffer.length; i++) {
            assertEquals("Position " + i + " should be untouched", '*', buffer[i]);
        }

        // Read the remaining 5 characters (World) without offset.
        charsRead = reader.read(buffer, 0, 5);
        assertEquals("Should read remaining 5 characters", 5, charsRead);
        assertArrayEquals(
                new char[]{'W', 'o', 'r', 'l', 'd', 'l', 'o', '*', '*', '*', '*', '*', '*', '*', '*'},
                buffer);

        // Subsequent read should indicate end‑of‑stream with -1.
        charsRead = reader.read(buffer, 0, 1);
        assertEquals("EOF should return -1", -1, charsRead);
    }
}
