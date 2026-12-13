package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStreamTest {

    // ------------------------------------------------------------
    // read()
    // ------------------------------------------------------------
    @Test
    public void testReadSingleByte() {
        byte[] data = {0x01, 0x7F, (byte)0xFF};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(0x01, in.read());
        assertEquals(0x7F, in.read());
        // 0xFF becomes 255 after & 0xff
        assertEquals(255, in.read());
        // End of stream
        assertEquals(-1, in.read());
    }

    // ------------------------------------------------------------
    // read(byte[], int, int)
    // ------------------------------------------------------------
    @Test
    public void testReadByteArrayFull() {
        byte[] src = {10, 20, 30, 40, 50};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dest = new byte[5];
        int read = in.read(dest, 0, dest.length);
        assertEquals(5, read);
        assertArrayEquals(src, dest);
        // further reads should return -1
        assertEquals(-1, in.read(dest, 0, dest.length));
    }

    @Test
    public void testReadByteArrayPartial() {
        byte[] src = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dest = new byte[10];
        int read = in.read(dest, 2, 3); // should read 1,2,3 into dest[2..4]
        assertEquals(3, read);
        assertEquals(0, dest[0]);
        assertEquals(0, dest[1]);
        assertEquals(1, dest[2]);
        assertEquals(2, dest[3]);
        assertEquals(3, dest[4]);
        // remaining bytes 4,5
        assertEquals(2, in.read(dest, 0, 2));
        assertEquals(4, dest[0]);
        assertEquals(5, dest[1]);
    }

    @Test
    public void testReadByteArrayZeroLength() {
        byte[] src = {9, 8, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dest = new byte[3];
        int read = in.read(dest, 0, 0);
        assertEquals(0, read);
        // position should not have moved
        assertEquals(3, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArrayNull() {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayInvalidOffset() {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dest = new byte[2];
        // off is negative
        in.read(dest, -1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayInvalidLength() {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dest = new byte[2];
        // len exceeds array bounds
        in.read(dest, 0, 3);
    }

    // ------------------------------------------------------------
    // skip(long)
    // ------------------------------------------------------------
    @Test
    public void testSkipWithinBounds() {
        byte[] data = {0,1,2,3,4,5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(3);
        assertEquals(3L, skipped);
        assertEquals(3, in.read()); // should read the 4th byte (value 3)
    }

    @Test
    public void testSkipBeyondEnd() {
        byte[] data = {0,1,2};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read()); // end of stream
    }

    @Test
    public void testSkipNegative() {
        byte[] data = {5,6,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(5, in.read()); // position unchanged
    }

    // ------------------------------------------------------------
    // available()
    // ------------------------------------------------------------
    @Test
    public void testAvailable() {
        byte[] data = {10,20,30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(3, in.available());
        in.read();
        assertEquals(2, in.available());
        in.skip(1);
        assertEquals(0, in.available());
    }

    // ------------------------------------------------------------
    // mark() / reset()
    // ------------------------------------------------------------
    @Test
    public void testMarkAndReset() {
        byte[] data = {1,2,3,4};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(1, in.read()); // pos =1
        in.mark(0); // mark at position 1
        assertEquals(2, in.read()); // pos =2
        assertEquals(3, in.read()); // pos =3
        in.reset(); // back to mark (pos=1)
        assertEquals(2, in.read()); // should read same byte again
    }

    // ------------------------------------------------------------
    // markSupported()
    // ------------------------------------------------------------
    @Test
    public void testMarkSupported() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertTrue(in.markSupported());
    }

    // ------------------------------------------------------------
    // close()
    // ------------------------------------------------------------
    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.close(); // should not throw
        // after close, stream should still behave like a normal InputStream (spec does not require it to be unusable)
        assertEquals(1, in.read());
    }
}
