package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

/**
 * Tests for {@link FastByteArrayInputStream#read(byte[], int, int)}.
 */
public class FastByteArrayInputStream_read_2_STest {

    @Test
    public void testRead() {
        // source data for the stream
        byte[] source = new byte[]{10, 20, 30, 40, 50, 60};

        // create the stream
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);

        // destination buffer filled with a sentinel value
        byte[] buffer = new byte[10];
        Arrays.fill(buffer, (byte) -1);

        // 1️⃣ read 4 bytes starting at offset 2 in the destination buffer
        int read = in.read(buffer, 2, 4);
        assertEquals("Should read 4 bytes", 4, read);
        assertEquals(10, buffer[2]);
        assertEquals(20, buffer[3]);
        assertEquals(30, buffer[4]);
        assertEquals(40, buffer[5]);

        // untouched positions must still contain the sentinel
        assertEquals(-1, buffer[0]);
        assertEquals(-1, buffer[1]);
        assertEquals(-1, buffer[6]);

        // 2️⃣ read the remaining 2 bytes (the stream now has only 2 bytes left)
        read = in.read(buffer, 0, 5);
        assertEquals("Should read the remaining 2 bytes", 2, read);
        assertEquals(50, buffer[0]);
        assertEquals(60, buffer[1]);

        // 3️⃣ further reads must return -1 (EOF)
        read = in.read(buffer, 0, 1);
        assertEquals("EOF should be indicated by -1", -1, read);

        // 4️⃣ verify that illegal arguments are rejected
        try {
            in.read(null, 0, 1);
            fail("Expected NullPointerException for null buffer");
        } catch (NullPointerException ignored) {
        }

        try {
            in.read(buffer, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            in.read(buffer, 0, buffer.length + 1);
            fail("Expected IndexOutOfBoundsException for length exceeding buffer size");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
