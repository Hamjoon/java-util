package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    @Test
    public void testReadSingleByte_ReturnsUnsignedValues() throws Exception {
        byte[] data = new byte[] {0, 1, (byte)0xFF}; // 0, 1, 255 (signed -1)
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(0, in.read());
        assertEquals(1, in.read());
        assertEquals(255, in.read()); // unsigned conversion
        assertEquals(-1, in.read()); // end of stream
    }

    @Test
    public void testReadByteArray_FullBuffer() throws Exception {
        byte[] data = "HelloWorld".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] target = new byte[data.length];
        int read = in.read(target, 0, target.length);
        assertEquals(data.length, read);
        assertArrayEquals(data, target);
        assertEquals(-1, in.read()); // no more data
    }

    @Test
    public void testReadByteArray_PartialWithOffset() throws Exception {
        byte[] data = "ABCDEFGHIJ".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] target = new byte[20];
        // leave first 5 bytes untouched, read 4 bytes into target[5]
        int read = in.read(target, 5, 4);
        assertEquals(4, read);
        assertArrayEquals(new byte[] {'A','B','C','D'}, copyRange(target,5,9));
        // next read should continue from 'E'
        read = in.read(target, 5, 4);
        assertEquals(4, read);
        assertArrayEquals(new byte[] {'E','F','G','H'}, copyRange(target,5,9));
    }

    @Test
    public void testReadByteArray_ZeroLengthReturnsZero() throws Exception {
        byte[] data = "data".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] target = new byte[10];
        int read = in.read(target, 2, 0);
        assertEquals(0, read);
        // position should not have moved
        assertEquals(data.length, in.available() + in.read()); // one more read consumes first byte
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArray_NullArrayThrowsNPE() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArray_NegativeOffsetThrowsIOOBE() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] buf = new byte[5];
        in.read(buf, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArray_NegativeLengthThrowsIOOBE() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] buf = new byte[5];
        in.read(buf, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArray_LengthBeyondArrayThrowsIOOBE() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] buf = new byte[5];
        in.read(buf, 3, 3); // 3 + 3 > 5
    }

    @Test
    public void testReadByteArray_AfterEndReturnsMinusOne() throws Exception {
        byte[] data = {1,2};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buf = new byte[2];
        assertEquals(2, in.read(buf,0,2));
        assertEquals(-1, in.read(buf,0,1));
    }

    @Test
    public void testSkipWithinBounds() throws Exception {
        byte[] data = "1234567890".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(5);
        assertEquals(5L, skipped);
        assertEquals('6', in.read()); // next byte after skipping 5 chars
    }

    @Test
    public void testSkipBeyondEndReturnsRemaining() throws Exception {
        byte[] data = {10,20,30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10);
        assertEquals(3L, skipped);
        assertEquals(-1, in.read());
    }

    @Test
    public void testSkipNegativeDoesNotMovePosition() throws Exception {
        byte[] data = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(1, in.read());
    }

    @Test
    public void testAvailableReflectsRemainingBytes() throws Exception {
        byte[] data = {5,6,7,8,9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(5, in.available());
        in.read();
        assertEquals(4, in.available());
        in.skip(2);
        assertEquals(1, in.available());
    }

    @Test
    public void testMarkAndResetFunctionality() throws Exception {
        byte[] data = "MarkResetTest".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals('M', in.read()); // pos =1
        in.mark(0);
        assertEquals('a', in.read()); // pos =2
        assertEquals('r', in.read()); // pos =3
        in.reset();
        // after reset, should read 'a' again
        assertEquals('a', in.read());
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
    }

    // Helper method to copy a range from a byte array (inclusive start, exclusive end)
    private static byte[] copyRange(byte[] src, int start, int end) {
        byte[] dest = new byte[end - start];
        System.arraycopy(src, start, dest, 0, dest.length);
        return dest;
    }
}
