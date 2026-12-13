package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStreamTest {

    @Test
    public void testDefaultConstructorAndInitialState() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals("Initial size should be 0", 0, out.size());
        assertArrayEquals("Initial byte array should be empty", new byte[0], out.toByteArray());
        assertEquals("toString on empty stream should be empty", "", out.toString());
    }

    @Test
    public void testConstructorWithPositiveSize() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(10);
        assertEquals(0, out.size());
        // write exactly 10 bytes – should not trigger growth
        byte[] ten = new byte[10];
        for (int i = 0; i < 10; i++) {
            ten[i] = (byte) i;
        }
        out.writeBytes(ten);
        assertEquals(10, out.size());
        assertArrayEquals(ten, out.toByteArray());

        // write one more byte – this forces the internal buffer to grow
        out.write(0x7F);
        assertEquals(11, out.size());
        byte[] expected = new byte[11];
        System.arraycopy(ten, 0, expected, 0, 10);
        expected[10] = 0x7F;
        assertArrayEquals(expected, out.toByteArray());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNegativeSizeThrows() {
        new FastByteArrayOutputStream(-5);
    }

    @Test
    public void testWriteIntCasting() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);
        out.write(0xFF); // -1 as a signed byte
        out.write(0x80); // -128 as a signed byte
        byte[] result = out.toByteArray();
        assertEquals(2, result.length);
        assertEquals((byte) 0xFF, result[0]);
        assertEquals((byte) 0x80, result[1]);
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(4);
        byte[] source = new byte[]{10, 20, 30, 40, 50, 60};
        out.write(source, 1, 3); // writes 20,30,40
        assertEquals(3, out.size());
        assertArrayEquals(new byte[]{20, 30, 40}, out.toByteArray());

        // write another segment
        out.write(source, 4, 2); // writes 50,60
        assertEquals(5, out.size());
        assertArrayEquals(new byte[]{20, 30, 40, 50, 60}, out.toByteArray());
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
        out.write(new byte[]{1, 2, 3}, 4, 0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayOffsetPlusLengthBeyondArrayThrows() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(new byte[]{1, 2, 3}, 1, 3); // 1+3 > 3
    }

    @Test
    public void testWriteBytesConvenienceMethod() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = new byte[]{5, 6, 7, 8};
        out.writeBytes(data);
        assertEquals(4, out.size());
        assertArrayEquals(data, out.toByteArray());

        // modify the original array after writing – internal buffer should be independent
        data[0] = 99;
        byte[] after = out.toByteArray();
        assertEquals(5, after[0]); // original value should remain unchanged
    }

    @Test
    public void testResetClearsContent() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{1, 2, 3});
        assertEquals(3, out.size());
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
        // mutate the returned array
        copy[0] = 0;
        // original stream must stay unchanged
        assertArrayEquals(new byte[]{9, 8, 7}, out.toByteArray());
    }

    @Test
    public void testGetBufferReturnsCopy() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{3, 2, 1});
        byte[] bufCopy = out.getBuffer();
        bufCopy[2] = 99;
        assertArrayEquals(new byte[]{3, 2, 1}, out.getBuffer());
    }

    @Test
    public void testToStringProducesCorrectResult() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        String text = "Hello, 世界";
        out.writeBytes(text.getBytes()); // default charset is fine for ASCII + UTF-8 characters
        assertEquals(text, out.toString());
    }

    @Test
    public void testWriteToWritesAllData() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[]{10, 20, 30});
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        out.writeTo(target);
        assertArrayEquals(new byte[]{10, 20, 30}, target.toByteArray());
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.write(1);
        out.close(); // should be a no‑op and not throw
        // after close the stream should still contain the data written before close
        assertEquals(1, out.size());
        assertArrayEquals(new byte[]{1}, out.toByteArray());
    }

    @Test
    public void testWriteZeroLengthArrayDoesNothing() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        out.writeBytes(new byte[0]);
        assertEquals(0, out.size());
        out.write(new byte[]{1, 2, 3}, 1, 0); // zero length slice
        assertEquals(0, out.size());
    }

    @Test
    public void testGrowLogicByWritingBeyondInitialCapacity() {
        // Start with a very small buffer to force multiple growth steps
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(1);
        // Write 5 bytes – this will trigger growth several times internally
        for (int i = 0; i < 5; i++) {
            out.write(i);
        }
        assertEquals(5, out.size());
        byte[] expected = new byte[]{0, 1, 2, 3, 4};
        assertArrayEquals(expected, out.toByteArray());
    }
}
