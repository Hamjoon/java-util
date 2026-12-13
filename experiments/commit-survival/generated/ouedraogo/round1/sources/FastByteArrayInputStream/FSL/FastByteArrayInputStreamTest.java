package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    @Test
    public void testConstructorAndAvailableOnEmptyBuffer() {
        byte[] empty = new byte[0];
        FastByteArrayInputStream in = new FastByteArrayInputStream(empty);
        assertEquals("Available should be zero for empty buffer", 0, in.available());
        assertEquals("Read on empty buffer should return -1", -1, in.read());
    }

    @Test
    public void testReadSingleByteUnsigned() {
        byte[] data = new byte[] { (byte) 0x00, (byte) 0x7F, (byte) 0x80, (byte) 0xFF };
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(0, in.read());          // 0x00 -> 0
        assertEquals(127, in.read());        // 0x7F -> 127
        assertEquals(128, in.read());        // 0x80 -> 128 (unsigned)
        assertEquals(255, in.read());        // 0xFF -> 255 (unsigned)
        assertEquals(-1, in.read());         // end of stream
    }

    @Test
    public void testReadByteArrayNormal() {
        byte[] data = "HelloWorld".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buffer = new byte[5];
        int read = in.read(buffer, 0, buffer.length);
        assertEquals(5, read);
        assertArrayEquals("Hello".getBytes(), buffer);
        assertEquals(5, in.available());
    }

    @Test
    public void testReadByteArrayPartialWhenLenGreaterThanAvailable() {
        byte[] data = "ABC".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buffer = new byte[10];
        int read = in.read(buffer, 2, 8); // request 8 bytes, only 3 available
        assertEquals(3, read);
        assertEquals('A', buffer[2]);
        assertEquals('B', buffer[3]);
        assertEquals('C', buffer[4]);
        assertEquals(0, in.available());
        assertEquals(-1, in.read()); // end of stream
    }

    @Test
    public void testReadByteArrayZeroLength() {
        byte[] data = "Data".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buffer = new byte[4];
        int read = in.read(buffer, 0, 0);
        assertEquals(0, read);
        // Position should not have moved
        assertEquals(data.length, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArrayNullBuffer() {
        byte[] data = "test".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeOffset() {
        byte[] data = "test".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buf = new byte[4];
        in.read(buf, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeLength() {
        byte[] data = "test".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buf = new byte[4];
        in.read(buf, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayLengthBeyondArray() {
        byte[] data = "test".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buf = new byte[4];
        in.read(buf, 2, 3); // 2+3 > buf.length (4)
    }

    @Test
    public void testReadByteArrayWhenStreamExhaustedReturnsMinusOne() {
        byte[] data = "AB".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buf = new byte[2];
        assertEquals(2, in.read(buf, 0, 2)); // consume all
        assertEquals(-1, in.read(buf, 0, 1)); // now exhausted
    }

    @Test
    public void testSkipWithinBounds() throws Exception {
        byte[] data = "123456789".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(4);
        assertEquals(4L, skipped);
        assertEquals('5', in.read());
        assertEquals(4, in.available()); // 9 total - 5 read = 4 left
    }

    @Test
    public void testSkipBeyondAvailable() {
        byte[] data = "XYZ".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read());
    }

    @Test
    public void testSkipNegativeDoesNotMove() {
        byte[] data = "abc".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals('a', in.read());
    }

    @Test
    public void testMarkAndReset() {
        byte[] data = "MarkReset".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals('M', in.read()); // pos =1
        in.mark(0);
        assertEquals('a', in.read()); // pos =2
        assertEquals('r', in.read()); // pos =3
        in.reset(); // back to mark (pos=1)
        assertEquals('a', in.read()); // should read 'a' again
        assertEquals(7, in.available()); // total 9 - 2 read =7
    }

    @Test
    public void testMarkSupportedReturnsTrue() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertTrue(in.markSupported());
    }

    @Test
    public void testCloseDoesNotThrow() throws Exception {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.close(); // should not throw
        // After close, stream should still be usable (as per implementation)
        assertEquals(1, in.read());
    }

    @Test
    public void testAvailableReflectsRemainingBytesAfterVariousOperations() {
        byte[] data = "ABCDEFG".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(7, in.available());
        in.read(); // consume 'A'
        assertEquals(6, in.available());
        in.skip(2); // skip 'B' and 'C'
        assertEquals(4, in.available());
        byte[] buf = new byte[2];
        in.read(buf, 0, 2); // read 'D','E'
        assertEquals(2, in.available());
        in.reset(); // reset to mark (which is 0 by default)
        assertEquals(7, in.available());
    }
}
