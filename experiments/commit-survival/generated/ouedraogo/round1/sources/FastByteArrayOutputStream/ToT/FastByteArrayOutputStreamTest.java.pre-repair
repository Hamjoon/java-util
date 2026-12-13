package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStreamTest {

    /*** Constructor tests ***/

    @Test
    public void testDefaultConstructorHasPositiveCapacityAndWrites() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        // default capacity is 32, write fewer bytes than that
        byte[] data = "HelloWorld".getBytes();
        for (byte b : data) {
            baos.write(b);
        }
        assertEquals(data.length, baos.size());
        assertArrayEquals(data, baos.toByteArray());
    }

    @Test
    public void testConstructorWithZeroInitialSizeGrowsCorrectly() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(0);
        byte[] payload = new byte[50]; // more than initial capacity
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) i;
        }
        baos.write(payload, 0, payload.length);
        assertEquals(50, baos.size());
        assertArrayEquals(payload, baos.toByteArray());
    }

    @Test
    public void testConstructorWithNegativeSizeThrows() {
        try {
            new FastByteArrayOutputStream(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Negative initial size"));
        }
    }

    /*** write(int) tests ***/

    @Test
    public void testWriteIntAppendsSingleByte() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write(0x41); // 'A'
        baos.write(0x42); // 'B'
        assertEquals(2, baos.size());
        assertArrayEquals(new byte[]{0x41, 0x42}, baos.toByteArray());
    }

    /*** write(byte[], int, int) tests ***/

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] source = "0123456789".getBytes(); // 10 bytes
        baos.write(source, 2, 5); // write "23456"
        assertEquals(5, baos.size());
        assertArrayEquals("23456".getBytes(), baos.toByteArray());
    }

    @Test
    public void testWriteByteArrayInvalidArguments() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // null array
        try {
            baos.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException ignored) {}

        // negative offset
        try {
            baos.write(new byte[5], -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {}

        // negative length
        try {
            baos.write(new byte[5], 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {}

        // offset greater than array length
        try {
            baos.write(new byte[5], 6, 0);
            fail("Expected IndexOutOfBoundsException for offset > length");
        } catch (IndexOutOfBoundsException ignored) {}

        // offset+len exceeds array length
        try {
            baos.write(new byte[5], 3, 3);
            fail("Expected IndexOutOfBoundsException for offset+len > length");
        } catch (IndexOutOfBoundsException ignored) {}

        // overflow in offset+len (wrap-around)
        try {
            baos.write(new byte[5], Integer.MAX_VALUE, 2);
            fail("Expected IndexOutOfBoundsException for overflow");
        } catch (IndexOutOfBoundsException ignored) {}
    }

    /*** writeBytes convenience method ***/

    @Test
    public void testWriteBytesDelegatesToWriteArray() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = "Sample".getBytes();
        baos.writeBytes(data);
        assertEquals(data.length, baos.size());
        assertArrayEquals(data, baos.toByteArray());
    }

    /*** reset test ***/

    @Test
    public void testResetClearsBuffer() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write("Data".getBytes());
        assertEquals(4, baos.size());
        baos.reset();
        assertEquals(0, baos.size());
        assertArrayEquals(new byte[0], baos.toByteArray());

        // after reset we should be able to write again
        baos.write('X');
        assertEquals(1, baos.size());
        assertArrayEquals(new byte[]{'X'}, baos.toByteArray());
    }

    /*** toByteArray isolation test ***/

    @Test
    public void testToByteArrayReturnsCopyNotReference() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] original = "Immutable".getBytes();
        baos.write(original);
        byte[] copy = baos.toByteArray();

        // mutate the returned array
        copy[0] = (byte) 'Z';
        // internal buffer must stay unchanged
        assertArrayEquals(original, baos.toByteArray());
    }

    /*** getBuffer backward compatibility ***/

    @Test
    public void testGetBufferMatchesToByteArray() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] data = "BufferTest".getBytes();
        baos.write(data);
        assertArrayEquals(baos.toByteArray(), baos.getBuffer());
    }

    /*** size test ***/

    @Test
    public void testSizeReflectsWrittenBytes() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        assertEquals(0, baos.size());
        baos.write('a');
        assertEquals(1, baos.size());
        baos.write("bc".getBytes());
        assertEquals(3, baos.size());
        baos.reset();
        assertEquals(0, baos.size());
    }

    /*** toString test ***/

    @Test
    public void testToStringCreatesCorrectString() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String text = "Hello JUnit!";
        baos.write(text.getBytes());
        assertEquals(text, baos.toString());
    }

    /*** writeTo test ***/

    @Test
    public void testWriteToCopiesContentToOtherStream() throws IOException {
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        byte[] payload = "CopyMe".getBytes();
        source.write(payload);
        ByteArrayOutputStream destination = new ByteArrayOutputStream();

        source.writeTo(destination);
        assertArrayEquals(payload, destination.toByteArray());

        // Ensure source remains usable after writeTo
        source.write('X');
        assertEquals("CopyMeX", source.toString());
    }

    /*** close test (no-op) ***/

    @Test
    public void testCloseDoesNotAffectSubsequentOperations() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        baos.write('a');
        baos.close(); // should be a no‑op
        baos.write('b');
        assertEquals("ab", baos.toString());
    }

    /*** large write triggers growth ***/

    @Test
    public void testLargeWriteCausesBufferGrowth() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream(4); // small initial capacity
        byte[] large = new byte[100]; // larger than initial capacity
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i % 128);
        }
        baos.write(large, 0, large.length);
        assertEquals(100, baos.size());
        assertArrayEquals(large, baos.toByteArray());
    }
}
