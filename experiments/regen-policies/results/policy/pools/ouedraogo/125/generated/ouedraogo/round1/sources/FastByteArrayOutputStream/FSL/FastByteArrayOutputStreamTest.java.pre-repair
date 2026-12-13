package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class FastByteArrayOutputStreamTest {

    @Test
    public void testConstructorDefaultCapacityAndWriteInt() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        // default capacity is 32, write a few bytes and verify size and content
        out.write('A');
        out.write('B');
        out.write('C');
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{'A', 'B', 'C'}, out.toByteArray());
        assertEquals("ABC", out.toString());
    }

    @Test
    public void testConstructorWithExplicitSize() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(5);
        assertEquals(0, out.size());
        // write exactly the initial capacity
        out.write('x');
        out.write('y');
        out.write('z');
        out.write('1');
        out.write('2');
        assertEquals(5, out.size());
        assertArrayEquals(new byte[]{'x', 'y', 'z', '1', '2'}, out.toByteArray());
    }

    @Test
    public void testConstructorNegativeSizeThrows() {
        try {
            new FastByteArrayOutputStream(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Negative initial size"));
        }
    }

    @Test
    public void testWriteTriggersGrowth() {
        // start with a tiny buffer to force growth on the second write
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(1);
        out.write('a'); // fits
        out.write('b'); // forces grow
        assertEquals(2, out.size());
        assertArrayEquals(new byte[]{'a', 'b'}, out.toByteArray());
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] source = "HelloWorld".getBytes();
        // write "Hello"
        out.write(source, 0, 5);
        // write "World" using offset
        out.write(source, 5, 5);
        assertEquals(10, out.size());
        assertEquals("HelloWorld", out.toString());
        assertArrayEquals("HelloWorld".getBytes(), out.toByteArray());
    }

    @Test
    public void testWriteByteArrayInvalidParameters() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // null array
        try {
            out.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException ignored) {}

        // negative offset
        try {
            out.write(new byte[10], -1, 5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {}

        // negative length
        try {
            out.write(new byte[10], 0, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {}

        // offset beyond array length
        try {
            out.write(new byte[5], 6, 1);
            fail("Expected IndexOutOfBoundsException for offset > length");
        } catch (IndexOutOfBoundsException ignored) {}

        // offset+len beyond array length
        try {
            out.write(new byte[5], 3, 3);
            fail("Expected IndexOutOfBoundsException for offset+len > length");
        } catch (IndexOutOfBoundsException ignored) {}
    }

    @Test
    public void testWriteZeroLengthArrayDoesNotChangeState() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write('X');
        out.write(new byte[0], 0, 0);
        assertEquals(1, out.size());
        assertEquals("X", out.toString());
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "Data".getBytes();
        out.writeBytes(data);
        assertEquals(4, out.size());
        assertEquals("Data", out.toString());
    }

    @Test
    public void testResetClearsCountButKeepsBuffer() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write("First".getBytes());
        assertEquals(5, out.size());
        out.reset();
        assertEquals(0, out.size());
        // after reset we can write again and it should start from index 0
        out.write("Second".getBytes());
        assertEquals(6, out.size());
        assertEquals("Second", out.toString());
    }

    @Test
    public void testGetBufferReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write("CopyTest".getBytes());
        byte[] bufferCopy = out.getBuffer();
        assertArrayEquals("CopyTest".getBytes(), bufferCopy);
        // modify the returned array and ensure internal buffer is unaffected
        bufferCopy[0] = 'X';
        assertEquals('C', out.toString().charAt(0));
    }

    @Test
    public void testToByteArrayReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write("Immutable".getBytes());
        byte[] arr1 = out.toByteArray();
        byte[] arr2 = out.toByteArray();
        assertArrayEquals(arr1, arr2);
        // modify arr1 and ensure it does not affect subsequent calls
        arr1[0] = 'Z';
        assertEquals('I', out.toString().charAt(0));
    }

    @Test
    public void testWriteToOtherOutputStream() throws IOException {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write("StreamContent".getBytes());

        ByteArrayOutputStream javaOut = new ByteArrayOutputStream();
        fastOut.writeTo(javaOut);

        assertArrayEquals("StreamContent".getBytes(), javaOut.toByteArray());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write('a');
        out.close(); // should be a no‑op and not throw
        // after close we can still write (since close does nothing)
        out.write('b');
        assertEquals("ab", out.toString());
    }

    @Test
    public void testMultipleWritesAndSizeConsistency() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        out.write('1');
        out.write('2');
        out.write('3'); // triggers growth
        out.writeBytes(new byte[]{'4', '5', '6'});
        assertEquals(6, out.size());
        assertEquals("123456", out.toString());
        assertArrayEquals("123456".getBytes(), out.toByteArray());
    }
}
