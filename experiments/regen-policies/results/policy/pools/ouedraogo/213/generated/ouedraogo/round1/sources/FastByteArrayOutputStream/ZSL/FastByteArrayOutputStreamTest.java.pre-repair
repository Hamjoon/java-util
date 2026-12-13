package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Comprehensive JUnit4 test suite for {@link FastByteArrayOutputStream}.
 */
public class FastByteArrayOutputStreamTest {

    @Test
    public void testDefaultConstructorInitialCapacity() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals("New stream should be empty", 0, out.size());
        // Write a single byte and ensure it succeeds without resizing
        out.write('A');
        assertEquals(1, out.size());
        assertArrayEquals(new byte[]{'A'}, out.toByteArray());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeSizeThrows() {
        new FastByteArrayOutputStream(-1);
    }

    @Test
    public void testWriteIntAndSize() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        out.write(0x41); // 'A'
        out.write(0x42); // 'B'
        out.write(0x43); // 'C' – should trigger growth
        assertEquals(3, out.size());
        assertEquals("ABC", out.toString());
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] src = new byte[]{0, 1, 2, 3, 4, 5};
        out.write(src, 1, 3); // writes 1,2,3
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{1, 2, 3}, out.toByteArray());

        // Write another segment that overlaps the end of the array
        out.write(src, 3, 3); // writes 3,4,5
        assertEquals(6, out.size());
        assertArrayEquals(new byte[]{1, 2, 3, 3, 4, 5}, out.toByteArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayWithInvalidParametersThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] src = new byte[]{1, 2, 3};
        out.write(src, -1, 2); // negative offset
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        byte[] data = "hello".getBytes();
        out.writeBytes(data);
        assertEquals(data.length, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void testResetClearsData() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("test".getBytes());
        assertEquals(4, out.size());
        out.reset();
        assertEquals(0, out.size());
        assertArrayEquals(new byte[0], out.toByteArray());
        assertEquals("", out.toString());
    }

    @Test
    public void testToByteArrayReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{9, 8, 7});
        byte[] copy = out.toByteArray();
        assertArrayEquals(new byte[]{9, 8, 7}, copy);
        // Mutate the returned array and verify internal buffer is unchanged
        copy[0] = 0;
        assertArrayEquals(new byte[]{9, 8, 7}, out.toByteArray());
    }

    @Test
    public void testGetBufferReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{5, 6});
        byte[] bufferCopy = out.getBuffer();
        assertArrayEquals(new byte[]{5, 6}, bufferCopy);
        bufferCopy[1] = 0;
        assertArrayEquals(new byte[]{5, 6}, out.getBuffer());
    }

    @Test
    public void testSizeReflectsWrittenBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals(0, out.size());
        out.write('x');
        assertEquals(1, out.size());
        out.writeBytes("yz".getBytes());
        assertEquals(3, out.size());
    }

    @Test
    public void testToStringUsesCurrentContent() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("JUnit".getBytes());
        assertEquals("JUnit", out.toString());
        out.write('4');
        assertEquals("JUnit4", out.toString());
    }

    @Test
    public void testWriteToWritesAllBytesToAnotherStream() throws IOException {
        FastByteArrayOutputStream src = new FastByteArrayOutputStream();
        src.writeBytes("data".getBytes());

        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        src.writeTo(dst);

        assertArrayEquals("data".getBytes(), dst.toByteArray());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write('c');
        // close should be a no‑op and not throw any exception
        out.close();
        // Verify that the stream is still usable after close
        out.write('d');
        assertEquals("cd", out.toString());
    }

    @Test
    public void testGrowthBeyondInitialCapacity() {
        // Start with a very small buffer to force multiple growth steps
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(1);
        byte[] data = new byte[100];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        out.writeBytes(data);
        assertEquals(100, out.size());
        assertArrayEquals(data, out.toByteArray());
    }
}
