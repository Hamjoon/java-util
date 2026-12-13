package com.cedarsoftware.util;

import org.junit.Test;

import java.io.StringReader;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FastReader_read_4_STest {

    @Test
    public void testRead() throws Exception {
        // Prepare a source string and wrap it with FastReader.
        // FastReader's public constructor requires a Reader and two int parameters
        // (buffer size and read‑ahead limit). The exact values are not important for
        // this test, so we use reasonable defaults.
        String source = "HelloWorld";
        FastReader fastReader = new FastReader(new StringReader(source), 1024, 0);

        // Buffer filled with a sentinel value so we can verify untouched positions.
        char[] buffer = new char[10];
        Arrays.fill(buffer, '-');

        // Read 5 characters into the buffer starting at offset 2.
        int readCount = fastReader.read(buffer, 2, 5);
        assertEquals("First read should return the requested length", 5, readCount);
        // Verify that the characters were placed correctly.
        assertEquals('-', buffer[0]);
        assertEquals('-', buffer[1]);
        assertEquals('H', buffer[2]);
        assertEquals('e', buffer[3]);
        assertEquals('l', buffer[4]);
        assertEquals('l', buffer[5]);
        assertEquals('o', buffer[6]);
        assertEquals('-', buffer[7]);
        assertEquals('-', buffer[8]);
        assertEquals('-', buffer[9]);

        // Read the remaining 5 characters (no offset this time).
        readCount = fastReader.read(buffer, 0, 5);
        assertEquals("Second read should also return the requested length", 5, readCount);
        assertEquals('W', buffer[0]);
        assertEquals('o', buffer[1]);
        assertEquals('r', buffer[2]);
        assertEquals('l', buffer[3]);
        assertEquals('d', buffer[4]);

        // Attempt to read past the end of the stream; should return -1.
        readCount = fastReader.read(buffer, 0, 1);
        assertEquals("Reading after EOF should return -1", -1, readCount);
    }
}
