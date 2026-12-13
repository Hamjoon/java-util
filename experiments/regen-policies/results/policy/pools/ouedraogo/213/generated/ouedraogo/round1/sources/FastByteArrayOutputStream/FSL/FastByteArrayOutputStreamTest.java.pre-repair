package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FastByteArrayOutputStreamTest {

    @Test
    public void testDefaultConstructorAndWriteInt() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        // write 5 bytes using write(int)
        baos.write('H');
        baos.write('e');
        baos.write('l');
        baos.write('l');
        baos.write('o');

        assertEquals(5, baos.size());
        assertArrayEquals(new byte[]{'H', 'e', 'l', 'l', 'o'}, baos.toByteArray());
        assertEquals("Hello", baos.toString());
    }

    @Test
    public void testCustomSizeConstructorAndCapacityGrowth() {
        // initial capacity 4, we will write 10 bytes to force growth
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4);
        byte[] data = "ABCDEFGHIJ".getBytes(); // 10 bytes
        baos.writeBytes(data);

        assertEquals(10, baos.size());
        assertArrayEquals(data, baos.toByteArray());
        // ensure that after growth the internal buffer still contains correct data
        assertEquals("ABCDEFGHIJ", baos.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeInitialSizeThrows() {
        new FastByteArrayOutputStream(-1);
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] source = "0123456789".getBytes(); // 10 bytes

        // write a middle slice (indices 3..7, length 5)
        baos.write(source, 3, 5);
        assertEquals(5, baos.size());
        assertArrayEquals(Arrays.copyOfRange(source, 3, 8), baos.toByteArray());
        assertEquals("34567", baos.toString());

        // append another slice with offset 0, length 2
        baos.write(source, 0, 2);
        assertEquals(7, baos.size());
        byte[] expected = new byte[7];
        System.arraycopy(source, 3, expected, 0, 5);
        System.arraycopy(source, 0, expected, 5, 2);
        assertArrayEquals(expected, baos.toByteArray());
        assertEquals("3456701", baos.toString());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNullThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNegativeOffsetThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = new byte[5];
        baos.write(data, -1, 3);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayNegativeLengthThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = new byte[5];
        baos.write(data, 0, -2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = new byte[5];
        baos.write(data, 6, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = new byte[5];
        baos.write(data, 3, 3); // 3+3 = 6 > 5
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] payload = {10, 20, 30, 40};
        baos.writeBytes(payload);
        assertEquals(4, baos.size());
        assertArrayEquals(payload, baos.toByteArray());
    }

    @Test
    public void testResetClearsCountButKeepsBufferIntact() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes("data".getBytes());
        assertEquals(4, baos.size());

        baos.reset();
        assertEquals(0, baos.size());
        assertArrayEquals(new byte[0], baos.toByteArray());

        // After reset we can write again and the old data should not appear
        baos.write('X');
        assertEquals(1, baos.size());
        assertArrayEquals(new byte[]{'X'}, baos.toByteArray());
    }

    @Test
    public void testGetBufferIsSameAsToByteArray() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes("buffer".getBytes());

        byte[] viaToArray = baos.toByteArray();
        byte[] viaGetBuffer = baos.getBuffer();

        assertArrayEquals(viaToArray, viaGetBuffer);
        // Ensure they are not the same instance (both are copies)
        assertNotSame(viaToArray, viaGetBuffer);
    }

    @Test
    public void testWriteToWritesCorrectData() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.writeBytes("hello world".getBytes());

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        baos.writeTo(target);

        assertArrayEquals("hello world".getBytes(), target.toByteArray());
    }

    @Test
    public void testWriteIntHandlesNegativeByteValues() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(0xFF); // -1 as signed byte
        baos.write(0x80); // -128 as signed byte

        byte[] result = baos.toByteArray();
        assertEquals(2, result.length);
        assertEquals((byte)0xFF, result[0]);
        assertEquals((byte)0x80, result[1]);
    }

    @Test
    public void testCloseDoesNothing() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write('a');
        baos.close(); // should not throw
        // after close we can still use the stream (it's not closed)
        baos.write('b');
        assertEquals("ab", baos.toString());
    }
}
