package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class FastByteArrayOutputStreamTest {

    // ----- Constructor tests -------------------------------------------------

    @Test
    public void testDefaultConstructorInitialCapacity() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        // Default capacity is 32, write less than that
        byte[] data = new byte[10];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        out.writeBytes(data);
        assertEquals(10, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeSizeThrows() {
        new FastByteArrayOutputStream(-5);
    }

    @Test
    public void testConstructorWithPositiveSize() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(5);
        assertEquals(0, out.size());
        out.write(1);
        out.write(2);
        out.write(3);
        assertEquals(3, out.size());
    }

    // ----- write(int) tests --------------------------------------------------

    @Test
    public void testWriteIntWithinInitialCapacity() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        out.write(0x41); // 'A'
        out.write(0x42); // 'B'
        assertEquals(2, out.size());
        assertArrayEquals(new byte[]{0x41, 0x42}, out.toByteArray());
    }

    @Test
    public void testWriteIntTriggersGrowth() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        out.write(0x01);
        out.write(0x02);
        // This third write forces the internal buffer to grow
        out.write(0x03);
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{0x01, 0x02, 0x03}, out.toByteArray());
    }

    // ----- write(byte[], off, len) tests ------------------------------------

    @Test
    public void testWriteByteArrayValidParameters() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] source = new byte[]{10, 20, 30, 40, 50};
        out.write(source, 1, 3); // writes 20,30,40
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{20, 30, 40}, out.toByteArray());
    }

    @Test
    public void testWriteByteArrayZeroLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] source = new byte[]{1, 2, 3};
        out.write(source, 0, 0);
        assertEquals(0, out.size());
        assertArrayEquals(new byte[0], out.toByteArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNullArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNegativeOffsetThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNegativeLengthThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 0, -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 2, 2);
    }

    // ----- writeBytes convenience method ------------------------------------

    @Test
    public void testWriteBytesWritesWholeArray() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        byte[] data = new byte[]{7, 8, 9, 10};
        out.writeBytes(data);
        assertEquals(4, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    // ----- reset tests -------------------------------------------------------

    @Test
    public void testResetClearsContent() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{1, 2, 3});
        assertEquals(3, out.size());
        out.reset();
        assertEquals(0, out.size());
        assertArrayEquals(new byte[0], out.toByteArray());
    }

    // ----- toByteArray and getBuffer copy semantics -------------------------

    @Test
    public void testToByteArrayReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{5, 6, 7});
        byte[] copy = out.toByteArray();
        // modify the returned array
        copy[0] = 99;
        // original stream must remain unchanged
        assertArrayEquals(new byte[]{5, 6, 7}, out.toByteArray());
    }

    @Test
    public void testGetBufferReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{11, 12});
        byte[] bufferCopy = out.getBuffer();
        bufferCopy[1] = 99;
        assertArrayEquals(new byte[]{11, 12}, out.getBuffer());
    }

    // ----- size tests ---------------------------------------------------------

    @Test
    public void testSizeReflectsNumberOfWrittenBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals(0, out.size());
        out.write(0xAA);
        assertEquals(1, out.size());
        out.writeBytes(new byte[]{0xBB, 0xCC});
        assertEquals(3, out.size());
    }

    // ----- toString tests -----------------------------------------------------

    @Test
    public void testToStringCreatesCorrectString() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("Hello".getBytes());
        assertEquals("Hello", out.toString());
    }

    @Test
    public void testToStringEmptyStream() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals("", out.toString());
    }

    // ----- writeTo tests ------------------------------------------------------

    @Test
    public void testWriteToWritesAllBytesToTargetStream() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] payload = new byte[]{100, 101, 102};
        out.writeBytes(payload);

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        out.writeTo(target);

        assertArrayEquals(payload, target.toByteArray());
    }

    @Test
    public void testWriteToWithEmptyStreamWritesNothing() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        out.writeTo(target);
        assertEquals(0, target.size());
    }

    // ----- close tests ---------------------------------------------------------

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(1);
        out.close(); // should be a no‑op and not throw
        // after close we can still read data (close does not clear the buffer)
        assertEquals(1, out.size());
        assertArrayEquals(new byte[]{1}, out.toByteArray());
    }

    // ----- Growth edge case: large write causing multiple grows --------------

    @Test
    public void testMultipleGrowthsWhenWritingLargeAmount() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] large = new byte[100];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) i;
        }
        out.writeBytes(large);
        assertEquals(100, out.size());
        assertArrayEquals(large, out.toByteArray());
    }
}
