package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link FastByteArrayOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (default size & custom size, illegal size)</li>
 *   <li>Single‑byte {@code write(int)}</li>
 *   <li>Array {@code write(byte[],int,int)} with normal, zero‑length, and error scenarios</li>
 *   <li>Convenience {@code writeBytes(byte[])}</li>
 *   <li>Buffer growth beyond the initial capacity</li>
 *   <li>{@code reset()}, {@code size()}, {@code toByteArray()}, {@code getBuffer()}, {@code toString()}</li>
 *   <li>{@code writeTo(OutputStream)} and {@code close()}</li>
 * </ul>
 */
public class FastByteArrayOutputStreamTest {

    /* ---------- Construction ---------- */

    @Test
    public void defaultConstructorCreatesPositiveBuffer() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        assertEquals(0, baos.size());
        // write a single byte to ensure the internal buffer was allocated (default 32)
        baos.write(0xAB);
        assertEquals(1, baos.size());
    }

    @Test
    public void customSizeConstructorAcceptsZeroAndPositive() {
        FastByteArrayOutputStream zero = new FastByteArrayOutputStream(0);
        assertEquals(0, zero.size());

        FastByteArrayOutputStream ten = new FastByteArrayOutputStream(10);
        assertEquals(0, ten.size());
        ten.write(1);
        assertEquals(1, ten.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNegativeSize() {
        new FastByteArrayOutputStream(-5);
    }

    /* ---------- write(int) ---------- */

    @Test
    public void writeSingleByteAppendsCorrectValue() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(2);
        baos.write(0x7F);               // positive value
        baos.write(0x80);               // negative when cast to byte
        assertArrayEquals(new byte[]{0x7F, (byte)0x80}, baos.toByteArray());
    }

    @Test
    public void writeSingleByteTriggersGrowth() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(1);
        // first write fits, second forces a grow
        baos.write(0x01);
        baos.write(0x02);
        assertArrayEquals(new byte[]{0x01, 0x02}, baos.toByteArray());
        assertEquals(2, baos.size());
    }

    /* ---------- write(byte[],int,int) ---------- */

    @Test
    public void writeArrayCopiesCorrectSlice() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4);
        byte[] src = new byte[]{10, 20, 30, 40, 50};
        baos.write(src, 1, 3); // copies 20,30,40
        assertArrayEquals(new byte[]{20, 30, 40}, baos.toByteArray());
        assertEquals(3, baos.size());
    }

    @Test
    public void writeArrayZeroLengthDoesNothing() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4);
        byte[] src = new byte[]{1, 2, 3};
        baos.write(src, 0, 0);
        assertEquals(0, baos.size());
        assertArrayEquals(new byte[0], baos.toByteArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeArrayNullThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeArrayNegativeOffsetThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1,2,3}, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeArrayNegativeLengthThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1,2,3}, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1,2,3}, 4, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(new byte[]{1,2,3}, 2, 2); // 2+2=4 > 3
    }

    /* ---------- writeBytes(byte[]) ---------- */

    @Test
    public void writeBytesConvenienceMethodDelegatesCorrectly() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = {9, 8, 7};
        baos.writeBytes(data);
        assertArrayEquals(data, baos.toByteArray());
    }

    /* ---------- reset() ---------- */

    @Test
    public void resetClearsBufferButKeepsCapacity() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(2);
        baos.write(1);
        baos.write(2);
        assertEquals(2, baos.size());

        baos.reset();
        assertEquals(0, baos.size());

        // After reset we can write again up to previous capacity without re‑growing
        baos.write(3);
        baos.write(4);
        assertArrayEquals(new byte[]{3,4}, baos.toByteArray());
    }

    /* ---------- size(), toByteArray(), getBuffer(), toString() ---------- */

    @Test
    public void sizeReflectsNumberOfWrittenBytes() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        assertEquals(0, baos.size());
        baos.write(5);
        assertEquals(1, baos.size());
        baos.write(new byte[]{6,7,8}, 0, 3);
        assertEquals(4, baos.size());
    }

    @Test
    public void toByteArrayReturnsCopyNotReference() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{1,2,3});
        byte[] copy = baos.toByteArray();
        assertArrayEquals(new byte[]{1,2,3}, copy);
        // modify returned array – should not affect internal state
        copy[0] = 9;
        assertArrayEquals(new byte[]{1,2,3}, baos.toByteArray());
    }

    @Test
    public void getBufferProvidesSameBehaviourAsToByteArray() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{11,22,33});
        assertArrayEquals(baos.toByteArray(), baos.getBuffer());
    }

    @Test
    public void toStringUsesDefaultCharsetAndCorrectLength() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String text = "Hello, 世界";
        byte[] bytes = text.getBytes(); // default charset
        baos.writeBytes(bytes);
        assertEquals(text, baos.toString());
    }

    /* ---------- writeTo(OutputStream) ---------- */

    @Test
    public void writeToCopiesExactlyCountBytes() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        source.writeBytes(new byte[]{5,6,7,8,9});

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        source.writeTo(target);

        assertArrayEquals(new byte[]{5,6,7,8,9}, target.toByteArray());
    }

    @Test
    public void writeToWithEmptyStreamWritesNothing() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        source.writeTo(target);
        assertEquals(0, target.size());
    }

    /* ---------- close() ---------- */

    @Test
    public void closeDoesNotThrowAndLeavesDataIntact() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes(new byte[]{42});
        baos.close(); // should be a no‑op
        assertArrayEquals(new byte[]{42}, baos.toByteArray());
    }

    /* ---------- Growth beyond initial capacity ---------- */

    @Test
    public void writingMoreThanInitialCapacityTriggersInternalGrowth() {
        // start with a tiny buffer to force multiple growth steps
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(1);
        byte[] many = new byte[100];
        for (int i = 0; i < many.length; i++) {
            many[i] = (byte) i;
        }
        baos.write(many, 0, many.length);
        assertEquals(100, baos.size());
        assertArrayEquals(many, baos.toByteArray());
    }

    /* ---------- Combined scenario ---------- */

    @Test
    public void combinedOperationsMaintainConsistency() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4);
        baos.write(0x41);                 // 'A'
        baos.writeBytes(new byte[]{0x42,0x43}); // 'B','C'
        baos.write(new byte[]{0x44,0x45,0x46}, 1, 2); // writes 'E','F'
        assertEquals(5, baos.size());
        assertEquals("ABC EF".replace(" ", ""), baos.toString()); // "ABCEF"

        // snapshot
        byte[] snapshot = baos.toByteArray();
        assertArrayEquals(new byte[]{0x41,0x42,0x43,0x45,0x46}, snapshot);

        // reset and reuse
        baos.reset();
        assertEquals(0, baos.size());
        baos.writeBytes("XYZ".getBytes());
        assertEquals("XYZ", baos.toString());

        // writeTo external stream
        ByteArrayOutputStream external = new ByteArrayOutputStream();
        baos.writeTo(external);
        assertArrayEquals("XYZ".getBytes(), external.toByteArray());
    }
}
