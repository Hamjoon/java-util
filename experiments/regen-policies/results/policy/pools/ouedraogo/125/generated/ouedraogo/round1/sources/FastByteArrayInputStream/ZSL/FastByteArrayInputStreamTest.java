package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

/**
 * Comprehensive JUnit 4 test suite for {@link FastByteArrayInputStream}.
 */
public class FastByteArrayInputStreamTest {

    @Test
    public void testReadSingleByteReturnsUnsignedValue() throws IOException {
        byte[] data = new byte[] { (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF };
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(0, in.read());
        assertEquals(127, in.read());
        assertEquals(128, in.read()); // 0x80 should be 128 as unsigned
        assertEquals(255, in.read()); // 0xFF should be 255 as unsigned
        assertEquals(-1, in.read());  // EOF
    }

    @Test
    public void testReadIntoArrayNormalCase() throws IOException {
        byte[] source = "HelloWorld".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[10];
        int read = in.read(dest, 0, dest.length);
        assertEquals(10, read);
        assertArrayEquals(source, dest);
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testReadIntoArrayWithOffsetAndLength() throws IOException {
        byte[] source = "ABCDEFGHIJ".getBytes(); // 10 bytes
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[15];
        // Fill dest with sentinel value
        for (int i = 0; i < dest.length; i++) dest[i] = (byte) '*';

        int read = in.read(dest, 5, 4); // read 4 bytes into dest[5..8]
        assertEquals(4, read);
        assertEquals('A', dest[5]);
        assertEquals('B', dest[6]);
        assertEquals('C', dest[7]);
        assertEquals('D', dest[8]);

        // Remaining bytes should still be unread
        assertEquals(6, in.available());
        int secondRead = in.read(dest, 0, 3); // read next 3 bytes into dest[0..2]
        assertEquals(3, secondRead);
        assertEquals('E', dest[0]);
        assertEquals('F', dest[1]);
        assertEquals('G', dest[2]);
    }

    @Test
    public void testReadIntoArrayLenGreaterThanAvailable() throws IOException {
        byte[] source = "12345".getBytes(); // 5 bytes
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[10];
        int read = in.read(dest, 0, dest.length); // request 10 bytes, only 5 available
        assertEquals(5, read);
        assertArrayEquals(source, java.util.Arrays.copyOf(dest, 5));
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testReadIntoArrayZeroLength() throws IOException {
        byte[] source = "abc".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[5];
        int read = in.read(dest, 2, 0);
        assertEquals(0, read);
        // Position should not have moved
        assertEquals(3, in.available());
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoArrayNullArrayThrowsNPE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeOffsetThrowsIOOBE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeLengthThrowsIOOBE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayLengthExceedsArrayThrowsIOOBE() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3,4});
        byte[] dest = new byte[3];
        // off=1, len=3 would require dest[1..3] which is out of bounds
        in.read(dest, 1, 3);
    }

    @Test
    public void testSkipWithinBounds() throws IOException {
        byte[] source = "skipTest".getBytes(); // 8 bytes
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        long skipped = in.skip(3);
        assertEquals(3L, skipped);
        assertEquals(5, in.available());
        assertEquals('k', in.read()); // 'k' is the 4th character (0-index)
    }

    @Test
    public void testSkipBeyondEndReturnsRemaining() throws IOException {
        byte[] source = "abc".getBytes(); // 3 bytes
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        long skipped = in.skip(10);
        assertEquals(3L, skipped);
        assertEquals(0, in.available());
        assertEquals(-1, in.read()); // EOF
    }

    @Test
    public void testSkipNegativeReturnsZero() throws IOException {
        byte[] source = "data".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(4, in.available());
    }

    @Test
    public void testAvailableReflectsRemainingBytes() throws IOException {
        byte[] source = {10, 20, 30, 40};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        assertEquals(4, in.available());
        in.read();
        assertEquals(3, in.available());
        in.skip(2);
        assertEquals(0, in.available());
    }

    @Test
    public void testMarkAndResetFunctionality() throws IOException {
        byte[] source = "markreset".getBytes(); // 9 bytes
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        assertTrue(in.markSupported());

        // Read first three bytes
        assertEquals('m', in.read());
        assertEquals('a', in.read());
        assertEquals('r', in.read());

        // Mark at position after three reads (pos = 3)
        in.mark(0);

        // Read next two bytes
        assertEquals('k', in.read());
        assertEquals('r', in.read());

        // Reset should go back to the mark (position 3)
        in.reset();

        // After reset, reading should again return 'k' and 'r'
        assertEquals('k', in.read());
        assertEquals('r', in.read());

        // Ensure remaining bytes are correct
        assertEquals(4, in.available());
    }

    @Test
    public void testResetWithoutPriorMarkUsesInitialMarkZero() throws IOException {
        byte[] source = "abc".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        // Read two bytes
        assertEquals('a', in.read());
        assertEquals('b', in.read());

        // Reset without explicit mark (initial mark is 0)
        in.reset();

        // Should start again from the beginning
        assertEquals('a', in.read());
        assertEquals('b', in.read());
        assertEquals('c', in.read());
        assertEquals(-1, in.read());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        byte[] source = "closeTest".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        // close should be a no‑op and not throw any exception
        in.close();
        // After close, the stream should still behave normally (as per contract of this class)
        assertEquals('c', in.read());
    }
}
