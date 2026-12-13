package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FastByteArrayOutputStreamTest {

    @Test
    public void testDefaultConstructorHasPositiveCapacity() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        // default size is 32, we can verify that we can write at least that many bytes without growth
        for (int i = 0; i < 32; i++) {
            out.write(i);
        }
        assertEquals(32, out.size());
        // writing one more forces a grow
        out.write(99);
        assertEquals(33, out.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeSizeThrows() {
        new FastByteArrayOutputStream(-1);
    }

    @Test
    public void writeIntAppendsByteAndIncreasesCount() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        out.write(0x41); // 'A'
        out.write(0x42); // 'B'
        assertEquals(2, out.size());
        assertArrayEquals(new byte[]{0x41, 0x42}, out.toByteArray());
    }

    @Test
    public void writeByteArrayWithValidRangeCopiesCorrectly() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        byte[] src = new byte[]{10, 20, 30, 40, 50};
        out.write(src, 1, 3); // writes 20,30,40
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{20, 30, 40}, out.toByteArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayNullThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayNegativeOffsetThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayNegativeLengthThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 2, 2);
    }

    @Test
    public void writeBytesConvenienceMethodDelegatesCorrectly() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "hello".getBytes();
        out.writeBytes(data);
        assertEquals(data.length, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void resetClearsSizeButDoesNotExposeOldData() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("abc".getBytes());
        assertEquals(3, out.size());
        out.reset();
        assertEquals(0, out.size());
        // after reset, writing new data should start at position 0
        out.writeBytes("XYZ".getBytes());
        assertArrayEquals("XYZ".getBytes(), out.toByteArray());
    }

    @Test
    public void toByteArrayReturnsCopyNotReference() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("data".getBytes());
        byte[] copy = out.toByteArray();
        assertArrayEquals("data".getBytes(), copy);
        // mutate returned array
        copy[0] = 'X';
        // original stream must stay unchanged
        assertArrayEquals("data".getBytes(), out.toByteArray());
    }

    @Test
    public void getBufferIsBackwardsCompatibleAndReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("buffer".getBytes());
        byte[] buf = out.getBuffer();
        assertArrayEquals("buffer".getBytes(), buf);
        // mutate returned buffer
        buf[0] = 'B';
        assertArrayEquals("buffer".getBytes(), out.getBuffer());
    }

    @Test
    public void sizeReflectsNumberOfWrittenBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals(0, out.size());
        out.write('a');
        out.write('b');
        assertEquals(2, out.size());
    }

    @Test
    public void toStringUsesDefaultCharsetAndMatchesContent() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        String text = "Hello, 世界";
        out.writeBytes(text.getBytes());
        assertEquals(text, out.toString());
    }

    @Test
    public void writeToWritesExactBytesToAnotherStream() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] payload = {1, 2, 3, 4, 5};
        out.writeBytes(payload);
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        out.writeTo(target);
        assertArrayEquals(payload, target.toByteArray());
    }

    @Test
    public void writeToWithEmptyStreamWritesNothing() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        out.writeTo(target);
        assertEquals(0, target.size());
    }

    @Test
    public void closeDoesNotThrowAndLeavesStreamUsable() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write('x');
        out.close(); // should be a no‑op
        // after close we can still write and read
        out.write('y');
        assertEquals(2, out.size());
        assertArrayEquals(new byte[]{'x', 'y'}, out.toByteArray());
    }

    @Test
    public void internalBufferGrowsWhenNeeded() {
        // start with a tiny buffer to force multiple grows
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(1);
        // write 10 bytes, which will trigger growth several times
        for (int i = 0; i < 10; i++) {
            out.write(i);
        }
        assertEquals(10, out.size());
        byte[] expected = new byte[10];
        for (int i = 0; i < 10; i++) {
            expected[i] = (byte) i;
        }
        assertArrayEquals(expected, out.toByteArray());
    }

    @Test
    public void ensureCapacityDoesNotShrinkBuffer() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        out.writeBytes(new byte[]{1, 2, 3, 4}); // fills to capacity
        int originalLength = out.toByteArray().length;
        out.reset();
        out.writeBytes(new byte[]{9}); // write less than previous capacity
        assertEquals(1, out.size());
        // internal buffer should still be at least the original capacity (no shrink)
        out.writeBytes(new byte[]{5,6,7,8}); // should succeed without further grow
        assertEquals(5, out.size());
        byte[] expected = new byte[]{9,5,6,7,8};
        assertArrayEquals(expected, out.toByteArray());
    }
}
