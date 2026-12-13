package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.util.Arrays;

public class FastReader_read_4_STest {

    @Test
    public void testRead() throws Exception {
        // Prepare a FastReader over a known string.
        String source = "HelloWorld";
        // FastReader requires a Reader, a buffer size and a read‑ahead limit.
        // Use a reasonable buffer size (e.g., 1024) and a read‑ahead limit of 0.
        FastReader fr = new FastReader(new StringReader(source), 1024, 0);

        // Buffer larger than needed; fill with a sentinel value to detect untouched slots.
        char[] buf = new char[10];
        Arrays.fill(buf, '*');

        // 1️⃣ Read 5 characters starting at offset 2.
        int read1 = fr.read(buf, 2, 5);
        assertEquals("First read should return the requested length", 5, read1);
        // Verify the characters were placed correctly.
        assertEquals('H', buf[2]);
        assertEquals('e', buf[3]);
        assertEquals('l', buf[4]);
        assertEquals('l', buf[5]);
        assertEquals('o', buf[6]);
        // Slots outside the requested range must stay unchanged.
        assertEquals('*', buf[0]);
        assertEquals('*', buf[1]);
        assertEquals('*', buf[7]);
        assertEquals('*', buf[8]);
        assertEquals('*', buf[9]);

        // 2️⃣ Read the remaining 5 characters (the stream now points after "Hello").
        int read2 = fr.read(buf, 0, 5);
        assertEquals("Second read should return the remaining length", 5, read2);
        // Expected buffer content after the second read:
        // indices 0‑4 -> "World"
        // indices 5‑6 -> still "lo" from the first read
        // indices 7‑9 -> sentinel '*'
        char[] expectedAfterSecondRead = new char[] {
                'W', 'o', 'r', 'l', 'd',
                'l', 'o',
                '*', '*', '*'
        };
        assertArrayEquals("Buffer content after second read is incorrect", expectedAfterSecondRead, buf);

        // 3️⃣ Attempt to read past EOF; should return -1.
        int read3 = fr.read(buf, 0, 1);
        assertEquals("Reading after EOF should return -1", -1, read3);
    }
}
