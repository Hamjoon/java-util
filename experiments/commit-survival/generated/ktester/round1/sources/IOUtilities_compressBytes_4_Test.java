package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.IOException;
import java.util.Random;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_4_Test {

    private static Stream<Arguments> normalCompressionProvider() {
        return Stream.of(// Whole array – simple numeric sequence
        Arguments.of("Compress whole numeric array", new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 }, 0, 10, new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 }), // Highly compressible – all zeros
        Arguments.of("Compress array of identical bytes (zeros)", new byte[] { 0, 0, 0, 0, 0 }, 0, 5, new byte[] { 0, 0, 0, 0, 0 }), // Sub‑range with non‑zero offset
        Arguments.of("Compress sub‑range [30,40,50,60,70]", new byte[] { 10, 20, 30, 40, 50, 60, 70, 80, 90, 100 }, 2, 5, new byte[] { 30, 40, 50, 60, 70 }), // Empty input
        Arguments.of("Compress empty array (len=0)", new byte[] {}, 0, 0, new byte[] {}));
    }

    private static Stream<Arguments> negativeArgumentProvider() {
        return Stream.of(Arguments.of("Negative offset", new byte[] { 10, 20, 30 }, -1, 2), Arguments.of("Negative length", new byte[] { 10, 20, 30 }, 0, -2));
    }

    @Test
    void compressBytes_fullArray_returnsDecompressibleData() {
        // GIVEN
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original, 0, original.length);
        // THEN
        assertNotNull(compressed, "Compressed result should not be null");
        assertTrue(compressed.length > 0, "Compressed result should contain data");
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, decompressed, "Decompressed data must match the original full array");
    }

    @Test
    void compressBytes_partialSlice_returnsDecompressibleSlice() {
        // GIVEN
        // 10 bytes
        byte[] source = "ABCDEFGHIJ".getBytes();
        // start at 'C'
        int offset = 2;
        // "CDEFG"
        int len = 5;
        byte[] expectedSlice = new byte[len];
        System.arraycopy(source, offset, expectedSlice, 0, len);
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);
        // THEN
        assertNotNull(compressed);
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expectedSlice, decompressed, "Decompressed slice must equal the original slice");
    }

    @Test
    void compressBytes_negativeOffset_throwsRuntimeException() {
        // GIVEN
        byte[] data = "sample".getBytes();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(data, -1, data.length));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Root cause should be IndexOutOfBoundsException");
    }

    @Test
    void compressBytes_lenBeyondArray_throwsRuntimeException() {
        // GIVEN
        byte[] data = "sample".getBytes();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(data, 0, data.length + 1));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Root cause should be IndexOutOfBoundsException");
    }

    @Test
    void compressBytes_nullArray_throwsRuntimeException() {
        // GIVEN
        byte[] nullArray = null;
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(nullArray, 0, 0));
        assertTrue(ex.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
    }

    /**
     * Normal compression scenarios – whole array, highly compressible data,
     *  sub‑range and empty input.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCompressionProvider")
    void compressBytes_normalScenarios(String description, byte[] input, int offset, int len, byte[] expectedDecompressed) {
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(input, offset, len);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        assertTrue(compressed.length > 0, "Compressed result must contain data");
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expectedDecompressed, decompressed, "Decompressed data must match expected slice");
    }

    /**
     * Invalid arguments where offset+len exceeds the array size.
     */
    @Test
    void compressBytes_offsetPlusLenBeyondArray_throwsRuntimeException() {
        // GIVEN
        byte[] data = { 1, 2, 3, 4, 5 };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(data, 3, 3));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Root cause should be IndexOutOfBoundsException");
    }

    /**
     * Invalid arguments – negative offset or negative length.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("negativeArgumentProvider")
    void compressBytes_negativeOffsetOrLength_throwsRuntimeException(String description, byte[] input, int offset, int len) {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(input, offset, len));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Root cause should be IndexOutOfBoundsException");
    }

    /**
     * Null input array – should be wrapped in RuntimeException.
     */
    @Test
    void compressBytes_nullInputArray_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(null, 0, 0));
        assertTrue(ex.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
    }

    /**
     * Zero‑length compression with a non‑zero offset that is still within bounds.
     */
    @Test
    void compressBytes_zeroLengthWithValidOffset_returnsEmptyDecompressed() {
        // GIVEN
        byte[] source = { 5, 6, 7, 8, 9 };
        int offset = 2;
        int len = 0;
        byte[] expected = new byte[0];
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);
        // THEN
        assertNotNull(compressed);
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, decompressed, "Decompressed result of zero‑length slice must be empty");
    }

    /**
     * Zero‑length compression with an offset that lies outside the array – should fail.
     */
    @Test
    void compressBytes_zeroLengthWithOffsetBeyondArray_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(new byte[] {}, 1, 0));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Root cause should be IndexOutOfBoundsException");
    }

    /**
     * Large random data compression – stress test.
     */
    @Test
    void compressBytes_largeRandomData_isDecompressible() throws IOException {
        // GIVEN
        int size = 100_000;
        byte[] random = new byte[size];
        // deterministic seed
        new Random(12345L).nextBytes(random);
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(random, 0, size);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        assertTrue(compressed.length > 0, "Compressed data must have positive length");
        // Usually compressed size is smaller, but not a strict requirement for random data.
        assertTrue(compressed.length < size, "Compressed size should typically be smaller than original");
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(random, decompressed, "Decompressed large random payload must equal the original");
    }

    /**
     * Invalid arguments – length exceeds array on empty input.
     */
    @Test
    void compressBytes_emptyArrayPositiveLength_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(new byte[] {}, 0, 1));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Root cause should be IndexOutOfBoundsException");
    }
}
