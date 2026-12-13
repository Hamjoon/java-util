package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

public class FastByteArrayOutputStreamTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including constructors) extracted from the class
     * ---------------------------------------------------------------------- */
    // FastByteArrayOutputStream()
    // FastByteArrayOutputStream(int size)
    // void write(int b)
    // void write(byte[] b, int off, int len)
    // void writeBytes(byte[] b)
    // void reset()
    // byte[] toByteArray()
    // byte[] getBuffer()
    // int size()
    // String toString()
    // void writeTo(OutputStream out) throws IOException
    // void close() throws IOException

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesNonNullBuffer() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertNotNull(out);
        assertEquals(0, out.size());
    }

    @Test
    public void testConstructorWithPositiveSize() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(10);
        assertNotNull(out);
        assertEquals(0, out.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeSizeThrows() {
        new FastByteArrayOutputStream(-1);
    }

    @Test
    public void testWriteIntAddsSingleByte() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        out.write(0x41); // 'A'
        out.write(0xFF); // -1 -> 0xFF
        assertEquals(2, out.size());
        assertArrayEquals(new byte[]{0x41, (byte)0xFF}, out.toByteArray());
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] src = {0, 1, 2, 3, 4, 5};
        out.write(src, 2, 3); // writes 2,3,4
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{2, 3, 4}, out.toByteArray());
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        byte[] data = {9, 8, 7};
        out.writeBytes(data);
        assertEquals(3, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void testResetClearsBuffer() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{1, 2, 3});
        assertEquals(3, out.size());
        out.reset();
        assertEquals(0, out.size());
        assertArrayEquals(new byte[0], out.toByteArray());
    }

    @Test
    public void testToByteArrayReturnsCopyNotReference() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{10, 20, 30});
        byte[] copy = out.toByteArray();
        assertArrayEquals(new byte[]{10, 20, 30}, copy);
        // Mutate returned array and ensure internal state is unchanged
        copy[0] = 99;
        assertArrayEquals(new byte[]{10, 20, 30}, out.toByteArray());
    }

    @Test
    public void testGetBufferReturnsCopyNotReference() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{5, 6});
        byte[] bufCopy = out.getBuffer();
        assertArrayEquals(new byte[]{5, 6}, bufCopy);
        bufCopy[1] = 77;
        assertArrayEquals(new byte[]{5, 6}, out.getBuffer());
    }

    @Test
    public void testSizeReflectsNumberOfWrittenBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals(0, out.size());
        out.write(0x11);
        assertEquals(1, out.size());
        out.writeBytes(new byte[]{0x22, 0x33});
        assertEquals(3, out.size());
    }

    @Test
    public void testToStringCreatesCorrectString() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("Hello".getBytes());
        assertEquals("Hello", out.toString());
    }

    @Test
    public void testWriteToWritesAllBytesToTargetStream() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        source.writeBytes(new byte[]{'x', 'y', 'z'});
        CapturingOutputStream target = new CapturingOutputStream();
        source.writeTo(target);
        assertArrayEquals(new byte[]{'x', 'y', 'z'}, target.getCaptured());
    }

    @Test(expected = IOException.class)
    public void testWriteToPropagatesIOExceptionFromTarget() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        source.writeBytes(new byte[]{1, 2, 3});
        OutputStream throwingStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced");
            }
        };
        source.writeTo(throwingStream);
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.close(); // should be a no‑op and not throw
    }

    /* ----------------------------------------------------------------------
     * Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNullThrows() {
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
        out.write(new byte[]{1, 2, 3}, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 4, 0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 1, 3); // 1+3=4 > length
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthIntegerOverflowThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        // Use large values that cause overflow of off+len (int overflow => negative)
        int large = Integer.MAX_VALUE - 1;
        out.write(new byte[10], large, 5);
    }

    @Test
    public void testAutomaticBufferGrowthBeyondInitialCapacity() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2); // tiny initial buffer
        byte[] data = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}; // 10 bytes > 2
        out.writeBytes(data);
        assertEquals(10, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void testWriteIntTruncatesHigherOrderBits() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(0x12345678); // only low 8 bits (0x78) should be stored
        assertArrayEquals(new byte[]{0x78}, out.toByteArray());
    }

    @Test
    public void testMultipleWritesAndResetMaintainCorrectState() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        out.writeBytes(new byte[]{1, 2, 3});
        assertEquals(3, out.size());
        out.reset();
        assertEquals(0, out.size());
        out.write(9);
        out.writeBytes(new byte[]{8, 7});
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{9, 8, 7}, out.toByteArray());
    }

    /* ----------------------------------------------------------------------
     * Helper class used in writeTo tests
     * ---------------------------------------------------------------------- */
    private static class CapturingOutputStream extends OutputStream {
        private final java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();

        @Override
        public void write(int b) {
            buffer.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            buffer.write(b, off, len);
        }

        byte[] getCaptured() {
            return buffer.toByteArray();
        }
    }
}
