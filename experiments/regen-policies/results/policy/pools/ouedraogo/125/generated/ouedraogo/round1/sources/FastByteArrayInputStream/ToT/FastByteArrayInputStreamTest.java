package com.cedarsoftware.util;

// -----------------------------------------------------------------------------
//  FastByteArrayInputStreamTest
//  Comprehensive JUnit‑4 test suite for FastByteArrayInputStream.
//  Covers normal operation, edge cases and error scenarios for every public
//  method of the class under test.
// -----------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    /** Helper to create a stream from the given byte array. */
    private FastByteArrayInputStream stream(byte[] data) {
        return new FastByteArrayInputStream(data);
    }

    // -------------------------------------------------------------------------
    //  read()
    // -------------------------------------------------------------------------

    @Test
    public void read_singleByte_returnsUnsignedValueAndAdvancesPosition() throws Exception {
        byte[] data = {(byte)0x80, (byte)0x7F}; // 128 and 127
        FastByteArrayInputStream in = stream(data);

        // first byte: 0x80 => 128 (unsigned)
        assertEquals(128, in.read());
        // second byte: 0x7F => 127
        assertEquals(127, in.read());
        // end of stream => -1
        assertEquals(-1, in.read());
    }

    @Test
    public void read_onEmptyBuffer_returnsMinusOne() {
        FastByteArrayInputStream in = stream(new byte[0]);
        assertEquals(-1, in.read());
    }

    // -------------------------------------------------------------------------
    //  read(byte[], int, int)
    // -------------------------------------------------------------------------

    @Test
    public void readIntoArray_fullRead() throws Exception {
        byte[] src = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = stream(src);
        byte[] dst = new byte[5];
        int bytesRead = in.read(dst, 0, dst.length);

        assertEquals(5, bytesRead);
        assertArrayEquals(src, dst);
        assertEquals(-1, in.read()); // stream exhausted
    }

    @Test
    public void readIntoArray_partialReadWhenLenGreaterThanAvailable() throws Exception {
        byte[] src = {10, 20, 30};
        FastByteArrayInputStream in = stream(src);
        byte[] dst = new byte[10];
        int bytesRead = in.read(dst, 2, 8); // request 8 bytes, only 3 available

        assertEquals(3, bytesRead);
        assertThat(dst[2], is((byte)10));
        assertThat(dst[3], is((byte)20));
        assertThat(dst[4], is((byte)30));
        // untouched bytes should stay at default 0
        assertThat(dst[0], is((byte)0));
        assertThat(dst[1], is((byte)0));
        assertThat(dst[5], is((byte)0));
        assertEquals(-1, in.read()); // exhausted
    }

    @Test
    public void readIntoArray_zeroLengthReturnsZero() throws Exception {
        byte[] src = {1, 2, 3};
        FastByteArrayInputStream in = stream(src);
        byte[] dst = new byte[5];
        int bytesRead = in.read(dst, 1, 0);
        assertEquals(0, bytesRead);
        // buffer must stay unchanged
        assertArrayEquals(new byte[5], dst);
        // position must not have moved
        assertEquals(3, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void readIntoArray_nullDestination_throwsNPE() {
        FastByteArrayInputStream in = stream(new byte[]{1,2,3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void readIntoArray_negativeOffset_throwsIOOBE() {
        FastByteArrayInputStream in = stream(new byte[]{1,2,3});
        byte[] dst = new byte[3];
        in.read(dst, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void readIntoArray_negativeLength_throwsIOOBE() {
        FastByteArrayInputStream in = stream(new byte[]{1,2,3});
        byte[] dst = new byte[3];
        in.read(dst, 0, -5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void readIntoArray_lenExceedsArrayBounds_throwsIOOBE() {
        FastByteArrayInputStream in = stream(new byte[]{1,2,3});
        byte[] dst = new byte[3];
        in.read(dst, 2, 2); // 2+2 > 3
    }

    // -------------------------------------------------------------------------
    //  skip(long)
    // -------------------------------------------------------------------------

    @Test
    public void skipWithinBoundsAdvancesPositionAndReturnsSkipped() throws Exception {
        byte[] data = {0,1,2,3,4};
        FastByteArrayInputStream in = stream(data);
        long skipped = in.skip(3);
        assertEquals(3L, skipped);
        assertEquals(2, in.available()); // 5-3 =2
        assertEquals(3, in.read()); // next byte is 3
    }

    @Test
    public void skipBeyondEndStopsAtStreamEnd() throws Exception {
        byte[] data = {9,8,7};
        FastByteArrayInputStream in = stream(data);
        long skipped = in.skip(10);
        assertEquals(3L, skipped); // only 3 bytes available
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void skipNegativeValueDoesNotMovePosition() throws Exception {
        byte[] data = {5,6,7};
        FastByteArrayInputStream in = stream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(3, in.available());
        assertEquals(5, in.read());
    }

    // -------------------------------------------------------------------------
    //  available()
    // -------------------------------------------------------------------------

    @Test
    public void availableReflectsRemainingBytes() throws Exception {
        byte[] data = {11,22,33,44};
        FastByteArrayInputStream in = stream(data);
        assertEquals(4, in.available());
        in.read();
        assertEquals(3, in.available());
        in.skip(2);
        assertEquals(0, in.available());
    }

    // -------------------------------------------------------------------------
    //  mark / reset / markSupported
    // -------------------------------------------------------------------------

    @Test
    public void markAndResetRestorePosition() throws Exception {
        byte[] data = {1,2,3,4,5};
        FastByteArrayInputStream in = stream(data);
        assertTrue(in.markSupported());

        // read first two bytes
        assertEquals(1, in.read());
        assertEquals(2, in.read());

        // set mark at position after two reads
        in.mark(0);
        // read next two bytes
        assertEquals(3, in.read());
        assertEquals(4, in.read());

        // reset should bring us back to the mark (position after the first two bytes)
        in.reset();
        assertEquals(3, in.read()); // should read the third byte again
        assertEquals(4, in.read()); // and the fourth again
    }

    @Test
    public void resetWithoutPriorMarkReturnsToStart() throws Exception {
        byte[] data = {9,8,7};
        FastByteArrayInputStream in = stream(data);
        in.read(); // advance one byte
        in.reset(); // mark is 0 by default
        assertEquals(9, in.read()); // back to first byte
    }

    // -------------------------------------------------------------------------
    //  close()
    // -------------------------------------------------------------------------

    @Test
    public void closeDoesNotThrowAndLeavesStreamUsable() throws Exception {
        byte[] data = {42, 43};
        FastByteArrayInputStream in = stream(data);
        in.close(); // should be a no‑op
        // after close we can still read
        assertEquals(42, in.read());
        assertEquals(43, in.read());
        assertEquals(-1, in.read());
    }

    // -------------------------------------------------------------------------
    //  Additional edge cases
    // -------------------------------------------------------------------------

    @Test
    public void readAfterMarkThenSkipAndResetWorksCorrectly() throws Exception {
        byte[] data = {0x0A, 0x0B, 0x0C, 0x0D};
        FastByteArrayInputStream in = stream(data);
        in.mark(0);
        in.skip(2);
        assertEquals(2, in.available());
        in.reset();
        assertEquals(4, in.available());
        assertEquals(0x0A, in.read());
    }

    @Test
    public void multipleSequentialSkipsDoNotExceedBounds() throws Exception {
        byte[] data = {1,2,3,4,5};
        FastByteArrayInputStream in = stream(data);
        assertEquals(2L, in.skip(2));
        assertEquals(3, in.available());
        assertEquals(2L, in.skip(2));
        assertEquals(1, in.available());
        assertEquals(1L, in.skip(10)); // tries to skip beyond end
        assertEquals(0, in.available());
        assertEquals(-1, in.read());
    }
}
