package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.stream.*;

class IOUtilities_compressBytes_2_Test {

    static Stream<Arguments> compressibleDataProvider() {
        return Stream.of(Arguments.of("HelloHelloHelloHelloHelloHelloHelloHello".getBytes(StandardCharsets.UTF_8)));
    }

    static Stream<Arguments> randomDataProvider() {
        Random rnd = new Random(12345);
        byte[] bytes = new byte[1024];
        rnd.nextBytes(bytes);
        return Stream.of(Arguments.of(bytes));
    }

    private static byte[] randomBytes(int size, long seed) {
        Random rnd = new Random(seed);
        byte[] bytes = new byte[size];
        rnd.nextBytes(bytes);
        return bytes;
    }

    /**
     * Verify that a normal byte array can be compressed and then correctly
     * uncompressed back to its original content.
     */
    @Test
    void compressAndUncompressRoundTrip() {
        // given
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
        // when
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // then
        assertNotNull(compressed, "Compressed result should not be null");
        assertTrue(compressed.length < original.length, "Compressed data should be smaller than the original for typical input");
        assertArrayEquals(original, uncompressed, "Uncompressed data must be identical to the original");
    }

    /**
     * An empty byte array should round‑trip without error and the compressed
     * representation may be empty or a minimal GZIP header, but uncompressing it
     * must yield an empty array.
     */
    @Test
    void compressEmptyArray() {
        // given
        byte[] empty = new byte[0];
        // when
        byte[] compressed = IOUtilities.compressBytes(empty);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // then
        assertNotNull(compressed, "Compressed result should not be null for empty input");
        assertArrayEquals(empty, uncompressed, "Uncompressed empty input must be an empty array");
    }

    /**
     * Passing {@code null} to {@code compressBytes} should result in a
     * {@link NullPointerException}. The implementation delegates to the
     * overload that expects an offset/length, which will throw NPE when accessing
     * the array.
     */
    @Test
    void compressNullThrowsNPE() {
        // given
        byte[] nullBytes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(nullBytes));
    }

    /**
     * Highly repetitive data should compress to a smaller payload.
     */
    @ParameterizedTest(name = "[{index}] compressible data")
    @MethodSource("compressibleDataProvider")
    void compressibleDataRoundTrip(byte[] input) {
        byte[] compressed = IOUtilities.compressBytes(input);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull(compressed);
        assertTrue(compressed.length < input.length, "Compressed length should be less than original for compressible data");
        assertArrayEquals(input, uncompressed);
    }

    /**
     * Random (non‑compressible) data may not shrink; the method must still
     * produce a valid compressed representation that round‑trips.
     */
    @ParameterizedTest(name = "[{index}] non‑compressible random data")
    @MethodSource("randomDataProvider")
    void randomDataRoundTrip(byte[] input) {
        byte[] compressed = IOUtilities.compressBytes(input);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull(compressed);
        assertTrue(compressed.length >= input.length, "Compressed length is expected to be >= original for random data");
        assertArrayEquals(input, uncompressed);
    }

    /**
     * Large highly compressible payload (100 KB of 'A') should shrink
     * dramatically while preserving data.
     */
    @Test
    void largeHighlyCompressibleData() {
        byte[] input = "A".repeat(100_000).getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(input);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull(compressed);
        assertTrue(compressed.length < input.length * 0.1, "Compressed size should be <10 % of original for very repetitive data");
        assertArrayEquals(input, uncompressed);
    }

    /**
     * Large random data (200 KB) should round‑trip correctly; compression
     * may increase size.
     */
    @Test
    void largeRandomData() {
        Random rnd = new Random(98765);
        byte[] input = new byte[200_000];
        rnd.nextBytes(input);
        byte[] compressed = IOUtilities.compressBytes(input);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull(compressed);
        assertTrue(compressed.length >= input.length, "Compressed size is expected to be >= original for random data");
        assertArrayEquals(input, uncompressed);
    }

    @Test
    void compressSliceValidRange() {
        byte[] source = "ABCDEFGHIJ".getBytes(StandardCharsets.UTF_8);
        int offset = 2;
        // "CDEFG"
        int len = 5;
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        byte[] expected = "CDEFG".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, uncompressed);
    }

    @Test
    void compressSliceNegativeOffsetThrows() {
        byte[] source = "test".getBytes(StandardCharsets.UTF_8);
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.compressBytes(source, -1, 2));
    }

    @Test
    void compressSliceLengthExceedsBoundsThrows() {
        byte[] source = "test".getBytes(StandardCharsets.UTF_8);
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.compressBytes(source, 1, 10));
    }

    @Test
    void compressSliceNegativeLengthThrows() {
        byte[] source = "test".getBytes(StandardCharsets.UTF_8);
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.compressBytes(source, 0, -5));
    }

    @Test
    void compressZeroLengthSliceAtStart() {
        byte[] source = "ABC".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(source, 0, 0);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(new byte[0], uncompressed);
    }

    @Test
    void compressZeroLengthSliceAtEnd() {
        byte[] source = "XYZ".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(source, source.length, 0);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(new byte[0], uncompressed);
    }

    @Test
    void compressSingleByteSlice() {
        byte[] source = "Hello".getBytes(StandardCharsets.UTF_8);
        // "e"
        byte[] compressed = IOUtilities.compressBytes(source, 1, 1);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(new byte[] { 'e' }, uncompressed);
    }

    @Test
    void compressFullArrayViaOverload() {
        byte[] source = "SampleData".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(source, 0, source.length);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(source, uncompressed);
    }

    @Test
    void compressOffsetBeyondArrayThrows() {
        byte[] source = "test".getBytes(StandardCharsets.UTF_8);
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.compressBytes(source, 5, 1));
    }

    @Test
    void compressNullArrayWithOffsetLenThrows() {
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(null, 0, 0));
    }

    @Test
    void originalArrayUnchangedAfterCompression() {
        byte[] source = "ImmutableCheck".getBytes(StandardCharsets.UTF_8);
        byte[] copyBefore = source.clone();
        // invoke the single‑argument overload (which internally uses the three‑arg overload)
        byte[] compressed = IOUtilities.compressBytes(source);
        // make sure compression succeeded
        assertNotNull(compressed);
        // verify source unchanged
        assertArrayEquals(copyBefore, source, "Source array must remain unchanged after compression");
    }
}
