package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStreamTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including constructors) in FastByteArrayInputStream
     * ----------------------------------------------------------------------
     *
     * FastByteArrayInputStream(byte[] buf)
     * int read()
     * int read(byte[] b, int off, int len)
     * long skip(long n)
     * int available()
     * void mark(int readLimit)
     * void reset()
     * boolean markSupported()
     * void close() throws IOException
     *
     */

    // --------------------- Basic functionality tests -------------------------

    @Test
    public void testReadSingleByte() {
        byte[] data = {10, 20, 30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(10, in.read());
        assertEquals(20, in.read());
        assertEquals(30, in.read());
        // end of stream
        assertEquals(-1, in.read());
    }

    @Test
    public void testReadByteArrayFull() {
        byte[] src = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);

        byte[] dst = new byte[5];
        int read = in.read(dst, 0, dst.length);
        assertEquals(5, read);
        assertArrayEquals(src, dst);
        assertEquals(-1, in.read()); // nothing left
    }

    @Test
    public void testReadByteArrayWithOffsetAndLength() {
        byte[] src = {11, 22, 33, 44, 55};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);

        byte[] dst = new byte[10];
        int read = in.read(dst, 2, 3); // should copy 11,22,33 into dst[2..4]
        assertEquals(3, read);
        assertEquals(0, dst[0]);
        assertEquals(0, dst[1]);
        assertEquals(11, dst[2]);
        assertEquals(22, dst[3]);
        assertEquals(33, dst[4]);
        // remaining bytes are still unread
        assertEquals(2, in.available());
    }

    @Test
    public void testReadByteArrayZeroLength() {
        byte[] src = {9, 8, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dst = new byte[3];
        int read = in.read(dst, 0, 0);
        assertEquals(0, read);
        // position must not have moved
        assertEquals(3, in.available());
    }

    @Test
    public void testSkipWithinBounds() {
        byte[] src = {5, 6, 7, 8, 9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        long skipped = in.skip(2);
        assertEquals(2L, skipped);
        assertEquals(7, in.read()); // should now be the third element
        assertEquals(3, in.available());
    }

    @Test
    public void testSkipBeyondEnd() {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read()); // end of stream
    }

    @Test
    public void testSkipNegative() {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(1, in.read()); // position unchanged
    }

    @Test
    public void testAvailable() {
        byte[] src = {100, 101, 102, 103};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        assertEquals(4, in.available());
        in.read();
        assertEquals(3, in.available());
        in.skip(2);
        assertEquals(0, in.available());
    }

    @Test
    public void testMarkAndReset() {
        byte[] src = {50, 51, 52, 53, 54};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        assertTrue(in.markSupported());

        in.read(); // read 50
        in.mark(0); // mark after first byte
        int a = in.read(); // 51
        int b = in.read(); // 52
        assertEquals(51, a);
        assertEquals(52, b);

        in.reset(); // back to mark (position after first byte)
        assertEquals(51, in.read()); // should read 51 again
    }

    @Test
    public void testResetWithoutExplicitMark() {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        in.read(); // consume first byte
        in.reset(); // should go back to start (default mark = 0)
        assertEquals(1, in.read());
    }

    @Test
    public void testMarkSupported() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertTrue(in.markSupported());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.close(); // should be a no‑op and not throw
    }

    // --------------------- Edge case & exception tests ---------------------

    @Test(expected = NullPointerException.class)
    public void testReadByteArray_NullBuffer() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArray_NegativeOffset() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dst = new byte[5];
        in.read(dst, -1, 3);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArray_NegativeLength() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dst = new byte[5];
        in.read(dst, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArray_OffsetLengthBeyondArray() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dst = new byte[4];
        // off=2, len=3 would require index 5 which is out of bounds
        in.read(dst, 2, 3);
    }

    @Test
    public void testReadFromEmptyStream() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, in.read());
        assertEquals(-1, in.read(new byte[1], 0, 1));
        assertEquals(0, in.available());
    }

    @Test
    public void testSkipZero() {
        byte[] src = {10, 20, 30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        long skipped = in.skip(0);
        assertEquals(0L, skipped);
        assertEquals(10, in.read());
    }

    @Test
    public void testMultipleMarksAndResets() {
        byte[] src = {5, 6, 7, 8};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);

        in.mark(0);          // mark at 0
        assertEquals(5, in.read());
        in.mark(0);          // new mark at position 1
        assertEquals(6, in.read());
        in.reset();          // back to position 1
        assertEquals(6, in.read()); // same byte again
        in.reset();          // back to position 1 again
        assertEquals(6, in.read());
    }

    @Test
    public void testAvailableAfterSkipAndRead() {
        byte[] src = {1,2,3,4,5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        assertEquals(5, in.available());
        in.skip(2);
        assertEquals(3, in.available());
        in.read();
        assertEquals(2, in.available());
    }
}
