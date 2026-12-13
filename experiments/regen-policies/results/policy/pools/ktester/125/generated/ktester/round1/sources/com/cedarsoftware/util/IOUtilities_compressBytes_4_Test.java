package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_4_Test {

    /**
     * Sample data that compresses well (repeated pattern).
     */
    private static final byte[] SAMPLE_DATA = ("Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Lorem ipsum dolor sit amet, consectetur adipiscing elit. ").getBytes(StandardCharsets.UTF_8);

    private static Stream<Arguments> normalCompressionProvider() {
        return Stream.of(// "Hello World" – whole array
        Arguments.of("Compress the whole byte array containing the string \"Hello World\"", new byte[] { 72, 101, 108, 108, 111, 32, 87, 111, 114, 108, 100 }, 0, 11, new byte[] { 72, 101, 108, 108, 111, 32, 87, 111, 114, 108, 100 }), // Sub‑range 2‑6 of [1,2,3,4,5,6,7,8,9,10]
        Arguments.of("Compress a sub‑range of the array (elements 2‑6).", new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 }, 2, 5, new byte[] { 3, 4, 5, 6, 7 }), // Empty array
        Arguments.of("Compress an empty array with zero length.", new byte[] {}, 0, 0, new byte[] {}));
    }

    /**
     * Verify that compressing the whole array produces a non‑null result that is
     * smaller than the original (for compressible data) and that the data can be
     * round‑tripped back to the original using {@link IOUtilities#uncompressBytes(byte[])}.
     */
    @Test
    void compressFullArray_roundTrip() {
        byte[] compressed = IOUtilities.compressBytes(SAMPLE_DATA, 0, SAMPLE_DATA.length);
        assertNotNull(compressed, "Compressed result should not be null");
        assertTrue(compressed.length < SAMPLE_DATA.length, "Compressed data should be smaller than the original for repetitive input");
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(SAMPLE_DATA, uncompressed, "Round‑trip (compress → uncompress) must restore original bytes");
    }

    /**
     * Verify that compressing a sub‑range of the input works correctly.
     * The test extracts a slice, compresses it, and then uncompresses to compare with the slice.
     */
    @Test
    void compressWithOffsetAndLength_roundTrip() {
        int offset = 10;
        int len = 50;
        byte[] expectedSlice = new byte[len];
        System.arraycopy(SAMPLE_DATA, offset, expectedSlice, 0, len);
        byte[] compressed = IOUtilities.compressBytes(SAMPLE_DATA, offset, len);
        assertNotNull(compressed);
        assertTrue(compressed.length < len, "Compressed slice should be smaller than the slice length");
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expectedSlice, uncompressed, "Uncompressed slice must equal the original slice defined by offset and length");
    }

    /**
     * Verify that passing {@code null} as the source array results in a {@link RuntimeException}
     * (the method catches any exception and re‑throws it as RuntimeException).
     */
    @Test
    void compressNullArray_throwsRuntimeException() {
        assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(null, 0, 0), "Compressing a null array should result in a RuntimeException");
    }

    /**
     * Verify that illegal offset/length parameters (negative or out‑of‑bounds) are wrapped
     * in a {@link RuntimeException}.
     */
    @Test
    void compressInvalidOffsetOrLength_throwsRuntimeException() {
        // Negative offset
        assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(SAMPLE_DATA, -1, 10));
        // Negative length
        assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(SAMPLE_DATA, 0, -5));
        // Length that exceeds array bounds
        assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(SAMPLE_DATA, 0, SAMPLE_DATA.length + 1));
    }

    /**
     * Ensure that compressing an empty array returns a valid (non‑null) GZIP stream
     * that can be uncompressed back to an empty array.
     */
    @Test
    void compressEmptyArray_roundTrip() {
        byte[] empty = new byte[0];
        byte[] compressed = IOUtilities.compressBytes(empty, 0, 0);
        assertNotNull(compressed);
        // The compressed representation of an empty GZIP stream is a small constant size.
        assertTrue(compressed.length > 0, "Compressed empty array should still produce a GZIP header/footer");
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(empty, uncompressed, "Uncompressed empty array must be empty");
    }

    /**
     * ---------- Normal compression (parameterised) ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCompressionProvider")
    void normalCompression(String description, byte[] input, int offset, int len, byte[] expectedDecompressed) {
        byte[] compressed = IOUtilities.compressBytes(input, offset, len);
        assertNotNull(compressed, "Compressed result must not be null");
        // The compressed payload should be smaller than the raw slice for compressible data,
        // but we do not enforce size here because the slice may be small or non‑compressible.
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expectedDecompressed, uncompressed, description);
    }

    /**
     * ---------- Invalid offset (negative) ----------
     */
    @Test
    void invalidNegativeOffset_throwsRuntimeException() {
        byte[] src = new byte[] { 10, 20, 30, 40, 50 };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(src, -1, 3));
        // Verify that the underlying cause is IndexOutOfBoundsException (as per JDK array bounds check)
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException for negative offset");
    }

    /**
     * ---------- Invalid length (negative) ----------
     */
    @Test
    void invalidNegativeLength_throwsRuntimeException() {
        byte[] src = new byte[] { 1, 2, 3, 4, 5 };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(src, 0, -2));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException for negative length");
    }

    /**
     * ---------- Offset + length exceeds array bounds ----------
     */
    @Test
    void offsetPlusLengthExceedsBounds_throwsRuntimeException() {
        byte[] src = new byte[] { 5, 6, 7, 8, 9 };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(src, 3, 3));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException when offset+len exceeds array length");
    }

    /**
     * ---------- Null byte array ----------
     */
    @Test
    void nullByteArray_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(null, 0, 0));
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException when source array is null");
    }

    /**
     * ---------- Partial compression to end of array ----------
     */
    @Test
    void compressTailPart_roundTrip() {
        byte[] src = new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        int offset = 5;
        // compress bytes 5..9 -> [5,6,7,8,9]
        int len = 5;
        byte[] expected = Arrays.copyOfRange(src, offset, offset + len);
        byte[] compressed = IOUtilities.compressBytes(src, offset, len);
        assertNotNull(compressed);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, uncompressed, "Decompressed tail part must equal the original sub‑range");
    }

    /**
     * ---------- Compression reduces size for highly compressible data ----------
     */
    @Test
    void highlyCompressibleData_sizeReduced() {
        // 100 bytes of value 0
        byte[] src = new byte[100];
        Arrays.fill(src, (byte) 0);
        byte[] compressed = IOUtilities.compressBytes(src, 0, src.length);
        assertNotNull(compressed);
        assertTrue(compressed.length < src.length, "Compressed payload should be smaller than the original for highly compressible data");
        // Verify round‑trip correctness as a sanity check
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(src, uncompressed, "Decompressed data must match the original");
    }

    /**
     * ---------- Original array unchanged after compression ----------
     */
    @Test
    void sourceArrayUnmodifiedAfterCompression() {
        byte[] original = new byte[] { 9, 8, 7, 6, 5, 4, 3, 2, 1, 0 };
        byte[] copyBefore = Arrays.copyOf(original, original.length);
        // Compress a sub‑range (offset 2, len 5) -> bytes {7,6,5,4,3}
        IOUtilities.compressBytes(original, 2, 5);
        // The source array must stay exactly the same
        assertArrayEquals(copyBefore, original, "compressBytes must not modify the source byte array");
    }

    /**
     * ---------- Offset beyond array length (len = 0) ----------
     */
    @Test
    void offsetBeyondLengthWithZeroLen_throwsRuntimeException() {
        byte[] src = new byte[] { 1, 2, 3 };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(src, 5, 0));
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException when offset > array length even with len=0");
    }
}
