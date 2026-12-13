package com.cedarsoftware.util;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

// ---------------------------------------------------------------------------
// Test class
// ---------------------------------------------------------------------------
public class FastByteArrayInputStreamTest {

    // -----------------------------------------------------------------------
    // 1. Constructor + basic read() sanity check
    // -----------------------------------------------------------------------
    @Test
    public void testConstructorAndReadSingleByte() throws Exception {
        byte[] data = new byte[] { (byte)0xAB, (byte)0xCD, (byte)0xEF };
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // first read returns unsigned value 0xAB (171)
        assertEquals(0xAB, in.read());
        // second read returns 0xCD (205)
        assertEquals(0xCD, in.read());
        // third read returns 0xEF (239)
        assertEquals(0xEF, in.read());
        // after all bytes are consumed, read() must return -1
        assertEquals(-1, in.read());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullBufferLaterNPE() {
        // The constructor itself does not validate null, but any subsequent operation
        // that dereferences the buffer will throw NPE.  We trigger it via read().
        FastByteArrayInputStream in = new FastByteArrayInputStream(null);
        in.read();                     // should throw NPE
    }

    // -----------------------------------------------------------------------
    // 2. read() – EOF handling
    // -----------------------------------------------------------------------
    @Test
    public void testReadReturnsMinusOneAtEof() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, in.read());
    }

    // -----------------------------------------------------------------------
    // 3. read(byte[], int, int) – normal copy, partial copy, zero‑len, errors
    // -----------------------------------------------------------------------
    @Test
    public void testReadIntoArrayNormalAndPartial() throws Exception {
        byte[] src = new byte[] {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);

        byte[] dest = new byte[5];
        // request more bytes than are available – should be trimmed to 5
        int read = in.read(dest, 0, 10);
        assertEquals(5, read);
        assertArrayEquals(src, dest);

        // further read should signal EOF
        assertEquals(-1, in.read(dest, 0, 1));
    }

    @Test
    public void testReadIntoArrayZeroLength() throws Exception {
        byte[] src = new byte[] {9, 8, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(src);
        byte[] dest = new byte[3];
        int read = in.read(dest, 1, 0); // len == 0
        assertEquals(0, read);
        // buffer must stay unchanged
        assertArrayEquals(new byte[3], dest);
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoArrayNullDestination() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeOffset() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[3];
        in.read(dest, -1, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeLength() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[3];
        in.read(dest, 0, -5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayLengthBeyondArray() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[3];
        // off = 2, len = 2 would exceed dest.length (3)
        in.read(dest, 2, 2);
    }

    // -----------------------------------------------------------------------
    // 4. skip(long) – normal, beyond EOF, negative, zero
    // -----------------------------------------------------------------------
    @Test
    public void testSkipNormalAndBeyondEof() {
        byte[] data = new byte[] {10,20,30,40,50};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        long skipped = in.skip(2);
        assertEquals(2L, skipped);
        assertEquals(30, in.read()); // third byte

        // skip more than remaining (3 left, ask for 10)
        skipped = in.skip(10);
        assertEquals(3L, skipped);
        // now at EOF
        assertEquals(-1, in.read());
    }

    @Test
    public void testSkipZeroAndNegative() {
        byte[] data = new byte[] {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(0L, in.skip(0L));
        assertEquals(1, in.read()); // still first byte

        assertEquals(0L, in.skip(-5L)); // negative => 0
        assertEquals(2, in.read()); // second byte unchanged
    }

    // -----------------------------------------------------------------------
    // 5. available()
    // -----------------------------------------------------------------------
    @Test
    public void testAvailableReflectsRemainingBytes() {
        byte[] data = new byte[] {5,6,7,8};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(4, in.available());

        in.read(); // consume one
        assertEquals(3, in.available());

        in.skip(2);
        assertEquals(0, in.available());

        // after EOF
        assertEquals(-1, in.read());
        assertEquals(0, in.available());
    }

    // -----------------------------------------------------------------------
    // 6. mark(int) & 7. reset()
    // -----------------------------------------------------------------------
    @Test
    public void testMarkAndResetBehaviour() {
        byte[] data = new byte[] {11,22,33,44};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // mark at start (default mark = 0)
        in.mark(100);
        assertEquals(11, in.read()); // read first byte
        assertEquals(22, in.read()); // read second

        in.reset(); // should go back to position 0
        assertEquals(11, in.read()); // same first byte again
    }

    @Test
    public void testMarkSupportedAlwaysTrue() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1});
        assertTrue(in.markSupported());
    }

    // -----------------------------------------------------------------------
    // 8. close()
    // -----------------------------------------------------------------------
    @Test
    public void testCloseDoesNotThrow() throws Exception {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{9,9,9});
        // close is a no‑op but declared to throw IOException
        in.close(); // should not throw
        // after close the stream should still be usable (behaviour of this class)
        assertEquals(9, in.read());
    }
}
