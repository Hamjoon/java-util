package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

public class FastReader_read_4_STest {

    @Test
    public void testRead() throws IOException {
        // Prepare a FastReader over a known string
        FastReader reader = new FastReader(new StringReader("abcdef"));

        // Buffer larger than needed, pre‑filled with a sentinel value
        char[] buf = new char[10];
        for (int i = 0; i < buf.length; i++) {
            buf[i] = '_';
        }

        // 1st read: request 4 characters, starting at offset 2
        int n1 = reader.read(buf, 2, 4);
        assertEquals("First read should return 4 characters", 4, n1);
        char[] expectedAfterFirst = new char[] {
                '_', '_', 'a', 'b', 'c', 'd', '_', '_', '_', '_'
        };
        assertArrayEquals("Buffer content after first read is incorrect", expectedAfterFirst, buf);

        // 2nd read: request the remaining 2 characters, starting at offset 6
        int n2 = reader.read(buf, 6, 2);
        assertEquals("Second read should return 2 characters", 2, n2);
        char[] expectedAfterSecond = new char[] {
                '_', '_', 'a', 'b', 'c', 'd', 'e', 'f', '_', '_'
        };
        assertArrayEquals("Buffer content after second read is incorrect", expectedAfterSecond, buf);

        // 3rd read: request any characters – should be end of stream
        int n3 = reader.read(buf, 0, 5);
        assertEquals("Read at EOF should return -1", -1, n3);

        // Verify that a zero‑length read returns 0 and does not modify the buffer
        char[] snapshot = buf.clone();
        int nZero = reader.read(buf, 3, 0);
        assertEquals("Zero‑length read should return 0", 0, nZero);
        assertArrayEquals("Buffer must remain unchanged after zero‑length read", snapshot, buf);
    }
}
