package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class FastByteArrayOutputStreamTest {

    @Test
    public void testDefaultConstructorCreatesNonZeroBuffer() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals("Initial size should be zero", 0, out.size());
        // Write one byte and ensure it succeeds
        out.write(0x41); // 'A'
        assertEquals(1, out.size());
        assertEquals('A', out.toString().charAt(0));
    }

    @Test
    public void testConstructorWithNegativeSizeThrows() {
        try {
            new FastByteArrayOutputStream(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Negative initial size"));
        }
    }

    @Test
    public void testWriteIntAppendsBytesAndResizesAutomatically() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        out.write('H');
        out.write('i');
        // This write forces a growth of the internal buffer
        out.write('!');
        assertEquals(3, out.size());
        assertEquals("Hi!", out.toString());
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] src = "0123456789".getBytes();
        out.write(src, 2, 5); // writes "23456"
        assertEquals(5, out.size());
        assertEquals("23456", out.toString());
    }

    @Test
    public void testWriteByteArrayInvalidArguments() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] src = "abc".getBytes();

        // null array
        try {
            out.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException ignored) {}

        // negative offset
        try {
            out.write(src, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {}

        // negative length
        try {
            out.write(src, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {}

        // offset beyond array length
        try {
            out.write(src, 5, 1);
            fail("Expected IndexOutOfBoundsException for offset beyond length");
        } catch (IndexOutOfBoundsException ignored) {}

        // offset+len exceeds array length
        try {
            out.write(src, 1, 3);
            fail("Expected IndexOutOfBoundsException for offset+len exceeding array length");
        } catch (IndexOutOfBoundsException ignored) {}
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "hello".getBytes();
        out.writeBytes(data);
        assertEquals(5, out.size());
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void testResetClearsCountButKeepsBuffer() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(10);
        out.writeBytes("data".getBytes());
        assertEquals(4, out.size());
        out.reset();
        assertEquals(0, out.size());
        // After reset we can write again without losing capacity
        out.writeBytes("more".getBytes());
        assertEquals(4, out.size());
        assertEquals("more", out.toString());
    }

    @Test
    public void testToByteArrayReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] original = "copy".getBytes();
        out.writeBytes(original);
        byte[] copy = out.toByteArray();

        // Modify the returned array and ensure internal state is unchanged
        copy[0] = 'X';
        assertEquals('c', out.toString().charAt(0));
        assertEquals('X', copy[0]);
    }

    @Test
    public void testGetBufferIsAliasForToByteArray() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "buffer".getBytes();
        out.writeBytes(data);
        byte[] buf = out.getBuffer();

        assertArrayEquals(data, buf);
        // Ensure it's a copy
        buf[0] = 'Z';
        assertEquals('b', out.toString().charAt(0));
    }

    @Test
    public void testSizeReflectsNumberOfBytesWritten() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals(0, out.size());
        out.write('x');
        assertEquals(1, out.size());
        out.writeBytes("yz".getBytes());
        assertEquals(3, out.size());
    }

    @Test
    public void testToStringCreatesCorrectString() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("JUnit".getBytes());
        assertEquals("JUnit", out.toString());
    }

    @Test
    public void testWriteToWritesExactlyCountBytes() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "stream".getBytes();
        out.writeBytes(data);

        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        out.writeTo(sink);
        assertArrayEquals(data, sink.toByteArray());

        // Ensure that extra capacity in the source does not leak
        out.write('X');
        sink.reset();
        out.writeTo(sink);
        byte[] expected = "streamX".getBytes();
        assertArrayEquals(expected, sink.toByteArray());
    }

    @Test
    public void testCloseDoesNotThrowException() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes("close".getBytes());
        // close should be a no-op and not throw
        out.close();
        assertEquals(5, out.size());
    }

    @Test
    public void testInternalBufferGrowthLogic() {
        // Start with a tiny buffer to force multiple growth steps
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(1);
        for (int i = 0; i < 20; i++) {
            out.write(i);
        }
        assertEquals(20, out.size());

        // Verify that all bytes are present and in order
        byte[] result = out.toByteArray();
        for (int i = 0; i < 20; i++) {
            assertEquals((byte) i, result[i]);
        }
    }
}
