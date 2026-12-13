package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.IOException;

public class FastByteArrayInputStreamTest {

    @Test
    public void testReadSingleByte() {
        byte[] data = {0, 1, 2, 127, -1};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        for (int i = 0; i < data.length; i++) {
            int expected = data[i] & 0xFF;
            int actual = in.read();
            assertEquals("Byte at position " + i + " should match", expected, actual);
        }

        // After all bytes have been read, read() must return -1
        assertEquals(-1, in.read());
        // Subsequent reads should continue to return -1
        assertEquals(-1, in.read());
    }

    @Test
    public void testReadIntoArrayNormal() {
        byte[] source = "HelloWorld".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);

        byte[] target = new byte[5];
        int read = in.read(target, 0, target.length);
        assertEquals(5, read);
        assertArrayEquals("Hello".getBytes(), target);

        // read remaining bytes
        byte[] rest = new byte[5];
        read = in.read(rest, 0, rest.length);
        assertEquals(5, read);
        assertArrayEquals("World".getBytes(), rest);

        // stream exhausted
        assertEquals(-1, in.read(target, 0, target.length));
    }

    @Test
    public void testReadIntoArrayWithOffsetAndLength() {
        byte[] source = "ABCDEFGHIJ".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);

        byte[] buffer = new byte[10];
        // read 4 bytes into buffer starting at offset 2
        int read = in.read(buffer, 2, 4);
        assertEquals(4, read);
        assertEquals(0, buffer[0]);
        assertEquals(0, buffer[1]);
        assertArrayEquals("ABCD".getBytes(), java.util.Arrays.copyOfRange(buffer, 2, 6));

        // read remaining 6 bytes into buffer starting at offset 0
        read = in.read(buffer, 0, 6);
        assertEquals(6, read);
        assertArrayEquals("EFGHIJ".getBytes(), java.util.Arrays.copyOfRange(buffer, 0, 6));
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoArrayNullBuffer() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        in.read(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeOffset() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        byte[] buf = new byte[5];
        in.read(buf, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayNegativeLength() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        byte[] buf = new byte[5];
        in.read(buf, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testReadIntoArrayLengthExceedsBuffer() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        byte[] buf = new byte[5];
        // off=3, len=3 would require index 5 which is out of bounds
        in.read(buf, 3, 3);
    }

    @Test
    public void testReadIntoArrayZeroLength() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{10, 20, 30});
        byte[] buf = new byte[5];
        int read = in.read(buf, 1, 0);
        assertEquals(0, read);
        // ensure buffer unchanged
        for (byte b : buf) {
            assertEquals(0, b);
        }
    }

    @Test
    public void testSkip() {
        byte[] data = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        long skipped = in.skip(4);
        assertEquals(4L, skipped);
        assertEquals(4, in.available());

        // skip beyond remaining bytes
        skipped = in.skip(100);
        assertEquals(6L, skipped);
        assertEquals(0, in.available());

        // skip when at end should return 0
        skipped = in.skip(10);
        assertEquals(0L, skipped);
    }

    @Test
    public void testSkipNegative() {
        byte[] data = {0, 1, 2, 3};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(-5);
        // negative skip is treated as 0 per implementation
        assertEquals(0L, skipped);
        assertEquals(4, in.available());
    }

    @Test
    public void testAvailable() {
        byte[] data = {5, 6, 7};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(3, in.available());

        in.read();
        assertEquals(2, in.available());

        in.skip(1);
        assertEquals(0, in.available());
    }

    @Test
    public void testMarkAndReset() {
        byte[] data = "MarkResetTest".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // read first 4 bytes
        byte[] first = new byte[4];
        assertEquals(4, in.read(first, 0, 4));
        assertArrayEquals("Mark".getBytes(), first);

        // set mark at position 4
        in.mark(0);
        assertEquals(data.length - 4, in.available());

        // read next 5 bytes
        byte[] middle = new byte[5];
        assertEquals(5, in.read(middle, 0, 5));
        assertArrayEquals("Reset".getBytes(), middle);

        // reset back to mark
        in.reset();
        assertEquals(data.length - 4, in.available());

        // reading again should give the same 5 bytes
        byte[] again = new byte[5];
        assertEquals(5, in.read(again, 0, 5));
        assertArrayEquals(middle, again);
    }

    @Test
    public void testResetWithoutExplicitMark() {
        byte[] data = "ABC".getBytes();
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // read one byte
        assertEquals('A', in.read());

        // reset without calling mark (default mark is 0)
        in.reset();

        // should start from beginning again
        assertEquals('A', in.read());
        assertEquals('B', in.read());
        assertEquals('C', in.read());
        assertEquals(-1, in.read());
    }

    @Test
    public void testMarkSupported() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);
        assertTrue(in.markSupported());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        // close should be a no‑op and not throw any exception
        in.close();
        // After close, the stream should still be usable (as per InputStream contract)
        assertEquals(1, in.read());
    }

    @Test
    public void testEmptyBufferBehaviour() {
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[0]);

        assertEquals(-1, in.read());

        byte[] buf = new byte[10];
        assertEquals(-1, in.read(buf, 0, 5));

        assertEquals(0L, in.skip(10));

        assertEquals(0, in.available());

        // mark/reset should be harmless
        in.mark(0);
        in.reset();
        assertEquals(0, in.available());
    }
}
