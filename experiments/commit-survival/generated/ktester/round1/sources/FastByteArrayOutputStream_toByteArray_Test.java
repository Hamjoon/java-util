package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.IOException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_toByteArray_Test {

    static Stream<Arguments> illegalOffsetLengthProvider() {
        return Stream.of(Arguments.of(new byte[] { 1, 2, 3 }, -1, 2), // exceeds array bounds
        Arguments.of(new byte[] { 1, 2, 3 }, 0, -2), Arguments.of(new byte[] { 1, 2, 3 }, 2, 2));
    }

    /**
     * Verify that an empty stream returns an empty array.
     */
    @Test
    void toByteArray_EmptyStream_ReturnsEmptyArray() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertEquals(0, stream.size(), "Initial size must be zero");
        byte[] result = stream.toByteArray();
        assertNotNull(result, "Result must not be null");
        assertEquals(0, result.length, "Result length must be zero for an empty stream");
    }

    /**
     * Verify that the returned array is a copy – mutating it does not affect the stream.
     */
    @Test
    void toByteArray_ReturnsCopy_NotInternalBuffer() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = { 1, 2, 3, 4, 5 };
        stream.write(data, 0, data.length);
        byte[] copy = stream.toByteArray();
        assertArrayEquals(data, copy, "Returned array must contain the written data");
        // Mutate the returned array
        copy[0] = 99;
        // The stream's internal data must stay unchanged
        assertEquals(5, stream.size(), "Stream size must remain unchanged");
        assertArrayEquals(data, stream.toByteArray(), "Mutating the returned array must not affect the stream's internal buffer");
    }

    /**
     * Verify that the method works correctly after many writes that cause buffer expansion.
     */
    @Test
    void toByteArray_AfterMultipleWrites_BufferExpandsCorrectly() {
        // small initial size to force growth
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream(4);
        byte[] chunk = new byte[1024];
        Arrays.fill(chunk, (byte) 7);
        // Write the chunk 10 times → 10 KB total
        for (int i = 0; i < 10; i++) {
            stream.write(chunk, 0, chunk.length);
        }
        assertEquals(10 * 1024, stream.size(), "Stream size must reflect total bytes written");
        byte[] result = stream.toByteArray();
        assertEquals(10 * 1024, result.length, "Result length must match total bytes written");
        for (byte b : result) {
            assertEquals(7, b, "All bytes must match the written pattern");
        }
    }

    /**
     * Integration‑style test using a typical usage pattern from the library documentation.
     */
    @Test
    void toByteArray_UsedInCompressScenario_ReturnsCorrectData() throws Exception {
        // Simulate the pattern from the library's compressBytes method.
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        byte[] payload = "compress-me".getBytes();
        original.write(payload);
        original.write('!');
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        // The compressBytes method from the docs writes the original bytes to a GZIP stream.
        // We do not want to depend on the GZIP implementation, so we mimic the behaviour:
        // copy the raw bytes via toByteArray() and write them into the second stream.
        compressed.write(original.toByteArray(), 0, original.size());
        // Verify that the second stream now contains exactly the same bytes as the first.
        assertArrayEquals(original.toByteArray(), compressed.toByteArray(), "Compressed stream should contain the same raw bytes after the simulated copy");
        assertEquals(original.size(), compressed.size(), "Sizes must match after the simulated copy");
    }

    /**
     * Write a single byte using write(int) and verify the result.
     */
    @Test
    void toByteArray_SingleByteWrite() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(0x5A);
        assertArrayEquals(new byte[] { (byte) 0x5A }, stream.toByteArray(), "toByteArray() must contain exactly the written single byte");
    }

    /**
     * Write a full byte array using write(byte[]) and verify the result.
     */
    @Test
    void toByteArray_MultipleBytesWrite()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = { 1, 2, 3, 4, 5 };
        stream.write(data);
        assertArrayEquals(data, stream.toByteArray(), "toByteArray() must return the same sequence written via write(byte[])");
    }

    /**
     * Write a portion of an array using offset and length.
     */
    @Test
    void toByteArray_WriteWithOffsetAndLength() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] source = { 9, 8, 7, 6, 5 };
        // expects {8,7,6}
        stream.write(source, 1, 3);
        assertArrayEquals(new byte[] { 8, 7, 6 }, stream.toByteArray(), "toByteArray() must contain only the selected slice");
    }

    /**
     * Verify that reset() clears the internal count.
     */
    @Test
    void toByteArray_ResetFunctionality()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(new byte[] { 10, 20, 30, 40 });
        stream.reset();
        assertEquals(0, stream.size(), "Size must be zero after reset");
        assertArrayEquals(new byte[0], stream.toByteArray(), "toByteArray() must return an empty array after reset");
    }

    /**
     * Write 1024 sequential bytes causing a buffer resize and verify the content.
     */
    @Test
    void toByteArray_BufferExpansion_LargeWrite()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        stream.write(data);
        assertEquals(1024, stream.size(), "Size must reflect 1024 bytes written");
        assertArrayEquals(data, stream.toByteArray(), "Returned array must match the sequential data");
    }

    /**
     * Ensure that close() does not affect the data returned by toByteArray().
     */
    @Test
    void toByteArray_AfterClose() throws IOException {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = { 10, 20, 30 };
        stream.write(data);
        // should be a no‑op for the buffer
        stream.close();
        assertArrayEquals(data, stream.toByteArray(), "toByteArray() must still return the bytes written before close()");
    }

    /**
     * Write with length zero – nothing should be added.
     */
    @Test
    void toByteArray_WriteZeroLength() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] src = { 1, 2, 3 };
        stream.write(src, 0, 0);
        assertEquals(0, stream.size(), "Size must stay zero when writing zero length");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Result must be empty after zero‑length write");
    }

    /**
     * Use the writeBytes(byte[]) convenience method.
     */
    @Test
    void toByteArray_WriteBytesMethod() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] payload = { 10, 20, 30, 40 };
        stream.writeBytes(payload);
        assertArrayEquals(payload, stream.toByteArray(), "writeBytes should store the exact supplied bytes");
    }

    /**
     * Write after reset – only the later bytes should be present.
     */
    @Test
    void toByteArray_WriteAfterResetFollowedByAdditionalWrites()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(new byte[] { 1, 2, 3, 4 });
        stream.reset();
        byte[] later = { 5, 6, 7, 8 };
        stream.write(later);
        assertArrayEquals(later, stream.toByteArray(), "Only the bytes written after reset should be present");
    }

    /**
     * Verify that passing null to write(byte[]) or writeBytes(byte[]) throws NPE.
     */
    @Test
    void toByteArray_NullArrayWriteThrows_NullPointerException() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // write(byte[])
        assertThrows(NullPointerException.class, () -> stream.write((byte[]) null), "write(null) must throw NullPointerException");
        // writeBytes(byte[])
        assertThrows(NullPointerException.class, () -> stream.writeBytes(null), "writeBytes(null) must throw NullPointerException");
    }

    /**
     * Parameterized test for illegal offset/length combinations.
     */
    @ParameterizedTest
    @MethodSource("illegalOffsetLengthProvider")
    void toByteArray_NegativeOffsetOrLengthThrows_IndexOutOfBoundsException(byte[] src, int off, int len) {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(src, off, len), "write with illegal offset/length must throw IndexOutOfBoundsException");
    }

    /**
     * Ensure that toByteArray() returns a defensive copy.
     */
    @Test
    void toByteArray_DefensiveCopy()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = { 9, 9, 9 };
        stream.write(data);
        byte[] first = stream.toByteArray();
        // mutate the copy
        first[0] = 0;
        // Second call must still return the original data
        assertArrayEquals(data, stream.toByteArray(), "Subsequent toByteArray() calls must not be affected by modifications to previous results");
    }

    /**
     * Write 10,000 sequential bytes causing multiple buffer expansions.
     */
    @Test
    void toByteArray_MultipleBufferExpansions_LargeWrite10k()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[10_000];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        stream.write(data);
        assertEquals(10_000, stream.size(), "Size must be 10,000 after write");
        assertArrayEquals(data, stream.toByteArray(), "Returned array must contain the full 10,000‑byte sequence");
    }

    /**
     * Combined writes using write(byte[]), write(int), and write(byte[], off, len).
     */
    @Test
    void toByteArray_CombinedWrites()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // write(byte[])
        stream.write(new byte[] { 100, 101, 102 });
        // write(int)
        stream.write(200);
        // write(byte[], off, len) – we want bytes 201 and 202 from the source array
        byte[] src = { 0, (byte) 201, (byte) 202, 0 };
        stream.write(src, 1, 2);
        byte[] expected = { 100, 101, 102, (byte) 200, (byte) 201, (byte) 202 };
        assertArrayEquals(expected, stream.toByteArray(), "Combined writes must produce the correct concatenated sequence");
    }
}