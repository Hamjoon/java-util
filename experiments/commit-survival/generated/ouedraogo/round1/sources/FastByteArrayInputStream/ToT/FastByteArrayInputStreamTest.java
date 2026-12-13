package com.cedarsoftware.util;

// Required imports
import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    /***  read() – single‑byte reads ***/
    @Test
    public void testReadSingleByteTypical() {
        byte[] data = new byte[] { (byte)0x01, (byte)0xFF, (byte)0x00 };
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // first byte: 0x01 -> 1
        assertEquals(1, in.read());

        // second byte: 0xFF -> 255 (unsigned)
        assertEquals(255, in.read());

        // third byte: 0x00 -> 0
        assertEquals(0, in.read());

        // end of stream -> -1
        assertEquals(-1, in.read());
    }

    @Test
    public void testReadSingleByteEmptyBuffer() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, in.read());
    }

    /***  read(byte[],int,int) – bulk reads ***/
    @Test
    public void testReadByteArrayExactLength() {
        byte[] source = new byte[] {10, 20, 30, 40};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] target = new byte[4];

        int read = in.read(target, 0, target.length);
        assertEquals(4, read);
        assertArrayEquals(source, target);
    }

    @Test
    public void testReadByteArrayPartialLength() {
        byte[] source = new byte[] {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] target = new byte[10]; // larger than source

        // ask for 8 bytes, but only 5 are available
        int read = in.read(target, 2, 8);
        assertEquals(5, read);
        // the bytes should be copied starting at offset 2
        assertEquals(1, target[2]);
        assertEquals(5, target[6]);
    }

    @Test
    public void testReadByteArrayZeroLength() {
        byte[] source = new byte[] {1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] target = new byte[3];

        int read = in.read(target, 0, 0);
        assertEquals(0, read);
        // buffer must remain untouched
        assertArrayEquals(new byte[3], target);
    }

    @Test(expected = NullPointerException.class)
    public void testReadByteArrayNullArray() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeOffset() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2});
        byte[] target = new byte[2];
        in.read(target, -1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayNegativeLength() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2});
        byte[] target = new byte[2];
        in.read(target, 0, -5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadByteArrayLengthExceedsArray() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] target = new byte[2];
        // off=0, len=3 would exceed target length
        in.read(target, 0, 3);
    }

    /***  skip(long) ***/
    @Test
    public void testSkipWithinBounds() {
        byte[] data = new byte[] {0,1,2,3,4,5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        long skipped = in.skip(3);
        assertEquals(3L, skipped);
        assertEquals(3, in.read()); // next byte should be value 3
    }

    @Test
    public void testSkipBeyondEnd() {
        byte[] data = new byte[] {9,8,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read()); // end of stream
    }

    @Test
    public void testSkipNegative() {
        byte[] data = new byte[] {5,6,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        long skipped = in.skip(-4);
        assertEquals(0L, skipped);
        assertEquals(5, in.read()); // position unchanged
    }

    /***  available() ***/
    @Test
    public void testAvailableChangesAfterReadAndSkip() {
        byte[] data = new byte[] {1,2,3,4,5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(5, in.available());

        in.read(); // consume one byte
        assertEquals(4, in.available());

        in.skip(2); // skip two more bytes
        assertEquals(2, in.available());

        // read remaining bytes
        in.read();
        in.read();
        assertEquals(0, in.available());
    }

    @Test
    public void testAvailableOnEmptyBuffer() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertEquals(0, in.available());
    }

    /***  mark(int) / reset() ***/
    @Test
    public void testMarkAndReset() {
        byte[] data = new byte[] {10,20,30,40,50};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // read first two bytes
        assertEquals(10, in.read());
        assertEquals(20, in.read());

        // set mark at this position (should be 2)
        in.mark(100);

        // read next two bytes
        assertEquals(30, in.read());
        assertEquals(40, in.read());

        // reset back to mark (position 2)
        in.reset();

        // after reset we should see 30 again
        assertEquals(30, in.read());
        assertEquals(40, in.read());
        assertEquals(50, in.read());
        assertEquals(-1, in.read());
    }

    @Test
    public void testResetWithoutMarkUsesInitialPosition() {
        byte[] data = new byte[] {9,8,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        in.read(); // consume one byte, pos = 1
        in.reset(); // mark default is 0 (set in constructor)
        assertEquals(9, in.read()); // should read from start again
    }

    /***  markSupported() ***/
    @Test
    public void testMarkSupportedIsTrue() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1});
        assertTrue(in.markSupported());
    }

    /***  close() – no‑op but should not break subsequent operations ***/
    @Test
    public void testCloseDoesNotAffectSubsequentRead() throws Exception {
        byte[] data = new byte[] {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.close(); // no exception expected

        // Stream should still be usable after close
        assertEquals(1, in.read());
        assertEquals(2, in.read());
        assertEquals(3, in.read());
        assertEquals(-1, in.read());
    }

    /***  Constructor edge cases ***/
    @Test
    public void testConstructorWithEmptyArray() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, in.read());
        assertEquals(0, in.available());
        assertEquals(0L, in.skip(5));
    }

    @Test
    public void testConstructorWithNullArrayThrowsNPE() {
        try {
            new FastByteArrayInputStream(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected – the implementation does not guard against null, so NPE is thrown by the JVM
        }
    }
}
