package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class FastByteArrayOutputStreamTest {

    /* ---------- Constructors ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptyStream() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertEquals(0, stream.size());
        assertArrayEquals(new byte[0], stream.toByteArray());
    }

    @Test
    public void testConstructorWithPositiveSizeInitialCapacity() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream(64);
        assertEquals(0, stream.size());

        // Write 64 bytes – should fit without growing
        byte[] data = new byte[64];
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;
        stream.write(data, 0, data.length);
        assertEquals(64, stream.size());
        assertArrayEquals(data, stream.toByteArray());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeSizeThrows() {
        new FastByteArrayOutputStream(-1);
    }

    /* ---------- write(int) ---------- */

    @Test
    public void testWriteIntAddsSingleByte() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(0x41); // 'A'
        assertEquals(1, stream.size());
        assertArrayEquals(new byte[]{0x41}, stream.toByteArray());
    }

    @Test
    public void testWriteIntCausesGrowthWhenCapacityExceeded() {
        // Start with capacity 2, write 3 bytes – internal grow should happen
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream(2);
        stream.write(1);
        stream.write(2);
        stream.write(3); // triggers growth
        assertEquals(3, stream.size());
        assertArrayEquals(new byte[]{1, 2, 3}, stream.toByteArray());
    }

    /* ---------- write(byte[], int, int) ---------- */

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = new byte[]{10, 20, 30, 40, 50};
        stream.write(src, 1, 3); // writes 20,30,40
        assertEquals(3, stream.size());
        assertArrayEquals(new byte[]{20, 30, 40}, stream.toByteArray());
    }

    @Test
    public void testWriteByteArrayZeroLengthDoesNothing() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = new byte[]{1, 2, 3};
        stream.write(src, 0, 0);
        assertEquals(0, stream.size());
        assertArrayEquals(new byte[0], stream.toByteArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNullThrows() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNegativeOffsetThrows() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = new byte[]{1, 2, 3};
        stream.write(src, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNegativeLengthThrows() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = new byte[]{1, 2, 3};
        stream.write(src, 0, -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = new byte[]{1, 2, 3};
        stream.write(src, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = new byte[]{1, 2, 3};
        stream.write(src, 2, 2); // 2+2 > 3
    }

    /* ---------- writeBytes(byte[]) ---------- */

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[]{5, 6, 7};
        stream.writeBytes(data);
        assertEquals(3, stream.size());
        assertArrayEquals(data, stream.toByteArray());
    }

    /* ---------- reset() ---------- */

    @Test
    public void testResetClearsBuffer() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(9);
        stream.write(8);
        assertEquals(2, stream.size());

        stream.reset();
        assertEquals(0, stream.size());
        assertArrayEquals(new byte[0], stream.toByteArray());

        // Ensure we can write again after reset
        stream.write(1);
        assertEquals(1, stream.size());
        assertArrayEquals(new byte[]{1}, stream.toByteArray());
    }

    /* ---------- toByteArray() ---------- */

    @Test
    public void testToByteArrayReturnsCopyNotReference() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[]{11, 22};
        stream.write(data, 0, data.length);
        byte[] copy = stream.toByteArray();

        // Mutate original internal buffer via write and verify copy stays unchanged
        stream.write(33);
        assertEquals(2, copy.length);
        assertArrayEquals(new byte[]{11, 22}, copy);
    }

    /* ---------- getBuffer() (backwards compatibility) ---------- */

    @Test
    public void testGetBufferReturnsSameAsToByteArray() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[]{100, 101, 102};
        stream.write(data, 0, data.length);
        assertArrayEquals(stream.toByteArray(), stream.getBuffer());
    }

    /* ---------- size() ---------- */

    @Test
    public void testSizeReflectsNumberOfWrittenBytes() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertEquals(0, stream.size());
        stream.write(0);
        assertEquals(1, stream.size());
        stream.write(new byte[]{1, 2, 3}, 0, 3);
        assertEquals(4, stream.size());
    }

    /* ---------- toString() ---------- */

    @Test
    public void testToStringCreatesStringFromCurrentContent() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        String expected = "Hello";
        stream.write(expected.getBytes(), 0, expected.length());
        assertEquals(expected, stream.toString());
    }

    @Test
    public void testToStringOnEmptyStreamReturnsEmptyString() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertEquals("", stream.toString());
    }

    /* ---------- writeTo(OutputStream) ---------- */

    @Test
    public void testWriteToCopiesContentToAnotherStream() throws IOException {
        FastByteArrayOutputStream src = new FastByteArrayOutputStream();
        byte[] payload = new byte[]{9, 8, 7, 6};
        src.write(payload, 0, payload.length);

        ByteArrayOutputStream dest = new ByteArrayOutputStream();
        src.writeTo(dest);

        assertArrayEquals(payload, dest.toByteArray());
    }

    @Test(expected = NullPointerException.class)
    public void testWriteToWithNullOutputStreamThrows() throws IOException {
        FastByteArrayOutputStream src = new FastByteArrayOutputStream();
        src.writeTo(null);
    }

    /* ---------- close() ---------- */

    @Test
    public void testCloseDoesNotThrowAndLeavesStreamUsable() throws IOException {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(55);
        stream.close(); // should be a no‑op

        // After close we should still be able to read/write
        assertEquals(1, stream.size());
        stream.write(66);
        assertEquals(2, stream.size());
        assertArrayEquals(new byte[]{55, 66}, stream.toByteArray());
    }

    /* ---------- Internal Growth Edge Cases ---------- */

    @Test
    public void testGrowthWhenInitialCapacityIsZero() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream(0);
        // Write more than zero bytes to force growth
        stream.write(1);
        stream.write(2);
        stream.write(3);
        assertEquals(3, stream.size());
        assertArrayEquals(new byte[]{1, 2, 3}, stream.toByteArray());
    }

    @Test
    public void testMultipleGrowsMaintainDataIntegrity() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream(1);
        for (int i = 0; i < 1000; i++) {
            stream.write(i);
        }
        assertEquals(1000, stream.size());

        byte[] expected = new byte[1000];
        for (int i = 0; i < 1000; i++) {
            expected[i] = (byte) i;
        }
        assertArrayEquals(expected, stream.toByteArray());
    }
}
