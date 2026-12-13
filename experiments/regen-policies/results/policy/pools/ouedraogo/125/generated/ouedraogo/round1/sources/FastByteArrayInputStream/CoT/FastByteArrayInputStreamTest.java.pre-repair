package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStreamTest {

    // ------------------------------------------------------------------------
    // Public methods of FastByteArrayInputStream (including constructor)
    // ------------------------------------------------------------------------
    // FastByteArrayInputStream(byte[] buf)
    // int read()
    // int read(byte[] b, int off, int len)
    // long skip(long n)
    // int available()
    // void mark(int readLimit)
    // void reset()
    // boolean markSupported()
    // void close() throws IOException
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorAndAvailable() {
        byte[] data = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals("Initial available bytes should match array length", data.length, in.available());
    }

    @Test
    public void testReadSingleByte() {
        byte[] data = {10, 20, 30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(10, in.read());
        assertEquals(20, in.read());
        assertEquals(30, in.read());
        // EOF
        assertEquals(-1, in.read());
    }

    @Test
    public void testReadByteArrayFull() {
        byte[] data = {5, 6, 7, 8};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[4];
        int len = in.read(dest, 0, dest.length);
        assertEquals(4, len);
        assertArrayEquals(data, dest);
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testReadByteArrayPartial() {
        byte[] data = {9, 10, 11, 12, 13};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[3];
        int len = in.read(dest, 0, 2); // read first two bytes
        assertEquals(2, len);
        assertArrayEquals(new byte[]{9, 10, 0}, dest);
        assertEquals(3, in.available()); // 5 - 2 = 3 remaining
        // read the rest
        len = in.read(dest, 0, dest.length);
        assertEquals(3, len);
        assertArrayEquals(new byte[]{11, 12, 13}, dest);
    }

    @Test
    public void testReadByteArrayZeroLength() {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[5];
        int len = in.read(dest, 2, 0); // len = 0
        assertEquals(0, len);
        // Position should not have moved
        assertEquals(3, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArrayNullBuffer() {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayInvalidOffsetLength_NegativeOffset() {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[5];
        in.read(dest, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayInvalidOffsetLength_NegativeLength() {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[5];
        in.read(dest, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayInvalidOffsetLength_Overflow() {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[5];
        // off + len exceeds dest length
        in.read(dest, 3, 3);
    }

    @Test
    public void testReadAfterEofReturnsMinusOne() {
        byte[] data = {42};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(42, in.read());
        assertEquals(-1, in.read()); // first EOF
        assertEquals(-1, in.read()); // subsequent reads stay -1
    }

    @Test
    public void testReadByteArrayAfterEofReturnsMinusOne() {
        byte[] data = {1, 2};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] dest = new byte[2];
        assertEquals(2, in.read(dest, 0, 2));
        assertEquals(-1, in.read(dest, 0, 1)); // EOF
    }

    @Test
    public void testSkipWithinBounds() {
        byte[] data = {0, 1, 2, 3, 4};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(2);
        assertEquals(2L, skipped);
        assertEquals(3, in.available());
        assertEquals(2, in.read()); // should read the third element (value 2)
    }

    @Test
    public void testSkipBeyondEnd() {
        byte[] data = {5, 6, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10); // request more than available
        assertEquals(3L, skipped); // only 3 bytes can be skipped
        assertEquals(0, in.available());
        assertEquals(-1, in.read()); // EOF after skip
    }

    @Test
    public void testSkipNegative() {
        byte[] data = {9, 8, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(3, in.available()); // position unchanged
    }

    @Test
    public void testMarkAndReset() {
        byte[] data = {11, 22, 33, 44};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(11, in.read()); // consume first byte
        in.mark(0); // mark at position 1
        assertEquals(22, in.read());
        assertEquals(33, in.read());
        in.reset(); // back to mark (position 1)
        assertEquals(22, in.read()); // should read 22 again
        assertEquals(33, in.read()); // then 33 again
    }

    @Test
    public void testMarkSupported() {
        byte[] data = {};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertTrue(in.markSupported());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        // close should be a no‑op but must not throw
        in.close();
        // after close the stream should still be usable (as per InputStream contract)
        assertEquals(1, in.read());
    }
}
