package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastByteArrayOutputStream}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public constructors and methods (basic usage)</li>
 *   <li>Edge‑case handling (zero‑length writes, boundary offsets, large writes)</li>
 *   <li>Exception scenarios (negative size, illegal arguments, null buffers)</li>
 *   <li>Behaviour of {@code writeTo}, {@code reset}, {@code toByteArray} and {@code getBuffer}</li>
 * </ul>
 */
public class FastByteArrayOutputStreamTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyStream() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals("Initial size must be 0", 0, out.size());
        assertArrayEquals("toByteArray should be empty", new byte[0], out.toByteArray());
        assertEquals("toString should be empty", "", out.toString());
    }

    @Test
    public void testConstructorWithPositiveSize() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(10);
        assertEquals("New stream should be empty", 0, out.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeSizeThrows() {
        new FastByteArrayOutputStream(-5);
    }

    /* ---------------------------------------------------------------------- */
    /*  write(int)                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteIntSingleByte() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(0x41); // 'A'
        assertEquals(1, out.size());
        assertArrayEquals(new byte[]{0x41}, out.toByteArray());
        assertEquals("A", out.toString());
    }

    @Test
    public void testWriteIntMultipleBytesTriggersGrow() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2); // small initial buffer
        for (int i = 0; i < 100; i++) {
            out.write(i);
        }
        assertEquals(100, out.size());

        byte[] expected = new byte[100];
        for (int i = 0; i < 100; i++) {
            expected[i] = (byte) i;
        }
        assertArrayEquals(expected, out.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /*  write(byte[], int, int)                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] src = "HelloWorld".getBytes();
        out.write(src, 5, 5); // write "World"
        assertEquals(5, out.size());
        assertArrayEquals("World".getBytes(), out.toByteArray());
        assertEquals("World", out.toString());
    }

    @Test
    public void testWriteByteArrayZeroLengthDoesNothing() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] src = "abc".getBytes();
        out.write(src, 1, 0); // length 0
        assertEquals(0, out.size());
        assertArrayEquals(new byte[0], out.toByteArray());
    }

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
        out.write(new byte[]{1, 2, 3}, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 2, 2); // 2+2 > 3
    }

    /* ---------------------------------------------------------------------- */
    /*  writeBytes(byte[])                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "Sample".getBytes();
        out.writeBytes(data);
        assertEquals(data.length, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /*  reset()                                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testResetClearsCountButKeepsBufferIntact() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("Data".getBytes());
        assertEquals(4, out.size());

        out.reset();
        assertEquals(0, out.size());
        assertArrayEquals(new byte[0], out.toByteArray());

        // After reset we can write again
        out.writeBytes("New".getBytes());
        assertEquals(3, out.size());
        assertArrayEquals("New".getBytes(), out.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /*  toByteArray() & getBuffer()                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByteArrayReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{9, 8, 7});
        byte[] copy = out.toByteArray();

        // Mutate the returned array – it must NOT affect the stream
        copy[0] = 0;
        assertArrayEquals(new byte[]{9, 8, 7}, out.toByteArray());
    }

    @Test
    public void testGetBufferIsIdenticalToToByteArray() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{5, 6, 7, 8});
        assertArrayEquals(out.toByteArray(), out.getBuffer());
    }

    /* ---------------------------------------------------------------------- */
    /*  size()                                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSizeReflectsWrittenBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals(0, out.size());

        out.write(1);
        assertEquals(1, out.size());

        out.writeBytes(new byte[]{2, 3, 4});
        assertEquals(4, out.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  toString()                                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringUsesDefaultCharset() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("UTF‑8".getBytes()); // ASCII subset
        assertEquals("UTF‑8", out.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  writeTo(OutputStream)                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteToWritesExactBytesToTarget() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        byte[] payload = "Payload".getBytes();
        source.writeBytes(payload);

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        source.writeTo(target);

        assertArrayEquals(payload, target.toByteArray());
    }

    @Test
    public void testWriteToWithEmptyStreamWritesNothing() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();

        source.writeTo(target);
        assertEquals(0, target.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  close()                                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("anything".getBytes());
        out.close(); // should be a no‑op
        // Verify stream is still usable after close
        out.write(0x31);
        assertEquals("anything1", out.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional stress test for internal growth logic                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLargeWriteTriggersMultipleGrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] big = new byte[1024];
        for (int i = 0; i < big.length; i++) {
            big[i] = (byte) (i % 256);
        }
        out.writeBytes(big);
        assertEquals(1024, out.size());
        assertArrayEquals(big, out.toByteArray());
    }
}
