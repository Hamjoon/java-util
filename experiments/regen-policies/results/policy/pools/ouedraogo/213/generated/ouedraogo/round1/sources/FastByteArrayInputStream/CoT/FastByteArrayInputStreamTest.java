package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    /* --------------------------------------------------------------------
     *  Public methods extracted from FastByteArrayInputStream
     * --------------------------------------------------------------------
     *  FastByteArrayInputStream(byte[] buf)
     *  int read()
     *  int read(byte[] b, int off, int len)
     *  long skip(long n)
     *  int available()
     *  void mark(int readLimit)
     *  void reset()
     *  boolean markSupported()
     *  void close() throws IOException
     * -------------------------------------------------------------------- */

    /*** Basic functionality tests ***/

    @Test
    public void testReadSingleByte() throws IOException {
        byte[] data = { (byte)0xAB };
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        int value = in.read();
        assertEquals(0xAB, value);
        assertEquals(-1, in.read()); // end of stream
    }

    @Test
    public void testReadMultipleBytes() throws IOException {
        byte[] data = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        for (int i = 0; i < data.length; i++) {
            assertEquals(data[i] & 0xFF, in.read());
        }
        assertEquals(-1, in.read()); // after all bytes read
    }

    @Test
    public void testReadByteArrayNormal() throws IOException {
        byte[] source = {10, 20, 30, 40, 50};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[5];
        int read = in.read(dest, 0, dest.length);
        assertEquals(5, read);
        assertArrayEquals(source, dest);
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testReadByteArrayPartial() throws IOException {
        byte[] source = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[10];
        int read = in.read(dest, 2, 3); // read first 3 bytes into dest[2..4]
        assertEquals(3, read);
        assertEquals(0, dest[0]);
        assertEquals(0, dest[1]);
        assertEquals(1, dest[2]);
        assertEquals(2, dest[3]);
        assertEquals(3, dest[4]);
        // remaining bytes should still be available
        assertEquals(2, in.available());
    }

    @Test
    public void testReadByteArrayZeroLength() throws IOException {
        byte[] source = {9, 8, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[3];
        int read = in.read(dest, 1, 0); // len == 0
        assertEquals(0, read);
        // stream position must not change
        assertEquals(3, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArrayNullBuffer() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeOffset() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeLength() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayLengthBeyondArray() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[4];
        // off=2, len=3 would require dest[5] which is out of bounds
        in.read(dest, 2, 3);
    }

    @Test
    public void testSkipNormal() throws IOException {
        byte[] data = {5,6,7,8,9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(2);
        assertEquals(2L, skipped);
        assertEquals(7, in.read()); // should now read the third byte
        assertEquals(2, in.available());
    }

    @Test
    public void testSkipBeyondEnd() throws IOException {
        byte[] data = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testSkipNegative() throws IOException {
        byte[] data = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(3, in.available());
    }

    @Test
    public void testAvailable() throws IOException {
        byte[] data = {0,1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(4, in.available());
        in.read();
        assertEquals(3, in.available());
        in.skip(2);
        assertEquals(0, in.available());
    }

    @Test
    public void testMarkAndReset() throws IOException {
        byte[] data = {10,20,30,40};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertTrue(in.markSupported());

        // read two bytes
        assertEquals(10, in.read());
        assertEquals(20, in.read());

        // set mark here
        in.mark(0);
        int afterMark = in.read(); // should be 30
        assertEquals(30, afterMark);

        // read another byte
        assertEquals(40, in.read());

        // reset should bring us back to the mark (position before 30)
        in.reset();
        assertEquals(30, in.read()); // read 30 again
        assertEquals(40, in.read()); // then 40
        assertEquals(-1, in.read());   // EOF
    }

    @Test
    public void testMarkSupported() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{});
        assertTrue(in.markSupported());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        // close is a no‑op; just ensure it doesn't throw
        in.close();
        // after close, stream should still be usable (as per InputStream contract)
        assertEquals(1, in.read());
    }

    /*** Edge‑case tests for empty buffers ***/

    @Test
    public void testEmptyBufferRead() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{});
        assertEquals(-1, in.read());
        assertEquals(-1, in.read(new byte[1], 0, 1));
        assertEquals(0L, in.skip(5));
        assertEquals(0, in.available());
    }

    @Test
    public void testEmptyBufferMarkReset() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{});
        in.mark(10);
        in.reset(); // should not fail
        assertEquals(-1, in.read());
    }
}
