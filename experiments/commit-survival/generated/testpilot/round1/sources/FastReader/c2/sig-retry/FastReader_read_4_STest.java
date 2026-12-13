package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringReader;

public class FastReader_read_4_STest {

    @Test
    public void testRead() throws IOException {
        // Prepare a FastReader that will supply six characters.
        // FastReader's constructor requires a Reader, a buffer size, and a read‑ahead limit.
        // The buffer size of 8 is more than enough for the six‑character input,
        // and a read‑ahead limit of 0 disables mark support (not needed for this test).
        FastReader reader = new FastReader(new StringReader("abcdef"), 8, 0);

        // Buffer larger than needed so we can test the offset handling.
        char[] buffer = new char[10];
        // Fill the buffer with a sentinel value to detect unwanted writes.
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = '*';
        }

        // 1st read: request 4 chars, start writing at offset 2.
        int readCount1 = reader.read(buffer, 2, 4);
        assertEquals("First read should return 4", 4, readCount1);
        // Verify that the characters were placed at the correct offset.
        assertEquals('a', buffer[2]);
        assertEquals('b', buffer[3]);
        assertEquals('c', buffer[4]);
        assertEquals('d', buffer[5]);
        // Positions outside the written range must remain unchanged.
        assertEquals('*', buffer[0]);
        assertEquals('*', buffer[1]);
        assertEquals('*', buffer[6]);

        // 2nd read: request the remaining 2 chars, write from the beginning of the buffer.
        int readCount2 = reader.read(buffer, 0, 2);
        assertEquals("Second read should return 2", 2, readCount2);
        assertEquals('e', buffer[0]);
        assertEquals('f', buffer[1]);

        // 3rd read: request any more data – should hit EOF and return -1.
        int readCountEof = reader.read(buffer, 0, 1);
        assertEquals("EOF read should return -1", -1, readCountEof);

        // 4th read: request zero length – should return 0 and not modify the buffer.
        char[] beforeZeroRead = buffer.clone();
        int readZero = reader.read(buffer, 3, 0);
        assertEquals("Zero‑length read should return 0", 0, readZero);
        assertArrayEquals("Buffer must stay unchanged after zero‑length read", beforeZeroRead, buffer);
    }
}
