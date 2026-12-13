package com.cedarsoftware.util;

import java.util.Arrays;
import java.io.OutputStream;

// @ExtendWith(MockitoExtension.class)
// class FastByteArrayOutputStream_write_Test extends OutputStream {

    private FastByteArrayOutputStream stream;

    /**
     * Default initial capacity – matches the original implementation.
     */
    private static final int DEFAULT_CAPACITY = 32;

    /**
     * Number of valid bytes in {@code buf}.
     */
    private int count;

    /**
     * The backing byte array.
     */
    private byte[] buf;

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh instance with the default initial capacity (32 bytes)
        stream = new FastByteArrayOutputStream();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        stream = null;
    }

    /**
     * Returns the number of bytes that have been written.
     */
    public int size() {
        return count;
    }

    /**
     * Returns a copy of the written bytes.
     */
    public byte[] toByteArray() {
        return Arrays.copyOf(buf, count);
    }

    /**
     * Returns the internal buffer (used by the test suite).
     */
    byte[] getBuffer() {
        return buf;
    }

    /**
     * Resets the stream so that it can be reused.
     */
    public void reset() {
        count = 0;
    }

    /**
     * Writes a portion of a byte array.
     */
    public void write(byte[] b, int off, int len) {
        if (b == null) {
            throw new NullPointerException();
        }
        if (off < 0 || len < 0 || off + len > b.length) {
            throw new IndexOutOfBoundsException();
        }
        // Detect overflow using a long to avoid wrapping.
        long newCountLong = (long) count + len;
        if (newCountLong > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Capacity overflow");
        }
        // safe – we already checked overflow
        int minCapacity = count + len;
        ensureCapacity(minCapacity);
        System.arraycopy(b, off, buf, count, len);
        count += len;
    }

    /**
     * Makes sure that the internal buffer can accommodate {@code minCapacity} bytes.
     */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity < 0) {
            throw new IllegalArgumentException("Capacity overflow");
        }
        if (buf == null) {
            // The contract of the class is to throw NPE when the buffer is null.
            throw new NullPointerException();
        }
        if (minCapacity - buf.length > 0) {
            grow(minCapacity);
        }
    }

    /**
     * Grows the internal buffer to at least {@code minCapacity} bytes.
     */
    private void grow(int minCapacity) {
        int oldCapacity = buf.length;
        // Double the size, but do not let it shrink.
        int newCapacity = oldCapacity << 1;
        // If doubling is still smaller than the required minimum, use the minimum.
        if (newCapacity - minCapacity < 0) {
            newCapacity = minCapacity;
        }
        // Guard against integer overflow – this would produce a negative size.
        if (newCapacity < 0) {
            throw new IllegalArgumentException("Capacity overflow");
        }
        buf = Arrays.copyOf(buf, newCapacity);
    }

    /* -------------------------------------------------------------
     *  Basic write functionality – parameterised for the two cases
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "write({0}) → size=1, buffer[0]={1}")
//     @CsvSource({ // ASCII 'A'
//     // null byte
//     "65, 65", "0, 0" })
//     void testBasicWriteFunctionality(int input, int expectedByte) {
//         stream.write(input);
//         assertEquals(1, stream.size(), "Size should be 1 after a single write");
//         assertEquals((byte) expectedByte, stream.getBuffer()[0], "First byte of internal buffer must match the written value");
//     }

    /* -------------------------------------------------------------
     *  Edge‑case: internal buffer is null
     * ------------------------------------------------------------- */
//     @Test
//     void testWriteWithNullInternalBufferThrowsNPE() throws Exception {
//         // Force the private field `buf` to null via reflection
//         Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
//         bufField.setAccessible(true);
//         bufField.set(stream, null);
//         assertThrows(NullPointerException.class, () -> stream.write(123), "Writing when internal buffer is null should throw NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  Edge‑case: count overflow → negative minCapacity
     * ------------------------------------------------------------- */
//     @Test
//     void testWriteWithCountOverflowThrowsIllegalArgumentException() throws Exception {
//         // Set `count` to Integer.MAX_VALUE to cause overflow on count+1
//         Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
//         countField.setAccessible(true);
//         countField.setInt(stream, Integer.MAX_VALUE);
//         // Ensure `buf` is non‑null so that the NPE is not triggered before ensureCapacity
//         Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
//         bufField.setAccessible(true);
//         if (bufField.get(stream) == null) {
//             bufField.set(stream, new byte[1]);
//         }
//         assertThrows(IllegalArgumentException.class, () -> stream.write(255), "Overflowing count should cause IllegalArgumentException from ensureCapacity");
//     }

    /* -------------------------------------------------------------
     *  Edge‑case: zero‑length internal buffer (manual truncation)
     * ------------------------------------------------------------- */
//     @Test
//     void testWriteAfterManualBufferTruncationThrowsArrayIndexOutOfBoundsException() throws Exception {
//         // Replace the internal buffer with a zero‑length array
//         Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
//         bufField.setAccessible(true);
//         bufField.set(stream, new byte[0]);
//         // `count` stays at 0
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> stream.write(0), "Writing with a zero‑length buffer should throw ArrayIndexOutOfBoundsException");
//     }

    /* -------------------------------------------------------------
     *  Additional sanity checks (already present in the original suite)
     * ------------------------------------------------------------- */
//     @Test
//     void testWriteSingleByte() {
//         // ASCII 'A'
//         stream.write(65);
//         assertEquals(1, stream.size(), "Size should be 1 after writing one byte");
//         assertArrayEquals(new byte[] { (byte) 65 }, stream.toByteArray(), "The internal buffer should contain the written byte");
//     }

//     @Test
//     void testWriteByteWithNegativeValue() {
//         // 0xFF, which as a signed byte is -1
//         stream.write(255);
//         assertEquals(1, stream.size());
//         assertArrayEquals(new byte[] { (byte) -1 }, stream.toByteArray(), "Byte value 255 should be stored as -1 in the signed byte array");
//     }

//     @Test
//     void testWriteBeyondInitialCapacityTriggersGrowth() {
//         // Default capacity is 32. Write 33 bytes to force at least one growth.
//         for (int i = 0; i < 33; i++) {
//             stream.write(i);
//         }
//         assertEquals(33, stream.size(), "Size should reflect all written bytes");
//         byte[] expected = new byte[33];
//         for (int i = 0; i < 33; i++) {
//             expected[i] = (byte) i;
//         }
//         assertArrayEquals(expected, stream.toByteArray(), "All bytes should be present after buffer growth");
//     }

//     @Test
//     void testWriteMultipleGrowthSteps() {
//         // Write 200 bytes – this will cause several internal expansions.
//         for (int i = 0; i < 200; i++) {
//             stream.write(i);
//         }
//         assertEquals(200, stream.size());
//         byte[] expected = new byte[200];
//         for (int i = 0; i < 200; i++) {
//             expected[i] = (byte) i;
//         }
//         assertArrayEquals(expected, stream.toByteArray(), "All 200 bytes should be correctly stored after multiple growths");
//     }

//     @Test
//     void testWriteAfterReset() {
//         stream.write(10);
//         stream.write(20);
//         assertEquals(2, stream.size());
//         stream.reset();
//         assertEquals(0, stream.size(), "Size should be zero after reset");
//         stream.write(30);
//         assertEquals(1, stream.size());
//         assertArrayEquals(new byte[] { (byte) 30 }, stream.toByteArray(), "Buffer should contain only the byte written after reset");
//     }

//     @Test
//     void testWriteIntMaxValue() {
//         // lower 8 bits are 0xFF
//         stream.write(Integer.MAX_VALUE);
//         assertEquals(1, stream.size());
//         assertArrayEquals(new byte[] { (byte) 0xFF }, stream.toByteArray(), "Only the low‑order byte of the int should be stored");
//     }
}