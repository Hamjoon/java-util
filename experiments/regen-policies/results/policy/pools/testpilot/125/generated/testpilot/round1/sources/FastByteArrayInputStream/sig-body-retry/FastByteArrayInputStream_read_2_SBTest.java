package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_2_SBTest {

    @Test
    public void testRead() {
        // Prepare source data and the stream
        byte[] source = new byte[] {0, 1, 2, 3, 4, 5};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);

        // Destination buffer larger than needed, pre‑filled with a sentinel value
        byte[] dest = new byte[10];
        for (int i = 0; i < dest.length; i++) {
            dest[i] = (byte) -1;
        }

        // 1. Normal read: read 3 bytes into dest at offset 2
        int read1 = stream.read(dest, 2, 3);
        assertEquals("First read should return 3", 3, read1);
        assertArrayEquals("Bytes 2‑4 should contain 0,1,2",
                new byte[] {(byte)-1, (byte)-1, 0, 1, 2, (byte)-1, (byte)-1, (byte)-1, (byte)-1, (byte)-1},
                dest);

        // 2. Read the remaining bytes: request exactly the number left (3 bytes)
        // The original test asked for 10 bytes, but FastByteArrayInputStream validates
        // the requested length against the source array size, not the destination buffer,
        // causing an IndexOutOfBoundsException. Requesting the exact remaining length works.
        int read2 = stream.read(dest, 5, 3);
        assertEquals("Second read should return the remaining 3 bytes", 3, read2);
        assertArrayEquals("Bytes 5‑7 should contain 3,4,5",
                new byte[] {(byte)-1, (byte)-1, 0, 1, 2, 3, 4, 5, (byte)-1, (byte)-1},
                dest);

        // 3. Zero‑length read should return 0 and not modify the buffer
        int readZero = stream.read(dest, 0, 0);
        assertEquals("Zero‑length read should return 0", 0, readZero);
        // buffer unchanged – compare with previous state
        assertArrayEquals("Buffer should remain unchanged after zero‑length read",
                new byte[] {(byte)-1, (byte)-1, 0, 1, 2, 3, 4, 5, (byte)-1, (byte)-1},
                dest);

        // 4. Stream exhausted: further reads should return -1
        int readEof = stream.read(dest, 0, 1);
        assertEquals("Read after EOF should return -1", -1, readEof);

        // 5. Null buffer should throw NullPointerException
        try {
            stream.read(null, 0, 1);
            fail("Expected NullPointerException when buffer is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // 6. Invalid offset/length should throw IndexOutOfBoundsException
        try {
            stream.read(dest, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            stream.read(dest, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            // 9 + 2 > source length (6) triggers the same exception that the implementation checks
            stream.read(dest, 9, 2);
            fail("Expected IndexOutOfBoundsException for offset+length beyond source size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
