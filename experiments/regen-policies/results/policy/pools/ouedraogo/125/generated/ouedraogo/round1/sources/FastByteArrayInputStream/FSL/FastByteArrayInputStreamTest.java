package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    @Test
    public void testReadSingleByteReturnsUnsignedValue() throws Exception {
        byte[] data = new byte[] { (byte)0x7F, (byte)0x80, (byte)0xFF };
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(0x7F, in.read());          // 127
        assertEquals(0x80, in.read());          // 128 (unsigned)
        assertEquals(0xFF, in.read());          // 255 (unsigned)
        assertEquals(-1, in.read());            // end of stream
    }

    @Test
    public void testReadIntoArrayExactLength() throws Exception {
        byte[] src = "HelloWorld".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dst = new byte[10];

        int read = in.read(dst, 0, dst.length);
        assertEquals(10, read);
        assertArrayEquals(src, dst);
        assertEquals(-1, in.read()); // stream exhausted
    }

    @Test
    public void testReadIntoArrayPartialAndOffset() throws Exception {
        byte[] src = "ABCDEFGHIJ".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dst = new byte[15];
        // leave first 5 bytes untouched
        int read = in.read(dst, 5, 4); // read "ABCD" into dst[5..8]
        assertEquals(4, read);
        assertEquals((byte)'A', dst[5]);
        assertEquals((byte)'D', dst[8]);

        // read remaining 6 bytes
        read = in.read(dst, 9, 6);
        assertEquals(6, read);
        assertEquals((byte)'E', dst[9]);
        assertEquals((byte)'J', dst[14]);

        // next read should be -1
        assertEquals(-1, in.read(dst, 0, 1));
    }

    @Test
    public void testReadIntoArrayZeroLength() throws Exception {
        byte[] src = "data".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dst = new byte[5];
        int read = in.read(dst, 2, 0);
        assertEquals(0, read);
        // position should not have moved
        assertEquals(src.length, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoArrayNullBufferThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeOffsetThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[10]);
        byte[] dst = new byte[5];
        in.read(dst, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeLengthThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[10]);
        byte[] dst = new byte[5];
        in.read(dst, 0, -3);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayLengthExceedsBufferThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[10]);
        byte[] dst = new byte[5];
        in.read(dst, 2, 4); // 2+4 > 5
    }

    @Test
    public void testSkipWithinBounds() throws Exception {
        byte[] data = "1234567890".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(4);
        assertEquals(4L, skipped);
        assertEquals('5', in.read()); // next byte after skipping 4 is '5'
    }

    @Test
    public void testSkipBeyondEndReturnsRemaining() throws Exception {
        byte[] data = "abc".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read()); // stream exhausted
    }

    @Test
    public void testSkipNegativeDoesNotMove() throws Exception {
        byte[] data = "xyz".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals('x', in.read()); // still at start
    }

    @Test
    public void testAvailableReflectsRemainingBytes() throws Exception {
        byte[] data = {0,1,2,3,4};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(5, in.available());
        in.read();
        assertEquals(4, in.available());
        in.skip(2);
        assertEquals(1, in.available());
        in.read();
        assertEquals(0, in.available());
    }

    @Test
    public void testMarkAndResetFunctionality() throws Exception {
        byte[] data = "MarkReset".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        // read first three bytes
        assertEquals('M', in.read());
        assertEquals('a', in.read());
        assertEquals('r', in.read());

        // set mark here (position after "Mar")
        in.mark(0);
        // read next two bytes
        assertEquals('k', in.read());
        assertEquals('R', in.read());

        // reset should go back to after "Mar"
        in.reset();
        assertEquals('k', in.read());
        assertEquals('R', in.read());
        // continue reading to end
        assertEquals('e', in.read());
        assertEquals('s', in.read());
        assertEquals('e', in.read());
        assertEquals('t', in.read());
        assertEquals(-1, in.read());
    }

    @Test
    public void testMarkSupportedReturnsTrue() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertTrue(in.markSupported());
    }

    @Test
    public void testCloseDoesNotThrow() throws Exception {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        // close should be a no‑op and not raise any exception
        in.close();
        // after close, stream should still behave normally
        assertEquals(1, in.read());
    }
}
