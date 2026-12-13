package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStreamTest {

    @Test
    public void testConstructorAndInitialAvailable() {
        byte[] data = {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals("Initial available bytes should match array length", data.length, in.available());
    }

    @Test
    public void testReadSingleByteReturnsUnsigned() throws IOException {
        byte[] data = {(byte)0xFF, (byte)0x80, 0x00, 0x7F};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        assertEquals(255, in.read()); // 0xFF & 0xFF = 255
        assertEquals(128, in.read()); // 0x80 & 0xFF = 128
        assertEquals(0,   in.read()); // 0x00
        assertEquals(127, in.read()); // 0x7F
        assertEquals(-1,  in.read()); // end of stream
    }

    @Test
    public void testReadIntoArrayNormalCase() {
        byte[] source = {10, 20, 30, 40, 50};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[5];
        int bytesRead = in.read(dest, 0, dest.length);
        assertEquals(5, bytesRead);
        assertArrayEquals(source, dest);
        assertEquals(-1, in.read()); // no more data
    }

    @Test
    public void testReadIntoArrayWithOffsetAndLength() {
        byte[] source = {1, 2, 3, 4, 5, 6, 7, 8};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[10];
        // Fill dest with sentinel values
        for (int i = 0; i < dest.length; i++) dest[i] = (byte) -1;

        int bytesRead = in.read(dest, 2, 4); // should read 1,2,3,4 into dest[2..5]
        assertEquals(4, bytesRead);
        assertEquals(-1, dest[0]);
        assertEquals(-1, dest[1]);
        assertEquals(1, dest[2]);
        assertEquals(2, dest[3]);
        assertEquals(3, dest[4]);
        assertEquals(4, dest[5]);
        assertEquals(-1, dest[6]);
        assertEquals(-1, dest[7]);
        assertEquals(-1, dest[8]);
        assertEquals(-1, dest[9]);

        // Next read should continue from source[4]
        bytesRead = in.read(dest, 0, 3); // reads 5,6,7 into dest[0..2]
        assertEquals(3, bytesRead);
        assertEquals(5, dest[0]);
        assertEquals(6, dest[1]);
        assertEquals(7, dest[2]);
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoArrayNullBufferThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeOffsetThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeLengthThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayLengthBeyondArrayThrows() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1,2,3});
        byte[] dest = new byte[5];
        in.read(dest, 3, 3); // 3 + 3 > 5
    }

    @Test
    public void testReadIntoArrayAtEndReturnsMinusOne() {
        byte[] source = {9, 8, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[3];
        // consume all bytes
        assertEquals(3, in.read(dest, 0, 3));
        // now at end
        assertEquals(-1, in.read(dest, 0, 1));
    }

    @Test
    public void testReadIntoArrayZeroLengthReturnsZero() {
        byte[] source = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);
        byte[] dest = new byte[5];
        int bytesRead = in.read(dest, 2, 0);
        assertEquals(0, bytesRead);
        // position should not move
        assertEquals(3, in.available());
    }

    @Test
    public void testSkipWithinBounds() {
        byte[] data = {0,1,2,3,4,5,6,7,8,9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(4);
        assertEquals(4L, skipped);
        assertEquals(6, in.available());
        assertEquals(4, in.read()); // next byte should be value 4
    }

    @Test
    public void testSkipBeyondEndStopsAtEnd() {
        byte[] data = {10,20,30};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(100);
        assertEquals(3L, skipped);
        assertEquals(0, in.available());
        assertEquals(-1, in.read());
    }

    @Test
    public void testSkipNegativeTreatsAsZero() {
        byte[] data = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        assertEquals(0L, skipped);
        assertEquals(3, in.available());
    }

    @Test
    public void testMarkAndResetFunctionality() {
        byte[] data = {5,6,7,8,9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertTrue(in.markSupported());

        // read first two bytes
        assertEquals(5, in.read());
        assertEquals(6, in.read());

        // mark at position after two reads
        in.mark(0);
        int posAfterMark = in.available();

        // read next two bytes
        assertEquals(7, in.read());
        assertEquals(8, in.read());

        // reset should go back to the mark (i.e., before reading 7)
        in.reset();
        assertEquals(posAfterMark, in.available());
        assertEquals(7, in.read()); // should read 7 again
    }

    @Test
    public void testMarkWithoutReadingThenReset() {
        byte[] data = {42, 43, 44};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.mark(0);
        assertEquals(42, in.read());
        in.reset(); // should go back to start
        assertEquals(42, in.read());
    }

    @Test
    public void testAvailableUpdatesCorrectly() {
        byte[] data = {1,2,3,4};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(4, in.available());
        in.read();
        assertEquals(3, in.available());
        in.skip(2);
        assertEquals(0, in.available());
        assertEquals(-1, in.read());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        byte[] data = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        // close should be a no‑op and not throw any exception
        in.close();
        // after close, stream should still behave normally
        assertEquals(1, in.read());
        assertEquals(2, in.read());
        assertEquals(3, in.read());
        assertEquals(-1, in.read());
    }

    @Test
    public void testReadAfterMarkAndSkip() {
        byte[] data = {10,20,30,40,50};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.read(); // 10
        in.mark(0);
        in.skip(2); // skip 20,30
        assertEquals(40, in.read());
        in.reset(); // back to after first byte (position 1)
        assertEquals(20, in.read());
        assertEquals(30, in.read());
    }

    @Test
    public void testMultipleMarksAndResets() {
        byte[] data = {1,2,3,4,5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        in.read(); // 1
        in.mark(0);
        assertEquals(2, in.read());
        in.mark(0);
        assertEquals(3, in.read());
        in.reset(); // back to second mark (before 3)
        assertEquals(3, in.read());
        in.reset(); // back to first mark (before 2)
        assertEquals(2, in.read());
    }

    @Test
    public void testReadZeroLengthArrayDoesNotChangeState() {
        byte[] data = {9,8,7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buffer = new byte[5];
        int result = in.read(buffer, 0, 0);
        assertEquals(0, result);
        assertEquals(3, in.available());
        assertEquals(9, in.read());
    }

    @Test
    public void testReadSingleByteAtEndReturnsMinusOne() {
        byte[] data = {100};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(100, in.read());
        assertEquals(-1, in.read()); // end of stream
        assertEquals(-1, in.read()); // subsequent reads still -1
    }

    @Test
    public void testAvailableAfterFullRead() {
        byte[] data = {1,2,3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        byte[] buf = new byte[3];
        assertEquals(3, in.read(buf, 0, 3));
        assertEquals(0, in.available());
        assertEquals(-1, in.read());
        assertEquals(0, in.available());
    }
}
