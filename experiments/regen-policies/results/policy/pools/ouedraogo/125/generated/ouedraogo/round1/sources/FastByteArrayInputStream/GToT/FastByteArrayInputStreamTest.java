package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastByteArrayInputStream}.
 * Covers:
 * <ul>
 *   <li>Constructor and basic state</li>
 *   <li>read() – single byte and EOF</li>
 *   <li>read(byte[],int,int) – normal, zero‑length, null array, bad offsets/lengths, EOF</li>
 *   <li>skip(long) – normal, beyond end, negative, zero</li>
 *   <li>available()</li>
 *   <li>mark(int), reset(), markSupported()</li>
 *   <li>close()</li>
 * </ul>
 */
public class FastByteArrayInputStreamTest {

    // ----------------------------------------------------------------------
    // Helper data
    // ----------------------------------------------------------------------
    private static final byte[] SAMPLE = new byte[] { 10, 20, 30, 40, 50 };

    // ----------------------------------------------------------------------
    // Constructor & basic invariants
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorInitialState() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        assertEquals("available should equal length of buffer", SAMPLE.length, in.available());
        assertTrue("markSupported must return true", in.markSupported());
    }

    // ----------------------------------------------------------------------
    // read() – single byte
    // ----------------------------------------------------------------------
    @Test
    public void testReadSingleByte() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        for (int i = 0; i < SAMPLE.length; i++) {
            int expected = SAMPLE[i] & 0xFF;
            int actual = in.read();
            assertEquals("Byte at position " + i + " differs", expected, actual);
        }
        // After all bytes have been consumed, read() must return -1 (EOF)
        assertEquals("EOF should be indicated by -1", -1, in.read());
    }

    // ----------------------------------------------------------------------
    // read(byte[],int,int) – normal usage
    // ----------------------------------------------------------------------
    @Test
    public void testReadIntoArrayNormal() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        byte[] target = new byte[10];
        int read = in.read(target, 2, 5); // read all 5 bytes starting at offset 2
        assertEquals("Should read exactly 5 bytes", 5, read);
        // Verify that the bytes were copied correctly
        for (int i = 0; i < SAMPLE.length; i++) {
            assertEquals("Byte mismatch at target offset " + (i + 2), SAMPLE[i], target[i + 2]);
        }
        // Unused part of the array should stay at default 0
        assertEquals("Byte before offset should stay 0", 0, target[0]);
        assertEquals("Byte after read should stay 0", 0, target[7]);
    }

    // ----------------------------------------------------------------------
    // read(byte[],int,int) – zero length request
    // ----------------------------------------------------------------------
    @Test
    public void testReadZeroLength() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        byte[] target = new byte[3];
        int read = in.read(target, 1, 0);
        assertEquals("Reading zero bytes must return 0", 0, read);
        // Ensure stream position has not moved
        assertEquals("available must stay unchanged after zero‑length read", SAMPLE.length, in.available());
    }

    // ----------------------------------------------------------------------
    // read(byte[],int,int) – null array -> NPE
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testReadNullArrayThrowsNPE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        in.read(null, 0, 1);
    }

    // ----------------------------------------------------------------------
    // read(byte[],int,int) – illegal offset/length -> IndexOutOfBoundsException
    // ----------------------------------------------------------------------
    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadNegativeOffsetThrowsIOOBE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        byte[] target = new byte[5];
        in.read(target, -1, 3);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadNegativeLengthThrowsIOOBE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        byte[] target = new byte[5];
        in.read(target, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadLengthBeyondArrayThrowsIOOBE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        byte[] target = new byte[4];
        // off=2, len=3 would require index 5 which is out of bounds
        in.read(target, 2, 3);
    }

    // ----------------------------------------------------------------------
    // read(byte[],int,int) – EOF returns -1
    // ----------------------------------------------------------------------
    @Test
    public void testReadAfterEofReturnsMinusOne() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        // Exhaust the stream
        byte[] tmp = new byte[SAMPLE.length];
        assertEquals(SAMPLE.length, in.read(tmp, 0, tmp.length));
        // Now at EOF
        assertEquals(-1, in.read(tmp, 0, 1));
    }

    // ----------------------------------------------------------------------
    // skip(long) – normal skip
    // ----------------------------------------------------------------------
    @Test
    public void testSkipWithinBounds() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        long skipped = in.skip(2);
        assertEquals("Should skip exactly 2 bytes", 2L, skipped);
        assertEquals("Next byte should be the third element", SAMPLE[2] & 0xFF, in.read());
        assertEquals("available should reflect remaining bytes", SAMPLE.length - 3, in.available());
    }

    // ----------------------------------------------------------------------
    // skip(long) – skip beyond end returns only remaining bytes
    // ----------------------------------------------------------------------
    @Test
    public void testSkipBeyondEnd() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        long skipped = in.skip(100);
        assertEquals("Skipping more than available should return remaining count", SAMPLE.length, skipped);
        assertEquals("After skipping to end, read must return -1", -1, in.read());
    }

    // ----------------------------------------------------------------------
    // skip(long) – negative skip treated as 0
    // ----------------------------------------------------------------------
    @Test
    public void testSkipNegativeIsZero() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        long skipped = in.skip(-5);
        assertEquals("Negative skip must result in 0", 0L, skipped);
        assertEquals("Stream position must be unchanged", SAMPLE[0] & 0xFF, in.read());
    }

    // ----------------------------------------------------------------------
    // skip(long) – zero skip
    // ----------------------------------------------------------------------
    @Test
    public void testSkipZero() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        long skipped = in.skip(0);
        assertEquals("Zero skip must return 0", 0L, skipped);
        assertEquals("First byte unchanged", SAMPLE[0] & 0xFF, in.read());
    }

    // ----------------------------------------------------------------------
    // available()
    // ----------------------------------------------------------------------
    @Test
    public void testAvailableReflectsRemaining() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        assertEquals("Initially available equals length", SAMPLE.length, in.available());
        in.read();
        assertEquals("After one read, available decreased by 1", SAMPLE.length - 1, in.available());
        in.skip(2);
        assertEquals("After skipping 2 more, available decreased accordingly", SAMPLE.length - 3, in.available());
    }

    // ----------------------------------------------------------------------
    // mark(int) / reset()
    // ----------------------------------------------------------------------
    @Test
    public void testMarkAndReset() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        // Read first two bytes
        assertEquals(SAMPLE[0] & 0xFF, in.read());
        assertEquals(SAMPLE[1] & 0xFF, in.read());

        // Mark at this position
        in.mark(0);
        // Read next byte
        assertEquals(SAMPLE[2] & 0xFF, in.read());

        // Reset back to mark
        in.reset();
        // After reset we should see the same byte again
        assertEquals("After reset, next byte must be same as before reset", SAMPLE[2] & 0xFF, in.read());

        // Ensure available reflects the reset position
        assertEquals("available after reset should be length - mark position", SAMPLE.length - 2, in.available());
    }

    // ----------------------------------------------------------------------
    // markSupported()
    // ----------------------------------------------------------------------
    @Test
    public void testMarkSupportedIsTrue() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        assertTrue("markSupported must return true", in.markSupported());
    }

    // ----------------------------------------------------------------------
    // close()
    // ----------------------------------------------------------------------
    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);
        // close should be a no‑op and must not throw any exception
        in.close();
        // Stream should still be usable after close (as per InputStream contract)
        assertEquals("Stream should still be readable after close", SAMPLE[0] & 0xFF, in.read());
    }

    // ----------------------------------------------------------------------
    // Comprehensive scenario: mix of read, skip, mark/reset
    // ----------------------------------------------------------------------
    @Test
    public void testMixedOperations() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(SAMPLE);

        // Read first byte
        assertEquals(SAMPLE[0] & 0xFF, in.read());

        // Mark after first byte
        in.mark(0);

        // Skip two bytes (now positioned at index 3)
        assertEquals(2L, in.skip(2));

        // Read the fourth byte (index 3)
        assertEquals(SAMPLE[3] & 0xFF, in.read());

        // Reset to mark (back to index 1)
        in.reset();

        // Read again – should get the second byte (index 1)
        assertEquals(SAMPLE[1] & 0xFF, in.read());

        // Verify remaining bytes count
        assertEquals("available should now be 3", 3, in.available());
    }
}
