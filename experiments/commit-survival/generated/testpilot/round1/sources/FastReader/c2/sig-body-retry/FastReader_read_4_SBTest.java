package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;
import java.util.Arrays;

public class FastReader_read_4_SBTest {

    @Test
    public void testRead() throws IOException {
        // Prepare a source string and a FastReader wrapping it.
        // FastReader's public constructor requires a Reader plus two int arguments
        // (buffer size and a secondary size/limit). The exact values are not
        // important for the semantics of this test, so we use reasonable defaults.
        String source = "HelloWorld";
        FastReader reader = new FastReader(new StringReader(source), 1024, 0);

        // Buffer larger than needed so we can test the offset handling
        char[] buffer = new char[20];
        // Fill the buffer with a sentinel value to detect unwritten slots
        Arrays.fill(buffer, '*');

        // 1st read: read 5 characters into the buffer starting at offset 5
        int readCount1 = reader.read(buffer, 5, 5);
        assertEquals("First read should return 5", 5, readCount1);
        // Verify that the characters were placed at the correct offset
        assertEquals('H', buffer[5]);
        assertEquals('e', buffer[6]);
        assertEquals('l', buffer[7]);
        assertEquals('l', buffer[8]);
        assertEquals('o', buffer[9]);
        // Slots before and after the written region should remain unchanged
        for (int i = 0; i < 5; i++) {
            assertEquals("Pre‑offset region should stay unchanged", '*', buffer[i]);
        }
        for (int i = 10; i < buffer.length; i++) {
            assertEquals("Post‑region should stay unchanged", '*', buffer[i]);
        }

        // 2nd read: read the remaining 5 characters into the buffer starting at offset 0
        int readCount2 = reader.read(buffer, 0, 5);
        assertEquals("Second read should return 5", 5, readCount2);
        assertEquals('W', buffer[0]);
        assertEquals('o', buffer[1]);
        assertEquals('r', buffer[2]);
        assertEquals('l', buffer[3]);
        assertEquals('d', buffer[4]);

        // 3rd read: attempt to read past EOF – should return -1 and not modify the buffer
        char[] beforeEof = Arrays.copyOf(buffer, buffer.length);
        int readCount3 = reader.read(buffer, 0, 3);
        assertEquals("Read after EOF should return -1", -1, readCount3);
        assertArrayEquals("Buffer must remain unchanged after EOF read", beforeEof, buffer);
    }
}
