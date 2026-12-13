package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

/**
 * JUnit‑4 test suite for {@link FastByteArrayOutputStream}.
 *
 * The tests are organised as follows:
 *
 * <ul>
 *   <li>Public constructor &amp; method signatures are listed first.</li>
 *   <li>Basic “happy‑path” tests verify normal behaviour.</li>
 *   <li>Edge‑case tests cover illegal arguments, buffer growth, reset semantics,
 *       and exceptional situations such as passing {@code null} to {@code writeTo}.</li>
 * </ul>
 */
public class FastByteArrayOutputStreamTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  Public methods (extracted from the source)                         */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   FastByteArrayOutputStream()
    //   FastByteArrayOutputStream(int size)

    // Instance methods
    //   void write(int b)
    //   void write(byte[] b, int off, int len)
    //   void writeBytes(byte[] b)
    //   void reset()
    //   byte[] toByteArray()
    //   byte[] getBuffer()
    //   int size()
    //   String toString()
    //   void writeTo(OutputStream out) throws IOException
    //   void close() throws IOException

    /* ---------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesNonNullBuffer() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        assertNotNull("Buffer should be non‑null after default construction", baos.toByteArray());
        assertEquals(0, baos.size());
    }

    @Test
    public void testConstructorWithPositiveSize() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(10);
        assertEquals(0, baos.size());
        // Write exactly 10 bytes – should NOT trigger growth.
        byte[] data = new byte[10];
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;
        baos.writeBytes(data);
        assertEquals(10, baos.size());
        assertArrayEquals(data, baos.toByteArray());
    }

    @Test
    public void testWriteIntAppendsSingleByte() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(2);
        baos.write(0x41); // 'A'
        baos.write(0x42); // 'B'
        assertEquals(2, baos.size());
        assertArrayEquals(new byte[]{0x41, 0x42}, baos.toByteArray());
        assertEquals("AB", baos.toString());
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4);
        byte[] src = new byte[]{10, 20, 30, 40, 50};
        baos.write(src, 1, 3); // writes 20,30,40
        assertEquals(3, baos.size());
        assertArrayEquals(new byte[]{20, 30, 40}, baos.toByteArray());
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(1);
        byte[] payload = new byte[]{5, 6, 7, 8};
        baos.writeBytes(payload);
        assertEquals(payload.length, baos.size());
        assertArrayEquals(payload, baos.toByteArray());
    }

    @Test
    public void testResetClearsCountButKeepsBufferIntact() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(5);
        baos.writeBytes(new byte[]{1, 2, 3});
        assertEquals(3, baos.size());

        baos.reset();
        assertEquals(0, baos.size());
        // After reset a new write should start from index 0.
        baos.write(9);
        assertEquals(1, baos.size());
        assertArrayEquals(new byte[]{9}, baos.toByteArray());
    }

    @Test
    public void testToStringUsesCurrentCountOnly() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(10);
        baos.writeBytes("Hello".getBytes());
        baos.writeBytes("World".getBytes());
        assertEquals("HelloWorld", baos.toString());
        // Reset and verify string becomes empty
        baos.reset();
        assertEquals("", baos.toString());
    }

    @Test
    public void testWriteToWritesExactlyCountBytes() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        byte[] data = {9, 8, 7, 6, 5};
        source.writeBytes(data);

        // Destination stream that records what was written.
        CapturingOutputStream dest = new CapturingOutputStream();
        source.writeTo(dest);
        assertArrayEquals(data, dest.getCaptured());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        // close is a no‑op but must not throw
        baos.close();
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Edge‑case & exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeSize() {
        new FastByteArrayOutputStream(-1);
    }

    @Test
    public void testWriteByteArrayNullThrowsIndexOutOfBounds() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        try {
            baos.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testWriteByteArrayNegativeOffsetThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] arr = {1, 2, 3};
        try {
            baos.write(arr, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testWriteByteArrayNegativeLengthThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] arr = {1, 2, 3};
        try {
            baos.write(arr, 0, -5);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testWriteByteArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] arr = {1, 2, 3};
        try {
            baos.write(arr, 4, 1);
            fail("Expected IndexOutOfBoundsException for offset > array length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] arr = {1, 2, 3};
        try {
            baos.write(arr, 2, 2); // 2 + 2 = 4 > 3
            fail("Expected IndexOutOfBoundsException for offset+len > array length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testBufferGrowthBeyondInitialCapacity() {
        // Start with a tiny buffer to force growth.
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(2);
        byte[] first = {0, 1};
        byte[] second = {2, 3, 4, 5, 6};

        baos.writeBytes(first);   // fills initial capacity
        assertEquals(2, baos.size());

        // This write forces at least one growth operation.
        baos.writeBytes(second);
        assertEquals(first.length + second.length, baos.size());

        byte[] expected = new byte[]{0, 1, 2, 3, 4, 5, 6};
        assertArrayEquals(expected, baos.toByteArray());
    }

    @Test
    public void testWriteToWithNullOutputStreamThrowsNPE() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{1, 2, 3});
        try {
            baos.writeTo(null);
            fail("Expected NullPointerException when writeTo is called with null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testWriteZeroLengthDoesNotChangeState() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{9, 8, 7});
        baos.write(new byte[]{1, 2, 3, 4}, 2, 0); // length = 0
        assertEquals(3, baos.size());
        assertArrayEquals(new byte[]{9, 8, 7}, baos.toByteArray());
    }

    @Test
    public void testGetBufferReturnsCopyNotReference() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{1, 2, 3});
        byte[] bufferCopy = baos.getBuffer();
        // Mutate the returned array – it must not affect the internal state.
        bufferCopy[0] = 99;
        assertArrayEquals(new byte[]{1, 2, 3}, baos.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Helper class used in writeTo test                                   */
    /* ---------------------------------------------------------------------- */
    private static class CapturingOutputStream extends OutputStream {
        private byte[] buf = new byte[0];
        private int count = 0;

        @Override
        public void write(int b) {
            ensureCapacity(count + 1);
            buf[count++] = (byte) b;
        }

        @Override
        public void write(byte[] b, int off, int len) {
            if (b == null) {
                throw new NullPointerException();
            }
            if (off < 0 || len < 0 || off + len > b.length) {
                throw new IndexOutOfBoundsException();
            }
            ensureCapacity(count + len);
            System.arraycopy(b, off, buf, count, len);
            count += len;
        }

        private void ensureCapacity(int minCapacity) {
            if (minCapacity > buf.length) {
                int newCap = Math.max(buf.length << 1, minCapacity);
                buf = Arrays.copyOf(buf, newCap);
            }
        }

        byte[] getCaptured() {
            return Arrays.copyOf(buf, count);
        }
    }
}
