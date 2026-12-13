package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

public class FastByteArrayInputStreamTest {

    /* ----------------------------------------------------------------------
     *  Public API extraction
     * ----------------------------------------------------------------------
     *  Constructors
     *      FastByteArrayInputStream(byte[] buf)
     *
     *  Methods
     *      int read()
     *      int read(byte[] b, int off, int len)
     *      long skip(long n)
     *      int available()
     *      void mark(int readLimit)
     *      void reset()
     *      boolean markSupported()
     *      void close() throws IOException
     */

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testReadSingleByte() {
        byte[] data = {10, 20, 30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(10, in.read());
        assertEquals(20, in.read());
        assertEquals(30, in.read());
        // EOF should be -1
        assertEquals(-1, in.read());
    }

    @Test
    public void testReadByteArrayNormal() {
        byte[] data = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] target = new byte[5];
        int read = in.read(target, 0, target.length);
        assertEquals(5, read);
        assertArrayEquals(data, target);
        // further reads return -1
        assertEquals(-1, in.read(target, 0, 1));
    }

    @Test
    public void testReadByteArrayPartial() {
        byte[] data = {9, 8, 7, 6};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] target = new byte[10];
        int read = in.read(target, 2, 3); // should read 3 bytes into target[2..4]
        assertEquals(3, read);
        assertEquals(9, target[2] & 0xff);
        assertEquals(8, target[3] & 0xff);
        assertEquals(7, target[4] & 0xff);
        // remaining byte
        assertEquals(1, in.read(target, 0, 1));
        assertEquals(6, target[0] & 0xff);
    }

    @Test
    public void testReadByteArrayZeroLength() {
        byte[] data = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] target = new byte[5];
        int read = in.read(target, 1, 0);
        assertEquals(0, read);
        // position should not have moved
        assertEquals(3, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArrayNullBuffer() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeOffset() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2});
        byte[] target = new byte[5];
        in.read(target, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeLength() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2});
        byte[] target = new byte[5];
        in.read(target, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayLengthBeyondArray() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] target = new byte[4];
        // off=2, len=3 would exceed target length (4-2 =2)
        in.read(target, 2, 3);
    }

    // ----------------------------------------------------------------------
    //  skip(), available() tests
    // ----------------------------------------------------------------------
    @Test
    public void testSkipWithinBounds() {
        byte[] data = {0,1,2,3,4,5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(3);
        assertEquals(3L, skipped);
        assertEquals(3, in.read()); // should read value 3
        assertEquals(2, in.available());
    }

    @Test
    public void testSkipBeyondEnd() {
        byte[] data = {10,20};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10);
        assertEquals(2L, skipped); // only 2 bytes available
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testSkipNegative() {
        byte[] data = {5,6,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(5, in.read());
    }

    @Test
    public void testAvailable() {
        byte[] data = {11,22,33,44};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(4, in.available());
        in.read();
        assertEquals(3, in.available());
        in.skip(2);
        assertEquals(0, in.available());
    }

    // ----------------------------------------------------------------------
    //  mark/reset/markSupported tests
    // ----------------------------------------------------------------------
    @Test
    public void testMarkAndReset() {
        byte[] data = {100,101,102,103};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertTrue(in.markSupported());

        // read two bytes, mark, read another, reset, read again
        assertEquals(100, in.read());
        assertEquals(101, in.read());
        in.mark(0);
        assertEquals(102, in.read());
        in.reset();
        assertEquals(102, in.read()); // should read same byte again
        assertEquals(103, in.read());
        assertEquals(-1, in.read());
    }

    @Test
    public void testResetWithoutMarkUsesInitialPosition() {
        byte[] data = {9,8,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.read(); // move forward
        in.reset(); // without explicit mark, should go back to initial position (0)
        assertEquals(9, in.read());
    }

    // ----------------------------------------------------------------------
    //  close() test – should not throw any exception
    // ----------------------------------------------------------------------
    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.close(); // no exception expected
        // after close, stream should still behave like a normal InputStream (spec does not require otherwise)
        assertEquals(1, in.read());
    }
}
