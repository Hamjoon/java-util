package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FastByteArrayOutputStreamTest {

    /** ------------------------------------------------------------
     *  List of public methods (including signatures) in FastByteArrayOutputStream
     *  ------------------------------------------------------------
     *  FastByteArrayOutputStream()
     *  FastByteArrayOutputStream(int size)
     *  void write(int b)
     *  void write(byte[] b, int off, int len)
     *  void writeBytes(byte[] b)
     *  void reset()
     *  byte[] toByteArray()
     *  byte[] getBuffer()
     *  int size()
     *  String toString()
     *  void writeTo(OutputStream out) throws IOException
     *  void close() throws IOException
     *  ------------------------------------------------------------ */

    /* ------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------ */

    @Test
    public void testDefaultConstructorAndWriteInt() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write('A');
        assertEquals(1, baos.size());
        assertArrayEquals(new byte[]{'A'}, baos.toByteArray());
        assertEquals("A", baos.toString());
    }

    @Test
    public void testConstructorWithSizeAndWriteByteArray() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4);
        byte[] data = {1, 2, 3, 4};
        baos.write(data, 0, data.length);
        assertEquals(4, baos.size());
        assertArrayEquals(data, baos.toByteArray());
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = {10, 20, 30};
        baos.writeBytes(data);
        assertEquals(3, baos.size());
        assertArrayEquals(data, baos.toByteArray());
    }

    @Test
    public void testWriteWithOffsetAndLength() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] src = {5, 6, 7, 8, 9};
        baos.write(src, 1, 3); // writes 6,7,8
        assertEquals(3, baos.size());
        assertArrayEquals(new byte[]{6, 7, 8}, baos.toByteArray());
    }

    @Test
    public void testResetClearsBuffer() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{1, 2, 3});
        assertEquals(3, baos.size());
        baos.reset();
        assertEquals(0, baos.size());
        assertArrayEquals(new byte[0], baos.toByteArray());
    }

    @Test
    public void testToByteArrayReturnsCopy() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{42});
        byte[] copy = baos.toByteArray();
        copy[0] = 0; // modify the returned array
        // internal buffer must stay unchanged
        assertEquals(42, baos.toByteArray()[0]);
    }

    @Test
    public void testGetBufferIsAliasForToByteArray() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{9, 8, 7});
        assertArrayEquals(baos.toByteArray(), baos.getBuffer());
    }

    @Test
    public void testToStringUsesDefaultCharset() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String expected = "Hello, 世界";
        baos.writeBytes(expected.getBytes());
        assertEquals(expected, baos.toString());
    }

    @Test
    public void testWriteToCopiesDataToAnotherStream() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        source.writeBytes(new byte[]{11, 22, 33});
        java.io.ByteArrayOutputStream target = new java.io.ByteArrayOutputStream();
        source.writeTo(target);
        assertArrayEquals(new byte[]{11, 22, 33}, target.toByteArray());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.close(); // should be a no‑op and not throw
    }

    /* ------------------------------------------------------------
     *  Edge case and exception handling tests
     * ------------------------------------------------------------ */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeSizeThrows() {
        new FastByteArrayOutputStream(-5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteNullArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteNegativeOffsetThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1, 2, 3}, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteNegativeLengthThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1, 2, 3}, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1, 2, 3}, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1, 2, 3}, 2, 2); // 2+2 > 3
    }

    @Test
    public void testWriteCausesGrowthBeyondInitialCapacity() {
        // initial capacity 2, write 5 bytes -> triggers internal grow
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(2);
        byte[] data = {0, 1, 2, 3, 4};
        baos.write(data, 0, data.length);
        assertEquals(5, baos.size());
        assertArrayEquals(data, baos.toByteArray());
    }

    @Test
    public void testWriteToPropagatesIOException() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{5, 6});
        OutputStream throwingOut = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced");
            }
        };
        try {
            baos.writeTo(throwingOut);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertEquals("forced", e.getMessage());
        }
    }

    @Test
    public void testWriteIntHandlesHigherOrderBits() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        // write an int with bits beyond the low byte; only low 8 bits should be stored
        baos.write(0xABCD);
        assertEquals(1, baos.size());
        assertEquals((byte)0xCD, baos.toByteArray()[0]);
    }
}
