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
        FastReader reader = new FastReader(new StringReader("HelloWorld"));
        char[] buffer = new char[20];

        // Fill the buffer with a sentinel value to detect unchanged regions.
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = '*';
        }

        // 1st read: request 5 characters starting at offset 5.
        int count1 = reader.read(buffer, 5, 5);
        assertEquals("First read should return 5 characters", 5, count1);
        assertArrayEquals("Buffer region before offset must stay unchanged",
                new char[]{'*','*','*','*','*','H','e','l','l','o','*','*','*','*','*','*','*','*','*','*'},
                buffer);

        // 2nd read: request the next 5 characters starting at offset 10.
        int count2 = reader.read(buffer, 10, 5);
        assertEquals("Second read should return 5 characters", 5, count2);
        assertArrayEquals("Buffer should now contain 'World' at the correct offset",
                new char[]{'*','*','*','*','*','H','e','l','l','o','W','o','r','l','d','*','*','*','*','*'},
                buffer);

        // 3rd read: attempt to read beyond EOF; should return -1.
        int count3 = reader.read(buffer, 0, 1);
        assertEquals("Reading after EOF should return -1", -1, count3);
    }
}
